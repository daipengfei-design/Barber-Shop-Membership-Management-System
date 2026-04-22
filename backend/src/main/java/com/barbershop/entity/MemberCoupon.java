package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 会员优惠券实体类
 */
@Data
@TableName("member_coupon")
public class MemberCoupon implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员ID
     */
    @TableField("member_id")
    private Long memberId;

    /**
     * 优惠券ID
     */
    @TableField("coupon_id")
    private Long couponId;

    /**
     * 优惠券名称
     */
    @TableField("coupon_name")
    private String couponName;

    /**
     * 优惠券类型：1-满减券，2-折扣券，3-立减券
     */
    @TableField("coupon_type")
    private Integer couponType;

    /**
     * 优惠券面值/折扣比例
     */
    @TableField("coupon_value")
    private java.math.BigDecimal couponValue;

    /**
     * 满减金额（满X元可用）
     */
    @TableField("min_amount")
    private java.math.BigDecimal minAmount;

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
     * 使用状态：0-未使用，1-已使用，2-已过期
     */
    @TableField("use_status")
    private Integer useStatus;

    /**
     * 领取时间
     */
    @TableField("receive_time")
    private Date receiveTime;

    /**
     * 使用时间
     */
    @TableField("use_time")
    private Date useTime;

    /**
     * 使用订单ID
     */
    @TableField("order_id")
    private Long orderId;
}