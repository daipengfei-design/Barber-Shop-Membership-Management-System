package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 管理员角色实体类
 * 对应数据库中的admin_role表
 */
@Data
@TableName("admin_role")
public class AdminRole {

    /**
     * 角色ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色标识
     */
    private String roleKey;

    /**
     * 角色排序
     */
    private Integer sort;

    /**
     * 数据范围：0-全部数据权限，1-本部门数据权限，2-本部门及以下数据权限，3-个人数据权限
     */
    private Integer dataScope;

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
     * 备注
     */
    private String remark;
}