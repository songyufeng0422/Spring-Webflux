package com.example.springwebfluxdemo.vo;

import lombok.Data;

/**
 * VO for login response containing JWT token and user information
 */
@Data
public class LoginVO {
    private String token;
    private Long userId;
    private String username;
}
