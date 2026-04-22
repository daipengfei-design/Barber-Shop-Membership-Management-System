package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.SysRolePermission;

import java.util.List;

/**
 * 角色权限关联数据访问接口
 */
public interface RolePermissionDao extends BaseMapper<SysRolePermission> {
    
    /**
     * 批量插入角色权限关联
     * @param rolePermissions 角色权限关联列表
     * @return 插入成功的记录数
     */
    int batchInsert(List<SysRolePermission> rolePermissions);
}