package com.example.springwebfluxdemo.service;

import com.example.springwebfluxdemo.entity.User;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * User service interface Uses reactive programming approach
 */
public interface UserService {

    /**
     * Get user details by ID
     *
     * @param id User ID
     * @return Mono<User> User information
     */
    Mono<User> getUserById(Long id);

    /**
     * Get all users
     *
     * @return Flux<User> List of users
     */
    Flux<User> getAllUsers();

    /**
     * Get user by username
     *
     * @param username Username
     * @return Mono<User> User information
     */
    Mono<User> getUserByUsername(String username);

    /**
     * Get user by email
     *
     * @param email Email address
     * @return Mono<User> User information
     */
    Mono<User> getUserByEmail(String email);

    /**
     * Get user by phone number
     *
     * @param phone Phone number
     * @return Mono<User> User information
     */
    Mono<User> getUserByPhone(String phone);

}
