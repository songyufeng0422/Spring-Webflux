package com.example.springwebfluxdemo.service.impl;

import com.example.springwebfluxdemo.common.BusinessException;
import com.example.springwebfluxdemo.common.ErrorCode;
import com.example.springwebfluxdemo.dto.LoginRequestDTO;
import com.example.springwebfluxdemo.service.AuthService;
import com.example.springwebfluxdemo.service.UserService;
import com.example.springwebfluxdemo.util.JwtUtil;
import com.example.springwebfluxdemo.vo.LoginVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

/**
 * Authentication service implementation
 * Handles user authentication and JWT token generation
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public Mono<LoginVO> login(LoginRequestDTO loginRequest) {
        String username = loginRequest.getUsername();
        String password = loginRequest.getPassword();

        // Validate credentials are not empty
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            log.warn("Login attempt with missing credentials");
            return Mono.error(new BusinessException(ErrorCode.MISSING_CREDENTIALS));
        }

        // Query user by username and validate credentials
        return userService.getUserByUsername(username)
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Login attempt with invalid username: {}", username);
                    return Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS));
                }))
                .flatMap(user -> {
                    // Compare plain text passwords
                    if (!password.equals(user.getPassword())) {
                        log.warn("Login attempt with invalid password for user: {}", username);
                        return Mono.error(new BusinessException(ErrorCode.INVALID_CREDENTIALS));
                    }

                    // Generate JWT token
                    String token = jwtUtil.generateToken(user.getId(), user.getUsername());

                    // Build LoginVO response
                    LoginVO loginVO = new LoginVO();
                    loginVO.setToken(token);
                    loginVO.setUserId(user.getId());
                    loginVO.setUsername(user.getUsername());

                    log.info("User logged in successfully: {}", username);
                    return Mono.just(loginVO);
                });
    }
}
