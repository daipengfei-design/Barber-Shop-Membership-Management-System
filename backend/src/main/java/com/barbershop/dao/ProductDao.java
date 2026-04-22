package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 产品DAO接口
 * 用于对产品表进行数据库操作
 */
@Mapper
public interface ProductDao extends BaseMapper<Product> {

    /**
     * 根据条件筛选产品列表
     * @param keyword 关键词（产品名称或条码）
     * @param categoryId 分类ID
     * @param sortBy 排序字段
     * @param sortDesc 是否降序
     * @return 产品列表
     */
    List<Product> selectWithFilters(
        @Param("keyword") String keyword,
        @Param("categoryId") Long categoryId,
        @Param("sortBy") String sortBy,
        @Param("sortDesc") Boolean sortDesc
    );

    /**
     * 根据类别ID查询产品列表
     * @param categoryId 类别ID
     * @return 产品列表
     */
    List<Product> selectByCategoryId(Long categoryId);

    /**
     * 根据产品编号查询产品信息
     * @param productNo 产品编号
     * @return 产品信息
     */
    Product selectByProductNo(String productNo);

    /**
     * 根据状态查询产品列表
     * @param status 状态：0-下架，1-上架
     * @return 产品列表
     */
    List<Product> selectByStatus(Integer status);

    /**
     * 批量更新产品库存
     * @param productId 产品ID
     * @param quantity 变更数量（正数增加，负数减少）
     * @return 更新结果
     */
    int updateStock(@Param("id") Long productId, @Param("quantity") Integer quantity);

    /**
     * 查询库存预警产品列表
     * @return 库存预警产品列表
     */
    List<Product> selectStockWarnList();
}