package com.example.springmvc.security;

import javax.sql.DataSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security Configuration Class
 *
 * This class configures Spring Security for the application including:
 * - Multiple authentication strategies (in-memory, JDBC, custom tables)
 * - Custom login page configuration with Bootstrap styling
 * - Role-based URL authorization (HR, SUPERVISOR, ADMIN)
 * - Logout support with confirmation messages
 * - BCrypt password encryption for production security
 *
 * Security Terms:
 * - Authentication: Checking user ID and password against stored credentials
 * - Authorization: Checking if user has an authorized role for a resource
 * - Authorities: Spring Security term for roles (e.g., ROLE_HR, ROLE_ADMIN)
 *
 * Password Encoding:
 * - {noop} = No operation (plain text passwords) - for development only
 * - {bcrypt} = BCrypt password hashing (production recommended)
 *   - BCrypt is a one-way encryption algorithm
 *   - Passwords are NEVER decrypted; comparison happens via hashing
 *   - BCrypt includes automatic salt for rainbow table resistance
 *   - Password field requires 68 characters ({bcrypt} = 8 chars + 60 char hash)
 *
 * Authentication Modes (select by uncommenting appropriate bean):
 * - inMemoryUserDetails(): Uses hardcoded users (development/testing)
 * - userDetailsManager(): Uses Spring Security default tables (users, authorities)
 * - customTableUserDetailsManager(): Uses custom tables (team, roles)
 *
 * @author Course Project
 * @version 3.0 (Final - Complete JDBC + BCrypt + Custom Tables)
 */
@Configuration
@EnableWebSecurity
public class AppSecurity {

    // =========================================================================
    // OPTION 1: In-Memory Authentication (Development/Testing)
    // =========================================================================

    /**
     * Configure in-memory user details with predefined users and roles.
     *
     * WHEN TO USE: Development, testing, or when database is not available.
     *
     * Users defined:
     * - Bob: HR role only (can access /)
     * - Alice: HR and SUPERVISOR roles (can access /, /supervisors)
     * - David: HR, SUPERVISOR, and ADMIN roles (can access all pages)
     *
     * Note: Using {noop} prefix means passwords are stored as plain text.
     * This is for demonstration purposes only. In production, use {bcrypt}.
     *
     * To enable: Uncomment @Bean annotation and comment out JDBC beans
     *
     * @return InMemoryUserDetailsManager with configured users
     */
    // @Bean  // Uncomment to use in-memory authentication (comment out JDBC bean)
    public InMemoryUserDetailsManager inMemoryUserDetails() {
        // Create Bob with HR role only
        UserDetails bob = User.builder()
                .username("bob")
                .password("{noop}ok567")
                .roles("HR")
                .build();

        // Create Alice with HR and SUPERVISOR roles
        UserDetails alice = User.builder()
                .username("alice")
                .password("{noop}ok567")
                .roles("HR", "SUPERVISOR")
                .build();

        // Create David with HR, SUPERVISOR, and ADMIN roles
        UserDetails david = User.builder()
                .username("david")
                .password("{noop}ok567")
                .roles("HR", "SUPERVISOR", "ADMIN")
                .build();

        // Return in-memory user details manager with all users
        return new InMemoryUserDetailsManager(bob, alice, david);
    }

    // =========================================================================
    // OPTION 2: JDBC Authentication with Default Spring Security Tables
    // =========================================================================

    /**
     * Configure JDBC authentication using Spring Security default schema.
     *
     * WHEN TO USE: Production environments using the default users and
     * authorities tables with BCrypt encrypted passwords.
     *
     * Required Database Tables (exact names and columns):
     *
     * TABLE: users
     *   - username VARCHAR(50) PRIMARY KEY
     *   - password VARCHAR(68) NOT NULL  -- 68 chars for {bcrypt} + hash
     *   - enabled TINYINT NOT NULL
     *
     * TABLE: authorities
     *   - username VARCHAR(50) NOT NULL
     *   - authority VARCHAR(50) NOT NULL
     *   - UNIQUE(username, authority)
     *   - FOREIGN KEY (username) REFERENCES users(username)
     *
     * Spring Security handles all JDBC code automatically when using
     * the predefined table schema. No custom queries needed.
     *
     * SQL Scripts:
     *   - sql/spring-security-database-plain-text.sql (development)
     *   - sql/spring-security-database-bcrypt.sql (production - RECOMMENDED)
     *
     * BCrypt Authentication Flow:
     * 1. User enters plain text password in login form
     * 2. Spring Security retrieves encrypted password from database
     * 3. Spring Security reads the {bcrypt} algorithm ID
     * 4. Spring Security encrypts the plain text password from form
     * 5. Spring Security compares two encrypted values
     * 6. If match, authentication succeeds; if not, login fails
     *
     * Note: BCrypt is ONE-WAY encryption - passwords are never decrypted!
     *
     * @param dataSource the injected DataSource (auto-configured by Spring Boot)
     * @return UserDetailsManager configured for JDBC authentication
     */
    @Bean
    public UserDetailsManager userDetailsManager(DataSource dataSource) {
        // Create JDBC user details manager with data source
        // Spring Security will automatically:
        // 1. Query users table for username, password, enabled
        // 2. Query authorities table for username, authority (roles)
        // 3. Handle password encoding/verification (BCrypt, noop, etc.)
        JdbcUserDetailsManager userDetailsManager = new JdbcUserDetailsManager(dataSource);

        // Return the manager - Spring handles all JDBC operations
        return userDetailsManager;
    }

