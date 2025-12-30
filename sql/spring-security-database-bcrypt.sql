-- Spring Security Database Schema - BCrypt Encrypted Passwords
-- This script creates the default Spring Security tables with BCrypt encrypted passwords
-- RECOMMENDED for production use - BCrypt provides strong password hashing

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
-- INSERT: Sample users with BCrypt encrypted passwords
-- Password format: {bcrypt}$2a$...
-- {bcrypt} = BCryptPasswordEncoder (strong cryptographic hashing)
-- All users have password: ok567
-- BCrypt hash generated for "ok567" using strength 10
--
-- To generate BCrypt hashes in Java:
--   BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
--   String hashedPassword = encoder.encode("ok567");
--
-- Or online: https://bcrypt-generator.com/
-- =============================================================================
INSERT INTO `users` (`username`, `password`, `enabled`)
VALUES
    -- Password: ok567 (BCrypt encoded)
    ('bob', '{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q', 1),
    ('alice', '{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q', 1),
    ('david', '{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q', 1);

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
-- Bob: HR only (limited access)
-- Alice: HR and Supervisor (moderate access)
-- David: HR, Supervisor, and Admin (full access)
-- =============================================================================
INSERT INTO `authorities` (`username`, `authority`)
VALUES
    -- Bob has HR role only
    -- Can access: / (home page)
    ('bob', 'ROLE_HR'),

    -- Alice has HR and Supervisor roles
    -- Can access: / (home), /supervisors/**
    ('alice', 'ROLE_HR'),
    ('alice', 'ROLE_SUPERVISOR'),

    -- David has all three roles (admin, HR, supervisor)
    -- Can access: / (home), /supervisors/**, /operations/**
    ('david', 'ROLE_HR'),
    ('david', 'ROLE_SUPERVISOR'),
    ('david', 'ROLE_ADMIN');

-- =============================================================================
-- VERIFICATION QUERIES (optional - uncomment to test)
-- =============================================================================
-- SELECT * FROM users;
-- SELECT * FROM authorities;

-- Join query to see users with their roles
-- SELECT u.username, u.enabled, GROUP_CONCAT(a.authority) as roles
-- FROM users u
-- JOIN authorities a ON u.username = a.username
-- GROUP BY u.username, u.enabled
-- ORDER BY u.username;

-- =============================================================================
-- BCrypt Information:
-- - Uses Blowfish cipher
-- - Includes salt automatically (embedded in hash)
-- - Work factor (cost): 10 (default) - can be increased for more security
-- - Hash length: 60 characters
-- - Format: $2a$[cost]$[22 char salt][31 char hash]
--
-- Why BCrypt?
-- - Resistant to rainbow table attacks (unique salt per password)
-- - Adaptive - can increase work factor as hardware improves
-- - Industry standard for password storage
-- =============================================================================
