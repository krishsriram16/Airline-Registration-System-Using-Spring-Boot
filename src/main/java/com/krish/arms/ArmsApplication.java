package com.krish.arms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

// ArmsApplication.java
// This is the main entry point for the Airline Reservation Management System (ARMS) Spring Boot application.
// It configures component scanning, JPA repositories, and entity scanning for the project.
// Running this class will start the entire backend server.

@SpringBootApplication
@EnableWebSecurity
@EnableJpaRepositories(basePackages = "com.krish.arms.repo")
@EntityScan(basePackages = "com.krish.arms.entity")
public class ArmsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArmsApplication.class, args);
    }
}
