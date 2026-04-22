package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 促销活动实体类
 */
@Data
@TableName("promotion")
public class Promotion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 活动名称
     */
    private String name;

    /**
     * 活动类型：1-限时折扣，2-满减活动，3-买赠活动，4-会员专享
     */
    private Integer type;

    /**
     * 活动描述
     */
    private String description;

    /**
     * 折扣比例（用于限时折扣）
     */
    private BigDecimal discount;

    /**
     * 满减金额（满X元减Y元）
     */
    @TableField("min_spend")
    private BigDecimal minSpend;

    /**
     * 满减优惠金额
     */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /**
     * 适用范围：1-全场通用，2-指定服务，3-指定产品
     */
    @TableField("apply_scope")
    private Integer applyScope;

    /**
     * 活动开始时间
     */
    @TableField("start_time")
    private Date startTime;

    /**
     * 活动结束时间
     */
    @TableField("end_time")
    private Date endTime;

    /**
     * 活动状态：0-未开始，1-进行中，2-已结束
     */
    private Integer status;

    /**
     * 活动图片URL
     */
    private String image;

    /**
     * 活动标签
     */
    private String tag;

    /**
     * 活动副标题
     */
    private String subtitle;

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

    /**
     * 关联的产品ID列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<Long> productIds;

    /**
     * 关联的服务ID列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<Long> serviceIds;
}