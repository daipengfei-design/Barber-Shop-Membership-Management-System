package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.BrandDao;
import com.barbershop.entity.Brand;
import com.barbershop.service.BrandService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 品牌服务实现类
 */
@Service
public class BrandServiceImpl extends ServiceImpl<BrandDao, Brand> implements BrandService {

    @Override
    public Page<Brand> getBrandList(Page<Brand> page, String keyword) {
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        
        // 如果有关键词，按品牌名称模糊查询
        if (StringUtils.hasText(keyword)) {
            queryWrapper.like("name", keyword);
        }
        
        // 按排序字段升序排序
        queryWrapper.orderByAsc("sort");
        
        return this.page(page, queryWrapper);
    }

    @Override
    public List<Brand> getEnabledBrandList() {
        QueryWrapper<Brand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", 1); // 只查询启用的品牌
        queryWrapper.orderByAsc("sort");
        
        return this.list(queryWrapper);
    }

    @Override
    public Brand getBrandById(Long id) {
        return this.getById(id);
    }

    @Override
    public boolean addBrand(Brand brand) {
        // 设置创建时间和更新时间
        Date now = new Date();
        brand.setCreateTime(now);
        brand.setUpdateTime(now);
        
        // 如果没有设置状态，默认启用
        if (brand.getStatus() == null) {
            brand.setStatus(1);
        }
        
        // 如果没有设置排序，默认为0
        if (brand.getSortOrder() == null) {
            brand.setSortOrder(0);
        }
        
        return this.save(brand);
    }

    @Override
    public boolean updateBrand(Brand brand) {
        // 设置更新时间
        brand.setUpdateTime(new Date());
        
        return this.updateById(brand);
    }

    @Override
    public boolean deleteBrand(Long id) {
        return this.removeById(id);
    }
}