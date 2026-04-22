package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.ServiceCategory;
import com.barbershop.common.Result;

import java.util.List;

/**
 * 服务类别服务接口
 * 定义服务类别相关的业务逻辑方法
 */
public interface ServiceCategoryService extends IService<ServiceCategory> {

    /**
     * 获取所有服务类别
     * @return 服务类别列表
     */
    List<ServiceCategory> getAllCategories();

    /**
     * 获取启用的服务类别
     * @return 启用的服务类别列表
     */
    List<ServiceCategory> getEnabledCategories();

    /**
     * 获取顶级服务类别
     * @return 顶级服务类别列表
     */
    List<ServiceCategory> getTopLevelCategories();

    /**
     * 根据父类别ID获取子类别
     * @param parentId 父类别ID
     * @return 子类别列表
     */
    List<ServiceCategory> getChildCategories(Long parentId);

    /**
     * 根据ID获取服务类别
     * @param id 服务类别ID
     * @return 服务类别信息
     */
    ServiceCategory getCategoryById(Long id);

    /**
     * 新增服务类别
     * @param serviceCategory 服务类别信息
     * @return 操作结果
     */
    Result addCategory(ServiceCategory serviceCategory);

    /**
     * 更新服务类别
     * @param serviceCategory 服务类别信息
     * @return 操作结果
     */
    Result updateCategory(ServiceCategory serviceCategory);

    /**
     * 删除服务类别
     * @param id 服务类别ID
     * @return 操作结果
     */
    Result deleteCategory(Long id);

    /**
     * 批量删除服务类别
     * @param ids 服务类别ID列表
     * @return 操作结果
     */
    Result batchDeleteCategory(List<Long> ids);

    /**
     * 更新服务类别状态
     * @param id 服务类别ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    Result updateCategoryStatus(Long id, Integer status);
}