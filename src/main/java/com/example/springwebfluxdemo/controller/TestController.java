package com.example.springwebfluxdemo.controller;

import com.example.springwebfluxdemo.entity.User;
import com.example.springwebfluxdemo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class TestController {

    @Autowired
    private UserService userService;

    @GetMapping("/test")
    public Mono<String> test() {
        return Mono.just("Hello, Spring WebFlux with MySQL and MyBatis Plus!");
    }

    /**
     * 根据ID获取用户详情
     */
    @GetMapping("/users/{id}")
    public Mono<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    /**
     * 获取所有用户列表
     */
    @GetMapping("/users")
    public Flux<User> getAllUsers() {
        return userService.getAllUsers();
    }

    /**
     * 根据用户名获取用户信息
     */
    @GetMapping("/users/username")
    public Mono<User> getUserByUsername(@RequestParam String username) {
        return userService.getUserByUsername(username);
    }

    /**
     * 根据邮箱获取用户信息
     */
    @GetMapping("/users/email")
    public Mono<User> getUserByEmail(@RequestParam String email) {
        return userService.getUserByEmail(email);
    }

    /**
     * 根据手机号获取用户信息
     */
    @GetMapping("/users/phone")
    public Mono<User> getUserByPhone(@RequestParam String phone) {
        return userService.getUserByPhone(phone);
    }

}