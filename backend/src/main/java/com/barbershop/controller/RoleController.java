package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.SysRole;
import com.barbershop.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 角色管理控制器
 */
@RestController
@RequestMapping("/role")
public class RoleController {
    @Autowired
    private SysRoleService sysRoleService;

    /**
     * 获取角色列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> listRoles(@RequestParam(defaultValue = "1") Integer page, 
                                   @RequestParam(defaultValue = "10") Integer size,
                                   @RequestParam Map<String, Object> extraParams) {
        // 获取所有角色数据
        List<SysRole> roles = sysRoleService.listRoles();
        
        // 计算总记录数
        long total = roles.size();
        
        // 简单的内存分页
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, roles.size());
        List<SysRole> pageData;
        if (startIndex < roles.size()) {
            pageData = roles.subList(startIndex, endIndex);
        } else {
            pageData = Collections.emptyList();
        }
        
        // 转换为前端期望的格式，处理字段映射问题
        List<Map<String, Object>> formattedData = new ArrayList<>();
        for (SysRole role : pageData) {
            Map<String, Object> formattedRole = new HashMap<>();
            // 字段映射：roleId -> id
            formattedRole.put("id", role.getRoleId());
            // 字段映射：roleName -> roleName
            formattedRole.put("roleName", role.getRoleName());
            // 字段映射：roleCode -> roleKey
            formattedRole.put("roleKey", role.getRoleCode());
            // 字段映射：sort -> sort（使用实际值，不存在时设为默认值0）
            formattedRole.put("sort", role.getSort() != null ? role.getSort() : 0);
            // 字段映射：dataScope -> dataScope（使用实际值，不存在时设为默认值0）
            formattedRole.put("dataScope", role.getDataScope() != null ? role.getDataScope() : 0);
            // 字段映射：status -> status（使用实际值，不存在时设为默认值1）
            formattedRole.put("status", role.getStatus() != null ? role.getStatus() : 1);
            // 保留原有的时间字段
            formattedRole.put("createTime", role.getCreateTime());
            formattedRole.put("updateTime", role.getUpdateTime());
            // 保留原有的描述字段作为备注
            formattedRole.put("remark", role.getDescription());
            
            formattedData.add(formattedRole);
        }
        
        // 构建符合Result格式的响应数据
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("data", formattedData);
        responseData.put("total", total);
        
        // 返回标准Result对象
        return Result.success("查询角色列表成功", responseData);
    }

    /**
     * 根据ID获取角色详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getRoleById(@PathVariable Long id) {
        SysRole role = sysRoleService.getRoleById(id);
        
        // 转换为前端期望的格式，处理字段映射问题
        Map<String, Object> formattedRole = new HashMap<>();
        // 字段映射：roleId -> id
        formattedRole.put("id", role.getRoleId());
        // 字段映射：roleName -> roleName
        formattedRole.put("roleName", role.getRoleName());
        // 字段映射：roleCode -> roleKey
        formattedRole.put("roleKey", role.getRoleCode());
        // 字段映射：sort -> sort（使用实际值，不存在时设为默认值0）
        formattedRole.put("sort", role.getSort() != null ? role.getSort() : 0);
        // 字段映射：dataScope -> dataScope（使用实际值，不存在时设为默认值0）
        formattedRole.put("dataScope", role.getDataScope() != null ? role.getDataScope() : 0);
        // 字段映射：status -> status（使用实际值，不存在时设为默认值1）
        formattedRole.put("status", role.getStatus() != null ? role.getStatus() : 1);
        // 保留原有的时间字段
        formattedRole.put("createTime", role.getCreateTime());
        formattedRole.put("updateTime", role.getUpdateTime());
        // 保留原有的描述字段作为备注
        formattedRole.put("remark", role.getDescription());
        
        // 返回标准Result对象
        return Result.success("查询角色详情成功", formattedRole);
    }

    /**
     * 新增角色
     */
    @PostMapping
    public Result<Void> addRole(@RequestBody Map<String, Object> requestBody) {
        // 创建角色实体对象
        SysRole role = new SysRole();
        
        // 字段映射：roleName -> roleName
        if (requestBody.containsKey("roleName")) {
            role.setRoleName(requestBody.get("roleName").toString());
        }
        
        // 字段映射：roleKey -> roleCode
        if (requestBody.containsKey("roleKey")) {
            role.setRoleCode(requestBody.get("roleKey").toString());
        }
        
        // 字段映射：remark -> description
        if (requestBody.containsKey("remark")) {
            role.setDescription(requestBody.get("remark").toString());
        }
        
        // 新增字段映射：sort -> sort，默认值为0
        if (requestBody.containsKey("sort")) {
            role.setSort(Integer.valueOf(requestBody.get("sort").toString()));
        } else {
            role.setSort(0);
        }
        
        // 新增字段映射：dataScope -> dataScope，默认值为0
        if (requestBody.containsKey("dataScope")) {
            role.setDataScope(Integer.valueOf(requestBody.get("dataScope").toString()));
        } else {
            role.setDataScope(0);
        }
        
        // 新增字段映射：status -> status，默认值为1（启用）
        if (requestBody.containsKey("status")) {
            role.setStatus(Integer.valueOf(requestBody.get("status").toString()));
        } else {
            role.setStatus(1);
        }
        
        // 设置创建和更新时间
        Date now = new Date();
        role.setCreateTime(now);
        role.setUpdateTime(now);
        
        sysRoleService.addRole(role);
        return Result.success();
    }

    /**
     * 更新角色
     */
    @PutMapping
    public Result<Void> updateRole(@RequestBody Map<String, Object> requestBody) {
        // 创建角色实体对象
        SysRole role = new SysRole();
        
        // 字段映射：id -> roleId
        if (requestBody.containsKey("id")) {
            role.setRoleId(Long.valueOf(requestBody.get("id").toString()));
        }
        
        // 字段映射：roleName -> roleName (名称一致，直接映射)
        if (requestBody.containsKey("roleName")) {
            role.setRoleName(requestBody.get("roleName").toString());
        }
        
        // 字段映射：roleKey -> roleCode
        if (requestBody.containsKey("roleKey")) {
            role.setRoleCode(requestBody.get("roleKey").toString());
        }
        
        // 字段映射：remark -> description
        if (requestBody.containsKey("remark")) {
            role.setDescription(requestBody.get("remark").toString());
        }
        
        // 新增字段映射：sort -> sort
        if (requestBody.containsKey("sort")) {
            role.setSort(Integer.valueOf(requestBody.get("sort").toString()));
        }
        
        // 新增字段映射：dataScope -> dataScope
        if (requestBody.containsKey("dataScope")) {
            role.setDataScope(Integer.valueOf(requestBody.get("dataScope").toString()));
        }
        
        // 新增字段映射：status -> status
        if (requestBody.containsKey("status")) {
            role.setStatus(Integer.valueOf(requestBody.get("status").toString()));
        }
        
        // 设置更新时间
        role.setUpdateTime(new Date());
        
        // 调用服务层更新角色
        sysRoleService.updateRole(role);
        return Result.success();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return Result.success();
    }

    /**
     * 获取角色权限列表
     */
    @GetMapping("/{id}/permissions")
    public Result<List<Long>> getRolePermissions(@PathVariable Long id) {
        List<Long> permissionIds = sysRoleService.getRolePermissionIds(id);
        return Result.success(permissionIds);
    }

    /**
     * 分配角色权限
     */
    @PostMapping("/{id}/permissions")
    public Result<Void> assignRolePermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(id, permissionIds);
        return Result.success();
    }
}