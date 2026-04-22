package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.common.Result;
import com.barbershop.dao.PromotionDao;
import com.barbershop.dao.PromotionProductDao;
import com.barbershop.dao.PromotionServiceItemDao;
import com.barbershop.dao.ProductDao;
import com.barbershop.dao.ServiceItemDao;
import com.barbershop.entity.Promotion;
import com.barbershop.entity.Product;
import com.barbershop.entity.ServiceItem;
import com.barbershop.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;

import java.math.BigDecimal;
import java.util.List;

/**
 * 促销活动服务实现类
 */
@Service
public class PromotionServiceImpl extends ServiceImpl<PromotionDao, Promotion> implements PromotionService {

    @Autowired
    private PromotionDao promotionDao;

    @Autowired
    private PromotionProductDao promotionProductDao;

    @Autowired
    private PromotionServiceItemDao promotionServiceItemDao;

    @Autowired
    private ProductDao productDao;

    @Autowired
    private ServiceItemDao serviceItemDao;

    /**
     * 获取当前生效的促销活动列表
     * @return 生效的促销活动列表
     */
    @Override
    public List<Promotion> getActivePromotions() {
        return promotionDao.selectActivePromotions();
    }

    /**
     * 计算订单的促销优惠金额
     * @param orderAmount 订单金额
     * @return 优惠金额
     */
    @Override
    public Double calculatePromotionDiscount(Double orderAmount) {
        List<Promotion> activePromotions = getActivePromotions();
        if (activePromotions.isEmpty()) {
            return 0.0;
        }

        Double maxDiscount = 0.0;
        for (Promotion promotion : activePromotions) {
            Double discount = calculatePromotionDiscount(orderAmount, promotion);
            if (discount > maxDiscount) {
                maxDiscount = discount;
            }
        }

        return maxDiscount;
    }

    /**
     * 计算单个促销活动的优惠金额
     * @param orderAmount 订单金额
     * @param promotion 促销活动
     * @return 优惠金额
     */
    private Double calculatePromotionDiscount(Double orderAmount, Promotion promotion) {
        switch (promotion.getType()) {
            case 1: // 限时折扣
                if (promotion.getDiscount() != null) {
                    return orderAmount * (1 - promotion.getDiscount().doubleValue());
                }
                break;
            case 2: // 满减活动
                if (promotion.getMinSpend() != null && promotion.getDiscountAmount() != null) {
                    if (orderAmount >= promotion.getMinSpend().doubleValue()) {
                        return promotion.getDiscountAmount().doubleValue();
                    }
                }
                break;
            // 其他类型的促销活动可以在这里扩展
        }
        return 0.0;
    }

