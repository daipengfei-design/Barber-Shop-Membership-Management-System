package com.barbershop.controller;

import com.barbershop.entity.ProductCategory;
import com.barbershop.service.ProductCategoryService;
import com.barbershop.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
/**
 * 产品分类控制器
 * 提供产品分类的增删改查 API 接口
 */
@RestController
@RequestMapping("/product-category")
@CrossOrigin
public class ProductCategoryController {

    @Autowired
    private ProductCategoryService productCategoryService;

    /**
     * 获取产品分类列表
     * @return 产品分类列表
     */
    @GetMapping
    public Result<List<ProductCategory>> getCategories() {
        List<ProductCategory> categories = productCategoryService.list();
        return Result.success(categories);
    }

    /**
     * 根据ID获取产品分类信息（包括已删除的）
     * @param id 分类ID
     * @return 分类信息
     */
    @GetMapping("/{id}")
    public Result<ProductCategory> getCategoryById(@PathVariable Long id) {
        // 使用自定义查询，包括已删除的分类
        ProductCategory category = productCategoryService.getCategoryByIdIncludingDeleted(id);
        if (category == null) {
            return Result.error("产品分类不存在");
        }
        return Result.success(category);
    }

    /**
     * 添加产品分类
     * @param productCategory 产品分类信息
     * @return 添加结果
     */
    @PostMapping
    public Result<ProductCategory> addCategory(@RequestBody ProductCategory productCategory) {
        productCategoryService.save(productCategory);
        return Result.success(productCategory);
    }

    /**
     * 更新产品分类
     * @param productCategory 产品分类信息
     * @return 更新结果
     */
    @PutMapping
    public Result<ProductCategory> updateCategory(@RequestBody ProductCategory productCategory) {
        // 验证产品分类是否存在
        ProductCategory existingCategory = productCategoryService.getById(productCategory.getId());
        if (existingCategory == null) {
            return Result.error("产品分类不存在");
        }
        
        // 设置更新时间
        productCategory.setUpdateTime(new Date());
        
        // 更新产品分类
        boolean success = productCategoryService.updateById(productCategory);
        if (success) {
            // 返回更新后的完整分类信息
            ProductCategory updatedCategory = productCategoryService.getById(productCategory.getId());
            return Result.success(updatedCategory);
        } else {
            return Result.error("产品分类更新失败");
        }
    }

    /**
     * 删除产品分类
     * @param id 分类ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        productCategoryService.removeById(id);
        return Result.success();
    }
}