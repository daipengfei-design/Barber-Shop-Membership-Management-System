package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 优惠券实体类
 */
@Data
@TableName("coupon")
public class Coupon implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 优惠券名称
     */
    private String name;

    /**
     * 优惠券类型：1-满减券，2-折扣券，3-立减券
     */
    private Integer type;

    /**
     * 优惠券面值/折扣比例
     */
    private BigDecimal value;

    /**
     * 满减金额（满X元可用）
     */
    @TableField("min_amount")
    private BigDecimal minAmount;

    /**
     * 使用范围：1-全场通用，2-指定服务，3-指定产品
     */
    @TableField("use_scope")
    private Integer useScope;

    /**
     * 有效期开始时间
     */
    @TableField("start_time")
    private Date startTime;

    /**
     * 有效期结束时间
     */
    @TableField("end_time")
    private Date endTime;

    /**
     * 发放总量
     */
    @TableField("total_limit")
    private Integer totalQuantity;

    /**
     * 已发放数量
     */
    @TableField("usage_limit")
    private Integer issuedQuantity;

    /**
     * 每人限领数量
     */
    @TableField("limit_per_person")
    private Integer limitPerPerson;

    /**
     * 状态：0-未启用，1-启用，2-已过期
     */
    private Integer status;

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