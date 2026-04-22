package com.barbershop.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 促销活动关联服务DAO接口
 * 用于对promotion_service表进行数据库操作
 */
@Mapper
public interface PromotionServiceItemDao {

    /**
     * 根据促销活动ID查询关联的服务ID列表
     * @param promotionId 促销活动ID
     * @return 服务ID列表
     */
    List<Long> selectServiceIdsByPromotionId(@Param("promotionId") Long promotionId);

    /**
     * 批量插入促销活动关联服务
     * @param promotionId 促销活动ID
     * @param serviceIds 服务ID列表
     * @return 插入结果
     */
    int batchInsert(@Param("promotionId") Long promotionId, @Param("serviceIds") List<Long> serviceIds);

    /**
     * 根据促销活动ID删除关联的服务
     * @param promotionId 促销活动ID
     * @return 删除结果
     */
    int deleteByPromotionId(@Param("promotionId") Long promotionId);

    /**
     * 根据促销活动ID和服务ID删除关联记录
     * @param promotionId 促销活动ID
     * @param serviceId 服务ID
     * @return 删除结果
     */
    int deleteByPromotionIdAndServiceId(@Param("promotionId") Long promotionId, @Param("serviceId") Long serviceId);
}