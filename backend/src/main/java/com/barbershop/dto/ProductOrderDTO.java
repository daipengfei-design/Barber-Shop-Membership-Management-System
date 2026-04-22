package com.barbershop.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * 产品订单DTO
 * 用于接收前端传递的产品订单参数
 */
@Data
public class ProductOrderDTO {
    
    /**
     * 会员ID
     */
    @NotNull(message = "会员ID不能为空")
    private Long memberId;
    
    /**
     * 员工ID
     */
    @NotNull(message = "员工ID不能为空")
    private Long staffId;
    
    /**
     * 产品ID
     */
    @NotNull(message = "产品ID不能为空")
    private Long productId;
    
    /**
     * 购买数量
     */
    @NotNull(message = "购买数量不能为空")
    @Positive(message = "购买数量必须大于0")
    private Integer quantity;
    
    /**
     * 支付方式：1-现金，2-微信，3-支付宝，4-余额
     */
    private Integer payType;
    
    /**
     * 备注
     */
    private String remark;
}