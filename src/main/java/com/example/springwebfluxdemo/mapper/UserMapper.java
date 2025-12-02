package com.example.springwebfluxdemo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springwebfluxdemo.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * User数据访问层接口 继承MyBatis-Plus的BaseMapper接口，提供基础CRUD操作
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
