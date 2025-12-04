package com.example.springwebfluxdemo.filter;

import com.example.springwebfluxdemo.common.BusinessException;
import com.example.springwebfluxdemo.common.ErrorCode;
import com.example.springwebfluxdemo.util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * Authentication filter for JWT token validation
 * Intercepts all requests and validates JWT tokens except for login endpoint
 */
@Component
@Order(-100)
public class AuthenticationWebFilter implements WebFilter {

    private static final Logger log = LoggerFactory.getLogger(AuthenticationWebFilter.class);

    @Autowired
    private JwtUtil jwtUtil;

    private static final String LOGIN_PATH = "/api/auth/login";
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getPath().value();

        // Skip authentication only for login endpoint
        // Logout requires a valid token to blacklist it
        if (path.equals(LOGIN_PATH)) {
            log.debug("Skipping authentication for login endpoint");
            return chain.filter(exchange);
        }

        // Extract token from Authorization header
        String authHeader = request.getHeaders().getFirst(AUTHORIZATION_HEADER);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("Missing or invalid Authorization header for path: {}", path);
            throw new BusinessException(ErrorCode.MISSING_TOKEN);
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        // Validate token
        if (!jwtUtil.validateToken(token)) {
            log.warn("Invalid or expired token for path: {}", path);

            // Check if token is expired specifically
            if (jwtUtil.isTokenExpired(token)) {
                throw new BusinessException(ErrorCode.EXPIRED_TOKEN);
            }

            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        // Extract user information and add to reactive context
        try {
            Long userId = jwtUtil.getUserIdFromToken(token);
            String username = jwtUtil.getUsernameFromToken(token);

            log.debug("Authenticated user: userId={}, username={}", userId, username);

            // Add user information to reactive context
            return chain.filter(exchange)
                    .contextWrite(ctx -> ctx
                            .put("userId", userId)
                            .put("username", username));
        } catch (Exception e) {
            log.error("Error extracting user information from token", e);
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
    }
}
