package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.Cart;
import com.barbershop.service.CartService;
import com.barbershop.utils.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 购物车控制器
 * 提供购物车相关的API接口
 */
@Tag(name = "购物车管理")
@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;
    
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 添加商品到购物车
     * @param params 请求参数，包含商品ID和数量
     * @return 操作结果
     */
    @Operation(summary = "添加商品到购物车")
    @PostMapping("/add")
    public Result addToCart(@RequestBody Map<String, Object> params) {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 获取参数
            Long productId = Long.valueOf(params.get("productId").toString());
            Integer quantity = Integer.valueOf(params.get("quantity").toString());
            
            // 调用服务方法
            return cartService.addToCart(memberId, productId, quantity);
        } catch (Exception e) {
            return Result.error("添加到购物车失败：" + e.getMessage());
        }
    }

    /**
     * 更新购物车商品数量
     * @param params 请求参数，包含购物车项ID和数量
     * @return 操作结果
     */
    @Operation(summary = "更新购物车商品数量")
    @PostMapping("/updateQuantity")
    public Result updateCartItemQuantity(@RequestBody Map<String, Object> params) {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 获取参数
            Long cartId = Long.valueOf(params.get("cartId").toString());
            Integer quantity = Integer.valueOf(params.get("quantity").toString());
            
            // 调用服务方法
            return cartService.updateCartItemQuantity(memberId, cartId, quantity);
        } catch (Exception e) {
            return Result.error("更新数量失败：" + e.getMessage());
        }
    }

    /**
     * 更新购物车商品选中状态
     * @param params 请求参数，包含购物车项ID和选中状态
     * @return 操作结果
     */
    @ApiOperation("更新购物车商品选中状态")
    @PostMapping("/updateSelected")
    public Result updateCartItemSelected(@RequestBody Map<String, Object> params) {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 获取参数
            Long cartId = Long.valueOf(params.get("cartId").toString());
            Boolean selected = Boolean.valueOf(params.get("selected").toString());
            
            // 调用服务方法
            return cartService.updateCartItemSelected(memberId, cartId, selected);
        } catch (Exception e) {
            return Result.error("更新选中状态失败：" + e.getMessage());
        }
    }

    /**
     * 更新购物车所有商品选中状态
     * @param params 请求参数，包含选中状态
     * @return 操作结果
     */
    @Operation(summary = "更新购物车所有商品选中状态")
    @PostMapping("/updateAllSelected")
    public Result updateAllCartItemsSelected(@RequestBody Map<String, Object> params) {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 获取参数
            Boolean selected = Boolean.valueOf(params.get("selected").toString());
            
            // 调用服务方法
            return cartService.updateAllCartItemsSelected(memberId, selected);
        } catch (Exception e) {
            return Result.error("更新选中状态失败：" + e.getMessage());
        }
    }

    /**
     * 删除购物车商品
     * @param params 请求参数，包含购物车项ID
     * @return 操作结果
     */
    @Operation(summary = "删除购物车商品")
    @PostMapping("/delete")
    public Result deleteCartItem(@RequestBody Map<String, Object> params) {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 获取参数
            Long cartId = Long.valueOf(params.get("cartId").toString());
            
            // 调用服务方法
            return cartService.deleteCartItem(memberId, cartId);
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 删除购物车商品（根据商品ID）
     * @param params 请求参数，包含商品ID
     * @return 操作结果
     */
    @Operation(summary = "删除购物车商品（根据商品ID）")
    @PostMapping("/deleteByProductId")
    public Result deleteCartItemByProductId(@RequestBody Map<String, Object> params) {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 获取参数
            Long productId = Long.valueOf(params.get("productId").toString());
            
            // 调用服务方法
            return cartService.deleteCartItemByProductId(memberId, productId);
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 清空购物车
     * @return 操作结果
     */
    @ApiOperation("清空购物车")
    @PostMapping("/clear")
    public Result clearCart() {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 调用服务方法
            return cartService.clearCart(memberId);
        } catch (Exception e) {
            return Result.error("清空购物车失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户购物车列表
     * @return 购物车列表
     */
    @Operation(summary = "查询用户购物车列表")
    @GetMapping("/list")
    public Result getCartList() {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 调用服务方法
            return cartService.getCartList(memberId);
        } catch (Exception e) {
            return Result.error("查询购物车失败：" + e.getMessage());
        }
    }

    /**
     * 获取选中的购物车商品
     * @return 选中的购物车商品列表
     */
    @ApiOperation("获取选中的购物车商品")
    @GetMapping("/selected")
    public Result getSelectedCartItems() {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 调用服务方法
            List<Cart> selectedItems = cartService.getSelectedCartItems(memberId);
            return Result.success("查询选中商品成功", selectedItems);
        } catch (Exception e) {
            return Result.error("查询选中商品失败：" + e.getMessage());
        }
    }

    /**
     * 计算购物车选中商品总金额
     * @return 总金额
     */
    @Operation(summary = "计算购物车选中商品总金额")
    @GetMapping("/total")
    public Result calculateSelectedTotal() {
        try {
            // 从请求头中获取会员ID
            Long memberId = getMemberIdFromToken();
            
            // 调用服务方法
            BigDecimal total = cartService.calculateSelectedTotal(memberId);
            return Result.success("计算总金额成功", total);
        } catch (Exception e) {
            return Result.error("计算总金额失败：" + e.getMessage());
        }
    }

    /**
     * 从请求头中获取会员ID
     * @return 会员ID
     */
    private Long getMemberIdFromToken() {
        try {
            // 从当前请求中获取token
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                throw new RuntimeException("无法获取请求上下文");
            }
            
            HttpServletRequest request = attributes.getRequest();
            String token = request.getHeader("Authorization");
            
            if (!StringUtils.hasText(token)) {
                throw new RuntimeException("用户未登录");
            }
            
            // 去除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // 从token中获取用户ID
            Long userId = jwtUtils.getUserIdFromToken(token);
            if (userId == null) {
                throw new RuntimeException("无效的token");
            }
            
            return userId;
        } catch (Exception e) {
            throw new RuntimeException("获取用户信息失败：" + e.getMessage());
        }
    }
}