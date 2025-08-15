package com.example.teams_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
		"com.example.common",
		"com.example.teams_service"
})
public class TeamsServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TeamsServiceApplication.class, args);
	}

}
