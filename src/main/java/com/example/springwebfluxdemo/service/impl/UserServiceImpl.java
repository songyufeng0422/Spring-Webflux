package com.example.springwebfluxdemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springwebfluxdemo.entity.User;
import com.example.springwebfluxdemo.mapper.UserMapper;
import com.example.springwebfluxdemo.service.UserService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

/**
 * User service implementation class Wraps MyBatis blocking calls using reactive
 * programming approach
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class
    );

    @Autowired
    private UserMapper userMapper;

    @Override
    public Mono<User> getUserById(Long id) {
        // Use subscribeOn to move blocking call to IO thread pool
        return Mono.defer(() -> {
            try {
                User user = userMapper.selectById(id);
                return Mono.justOrEmpty(user);
            } catch (Exception e) {
                log.error("Error getting user by id: {}", id, e);
                return Mono.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<User> getAllUsers() {
        // Use subscribeOn to move blocking call to IO thread pool
        return Flux.defer(() -> {
            try {
                List<User> users = userMapper.selectList(null);
                return Flux.fromIterable(users);
            } catch (Exception e) {
                log.error("Error getting all users", e);
                return Flux.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<User> getUserByUsername(String username) {
        // Use subscribeOn to move blocking call to IO thread pool
        return Mono.defer(() -> {
            try {
                User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
                return Mono.justOrEmpty(user);
            } catch (Exception e) {
                log.error("Error getting user by username: {}", username, e);
                return Mono.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<User> getUserByEmail(String email) {
        // Use subscribeOn to move blocking call to IO thread pool
        return Mono.defer(() -> {
            try {
                User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
                return Mono.justOrEmpty(user);
            } catch (Exception e) {
                log.error("Error getting user by email: {}", email, e);
                return Mono.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<User> getUserByPhone(String phone) {
        // Use subscribeOn to move blocking call to IO thread pool
        return Mono.defer(() -> {
            try {
                User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
                return Mono.justOrEmpty(user);
            } catch (Exception e) {
                log.error("Error getting user by phone: {}", phone, e);
                return Mono.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

}
