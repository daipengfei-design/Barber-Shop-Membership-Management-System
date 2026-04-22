package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 服务项目实体类
 * 对应数据库中的service_item表
 */
@Data
@TableName("service_item")
public class ServiceItem {

    /**
     * 服务项目ID
     */
    @TableId(type = IdType.AUTO, value = "service_id")
    private Long id;

    /**
     * 服务项目名称
     */
    @TableField("service_name")
    private String name;

    /**
     * 服务分类ID
     */
    private Long categoryId;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 服务时长（分钟）
     */
    private Integer duration;

    /**
     * 服务描述
     */
    private String description;

    /**
     * 服务图片URL
     */
    @TableField("image_url")
    private String imageUrl;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态：0-下架，1-上架
     */
    private Integer status;

    /**
     * 服务评分(0-5)
     */
    private BigDecimal rating;

    /**
     * 预约量
     */
    private Integer bookings;

    /**
     * 适用性别：0-通用，1-男，2-女
     */
    @TableField("apply_gender")
    private Integer applyGender;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;
}