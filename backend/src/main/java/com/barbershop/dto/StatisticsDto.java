package com.barbershop.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 统计数据传输对象
 * 用于封装统计面板需要展示的数据
 */
@Data
public class StatisticsDto {

    /**
     * 会员统计
     */
    private MemberStatistics memberStatistics;

    /**
     * 预约统计
     */
    private AppointmentStatistics appointmentStatistics;

    /**
     * 订单统计
     */
    private OrderStatistics orderStatistics;

    /**
     * 产品统计
     */
    private ProductStatistics productStatistics;

    /**
     * 订单金额趋势数据
     */
    private List<OrderAmountTrend> orderAmountTrend;

    /**
     * 产品库存状态数据
     */
    private List<ProductInventoryStatus> productInventoryStatus;

    /**
     * 会员统计内部类
     */
    @Data
    public static class MemberStatistics {
        private Long totalCount; // 总会员数
        private Long newCount; // 今日新增会员数
        private Map<Integer, Long> levelDistribution; // 会员等级分布
    }

    /**
     * 预约统计内部类
     */
    @Data
    public static class AppointmentStatistics {
        private Long totalCount; // 总预约数
        private Long todayCount; // 今日预约数
        private Map<Integer, Long> statusDistribution; // 预约状态分布
    }

    /**
     * 订单统计内部类
     */
    @Data
    public static class OrderStatistics {
        private Long totalCount; // 总订单数
        private Long todayCount; // 今日订单数
        private BigDecimal totalAmount; // 总销售额
        private BigDecimal todayAmount; // 今日销售额
    }

    /**
     * 产品统计内部类
     */
    @Data
    public static class ProductStatistics {
        private Long totalCount; // 总产品数
        private Long warnCount; // 库存预警产品数
        private Long outOfStockCount; // 缺货产品数
    }

    /**
     * 订单金额趋势内部类
     */
    @Data
    public static class OrderAmountTrend {
        private String date; // 日期
        private BigDecimal amount; // 订单金额
    }

    /**
     * 产品库存状态内部类
     */
    @Data
    public static class ProductInventoryStatus {
        private String status; // 库存状态（充足、偏低、缺货）
        private Long count; // 产品数量
    }
}