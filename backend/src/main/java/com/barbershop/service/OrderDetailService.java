package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.OrderDetail;

import java.util.List;

/**
 * 订单明细服务接口
 */
public interface OrderDetailService extends IService<OrderDetail> {

    /**
     * 根据订单ID获取订单明细列表
     * @param orderId 订单ID
     * @return 订单明细列表
     */
    List<OrderDetail> getByOrderId(Long orderId);

    /**
     * 批量插入订单明细
     * @param orderDetails 订单明细列表
     * @return 是否成功
     */
    boolean saveBatch(List<OrderDetail> orderDetails);
}