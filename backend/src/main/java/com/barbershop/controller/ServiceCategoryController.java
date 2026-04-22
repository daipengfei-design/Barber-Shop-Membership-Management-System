package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.ServiceCategory;
import com.barbershop.service.ServiceCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务类别控制器
 * 处理服务类别相关的HTTP请求
 */
@RestController
@RequestMapping("/service/category")
@CrossOrigin
public class ServiceCategoryController {

    @Autowired
    private ServiceCategoryService serviceCategoryService;

    /**
     * 获取所有服务类别
     * @return 服务类别列表
     */
    @GetMapping(value = "/list", produces = "application/json;charset=UTF-8")
    public Result getAllServiceCategories() {
        List<ServiceCategory> categories = serviceCategoryService.getAllCategories();
        return Result.success(categories);
    }

    /**
     * 获取所有启用的服务类别
     * @return 启用的服务类别列表
     */
    @GetMapping("/list/enabled")
    public Result getEnabledServiceCategories() {
        List<ServiceCategory> categories = serviceCategoryService.getEnabledCategories();
        return Result.success(categories);
    }

    /**
     * 获取所有顶级服务类别
     * @return 顶级服务类别列表
     */
    @GetMapping("/list/top")
    public Result getTopServiceCategories() {
        List<ServiceCategory> categories = serviceCategoryService.getTopLevelCategories();
        return Result.success(categories);
    }

    /**
     * 根据父类别ID获取子类别
     * @param parentId 父类别ID
     * @return 子类别列表
     */
    @GetMapping("/list/parent/{parentId}")
    public Result getChildServiceCategories(@PathVariable Long parentId) {
        List<ServiceCategory> categories = serviceCategoryService.getChildCategories(parentId);
        return Result.success(categories);
    }

    /**
     * 根据ID获取服务类别
     * @param id 服务类别ID
     * @return 服务类别信息
     */
    @GetMapping("/{id}")
    public Result getServiceCategoryById(@PathVariable Long id) {
        ServiceCategory category = serviceCategoryService.getCategoryById(id);
        if (category == null) {
            return Result.error("服务类别不存在");
        }
        return Result.success(category);
    }

    /**
     * 新增服务类别
     * @param category 服务类别信息
     * @return 操作结果
     */
    @PostMapping
    public Result addServiceCategory(@RequestBody ServiceCategory category) {
        return serviceCategoryService.addCategory(category);
    }

    /**
     * 更新服务类别
     * @param category 服务类别信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateServiceCategory(@RequestBody ServiceCategory category) {
        return serviceCategoryService.updateCategory(category);
    }

    /**
     * 删除服务类别
     * @param id 服务类别ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteServiceCategory(@PathVariable Long id) {
        return serviceCategoryService.deleteCategory(id);
    }

    /**
     * 批量删除服务类别
     * @param ids 服务类别ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result batchDeleteServiceCategory(@RequestBody List<Long> ids) {
        return serviceCategoryService.batchDeleteCategory(ids);
    }

    /**
     * 更新服务类别状态
     * @param id 服务类别ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result updateServiceCategoryStatus(@RequestParam Long id, @RequestParam Integer status) {
        return serviceCategoryService.updateCategoryStatus(id, status);
    }
}