package com.example.teams_service.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Team {

    private int id;
    private String name;
    private String description;

    public Team() {}

    public Team(int id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
}
