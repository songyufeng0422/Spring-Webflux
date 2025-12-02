package com.example.springwebfluxdemo.service;

import com.example.springwebfluxdemo.entity.User;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * User服务层接口
 * 使用反应式编程方式
 */
public interface UserService {

    /**
     * 根据ID获取用户详细信息
     * @param id 用户ID
     * @return Mono<User> 用户信息
     */
    Mono<User> getUserById(Long id);

    /**
     * 获取所有用户列表
     * @return Flux<User> 用户列表
     */
    Flux<User> getAllUsers();

    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return Mono<User> 用户信息
     */
    Mono<User> getUserByUsername(String username);

    /**
     * 根据邮箱获取用户信息
     * @param email 邮箱
     * @return Mono<User> 用户信息
     */
    Mono<User> getUserByEmail(String email);

    /**
     * 根据手机号获取用户信息
     * @param phone 手机号
     * @return Mono<User> 用户信息
     */
    Mono<User> getUserByPhone(String phone);

}