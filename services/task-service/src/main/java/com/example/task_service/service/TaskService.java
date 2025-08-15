package com.example.task_service.service;

import com.example.common.DBConnectionProvider;
import com.example.task_service.model.Task;
import com.example.task_service.model.TaskStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private DBConnectionProvider connectionProvider;

    public boolean addTask(Task task,int ManagerId) {

        String sql = "INSERT INTO tasks (title, description, status, user_id, team_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection()) {

            int teamId = findTeamIdByUser(task.getUserId(),conn);
            int managerTeamId = findTeamIdByUser(ManagerId,conn);
            if(teamId != managerTeamId){
                return false;
            }
            String checkSql = "SELECT COUNT(*) FROM tasks WHERE LOWER(title) = LOWER(?) AND user_id = ? AND team_id = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, task.getTitle());
                checkStmt.setInt(2, task.getUserId());
                checkStmt.setInt(3, teamId);

                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, task.getTitle());
                stmt.setString(2, task.getDescription());

                String statusValue = (task.getStatus() != null) ? task.getStatus().name() : TaskStatus.PENDING.name();
                stmt.setString(3, statusValue);

                stmt.setInt(4, task.getUserId());
                stmt.setInt(5, teamId);

                int rows = stmt.executeUpdate();
                return rows > 0;
            }

        } catch (SQLException e) {
            return false;
        }
    }
    public int findTeamIdByUser(int userId, Connection conn) throws SQLException {

        String teamQuery = "SELECT team_id FROM users WHERE id = ?";
        int teamId;
            try (PreparedStatement teamStmt = conn.prepareStatement(teamQuery)) {
                teamStmt.setInt(1, userId);
                ResultSet rs = teamStmt.executeQuery();
                if (rs.next()) {
                    teamId = rs.getInt("team_id");
                }else {
                    throw new SQLException("User not found");
                }
        }
        return teamId;
    }

    public int findTeamIdByTask(int taskId, Connection conn) throws SQLException {

        String teamQuery = "SELECT team_id FROM tasks WHERE id = ?";
        int teamId;
        try (PreparedStatement teamStmt = conn.prepareStatement(teamQuery)) {
            teamStmt.setInt(1, taskId);
            ResultSet rs = teamStmt.executeQuery();
            if (rs.next()) {
                teamId = rs.getInt("team_id");
            }else {
                throw new SQLException("User not found");
            }
        }
        return teamId;
    }

    public ResponseEntity<List<Task>> findTask(Integer userId, Integer teamId, String status) {

        StringBuilder sql = new StringBuilder("SELECT * FROM tasks WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (userId != null) {
            sql.append(" AND user_id = ?");
            params.add(userId);
        }
        if (teamId != null) {
            sql.append(" AND team_id = ?");
            params.add(teamId);
        }
        if (status != null && !status.isEmpty()) {
            sql.append(" AND status = ?");
            params.add(status);
        }

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            List<Task> tasks = new ArrayList<>();
            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setStatus(TaskStatus.valueOf(rs.getString("status")));
                task.setUserId(rs.getInt("user_id"));
                task.setTeamId(rs.getInt("team_id"));
                tasks.add(task);
            }
            return ResponseEntity.ok(tasks);
        } catch (SQLException e) {
            return ResponseEntity.notFound().build();
        }
    }

    private void appendField(StringBuilder sql, List<Object> params, String field, Object value) {
        sql.append(field).append(" = ?, ");
        params.add(value);
    }

    public boolean updateTask(int id, Task updatedTask, int managerId) {
        StringBuilder sql = new StringBuilder("UPDATE tasks SET ");
        List<Object> params = new ArrayList<>();

        try (Connection conn = connectionProvider.getConnection()) {
            int givenTaskTeamId = findTeamIdByTask(id,conn);
            int managerTeamId = findTeamIdByUser(managerId,conn);
            if(givenTaskTeamId != managerTeamId){
                return false;
            }
            if (updatedTask.getTitle() != null) appendField(sql, params, "title", updatedTask.getTitle());
            if (updatedTask.getDescription() != null) appendField(sql, params, "description", updatedTask.getDescription());
            if (updatedTask.getStatus() != null) appendField(sql, params, "status", updatedTask.getStatus().name());
            if (updatedTask.getUserId() != 0) {
                appendField(sql, params, "user_id", updatedTask.getUserId());
                int teamId = findTeamIdByUser(updatedTask.getUserId(), conn);
                appendField(sql, params, "team_id", teamId);
            }

            if (params.isEmpty()) return false;

            sql.setLength(sql.length() - 2);
            sql.append(" WHERE id = ?");
            params.add(id);

            try (PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++)
                    stmt.setObject(i + 1, params.get(i));
                return stmt.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            return false;
        }
    }
}
