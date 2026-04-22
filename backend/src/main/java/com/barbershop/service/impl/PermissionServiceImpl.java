package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.PermissionDao;
import com.barbershop.dao.RolePermissionDao;
import com.barbershop.dao.UserRoleDao;
import com.barbershop.entity.SysPermission;
import com.barbershop.entity.SysRolePermission;
import com.barbershop.entity.SysUserRole;
import com.barbershop.service.PermissionService;
import com.barbershop.service.cache.PermissionCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限管理服务实现类
 */
@Service
public class PermissionServiceImpl extends ServiceImpl<PermissionDao, SysPermission> implements PermissionService {

    @Autowired
    private PermissionDao permissionDao;

    @Autowired
    private RolePermissionDao rolePermissionDao;

    @Autowired
    private UserRoleDao userRoleDao;

    @Autowired
    private PermissionCacheService permissionCacheService;

    @Override
    public List<SysPermission> listPermissions() {
        QueryWrapper<SysPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort");
        return permissionDao.selectList(queryWrapper);
    }

    @Override
    public List<SysPermission> getPermissionTree() {
        // 首先尝试从缓存获取
        if (permissionCacheService.isCacheAvailable()) {
            List<SysPermission> cachedTree = permissionCacheService.getPermissionTreeFromCache();
            if (cachedTree != null) {
                return cachedTree;
            }
        }
        
        // 缓存不存在，从数据库获取
        List<SysPermission> allPermissions = listPermissions();
        List<SysPermission> permissionTree = buildPermissionTree(allPermissions, 0L);
        
        // 将结果存入缓存
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.cachePermissionTree(permissionTree);
        }
        
        return permissionTree;
    }

    @Override
    public SysPermission getPermissionById(Long id) {
        return permissionDao.selectById(id);
    }

    @Override
    @Transactional
    public void addPermission(SysPermission permission) {
        permissionDao.insert(permission);
        
        // 清除权限树缓存
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.deletePermissionTreeCache();
        }
    }

    @Override
    @Transactional
    public void updatePermission(SysPermission permission) {
        permissionDao.updateById(permission);
        
        // 清除权限树缓存和所有用户权限缓存
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.deletePermissionTreeCache();
            permissionCacheService.clearAllPermissionCache();
        }
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        // 检查是否有子权限
        QueryWrapper<SysPermission> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("parent_id", id);
        Long count = permissionDao.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("该权限存在子权限，无法删除");
        }
        
        // 删除角色权限关联
        QueryWrapper<SysRolePermission> rolePermissionWrapper = new QueryWrapper<>();
        rolePermissionWrapper.eq("permission_id", id);
        rolePermissionDao.delete(rolePermissionWrapper);
        
        // 删除权限
        permissionDao.deleteById(id);
        
        // 清除权限树缓存和所有用户权限缓存
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.deletePermissionTreeCache();
            permissionCacheService.clearAllPermissionCache();
        }
    }

    @Override
    public List<SysPermission> getPermissionsByRoleId(Long roleId) {
        return permissionDao.selectPermissionsByRoleId(roleId);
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
                        return rolePermission;
                    })
                    .collect(Collectors.toList());
            
            for (SysRolePermission rolePermission : rolePermissions) {
                rolePermissionDao.insert(rolePermission);
            }
        }
        
        // 清除角色权限缓存和所有用户权限缓存
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.deleteRolePermissionsCache(roleId);
            permissionCacheService.clearAllPermissionCache();
        }
    }

    @Override
    public List<SysPermission> getPermissionsByUserId(Long userId) {
        return permissionDao.selectPermissionsByUserId(userId);
    }

    @Override
    public List<String> getPermissionCodesByUserId(Long userId) {
        // 首先尝试从缓存获取
        if (permissionCacheService.isCacheAvailable()) {
            List<String> cachedPermissions = permissionCacheService.getUserPermissionsFromCache(userId);
            if (cachedPermissions != null) {
                return cachedPermissions;
            }
        }
        
        // 缓存不存在，从数据库获取
        List<SysPermission> permissions = getPermissionsByUserId(userId);
        List<String> permissionCodes = permissions.stream()
                .map(SysPermission::getPermissionCode)
                .distinct()
                .collect(Collectors.toList());
        
        // 将结果存入缓存
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.cacheUserPermissions(userId, permissionCodes);
        }
        
        return permissionCodes;
    }

    @Override
    public boolean hasAllPermissions(Long userId, String[] permissions) {
        List<String> userPermissions = getPermissionCodesByUserId(userId);
        for (String permission : permissions) {
            if (!userPermissions.contains(permission)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean hasAnyPermission(Long userId, String[] permissions) {
        List<String> userPermissions = getPermissionCodesByUserId(userId);
        for (String permission : permissions) {
            if (userPermissions.contains(permission)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void clearUserPermissionCache(Long userId) {
        if (permissionCacheService.isCacheAvailable()) {
            permissionCacheService.deleteUserPermissionsCache(userId);
        }
    }

    @Override
    public List<String> getCurrentUserPermissions() {
        // 获取当前登录用户
        com.barbershop.entity.AdminUser currentUser = com.barbershop.common.UserContext.getCurrentUser();
        if (currentUser == null) {
            return new ArrayList<>();
        }
        
        // 使用现有的方法获取当前用户的权限
        return getPermissionCodesByUserId(currentUser.getId());
    }

    /**
     * 构建权限树形结构
     */
    private List<SysPermission> buildPermissionTree(List<SysPermission> permissions, Long parentId) {
        // 兼容Long和long类型参数
        if (parentId == null) {
            parentId = 0L;
        }
        List<SysPermission> tree = new ArrayList<>();
        for (SysPermission permission : permissions) {
            if (parentId.equals(permission.getParentId())) {
                List<SysPermission> children = buildPermissionTree(permissions, permission.getPermissionId());
                permission.setChildren(children);
                tree.add(permission);
            }
        }
        return tree;
    }
}