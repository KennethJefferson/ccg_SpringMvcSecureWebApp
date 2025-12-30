# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/).

---

## [3.0.0] - 2024-12-29 (Chunk 3 - Final)

### Added
- **BCrypt Password Encryption** - Production-ready password hashing
  - BCrypt authentication flow with one-way encryption
  - Password field sized to 68 characters for BCrypt format
  - `spring-security-database-bcrypt.sql` with pre-encrypted passwords

- **Custom Table Schema Support** - Flexibility for existing databases
  - Custom `team` and `roles` tables schema
  - `customTableUserDetailsManager()` bean with custom SQL queries
  - `spring-security-database-custom-tables.sql` migration script
  - Extended user fields (first_name, last_name, email, created_at)

- **Complete Documentation**
  - `CLAUDE.md` - AI assistant context and quick reference
  - `USAGE.md` - Comprehensive usage guide
  - `CHANGELOG.md` - Version history (this file)
  - Updated `README.md` with full project documentation

### Changed
- `AppSecurity.java` - Complete rewrite with three authentication options
  - In-Memory authentication (development/testing)
  - JDBC Default authentication (production standard)
  - JDBC Custom tables authentication (legacy/custom)
- Renamed `userDetails()` to `inMemoryUserDetails()` for clarity
- Added extensive JavaDoc documentation throughout

### Security
- BCrypt passwords recommended for all production deployments
- Plain text passwords marked as development-only
- Documentation includes security best practices

---

## [2.0.0] - 2024-12-29 (Chunk 2)

### Added
- **Role-Based URL Protection** - Restrict pages by user roles
  - `/supervisors/**` requires SUPERVISOR role
  - `/operations/**` requires ADMIN role
  - Home page (`/`) accessible to all authenticated users

- **JDBC Authentication** - Database-backed user management
  - `JdbcUserDetailsManager` integration
  - Spring Security default schema (`users`, `authorities` tables)
  - `spring-security-database-plain-text.sql` for development

- **Access Denied Handling** - Custom 403 page
  - `/unauthorized` endpoint
  - `unauthorized.html` template with back navigation
  - `accessDeniedPage()` configuration in SecurityFilterChain

- **Thymeleaf Security Integration**
  - `thymeleaf-extras-springsecurity6` dependency
  - Display username and roles using `sec:` namespace
  - Conditional content based on user roles

### Changed
- `AppSecurity.java` - Added role-based request matchers
- `home.html` - Added role-based navigation links
- `pom.xml` - Added Spring Data JPA and MySQL Connector dependencies
- `application.properties` - Added database connection configuration

### Database
- Created `spring-security-database-plain-text.sql`
- Tables: `users` (username, password, enabled)
- Tables: `authorities` (username, authority)
- Sample users with ROLE_HR, ROLE_SUPERVISOR, ROLE_ADMIN

---

## [1.0.0] - 2024-12-29 (Chunk 1)

### Added
- **Project Initialization**
  - Spring Boot 3.2.0 with Java 17
  - Maven build configuration
  - Standard project structure

- **In-Memory Authentication**
  - Three demo users: Bob, Alice, David
  - Role assignments: HR, SUPERVISOR, ADMIN
  - `{noop}` prefix for plain text passwords

- **Custom Login Page**
  - `login-page.html` - Basic login form
  - `styled-login-page.html` - Bootstrap 5 styled form
  - Error message display (`?error` parameter)
  - Logout confirmation (`?logout` parameter)

- **Security Configuration**
  - `AppSecurity.java` with `@Configuration`
  - Custom login page at `/login`
  - Form authentication via `/authenticate`
  - Logout support with `.permitAll()`

- **Controllers**
  - `LoginController.java` - Handles `/login` and `/unauthorized`
  - `AppController.java` - Handles `/`, `/supervisors`, `/operations`

- **Templates**
  - `home.html` - Welcome page with logout button
  - `supervisors.html` - Supervisor-only content
  - `operations.html` - Admin-only content

### Dependencies
- spring-boot-starter-web
- spring-boot-starter-security
- spring-boot-starter-thymeleaf
- spring-boot-devtools
- spring-boot-starter-test
- spring-security-test

---

## Project Timeline

| Version | Date | Focus |
|---------|------|-------|
| 1.0.0 | 2024-12-29 | Core setup, in-memory auth, custom login |
| 2.0.0 | 2024-12-29 | Role-based protection, JDBC auth |
| 3.0.0 | 2024-12-29 | BCrypt encryption, custom tables, docs |

---

## Course Source

This project was created as part of the **"All in One! Java + Spring Boot, Spring and Hibernate"** course, specifically from the Spring MVC Security module covering lectures 232-241:

- Lecture 232: Spring MVC Security Overview
- Lecture 233: Spring MVC Security - Project Setup
- Lecture 234: Spring MVC Security - Login Configuration
- Lecture 235: Spring MVC Security - Displaying User Info
- Lecture 236: JDBC Authentication
- Lecture 237: JDBC Authentication Coding Part 1
- Lecture 238: JDBC Authentication Coding Part 2
- Lecture 239: BCrypt Encryption
- Lecture 240: BCrypt Encryption Coding
- Lecture 241: JDBC Authentication Custom Tables Coding

---

## Future Considerations

Features that could be added in future versions:

- [ ] Password reset functionality
- [ ] Account lockout after failed attempts
- [ ] Remember-me functionality
- [ ] OAuth2/SSO integration
- [ ] Two-factor authentication (2FA)
- [ ] User registration form
- [ ] Password strength validation
- [ ] CAPTCHA on login
- [ ] Security audit logging
- [ ] Role hierarchy (ADMIN > SUPERVISOR > HR)
