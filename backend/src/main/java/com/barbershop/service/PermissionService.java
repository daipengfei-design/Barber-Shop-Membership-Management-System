package com.barbershop.service;

import com.barbershop.entity.SysPermission;

import java.util.List;

/**
 * 权限管理服务接口
 */
public interface PermissionService {

    /**
     * 获取权限列表
     */
    List<SysPermission> listPermissions();

    /**
     * 获取权限树形结构
     */
    List<SysPermission> getPermissionTree();

    /**
     * 根据ID获取权限详情
     */
    SysPermission getPermissionById(Long id);

    /**
     * 新增权限
     */
    void addPermission(SysPermission permission);

    /**
     * 更新权限
     */
    void updatePermission(SysPermission permission);

    /**
     * 删除权限
     */
    void deletePermission(Long id);

    /**
     * 根据角色ID获取权限列表
     */
    List<SysPermission> getPermissionsByRoleId(Long roleId);

    /**
     * 分配角色权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 根据用户ID获取权限列表
     */
    List<SysPermission> getPermissionsByUserId(Long userId);

    /**
     * 根据用户ID获取权限编码列表
     */
    List<String> getPermissionCodesByUserId(Long userId);

    /**
     * 检查用户是否拥有所有指定权限
     */
    boolean hasAllPermissions(Long userId, String[] permissions);

    /**
     * 检查用户是否拥有任意一个指定权限
     */
    boolean hasAnyPermission(Long userId, String[] permissions);

    /**
     * 清除用户权限缓存
     */
    void clearUserPermissionCache(Long userId);

    /**
     * 获取当前登录用户的权限编码列表
     */
    List<String> getCurrentUserPermissions();
}