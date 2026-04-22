package com.barbershop.dao;

import com.barbershop.entity.ProductCategory;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 产品分类DAO接口
 */
@Mapper
public interface ProductCategoryDao extends BaseMapper<ProductCategory> {
    
    /**
     * 根据ID获取产品分类（包括已删除的）
     * @param id 分类ID
     * @return 产品分类信息
     */
    ProductCategory getCategoryByIdIncludingDeleted(Long id);
}