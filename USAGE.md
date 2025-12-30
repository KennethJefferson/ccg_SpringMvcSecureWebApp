# Usage Guide - Spring MVC Security Tutorial

This guide provides detailed instructions for using and extending the Spring MVC Security Tutorial application.

## Table of Contents

1. [Quick Start](#quick-start)
2. [Authentication Modes](#authentication-modes)
3. [Working with BCrypt Passwords](#working-with-bcrypt-passwords)
4. [Managing Users and Roles](#managing-users-and-roles)
5. [Customizing Security Rules](#customizing-security-rules)
6. [Custom Table Integration](#custom-table-integration)
7. [Testing Security Features](#testing-security-features)
8. [Production Deployment](#production-deployment)

---

## Quick Start

### 1. Database Setup

```bash
# Create database
mysql -u root -p -e "CREATE DATABASE spring_security_db;"

# Load BCrypt encrypted users (recommended)
mysql -u root -p spring_security_db < sql/spring-security-database-bcrypt.sql
```

### 2. Configure Connection

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/spring_security_db
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run Application

```bash
mvn spring-boot:run
```

### 4. Access Application

Open http://localhost:8080 and log in with:
- bob/ok567 (HR role)
- alice/ok567 (HR + SUPERVISOR)
- david/ok567 (All roles)

---

## Authentication Modes

### Option 1: JDBC Authentication (Default - Recommended)

Uses Spring Security default tables (`users`, `authorities`).

**Configuration** (already active):
```java
@Bean
public UserDetailsManager userDetailsManager(DataSource dataSource) {
    return new JdbcUserDetailsManager(dataSource);
}
```

**Required SQL Script**: `sql/spring-security-database-bcrypt.sql`

### Option 2: In-Memory Authentication

For development/testing without database.

**To Enable**:
1. Open `AppSecurity.java`
2. Comment out `@Bean` on `userDetailsManager()`
3. Uncomment `@Bean` on `inMemoryUserDetails()`

```java
@Bean  // Uncomment this
public InMemoryUserDetailsManager inMemoryUserDetails() {
    // ... user definitions
}

// @Bean  // Comment this out
public UserDetailsManager userDetailsManager(DataSource dataSource) {
    // ...
}
```

### Option 3: Custom Table Authentication

For existing database schemas that differ from Spring Security defaults.

**To Enable**:
1. Run `sql/spring-security-database-custom-tables.sql`
2. Comment out `userDetailsManager()` bean
3. Uncomment `customTableUserDetailsManager()` bean

---

## Working with BCrypt Passwords

### Understanding BCrypt Format

```
{bcrypt}$2a$10$qeS0HEh7urweMojsnwNAR.vcXJeXR1UcMRZ2WcGQl9YeuspUdgF.q
|_____| |__|  |______________________________________________|
   |      |                        |
Algorithm Cost              60-char hash
 prefix   factor
```

- **Total length**: 68 characters (8 prefix + 60 hash)
- **Password column**: Must be VARCHAR(68) or larger

### Generating BCrypt Passwords

**Method 1: Online Generator**
1. Visit https://bcrypt-generator.com/
2. Enter plain text password
3. Click "Encrypt"
4. Copy result and prefix with `{bcrypt}`

**Method 2: Java Code**
```java
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "mySecurePassword123";
        String hash = encoder.encode(password);
        System.out.println("{bcrypt}" + hash);
    }
}
```

**Method 3: Spring Boot CLI**
```bash
spring encodepassword mySecurePassword123
```

### Password Verification Process

1. User submits plain text password via login form
2. Spring Security retrieves stored hash from database
3. BCrypt re-hashes submitted password with same salt
4. Compares two hashes
5. Match = authentication success

**Important**: BCrypt is ONE-WAY - no decryption possible!

---

## Managing Users and Roles

### Add New User

```sql
-- Step 1: Generate BCrypt hash for password
-- Use https://bcrypt-generator.com/ or Java code above

-- Step 2: Insert user
INSERT INTO users (username, password, enabled) VALUES
('newuser', '{bcrypt}$2a$10$YOUR_HASH_HERE', 1);

-- Step 3: Assign roles
INSERT INTO authorities (username, authority) VALUES
('newuser', 'ROLE_HR');
```

### Add Role to Existing User

```sql
INSERT INTO authorities (username, authority) VALUES
('bob', 'ROLE_SUPERVISOR');
```

### Remove Role from User

```sql
DELETE FROM authorities
WHERE username = 'bob' AND authority = 'ROLE_SUPERVISOR';
```

### Disable User (Without Deleting)

```sql
UPDATE users SET enabled = 0 WHERE username = 'bob';
```

### Change Password

```sql
-- Generate new BCrypt hash first
UPDATE users
SET password = '{bcrypt}$2a$10$NEW_HASH_HERE'
WHERE username = 'bob';
```

### Delete User Completely

```sql
-- Authorities deleted automatically via CASCADE
DELETE FROM users WHERE username = 'bob';
```

---

## Customizing Security Rules

### Adding New Protected URL

**Step 1**: Create Controller Mapping
```java
@GetMapping("/reports")
public String reports() {
    return "reports";
}
```

**Step 2**: Add Security Rule in `AppSecurity.java`
```java
.authorizeHttpRequests(configure ->
    configure
        .requestMatchers("/reports/**").hasRole("MANAGER")  // Add this
        .requestMatchers("/operations/**").hasRole("ADMIN")
        .requestMatchers("/supervisors/**").hasRole("SUPERVISOR")
        .anyRequest().authenticated()
)
```

**Step 3**: Create Template
```html
<!-- src/main/resources/templates/reports.html -->
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head><title>Reports</title></head>
<body>
    <h1>Reports Dashboard</h1>
    <p>Only MANAGER role can see this.</p>
</body>
</html>
```

### Role Hierarchy Options

```java
// Single role required
.requestMatchers("/admin/**").hasRole("ADMIN")

// Any of multiple roles
.requestMatchers("/staff/**").hasAnyRole("HR", "SUPERVISOR", "ADMIN")

// All authenticated users
.requestMatchers("/dashboard/**").authenticated()

// Public access (no auth required)
.requestMatchers("/public/**").permitAll()

// Specific authority (not role)
.requestMatchers("/api/**").hasAuthority("API_ACCESS")
```

### Order Matters!

Rules are evaluated top-to-bottom. More specific rules should come first:

```java
.requestMatchers("/admin/super/**").hasRole("SUPER_ADMIN")  // Specific first
.requestMatchers("/admin/**").hasRole("ADMIN")              // General second
.anyRequest().authenticated()                                // Catch-all last
```

---

## Custom Table Integration

### When to Use Custom Tables

- Existing database with different schema
- Additional user fields needed (email, name, etc.)
- Different column/table names required
- Legacy system integration

### Custom Table Schema Example

```sql
-- Users table with extra fields
CREATE TABLE team (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(68) NOT NULL,
    active TINYINT DEFAULT 1,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Roles table with FK relationship
CREATE TABLE roles (
    role_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    role_name VARCHAR(50) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES team(user_id) ON DELETE CASCADE
);
```

### Required Configuration

```java
@Bean
public UserDetailsManager customTableUserDetailsManager(DataSource dataSource) {
    JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);

    // Map custom user table
    manager.setUsersByUsernameQuery(
        "SELECT username, password, active as enabled FROM team WHERE username = ?"
    );

    // Map custom roles table
    manager.setAuthoritiesByUsernameQuery(
        "SELECT t.username, r.role_name as authority " +
        "FROM team t JOIN roles r ON t.user_id = r.user_id " +
        "WHERE t.username = ?"
    );

    return manager;
}
```

---

## Testing Security Features

### Manual Testing Checklist

| Test Case | Steps | Expected Result |
|-----------|-------|-----------------|
| Login Success | Enter bob/ok567 | Redirect to home |
| Login Failure | Enter bob/wrongpw | Stay on login with error |
| Role Access | Login as bob, go to /supervisors | Redirect to /unauthorized |
| Role Access | Login as alice, go to /supervisors | Page displays |
| Logout | Click logout button | Redirect to login with message |
| Session | Close browser, reopen | Requires new login |

### Automated Testing

```java
@SpringBootTest
@AutoConfigureMockMvc
class SecurityTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginPageIsAccessible() throws Exception {
        mockMvc.perform(get("/login"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "bob", roles = "HR")
    void homePageRequiresAuth() throws Exception {
        mockMvc.perform(get("/"))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "bob", roles = "HR")
    void supervisorPageDeniedForHR() throws Exception {
        mockMvc.perform(get("/supervisors"))
            .andExpect(status().isForbidden());
    }
}
```

---

## Production Deployment

### Security Checklist

- [ ] Use BCrypt passwords (never plain text)
- [ ] Enable HTTPS
- [ ] Set secure session cookies
- [ ] Configure CSRF protection
- [ ] Set appropriate password strength requirements
- [ ] Implement account lockout after failed attempts
- [ ] Enable security logging

### Additional Production Configuration

```java
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
        // ... existing config ...

        // Session management
        .sessionManagement(session ->
            session
                .maximumSessions(1)
                .expiredUrl("/login?expired")
        )

        // Remember-me (optional)
        .rememberMe(remember ->
            remember
                .key("uniqueSecretKey")
                .tokenValiditySeconds(86400)
        )

        // HTTPS redirect (production)
        .requiresChannel(channel ->
            channel.anyRequest().requiresSecure()
        );

    return http.build();
}
```

### Environment-Specific Properties

```properties
# application-prod.properties
spring.datasource.url=jdbc:mysql://prod-db:3306/security_db
spring.datasource.username=${DB_USER}
spring.datasource.password=${DB_PASS}

# Disable debug logging
logging.level.org.springframework.security=WARN

# Session settings
server.servlet.session.timeout=30m
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true
```

---

## Additional Resources

- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [BCrypt Algorithm Details](https://en.wikipedia.org/wiki/Bcrypt)
- [Thymeleaf Security Integration](https://www.thymeleaf.org/doc/articles/springsecurity.html)
- [OWASP Authentication Cheatsheet](https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html)
