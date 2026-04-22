package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.MemberCoupon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会员优惠券DAO接口
 */
public interface MemberCouponDao extends BaseMapper<MemberCoupon> {

    /**
     * 根据会员ID查询优惠券列表
     * @param memberId 会员ID
     * @param useStatus 使用状态
     * @return 优惠券列表
     */
    List<MemberCoupon> selectByMemberId(@Param("memberId") Long memberId, @Param("useStatus") Integer useStatus);

    /**
     * 查询会员可用优惠券数量
     * @param memberId 会员ID
     * @return 可用优惠券数量
     */
    Integer selectAvailableCount(@Param("memberId") Long memberId);

    /**
     * 更新优惠券使用状态
     * @param id 优惠券ID
     * @param useStatus 使用状态
     * @param orderId 订单ID
     * @return 更新结果
     */
    int updateUseStatus(@Param("id") Long id, @Param("useStatus") Integer useStatus, @Param("orderId") Long orderId);

    /**
     * 根据订单ID查询使用的优惠券
     * @param orderId 订单ID
     * @return 使用的优惠券
     */
    MemberCoupon selectByOrderId(@Param("orderId") Long orderId);
}