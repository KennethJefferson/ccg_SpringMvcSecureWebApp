# Spring MVC Security Tutorial Project

A comprehensive Spring Boot application demonstrating Spring Security features including custom login forms, role-based authentication, URL protection, JDBC authentication with BCrypt encryption, and custom database table schemas.

## Features

- **Custom Login Page** - Bootstrap-styled login form with error/logout message support
- **Multiple Authentication Strategies** - In-memory, JDBC default, and JDBC custom tables
- **Role-Based Access Control** - URL protection based on user roles (HR, SUPERVISOR, ADMIN)
- **Logout Functionality** - Secure session termination with confirmation message
- **Access Denied Handling** - Custom unauthorized page for denied access attempts
- **JDBC Authentication** - Database-backed user authentication with Spring Security default schema
- **BCrypt Password Encryption** - Secure one-way password hashing for production use
- **Custom Table Support** - Flexibility to use your own database schema

## Tech Stack

- Java 17
- Spring Boot 3.2.0
- Spring MVC
- Spring Security 6
- Thymeleaf Template Engine
- Bootstrap 5
- MySQL Database
- Maven

## Demo Users

| Username | Password | Roles | Access Level |
|----------|----------|-------|--------------|
| bob | ok567 | HR | Home page only |
| alice | ok567 | HR, SUPERVISOR | Home, Supervisors |
| david | ok567 | HR, SUPERVISOR, ADMIN | All pages |

## Project Structure

Project_SpringMvcSecureWebApp/
- pom.xml                                    - Maven dependencies
- README.md                                  - This file
- CLAUDE.md                                  - AI assistant context
- USAGE.md                                   - Usage guide
- CHANGELOG.md                               - Version history
- sql/
  - spring-security-database-plain-text.sql   - Development (plain passwords)
  - spring-security-database-bcrypt.sql       - Production (BCrypt encrypted)
  - spring-security-database-custom-tables.sql - Custom schema example
- src/main/
  - java/com/example/springmvc/
    - SecurityTutorialApplication.java       - Main application class
    - controller/
      - AppController.java                   - Home, supervisors, operations
      - LoginController.java                 - Login and unauthorized pages
    - security/
      - AppSecurity.java                     - Security configuration (3 options)
  - resources/
    - application.properties                 - Database and app configuration
    - templates/
      - home.html                            - Home page with logout
      - login-page.html                      - Basic login page
      - styled-login-page.html               - Bootstrap login page
      - supervisors.html                     - SUPERVISOR role page
      - operations.html                      - ADMIN role page
      - unauthorized.html                    - Access denied page

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+ (for JDBC authentication)

### Database Setup

1. Create the database:
   CREATE DATABASE spring_security_db;

2. Run the appropriate SQL script:

For Production (BCrypt - Recommended):
   mysql -u root -p spring_security_db < sql/spring-security-database-bcrypt.sql

For Development (Plain Text):
   mysql -u root -p spring_security_db < sql/spring-security-database-plain-text.sql

For Custom Tables:
   mysql -u root -p spring_security_db < sql/spring-security-database-custom-tables.sql

3. Update application.properties with your MySQL credentials

### Running the Application

   mvn spring-boot:run

Open browser to http://localhost:8080

### Testing Login

1. Access http://localhost:8080 - redirects to login page
2. Enter credentials (e.g., bob/ok567)
3. View home page with user info and logout button
4. Test navigation links based on roles:
   - Bob can only access Home
   - Alice can access Home and Supervisors
   - David can access all pages

## Security Configuration

### Authentication Strategies

The project supports three authentication modes. Edit AppSecurity.java to switch:

| Mode | Bean Method | Use Case |
|------|-------------|----------|
| In-Memory | inMemoryUserDetails() | Development, testing |
| JDBC Default | userDetailsManager() | Production with standard schema |
| JDBC Custom | customTableUserDetailsManager() | Custom database schema |

### URL Security Matrix

| URL | Required Role | Description |
|-----|---------------|-------------|
| / | Any authenticated | Home page |
| /supervisors/** | SUPERVISOR | Supervisor-only content |
| /operations/** | ADMIN | Admin-only content |
| /login | Public | Login form |
| /unauthorized | Public | Access denied page |

## Key Concepts

### Password Encoding

| Algorithm | Format | Use Case |
|-----------|--------|----------|
| {noop} | Plain text | Development ONLY |
| {bcrypt} | BCrypt hash (68 chars) | Production |

### BCrypt Authentication Flow

1. User enters plain text password
2. Spring Security retrieves encrypted password from DB
3. Spring Security encrypts submitted password with BCrypt
4. Compares two encrypted values
5. Match = login success, No match = login failure

Note: BCrypt is ONE-WAY encryption - passwords are NEVER decrypted!

## SQL Scripts

### spring-security-database-plain-text.sql
- Uses {noop} prefix (plain text passwords)
- For development/learning only

### spring-security-database-bcrypt.sql (Recommended)
- Uses {bcrypt} prefix (hashed passwords)
- Production-ready security

### spring-security-database-custom-tables.sql
- Custom schema: team and roles tables
- Additional fields (first_name, email, etc.)

## Troubleshooting

| Problem | Solution |
|---------|----------|
| Invalid username or password | Check DB connection, verify user exists |
| Access Denied after login | User lacks required role - check authorities table |
| Application wont start | Verify MySQL running, check credentials |
| BCrypt not working | Check 68-char field length, verify {bcrypt} prefix |

## Course Progress

- [x] Chunk 1: Project setup, in-memory auth, custom login, logout
- [x] Chunk 2: Role-based URL protection, JDBC authentication, access denied
- [x] Chunk 3: BCrypt encryption, custom table schema, documentation

## License

This project is for educational purposes as part of the Spring Boot course.