    /**
     * 分页获取促销活动列表
     * @param page 页码
     * @param pageSize 每页数量
     * @param type 活动类型（可选）
     * @return 分页结果
     */
    @Override
    public Result getPromotionsWithPagination(Integer page, Integer pageSize, Integer type) {
        try {
            // 使用MyBatis-Plus的分页查询
            Page<Promotion> pageParam = new Page<>(page, pageSize);
            
            // 构建查询条件
            QueryWrapper<Promotion> queryWrapper = new QueryWrapper<>();
            
            // 按类型筛选
            if (type != null) {
                queryWrapper.eq("type", type);
            }
            
            // 按创建时间降序排序
            queryWrapper.orderByDesc("create_time");
            
            // 执行分页查询
            Page<Promotion> resultPage = this.page(pageParam, queryWrapper);
            
            // 构建返回结果
            Map<String, Object> resultMap = new HashMap<>();
            resultMap.put("list", resultPage.getRecords());
            resultMap.put("total", resultPage.getTotal());
            resultMap.put("page", page);
            resultMap.put("pageSize", pageSize);
            
            return Result.success(resultMap);
        } catch (Exception e) {
            return Result.error("查询促销活动列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取促销活动详情（包含关联的产品和服务）
     * @param promotionId 促销活动ID
     * @return 促销活动详情
     */
    @Override
    public Promotion getPromotionDetail(Long promotionId) {
        Promotion promotion = this.getById(promotionId);
        if (promotion != null) {
            // 查询关联的产品ID列表
            List<Long> productIds = promotionProductDao.selectProductIdsByPromotionId(promotionId);
            promotion.setProductIds(productIds);
            
            // 查询关联的服务ID列表
            List<Long> serviceIds = promotionServiceItemDao.selectServiceIdsByPromotionId(promotionId);
            promotion.setServiceIds(serviceIds);
        }
        return promotion;
    }

    /**
     * 保存促销活动（包含关联的产品和服务）
     * @param promotion 促销活动信息
     * @return 保存结果
     */
    @Override
    @Transactional
    public Result savePromotionWithAssociations(Promotion promotion) {
        try {
            // 保存促销活动基本信息
            boolean success;
            if (promotion.getId() != null) {
                // 更新操作：使用UpdateWrapper来确保null值被更新
                UpdateWrapper<Promotion> updateWrapper = new UpdateWrapper<>();
                updateWrapper.eq("id", promotion.getId());
                
                // 设置所有字段，包括可能为null的字段
                updateWrapper.set("name", promotion.getName());
                updateWrapper.set("type", promotion.getType());
                updateWrapper.set("description", promotion.getDescription());
                updateWrapper.set("apply_scope", promotion.getApplyScope());
                updateWrapper.set("start_time", promotion.getStartTime());
                updateWrapper.set("end_time", promotion.getEndTime());
                updateWrapper.set("status", promotion.getStatus());
                
                // 根据活动类型设置相应的字段，并清空不需要的字段
                if (promotion.getType() == 1) { // 折扣类型
                    updateWrapper.set("discount", promotion.getDiscount());
                    updateWrapper.set("min_spend", null); // 清空满减相关字段
                    updateWrapper.set("discount_amount", null); // 清空满减相关字段
                } else if (promotion.getType() == 2) { // 满减类型
                    updateWrapper.set("min_spend", promotion.getMinSpend());
                    updateWrapper.set("discount_amount", promotion.getDiscountAmount());
                    updateWrapper.set("discount", null); // 清空折扣字段
                }
                
                success = this.update(updateWrapper);
            } else {
                // 新增操作：直接使用save方法
                // 根据活动类型清理不需要的字段
                if (promotion.getType() == 1) { // 折扣类型
                    promotion.setMinSpend(null);
                    promotion.setDiscountAmount(null);
                } else if (promotion.getType() == 2) { // 满减类型
                    promotion.setDiscount(null);
                }
                success = this.save(promotion);
            }
            
            if (!success) {
                return Result.error("保存促销活动失败");
            }

            Long promotionId = promotion.getId();
            
            // 根据适用范围处理关联关系
            if (promotion.getApplyScope() == 1) { // 全场通用
                // 删除所有关联的产品和服务
                promotionProductDao.deleteByPromotionId(promotionId);
                promotionServiceItemDao.deleteByPromotionId(promotionId);
            } else if (promotion.getApplyScope() == 2) { // 指定产品和服务
                // 处理产品关联 - 无论是否为空数组都执行删除操作
                promotionProductDao.deleteByPromotionId(promotionId);
                if (promotion.getProductIds() != null && !promotion.getProductIds().isEmpty()) {
                    promotionProductDao.batchInsert(promotionId, promotion.getProductIds());
                }
                
                // 处理服务关联 - 无论是否为空数组都执行删除操作
                promotionServiceItemDao.deleteByPromotionId(promotionId);
                if (promotion.getServiceIds() != null && !promotion.getServiceIds().isEmpty()) {
                    promotionServiceItemDao.batchInsert(promotionId, promotion.getServiceIds());
                }
            }

            return Result.success("保存成功");
        } catch (Exception e) {
            return Result.error("保存促销活动失败: " + e.getMessage());
        }
    }

    /**
     * 更新促销活动关联的产品
     * @param promotionId 促销活动ID
     * @param productIds 产品ID列表
     * @return 更新结果
     */
    @Override
    @Transactional
    public Result updatePromotionProducts(Long promotionId, List<Long> productIds) {
        try {
            // 删除旧的关联产品
            promotionProductDao.deleteByPromotionId(promotionId);
            
            // 插入新的关联产品
            if (productIds != null && !productIds.isEmpty()) {
                promotionProductDao.batchInsert(promotionId, productIds);
            }
            
            return Result.success("更新关联产品成功");
        } catch (Exception e) {
            return Result.error("更新关联产品失败: " + e.getMessage());
        }
    }

    /**
     * 更新促销活动关联的服务
     * @param promotionId 促销活动ID
     * @param serviceIds 服务ID列表
     * @return 更新结果
     */
    @Override
    @Transactional
    public Result updatePromotionServices(Long promotionId, List<Long> serviceIds) {
        try {
            // 删除旧的关联服务
            promotionServiceItemDao.deleteByPromotionId(promotionId);
            
            // 插入新的关联服务
            if (serviceIds != null && !serviceIds.isEmpty()) {
                promotionServiceItemDao.batchInsert(promotionId, serviceIds);
            }
            
            return Result.success("更新关联服务成功");
        } catch (Exception e) {
            return Result.error("更新关联服务失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用的产品和服务列表
     * @return 包含产品列表和服务列表的Map
     */
    @Override
    public Map<String, Object> getAvailableProductsAndServices() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取所有上架的产品
        List<Product> products = productDao.selectByStatus(1);
        result.put("products", products);
        
        // 获取所有上架的服务
        List<ServiceItem> services = serviceItemDao.selectList(null);
        result.put("services", services);
        
        return result;
    }
}