package com.barbershop.service;

import com.barbershop.common.Result;
import com.barbershop.dto.StatisticsDto;

/**
 * 统计服务接口
 * 定义数据统计相关的业务方法
 */
public interface StatisticsService {

    /**
     * 获取首页统计数据
     * @param days 天数
     * @return 统计数据
     */
    Result getDashboardStatistics(Integer days);

    /**
     * 获取会员统计数据
     * @return 会员统计数据
     */
    StatisticsDto.MemberStatistics getMemberStatistics();

    /**
     * 获取预约统计数据
     * @param days 天数
     * @return 预约统计数据
     */
    StatisticsDto.AppointmentStatistics getAppointmentStatistics(Integer days);

    /**
     * 获取订单统计数据
     * @param days 天数
     * @return 订单统计数据
     */
    StatisticsDto.OrderStatistics getOrderStatistics(Integer days);

    /**
     * 获取产品统计数据
     * @return 产品统计数据
     */
    StatisticsDto.ProductStatistics getProductStatistics();
}