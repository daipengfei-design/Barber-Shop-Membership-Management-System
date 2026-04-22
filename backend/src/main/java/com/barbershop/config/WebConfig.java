package com.barbershop.config;

import com.barbershop.interceptor.AuthInterceptor;
import com.barbershop.interceptor.PermissionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 用于配置跨域、拦截器等
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${system.upload-path}")
    private String uploadPath;
    
    @Autowired
    private AuthInterceptor authInterceptor;
    
    @Autowired
    private PermissionInterceptor permissionInterceptor;

    /**
     * 配置跨域
     * @param registry 跨域注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 允许所有路径
                .allowedOriginPatterns("*") // 允许所有来源
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的方法
                .allowedHeaders("*") // 允许的头部
                .allowCredentials(true) // 允许携带cookie
                .maxAge(3600); // 预检请求的有效期
    }

    /**
     * 配置静态资源访问路径
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置上传文件的访问路径
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadPath);
    }
    
    /**
     * 配置拦截器
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 认证拦截器
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns(
                        "/admin/user/login",  // 排除登录接口
                        "/admin/user/register",  // 排除注册接口（如果有）
                        "/error"  // 排除错误页面
                );
        
        // 权限拦截器
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/**")  // 拦截所有请求
                .excludePathPatterns(
                        "/admin/user/login",  // 排除登录接口
                        "/admin/user/register",  // 排除注册接口（如果有）
                        "/api/permission/user-permissions",  // 排除用户权限查询接口
                        "/permission/user-permissions",  // 排除用户权限查询接口（无/api前缀）
                        "/error"  // 排除错误页面
                );
    }
}