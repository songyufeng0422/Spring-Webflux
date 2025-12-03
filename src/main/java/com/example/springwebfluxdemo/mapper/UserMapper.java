package com.example.springwebfluxdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springwebfluxdemo.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * User data access layer interface
 * Extends MyBatis-Plus BaseMapper interface to provide basic CRUD operations
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
