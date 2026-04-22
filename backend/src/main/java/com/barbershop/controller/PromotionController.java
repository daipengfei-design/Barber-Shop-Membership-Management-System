package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.Promotion;
import com.barbershop.service.PromotionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 促销活动控制器
 */
@RestController
@RequestMapping("/promotion")
@CrossOrigin
public class PromotionController {

    @Autowired
    private PromotionService promotionService;

    /**
     * 获取所有促销活动列表
     * @return 促销活动列表
     */
    @GetMapping("/list")
    public Result getPromotionList() {
        List<Promotion> promotions = promotionService.list();
        return Result.success(promotions);
    }

    /**
     * 获取当前生效的促销活动列表
     * @return 生效的促销活动列表
     */
    @GetMapping("/active")
    public Result getActivePromotions() {
        List<Promotion> promotions = promotionService.getActivePromotions();
        return Result.success(promotions);
    }

    /**
     * 根据ID获取促销活动详情
     * @param id 促销活动ID
     * @return 促销活动详情
     */
    @GetMapping("/detail/{id}")
    public Result getPromotionDetail(@PathVariable Long id) {
        Promotion promotion = promotionService.getById(id);
        return Result.success(promotion);
    }

    /**
     * 添加促销活动
     * @param promotion 促销活动信息
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result addPromotion(@RequestBody Promotion promotion) {
        boolean success = promotionService.save(promotion);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }

    /**
     * 更新促销活动
     * @param promotion 促销活动信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result updatePromotion(@RequestBody Promotion promotion) {
        boolean success = promotionService.updateById(promotion);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 删除促销活动
     * @param id 促销活动ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result deletePromotion(@PathVariable Long id) {
        boolean success = promotionService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

    /**
     * 计算订单优惠金额
     * @param orderAmount 订单金额
     * @return 优惠金额
     */
    @GetMapping("/calculate-discount")
    public Result calculateDiscount(@RequestParam Double orderAmount) {
        Double discount = promotionService.calculatePromotionDiscount(orderAmount);
        return Result.success(discount);
    }

    /**
     * 分页获取促销活动列表
     * @param page 页码
     * @param pageSize 每页数量
     * @param type 活动类型（可选）
     * @return 分页结果
     */
    @GetMapping("/list-page")
    public Result getPromotionsWithPagination(
            @RequestParam Integer page,
            @RequestParam Integer pageSize,
            @RequestParam(value = "type", required = false) String type) {
        // 将字符串类型的type转换为Integer，处理null值
        Integer typeValue = null;
        if (type != null && !type.equals("null") && !type.isEmpty()) {
            try {
                typeValue = Integer.parseInt(type);
            } catch (NumberFormatException e) {
                // 如果转换失败，保持为null
                typeValue = null;
            }
        }
        return promotionService.getPromotionsWithPagination(page, pageSize, typeValue);
    }

    /**
     * 获取促销活动详情（包含关联的产品和服务信息）
     * @param id 促销活动ID
     * @return 促销活动详情（包含关联的产品和服务ID列表）
     */
    @GetMapping("/detail-with-associations/{id}")
    public Result getPromotionDetailWithAssociations(@PathVariable Long id) {
        Promotion promotion = promotionService.getPromotionDetail(id);
        return Result.success(promotion);
    }

    /**
     * 保存促销活动及关联的产品/服务关系
     * @param promotion 促销活动信息（包含productIds和serviceIds字段）
     * @return 保存结果
     */
    @PostMapping("/save-with-associations")
    public Result savePromotionWithAssociations(@RequestBody Promotion promotion) {
        return promotionService.savePromotionWithAssociations(promotion);
    }

    /**
     * 更新促销活动关联的产品
     * @param promotionId 促销活动ID
     * @param productIds 产品ID列表
     * @return 更新结果
     */
    @PutMapping("/update-products/{promotionId}")
    public Result updatePromotionProducts(
            @PathVariable Long promotionId,
            @RequestBody List<Long> productIds) {
        return promotionService.updatePromotionProducts(promotionId, productIds);
    }

    /**
     * 更新促销活动关联的服务
     * @param promotionId 促销活动ID
     * @param serviceIds 服务ID列表
     * @return 更新结果
     */
    @PutMapping("/update-services/{promotionId}")
    public Result updatePromotionServices(
            @PathVariable Long promotionId,
            @RequestBody List<Long> serviceIds) {
        return promotionService.updatePromotionServices(promotionId, serviceIds);
    }

    /**
     * 获取可用的产品和服务列表
     * @return 包含产品列表和服务列表的Map
     */
    @GetMapping("/available-products-services")
    public Result getAvailableProductsAndServices() {
        Map<String, Object> result = promotionService.getAvailableProductsAndServices();
        return Result.success(result);
    }
}