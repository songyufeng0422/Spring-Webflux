# User Authentication System Design

## Overview

This design document outlines the implementation of a JWT-based authentication system for the Spring WebFlux Demo application. The system will provide secure user authentication through username/password credentials, generate JWT tokens for authenticated sessions, and enforce token-based authorization on all protected API endpoints. The design follows reactive programming patterns to maintain non-blocking behavior throughout the authentication pipeline.

The authentication system integrates with the existing User entity and UserService, extending the application with new components including an AuthService for authentication logic, a JwtUtil for token operations, an AuthController for the login endpoint, and a WebFilter for request interception and token validation.

## Architecture

### High-Level Architecture

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       │ POST /api/auth/login (username, password)
       ▼
┌─────────────────────────────────────────┐
│      AuthController (Reactive)          │
│  - Receives login credentials           │
│  - Returns JWT token + user info        │
└──────┬──────────────────────────────────┘
       │
       │ Mono<User>
       ▼
┌─────────────────────────────────────────┐
│      AuthService (Reactive)             │
│  - Validates credentials                │
│  - Generates JWT token                  │
│  - Wraps blocking UserService calls     │
└──────┬──────────────────────────────────┘
       │
       │ Mono.defer + boundedElastic
       ▼
┌─────────────────────────────────────────┐
│      UserService (Existing)             │
│  - getUserByUsername()                  │
│  - Wraps blocking MyBatis calls         │
└──────┬──────────────────────────────────┘
       │
       ▼
┌─────────────────────────────────────────┐
│      UserMapper (MyBatis-Plus)          │
│  - Database queries                     │
└─────────────────────────────────────────┘


┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       │ GET /api/users (Authorization: Bearer <token>)
       ▼
┌─────────────────────────────────────────┐
│   AuthenticationWebFilter               │
│  - Intercepts all requests              │
│  - Validates JWT token                  │
│  - Adds user context to reactive chain  │
└──────┬──────────────────────────────────┘
       │
       │ Valid token → Continue
       │ Invalid token → 401 Response
       ▼
┌─────────────────────────────────────────┐
│      UserController                     │
│  - Protected endpoint                   │
│  - Accesses user context                │
└─────────────────────────────────────────┘
```

### Component Interaction Flow

1. **Login Flow**:
   - Client sends POST request to `/api/auth/login` with username and password
   - AuthController receives request and delegates to AuthService
   - AuthService queries UserService to find user by username
   - AuthService validates password (plain text comparison initially)
   - AuthService generates JWT token using JwtUtil
   - AuthController returns token and user information to client

2. **Protected Request Flow**:
   - Client sends request to protected endpoint with Authorization header
   - AuthenticationWebFilter intercepts request
   - Filter extracts and validates JWT token using JwtUtil
   - Filter adds user information to reactive context
   - Request proceeds to controller with authenticated user context
   - Controller processes request with access to user information

3. **Authentication Failure Flow**:
   - Invalid credentials → AuthService returns error → 401 response
   - Missing token → Filter returns 401 response immediately
   - Invalid/expired token → Filter returns 401 response immediately

## Components and Interfaces

### 1. JwtUtil (Utility Class)

**Purpose**: Centralized JWT token generation and validation logic.

**Key Methods**:
```java
public class JwtUtil {
    // Generate JWT token from user information
    public String generateToken(Long userId, String username);

    // Validate token and return true if valid
    public boolean validateToken(String token);

    // Extract user ID from token
    public Long getUserIdFromToken(String token);

    // Extract username from token
    public String getUsernameFromToken(String token);

