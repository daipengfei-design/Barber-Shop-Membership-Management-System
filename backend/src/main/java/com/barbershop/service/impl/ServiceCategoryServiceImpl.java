package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.ServiceCategoryDao;
import com.barbershop.entity.ServiceCategory;
import com.barbershop.service.ServiceCategoryService;
import com.barbershop.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;

/**
 * 服务类别服务实现类
 * 实现服务类别相关的业务逻辑
 */
@Service
public class ServiceCategoryServiceImpl extends ServiceImpl<ServiceCategoryDao, ServiceCategory> implements ServiceCategoryService {

    @Autowired
    private ServiceCategoryDao serviceCategoryDao;

    /**
     * 获取所有服务类别
     * @return 服务类别列表
     */
    @Override
    public List<ServiceCategory> getAllCategories() {
        QueryWrapper<ServiceCategory> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("parent_id", "sort");
        return serviceCategoryDao.selectList(queryWrapper);
    }

    /**
     * 获取启用的服务类别
     * @return 启用的服务类别列表
     */
    @Override
    public List<ServiceCategory> getEnabledCategories() {
        return serviceCategoryDao.selectEnabledCategories();
    }

    /**
     * 获取顶级服务类别
     * @return 顶级服务类别列表
     */
    @Override
    public List<ServiceCategory> getTopLevelCategories() {
        return serviceCategoryDao.selectTopCategories();
    }

    /**
     * 根据父类别ID获取子类别
     * @param parentId 父类别ID
     * @return 子类别列表
     */
    @Override
    public List<ServiceCategory> getChildCategories(Long parentId) {
        return serviceCategoryDao.selectByParentId(parentId);
    }

    /**
     * 根据ID获取服务类别
     * @param id 服务类别ID
     * @return 服务类别信息
     */
    @Override
    public ServiceCategory getCategoryById(Long id) {
        return serviceCategoryDao.selectById(id);
    }

    /**
     * 新增服务类别
     * @param serviceCategory 服务类别信息
     * @return 操作结果
     */
    @Override
    public Result addCategory(ServiceCategory serviceCategory) {
        // 验证参数
        if (!StringUtils.hasText(serviceCategory.getName())) {
            return Result.badRequest("类别名称不能为空");
        }

        // 设置默认值
        if (serviceCategory.getParentId() == null) {
            serviceCategory.setParentId(0L);
        }
        if (serviceCategory.getSort() == null) {
            serviceCategory.setSort(0);
        }
        if (serviceCategory.getStatus() == null) {
            serviceCategory.setStatus(1);
        }

        // 设置创建时间和更新时间
        Date now = new Date();
        serviceCategory.setCreateTime(now);
        serviceCategory.setUpdateTime(now);

        // 保存服务类别
        int result = serviceCategoryDao.insert(serviceCategory);
        if (result > 0) {
            return Result.success("服务类别创建成功");
        } else {
            return Result.error("服务类别创建失败");
        }
    }

    /**
     * 更新服务类别
     * @param serviceCategory 服务类别信息
     * @return 操作结果
     */
    @Override
    public Result updateCategory(ServiceCategory serviceCategory) {
        // 验证服务类别是否存在
        ServiceCategory existingCategory = serviceCategoryDao.selectById(serviceCategory.getId());
        if (existingCategory == null) {
            return Result.error("服务类别不存在");
        }

        // 设置更新时间
        serviceCategory.setUpdateTime(new Date());

        // 更新服务类别
        int result = serviceCategoryDao.updateById(serviceCategory);
        if (result > 0) {
            return Result.success("服务类别更新成功");
        } else {
            return Result.error("服务类别更新失败");
        }
    }

    /**
     * 删除服务类别
     * @param id 服务类别ID
     * @return 操作结果
     */
    @Override
    public Result deleteCategory(Long id) {
        // 检查是否有子类别
        List<ServiceCategory> childCategories = serviceCategoryDao.selectByParentId(id);
        if (childCategories != null && !childCategories.isEmpty()) {
            return Result.error("该类别下存在子类别，无法删除");
        }

        // TODO: 检查是否有服务项目关联该类别

        int result = serviceCategoryDao.deleteById(id);
        if (result > 0) {
            return Result.success("服务类别删除成功");
        } else {
            return Result.error("服务类别删除失败");
        }
    }

    /**
     * 批量删除服务类别
     * @param ids 服务类别ID列表
     * @return 操作结果
     */
    @Override
    public Result batchDeleteCategory(List<Long> ids) {
        // TODO: 检查是否有子类别或服务项目关联这些类别

        int result = serviceCategoryDao.deleteBatchIds(ids);
        if (result > 0) {
            return Result.success("服务类别删除成功");
        } else {
            return Result.error("服务类别删除失败");
        }
    }

    /**
     * 更新服务类别状态
     * @param id 服务类别ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @Override
    public Result updateCategoryStatus(Long id, Integer status) {
        ServiceCategory serviceCategory = new ServiceCategory();
        serviceCategory.setId(id);
        serviceCategory.setStatus(status);
        serviceCategory.setUpdateTime(new Date());

        int result = serviceCategoryDao.updateById(serviceCategory);
        if (result > 0) {
            return Result.success(status == 1 ? "服务类别启用成功" : "服务类别禁用成功");
        } else {
            return Result.error(status == 1 ? "服务类别启用失败" : "服务类别禁用失败");
        }
    }
}