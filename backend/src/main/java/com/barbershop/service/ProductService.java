package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.common.Result;
import com.barbershop.entity.Product;

import java.util.List;

/**
 * 产品服务接口
 * 定义产品相关的业务方法
 */
public interface ProductService extends IService<Product> {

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
    Result getAllProducts(Integer page, Integer pageSize, String keyword, Long categoryId, String sortBy, Boolean sortDesc);

    /**
     * 根据产品ID获取产品信息
     * @param id 产品ID
     * @return 产品信息
     */
    Product getProductById(Long id);



    /**
     * 根据类别ID获取产品列表
     * @param categoryId 类别ID
     * @return 产品列表
     */
    List<Product> getProductsByCategoryId(Long categoryId);

    /**
     * 根据品牌ID获取产品列表
     * @param brandId 品牌ID
     * @return 产品列表
     */
    List<Product> getProductsByBrandId(Long brandId);

    /**
     * 根据状态获取产品列表
     * @param status 状态：0-下架，1-上架
     * @return 产品列表
     */
    List<Product> getProductsByStatus(Integer status);

    /**
     * 新增产品
     * @param product 产品信息
     * @return 操作结果
     */
    Result addProduct(Product product);

    /**
     * 更新产品信息
     * @param product 产品信息
     * @return 操作结果
     */
    Result updateProduct(Product product);

    /**
     * 删除产品
     * @param id 产品ID
     * @return 操作结果
     */
    Result deleteProduct(Long id);

    /**
     * 批量删除产品
     * @param ids 产品ID列表
     * @return 操作结果
     */
    Result batchDeleteProduct(List<Long> ids);

    /**
     * 更新产品状态
     * @param id 产品ID
     * @param status 状态：0-下架，1-上架
     * @return 操作结果
     */
    Result updateProductStatus(Long id, Integer status);


}