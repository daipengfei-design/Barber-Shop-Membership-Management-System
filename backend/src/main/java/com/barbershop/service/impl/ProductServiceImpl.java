package com.barbershop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.common.Result;
import com.barbershop.dao.ProductDao;
import com.barbershop.entity.Product;
import com.barbershop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * 产品服务实现类
 * 实现产品相关的业务逻辑
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductDao, Product> implements ProductService {

    @Autowired
    private ProductDao productDao;

    /**
     * 获取所有产品列表
     * @param page 当前页码
     * @param pageSize 每页大小
     * @param keyword 关键词（产品名称或条码）
     * @param categoryId 分类ID
     * @param sortBy 排序字段
     * @param sortDesc 是否降序
     * @return 产品列表
     */
    @Override
    public Result getAllProducts(Integer page, Integer pageSize, String keyword, Long categoryId, String sortBy, Boolean sortDesc) {
        try {
            // 使用MyBatis-Plus的分页查询
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> pageParam = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, pageSize);
            
            // 构建查询条件
            com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Product> queryWrapper = 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
            
            // 关键词搜索（产品名称或条码）
            if (StringUtils.hasText(keyword)) {
                queryWrapper.and(wrapper -> 
                    wrapper.like("product_name", keyword).or().like("product_no", keyword));
            }
            
            // 分类筛选
            if (categoryId != null) {
                queryWrapper.eq("category_id", categoryId);
            }
            
            // 只查询上架的产品（status=1）
            queryWrapper.eq("status", 1);
            
            // 排序
            if (StringUtils.hasText(sortBy)) {
                if (sortDesc != null && sortDesc) {
                    queryWrapper.orderByDesc(sortBy);
                } else {
                    queryWrapper.orderByAsc(sortBy);
                }
            } else {
                // 默认按ID降序
                queryWrapper.orderByDesc("product_id");
            }
            
            // 执行分页查询
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<Product> resultPage = 
                this.page(pageParam, queryWrapper);
            
            // 构建返回结果
            java.util.Map<String, Object> resultMap = new java.util.HashMap<>();
            resultMap.put("records", resultPage.getRecords());
            resultMap.put("total", resultPage.getTotal());
            resultMap.put("current", page);
            resultMap.put("pages", resultPage.getPages());
            
            return Result.success(resultMap);
        } catch (Exception e) {
            return Result.error("查询产品列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据产品ID获取产品信息
     * @param id 产品ID
     * @return 产品信息
     */
    @Override
    public Product getProductById(Long id) {
        return productDao.selectById(id);
    }



    /**
     * 根据类别ID获取产品列表
     * @param categoryId 类别ID
     * @return 产品列表
     */
    @Override
    public List<Product> getProductsByCategoryId(Long categoryId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Product> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("category_id", categoryId);
        queryWrapper.eq("status", 1); // 只查询上架的产品
        queryWrapper.orderByAsc("sort", "product_id");
        return this.list(queryWrapper);
    }

    /**
     * 根据品牌ID获取产品列表
     * @param brandId 品牌ID
     * @return 产品列表
     */
    @Override
    public List<Product> getProductsByBrandId(Long brandId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Product> queryWrapper = 
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("brand_id", brandId);
        queryWrapper.eq("status", 1); // 只查询上架的产品
        queryWrapper.orderByAsc("sort", "product_id");
        return this.list(queryWrapper);
    }

    /**
     * 根据状态获取产品列表
     * @param status 状态：0-下架，1-上架
     * @return 产品列表
     */
    @Override
    public List<Product> getProductsByStatus(Integer status) {
        return productDao.selectByStatus(status);
    }

    /**
     * 新增产品
     * @param product 产品信息
     * @return 操作结果
     */
    @Override
    public Result addProduct(Product product) {
        // 参数验证
        if (!StringUtils.hasText(product.getName())) {
            return Result.error("产品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("产品价格必须大于等于0");
        }
        if (product.getCostPrice() == null || product.getCostPrice().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("成本价格必须大于等于0");
        }
        if (!StringUtils.hasText(product.getUnit())) {
            return Result.error("产品单位不能为空");
        }
        if (product.getUnit().length() < 1 || product.getUnit().length() > 10) {
            return Result.error("产品单位长度必须在1到10个字符之间");
        }

        product.setCreateTime(new Date());
        product.setUpdateTime(new Date());

        int result = productDao.insert(product);
        if (result > 0) {
            return Result.success("产品添加成功");
        } else {
            return Result.error("产品添加失败");
        }
    }

    /**
     * 更新产品信息
     * @param product 产品信息
     * @return 操作结果
     */
    @Override
    public Result updateProduct(Product product) {
        // 参数验证
        if (product.getId() == null) {
            return Result.error("产品ID不能为空");
        }
        if (!StringUtils.hasText(product.getName())) {
            return Result.error("产品名称不能为空");
        }
        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("产品价格必须大于等于0");
        }
        if (product.getCostPrice() == null || product.getCostPrice().compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("成本价格必须大于等于0");
        }
        // 确保unit字段不为null
        if (product.getUnit() == null) {
            product.setUnit("个");
        }
        // 单位字段验证更加宽松，只检查不为空
        if (!StringUtils.hasText(product.getUnit())) {
            return Result.error("产品单位不能为空");
        }

        product.setUpdateTime(new Date());

        int result = productDao.updateById(product);
        if (result > 0) {
            return Result.success("产品更新成功");
        } else {
            return Result.error("产品更新失败");
        }
    }

    /**
     * 删除产品
     * @param id 产品ID
     * @return 操作结果
     */
    @Override
    public Result deleteProduct(Long id) {
        if (id == null) {
            return Result.error("产品ID不能为空");
        }

        int result = productDao.deleteById(id);
        if (result > 0) {
            return Result.success("产品删除成功");
        } else {
            return Result.error("产品删除失败");
        }
    }

    /**
     * 批量删除产品
     * @param ids 产品ID列表
     * @return 操作结果
     */
    @Override
    public Result batchDeleteProduct(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Result.error("产品ID列表不能为空");
        }

        int result = productDao.deleteBatchIds(ids);
        if (result > 0) {
            return Result.success("产品批量删除成功");
        } else {
            return Result.error("产品批量删除失败");
        }
    }

    /**
     * 更新产品状态
     * @param id 产品ID
     * @param status 状态：0-下架，1-上架
     * @return 操作结果
     */
    @Override
    public Result updateProductStatus(Long id, Integer status) {
        if (id == null) {
            return Result.error("产品ID不能为空");
        }
        if (status == null || (status != 0 && status != 1)) {
            return Result.error("产品状态无效");
        }

        Product product = new Product();
        product.setId(id);
        product.setStatus(status);
        product.setUpdateTime(new Date());

        int result = productDao.updateById(product);
        if (result > 0) {
            return Result.success("产品状态更新成功");
        } else {
            return Result.error("产品状态更新失败");
        }
    }


}