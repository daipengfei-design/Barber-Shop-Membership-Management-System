package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 系统权限实体类
 * 对应数据库中的sys_permission表
 */
@Data
@TableName("sys_permission")
public class SysPermission {

    /**
     * 权限ID
     */
    @TableId(type = IdType.AUTO)
    private Long permissionId;

    /**
     * 权限名称
     */
    private String permissionName;

    /**
     * 权限编码
     */
    private String permissionCode;

    /**
     * 权限类型：1-菜单权限，2-按钮权限，3-接口权限
     */
    private Integer permissionType;

    /**
     * 父权限ID
     */
    private Long parentId;

    /**
     * 菜单路径
     */
    private String menuPath;

    /**
     * 接口路径
     */
    private String apiPath;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 图标（菜单权限使用）
     */
    private String icon;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 子权限列表（用于树形结构）
     */
    @TableField(exist = false)
    private List<SysPermission> children;

    /**
     * 构建权限树形结构
     */
    private List<SysPermission> buildPermissionTree(List<SysPermission> permissions, Long parentId) {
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