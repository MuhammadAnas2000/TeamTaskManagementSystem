package com.example.user_service.model;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class User {

    private int id;
    private String name;
    private String email;
    private String role;
    private String password;
    private int teamId;
    public User() {}

    public User(String name, String email, String role,String password,int teamId) {
        this.name = name;
        this.email = email;
        this.role = role;
        this.password = password;
        this.teamId = teamId;
    }
}
