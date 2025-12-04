package com.andy.springwebfluxdemo.service;

import com.andy.springwebfluxdemo.dto.LoginRequestDTO;
import com.andy.springwebfluxdemo.vo.LoginVO;
import reactor.core.publisher.Mono;

/**
 * Authentication service interface
 * Handles user authentication and JWT token generation
 */
public interface AuthService {

    /**
     * Authenticate user and return token with user info
     *
     * @param loginRequest Login request containing username and password
     * @return Mono<LoginVO> Login response with JWT token and user information
     */
    Mono<LoginVO> login(LoginRequestDTO loginRequest);
}
