# Implementation Plan

- [x] 1. Add JWT dependencies and configuration
  - Add JJWT dependencies to pom.xml (jjwt-api, jjwt-impl, jjwt-jackson)
  - Add JWT configuration properties to application.yml (jwt.secret, jwt.expiration)
  - Add JUnit QuickCheck dependencies for property-based testing
  - _Requirements: 4.1, 4.2_

- [x] 2. Implement JwtUtil utility class
- [x] 2.1 Create JwtUtil class with token generation method
  - Implement generateToken(Long userId, String username) method
  - Sign token with secret key from configuration
  - Set expiration time from configuration
  - Include userId and username in token payload
  - _Requirements: 1.4, 1.5, 4.1_

- [ ]* 2.2 Write property test for token generation
  - **Property 3: Generated tokens have expiration**
  - **Validates: Requirements 1.5**

- [ ]* 2.3 Write property test for token claims round-trip
  - **Property 7: Token claims round-trip**
  - **Validates: Requirements 4.4**

- [x] 2.4 Implement token validation methods
  - Implement validateToken(String token) method
  - Implement isTokenExpired(String token) method
  - Verify token signature using secret key
  - Check token expiration
  - _Requirements: 4.2, 4.3_

- [ ]* 2.5 Write property test for token signature verification
  - **Property 6: Token signature verification**
  - **Validates: Requirements 4.2**

- [x] 2.6 Implement claim extraction methods
  - Implement getUserIdFromToken(String token) method
  - Implement getUsernameFromToken(String token) method
  - _Requirements: 4.4_

- [ ]* 2.7 Write unit tests for JwtUtil edge cases
  - Test null/empty token inputs
  - Test malformed tokens
  - Test expired tokens
  - _Requirements: 4.2, 4.3_

- [x] 3. Create authentication DTOs
- [x] 3.1 Create LoginRequest DTO
  - Add username and password fields
  - Add validation annotations if needed
  - _Requirements: 1.1, 1.3_

- [x] 3.2 Create LoginResponse DTO
  - Add token, userId, username, and message fields
  - _Requirements: 1.1, 1.4_

- [x] 3.3 Create ErrorResponse DTO
  - Add status, message, and timestamp fields
  - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

- [x] 4. Implement AuthService
- [x] 4.1 Create AuthService interface and implementation
  - Define login(String username, String password) method returning Mono<LoginResponse>
  - Inject UserService and JwtUtil dependencies
  - _Requirements: 1.1_

- [x] 4.2 Implement credential validation logic
  - Query user by username using UserService.getUserByUsername()
  - Wrap blocking call with Mono.defer() and Schedulers.boundedElastic()
  - Compare plain text passwords
  - Return error for invalid credentials
  - _Requirements: 1.1, 1.2, 7.1, 7.3_

- [ ]* 4.3 Write property test for valid credentials
  - **Property 1: Valid credentials produce valid tokens**
  - **Validates: Requirements 1.1, 1.4**

- [ ]* 4.4 Write property test for invalid credentials
  - **Property 2: Invalid credentials are rejected**
  - **Validates: Requirements 1.2**

- [x] 4.5 Implement token generation in login method
  - Generate JWT token using JwtUtil on successful authentication
  - Build LoginResponse with token and user information
  - _Requirements: 1.1, 1.4, 1.5_

- [ ]* 4.6 Write unit tests for AuthService edge cases
  - Test null/empty username or password
  - Test user not found scenario
  - _Requirements: 1.3_

- [x] 5. Implement AuthController
- [x] 5.1 Create AuthController with login endpoint
  - Create POST /auth/login endpoint
  - Accept LoginRequest in request body
  - Return Mono<ResponseEntity<LoginResponse>>
  - Inject AuthService dependency
  - _Requirements: 1.1_

- [x] 5.2 Implement login endpoint logic
  - Validate request has username and password
  - Call AuthService.login() method
  - Return 200 with LoginResponse on success
  - Handle errors and return appropriate status codes
  - _Requirements: 1.1, 1.3, 6.1, 6.5_

- [ ]* 5.3 Write unit tests for AuthController
  - Test successful login returns 200 with token
  - Test invalid credentials returns 401
  - Test missing credentials returns 400
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 6. Implement AuthenticationWebFilter
- [x] 6.1 Create AuthenticationWebFilter implementing WebFilter
  - Inject JwtUtil dependency
  - Implement filter(ServerWebExchange, WebFilterChain) method
  - _Requirements: 2.1, 5.1_

- [x] 6.2 Implement filter logic for token extraction and validation
  - Skip authentication for /api/auth/login endpoint
  - Extract token from Authorization header (Bearer scheme)
  - Validate token using JwtUtil
  - Add user information to reactive context on success
  - Return 401 error response on authentication failure
  - _Requirements: 2.1, 2.2, 2.3, 2.4, 2.5, 5.2, 5.3, 5.4_

- [ ]* 6.3 Write property test for valid tokens
  - **Property 5: Valid tokens allow access**
  - **Validates: Requirements 2.5**

- [ ]* 6.4 Write property test for invalid tokens
  - **Property 4: Invalid tokens are rejected**
  - **Validates: Requirements 2.2**

- [ ]* 6.5 Write unit tests for filter edge cases
  - Test request without Authorization header
  - Test request with malformed token
  - Test request with expired token
  - Test login endpoint bypasses authentication
  - _Requirements: 2.1, 2.3, 2.4_

- [x] 7. Implement error handling
- [x] 7.1 Create AuthenticationException class
  - Add statusCode and errorMessage fields
  - Create constructors for different error scenarios
  - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

- [x] 7.2 Implement global error handler
  - Create WebFlux error handler to catch AuthenticationException
  - Format error responses using ErrorResponse DTO
  - Return appropriate HTTP status codes
  - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

- [x] 7.3 Add error handling to AuthService
  - Throw AuthenticationException for invalid credentials
  - Throw AuthenticationException for missing credentials
  - Use reactive error handling (onErrorResume, onErrorReturn)
  - _Requirements: 1.2, 1.3, 6.1, 6.5_

- [x] 7.4 Add error handling to AuthenticationWebFilter
  - Return error responses for missing token
  - Return error responses for invalid token
  - Return error responses for expired token
  - _Requirements: 2.1, 2.2, 2.3, 6.2, 6.3, 6.4_

- [x] 8. Register filter in Spring configuration
- [x] 8.1 Configure AuthenticationWebFilter bean
  - Ensure filter is registered in Spring WebFlux filter chain
  - Set appropriate filter order if needed
  - _Requirements: 5.1_

- [x] 9. Checkpoint - Ensure all tests pass
  - Ensure all tests pass, ask the user if questions arise.

- [ ]* 10. Write integration tests
- [ ]* 10.1 Write end-to-end login flow test
  - Test complete flow from HTTP request to database query
  - Verify token is returned and valid
  - _Requirements: 1.1, 7.1, 7.2_

- [ ]* 10.2 Write end-to-end protected request flow test
  - Test complete flow with token validation
  - Verify request proceeds with valid token
  - Verify request is rejected with invalid token
  - _Requirements: 2.1, 2.2, 2.5_
