package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.AdminUser;
import com.barbershop.entity.SysPermission;
import com.barbershop.service.PermissionService;
import com.barbershop.common.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 权限管理控制器
 */
@RestController
@RequestMapping("/permission")
public class PermissionController {

    @Autowired
    private PermissionService permissionService;

    /**
     * 获取权限列表
     */
    @GetMapping("/list")
    public Result<List<SysPermission>> listPermissions() {
        List<SysPermission> permissions = permissionService.listPermissions();
        return Result.success(permissions);
    }

    /**
     * 获取权限树形结构
     */
    @GetMapping("/tree")
    public Result<List<SysPermission>> getPermissionTree() {
        List<SysPermission> permissionTree = permissionService.getPermissionTree();
        return Result.success(permissionTree);
    }

    /**
     * 根据ID获取权限详情
     */
    @GetMapping("/{id}")
    public Result<SysPermission> getPermissionById(@PathVariable Long id) {
        SysPermission permission = permissionService.getPermissionById(id);
        return Result.success(permission);
    }

    /**
     * 新增权限
     */
    @PostMapping
    public Result<Void> addPermission(@RequestBody SysPermission permission) {
        permissionService.addPermission(permission);
        return Result.success();
    }

    /**
     * 更新权限
     */
    @PutMapping
    public Result<Void> updatePermission(@RequestBody SysPermission permission) {
        permissionService.updatePermission(permission);
        return Result.success();
    }

    /**
     * 删除权限
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success();
    }

    /**
     * 根据角色ID获取权限列表
     */
    @GetMapping("/role/{roleId}")
    public Result<List<SysPermission>> getPermissionsByRoleId(@PathVariable Long roleId) {
        List<SysPermission> permissions = permissionService.getPermissionsByRoleId(roleId);
        return Result.success(permissions);
    }

    /**
     * 分配角色权限
     */
    @PostMapping("/assign")
    public Result<Void> assignPermissions(@RequestParam Long roleId, @RequestBody List<Long> permissionIds) {
        permissionService.assignPermissions(roleId, permissionIds);
        return Result.success();
    }

    /**
     * 获取当前用户权限列表
     * @return 权限列表
     */
    @GetMapping("/user-permissions")
    public Result<List<String>> getUserPermissions() {
        try {
            System.out.println("获取用户权限接口被调用");
            AdminUser currentUser = UserContext.getCurrentUser();
            System.out.println("当前用户: " + (currentUser != null ? currentUser.getUsername() : "null"));
            
            if (currentUser == null) {
                System.err.println("当前用户为null，返回空权限列表");
                return Result.success(new ArrayList<>());
            }
            
            List<String> permissions = permissionService.getCurrentUserPermissions();
            System.out.println("获取到的权限数量: " + permissions.size());
            System.out.println("权限列表: " + permissions);
            
            return Result.success(permissions);
        } catch (Exception e) {
            System.err.println("获取用户权限失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取用户权限失败: " + e.getMessage());
        }
    }

    /**
     * 检查用户是否拥有指定权限
     * @param permission 权限编码
     * @return 是否拥有权限
     */
    @GetMapping("/check")
    public Result<Boolean> checkPermission(@RequestParam String permission) {
        try {
            AdminUser currentUser = UserContext.getCurrentUser();
            if (currentUser == null) {
                return Result.success(false);
            }
            
            boolean hasPermission = permissionService.hasAnyPermission(currentUser.getId(), new String[]{permission});
            return Result.success(hasPermission);
        } catch (Exception e) {
            System.err.println("检查权限失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("检查权限失败: " + e.getMessage());
        }
    }
}