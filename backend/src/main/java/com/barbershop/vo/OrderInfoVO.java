package com.barbershop.vo;

import com.barbershop.entity.OrderInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 订单信息VO类
 * 包含会员和员工信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderInfoVO extends OrderInfo {

    /**
     * 会员姓名
     */
    private String memberName;

    /**
     * 会员电话
     */
    private String memberPhone;

    /**
     * 员工姓名
     */
    private String employeeName;

    /**
     * 支付方式文本
     */
    private String paymentMethodText;

    /**
     * 订单状态文本
     */
    private String statusText;
}