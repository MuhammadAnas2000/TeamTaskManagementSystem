package com.example.teams_service.controller;

import com.example.teams_service.model.Team;
import com.example.teams_service.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public ResponseEntity<String> addTeam(@RequestBody Team team) {
        boolean created = teamService.addTeam(team);
        if (!created) {
            return ResponseEntity.badRequest().body("Team with this name already exists");
        }
        return ResponseEntity.ok("Team created successfully");
    }

    @GetMapping("/allteams")
    public ResponseEntity<List<Team>> getAllUsers() {
        List<Team> team = teamService.findAllTeams();
        if (team == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(team);
    }
}
