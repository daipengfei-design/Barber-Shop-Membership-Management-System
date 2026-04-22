package com.barbershop.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.Brand;

import java.util.List;

/**
 * 品牌服务接口
 */
public interface BrandService extends IService<Brand> {
    
    /**
     * 分页查询品牌列表
     * @param page 分页参数
     * @param keyword 关键词（品牌名称）
     * @return 分页结果
     */
    Page<Brand> getBrandList(Page<Brand> page, String keyword);
    
    /**
     * 获取所有启用的品牌列表
     * @return 品牌列表
     */
    List<Brand> getEnabledBrandList();
    
    /**
     * 根据ID获取品牌
     * @param id 品牌ID
     * @return 品牌信息
     */
    Brand getBrandById(Long id);
    
    /**
     * 添加品牌
     * @param brand 品牌信息
     * @return 操作结果
     */
    boolean addBrand(Brand brand);
    
    /**
     * 更新品牌
     * @param brand 品牌信息
     * @return 操作结果
     */
    boolean updateBrand(Brand brand);
    
    /**
     * 删除品牌
     * @param id 品牌ID
     * @return 操作结果
     */
    boolean deleteBrand(Long id);
}