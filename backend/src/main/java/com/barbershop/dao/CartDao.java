package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Cart;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车DAO接口
 * 用于对购物车表进行数据库操作
 */
@Mapper
public interface CartDao extends BaseMapper<Cart> {

    /**
     * 根据会员ID查询购物车列表
     * @param memberId 会员ID
     * @return 购物车列表
     */
    List<Cart> selectByMemberId(Long memberId);

    /**
     * 根据会员ID和商品ID查询购物车项
     * @param memberId 会员ID
     * @param productId 商品ID
     * @return 购物车项
     */
    Cart selectByMemberIdAndProductId(@Param("memberId") Long memberId, @Param("productId") Long productId);

    /**
     * 根据会员ID删除购物车项
     * @param memberId 会员ID
     * @return 删除结果
     */
    int deleteByMemberId(Long memberId);

    /**
     * 根据会员ID和商品ID删除购物车项
     * @param memberId 会员ID
     * @param productId 商品ID
     * @return 删除结果
     */
    int deleteByMemberIdAndProductId(@Param("memberId") Long memberId, @Param("productId") Long productId);

    /**
     * 根据会员ID更新选中状态
     * @param memberId 会员ID
     * @param selected 选中状态
     * @return 更新结果
     */
    int updateSelectedByMemberId(@Param("memberId") Long memberId, @Param("selected") Boolean selected);

    /**
     * 根据会员ID和购物车项ID更新选中状态
     * @param memberId 会员ID
     * @param cartId 购物车项ID
     * @param selected 选中状态
     * @return 更新结果
     */
    int updateSelectedById(@Param("memberId") Long memberId, @Param("cartId") Long cartId, @Param("selected") Boolean selected);
}