package com.example.teams_service.service;

import com.example.teams_service.model.Team;
import com.example.common.DBConnectionProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Service
public class TeamService {

    @Autowired
    private DBConnectionProvider connectionProvider;

    public boolean addTeam(Team team) {

        String sql = "INSERT INTO teams (id, name, description) VALUES (?, ?, ?)";

        try (Connection conn = connectionProvider.getConnection()) {
            String checkSql = "SELECT COUNT(*) FROM teams WHERE LOWER(name) = LOWER(?)";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, team.getName());
                ResultSet rs = checkStmt.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return false;
                }
            }
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, team.getId());
                stmt.setString(2, team.getName());
                stmt.setString(3, team.getDescription());

                int rows = stmt.executeUpdate();
                return rows > 0 ? true : false;
            }

        } catch (SQLException e) {
            return false;
        }
    }

    public List<Team> findAllTeams() {

        List<Team> teams = new ArrayList<>();
        try (Connection conn = connectionProvider.getConnection()) {
            String sql = "SELECT * FROM teams";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Team team = new Team();
                team.setId(rs.getInt("id"));
                team.setName(rs.getString("name"));
                team.setDescription(rs.getString("description"));
                teams.add(team);
            }
            return teams;
        } catch (SQLException e) {
            return null;
        }
    }
}
