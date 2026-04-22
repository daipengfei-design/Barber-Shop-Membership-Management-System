package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.CartDao;
import com.barbershop.dao.ProductDao;
import com.barbershop.entity.Cart;
import com.barbershop.entity.Product;
import com.barbershop.service.CartService;
import com.barbershop.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车服务实现类
 * 实现购物车相关的业务逻辑
 */
@Service
public class CartServiceImpl extends ServiceImpl<CartDao, Cart> implements CartService {

    @Autowired
    private CartDao cartDao;

    @Autowired
    private ProductDao productDao;

    /**
     * 添加商品到购物车
     * @param memberId 会员ID
     * @param productId 商品ID
     * @param quantity 商品数量
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result addToCart(Long memberId, Long productId, Integer quantity) {
        // 参数校验
        if (memberId == null || productId == null || quantity == null || quantity <= 0) {
            return Result.error("参数错误");
        }

        // 检查商品是否存在且上架
        Product product = productDao.selectById(productId);
        if (product == null) {
            return Result.error("商品不存在");
        }
        if (product.getStatus() != 1) {
            return Result.error("商品已下架");
        }

        // 检查库存是否充足
        if (product.getStock() < quantity) {
            return Result.error("商品库存不足");
        }

        // 查询购物车中是否已存在该商品
        Cart existingCartItem = cartDao.selectByMemberIdAndProductId(memberId, productId);
        
        if (existingCartItem != null) {
            // 如果已存在，更新数量
            int newQuantity = existingCartItem.getQuantity() + quantity;
            
            // 再次检查库存
            if (product.getStock() < newQuantity) {
                return Result.error("商品库存不足");
            }
            
            existingCartItem.setQuantity(newQuantity);
            cartDao.updateById(existingCartItem);
        } else {
            // 如果不存在，添加新记录
            Cart cartItem = new Cart();
            cartItem.setMemberId(memberId);
            cartItem.setProductId(productId);
            cartItem.setQuantity(quantity);
            cartItem.setSelected(true);
            cartDao.insert(cartItem);
        }

        return Result.success("添加到购物车成功");
    }

    /**
     * 更新购物车商品数量
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @param quantity 商品数量
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result updateCartItemQuantity(Long memberId, Long cartId, Integer quantity) {
        // 参数校验
        if (memberId == null || cartId == null || quantity == null || quantity <= 0) {
            return Result.error("参数错误");
        }

        // 查询购物车项
        Cart cartItem = cartDao.selectById(cartId);
        if (cartItem == null) {
            return Result.error("购物车项不存在");
        }

        // 验证是否为当前用户的购物车项
        if (!cartItem.getMemberId().equals(memberId)) {
            return Result.error("无权限操作此购物车项");
        }

        // 检查商品库存
        Product product = productDao.selectById(cartItem.getProductId());
        if (product == null) {
            return Result.error("商品不存在");
        }
        if (product.getStock() < quantity) {
            return Result.error("商品库存不足");
        }

        // 更新数量
        cartItem.setQuantity(quantity);
        cartDao.updateById(cartItem);

        return Result.success("更新数量成功");
    }

    /**
     * 更新购物车商品选中状态
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @param selected 选中状态
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result updateCartItemSelected(Long memberId, Long cartId, Boolean selected) {
        // 参数校验
        if (memberId == null || cartId == null || selected == null) {
            return Result.error("参数错误");
        }

        // 查询购物车项
        Cart cartItem = cartDao.selectById(cartId);
        if (cartItem == null) {
            return Result.error("购物车项不存在");
        }

        // 验证是否为当前用户的购物车项
        if (!cartItem.getMemberId().equals(memberId)) {
            return Result.error("无权限操作此购物车项");
        }

        // 更新选中状态
        cartDao.updateSelectedById(memberId, cartId, selected);

        return Result.success("更新选中状态成功");
    }

    /**
     * 更新购物车所有商品选中状态
     * @param memberId 会员ID
     * @param selected 选中状态
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result updateAllCartItemsSelected(Long memberId, Boolean selected) {
        // 参数校验
        if (memberId == null || selected == null) {
            return Result.error("参数错误");
        }

        // 更新所有购物车项的选中状态
        cartDao.updateSelectedByMemberId(memberId, selected);

        return Result.success("更新选中状态成功");
    }

    /**
     * 删除购物车商品
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result deleteCartItem(Long memberId, Long cartId) {
        // 参数校验
        if (memberId == null || cartId == null) {
            return Result.error("参数错误");
        }

        // 查询购物车项
        Cart cartItem = cartDao.selectById(cartId);
        if (cartItem == null) {
            return Result.error("购物车项不存在");
        }

        // 验证是否为当前用户的购物车项
        if (!cartItem.getMemberId().equals(memberId)) {
            return Result.error("无权限操作此购物车项");
        }

        // 删除购物车项
        int deleteResult = cartDao.deleteById(cartId);
        System.out.println("删除购物车项结果: " + deleteResult + ", cartId: " + cartId);

        return Result.success("删除成功");
    }

    /**
     * 删除购物车商品（根据商品ID）
     * @param memberId 会员ID
     * @param productId 商品ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result deleteCartItemByProductId(Long memberId, Long productId) {
        // 参数校验
        if (memberId == null || productId == null) {
            return Result.error("参数错误");
        }

        // 删除购物车项
        int result = cartDao.deleteByMemberIdAndProductId(memberId, productId);
        
        if (result > 0) {
            return Result.success("删除成功");
        } else {
            return Result.error("购物车项不存在");
        }
    }

    /**
     * 清空购物车
     * @param memberId 会员ID
     * @return 操作结果
     */
    @Override
    @Transactional
    public Result clearCart(Long memberId) {
        // 参数校验
        if (memberId == null) {
            return Result.error("参数错误");
        }

        // 清空购物车
        cartDao.deleteByMemberId(memberId);

        return Result.success("清空购物车成功");
    }

    /**
     * 查询用户购物车列表
     * @param memberId 会员ID
     * @return 购物车列表
     */
    @Override
    public Result getCartList(Long memberId) {
        // 参数校验
        if (memberId == null) {
            return Result.error("参数错误");
        }

        // 查询购物车列表
        List<Cart> cartList = cartDao.selectByMemberId(memberId);

        return Result.success("查询购物车成功", cartList);
    }

    /**
     * 获取选中的购物车商品
     * @param memberId 会员ID
     * @return 选中的购物车商品列表
     */
    @Override
    public List<Cart> getSelectedCartItems(Long memberId) {
        // 查询购物车列表
        List<Cart> cartList = cartDao.selectByMemberId(memberId);
        
        // 过滤选中的商品
        return cartList.stream()
                .filter(Cart::getSelected)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 计算购物车选中商品总金额
     * @param memberId 会员ID
     * @return 总金额
     */
    @Override
    public BigDecimal calculateSelectedTotal(Long memberId) {
        List<Cart> selectedItems = getSelectedCartItems(memberId);
        
        BigDecimal total = BigDecimal.ZERO;
        for (Cart item : selectedItems) {
            if (item.getProduct() != null) {
                BigDecimal itemTotal = item.getProduct().getPrice()
                        .multiply(new BigDecimal(item.getQuantity()));
                total = total.add(itemTotal);
            }
        }
        
        return total;
    }
}