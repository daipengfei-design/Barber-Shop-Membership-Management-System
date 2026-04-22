package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.service.CartService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 购物车控制器集成测试
 * 测试购物车API接口的各种场景
 */
@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @Autowired
    private ObjectMapper objectMapper;

    private Map<String, Object> addToCartRequest;
    private Map<String, Object> updateQuantityRequest;
    private Map<String, Object> updateSelectedRequest;
    private Map<String, Object> updateAllSelectedRequest;
    private Map<String, Object> deleteRequest;
    private Map<String, Object> deleteByProductIdRequest;

    @BeforeEach
    void setUp() {
        // 准备添加到购物车请求
        addToCartRequest = new HashMap<>();
        addToCartRequest.put("productId", 1L);
        addToCartRequest.put("quantity", 2);

        // 准备更新数量请求
        updateQuantityRequest = new HashMap<>();
        updateQuantityRequest.put("cartId", 1L);
        updateQuantityRequest.put("quantity", 5);

        // 准备更新选中状态请求
        updateSelectedRequest = new HashMap<>();
        updateSelectedRequest.put("cartId", 1L);
        updateSelectedRequest.put("selected", false);

        // 准备更新所有选中状态请求
        updateAllSelectedRequest = new HashMap<>();
        updateAllSelectedRequest.put("selected", true);

        // 准备删除请求
        deleteRequest = new HashMap<>();
        deleteRequest.put("cartId", 1L);

        // 准备根据商品ID删除请求
        deleteByProductIdRequest = new HashMap<>();
        deleteByProductIdRequest.put("productId", 1L);
    }

    @Test
    void testAddToCart_Success() throws Exception {
        // 准备测试数据
        when(cartService.addToCart(anyLong(), anyLong(), any(Integer.class)))
                .thenReturn(Result.success("添加到购物车成功"));

        // 执行测试
        mockMvc.perform(post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addToCartRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("添加到购物车成功"));
    }

    @Test
    void testAddToCart_Failure() throws Exception {
        // 准备测试数据
        when(cartService.addToCart(anyLong(), anyLong(), any(Integer.class)))
                .thenReturn(Result.error("商品不存在"));

        // 执行测试
        mockMvc.perform(post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addToCartRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("商品不存在"));
    }

    @Test
    void testUpdateCartItemQuantity_Success() throws Exception {
        // 准备测试数据
        when(cartService.updateCartItemQuantity(anyLong(), anyLong(), any(Integer.class)))
                .thenReturn(Result.success("更新数量成功"));

        // 执行测试
        mockMvc.perform(post("/api/cart/updateQuantity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateQuantityRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("更新数量成功"));
    }

    @Test
    void testUpdateCartItemSelected_Success() throws Exception {
        // 准备测试数据
        when(cartService.updateCartItemSelected(anyLong(), anyLong(), anyBoolean()))
                .thenReturn(Result.success("更新选中状态成功"));

        // 执行测试
        mockMvc.perform(post("/api/cart/updateSelected")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateSelectedRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("更新选中状态成功"));
    }

    @Test
    void testUpdateAllCartItemsSelected_Success() throws Exception {
        // 准备测试数据
        when(cartService.updateAllCartItemsSelected(anyLong(), anyBoolean()))
                .thenReturn(Result.success("更新选中状态成功"));

        // 执行测试
        mockMvc.perform(post("/api/cart/updateAllSelected")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateAllSelectedRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("更新选中状态成功"));
    }

    @Test
    void testDeleteCartItem_Success() throws Exception {
        // 准备测试数据
        when(cartService.deleteCartItem(anyLong(), anyLong()))
                .thenReturn(Result.success("删除成功"));

        // 执行测试
        mockMvc.perform(post("/api/cart/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deleteRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("删除成功"));
    }

    @Test
    void testDeleteCartItemByProductId_Success() throws Exception {
        // 准备测试数据
        when(cartService.deleteCartItemByProductId(anyLong(), anyLong()))
                .thenReturn(Result.success("删除成功"));

        // 执行测试
        mockMvc.perform(post("/api/cart/deleteByProductId")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(deleteByProductIdRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("删除成功"));
    }

    @Test
    void testGetCartList_Success() throws Exception {
        // 准备测试数据
        when(cartService.getCartList(anyLong()))
                .thenReturn(Result.success("查询购物车成功", null));

        // 执行测试
        mockMvc.perform(get("/api/cart/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("查询购物车成功"));
    }

    @Test
    void testGetSelectedCartItems_Success() throws Exception {
        // 准备测试数据
        when(cartService.getSelectedCartItems(anyLong()))
                .thenReturn(java.util.Collections.emptyList());

        // 执行测试
        mockMvc.perform(get("/api/cart/selected"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("查询选中商品成功"));
    }

    @Test
    void testCalculateSelectedTotal_Success() throws Exception {
        // 准备测试数据
        BigDecimal total = new BigDecimal("100.00");
        when(cartService.calculateSelectedTotal(anyLong()))
                .thenReturn(total);

        // 执行测试
        mockMvc.perform(get("/api/cart/total"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("计算总金额成功"))
                .andExpect(jsonPath("$.data").value(100.00));
    }

    @Test
    void testAddToCart_InvalidRequest() throws Exception {
        // 准备无效请求
        Map<String, Object> invalidRequest = new HashMap<>();
        invalidRequest.put("productId", null);
        invalidRequest.put("quantity", 0);

        // 执行测试
        mockMvc.perform(post("/api/cart/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }

    @Test
    void testUpdateQuantity_InvalidRequest() throws Exception {
        // 准备无效请求
        Map<String, Object> invalidRequest = new HashMap<>();
        invalidRequest.put("cartId", null);
        invalidRequest.put("quantity", -1);

        // 执行测试
        mockMvc.perform(post("/api/cart/updateQuantity")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500));
    }
}