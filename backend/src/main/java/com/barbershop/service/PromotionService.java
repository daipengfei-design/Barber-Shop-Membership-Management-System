package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.common.Result;
import com.barbershop.entity.Promotion;

import java.util.List;
import java.util.Map;

/**
 * 促销活动服务接口
 */
public interface PromotionService extends IService<Promotion> {

    /**
     * 获取当前生效的促销活动列表
     * @return 生效的促销活动列表
     */
    List<Promotion> getActivePromotions();

    /**
     * 计算订单的促销优惠金额
     * @param orderAmount 订单金额
     * @return 优惠金额
     */
    Double calculatePromotionDiscount(Double orderAmount);

    /**
     * 分页获取促销活动列表
     * @param page 页码
     * @param pageSize 每页数量
     * @param type 活动类型（可选）
     * @return 分页结果
     */
    Result getPromotionsWithPagination(Integer page, Integer pageSize, Integer type);

    /**
     * 获取促销活动详情（包含关联的产品和服务）
     * @param promotionId 促销活动ID
     * @return 促销活动详情
     */
    Promotion getPromotionDetail(Long promotionId);

    /**
     * 保存促销活动（包含关联的产品和服务）
     * @param promotion 促销活动信息
     * @return 保存结果
     */
    Result savePromotionWithAssociations(Promotion promotion);

    /**
     * 更新促销活动关联的产品
     * @param promotionId 促销活动ID
     * @param productIds 产品ID列表
     * @return 更新结果
     */
    Result updatePromotionProducts(Long promotionId, List<Long> productIds);

    /**
     * 更新促销活动关联的服务
     * @param promotionId 促销活动ID
     * @param serviceIds 服务ID列表
     * @return 更新结果
     */
    Result updatePromotionServices(Long promotionId, List<Long> serviceIds);

    /**
     * 获取可用的产品和服务列表
     * @return 包含产品列表和服务列表的Map
     */
    Map<String, Object> getAvailableProductsAndServices();
}