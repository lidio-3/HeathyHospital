package com.medical.system.mapper;

import com.medical.system.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

    // 【新增】用于演示注入的登录查询 (同时接收账号密码)
    User loginQuery(@Param("username") String username, @Param("password") String password);

    // 原有的方法保持不变
    User findByUsername(@Param("username") String username);

    int insertUser(User user);
}