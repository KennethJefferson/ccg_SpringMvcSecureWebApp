package com.example.springmvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Main Application Controller
 *
 * Handles navigation to the main pages of the application:
 * - Home page (accessible to all authenticated users)
 * - Supervisors page (SUPERVISOR role required) - TODO: Chunk 2
 * - Operations page (ADMIN role required) - TODO: Chunk 2
 *
 * @author Course Project
 * @version 1.0
 */
@Controller
public class AppController {

    /**
     * Display the home page.
     *
     * This page is accessible to all authenticated users regardless of role.
     * It displays:
     * - Welcome message
     * - Logout button
     * - Links to role-restricted pages (to be added in Chunk 2)
     *
     * @return the home view name
     */
    @GetMapping("/")
    public String home() {
        return "home";
    }

    /**
     * Display the supervisors page.
     *
     * This page is restricted to users with SUPERVISOR role.
     * URL protection will be configured in AppSecurity class.
     *
     * TODO: Role-based access control will be added in Chunk 2
     *
     * @return the supervisors view name
     */
    @GetMapping("/supervisors")
    public String supervisors() {
        return "supervisors";
    }

    /**
     * Display the operations page.
     *
     * This page is restricted to users with ADMIN role.
     * URL protection will be configured in AppSecurity class.
     *
     * TODO: Role-based access control will be added in Chunk 2
     *
     * @return the operations view name
     */
    @GetMapping("/operations")
    public String operations() {
        return "operations";
    }
}
