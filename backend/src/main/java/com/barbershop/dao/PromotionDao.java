package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Promotion;

import java.util.List;

/**
 * 促销活动DAO接口
 */
public interface PromotionDao extends BaseMapper<Promotion> {

    /**
     * 查询当前生效的促销活动列表
     * @return 生效的促销活动列表
     */
    List<Promotion> selectActivePromotions();
}