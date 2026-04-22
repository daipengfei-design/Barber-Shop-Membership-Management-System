package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.dto.StatisticsDto;
import com.barbershop.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计数据控制器
 * 处理前端对统计数据的请求
 */
@RestController
@RequestMapping("/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    /**
     * 获取首页统计数据
     * @param days 天数
     * @return 统计数据
     */
    @GetMapping("/dashboard")
    public Result getDashboardStatistics(@RequestParam(defaultValue = "7") Integer days) {
        try {
            System.out.println("获取仪表盘统计数据接口被调用，天数：" + days);
            Result result = statisticsService.getDashboardStatistics(days);
            System.out.println("统计数据结果: " + result);
            return result;
        } catch (Exception e) {
            System.err.println("获取仪表盘统计数据失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取会员统计数据
     * @return 会员统计数据
     */
    @GetMapping("/members")
    public Result getMemberStatistics() {
        StatisticsDto.MemberStatistics memberStatistics = statisticsService.getMemberStatistics();
        return Result.success(memberStatistics);
    }

    /**
     * 获取预约统计数据
     * @return 预约统计数据
     */
    @GetMapping("/appointments")
    public Result getAppointmentStatistics() {
        StatisticsDto.AppointmentStatistics appointmentStatistics = statisticsService.getAppointmentStatistics(7);
        return Result.success(appointmentStatistics);
    }

    /**
     * 获取订单统计数据
     * @return 订单统计数据
     */
    @GetMapping("/orders")
    public Result getOrderStatistics() {
        StatisticsDto.OrderStatistics orderStatistics = statisticsService.getOrderStatistics(7);
        return Result.success(orderStatistics);
    }

    /**
     * 获取产品统计数据
     * @return 产品统计数据
     */
    @GetMapping("/products")
    public Result getProductStatistics() {
        StatisticsDto.ProductStatistics productStatistics = statisticsService.getProductStatistics();
        return Result.success(productStatistics);
    }
}