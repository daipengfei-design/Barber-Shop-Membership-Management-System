package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.Coupon;
import com.barbershop.entity.MemberCoupon;
import com.barbershop.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优惠券控制器
 */
@RestController
@RequestMapping("/coupon")
@CrossOrigin
public class CouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 获取所有可用的优惠券列表
     * @return 可用优惠券列表
     */
    @GetMapping("/available")
    public Result getAvailableCoupons() {
        List<Coupon> coupons = couponService.getAvailableCoupons();
        return Result.success(coupons);
    }

    /**
     * 根据会员ID获取可领取的优惠券列表
     * @param memberId 会员ID
     * @return 可领取优惠券列表
     */
    @GetMapping("/available/{memberId}")
    public Result getAvailableCouponsByMemberId(@PathVariable Long memberId) {
        List<Coupon> coupons = couponService.getAvailableCouponsByMemberId(memberId);
        return Result.success(coupons);
    }

    /**
     * 领取优惠券
     * @param memberId 会员ID
     * @param couponId 优惠券ID
     * @return 领取结果
     */
    @PostMapping("/receive")
    public Result receiveCoupon(@RequestParam Long memberId, @RequestParam Long couponId) {
        return couponService.receiveCoupon(memberId, couponId);
    }

    /**
     * 根据会员ID获取优惠券列表
     * @param memberId 会员ID
     * @param useStatus 使用状态
     * @return 优惠券列表
     */
    @GetMapping("/member/{memberId}")
    public Result getMemberCoupons(@PathVariable Long memberId, @RequestParam(required = false) Integer useStatus) {
        List<MemberCoupon> memberCoupons = couponService.getMemberCoupons(memberId, useStatus);
        return Result.success(memberCoupons);
    }

    /**
     * 使用优惠券
     * @param memberCouponId 会员优惠券ID
     * @param orderId 订单ID
     * @return 使用结果
     */
    @PostMapping("/use")
    public Result useCoupon(@RequestParam Long memberCouponId, @RequestParam Long orderId) {
        return couponService.useCoupon(memberCouponId, orderId);
    }

    /**
     * 检查优惠券是否可用
     * @param memberCouponId 会员优惠券ID
     * @param orderAmount 订单金额
     * @return 是否可用
     */
    @GetMapping("/check")
    public Result checkCouponAvailable(@RequestParam Long memberCouponId, @RequestParam Double orderAmount) {
        Boolean isAvailable = couponService.checkCouponAvailable(memberCouponId, orderAmount);
        return Result.success(isAvailable);
    }

    /**
     * 添加优惠券
     * @param coupon 优惠券信息
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result addCoupon(@RequestBody Coupon coupon) {
        boolean success = couponService.save(coupon);
        return success ? Result.success("添加成功") : Result.error("添加失败");
    }

    /**
     * 更新优惠券
     * @param coupon 优惠券信息
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result updateCoupon(@RequestBody Coupon coupon) {
        boolean success = couponService.updateById(coupon);
        return success ? Result.success("更新成功") : Result.error("更新失败");
    }

    /**
     * 删除优惠券
     * @param id 优惠券ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteCoupon(@PathVariable Long id) {
        boolean success = couponService.removeById(id);
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }
}