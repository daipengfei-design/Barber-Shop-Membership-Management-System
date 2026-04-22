package com.barbershop.service.cache;

import com.barbershop.entity.SysPermission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 权限缓存服务
 * 提供权限数据的缓存操作
 */
@Service
public class PermissionCacheService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // 缓存键前缀
    private static final String USER_PERMISSIONS_KEY_PREFIX = "user:permissions:";
    private static final String PERMISSION_TREE_KEY = "permission:tree";
    private static final String ROLE_PERMISSIONS_KEY_PREFIX = "role:permissions:";
    
    // 缓存过期时间（小时）
    private static final long CACHE_EXPIRE_HOURS = 2;

    /**
     * 缓存用户权限列表
     * @param userId 用户ID
     * @param permissions 权限列表
     */
    public void cacheUserPermissions(Long userId, List<String> permissions) {
        String key = USER_PERMISSIONS_KEY_PREFIX + userId;
        redisTemplate.opsForValue().set(key, permissions, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    /**
     * 从缓存获取用户权限列表
     * @param userId 用户ID
     * @return 权限列表，如果缓存不存在返回null
     */
    @SuppressWarnings("unchecked")
    public List<String> getUserPermissionsFromCache(Long userId) {
        String key = USER_PERMISSIONS_KEY_PREFIX + userId;
        return (List<String>) redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除用户权限缓存
     * @param userId 用户ID
     */
    public void deleteUserPermissionsCache(Long userId) {
        String key = USER_PERMISSIONS_KEY_PREFIX + userId;
        redisTemplate.delete(key);
    }

    /**
     * 缓存权限树
     * @param permissionTree 权限树数据
     */
    public void cachePermissionTree(List<SysPermission> permissionTree) {
        redisTemplate.opsForValue().set(PERMISSION_TREE_KEY, permissionTree, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    /**
     * 从缓存获取权限树
     * @return 权限树数据，如果缓存不存在返回null
     */
    @SuppressWarnings("unchecked")
    public List<SysPermission> getPermissionTreeFromCache() {
        return (List<SysPermission>) redisTemplate.opsForValue().get(PERMISSION_TREE_KEY);
    }

    /**
     * 删除权限树缓存
     */
    public void deletePermissionTreeCache() {
        redisTemplate.delete(PERMISSION_TREE_KEY);
    }

    /**
     * 缓存角色权限列表
     * @param roleId 角色ID
     * @param permissions 权限列表
     */
    public void cacheRolePermissions(Long roleId, List<SysPermission> permissions) {
        String key = ROLE_PERMISSIONS_KEY_PREFIX + roleId;
        redisTemplate.opsForValue().set(key, permissions, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
    }

    /**
     * 从缓存获取角色权限列表
     * @param roleId 角色ID
     * @return 权限列表，如果缓存不存在返回null
     */
    @SuppressWarnings("unchecked")
    public List<SysPermission> getRolePermissionsFromCache(Long roleId) {
        String key = ROLE_PERMISSIONS_KEY_PREFIX + roleId;
        return (List<SysPermission>) redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除角色权限缓存
     * @param roleId 角色ID
     */
    public void deleteRolePermissionsCache(Long roleId) {
        String key = ROLE_PERMISSIONS_KEY_PREFIX + roleId;
        redisTemplate.delete(key);
    }

    /**
     * 清除所有权限相关缓存
     */
    public void clearAllPermissionCache() {
        // 删除所有用户权限缓存
        redisTemplate.delete(redisTemplate.keys(USER_PERMISSIONS_KEY_PREFIX + "*"));
        
        // 删除权限树缓存
        redisTemplate.delete(PERMISSION_TREE_KEY);
        
        // 删除所有角色权限缓存
        redisTemplate.delete(redisTemplate.keys(ROLE_PERMISSIONS_KEY_PREFIX + "*"));
    }

    /**
     * 检查缓存是否可用
     * @return true表示缓存可用，false表示不可用
     */
    public boolean isCacheAvailable() {
        try {
            redisTemplate.opsForValue().get("test");
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}