package com.example.user_service.controller;

import com.example.user_service.service.UserService;
import com.example.user_service.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public String addUser(@RequestBody User user){
        return userService.addUser(user);
    }

    @GetMapping("/{username}")
    public ResponseEntity<User> getUserByUsername(@PathVariable String username) {
        User user = userService.findByUsername(username);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/allusers")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> user = userService.findAllUsers();
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(user);
    }

    @PreAuthorize("hasRole('EMP')")
    @PutMapping("/updateTaskStatus")
    public ResponseEntity<String> updateTaskStatus(
            @RequestParam int id,
            @RequestParam String status,
            @RequestHeader("User-Id") int userId) {

        boolean updated = userService.updateTaskStatus(id, status,userId);
        if (updated) {
            return ResponseEntity.ok("Task status updated successfully.");
        } else {
            return ResponseEntity.badRequest().body("Task not found or update failed.");
        }
    }
}
