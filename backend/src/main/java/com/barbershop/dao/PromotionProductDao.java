package com.barbershop.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 促销活动关联产品DAO接口
 * 用于对promotion_product表进行数据库操作
 */
@Mapper
public interface PromotionProductDao {

    /**
     * 根据促销活动ID查询关联的产品ID列表
     * @param promotionId 促销活动ID
     * @return 产品ID列表
     */
    List<Long> selectProductIdsByPromotionId(@Param("promotionId") Long promotionId);

    /**
     * 批量插入促销活动关联产品
     * @param promotionId 促销活动ID
     * @param productIds 产品ID列表
     * @return 插入结果
     */
    int batchInsert(@Param("promotionId") Long promotionId, @Param("productIds") List<Long> productIds);

    /**
     * 根据促销活动ID删除关联的产品
     * @param promotionId 促销活动ID
     * @return 删除结果
     */
    int deleteByPromotionId(@Param("promotionId") Long promotionId);

    /**
     * 根据促销活动ID和产品ID删除关联记录
     * @param promotionId 促销活动ID
     * @param productId 产品ID
     * @return 删除结果
     */
    int deleteByPromotionIdAndProductId(@Param("promotionId") Long promotionId, @Param("productId") Long productId);
}