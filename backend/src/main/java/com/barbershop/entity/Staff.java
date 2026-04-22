package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 员工实体类
 * 对应数据库中的staff表
 */
@Data
@TableName("staff")
public class Staff {

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 员工工号
     */
    @TableField("employee_id")
    private String employeeId;
    
    /**
     * 员工姓名
     */
    @TableField("name")
    private String name;
    
    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;
    
    /**
     * 职位
     */
    @TableField("position")
    private String position;
    
    /**
     * 头像URL
     */
    @TableField("avatar")
    private String avatar;
    
    /**
     * 入职日期
     */
    @TableField("hire_date")
    private Date hireDate;
    
    /**
     * 基本工资
     */
    @TableField("salary")
    private Double salary;
    
    /**
     * 提成比例（百分比）
     */
    @TableField("commission")
    private Double commission;
    
    /**
     * 状态：1-在职，0-离职
     */
    @TableField("status")
    private Integer status;
    
    /**
     * 备注
     */
    @TableField("remark")
    private String remark;
    
    /**
     * 创建时间
     */
    @TableField("create_time")
    private Date createTime;
    
    /**
     * 更新时间
     */
    @TableField("update_time")
    private Date updateTime;
}