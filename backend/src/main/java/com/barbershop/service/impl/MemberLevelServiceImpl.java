package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.MemberLevelDao;
import com.barbershop.entity.MemberLevel;
import com.barbershop.service.MemberLevelService;
import com.barbershop.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 会员等级服务实现类
 * 实现会员等级相关的业务逻辑
 */
@Service
public class MemberLevelServiceImpl extends ServiceImpl<MemberLevelDao, MemberLevel> implements MemberLevelService {

    @Autowired
    private MemberLevelDao memberLevelDao;

    /**
     * 获取所有会员等级
     * @return 会员等级列表
     */
    @Override
    public List<MemberLevel> getAllLevels() {
        QueryWrapper<MemberLevel> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByAsc("sort");
        return memberLevelDao.selectList(queryWrapper);
    }

    /**
     * 根据ID获取会员等级
     * @param id 会员等级ID
     * @return 会员等级信息
     */
    @Override
    public MemberLevel getLevelById(Long id) {
        return memberLevelDao.selectById(id);
    }

    /**
     * 根据积分获取会员等级
     * @param points 积分
     * @return 会员等级信息
     */
    @Override
    public MemberLevel getLevelByPoints(Integer points) {
        return memberLevelDao.selectByPoints(points);
    }

    /**
     * 根据消费金额获取会员等级
     * @param consumeAmount 消费金额
     * @return 会员等级信息
     */
    @Override
    public MemberLevel getLevelByConsumeAmount(BigDecimal consumeAmount) {
        return memberLevelDao.selectByConsumeAmount(consumeAmount);
    }

    /**
     * 根据等级标识获取会员等级
     * @param levelKey 等级标识
     * @return 会员等级信息
     */
    @Override
    public MemberLevel getLevelByLevelKey(String levelKey) {
        return memberLevelDao.selectByLevelKey(levelKey);
    }

    /**
     * 新增会员等级
     * @param memberLevel 会员等级信息
     * @return 操作结果
     */
    @Override
    public Result addLevel(MemberLevel memberLevel) {
        // 验证参数
        if (!StringUtils.hasText(memberLevel.getName())) {
            return Result.badRequest("等级名称不能为空");
        }
        if (!StringUtils.hasText(memberLevel.getLevelKey())) {
            return Result.badRequest("等级标识不能为空");
        }

        // 验证等级标识是否已存在
        if (memberLevelDao.selectByLevelKey(memberLevel.getLevelKey()) != null) {
            return Result.badRequest("等级标识已存在");
        }

        // 设置默认值
        if (memberLevel.getDiscountRate() == null) {
            memberLevel.setDiscountRate(100);
        }
        if (memberLevel.getPointsMultiple() == null) {
            memberLevel.setPointsMultiple(1.0);
        }
        if (memberLevel.getSort() == null) {
            memberLevel.setSort(0);
        }
        if (memberLevel.getStatus() == null) {
            memberLevel.setStatus(1);
        }

        // 设置创建时间和更新时间
        Date now = new Date();
        memberLevel.setCreateTime(now);
        memberLevel.setUpdateTime(now);

        // 保存会员等级
        int result = memberLevelDao.insert(memberLevel);
        if (result > 0) {
            return Result.success("会员等级创建成功");
        } else {
            return Result.error("会员等级创建失败");
        }
    }

    /**
     * 更新会员等级
     * @param memberLevel 会员等级信息
     * @return 操作结果
     */
    @Override
    public Result updateLevel(MemberLevel memberLevel) {
        // 验证会员等级是否存在
        MemberLevel existingLevel = memberLevelDao.selectById(memberLevel.getId());
        if (existingLevel == null) {
            return Result.error("会员等级不存在");
        }

        // 验证等级标识是否已被其他等级使用
        if (!existingLevel.getLevelKey().equals(memberLevel.getLevelKey())) {
            if (memberLevelDao.selectByLevelKey(memberLevel.getLevelKey()) != null) {
                return Result.badRequest("等级标识已存在");
            }
        }

        // 设置更新时间
        memberLevel.setUpdateTime(new Date());

        // 更新会员等级
        int result = memberLevelDao.updateById(memberLevel);
        if (result > 0) {
            return Result.success("会员等级更新成功");
        } else {
            return Result.error("会员等级更新失败");
        }
    }

    /**
     * 删除会员等级
     * @param id 会员等级ID
     * @return 操作结果
     */
    @Override
    public Result deleteLevel(Long id) {
        // TODO: 检查是否有会员正在使用该等级

        int result = memberLevelDao.deleteById(id);
        if (result > 0) {
            return Result.success("会员等级删除成功");
        } else {
            return Result.error("会员等级删除失败");
        }
    }

    /**
     * 批量删除会员等级
     * @param ids 会员等级ID列表
     * @return 操作结果
     */
    @Override
    public Result batchDeleteLevel(List<Long> ids) {
        // TODO: 检查是否有会员正在使用这些等级

        int result = memberLevelDao.deleteBatchIds(ids);
        if (result > 0) {
            return Result.success("会员等级删除成功");
        } else {
            return Result.error("会员等级删除失败");
        }
    }

    /**
     * 更新会员等级状态
     * @param id 会员等级ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @Override
    public Result updateLevelStatus(Long id, Integer status) {
        MemberLevel memberLevel = new MemberLevel();
        memberLevel.setId(id);
        memberLevel.setStatus(status);
        memberLevel.setUpdateTime(new Date());

        int result = memberLevelDao.updateById(memberLevel);
        if (result > 0) {
            return Result.success(status == 1 ? "会员等级启用成功" : "会员等级禁用成功");
        } else {
            return Result.error(status == 1 ? "会员等级启用失败" : "会员等级禁用失败");
        }
    }
}