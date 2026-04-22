package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.Cart;
import com.barbershop.common.Result;

import java.util.List;

/**
 * 购物车服务接口
 * 定义购物车相关的业务逻辑方法
 */
public interface CartService extends IService<Cart> {

    /**
     * 添加商品到购物车
     * @param memberId 会员ID
     * @param productId 商品ID
     * @param quantity 商品数量
     * @return 操作结果
     */
    Result addToCart(Long memberId, Long productId, Integer quantity);

    /**
     * 更新购物车商品数量
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @param quantity 商品数量
     * @return 操作结果
     */
    Result updateCartItemQuantity(Long memberId, Long cartId, Integer quantity);

    /**
     * 更新购物车商品选中状态
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @param selected 选中状态
     * @return 操作结果
     */
    Result updateCartItemSelected(Long memberId, Long cartId, Boolean selected);

    /**
     * 更新购物车所有商品选中状态
     * @param memberId 会员ID
     * @param selected 选中状态
     * @return 操作结果
     */
    Result updateAllCartItemsSelected(Long memberId, Boolean selected);

    /**
     * 删除购物车商品
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @return 操作结果
     */
    Result deleteCartItem(Long memberId, Long cartId);

    /**
     * 删除购物车商品（根据商品ID）
     * @param memberId 会员ID
     * @param productId 商品ID
     * @return 操作结果
     */
    Result deleteCartItemByProductId(Long memberId, Long productId);

    /**
     * 清空购物车
     * @param memberId 会员ID
     * @return 操作结果
     */
    Result clearCart(Long memberId);

    /**
     * 查询用户购物车列表
     * @param memberId 会员ID
     * @return 购物车列表
     */
    Result getCartList(Long memberId);

    /**
     * 获取选中的购物车商品
     * @param memberId 会员ID
     * @return 选中的购物车商品列表
     */
    List<Cart> getSelectedCartItems(Long memberId);

    /**
     * 计算购物车选中商品总金额
     * @param memberId 会员ID
     * @return 总金额
     */
    java.math.BigDecimal calculateSelectedTotal(Long memberId);
}