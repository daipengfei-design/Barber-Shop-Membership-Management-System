package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.ServiceItem;
import com.barbershop.service.ServiceItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 服务相关控制器
 * 处理服务相关的特殊查询，如热门服务、推荐服务等
 */
@RestController
@RequestMapping("/service")
@CrossOrigin
public class ServiceController {

    @Autowired
    private ServiceItemService serviceItemService;

    /**
     * 获取热门服务项目
     * 按照预约量降序排列，返回前几个热门服务
     * @param limit 限制返回数量
     * @return 热门服务项目列表
     */
    @GetMapping("/hot")
    public Result getHotServices(@RequestParam(required = false, defaultValue = "6") Integer limit) {
        List<ServiceItem> hotItems = serviceItemService.getHotItems(limit);
        return Result.success(hotItems);
    }
}