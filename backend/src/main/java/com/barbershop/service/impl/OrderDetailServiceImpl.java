package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.OrderDetailDao;
import com.barbershop.entity.OrderDetail;
import com.barbershop.service.OrderDetailService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 订单明细服务实现类
 */
@Service
public class OrderDetailServiceImpl extends ServiceImpl<OrderDetailDao, OrderDetail> implements OrderDetailService {

    /**
     * 根据订单ID获取订单明细列表
     * @param orderId 订单ID
     * @return 订单明细列表
     */
    @Override
    public List<OrderDetail> getByOrderId(Long orderId) {
        return baseMapper.selectByOrderId(orderId);
    }

    /**
     * 批量插入订单明细
     * @param orderDetails 订单明细列表
     * @return 是否成功
     */
    @Override
    public boolean saveBatch(List<OrderDetail> orderDetails) {
        return saveBatch(orderDetails, orderDetails.size());
    }
}