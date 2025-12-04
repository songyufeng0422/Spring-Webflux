package com.example.springwebfluxdemo.common;

/**
 * Common error code enum
 * Defines standard error codes and messages for the application
 */
public enum ErrorCode {

    // Authentication errors (1xxx)
    INVALID_CREDENTIALS(1001, "Invalid username or password"),
    MISSING_CREDENTIALS(1002, "Username and password required"),
    MISSING_TOKEN(1003, "Authentication token required"),
    INVALID_TOKEN(1004, "Invalid authentication token"),
    EXPIRED_TOKEN(1005, "Authentication token expired"),

    // System errors (5xxx)
    INTERNAL_ERROR(5000, "Internal server error");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
