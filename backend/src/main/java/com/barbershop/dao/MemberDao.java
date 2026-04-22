package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 会员DAO接口
 * 用于对会员表进行数据库操作
 */
@Mapper
public interface MemberDao extends BaseMapper<Member> {

    /**
     * 根据手机号查询会员信息
     * @param phone 手机号
     * @return 会员信息
     */
    Member selectByPhone(String phone);

    /**
     * 根据会员卡号查询会员信息
     * @param memberNo 会员卡号
     * @return 会员信息
     */
    Member selectByMemberNo(String memberNo);

    /**
     * 根据微信OpenID查询会员信息
     * @param openId 微信OpenID
     * @return 会员信息
     */
    Member selectByOpenId(String openId);

    /**
     * 更新会员积分
     * @param id 会员ID
     * @param points 积分变化值（正数为增加，负数为减少）
     * @return 更新结果
     */
    int updatePoints(@Param("id") Long id, @Param("points") Integer points);

    /**
     * 更新会员余额
     * @param id 会员ID
     * @param balance 余额变化值（正数为增加，负数为减少）
     * @return 更新结果
     */
    int updateBalance(@Param("id") Long id, @Param("balance") java.math.BigDecimal balance);

    /**
     * 更新会员累计消费金额
     * @param id 会员ID
     * @param consume 消费金额
     * @return 更新结果
     */
    int updateTotalConsume(@Param("id") Long id, @Param("consume") java.math.BigDecimal consume);

    /**
     * 根据标签查询会员列表
     * @param tag 标签名称
     * @return 会员列表
     */
    List<Member> selectByTag(String tag);

    /**
     * 更新会员等级
     * @param id 会员ID
     * @param levelId 等级ID
     * @return 更新结果
     */
    int updateLevel(@Param("id") Long id, @Param("levelId") Long levelId);

    /**
     * 更新会员最后登录时间
     * @param id 会员ID
     * @return 更新结果
     */
    int updateLastLoginTime(@Param("id") Long id);
}