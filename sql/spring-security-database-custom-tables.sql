-- Spring Security Database Schema - Custom Tables
-- This script creates custom database tables (team, roles) with BCrypt encryption
-- Use this when you need custom table/column names different from Spring Security defaults
-- NOTE: Custom tables require additional Java configuration to map to Spring Security

-- Drop tables if they exist (in correct order due to foreign key constraints)
DROP TABLE IF EXISTS `roles`;
DROP TABLE IF EXISTS `team`;

-- =============================================================================
-- TABLE: team (custom user table - replaces 'users')
-- Custom schema for user authentication
-- Maps to Spring Security's UserDetails
-- =============================================================================
CREATE TABLE `team` (
    `user_id` INT NOT NULL AUTO_INCREMENT,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(68) NOT NULL,
    `active` TINYINT NOT NULL DEFAULT 1,
    `first_name` VARCHAR(50),
    `last_name` VARCHAR(50),
    `email` VARCHAR(100),
    `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`user_id`),
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================================
-- INSERT: Sample team members with BCrypt encrypted passwords
-- Password format: {bcrypt}$2a$...
-- All users have password: ok567
-- =============================================================================
INSERT INTO `team` (`username`, `password`, `active`, `first_name`, `last_name`, `email`)
VALUES
    -- Bob - HR department member
    ('bob', '{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q', 1,
     'Bob', 'Smith', 'bob.smith@company.com'),

    -- Alice - HR and Supervisor
    ('alice', '{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q', 1,
     'Alice', 'Johnson', 'alice.johnson@company.com'),

    -- David - Admin with full access
    ('david', '{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q', 1,
     'David', 'Williams', 'david.williams@company.com');

-- =============================================================================
-- TABLE: roles (custom authorities table - replaces 'authorities')
-- Custom schema for user roles/permissions
-- Maps to Spring Security's GrantedAuthority
-- =============================================================================
CREATE TABLE `roles` (
    `role_id` INT NOT NULL AUTO_INCREMENT,
    `user_id` INT NOT NULL,
    `role_name` VARCHAR(50) NOT NULL,
    PRIMARY KEY (`role_id`),
    UNIQUE KEY `roles_idx_1` (`user_id`, `role_name`),
    CONSTRAINT `roles_ibfk_1`
        FOREIGN KEY (`user_id`)
        REFERENCES `team` (`user_id`)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================================
-- INSERT: User roles
-- Spring Security expects role names with 'ROLE_' prefix
-- =============================================================================
INSERT INTO `roles` (`user_id`, `role_name`)
VALUES
    -- Bob (user_id=1) has HR role only
    (1, 'ROLE_HR'),

    -- Alice (user_id=2) has HR and Supervisor roles
    (2, 'ROLE_HR'),
    (2, 'ROLE_SUPERVISOR'),

    -- David (user_id=3) has all three roles
    (3, 'ROLE_HR'),
    (3, 'ROLE_SUPERVISOR'),
    (3, 'ROLE_ADMIN');

-- =============================================================================
-- CUSTOM QUERIES FOR SPRING SECURITY CONFIGURATION
-- When using custom tables, you need to provide these queries in your
-- Spring Security configuration (UserDetailsService or JdbcAuthentication)
-- =============================================================================

-- Query to find user by username (for authentication)
-- SELECT username, password, active as enabled FROM team WHERE username = ?

-- Query to find authorities/roles by username
-- SELECT t.username, r.role_name as authority
-- FROM team t
-- JOIN roles r ON t.user_id = r.user_id
-- WHERE t.username = ?

-- =============================================================================
-- Example Spring Security Configuration for Custom Tables:
--
-- @Bean
-- public UserDetailsManager userDetailsManager(DataSource dataSource) {
--     JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
--
--     // Custom query to find user
--     manager.setUsersByUsernameQuery(
--         "SELECT username, password, active FROM team WHERE username = ?"
--     );
--
--     // Custom query to find authorities/roles
--     manager.setAuthoritiesByUsernameQuery(
--         "SELECT t.username, r.role_name " +
--         "FROM team t " +
--         "JOIN roles r ON t.user_id = r.user_id " +
--         "WHERE t.username = ?"
--     );
--
--     return manager;
-- }
-- =============================================================================

-- =============================================================================
-- VERIFICATION QUERIES
-- =============================================================================
-- Show all team members
-- SELECT * FROM team;

-- Show all roles
-- SELECT * FROM roles;

-- Join query to see team members with their roles
-- SELECT t.user_id, t.username, t.first_name, t.last_name, t.email, t.active,
--        GROUP_CONCAT(r.role_name) as roles
-- FROM team t
-- JOIN roles r ON t.user_id = r.user_id
-- GROUP BY t.user_id, t.username, t.first_name, t.last_name, t.email, t.active
-- ORDER BY t.username;

-- =============================================================================
-- ADDITIONAL OPTIONAL TABLES
-- These can extend your security model
-- =============================================================================

-- Permissions table (for fine-grained access control)
-- CREATE TABLE `permissions` (
--     `permission_id` INT NOT NULL AUTO_INCREMENT,
--     `permission_name` VARCHAR(50) NOT NULL UNIQUE,
--     `description` VARCHAR(255),
--     PRIMARY KEY (`permission_id`)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Role-Permission mapping (many-to-many)
-- CREATE TABLE `role_permissions` (
--     `role_id` INT NOT NULL,
--     `permission_id` INT NOT NULL,
--     PRIMARY KEY (`role_id`, `permission_id`),
--     FOREIGN KEY (`role_id`) REFERENCES `roles`(`role_id`),
--     FOREIGN KEY (`permission_id`) REFERENCES `permissions`(`permission_id`)
-- ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
