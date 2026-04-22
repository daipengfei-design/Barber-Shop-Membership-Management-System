package com.barbershop.common;

import com.barbershop.entity.AdminUser;

/**
 * 用户上下文
 * 使用ThreadLocal存储当前请求的用户信息
 */
public class UserContext {
    
    private static final ThreadLocal<AdminUser> USER_THREAD_LOCAL = new ThreadLocal<>();
    
    /**
     * 设置当前用户信息
     * @param user 用户信息
     */
    public static void setCurrentUser(AdminUser user) {
        USER_THREAD_LOCAL.set(user);
    }
    
    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    public static AdminUser getCurrentUser() {
        return USER_THREAD_LOCAL.get();
    }
    
    /**
     * 清除当前用户信息
     */
    public static void clear() {
        USER_THREAD_LOCAL.remove();
    }
}