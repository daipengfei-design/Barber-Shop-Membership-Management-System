package com.barbershop.interceptor;

import com.barbershop.annotation.RequiresPermissions;
import com.barbershop.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;

/**
 * 权限拦截器
 * 用于检查用户是否拥有访问接口的权限
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {

    @Autowired
    private PermissionService permissionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 如果不是方法处理器，直接放行
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Method method = handlerMethod.getMethod();

        // 检查方法上的权限注解
        RequiresPermissions methodAnnotation = method.getAnnotation(RequiresPermissions.class);
        if (methodAnnotation != null) {
            return checkPermissions(methodAnnotation, request, response);
        }

        // 检查类上的权限注解
        RequiresPermissions classAnnotation = method.getDeclaringClass().getAnnotation(RequiresPermissions.class);
        if (classAnnotation != null) {
            return checkPermissions(classAnnotation, request, response);
        }

        // 没有权限注解，直接放行
        return true;
    }

    /**
     * 检查权限
     */
    private boolean checkPermissions(RequiresPermissions annotation, HttpServletRequest request, HttpServletResponse response) {
        // 从请求中获取当前用户ID（这里需要根据你的认证系统实现）
        Long userId = getCurrentUserId(request);
        if (userId == null) {
            // 用户未登录，返回未授权
            responseUnauthorized(response);
            return false;
        }

        String[] permissions = annotation.value();
        RequiresPermissions.Logical logical = annotation.logical();

        // 检查用户是否拥有权限
        boolean hasPermission;
        if (logical == RequiresPermissions.Logical.AND) {
            // 需要拥有所有权限
            hasPermission = permissionService.hasAllPermissions(userId, permissions);
        } else {
            // 只需要拥有任意一个权限
            hasPermission = permissionService.hasAnyPermission(userId, permissions);
        }

        if (!hasPermission) {
            // 没有权限，返回禁止访问
            responseForbidden(response);
            return false;
        }

        return true;
    }

    /**
     * 获取当前用户ID
     * 这里需要根据你的认证系统实现
     */
    private Long getCurrentUserId(HttpServletRequest request) {
        // 从请求头或session中获取用户ID
        // 这里只是一个示例，需要根据你的认证系统实现
        String userIdStr = request.getHeader("X-User-Id");
        if (userIdStr != null && !userIdStr.isEmpty()) {
            try {
                return Long.parseLong(userIdStr);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * 返回未授权响应
     */
    private void responseUnauthorized(HttpServletResponse response) {
        try {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未授权，请先登录\"}");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 返回禁止访问响应
     */
    private void responseForbidden(HttpServletResponse response) {
        try {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"权限不足，禁止访问\"}");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}