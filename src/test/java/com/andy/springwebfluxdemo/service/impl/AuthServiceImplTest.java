package com.andy.springwebfluxdemo.service.impl;

import com.andy.springwebfluxdemo.common.BusinessException;
import com.andy.springwebfluxdemo.common.ErrorCode;
import com.andy.springwebfluxdemo.dto.LoginRequestDTO;
import com.andy.springwebfluxdemo.entity.User;
import com.andy.springwebfluxdemo.service.UserService;
import com.andy.springwebfluxdemo.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.when;

/**
 * Unit tests for AuthServiceImpl edge cases
 * Tests null/empty credentials and user not found scenarios
 * Requirements: 1.3
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    private LoginRequestDTO loginRequest;

    @BeforeEach
    void setUp() {
        loginRequest = new LoginRequestDTO();
    }

    /**
     * Test login with null username
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_NullUsername_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername(null);
        loginRequest.setPassword("password123");

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with empty username
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_EmptyUsername_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername("");
        loginRequest.setPassword("password123");

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with whitespace-only username
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_WhitespaceUsername_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername("   ");
        loginRequest.setPassword("password123");

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with null password
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_NullPassword_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername("testuser");
        loginRequest.setPassword(null);

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with empty password
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_EmptyPassword_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("");

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with whitespace-only password
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_WhitespacePassword_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("   ");

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with both null username and password
     * Validates: Requirements 1.3 - Missing credentials should be rejected
     */
    @Test
    void testLogin_BothNull_ShouldReturnMissingCredentialsError() {
        // Arrange
        loginRequest.setUsername(null);
        loginRequest.setPassword(null);

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.MISSING_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with user not found
     * Validates: Requirements 1.3 - Invalid credentials should be rejected
     */
    @Test
    void testLogin_UserNotFound_ShouldReturnInvalidCredentialsError() {
        // Arrange
        loginRequest.setUsername("nonexistentuser");
        loginRequest.setPassword("password123");

        when(userService.getUserByUsername("nonexistentuser"))
                .thenReturn(Mono.empty());

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectErrorMatches(throwable ->
                        throwable instanceof BusinessException &&
                        ((BusinessException) throwable).getErrorCode() == ErrorCode.INVALID_CREDENTIALS)
                .verify();
    }

    /**
     * Test login with valid credentials for comparison
     * This ensures the happy path still works
     */
    @Test
    void testLogin_ValidCredentials_ShouldReturnToken() {
        // Arrange
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("password123");

        when(userService.getUserByUsername("testuser"))
                .thenReturn(Mono.just(user));
        when(jwtUtil.generateToken(1L, "testuser"))
                .thenReturn("mock-jwt-token");

        // Act & Assert
        StepVerifier.create(authService.login(loginRequest))
                .expectNextMatches(loginVO ->
                        loginVO.getToken().equals("mock-jwt-token") &&
                        loginVO.getUserId().equals(1L) &&
                        loginVO.getUsername().equals("testuser"))
                .verifyComplete();
    }
}
