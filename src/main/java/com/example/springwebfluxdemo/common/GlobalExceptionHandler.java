package com.example.springwebfluxdemo.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

/**
 * Global exception handler
 * Catches exceptions and wraps them in Result<T> with appropriate error codes
 */
@RestControllerAdvice
@Order(-1)
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Handle business exceptions with appropriate HTTP status codes
     */
    @ExceptionHandler(BusinessException.class)
    public Mono<ResponseEntity<Result<Object>>> handleBusinessException(BusinessException e) {
        log.warn("Business exception: code={}, message={}", e.getCode(), e.getMessage());

        // Determine HTTP status code based on error code
        HttpStatus httpStatus = determineHttpStatus(e.getErrorCode());

        // Return ResponseEntity with appropriate HTTP status
        Result<Object> result = Result.error(e.getCode(), e.getMessage());
        return Mono.just(ResponseEntity.status(httpStatus).body(result));
    }

    /**
     * Determine HTTP status code from ErrorCode
     */
    private HttpStatus determineHttpStatus(ErrorCode errorCode) {
        return switch (errorCode) {
            case INVALID_CREDENTIALS, MISSING_TOKEN, INVALID_TOKEN, EXPIRED_TOKEN -> HttpStatus.UNAUTHORIZED;
            case MISSING_CREDENTIALS -> HttpStatus.BAD_REQUEST;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
    }

    /**
     * Handle validation exceptions
     */
    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<Result<Object>>> handleValidationException(WebExchangeBindException e) {
        log.warn("Validation exception: {}", e.getMessage());
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        Result<Object> result = Result.error(ErrorCode.MISSING_CREDENTIALS.getCode(), message);
        return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result));
    }

    /**
     * Handle all other exceptions
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Result<Object>>> handleException(Exception e) {
        log.error("Unexpected exception", e);
        Result<Object> result = Result.error(ErrorCode.INTERNAL_ERROR.getCode(), ErrorCode.INTERNAL_ERROR.getMessage());
        return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(result));
    }
}
