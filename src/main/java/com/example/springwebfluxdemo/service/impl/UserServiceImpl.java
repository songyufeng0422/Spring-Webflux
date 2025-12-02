package com.example.springwebfluxdemo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springwebfluxdemo.entity.User;
import com.example.springwebfluxdemo.mapper.UserMapper;
import com.example.springwebfluxdemo.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;

/**
 * User服务层实现类 使用反应式编程方式包装MyBatis的阻塞调用
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public Mono<User> getUserById(Long id) {
        // 使用subscribeOn将阻塞调用移至IO线程池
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
        // 使用subscribeOn将阻塞调用移至IO线程池
        return Mono.defer(() -> {
            try {
                List<User> users = userMapper.selectList(null);
                return Mono.just(users);
            } catch (Exception e) {
                log.error("Error getting all users", e);
                return Mono.error(e);
            }
        }).flatMapMany(Flux::fromIterable)
                .subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Mono<User> getUserByUsername(String username) {
        // 使用subscribeOn将阻塞调用移至IO线程池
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
        // 使用subscribeOn将阻塞调用移至IO线程池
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
        // 使用subscribeOn将阻塞调用移至IO线程池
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