    // Check if token is expired
    public boolean isTokenExpired(String token);
}
```

**Configuration Properties**:
- `jwt.secret`: Secret key for signing tokens (stored in application.yml)
- `jwt.expiration`: Token expiration time in milliseconds (e.g., 86400000 for 24 hours)

**Dependencies**:
- `io.jsonwebtoken:jjwt-api` - JWT API
- `io.jsonwebtoken:jjwt-impl` - JWT implementation
- `io.jsonwebtoken:jjwt-jackson` - JWT Jackson integration

### 2. AuthService (Service Layer)

**Purpose**: Handle authentication business logic.

**Interface**:
```java
public interface AuthService {
    // Authenticate user and return token with user info
    Mono<LoginResponse> login(String username, String password);

    // Validate credentials (used internally)
    Mono<User> validateCredentials(String username, String password);
}
```

**Implementation Details**:
- Uses existing UserService to query user by username
- Wraps blocking operations with `Mono.defer()` and `Schedulers.boundedElastic()`
- Validates password by direct string comparison (plain text initially)
- Generates JWT token using JwtUtil
- Returns LoginResponse containing token and user information

### 3. AuthController (Controller Layer)

**Purpose**: Expose authentication endpoints.

**Endpoints**:
```java
@RestController
@RequestMapping("/auth")
public class AuthController {

    @PostMapping("/login")
    public Mono<ResponseEntity<LoginResponse>> login(@RequestBody LoginRequest request);
}
```

**Request/Response Models**:
```java
// Login request
public class LoginRequest {
    private String username;
    private String password;
}

// Login response
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String message;
}
```

### 4. AuthenticationWebFilter (Filter Layer)

**Purpose**: Intercept requests and validate JWT tokens.

**Implementation**:
```java
@Component
public class AuthenticationWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain);
}
```

**Behavior**:
- Intercepts all incoming requests
- Skips authentication for `/api/auth/login` endpoint
- Extracts JWT token from Authorization header (Bearer scheme)
- Validates token using JwtUtil
- Adds user information to reactive context on success
- Returns 401 error response on authentication failure
- Maintains reactive non-blocking behavior

### 5. AuthenticationException (Exception Handling)

**Purpose**: Custom exception for authentication errors.

**Implementation**:
```java
public class AuthenticationException extends RuntimeException {
    private final int statusCode;
    private final String errorMessage;

    // Constructors for different error scenarios
}
```

**Error Scenarios**:
- Invalid credentials (401)
- Missing token (401)
- Invalid token (401)
- Expired token (401)
- Missing credentials (400)

## Data Models

### Existing User Entity

The existing User entity will be used without modification:

```java
@Data
@TableName("user")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String username;
    private String password;  // Plain text initially, encrypted in future
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

### New DTOs

**LoginRequest**:
```java
public class LoginRequest {
    private String username;
    private String password;
}
```

**LoginResponse**:
```java
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String message;
}
```

**ErrorResponse**:
```java
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
}
```

### JWT Token Structure

**Header**:
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload**:
```json
{
  "userId": 123,
  "username": "john_doe",
  "iat": 1234567890,
  "exp": 1234654290
}
```

**Signature**: HMACSHA256(base64UrlEncode(header) + "." + base64UrlEncode(payload), secret)

Correctness Properties
A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.

Property 1: Valid credentials produce valid tokens
For any user in the database, when logging in with correct username and password, the system should return a JWT token that contains the user's ID and username in its payload.

Validates: Requirements 1.1, 1.4

Property 2: Invalid credentials are rejected
For any username and password combination that does not match a user in the database, the login attempt should be rejected with an authentication error.

Validates: Requirements 1.2

Property 3: Generated tokens have expiration
For any JWT token generated by the system, the token should contain a valid expiration claim that is set to a future time.

Validates: Requirements 1.5

Property 4: Invalid tokens are rejected
For any malformed or incorrectly signed JWT token, the authentication filter should reject the request with an authentication error.

Validates: Requirements 2.2

Property 5: Valid tokens allow access
For any valid JWT token that has not expired, requests to protected endpoints should be allowed to proceed through the authentication filter.

Validates: Requirements 2.5

