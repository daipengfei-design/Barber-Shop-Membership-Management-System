package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.MemberLevel;
import com.barbershop.common.Result;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员等级服务接口
 * 定义会员等级相关的业务逻辑方法
 */
public interface MemberLevelService extends IService<MemberLevel> {

    /**
     * 获取所有会员等级
     * @return 会员等级列表
     */
    List<MemberLevel> getAllLevels();

    /**
     * 根据ID获取会员等级
     * @param id 会员等级ID
     * @return 会员等级信息
     */
    MemberLevel getLevelById(Long id);

    /**
     * 根据积分获取会员等级
     * @param points 积分
     * @return 会员等级信息
     */
    MemberLevel getLevelByPoints(Integer points);

    /**
     * 根据消费金额获取会员等级
     * @param consumeAmount 消费金额
     * @return 会员等级信息
     */
    MemberLevel getLevelByConsumeAmount(BigDecimal consumeAmount);

    /**
     * 根据等级标识获取会员等级
     * @param levelKey 等级标识
     * @return 会员等级信息
     */
    MemberLevel getLevelByLevelKey(String levelKey);

    /**
     * 新增会员等级
     * @param memberLevel 会员等级信息
     * @return 操作结果
     */
    Result addLevel(MemberLevel memberLevel);

    /**
     * 更新会员等级
     * @param memberLevel 会员等级信息
     * @return 操作结果
     */
    Result updateLevel(MemberLevel memberLevel);

    /**
     * 删除会员等级
     * @param id 会员等级ID
     * @return 操作结果
     */
    Result deleteLevel(Long id);

    /**
     * 批量删除会员等级
     * @param ids 会员等级ID列表
     * @return 操作结果
     */
    Result batchDeleteLevel(List<Long> ids);

    /**
     * 更新会员等级状态
     * @param id 会员等级ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    Result updateLevelStatus(Long id, Integer status);
}