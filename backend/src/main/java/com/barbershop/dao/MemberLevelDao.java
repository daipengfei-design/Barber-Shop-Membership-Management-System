package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.MemberLevel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员等级DAO接口
 * 用于对会员等级表进行数据库操作
 */
@Mapper
public interface MemberLevelDao extends BaseMapper<MemberLevel> {

    /**
     * 根据积分获取对应的会员等级
     * @param points 积分
     * @return 会员等级信息
     */
    MemberLevel selectByPoints(Integer points);

    /**
     * 根据消费金额获取对应的会员等级
     * @param consumeAmount 消费金额
     * @return 会员等级信息
     */
    MemberLevel selectByConsumeAmount(java.math.BigDecimal consumeAmount);

    /**
     * 根据等级标识获取会员等级
     * @param levelKey 等级标识
     * @return 会员等级信息
     */
    MemberLevel selectByLevelKey(String levelKey);
}