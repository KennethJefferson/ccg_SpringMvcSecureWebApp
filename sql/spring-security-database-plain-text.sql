-- Spring Security Database Schema - Plain Text Passwords
-- This script creates the default Spring Security tables with plain text passwords
-- NOTE: Plain text passwords are for development/learning ONLY - never use in production!

-- Drop tables if they exist (in correct order due to foreign key constraints)
DROP TABLE IF EXISTS `authorities`;
DROP TABLE IF EXISTS `users`;

-- =============================================================================
-- TABLE: users
-- Spring Security default schema for user authentication
-- Required columns: username, password, enabled
-- =============================================================================
CREATE TABLE `users` (
    `username` VARCHAR(50) NOT NULL,
    `password` VARCHAR(68) NOT NULL,
    `enabled` TINYINT NOT NULL DEFAULT 1,
    PRIMARY KEY (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================================
-- INSERT: Sample users with plain text passwords
-- Password format: {noop}password
-- {noop} = NoOpPasswordEncoder (plain text, no encryption)
-- All users have password: ok567
-- =============================================================================
INSERT INTO `users` (`username`, `password`, `enabled`)
VALUES
    ('bob', '{noop}ok567', 1),
    ('alice', '{noop}ok567', 1),
    ('david', '{noop}ok567', 1);

-- =============================================================================
-- TABLE: authorities
-- Spring Security default schema for user roles/authorities
-- Required columns: username, authority
-- Note: Spring Security uses "authorities" as alternative term for "roles"
-- =============================================================================
CREATE TABLE `authorities` (
    `username` VARCHAR(50) NOT NULL,
    `authority` VARCHAR(50) NOT NULL,
    UNIQUE KEY `authorities_idx_1` (`username`, `authority`),
    CONSTRAINT `authorities_ibfk_1`
        FOREIGN KEY (`username`)
        REFERENCES `users` (`username`)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================================================
-- INSERT: User roles/authorities
-- Spring Security expects role names with 'ROLE_' prefix
-- Bob: HR only
-- Alice: HR and Supervisor
-- David: HR, Supervisor, and Admin (full access)
-- =============================================================================
INSERT INTO `authorities` (`username`, `authority`)
VALUES
    -- Bob has HR role only
    ('bob', 'ROLE_HR'),

    -- Alice has HR and Supervisor roles
    ('alice', 'ROLE_HR'),
    ('alice', 'ROLE_SUPERVISOR'),

    -- David has all three roles (admin, HR, supervisor)
    ('david', 'ROLE_HR'),
    ('david', 'ROLE_SUPERVISOR'),
    ('david', 'ROLE_ADMIN');

-- =============================================================================
-- VERIFICATION QUERIES (optional - uncomment to test)
-- =============================================================================
-- SELECT * FROM users;
-- SELECT * FROM authorities;
-- SELECT u.username, u.enabled, a.authority
-- FROM users u
-- JOIN authorities a ON u.username = a.username
-- ORDER BY u.username;
