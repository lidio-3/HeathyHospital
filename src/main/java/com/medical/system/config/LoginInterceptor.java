package com.medical.system.config;

import com.medical.system.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        // 1. 如果是 OPTIONS 请求 (预检请求)，直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 2. 获取请求头中的 token
        String token = request.getHeader("token");

        if (token == null || token.isEmpty()) {
            sendError(response, "You are not logged in, please log in first.");
            return false;
        }

        // 3. 验证 Token
        try {
            Claims claims = JwtUtil.parseToken(token);
            // 可以把用户信息存入 request，方便 Controller 使用 (可选)
            request.setAttribute("currentUser", claims);
            return true; // 放行
        } catch (Exception e) {
            sendError(response, "Token is invalid and expired.");
            return false;
        }
    }

    // 辅助方法：返回 JSON 格式的错误信息
    private void sendError(HttpServletResponse response, String msg) throws Exception {
        response.setStatus(401);
        response.setContentType("application/json;charset=utf-8");
        response.getWriter().write("{\"code\": 401, \"message\": \"" + msg + "\", \"data\": null}");
    }
}