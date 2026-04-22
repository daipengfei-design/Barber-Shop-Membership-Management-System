package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.ServiceItem;
import com.barbershop.common.Result;

import java.util.List;

/**
 * 服务项目服务接口
 * 定义服务项目相关的业务逻辑方法
 */
public interface ServiceItemService extends IService<ServiceItem> {

    /**
     * 获取所有服务项目
     * @return 服务项目列表
     */
    List<ServiceItem> getAllItems();

    /**
     * 根据类别ID获取服务项目
     * @param categoryId 类别ID
     * @return 服务项目列表
     */
    List<ServiceItem> getItemsByCategoryId(Long categoryId);

    /**
     * 根据状态获取服务项目
     * @param status 状态：0-禁用，1-启用
     * @return 服务项目列表
     */
    List<ServiceItem> getItemsByStatus(Integer status);

    /**
     * 根据适用性别获取服务项目
     * @param gender 适用性别：0-通用，1-男，2-女
     * @return 服务项目列表
     */
    List<ServiceItem> getItemsByGender(Integer gender);

    /**
     * 根据ID获取服务项目
     * @param id 服务项目ID
     * @return 服务项目信息
     */
    ServiceItem getItemById(Long id);

    /**
     * 新增服务项目
     * @param serviceItem 服务项目信息
     * @return 操作结果
     */
    Result addItem(ServiceItem serviceItem);

    /**
     * 更新服务项目
     * @param serviceItem 服务项目信息
     * @return 操作结果
     */
    Result updateItem(ServiceItem serviceItem);

    /**
     * 删除服务项目
     * @param id 服务项目ID
     * @return 操作结果
     */
    Result deleteItem(Long id);
    
    /**
     * 获取热门服务项目
     * 按照预约量降序排列，返回前几个热门服务
     * @param limit 限制返回数量
     * @return 热门服务项目列表
     */
    List<ServiceItem> getHotItems(Integer limit);

    /**
     * 批量删除服务项目
     * @param ids 服务项目ID列表
     * @return 操作结果
     */
    Result batchDeleteItem(List<Long> ids);

    /**
     * 更新服务项目状态
     * @param id 服务项目ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    Result updateItemStatus(Long id, Integer status);

    /**
     * 批量更新服务项目状态
     * @param ids 服务项目ID列表
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    Result batchUpdateItemStatus(List<Long> ids, Integer status);
    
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
    Result getItemsWithPagination(Integer page, Integer pageSize, Long categoryId, String sort, String sortOrder, 
                                  String keyword, Integer minPrice, Integer maxPrice, Integer minDuration, Integer maxDuration);
}