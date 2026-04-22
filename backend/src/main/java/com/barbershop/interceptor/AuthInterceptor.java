package com.barbershop.interceptor;

import com.barbershop.common.UserContext;
import com.barbershop.dao.AdminUserDao;
import com.barbershop.entity.AdminUser;
import com.barbershop.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 认证拦截器
 * 解析token并设置用户上下文
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private AdminUserDao adminUserDao;
    
    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头中获取token
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // 去掉"Bearer "前缀
            String token = authHeader.substring(7);
            
            // 处理三种token格式：
            // 1. "admin_token_" + 用户ID (旧格式)
            // 2. 直接是用户ID (新格式)
            // 3. JWT token (标准格式)
            try {
                Long userId = null;
                
                // 先尝试处理旧格式
                if (token.startsWith("admin_token_")) {
                    userId = Long.parseLong(token.substring("admin_token_".length()));
                } else {
                    // 尝试解析为JWT token
                    try {
                        userId = jwtUtils.getUserIdFromToken(token);
                    } catch (Exception e) {
                        // JWT解析失败，尝试直接解析为用户ID
                        try {
                            userId = Long.parseLong(token);
                        } catch (NumberFormatException ex) {
                            // 所有格式都解析失败
                        }
                    }
                }
                
                if (userId != null) {
                    AdminUser user = adminUserDao.selectById(userId);
                    if (user != null) {
                        // 设置用户上下文
                        UserContext.setCurrentUser(user);
                    }
                }
            } catch (NumberFormatException e) {
                // token格式不正确，忽略
            }
        }
        
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 清除用户上下文
        UserContext.clear();
    }
}