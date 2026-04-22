package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.OrderDetail;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 订单明细DAO接口
 */
@Mapper
public interface OrderDetailDao extends BaseMapper<OrderDetail> {

    /**
     * 根据订单ID获取订单明细列表
     * @param orderId 订单ID
     * @return 订单明细列表
     */
    List<OrderDetail> selectByOrderId(Long orderId);
}