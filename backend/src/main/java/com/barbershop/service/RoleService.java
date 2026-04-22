package com.barbershop.service;

import com.barbershop.entity.AdminRole;

import java.util.List;

/**
 * 角色管理服务接口
 */
public interface RoleService {

    /**
     * 获取角色列表
     */
    List<AdminRole> listRoles();

    /**
     * 根据ID获取角色详情
     */
    AdminRole getRoleById(Long id);

    /**
     * 新增角色
     */
    void addRole(AdminRole role);

    /**
     * 更新角色
     */
    void updateRole(AdminRole role);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 获取角色权限ID列表
     */
    List<Long> getRolePermissionIds(Long roleId);

    /**
     * 分配角色权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);
}