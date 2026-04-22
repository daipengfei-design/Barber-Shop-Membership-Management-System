package com.barbershop.annotation;

import java.lang.annotation.*;

/**
 * 权限控制注解
 * 用于标记需要特定权限才能访问的方法
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermissions {
    
    /**
     * 权限编码数组
     * 用户需要拥有其中任意一个权限才能访问
     */
    String[] value();
    
    /**
     * 逻辑关系
     * AND: 需要拥有所有权限
     * OR: 只需要拥有任意一个权限
     */
    Logical logical() default Logical.OR;
    
    /**
     * 权限逻辑关系枚举
     */
    enum Logical {
        AND, OR
    }
}