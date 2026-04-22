package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.RoleDao;
import com.barbershop.dao.RolePermissionDao;
import com.barbershop.dao.UserRoleDao;
import com.barbershop.entity.AdminRole;
import com.barbershop.entity.SysRolePermission;
import com.barbershop.entity.SysUserRole;
import com.barbershop.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色管理服务实现类
 */
@Service
public class RoleServiceImpl extends ServiceImpl<RoleDao, AdminRole> implements RoleService {

    @Autowired
    private RoleDao roleDao;

    @Autowired
    private RolePermissionDao rolePermissionDao;

    @Autowired
    private UserRoleDao userRoleDao;

    @Override
    public List<AdminRole> listRoles() {
        QueryWrapper<AdminRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort");
        return roleDao.selectList(queryWrapper);
    }

    @Override
    public AdminRole getRoleById(Long id) {
        return roleDao.selectById(id);
    }

    @Override
    @Transactional
    public void addRole(AdminRole role) {
        // 检查角色标识是否重复
        QueryWrapper<AdminRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_key", role.getRoleKey());
        Long count = roleDao.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("角色标识已存在");
        }
        
        roleDao.insert(role);
    }

    @Override
    @Transactional
    public void updateRole(AdminRole role) {
        // 检查角色标识是否重复（排除当前角色）
        QueryWrapper<AdminRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_key", role.getRoleKey());
        queryWrapper.ne("id", role.getId());
        Long count = roleDao.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("角色标识已存在");
        }
        
        roleDao.updateById(role);
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        // 检查是否有用户关联该角色
        QueryWrapper<SysUserRole> userRoleWrapper = new QueryWrapper<>();
        userRoleWrapper.eq("role_id", id);
        Long userCount = userRoleDao.selectCount(userRoleWrapper);
        if (userCount > 0) {
            throw new RuntimeException("该角色已被用户使用，无法删除");
        }
        
        // 删除角色权限关联
        QueryWrapper<SysRolePermission> rolePermissionWrapper = new QueryWrapper<>();
        rolePermissionWrapper.eq("role_id", id);
        rolePermissionDao.delete(rolePermissionWrapper);
        
        // 删除角色
        roleDao.deleteById(id);
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        QueryWrapper<SysRolePermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_id", roleId);
        List<SysRolePermission> rolePermissions = rolePermissionDao.selectList(queryWrapper);
        
        return rolePermissions.stream()
                .map(SysRolePermission::getPermissionId)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        // 删除原有权限
        QueryWrapper<SysRolePermission> deleteWrapper = new QueryWrapper<>();
        deleteWrapper.eq("role_id", roleId);
        rolePermissionDao.delete(deleteWrapper);
        
        // 添加新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            List<SysRolePermission> rolePermissions = permissionIds.stream()
                    .map(permissionId -> {
                        SysRolePermission rolePermission = new SysRolePermission();
                        rolePermission.setRoleId(roleId);
                        rolePermission.setPermissionId(permissionId);
                        rolePermission.setCreateTime(new Date());
                        return rolePermission;
                    })
                    .collect(Collectors.toList());
            
            for (SysRolePermission rolePermission : rolePermissions) {
                rolePermissionDao.insert(rolePermission);
            }
        }
    }
}