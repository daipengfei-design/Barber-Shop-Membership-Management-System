package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.Product;
import com.barbershop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 产品控制器
 * 处理产品相关的HTTP请求
 */
@RestController
@RequestMapping("/product")
@CrossOrigin
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * 获取所有产品
     * @param page 当前页码
     * @param pageSize 每页大小
     * @param keyword 关键词（产品名称或条码）
     * @param categoryId 分类ID
     * @param sortBy 排序字段
     * @param sortDesc 是否降序
     * @return 产品列表
     */
    @GetMapping("/list")
    public Result getAllProducts(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false, defaultValue = "false") Boolean sortDesc
    ) {
        return productService.getAllProducts(page, pageSize, keyword, categoryId, sortBy, sortDesc);
    }

    /**
     * 根据产品ID获取产品
     * @param id 产品ID
     * @return 产品信息
     */
    @GetMapping("/{id}")
    public Result getProductById(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        if (product == null) {
            return Result.error("产品不存在");
        }
        return Result.success(product);
    }



    /**
     * 根据类别ID获取产品列表
     * @param categoryId 类别ID
     * @return 产品列表
     */
    @GetMapping("/list/category/{categoryId}")
    public Result getProductsByCategoryId(@PathVariable Long categoryId) {
        List<Product> products = productService.getProductsByCategoryId(categoryId);
        return Result.success(products);
    }

    /**
     * 根据品牌ID获取产品列表
     * @param brandId 品牌ID
     * @return 产品列表
     */
    @GetMapping("/list/brand/{brandId}")
    public Result getProductsByBrandId(@PathVariable Long brandId) {
        List<Product> products = productService.getProductsByBrandId(brandId);
        return Result.success(products);
    }

    /**
     * 根据状态获取产品列表
     * @param status 状态：0-下架，1-上架
     * @return 产品列表
     */
    @GetMapping("/list/status/{status}")
    public Result getProductsByStatus(@PathVariable Integer status) {
        List<Product> products = productService.getProductsByStatus(status);
        return Result.success(products);
    }



    /**
     * 新增产品
     * @param product 产品信息
     * @return 操作结果
     */
    @PostMapping
    public Result addProduct(@RequestBody Product product) {
        return productService.addProduct(product);
    }

    /**
     * 更新产品
     * @param product 产品信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateProduct(@RequestBody Product product) {
        return productService.updateProduct(product);
    }

    /**
     * 删除产品
     * @param id 产品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteProduct(@PathVariable Long id) {
        return productService.deleteProduct(id);
    }

    /**
     * 批量删除产品
     * @param ids 产品ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result batchDeleteProduct(@RequestBody List<Long> ids) {
        return productService.batchDeleteProduct(ids);
    }

    /**
     * 更新产品状态
     * @param id 产品ID
     * @param status 状态：0-下架，1-上架
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result updateProductStatus(@RequestParam Long id, @RequestParam Integer status) {
        return productService.updateProductStatus(id, status);
    }


}