package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 产品实体类
 * 对应数据库中的product表
 */
@Data
@TableName("product")
public class Product {

    /**
     * 产品ID
     */
    @TableId(value = "product_id", type = IdType.AUTO)
    private Long id;

    /**
     * 产品名称
     */
    @TableField("product_name")
    private String name;

    /**
     * 产品类别ID
     */
    private Long categoryId;

    /**
     * 品牌ID
     */
    private Long brandId;

    /**
     * 成本价格
     */
    @TableField("cost_price")
    private BigDecimal costPrice;

    /**
     * 销售价格
     */
    @TableField("sell_price")
    private BigDecimal price;

    /**
     * 产品描述
     */
    private String description;

    /**
     * 产品图片
     */
    @TableField("image_url")
    private String image;

    /**
     * 产品编号
     */
    @TableField("product_no")
    private String productNo;

    /**
     * 库存数量
     */
    private Integer stock;

    /**
     * 预警库存
     */
    @TableField("warn_stock")
    private Integer minStock;

    /**
     * 产品单位
     */
    private String unit;

    /**
     * 条形码
     */
    private String barcode;

    /**
     * 排序
     */
    @TableField("sort")
    private Integer sortOrder;

    /**
     * 状态：0-下架，1-上架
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
}