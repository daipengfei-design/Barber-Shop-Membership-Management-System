package com.barbershop.service.impl;

import com.barbershop.entity.ProductCategory;
import com.barbershop.service.ProductCategoryService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.barbershop.dao.ProductCategoryDao;
import org.springframework.stereotype.Service;

/**
 * 产品分类服务实现类
 */
@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryDao, ProductCategory> implements ProductCategoryService {
    
    /**
     * 根据ID获取产品分类（包括已删除的）
     * @param id 分类ID
     * @return 产品分类信息
     */
    @Override
    public ProductCategory getCategoryByIdIncludingDeleted(Long id) {
        if (id == null) {
            return null;
        }
        
        // 使用自定义SQL查询，包括已删除的记录
        return baseMapper.getCategoryByIdIncludingDeleted(id);
    }
}