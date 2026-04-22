package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Coupon;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 优惠券DAO接口
 */
public interface CouponDao extends BaseMapper<Coupon> {

    /**
     * 查询可用的优惠券列表
     * @return 可用优惠券列表
     */
    List<Coupon> selectAvailableCoupons();

    /**
     * 根据会员ID查询可领取的优惠券列表
     * @param memberId 会员ID
     * @return 可领取优惠券列表
     */
    List<Coupon> selectAvailableCouponsByMemberId(@Param("memberId") Long memberId);

    /**
     * 更新优惠券已发放数量
     * @param couponId 优惠券ID
     * @return 更新结果
     */
    int updateIssuedQuantity(@Param("couponId") Long couponId);
}