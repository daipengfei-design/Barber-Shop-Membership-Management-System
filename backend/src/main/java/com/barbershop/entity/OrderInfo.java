package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单实体类
 * 对应数据库中的order_main表
 */
@Data
@TableName("order_main")
public class OrderInfo {

    /**
     * 订单ID
     */
    @TableId(value = "order_id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 会员ID
     */
    private Long memberId;

    /**
     * 员工ID
     */
    @TableField("employee_id")
    private Long staffId;

    /**
     * 订单总金额
     */
    private BigDecimal totalAmount;

    /**
     * 实际支付金额
     */
    @TableField("actual_amount")
    private BigDecimal payAmount;

    /**
     * 优惠金额
     */
    @TableField("discount_amount")
    private BigDecimal discountAmount;

    /**
     * 支付方式：1-现金，2-微信，3-支付宝，4-余额
     */
    @TableField("payment_method")
    private Integer payType;

    /**
     * 订单状态：1-待支付，2-已支付，3-已完成，4-已取消
     */
    private Integer status;

    /**
     * 订单类型：0-服务订单，1-产品订单，2-充值订单
     */
    private Integer orderType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}