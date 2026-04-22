package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 订单商品详情实体类
 * 对应数据库中的order_item表
 */
@Data
@TableName("order_item")
public class OrderItem {

    /**
     * 订单商品ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单编号
     */
    private String orderNo;

    /**
     * 商品/服务ID
     */
    private Long itemId;

    /**
     * 商品/服务名称
     */
    private String itemName;

    /**
     * 商品/服务类型：0-服务项目，1-商品
     */
    private Integer itemType;

    /**
     * 单价
     */
    private BigDecimal price;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 小计金额
     */
    private BigDecimal subtotalAmount;

    /**
     * 备注
     */
    private String remark;
}