package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.common.Result;
import com.barbershop.entity.Coupon;
import com.barbershop.entity.MemberCoupon;

import java.util.List;

/**
 * 优惠券服务接口
 */
public interface CouponService extends IService<Coupon> {

    /**
     * 获取所有可用的优惠券列表
     * @return 可用优惠券列表
     */
    List<Coupon> getAvailableCoupons();

    /**
     * 根据会员ID获取可领取的优惠券列表
     * @param memberId 会员ID
     * @return 可领取优惠券列表
     */
    List<Coupon> getAvailableCouponsByMemberId(Long memberId);

    /**
     * 领取优惠券
     * @param memberId 会员ID
     * @param couponId 优惠券ID
     * @return 领取结果
     */
    Result receiveCoupon(Long memberId, Long couponId);

    /**
     * 根据会员ID获取优惠券列表
     * @param memberId 会员ID
     * @param useStatus 使用状态
     * @return 优惠券列表
     */
    List<MemberCoupon> getMemberCoupons(Long memberId, Integer useStatus);

    /**
     * 使用优惠券
     * @param memberCouponId 会员优惠券ID
     * @param orderId 订单ID
     * @return 使用结果
     */
    Result useCoupon(Long memberCouponId, Long orderId);

    /**
     * 检查优惠券是否可用
     * @param memberCouponId 会员优惠券ID
     * @param orderAmount 订单金额
     * @return 是否可用
     */
    Boolean checkCouponAvailable(Long memberCouponId, Double orderAmount);
}