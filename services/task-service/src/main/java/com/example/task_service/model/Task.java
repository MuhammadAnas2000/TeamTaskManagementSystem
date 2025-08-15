package com.example.task_service.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Task {

    private int id;
    private String title;
    private String description;
    private TaskStatus status;
    private int userId;
    private int teamId;

    public Task() {}

    public Task(String title, String description,TaskStatus status, int userId, int teamId) {
        this.title = title;
        this.description = description;
        this.userId = userId;
        this.teamId = teamId;
        this.status = status;
    }
}
