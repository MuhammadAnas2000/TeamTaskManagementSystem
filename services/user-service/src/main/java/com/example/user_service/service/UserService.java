package com.example.user_service.service;

import com.example.common.DBConnectionProvider;
import com.example.user_service.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private DBConnectionProvider connectionProvider;
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String addUser(User user){

        try(Connection conn = connectionProvider.getConnection()){
            String sql = "INSERT INTO users (name, email, role, password, team_id) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getRole());
            String hashPassword = passwordEncoder.encode(user.getPassword());
            stmt.setString(4,hashPassword);
            stmt.setInt(5, user.getTeamId());
            int rows = stmt.executeUpdate();
            return rows > 0 ? "User added successfully" : "Failed to add user";
        } catch (SQLException e) {
            return "Error: " + e.getMessage();
        }
    }

    public User findByUsername(String username) {

        try (Connection conn = connectionProvider.getConnection()) {
            String sql = "SELECT id, name, email, role, password, team_id FROM users WHERE name = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setPassword(rs.getString("password"));
                user.setTeamId(rs.getInt("team_id"));
                return user;
            }
            return null;
        } catch (SQLException e) {
            return null;
        }
    }

    public List<User> findAllUsers() {

        List<User> users = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection()) {
            String sql = "SELECT id, name, email, role, password,team_id FROM users";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setName(rs.getString("name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setPassword(rs.getString("password"));
                user.setTeamId(rs.getInt("team_id"));
                users.add(user);
            }
            return users;
        } catch (SQLException e) {
            return null;
        }
    }

    public boolean updateTaskStatus(int taskId, String status,int userId) {
        status = status.toUpperCase();
        if (!validStatus(status)) return false;

        String sql = "UPDATE tasks SET status = ? WHERE id = ? AND user_id = ?";

        try (Connection conn = connectionProvider.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, taskId);
            stmt.setInt(3, userId);

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public static boolean validStatus(String status){
        return status.equals("PENDING") || status.equals("IN_PROGRESS") || status.equals("COMPLETED");
    }
}
