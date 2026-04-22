package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.ServiceItemDao;
import com.barbershop.entity.ServiceItem;
import com.barbershop.service.ServiceItemService;
import com.barbershop.common.Result;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 服务项目服务实现类
 * 实现服务项目相关的业务逻辑
 */
@Service
public class ServiceItemServiceImpl extends ServiceImpl<ServiceItemDao, ServiceItem> implements ServiceItemService {

    @Autowired
    private ServiceItemDao serviceItemDao;

    /**
     * 获取所有服务项目
     * @return 服务项目列表
     */
    @Override
    public List<ServiceItem> getAllItems() {
        return serviceItemDao.selectList(null);
    }

    /**
     * 根据类别ID获取服务项目
     * @param categoryId 类别ID
     * @return 服务项目列表
     */
    @Override
    public List<ServiceItem> getItemsByCategoryId(Long categoryId) {
        if (categoryId == null) {
            return Collections.emptyList();
        }
        QueryWrapper<ServiceItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("category_id", categoryId)
                   .eq("status", 1)
                   .orderByAsc("sort")
                   .orderByDesc("create_time");
        return list(queryWrapper);
    }

    /**
     * 根据状态获取服务项目
     * @param status 状态：0-禁用，1-启用
     * @return 服务项目列表
     */
    @Override
    public List<ServiceItem> getItemsByStatus(Integer status) {
        QueryWrapper<ServiceItem> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status);
        return serviceItemDao.selectList(queryWrapper);
    }

    /**
     * 根据适用性别获取服务项目
     * @param gender 适用性别：0-通用，1-男，2-女
     * @return 服务项目列表
     */
    @Override
    public List<ServiceItem> getItemsByGender(Integer gender) {
        if (gender == null) {
            return Collections.emptyList();
        }
        QueryWrapper<ServiceItem> queryWrapper = new QueryWrapper<>();
        // 0-通用，1-男，2-女
        queryWrapper.and(wrapper -> 
            wrapper.eq("apply_gender", 0).or().eq("apply_gender", gender))
                   .eq("status", 1)
                   .orderByAsc("sort")
                   .orderByDesc("create_time");
        return list(queryWrapper);
    }

    /**
     * 根据ID获取服务项目
     * @param id 服务项目ID
     * @return 服务项目信息
     */
    @Override
    public ServiceItem getItemById(Long id) {
        return serviceItemDao.selectById(id);
    }

    /**
     * 新增服务项目
     * @param serviceItem 服务项目信息
     * @return 操作结果
     */
    @Override
    public Result addItem(ServiceItem serviceItem) {
        // 验证参数
        if (!StringUtils.hasText(serviceItem.getName())) {
            return Result.badRequest("项目名称不能为空");
        }
        if (serviceItem.getPrice() == null || serviceItem.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.badRequest("项目价格必须大于0");
        }

        // 设置默认值
        if (serviceItem.getDuration() == null) {
            serviceItem.setDuration(30); // 默认30分钟
        }
        if (serviceItem.getStatus() == null) {
            serviceItem.setStatus(1); // 默认启用
        }

        // 设置创建时间和更新时间
        Date now = new Date();
        serviceItem.setCreateTime(now);
        serviceItem.setUpdateTime(now);

        // 保存服务项目
        int result = serviceItemDao.insert(serviceItem);
        if (result > 0) {
            return Result.success("服务项目创建成功");
        } else {
            return Result.error("服务项目创建失败");
        }
    }

    /**
     * 更新服务项目
     * @param serviceItem 服务项目信息
     * @return 操作结果
     */
    @Override
    public Result updateItem(ServiceItem serviceItem) {
        // 验证服务项目是否存在
        ServiceItem existingItem = serviceItemDao.selectById(serviceItem.getId());
        if (existingItem == null) {
            return Result.error("服务项目不存在");
        }

        // 设置更新时间
        serviceItem.setUpdateTime(new Date());

        // 更新服务项目
        int result = serviceItemDao.updateById(serviceItem);
        if (result > 0) {
            return Result.success("服务项目更新成功");
        } else {
            return Result.error("服务项目更新失败");
        }
    }

    /**
     * 删除服务项目
     * @param id 服务项目ID
     * @return 操作结果
     */
    @Override
    public Result deleteItem(Long id) {
        // TODO: 检查是否有预约或订单关联该服务项目

        int result = serviceItemDao.deleteById(id);
        if (result > 0) {
            return Result.success("服务项目删除成功");
        } else {
            return Result.error("服务项目删除失败");
        }
    }
    
    @Override
    public List<ServiceItem> getHotItems(Integer limit) {
        // 创建查询条件
        QueryWrapper<ServiceItem> queryWrapper = new QueryWrapper<>();
        // 只查询启用状态的服务项目
        queryWrapper.eq("status", 1);
        // 按照预约量降序排列
        queryWrapper.orderByDesc("bookings");
        // 限制返回数量
        queryWrapper.last("LIMIT " + limit);
        
        // 执行查询
        List<ServiceItem> items = serviceItemDao.selectList(queryWrapper);
        
        // 如果没有数据，返回空列表
        if (items == null) {
            items = new ArrayList<>();
        }
        
        return items;
    }

    /**
     * 批量删除服务项目
     * @param ids 服务项目ID列表
     * @return 操作结果
     */
    @Override
    public Result batchDeleteItem(List<Long> ids) {
        // TODO: 检查是否有预约或订单关联这些服务项目

        int result = serviceItemDao.deleteBatchIds(ids);
        if (result > 0) {
            return Result.success("服务项目删除成功");
        } else {
            return Result.error("服务项目删除失败");
        }
    }

    /**
     * 更新服务项目状态
     * @param id 服务项目ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @Override
    public Result updateItemStatus(Long id, Integer status) {
        ServiceItem serviceItem = new ServiceItem();
        serviceItem.setId(id);
        serviceItem.setStatus(status);
        serviceItem.setUpdateTime(new Date());

        int result = serviceItemDao.updateById(serviceItem);
        if (result > 0) {
            return Result.success(status == 1 ? "服务项目启用成功" : "服务项目禁用成功");
        } else {
            return Result.error(status == 1 ? "服务项目启用失败" : "服务项目禁用失败");
        }
    }

    /**
     * 批量更新服务项目状态
     * @param ids 服务项目ID列表
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @Override
    public Result batchUpdateItemStatus(List<Long> ids, Integer status) {
        int result = serviceItemDao.batchUpdateStatus(ids, status);
        if (result > 0) {
            return Result.success(status == 1 ? "服务项目启用成功" : "服务项目禁用成功");
        } else {
            return Result.error(status == 1 ? "服务项目启用失败" : "服务项目禁用失败");
        }
    }
    
    /**
     * 分页获取服务项目
     * @param page 页码
     * @param pageSize 每页数量
     * @param categoryId 分类ID
     * @param sort 排序字段
     * @param sortOrder 排序方向
     * @param keyword 关键词
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param minDuration 最短时长
     * @param maxDuration 最长时长
     * @return 分页结果
     */
    @Override
    public Result getItemsWithPagination(Integer page, Integer pageSize, Long categoryId, String sort, String sortOrder, 
                                         String keyword, Integer minPrice, Integer maxPrice, Integer minDuration, Integer maxDuration) {
        try {
            // 构建查询条件
            QueryWrapper<ServiceItem> queryWrapper = new QueryWrapper<>();
            
            // 只查询启用状态的服务
            queryWrapper.eq("status", 1);
            
            // 按分类筛选
            if (categoryId != null && categoryId > 0) {
                queryWrapper.eq("category_id", categoryId);
            }
            
            // 按价格区间筛选
            if (minPrice != null) {
                queryWrapper.ge("price", minPrice);
            }
            if (maxPrice != null) {
                queryWrapper.le("price", maxPrice);
            }
            
            // 按服务时长筛选
            if (minDuration != null) {
                queryWrapper.ge("duration", minDuration);
            }
            if (maxDuration != null) {
                queryWrapper.le("duration", maxDuration);
            }
            
            // 按关键词搜索
            if (keyword != null && !keyword.trim().isEmpty()) {
                queryWrapper.and(wrapper -> 
                    wrapper.like("service_name", keyword).or().like("description", keyword)
                );
            }
            
            // 排序
            if (sort != null && !sort.trim().isEmpty()) {
                if ("price".equals(sort)) {
                    queryWrapper.orderBy(true, "asc".equals(sortOrder), "price");
                } else if ("rating".equals(sort)) {
                    queryWrapper.orderBy(true, "asc".equals(sortOrder), "rating");
                } else if ("bookings".equals(sort)) {
                    queryWrapper.orderBy(true, "asc".equals(sortOrder), "bookings");
                } else {
                    // 默认排序
                    queryWrapper.orderByAsc("sort");
                }
            } else {
                // 默认排序
                queryWrapper.orderByAsc("sort");
            }
            
            // 分页查询
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<ServiceItem> pageParam = 
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, pageSize);
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<ServiceItem> pageResult = 
                page(pageParam, queryWrapper);
            
            // 构建返回结果
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("records", pageResult.getRecords());
            result.put("total", pageResult.getTotal());
            result.put("size", pageResult.getSize());
            result.put("current", pageResult.getCurrent());
            result.put("pages", pageResult.getPages());
            
            return Result.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询服务项目失败: " + e.getMessage());
        }
    }
}