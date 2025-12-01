package com.medical.system.controller;

import com.medical.system.common.Result;
import com.medical.system.dto.LoginDTO;
import com.medical.system.entity.User;
import com.medical.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.medical.system.utils.JwtUtil; // 记得导入
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth") // 接口前缀
public class AuthController {

    @Autowired
    private UserService userService;

    // 登录接口：POST /api/auth/login
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginDTO loginDto) {
        try {
            User user = userService.login(loginDto.getUsername(), loginDto.getPassword());

            // 1. 生成 Token
            String token = JwtUtil.createToken(user.getUserId(), user.getUsername(), user.getRole());

            // 2. 封装返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("token", token); // 核心：把通行证给前端
            data.put("user", user);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 注册接口
    // POST /api/auth/register
    @PostMapping("/register")
    public Result<String> register(@RequestBody com.medical.system.dto.RegisterDTO dto) {
        try {
            userService.register(dto);
            return Result.success("register successfully");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }


}