Property 6: Token signature verification
For any JWT token, if the signature is modified or does not match the secret key, the validation should fail.

Validates: Requirements 4.2

Property 7: Token claims round-trip
For any user ID and username used to generate a JWT token, extracting the claims from that token should return the same user ID and username.

Validates: Requirements 4.4

Error Handling
Error Response Structure
All authentication errors will return a consistent JSON structure:

{
  "status": 401,
  "message": "Error description",
  "timestamp": "2024-12-03T10:30:00"
}
Error Scenarios and Responses
Invalid Credentials (Requirements 6.1)

Status Code: 401
Message: "Invalid username or password"
Trigger: Username not found or password mismatch
Missing Token (Requirements 6.2)

Status Code: 401
Message: "Authentication token required"
Trigger: No Authorization header present
Invalid Token (Requirements 6.3)

Status Code: 401
Message: "Invalid authentication token"
Trigger: Malformed token or signature verification failure
Expired Token (Requirements 6.4)

Status Code: 401
Message: "Authentication token expired"
Trigger: Token expiration time has passed
Missing Credentials (Requirements 6.5)

Status Code: 400
Message: "Username and password required"
Trigger: Null or empty username/password in login request
Exception Handling Strategy
AuthenticationException: Custom runtime exception for all authentication failures
Global Error Handler: WebFlux error handler to catch exceptions and format responses
Reactive Error Handling: Use onErrorResume() and onErrorReturn() for reactive error propagation
Logging: Log all authentication failures with appropriate context for security monitoring
Testing Strategy
Unit Testing
Unit tests will verify specific examples and edge cases:

JwtUtil Tests:

Test token generation with valid user data
Test token validation with valid/invalid tokens
Test claim extraction from tokens
Test expiration checking
Edge case: null or empty inputs
Edge case: expired tokens
AuthService Tests:

Test successful login with valid credentials
Test login failure with invalid credentials
Edge case: null or empty username/password
Edge case: user not found
AuthController Tests:

Test login endpoint with valid request
Test login endpoint with invalid request
Test response structure and status codes
AuthenticationWebFilter Tests:

Test filter allows login endpoint without token
Edge case: request without Authorization header
Edge case: request with malformed token
Edge case: request with expired token
Test filter adds user context for valid tokens
Property-Based Testing
Property-based tests will verify universal properties across many inputs using JUnit QuickCheck (Java property-based testing library):

Each property-based test will run a minimum of 100 iterations
Each test will be tagged with a comment referencing the design document property
Tag format: // Feature: user-authentication, Property {number}: {property_text}
Property Tests to Implement:

Property 1 Test: For randomly generated valid users, login should always return a token with correct user info
Property 2 Test: For randomly generated invalid credentials, login should always be rejected
Property 3 Test: For any generated token, it should always have a future expiration time
Property 4 Test: For randomly corrupted tokens, validation should always fail
Property 5 Test: For any valid token, protected endpoints should allow access
Property 6 Test: For any token with modified signature, validation should fail
Property 7 Test: For any user data, generating a token then extracting claims should return the same data
Integration Testing
Integration tests will verify end-to-end flows:

Complete login flow from HTTP request to database query
Complete protected request flow with token validation
Filter integration with Spring WebFlux pipeline
Database integration with existing UserService
Testing Dependencies
Add to pom.xml:

<dependency>
    <groupId>com.pholser</groupId>
    <artifactId>junit-quickcheck-core</artifactId>
    <version>1.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>com.pholser</groupId>
    <artifactId>junit-quickcheck-generators</artifactId>
    <version>1.0</version>
    <scope>test</scope>
</dependency>
Test Coverage Goals
Unit test coverage: 80%+ for all authentication components
Property tests: All 7 correctness properties implemented
Integration tests: All critical user flows covered
That's the complete design document! Once you've manually added these sections to the design.md file, let me know and I'll ask for your approval to proceed to the tasks document.
