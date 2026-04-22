package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.ServiceItem;
import com.barbershop.service.ServiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务项目控制器
 * 处理服务项目相关的HTTP请求
 */
@RestController
@RequestMapping("/service/item")
@CrossOrigin
public class ServiceItemController {

    @Autowired
    private ServiceItemService serviceItemService;

    /**
     * 获取所有服务项目（支持分页和筛选）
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
     * @return Result
     */
    @GetMapping(value = "/list", produces = "application/json;charset=UTF-8")
    public Result getAllServiceItems(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false, defaultValue = "desc") String sortOrder,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) Integer minDuration,
            @RequestParam(required = false) Integer maxDuration
    ) {
        // 如果有分页参数，调用分页方法
        if (page != null && pageSize != null) {
            return serviceItemService.getItemsWithPagination(page, pageSize, categoryId, sort, sortOrder, 
                                                            keyword, minPrice, maxPrice, minDuration, maxDuration);
        } else {
            // 否则返回所有数据（不分页）
            return serviceItemService.getItemsWithPagination(1, 1000, categoryId, sort, sortOrder, 
                                                            keyword, minPrice, maxPrice, minDuration, maxDuration);
        }
    }

    /**
     * 根据类别ID获取服务项目
     * @param categoryId 类别ID
     * @return 服务项目列表
     */
    @GetMapping("/list/category/{categoryId}")
    public Result getServiceItemsByCategoryId(@PathVariable Long categoryId) {
        List<ServiceItem> items = serviceItemService.getItemsByCategoryId(categoryId);
        return Result.success(items);
    }

    /**
     * 根据状态获取服务项目
     * @param status 状态：0-禁用，1-启用
     * @return 服务项目列表
     */
    @GetMapping("/list/status/{status}")
    public Result getServiceItemsByStatus(@PathVariable Integer status) {
        List<ServiceItem> items = serviceItemService.getItemsByStatus(status);
        return Result.success(items);
    }

    /**
     * 根据适用性别获取服务项目
     * @param gender 适用性别：0-通用，1-男性，2-女性
     * @return 服务项目列表
     */
    @GetMapping("/list/gender/{gender}")
    public Result getServiceItemsByGender(@PathVariable Integer gender) {
        List<ServiceItem> items = serviceItemService.getItemsByGender(gender);
        return Result.success(items);
    }

    /**
     * 根据ID获取服务项目
     * @param id 服务项目ID
     * @return 服务项目信息
     */
    @GetMapping("/{id}")
    public Result getServiceItemById(@PathVariable Long id) {
        try {
            ServiceItem item = serviceItemService.getItemById(id);
            if (item == null) {
                return Result.error("服务项目不存在");
            }
            return Result.success(item);
        } catch (NumberFormatException e) {
            // 处理ID格式错误
            return Result.badRequest("无效的服务ID");
        } catch (Exception e) {
            // 处理其他异常
            return Result.error("获取服务详情失败");
        }
    }

    /**
     * 新增服务项目
     * @param item 服务项目信息
     * @return 操作结果
     */
    @PostMapping
    public Result addServiceItem(@RequestBody ServiceItem item) {
        return serviceItemService.addItem(item);
    }

    /**
     * 更新服务项目
     * @param item 服务项目信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateServiceItem(@RequestBody ServiceItem item) {
        return serviceItemService.updateItem(item);
    }

    /**
     * 删除服务项目
     * @param id 服务项目ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteServiceItem(@PathVariable Long id) {
        return serviceItemService.deleteItem(id);
    }

    /**
     * 批量删除服务项目
     * @param ids 服务项目ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result batchDeleteServiceItem(@RequestBody List<Long> ids) {
        return serviceItemService.batchDeleteItem(ids);
    }

    /**
     * 更新服务项目状态
     * @param id 服务项目ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result updateServiceItemStatus(@RequestParam Long id, @RequestParam Integer status) {
        return serviceItemService.updateItemStatus(id, status);
    }
}