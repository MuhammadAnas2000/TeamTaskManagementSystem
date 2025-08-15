package com.example.security_service.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserDto {

    private int id;
    private String name;
    private String password;
    private String role;
}
