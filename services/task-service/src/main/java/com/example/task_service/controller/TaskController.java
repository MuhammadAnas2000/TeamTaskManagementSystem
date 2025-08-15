package com.example.task_service.controller;


import com.example.task_service.model.Task;
import com.example.task_service.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/add")
    public ResponseEntity<String> addTask(@RequestBody Task task,
                                          @RequestHeader("User-Id") int ManagerId) {
        boolean created = taskService.addTask(task,ManagerId);
        if (!created) {
            return ResponseEntity.badRequest().body("Not able to create the task");
        }
        return ResponseEntity.ok("Task added successfully");
    }

    @GetMapping("/getTasks")
    public ResponseEntity<List<Task>> getTask(@RequestParam(required = false) Integer userId,
                                              @RequestParam(required = false) Integer teamId,
                                              @RequestParam(required = false) String status) {
        return taskService.findTask(userId, teamId, status);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/editTasks/{id}")
    public ResponseEntity<String> updateTask(@PathVariable int id, @RequestBody Task updatedTask,
                                             @RequestHeader("User-Id") int ManagerId) {
        boolean success = taskService.updateTask(id, updatedTask, ManagerId);
        if (success) {
            return ResponseEntity.ok("Task updated successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Task not found");
        }
    }
}