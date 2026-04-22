package com.barbershop.service.impl;

import com.barbershop.common.Result;
import com.barbershop.dao.AppointmentDao;
import com.barbershop.dao.MemberDao;
import com.barbershop.dao.OrderInfoDao;
import com.barbershop.dao.ProductDao;
import com.barbershop.dto.StatisticsDto;
import com.barbershop.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.barbershop.entity.OrderInfo;
import com.barbershop.entity.Product;

/**
 * 统计服务实现类
 * 实现数据统计相关的业务逻辑
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private MemberDao memberDao;

    @Autowired
    private AppointmentDao appointmentDao;

    @Autowired
    private OrderInfoDao orderInfoDao;

    @Autowired
    private ProductDao productDao;

    /**
     * 获取首页统计数据
     * @return 统计数据
     */
    @Override
    public Result getDashboardStatistics(Integer days) {
        StatisticsDto statisticsDto = new StatisticsDto();
        
        try {
            // 获取会员统计
            statisticsDto.setMemberStatistics(getMemberStatistics());
            
            // 获取预约统计
            statisticsDto.setAppointmentStatistics(getAppointmentStatistics(days));
            
            // 获取订单统计
            statisticsDto.setOrderStatistics(getOrderStatistics(days));
            
            // 获取产品统计
            statisticsDto.setProductStatistics(getProductStatistics());
            
            // 获取订单金额趋势
            statisticsDto.setOrderAmountTrend(getOrderAmountTrend(days));
            
            // 获取产品库存状态
            statisticsDto.setProductInventoryStatus(getProductInventoryStatus());
            
            return Result.success(statisticsDto);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("获取统计数据失败");
        }
    }

    /**
     * 获取会员统计数据
     * @return 会员统计数据
     */
    @Override
    public StatisticsDto.MemberStatistics getMemberStatistics() {
        StatisticsDto.MemberStatistics memberStatistics = new StatisticsDto.MemberStatistics();

        // 查询总会员数
        Long totalCount = memberDao.selectCount(null);
        memberStatistics.setTotalCount(totalCount);

        // 查询今日新增会员数
        Long newCount = memberDao.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.Member>()
                .ge("create_time", new java.util.Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)));
        memberStatistics.setNewCount(newCount);

        // 查询会员等级分布
        Map<Integer, Long> levelDistribution = new HashMap<>();
        // 假设会员等级有1-5级
        for (int level = 1; level <= 5; level++) {
            Long count = memberDao.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.Member>()
                    .eq("member_level", level));
            levelDistribution.put(level, count);
        }
        memberStatistics.setLevelDistribution(levelDistribution);

        return memberStatistics;
    }

    /**
     * 获取预约统计数据
     * @param days 天数
     * @return 预约统计数据
     */
    @Override
    public StatisticsDto.AppointmentStatistics getAppointmentStatistics(Integer days) {
        StatisticsDto.AppointmentStatistics appointmentStatistics = new StatisticsDto.AppointmentStatistics();

        // 查询总预约数
        Long totalCount = appointmentDao.selectCount(null);
        appointmentStatistics.setTotalCount(totalCount);

        // 查询今日预约数
        Long todayCount = appointmentDao.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.Appointment>()
                .ge("create_time", new java.util.Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)));
        appointmentStatistics.setTodayCount(todayCount);

        // 查询预约状态分布
        Map<Integer, Long> statusDistribution = new HashMap<>();
        // 预约状态：0-待确认，1-已确认，2-已完成，3-已取消，4-已过期
        for (int status = 0; status <= 4; status++) {
            Long count = appointmentDao.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.Appointment>()
                    .eq("status", status));
            statusDistribution.put(status, count);
        }
        appointmentStatistics.setStatusDistribution(statusDistribution);

        return appointmentStatistics;
    }

    /**
     * 获取订单统计数据
     * @param days 天数
     * @return 订单统计数据
     */
    @Override
    public StatisticsDto.OrderStatistics getOrderStatistics(Integer days) {
        StatisticsDto.OrderStatistics orderStatistics = new StatisticsDto.OrderStatistics();

        // 查询总订单数
        Long totalCount = orderInfoDao.selectCount(null);
        orderStatistics.setTotalCount(totalCount);

        // 查询今日订单数
        Long todayCount = orderInfoDao.selectCount(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.OrderInfo>()
                .ge("create_time", new java.util.Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000)));
        orderStatistics.setTodayCount(todayCount);

        // 查询总销售额
        BigDecimal totalAmount = orderInfoDao.selectObjs(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.OrderInfo>()
                .select("COALESCE(SUM(total_amount), 0)")
        )
                .stream().findFirst().map(obj -> (BigDecimal) obj).orElse(BigDecimal.ZERO);
        orderStatistics.setTotalAmount(totalAmount);

        // 查询今日销售额
        BigDecimal todayAmount = orderInfoDao.selectObjs(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<com.barbershop.entity.OrderInfo>()
                .ge("create_time", new java.util.Date(System.currentTimeMillis() - 24 * 60 * 60 * 1000))
                .select("COALESCE(SUM(total_amount), 0)")
        )
                .stream().findFirst().map(obj -> (BigDecimal) obj).orElse(BigDecimal.ZERO);
        orderStatistics.setTodayAmount(todayAmount);

        return orderStatistics;
    }

    /**
     * 获取产品统计数据
     * @return 产品统计数据
     */
    @Override
    public StatisticsDto.ProductStatistics getProductStatistics() {
        StatisticsDto.ProductStatistics productStatistics = new StatisticsDto.ProductStatistics();

        // 查询总产品数
        Long totalCount = productDao.selectCount(null);
        productStatistics.setTotalCount(totalCount);

        // 由于数据库中没有库存相关字段，设置为0
        productStatistics.setWarnCount(0L);
        productStatistics.setOutOfStockCount(0L);

        return productStatistics;
    }

    /**
     * 获取订单金额趋势
     * @param days 天数
     * @return 订单金额趋势数据
     */
    private List<StatisticsDto.OrderAmountTrend> getOrderAmountTrend(Integer days) {
        List<StatisticsDto.OrderAmountTrend> trendList = new ArrayList<>();
        
        // 计算日期范围
        Date endDate = new Date();
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(endDate);
        calendar.add(Calendar.DAY_OF_MONTH, -days + 1);
        Date startDate = calendar.getTime();
        
        // 查询指定时间范围内的订单数据
        QueryWrapper<OrderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.between("create_time", startDate, endDate);
        queryWrapper.select("DATE(create_time) as date", "SUM(actual_amount) as amount");
        queryWrapper.groupBy("DATE(create_time)");
        queryWrapper.orderByAsc("DATE(create_time)");
        
        List<Map<String, Object>> orderAmounts = orderInfoDao.selectMaps(queryWrapper);
        
        // 填充所有日期的数据，没有订单的日期金额为0
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        calendar.setTime(startDate);
        
        for (int i = 0; i < days; i++) {
            String currentDate = dateFormat.format(calendar.getTime());
            
            StatisticsDto.OrderAmountTrend trend = new StatisticsDto.OrderAmountTrend();
            trend.setDate(currentDate);
            
            // 查找当天的订单金额
            boolean found = false;
            for (Map<String, Object> orderAmount : orderAmounts) {
                if (currentDate.equals(orderAmount.get("date"))) {
                    trend.setAmount((BigDecimal) orderAmount.get("amount"));
                    found = true;
                    break;
                }
            }
            
            // 如果当天没有订单，金额设为0
            if (!found) {
                trend.setAmount(BigDecimal.ZERO);
            }
            
            trendList.add(trend);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        
        return trendList;
    }

    /**
     * 获取产品库存状态
     * @return 产品库存状态数据
     */
    private List<StatisticsDto.ProductInventoryStatus> getProductInventoryStatus() {
        List<StatisticsDto.ProductInventoryStatus> statusList = new ArrayList<>();
        
        // 查询库存充足的产品数（库存大于预警库存）
        QueryWrapper<Product> sufficientWrapper = new QueryWrapper<>();
        sufficientWrapper.apply("stock > warn_stock");
        Long sufficientCount = productDao.selectCount(sufficientWrapper);
        
        // 查询库存偏低的产品数（库存大于0但小于等于预警库存）
        QueryWrapper<Product> lowWrapper = new QueryWrapper<>();
        lowWrapper.apply("stock > 0 AND stock <= warn_stock");
        Long lowCount = productDao.selectCount(lowWrapper);
        
        // 查询缺货的产品数（库存为0）
        QueryWrapper<Product> outOfStockWrapper = new QueryWrapper<>();
        outOfStockWrapper.eq("stock", 0);
        Long outOfStockCount = productDao.selectCount(outOfStockWrapper);
        
        // 创建库存状态对象
        StatisticsDto.ProductInventoryStatus sufficient = new StatisticsDto.ProductInventoryStatus();
        sufficient.setStatus("充足");
        sufficient.setCount(sufficientCount);
        statusList.add(sufficient);
        
        StatisticsDto.ProductInventoryStatus low = new StatisticsDto.ProductInventoryStatus();
        low.setStatus("偏低");
        low.setCount(lowCount);
        statusList.add(low);
        
        StatisticsDto.ProductInventoryStatus outOfStock = new StatisticsDto.ProductInventoryStatus();
        outOfStock.setStatus("缺货");
        outOfStock.setCount(outOfStockCount);
        statusList.add(outOfStock);
        
        return statusList;
    }
}