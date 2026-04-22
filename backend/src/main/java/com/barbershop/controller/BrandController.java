package com.barbershop.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.barbershop.common.Result;
import com.barbershop.entity.Brand;
import com.barbershop.service.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 品牌控制器
 * 处理品牌相关的HTTP请求
 */
@RestController
@RequestMapping("/brand")
@CrossOrigin
public class BrandController {

    @Autowired
    private BrandService brandService;

    /**
     * 获取品牌列表
     * @param page 当前页码
     * @param pageSize 每页大小
     * @param keyword 关键词（品牌名称）
     * @return 品牌列表
     */
    @GetMapping("/list")
    public Result getBrandList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword
    ) {
        Page<Brand> pageParam = new Page<>(page, pageSize);
        Page<Brand> result = brandService.getBrandList(pageParam, keyword);
        return Result.success(result);
    }

    /**
     * 获取所有启用的品牌列表
     * @return 品牌列表
     */
    @GetMapping("/list/enabled")
    public Result getEnabledBrandList() {
        List<Brand> brands = brandService.getEnabledBrandList();
        return Result.success(brands);
    }

    /**
     * 根据ID获取品牌
     * @param id 品牌ID
     * @return 品牌信息
     */
    @GetMapping("/{id}")
    public Result getBrandById(@PathVariable Long id) {
        Brand brand = brandService.getBrandById(id);
        if (brand == null) {
            return Result.error("品牌不存在");
        }
        return Result.success(brand);
    }

    /**
     * 添加品牌
     * @param brand 品牌信息
     * @return 操作结果
     */
    @PostMapping
    public Result addBrand(@RequestBody Brand brand) {
        boolean success = brandService.addBrand(brand);
        if (success) {
            return Result.success("添加品牌成功");
        } else {
            return Result.error("添加品牌失败");
        }
    }

    /**
     * 更新品牌
     * @param brand 品牌信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateBrand(@RequestBody Brand brand) {
        boolean success = brandService.updateBrand(brand);
        if (success) {
            return Result.success("更新品牌成功");
        } else {
            return Result.error("更新品牌失败");
        }
    }

    /**
     * 删除品牌
     * @param id 品牌ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteBrand(@PathVariable Long id) {
        boolean success = brandService.deleteBrand(id);
        if (success) {
            return Result.success("删除品牌成功");
        } else {
            return Result.error("删除品牌失败");
        }
    }
}