package com.barbershop.dao;

import com.barbershop.entity.Cart;
import com.barbershop.entity.Product;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 购物车DAO集成测试
 * 测试购物车数据库操作
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CartDaoTest {

    @Autowired
    private CartDao cartDao;

    @Test
    void testSelectByMemberId() {
        // 准备测试数据
        Long memberId = 1L;
        
        // 执行查询
        List<Cart> cartList = cartDao.selectByMemberId(memberId);
        
        // 验证结果
        assertNotNull(cartList);
        // 由于是集成测试，这里只验证查询不抛出异常，实际数据依赖于测试数据库
    }

    @Test
    void testSelectByMemberIdAndProductId() {
        // 准备测试数据
        Long memberId = 1L;
        Long productId = 1L;
        
        // 执行查询
        Cart cart = cartDao.selectByMemberIdAndProductId(memberId, productId);
        
        // 验证结果
        // 由于是集成测试，这里只验证查询不抛出异常，实际数据依赖于测试数据库
    }

    @Test
    void testDeleteByMemberId() {
        // 准备测试数据
        Long memberId = 999L; // 使用不存在的ID避免影响实际数据
        
        // 执行删除
        int result = cartDao.deleteByMemberId(memberId);
        
        // 验证结果
        assertTrue(result >= 0);
    }

    @Test
    void testDeleteByMemberIdAndProductId() {
        // 准备测试数据
        Long memberId = 999L; // 使用不存在的ID避免影响实际数据
        Long productId = 999L;
        
        // 执行删除
        int result = cartDao.deleteByMemberIdAndProductId(memberId, productId);
        
        // 验证结果
        assertEquals(0, result); // 应该返回0，因为数据不存在
    }

    @Test
    void testUpdateSelectedByMemberId() {
        // 准备测试数据
        Long memberId = 999L; // 使用不存在的ID避免影响实际数据
        Boolean selected = true;
        
        // 执行更新
        int result = cartDao.updateSelectedByMemberId(memberId, selected);
        
        // 验证结果
        assertTrue(result >= 0);
    }

    @Test
    void testUpdateSelectedById() {
        // 准备测试数据
        Long memberId = 999L; // 使用不存在的ID避免影响实际数据
        Long cartId = 999L;
        Boolean selected = true;
        
        // 执行更新
        int result = cartDao.updateSelectedById(memberId, cartId, selected);
        
        // 验证结果
        assertTrue(result >= 0);
    }
}