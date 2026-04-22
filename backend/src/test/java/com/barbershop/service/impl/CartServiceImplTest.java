package com.barbershop.service.impl;

import com.barbershop.dao.CartDao;
import com.barbershop.dao.ProductDao;
import com.barbershop.entity.Cart;
import com.barbershop.entity.Product;
import com.barbershop.common.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * 购物车服务实现类单元测试
 * 测试购物车业务逻辑的各种场景
 */
@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartDao cartDao;

    @Mock
    private ProductDao productDao;

    @InjectMocks
    private CartServiceImpl cartService;

    private Product testProduct;
    private Cart testCart;
    private Long testMemberId = 1L;
    private Long testProductId = 1L;
    private Long testCartId = 1L;

    @BeforeEach
    void setUp() {
        // 创建测试商品
        testProduct = new Product();
        testProduct.setId(testProductId);
        testProduct.setName("测试商品");
        testProduct.setPrice(new BigDecimal("10.00"));
        testProduct.setStock(100);
        testProduct.setStatus(1); // 上架状态

        // 创建测试购物车项
        testCart = new Cart();
        testCart.setId(testCartId);
        testCart.setMemberId(testMemberId);
        testCart.setProductId(testProductId);
        testCart.setQuantity(2);
        testCart.setSelected(true);
    }

    @Test
    void testAddToCart_Success() {
        // 准备测试数据
        when(productDao.selectById(testProductId)).thenReturn(testProduct);
        when(cartDao.selectByMemberIdAndProductId(testMemberId, testProductId)).thenReturn(null);
        when(cartDao.insert(any(Cart.class))).thenReturn(1);

        // 执行测试
        Result result = cartService.addToCart(testMemberId, testProductId, 2);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("添加到购物车成功", result.getMessage());
        verify(cartDao, times(1)).insert(any(Cart.class));
    }

    @Test
    void testAddToCart_ExistingItem() {
        // 准备测试数据
        when(productDao.selectById(testProductId)).thenReturn(testProduct);
        when(cartDao.selectByMemberIdAndProductId(testMemberId, testProductId)).thenReturn(testCart);
        when(cartDao.updateById(any(Cart.class))).thenReturn(1);

        // 执行测试
        Result result = cartService.addToCart(testMemberId, testProductId, 3);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("添加到购物车成功", result.getMessage());
        verify(cartDao, times(1)).updateById(any(Cart.class));
    }

    @Test
    void testAddToCart_ProductNotExists() {
        // 准备测试数据
        when(productDao.selectById(testProductId)).thenReturn(null);

        // 执行测试
        Result result = cartService.addToCart(testMemberId, testProductId, 2);

        // 验证结果
        assertEquals(500, result.getCode());
        assertEquals("商品不存在", result.getMessage());
        verify(cartDao, never()).insert(any(Cart.class));
    }

    @Test
    void testAddToCart_ProductNotAvailable() {
        // 准备测试数据
        testProduct.setStatus(0); // 下架状态
        when(productDao.selectById(testProductId)).thenReturn(testProduct);

        // 执行测试
        Result result = cartService.addToCart(testMemberId, testProductId, 2);

        // 验证结果
        assertEquals(500, result.getCode());
        assertEquals("商品已下架", result.getMessage());
        verify(cartDao, never()).insert(any(Cart.class));
    }

    @Test
    void testAddToCart_InsufficientStock() {
        // 准备测试数据
        testProduct.setStock(1); // 库存不足
        when(productDao.selectById(testProductId)).thenReturn(testProduct);

        // 执行测试
        Result result = cartService.addToCart(testMemberId, testProductId, 2);

        // 验证结果
        assertEquals(500, result.getCode());
        assertEquals("商品库存不足", result.getMessage());
        verify(cartDao, never()).insert(any(Cart.class));
    }

    @Test
    void testUpdateCartItemQuantity_Success() {
        // 准备测试数据
        when(cartDao.selectById(testCartId)).thenReturn(testCart);
        when(productDao.selectById(testProductId)).thenReturn(testProduct);
        when(cartDao.updateById(any(Cart.class))).thenReturn(1);

        // 执行测试
        Result result = cartService.updateCartItemQuantity(testMemberId, testCartId, 5);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("更新数量成功", result.getMessage());
        verify(cartDao, times(1)).updateById(any(Cart.class));
    }

    @Test
    void testUpdateCartItemQuantity_CartItemNotExists() {
        // 准备测试数据
        when(cartDao.selectById(testCartId)).thenReturn(null);

        // 执行测试
        Result result = cartService.updateCartItemQuantity(testMemberId, testCartId, 5);

        // 验证结果
        assertEquals(500, result.getCode());
        assertEquals("购物车项不存在", result.getMessage());
        verify(cartDao, never()).updateById(any(Cart.class));
    }

    @Test
    void testUpdateCartItemQuantity_NoPermission() {
        // 准备测试数据
        testCart.setMemberId(2L); // 不同会员ID
        when(cartDao.selectById(testCartId)).thenReturn(testCart);

        // 执行测试
        Result result = cartService.updateCartItemQuantity(testMemberId, testCartId, 5);

        // 验证结果
        assertEquals(500, result.getCode());
        assertEquals("无权限操作此购物车项", result.getMessage());
        verify(cartDao, never()).updateById(any(Cart.class));
    }

    @Test
    void testUpdateCartItemSelected_Success() {
        // 准备测试数据
        when(cartDao.selectById(testCartId)).thenReturn(testCart);
        when(cartDao.updateSelectedById(testMemberId, testCartId, false)).thenReturn(1);

        // 执行测试
        Result result = cartService.updateCartItemSelected(testMemberId, testCartId, false);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("更新选中状态成功", result.getMessage());
        verify(cartDao, times(1)).updateSelectedById(testMemberId, testCartId, false);
    }

    @Test
    void testUpdateAllCartItemsSelected_Success() {
        // 准备测试数据
        when(cartDao.updateSelectedByMemberId(testMemberId, false)).thenReturn(1);

        // 执行测试
        Result result = cartService.updateAllCartItemsSelected(testMemberId, false);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("更新选中状态成功", result.getMessage());
        verify(cartDao, times(1)).updateSelectedByMemberId(testMemberId, false);
    }

    @Test
    void testDeleteCartItem_Success() {
        // 准备测试数据
        when(cartDao.selectById(testCartId)).thenReturn(testCart);
        when(cartDao.deleteById(testCartId)).thenReturn(1);

        // 执行测试
        Result result = cartService.deleteCartItem(testMemberId, testCartId);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("删除成功", result.getMessage());
        verify(cartDao, times(1)).deleteById(testCartId);
    }

    @Test
    void testDeleteCartItemByProductId_Success() {
        // 准备测试数据
        when(cartDao.deleteByMemberIdAndProductId(testMemberId, testProductId)).thenReturn(1);

        // 执行测试
        Result result = cartService.deleteCartItemByProductId(testMemberId, testProductId);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("删除成功", result.getMessage());
        verify(cartDao, times(1)).deleteByMemberIdAndProductId(testMemberId, testProductId);
    }

    @Test
    void testClearCart_Success() {
        // 准备测试数据
        when(cartDao.deleteByMemberId(testMemberId)).thenReturn(1);

        // 执行测试
        Result result = cartService.clearCart(testMemberId);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("清空购物车成功", result.getMessage());
        verify(cartDao, times(1)).deleteByMemberId(testMemberId);
    }

    @Test
    void testGetCartList_Success() {
        // 准备测试数据
        List<Cart> cartList = Arrays.asList(testCart);
        when(cartDao.selectByMemberId(testMemberId)).thenReturn(cartList);

        // 执行测试
        Result result = cartService.getCartList(testMemberId);

        // 验证结果
        assertEquals(200, result.getCode());
        assertEquals("查询购物车成功", result.getMessage());
        assertNotNull(result.getData());
        verify(cartDao, times(1)).selectByMemberId(testMemberId);
    }

    @Test
    void testGetSelectedCartItems_Success() {
        // 准备测试数据
        Cart selectedCart = new Cart();
        selectedCart.setId(2L);
        selectedCart.setMemberId(testMemberId);
        selectedCart.setProductId(2L);
        selectedCart.setQuantity(1);
        selectedCart.setSelected(true);

        Cart unselectedCart = new Cart();
        unselectedCart.setId(3L);
        unselectedCart.setMemberId(testMemberId);
        unselectedCart.setProductId(3L);
        unselectedCart.setQuantity(1);
        unselectedCart.setSelected(false);

        List<Cart> cartList = Arrays.asList(testCart, selectedCart, unselectedCart);
        when(cartDao.selectByMemberId(testMemberId)).thenReturn(cartList);

        // 执行测试
        List<Cart> selectedItems = cartService.getSelectedCartItems(testMemberId);

        // 验证结果
        assertEquals(2, selectedItems.size());
        assertTrue(selectedItems.contains(testCart));
        assertTrue(selectedItems.contains(selectedCart));
        assertFalse(selectedItems.contains(unselectedCart));
    }

    @Test
    void testCalculateSelectedTotal_Success() {
        // 准备测试数据
        Product product1 = new Product();
        product1.setPrice(new BigDecimal("10.00"));
        testCart.setProduct(product1);

        Product product2 = new Product();
        product2.setPrice(new BigDecimal("20.00"));
        
        Cart selectedCart2 = new Cart();
        selectedCart2.setId(2L);
        selectedCart2.setMemberId(testMemberId);
        selectedCart2.setProductId(2L);
        selectedCart2.setQuantity(3);
        selectedCart2.setSelected(true);
        selectedCart2.setProduct(product2);

        List<Cart> cartList = Arrays.asList(testCart, selectedCart2);
        when(cartDao.selectByMemberId(testMemberId)).thenReturn(cartList);

        // 执行测试
        BigDecimal total = cartService.calculateSelectedTotal(testMemberId);

        // 验证结果
        assertEquals(new BigDecimal("70.00"), total); // (10.00 * 2) + (20.00 * 3)
    }
}