package com.example.springmvc.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Login Controller
 *
 * Handles login and authorization-related pages:
 * - Custom login page display
 * - Unauthorized access page (access denied)
 *
 * Note: The actual login processing (/authenticate) is handled automatically
 * by Spring Security based on the configuration in AppSecurity class.
 * No additional controller code is needed for authentication.
 *
 * @author Course Project
 * @version 1.0
 */
@Controller
public class LoginController {

    /**
     * Display the custom login page.
     *
     * This method handles GET requests to /login and returns the styled
     * Bootstrap login page. The login form submits to /authenticate which
     * is processed automatically by Spring Security.
     *
     * The login page URL must match the .loginPage() configuration
     * in the AppSecurity class SecurityFilterChain.
     *
     * @return the styled-login-page view name
     */
    @GetMapping("/login")
    public String loginPage() {
        // Return the Bootstrap styled login page
        // You can change this to "login-page" for the basic version
        return "styled-login-page";
    }

    /**
     * Display the unauthorized access page.
     *
     * This page is shown when a user tries to access a resource
     * they don't have permission for (access denied).
     *
     * TODO: Configure access denied handler in AppSecurity (Chunk 2)
     *
     * @return the unauthorized view name
     */
    @GetMapping("/unauthorized")
    public String unauthorized() {
        return "unauthorized";
    }
}
