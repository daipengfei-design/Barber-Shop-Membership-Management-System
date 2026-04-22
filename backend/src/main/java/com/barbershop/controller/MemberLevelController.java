package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.MemberLevel;
import com.barbershop.service.MemberLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.math.BigDecimal;

/**
 * 会员等级控制器
 * 处理会员等级相关的HTTP请求
 */
@RestController
@RequestMapping("/member-level")
@CrossOrigin
public class MemberLevelController {

    @Autowired
    private MemberLevelService memberLevelService;

    /**
     * 获取所有会员等级
     * @return 会员等级列表
     */
    @GetMapping("/list")
    public Result getAllMemberLevels() {
        List<MemberLevel> memberLevels = memberLevelService.getAllLevels();
        return Result.success(memberLevels);
    }

    /**
     * 根据ID获取会员等级
     * @param id 会员等级ID
     * @return 会员等级信息
     */
    @GetMapping("/{id}")
    public Result getMemberLevelById(@PathVariable Long id) {
        MemberLevel memberLevel = memberLevelService.getLevelById(id);
        if (memberLevel == null) {
            return Result.error("会员等级不存在");
        }
        return Result.success(memberLevel);
    }

    /**
     * 根据积分获取会员等级
     * @param points 积分值
     * @return 会员等级信息
     */
    @GetMapping("/points/{points}")
    public Result getMemberLevelByPoints(@PathVariable Integer points) {
        MemberLevel memberLevel = memberLevelService.getLevelByPoints(points);
        if (memberLevel == null) {
            return Result.error("未找到对应的会员等级");
        }
        return Result.success(memberLevel);
    }

    /**
     * 根据消费金额获取会员等级
     * @param consumeAmount 消费金额
     * @return 会员等级信息
     */
    @GetMapping("/consume/{consumeAmount}")
    public Result getMemberLevelByConsumeAmount(@PathVariable Double consumeAmount) {
        // 将Double转换为BigDecimal
        MemberLevel memberLevel = memberLevelService.getLevelByConsumeAmount(BigDecimal.valueOf(consumeAmount));
        if (memberLevel == null) {
            return Result.error("未找到对应的会员等级");
        }
        return Result.success(memberLevel);
    }

    /**
     * 根据等级标识获取会员等级
     * @param levelKey 等级标识
     * @return 会员等级信息
     */
    @GetMapping("/key/{levelKey}")
    public Result getMemberLevelByLevelKey(@PathVariable String levelKey) {
        MemberLevel memberLevel = memberLevelService.getLevelByLevelKey(levelKey);
        if (memberLevel == null) {
            return Result.error("会员等级不存在");
        }
        return Result.success(memberLevel);
    }

    /**
     * 新增会员等级
     * @param memberLevel 会员等级信息
     * @return 操作结果
     */
    @PostMapping
    public Result addMemberLevel(@RequestBody MemberLevel memberLevel) {
        return memberLevelService.addLevel(memberLevel);
    }

    /**
     * 更新会员等级
     * @param memberLevel 会员等级信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateMemberLevel(@RequestBody MemberLevel memberLevel) {
        return memberLevelService.updateLevel(memberLevel);
    }

    /**
     * 删除会员等级
     * @param id 会员等级ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteMemberLevel(@PathVariable Long id) {
        return memberLevelService.deleteLevel(id);
    }

    /**
     * 批量删除会员等级
     * @param ids 会员等级ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result batchDeleteMemberLevel(@RequestBody List<Long> ids) {
        return memberLevelService.batchDeleteLevel(ids);
    }

    /**
     * 更新会员等级状态
     * @param id 会员等级ID
     * @param status 状态：0-禁用，1-启用
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result updateMemberLevelStatus(@RequestParam Long id, @RequestParam Integer status) {
        return memberLevelService.updateLevelStatus(id, status);
    }
}