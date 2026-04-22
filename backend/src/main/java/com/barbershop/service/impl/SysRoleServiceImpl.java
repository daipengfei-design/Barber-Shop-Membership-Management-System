package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.SysRoleDao;
import com.barbershop.dao.RolePermissionDao;
import com.barbershop.dao.UserRoleDao;
import com.barbershop.entity.SysRole;
import com.barbershop.entity.SysRolePermission;
import com.barbershop.entity.SysUserRole;
import com.barbershop.entity.SysPermission;
import com.barbershop.service.SysRoleService;
import com.barbershop.service.PermissionService;
import com.barbershop.service.cache.PermissionCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统角色服务实现类
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleDao, SysRole> implements SysRoleService {

    @Autowired
    private SysRoleDao sysRoleDao;
    
    @Autowired
    private RolePermissionDao rolePermissionDao;

    @Autowired
    private UserRoleDao userRoleDao;
    
    @Autowired
    private PermissionCacheService permissionCacheService;
    
    @Autowired
    private PermissionService permissionService;

    @Override
    public List<SysRole> listRoles() {
        QueryWrapper<SysRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("role_id");
        return sysRoleDao.selectList(queryWrapper);
    }

    @Override
    public SysRole getRoleById(Long id) {
        return sysRoleDao.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRole role) {
        // 检查角色编码是否重复
        QueryWrapper<SysRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_code", role.getRoleCode());
        Long count = sysRoleDao.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("角色编码已存在");
        }
        
        sysRoleDao.insert(role);
    }

    @Override
    @Transactional
    public void updateRole(SysRole role) {
        // 检查角色编码是否重复（排除当前角色）
        QueryWrapper<SysRole> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("role_code", role.getRoleCode());
        queryWrapper.ne("role_id", role.getRoleId());
        Long count = sysRoleDao.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("角色编码已存在");
        }
        
        sysRoleDao.updateById(role);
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
        sysRoleDao.deleteById(id);
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        System.out.println("【权限查询】开始查询角色权限ID，角色ID: " + roleId);
        
        // 参数验证
        if (roleId == null || roleId <= 0) {
            System.out.println("【权限查询】错误: 无效的角色ID: " + roleId);
            return new ArrayList<>(); // 返回空列表而不是null
        }
        
        try {
            QueryWrapper<SysRolePermission> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("role_id", roleId);
            
            List<SysRolePermission> rolePermissions = rolePermissionDao.selectList(queryWrapper);
            System.out.println("【权限查询】获取到的权限关联记录数量: " + (rolePermissions != null ? rolePermissions.size() : 0));
            
            // 处理空结果集情况
            if (rolePermissions == null || rolePermissions.isEmpty()) {
                System.out.println("【权限查询】警告: 角色ID: " + roleId + " 没有关联的权限记录");
                return new ArrayList<>();
            }
            
            // 过滤掉可能的null值
            List<Long> permissionIds = rolePermissions.stream()
                    .map(SysRolePermission::getPermissionId)
                    .filter(Objects::nonNull) // 过滤掉null值
                    .collect(Collectors.toList());
            
            System.out.println("【权限查询】最终权限ID列表: " + permissionIds);
            return permissionIds;
        } catch (Exception e) {
            System.out.println("【权限查询】错误: 查询角色权限ID过程中出现异常: " + e.getMessage() + ", 角色ID: " + roleId);
            e.printStackTrace();
            // 发生异常时返回空列表，避免前端因null值或异常而崩溃
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        System.out.println("【权限分配】开始分配权限，角色ID: " + roleId);
        System.out.println("【权限分配】原始权限ID列表: " + permissionIds);
        System.out.println("【权限分配】权限ID列表长度: " + (permissionIds != null ? permissionIds.size() : 0));
        
        // 参数验证
        if (roleId == null || roleId <= 0) {
            System.out.println("【权限分配】错误: 无效的角色ID: " + roleId);
            throw new IllegalArgumentException("角色ID无效");
        }
        
        // 验证角色是否存在
        SysRole role = sysRoleDao.selectById(roleId);
        if (role == null) {
            System.out.println("【权限分配】错误: 角色不存在，角色ID: " + roleId);
            throw new IllegalArgumentException("角色不存在");
        }
        
        try {
            // 获取所有权限ID，包括父权限的所有子权限
            List<Long> allPermissionIds = getAllChildPermissions(permissionIds);
            System.out.println("【权限分配】包含子权限后的完整权限ID列表: " + allPermissionIds);
            
            // 删除原有权限
            System.out.println("【权限分配】开始删除角色原有权限");
            QueryWrapper<SysRolePermission> deleteWrapper = new QueryWrapper<>();
            deleteWrapper.eq("role_id", roleId);
            int deleteCount = rolePermissionDao.delete(deleteWrapper);
            System.out.println("【权限分配】已删除角色原有权限，数量: " + deleteCount);
            
            // 添加新权限，使用包含所有子权限的列表
            List<Long> validPermissionIds = allPermissionIds != null ? allPermissionIds.stream()
                    .filter(id -> id != null && id > 0) // 确保ID有效且为正数
                    .distinct() // 去重，防止重复的权限ID
                    .collect(Collectors.toList()) : new ArrayList<>();
            
            System.out.println("【权限分配】有效权限ID数量: " + validPermissionIds.size());
            
            if (!validPermissionIds.isEmpty()) {
                // 创建新的权限关联记录
                List<SysRolePermission> rolePermissions = new ArrayList<>();
                for (Long permissionId : validPermissionIds) {
                    SysRolePermission rolePermission = new SysRolePermission();
                    rolePermission.setRoleId(roleId);
                    rolePermission.setPermissionId(permissionId);
                    rolePermission.setCreateTime(new Date());
                    rolePermissions.add(rolePermission);
                }
                
                // 使用批量插入方法，确保所有字段都被正确插入
                System.out.println("【权限分配】开始批量插入新权限记录，数量: " + rolePermissions.size());
                int insertCount = rolePermissionDao.batchInsert(rolePermissions);
                System.out.println("【权限分配】批量插入权限记录结果，实际插入数量: " + insertCount);
                
                if (insertCount != validPermissionIds.size()) {
                    System.out.println("【权限分配】警告: 插入数量与预期不符，预期: " + validPermissionIds.size() + "，实际: " + insertCount + "，可能存在部分插入失败");
                } else {
                    System.out.println("【权限分配】新权限记录全部插入成功");
                }
            } else {
                System.out.println("【权限分配】没有有效权限ID，无需插入");
            }
        } catch (IllegalArgumentException e) {
            // 参数验证异常，直接抛出，不进行回滚（因为还没有执行数据修改）
            System.out.println("【权限分配】错误: 参数验证失败: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.out.println("【权限分配】错误: 权限分配过程中出现异常: " + e.getMessage());
            e.printStackTrace();
            System.out.println("【权限分配】错误: 事务将回滚，角色ID: " + roleId);
            throw e; // 重新抛出异常以确保事务回滚
        } finally {
            System.out.println("【权限分配】主流程完成，角色ID: " + roleId);
            
            // 清除缓存操作单独处理，即使缓存清除失败也不影响权限分配
            try {
                // 清除角色权限缓存和所有用户权限缓存，确保权限变更立即生效
                if (permissionCacheService != null) {
                    try {
                        permissionCacheService.deleteRolePermissionsCache(roleId);
                        permissionCacheService.clearAllPermissionCache();
                        System.out.println("已清除相关权限缓存");
                    } catch (Exception ex) {
                        System.out.println("缓存清除失败，但不影响权限分配: " + ex.getMessage());
                        // 仅记录异常，不影响主流程
                    }
                }
            } catch (Exception ex) {
                System.out.println("缓存处理过程中出现异常: " + ex.getMessage());
                // 仅记录异常，不影响主流程
            }
        }
    }
    
    /**
     * 获取所有权限ID，包括指定权限ID的所有子权限
     * @param permissionIds 权限ID列表
     * @return 包含所有子权限的权限ID列表
     */
    private List<Long> getAllChildPermissions(List<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取所有权限
        List<SysPermission> allPermissions = permissionService.listPermissions();
        
        // 构建权限映射，便于查找
        Map<Long, SysPermission> permissionMap = allPermissions.stream()
                .collect(Collectors.toMap(SysPermission::getPermissionId, p -> p));
        
        // 结果集合，使用LinkedHashSet保持顺序并去重
        Set<Long> result = new LinkedHashSet<>();
        
        // 递归获取所有子权限
        for (Long permissionId : permissionIds) {
            addChildPermissions(result, permissionId, permissionMap);
        }
        
        return new ArrayList<>(result);
    }
    
    /**
     * 递归获取指定权限的所有子权限
     * @param result 结果集合
     * @param parentId 父权限ID
     * @param permissionMap 权限映射
     */
    private void addChildPermissions(Set<Long> result, Long parentId, Map<Long, SysPermission> permissionMap) {
        if (parentId == null || !permissionMap.containsKey(parentId)) {
            return;
        }
        
        // 添加当前权限
        result.add(parentId);
        
        // 查找所有子权限
        for (SysPermission permission : permissionMap.values()) {
            if (parentId.equals(permission.getParentId())) {
                // 递归添加子权限及其子权限
                addChildPermissions(result, permission.getPermissionId(), permissionMap);
            }
        }
    }
}