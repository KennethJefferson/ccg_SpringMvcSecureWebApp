# CLAUDE.md - Spring MVC Security Tutorial Project

## Project Overview

This is a comprehensive Spring Boot application demonstrating Spring Security features for web application protection. The project covers authentication, authorization, role-based access control, JDBC authentication, BCrypt password encryption, and custom table schemas.

## Quick Start

```bash
# Prerequisites: Java 17+, Maven 3.6+, MySQL 8.0+

# 1. Set up the database
mysql -u root -p < sql/spring-security-database-bcrypt.sql

# 2. Update database credentials in application.properties

# 3. Run the application
mvn spring-boot:run

# 4. Access at http://localhost:8080
```

## Test Credentials

| Username | Password | Roles | Access |
|----------|----------|-------|--------|
| bob | ok567 | HR | Home only |
| alice | ok567 | HR, SUPERVISOR | Home, Supervisors |
| david | ok567 | HR, SUPERVISOR, ADMIN | All pages |

## Project Structure

```
Project_SpringMvcSecureWebApp/
├── pom.xml                                    # Maven dependencies
├── sql/
│   ├── spring-security-database-plain-text.sql   # Dev (plain passwords)
│   ├── spring-security-database-bcrypt.sql       # Production (encrypted)
│   └── spring-security-database-custom-tables.sql # Custom schema
├── src/main/java/com/example/springmvc/
│   ├── SecurityTutorialApplication.java      # Main class
│   ├── controller/
│   │   ├── AppController.java                # Home, supervisors, operations
│   │   └── LoginController.java              # Login, unauthorized
│   └── security/
│       └── AppSecurity.java                  # Security configuration
└── src/main/resources/
    ├── application.properties                # Database config
    └── templates/
        ├── home.html                         # Main landing page
        ├── login-page.html                   # Basic login
        ├── styled-login-page.html            # Bootstrap login
        ├── supervisors.html                  # SUPERVISOR role page
        ├── operations.html                   # ADMIN role page
        └── unauthorized.html                 # Access denied page
```

## Key Files to Understand

### AppSecurity.java
The heart of Spring Security configuration. Contains THREE authentication options:
1. **In-Memory** - Hardcoded users for development
2. **JDBC Default** - Uses Spring Security standard tables (users, authorities)
3. **JDBC Custom** - Uses custom tables (team, roles) with custom queries

Currently configured for **JDBC Default** with BCrypt encryption.

### Security Flow
1. User requests protected URL
2. SecurityFilterChain intercepts request
3. If not authenticated, redirect to /login
4. User submits credentials to /authenticate
5. Spring Security validates against database
6. On success: redirect to original URL
7. On failure: redirect to /login?error

### Role-Based URL Protection
```
/                 → Any authenticated user
/supervisors/**   → SUPERVISOR role required
/operations/**    → ADMIN role required
/login            → Public (no auth required)
/unauthorized     → Public (access denied page)
```

## Authentication Modes

### Switch to In-Memory Auth (No Database)
In `AppSecurity.java`:
```java
@Bean  // Uncomment this
public InMemoryUserDetailsManager inMemoryUserDetails() { ... }

// @Bean  // Comment this out
public UserDetailsManager userDetailsManager(DataSource dataSource) { ... }
```

### Switch to Custom Tables
In `AppSecurity.java`:
```java
// @Bean  // Comment this out
public UserDetailsManager userDetailsManager(DataSource dataSource) { ... }

@Bean  // Uncomment this
public UserDetailsManager customTableUserDetailsManager(DataSource dataSource) { ... }
```

Then run: `sql/spring-security-database-custom-tables.sql`

## BCrypt Password Encryption

### How It Works
1. BCrypt is ONE-WAY encryption (passwords never decrypted)
2. Password format: `{bcrypt}$2a$10$...` (68 characters total)
3. Automatic salting prevents rainbow table attacks
4. Spring Security handles all encoding/verification

### Generate BCrypt Passwords
**Online:** https://bcrypt-generator.com/

**Java Code:**
```java
BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
String hash = encoder.encode("mypassword");
// Result: $2a$10$... (60 char hash)
// Store as: {bcrypt}$2a$10$...
```

## Database Setup

### Development (Plain Text)
```sql
mysql -u root -p spring_security_db < sql/spring-security-database-plain-text.sql
```

### Production (BCrypt)
```sql
mysql -u root -p spring_security_db < sql/spring-security-database-bcrypt.sql
```

### Custom Tables
```sql
mysql -u root -p spring_security_db < sql/spring-security-database-custom-tables.sql
```

## Common Tasks

### Add a New User
```sql
-- Using BCrypt (get hash from bcrypt-generator.com)
INSERT INTO users (username, password, enabled)
VALUES ('newuser', '{bcrypt}$2a$10$...', 1);

INSERT INTO authorities (username, authority)
VALUES ('newuser', 'ROLE_HR');
```

### Change User Password
```sql
UPDATE users
SET password = '{bcrypt}$2a$10$newHashHere...'
WHERE username = 'bob';
```

### Add New Role to User
```sql
INSERT INTO authorities (username, authority)
VALUES ('bob', 'ROLE_SUPERVISOR');
```

### Add New Protected URL
In `AppSecurity.java` filterChain method:
```java
.requestMatchers("/newpage/**").hasRole("NEW_ROLE")
```

## Troubleshooting

### "Invalid username or password"
- Check database connection in application.properties
- Verify user exists in database
- Ensure password has correct encoding prefix ({bcrypt} or {noop})

### "Access Denied" after login
- User lacks required role for the URL
- Check authorities table for user's roles

### Application won't start
- Verify MySQL is running
- Check database credentials
- Ensure spring_security_db exists

### BCrypt password not working
- Verify password field is 68 characters long
- Check {bcrypt} prefix is included
- Regenerate hash if needed

## Dependencies

- Spring Boot 3.2.0
- Spring Security 6
- Spring Data JPA
- Thymeleaf
- MySQL Connector
- thymeleaf-extras-springsecurity6 (for sec: namespace in templates)

## Related Documentation

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [BCrypt Algorithm](https://en.wikipedia.org/wiki/Bcrypt)
- [Thymeleaf Spring Security](https://www.thymeleaf.org/doc/articles/springsecurity.html)
