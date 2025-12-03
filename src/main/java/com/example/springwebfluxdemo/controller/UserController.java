package com.example.springwebfluxdemo.controller;

import com.example.springwebfluxdemo.entity.User;
import com.example.springwebfluxdemo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * User REST controller
 * Handles all user-related HTTP requests
 */
@RestController
@RequestMapping("/users")
public class UserController {

  @Autowired
  private UserService userService;

  /**
   * Get user details by ID
   */
  @GetMapping("/{id}")
  public Mono<User> getUserById(@PathVariable Long id) {
    return userService.getUserById(id);
  }

  /**
   * Get all users
   */
  @GetMapping
  public Flux<User> getAllUsers() {
    return userService.getAllUsers();
  }

  /**
   * Get user by username
   */
  @GetMapping("/username")
  public Mono<User> getUserByUsername(@RequestParam String username) {
    return userService.getUserByUsername(username);
  }

  /**
   * Get user by email
   */
  @GetMapping("/email")
  public Mono<User> getUserByEmail(@RequestParam String email) {
    return userService.getUserByEmail(email);
  }

  /**
   * Get user by phone number
   */
  @GetMapping("/phone")
  public Mono<User> getUserByPhone(@RequestParam String phone) {
    return userService.getUserByPhone(phone);
  }

}
