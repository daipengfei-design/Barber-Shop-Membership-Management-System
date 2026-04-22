package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员等级实体类
 * 对应数据库中的member_level表
 */
@Data
@TableName("member_level")
public class MemberLevel {

    /**
     * 等级ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 等级名称
     */
    @TableField("level_name")
    private String name;

    /**
     * 等级标识
     */
    private String levelKey;

    /**
     * 所需积分
     */
    @TableField("min_points")
    private Integer requiredPoints;

    /**
     * 所需消费金额
     */
    @TableField("min_consume")
    private BigDecimal requiredConsume;

    /**
     * 折扣比例（如：95表示95折）
     */
    @TableField("discount")
    private Integer discountRate;

    /**
     * 积分倍数（如：1.2表示消费1元获得1.2积分）
     */
    private Double pointsMultiple;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 等级描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}