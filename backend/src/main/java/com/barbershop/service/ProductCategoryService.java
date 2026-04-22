package com.barbershop.service;

import com.barbershop.entity.ProductCategory;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 产品分类服务接口
 */
public interface ProductCategoryService extends IService<ProductCategory> {
    
    /**
     * 根据ID获取产品分类信息（包括已删除的）
     * @param id 分类ID
     * @return 分类信息
     */
    ProductCategory getCategoryByIdIncludingDeleted(Long id);
}