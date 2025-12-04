package com.example.springwebfluxdemo.controller;

import com.example.springwebfluxdemo.dto.LoginRequestDTO;
import com.example.springwebfluxdemo.vo.LoginVO;
import com.example.springwebfluxdemo.service.AuthService;
import com.example.springwebfluxdemo.util.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Authentication REST controller
 * Handles authentication-related HTTP requests
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * Login endpoint
     * Authenticates user credentials and returns JWT token
     * Framework will automatically wrap response in Result<LoginVO>
     *
     * @param loginRequest Login request containing username and password
     * @return Mono<LoginVO> Login response with JWT token and user information
     */
    @PostMapping("/login")
    public Mono<LoginVO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        return authService.login(loginRequest);
    }

    /**
     * Logout endpoint
     * Invalidates the JWT token by adding it to the blacklist
     * Framework will automatically wrap response in Result<String>
     *
     * @param exchange ServerWebExchange to extract token from request header
     * @return Mono<String> Logout success message
     */
    @PostMapping("/logout")
    public Mono<String> logout(ServerWebExchange exchange) {
        // Extract token from Authorization header
        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // Invalidate the token by adding it to blacklist
            jwtUtil.invalidateToken(token);
            return Mono.just("Logout successful");
        }

        // If no token provided, still return success (already logged out)
        return Mono.just("Logout successful");
    }
}