    // =========================================================================
    // OPTION 3: JDBC Authentication with Custom Tables
    // =========================================================================

    /**
     * Configure JDBC authentication using custom database tables.
     *
     * WHEN TO USE: When your project has existing tables that do not match
     * the Spring Security default schema (users, authorities).
     *
     * Custom Table Schema (example):
     *
     * TABLE: team (replaces users)
     *   - user_id INT AUTO_INCREMENT PRIMARY KEY
     *   - username VARCHAR(50) NOT NULL UNIQUE
     *   - password VARCHAR(68) NOT NULL
     *   - active TINYINT NOT NULL (replaces enabled)
     *   - first_name, last_name, email (optional additional fields)
     *
     * TABLE: roles (replaces authorities)
     *   - role_id INT AUTO_INCREMENT PRIMARY KEY
     *   - user_id INT NOT NULL
     *   - role_name VARCHAR(50) NOT NULL
     *   - FOREIGN KEY (user_id) REFERENCES team(user_id)
     *
     * IMPORTANT: When using custom tables, YOU must:
     * 1. Define the SQL query to find users by username
     * 2. Define the SQL query to find authorities by username
     *
     * SQL Script: sql/spring-security-database-custom-tables.sql
     *
     * To enable: Uncomment @Bean, comment out userDetailsManager() bean above
     *
     * @param dataSource the injected DataSource (auto-configured by Spring Boot)
     * @return UserDetailsManager configured for custom table JDBC authentication
     */
    // @Bean  // Uncomment to use custom tables (comment out userDetailsManager bean)
    public UserDetailsManager customTableUserDetailsManager(DataSource dataSource) {
        // Create JDBC user details manager
        JdbcUserDetailsManager userDetailsManager = new JdbcUserDetailsManager(dataSource);

        // =====================================================================
        // Custom Query: Find user by username
        // =====================================================================
        // SELECT: username, password, enabled/active status
        // FROM: your custom user table
        // WHERE: username matches the login form input
        //
        // The "?" placeholder is replaced with the username from login form
        // Column order MUST be: username, password, enabled
        userDetailsManager.setUsersByUsernameQuery(
            "SELECT username, password, active as enabled FROM team WHERE username = ?"
        );

        // =====================================================================
        // Custom Query: Find authorities/roles by username
        // =====================================================================
        // SELECT: username, role/authority name
        // FROM: join user table with roles table
        // WHERE: username matches the login form input
        //
        // Column order MUST be: username, authority
        userDetailsManager.setAuthoritiesByUsernameQuery(
            "SELECT t.username, r.role_name as authority " +
            "FROM team t " +
            "JOIN roles r ON t.user_id = r.user_id " +
            "WHERE t.username = ?"
        );

        return userDetailsManager;
    }

    // =========================================================================
    // Security Filter Chain Configuration
    // =========================================================================

    /**
     * Configure the Security Filter Chain for HTTP requests.
     *
     * This method configures:
     * - Role-based URL authorization (HR, SUPERVISOR, ADMIN)
     * - Custom login page (/login) with styled Bootstrap form
     * - Login processing URL (/authenticate)
     * - Logout support with redirect to login page
     * - Custom access denied page (/unauthorized)
     *
     * The Security Filter Chain intercepts all HTTP requests and applies
     * security rules before allowing access to protected resources.
     *
     * URL Security Matrix:
     * | URL              | Required Role     |
     * |------------------|-------------------|
     * | /                | Any authenticated |
     * | /supervisors/**  | SUPERVISOR        |
     * | /operations/**   | ADMIN             |
     * | /login           | Public            |
     * | /unauthorized    | Public            |
     *
     * @param http HttpSecurity to configure
     * @return SecurityFilterChain with configured security rules
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // =====================================================================
            // Configure authorization for HTTP requests
            // =====================================================================
            .authorizeHttpRequests(configure ->
                configure
                    // Role-based URL protection (order matters - most specific first)

                    // Operations pages require ADMIN role
                    .requestMatchers("/operations/**").hasRole("ADMIN")

                    // Supervisors pages require SUPERVISOR role
                    .requestMatchers("/supervisors/**").hasRole("SUPERVISOR")

                    // Any other request must be authenticated (any role)
                    .anyRequest().authenticated()
            )

            // =====================================================================
            // Configure custom login form
            // =====================================================================
            .formLogin(form ->
                form
                    // Custom login page URL (mapped to LoginController)
                    // Uses styled-login-page.html with Bootstrap
                    .loginPage("/login")

                    // URL where form data is submitted for authentication
                    // Spring Security handles this automatically
                    // Form must POST to this URL with username and password fields
                    .loginProcessingUrl("/authenticate")

                    // Allow all users to see login page (no authentication required)
                    .permitAll()
            )

            // =====================================================================
            // Configure logout support
            // =====================================================================
            .logout(logout ->
                logout
                    // Allow all users to access logout
                    .permitAll()
            )

            // =====================================================================
            // Configure access denied (403) handling
            // =====================================================================
            .exceptionHandling(exception ->
                exception
                    // Custom page for access denied errors
                    // Shown when user is authenticated but lacks required role
                    .accessDeniedPage("/unauthorized")
            );

        return http.build();
    }
}
