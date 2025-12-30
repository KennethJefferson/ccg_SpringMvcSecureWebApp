package com.example.springmvc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot Main Application Class
 *
 * This is the entry point for the Spring MVC Security Tutorial application.
 * It demonstrates Spring Security features including:
 * - Custom login forms
 * - User authentication with roles
 * - URL protection based on roles
 * - Logout functionality
 * - JDBC authentication with BCrypt password encryption
 *
 * @author Course Project
 * @version 1.0
 */
@SpringBootApplication
public class SecurityTutorialApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecurityTutorialApplication.class, args);
    }

}
