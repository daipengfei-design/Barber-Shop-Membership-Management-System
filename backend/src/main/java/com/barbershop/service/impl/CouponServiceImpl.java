package com.barbershop.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.common.Result;
import com.barbershop.dao.CouponDao;
import com.barbershop.dao.MemberCouponDao;
import com.barbershop.entity.Coupon;
import com.barbershop.entity.MemberCoupon;
import com.barbershop.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 优惠券服务实现类
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponDao, Coupon> implements CouponService {

    @Autowired
    private CouponDao couponDao;

    @Autowired
    private MemberCouponDao memberCouponDao;

    /**
     * 获取所有可用的优惠券列表
     * @return 可用优惠券列表
     */
    @Override
    public List<Coupon> getAvailableCoupons() {
        return couponDao.selectAvailableCoupons();
    }

    /**
     * 根据会员ID获取可领取的优惠券列表
     * @param memberId 会员ID
     * @return 可领取优惠券列表
     */
    @Override
    public List<Coupon> getAvailableCouponsByMemberId(Long memberId) {
        return couponDao.selectAvailableCouponsByMemberId(memberId);
    }

    /**
     * 领取优惠券
     * @param memberId 会员ID
     * @param couponId 优惠券ID
     * @return 领取结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result receiveCoupon(Long memberId, Long couponId) {
        // 查询优惠券信息
        Coupon coupon = couponDao.selectById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }

        // 检查优惠券是否可用
        if (coupon.getStatus() != 1) {
            return Result.error("优惠券已停用");
        }

        if (coupon.getStartTime().after(new Date()) || coupon.getEndTime().before(new Date())) {
            return Result.error("优惠券不在有效期内");
        }

        if (coupon.getTotalQuantity() > 0 && coupon.getIssuedQuantity() >= coupon.getTotalQuantity()) {
            return Result.error("优惠券已领完");
        }

        // 检查会员是否已达到领取上限
        Long receivedCount = memberCouponDao.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<MemberCoupon>()
                        .eq("member_id", memberId)
                        .eq("coupon_id", couponId)
        );

        if (receivedCount >= coupon.getLimitPerPerson()) {
            return Result.error("已达到该优惠券的领取上限");
        }

        // 更新优惠券已发放数量
        int updateResult = couponDao.updateIssuedQuantity(couponId);
        if (updateResult == 0) {
            return Result.error("优惠券已领完");
        }

        // 发放优惠券给会员
        MemberCoupon memberCoupon = new MemberCoupon();
        memberCoupon.setMemberId(memberId);
        memberCoupon.setCouponId(couponId);
        memberCoupon.setCouponName(coupon.getName());
        memberCoupon.setCouponType(coupon.getType());
        memberCoupon.setCouponValue(coupon.getValue());
        memberCoupon.setMinAmount(coupon.getMinAmount());
        memberCoupon.setStartTime(coupon.getStartTime());
        memberCoupon.setEndTime(coupon.getEndTime());
        memberCoupon.setUseStatus(0);
        memberCoupon.setReceiveTime(new Date());
        memberCouponDao.insert(memberCoupon);

        return Result.success("优惠券领取成功");
    }

    /**
     * 根据会员ID获取优惠券列表
     * @param memberId 会员ID
     * @param useStatus 使用状态
     * @return 优惠券列表
     */
    @Override
    public List<MemberCoupon> getMemberCoupons(Long memberId, Integer useStatus) {
        return memberCouponDao.selectByMemberId(memberId, useStatus);
    }

    /**
     * 使用优惠券
     * @param memberCouponId 会员优惠券ID
     * @param orderId 订单ID
     * @return 使用结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result useCoupon(Long memberCouponId, Long orderId) {
        // 查询会员优惠券信息
        MemberCoupon memberCoupon = memberCouponDao.selectById(memberCouponId);
        if (memberCoupon == null) {
            return Result.error("优惠券不存在");
        }

        // 检查优惠券是否可用
        if (memberCoupon.getUseStatus() != 0) {
            return Result.error("优惠券已使用或过期");
        }

        if (memberCoupon.getEndTime().before(new Date())) {
            return Result.error("优惠券已过期");
        }

        // 更新优惠券使用状态
        int updateResult = memberCouponDao.updateUseStatus(memberCouponId, 1, orderId);
        if (updateResult == 0) {
            return Result.error("优惠券使用失败");
        }

        return Result.success("优惠券使用成功");
    }

    /**
     * 检查优惠券是否可用
     * @param memberCouponId 会员优惠券ID
     * @param orderAmount 订单金额
     * @return 是否可用
     */
    @Override
    public Boolean checkCouponAvailable(Long memberCouponId, Double orderAmount) {
        // 查询会员优惠券信息
        MemberCoupon memberCoupon = memberCouponDao.selectById(memberCouponId);
        if (memberCoupon == null) {
            return false;
        }

        // 检查使用状态
        if (memberCoupon.getUseStatus() != 0) {
            return false;
        }

        // 检查有效期
        if (memberCoupon.getStartTime().after(new Date()) || memberCoupon.getEndTime().before(new Date())) {
            return false;
        }

        // 检查满减金额
        if (memberCoupon.getMinAmount() != null && memberCoupon.getMinAmount().compareTo(BigDecimal.valueOf(orderAmount)) > 0) {
            return false;
        }

        return true;
    }
}