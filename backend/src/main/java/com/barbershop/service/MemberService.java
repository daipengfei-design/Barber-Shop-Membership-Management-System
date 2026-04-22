package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.Member;
import com.barbershop.common.Result;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员服务接口
 * 定义会员相关的业务逻辑方法
 */
public interface MemberService extends IService<Member> {

    /**
     * 会员注册
     * @param phone 手机号
     * @param password 密码
     * @return 注册结果
     */
    Result register(String phone, String password);

    /**
     * 会员登录
     * @param phone 手机号
     * @param password 密码
     * @return 登录结果，包含token和用户信息
     */
    Result login(String phone, String password);

    /**
     * 微信小程序登录
     * @param code 微信登录code
     * @return 登录结果，包含token和用户信息
     */
    Result wxLogin(String code);

    /**
     * 获取当前登录会员信息
     * @return 当前会员信息
     */
    Member getCurrentMember();

    /**
     * 根据ID查询会员详情
     * @param id 会员ID
     * @return 会员信息
     */
    Member getMemberById(Long id);

    /**
     * 根据手机号查询会员
     * @param phone 手机号
     * @return 会员信息
     */
    Member getMemberByPhone(String phone);

    /**
     * 根据会员卡号查询会员
     * @param memberNo 会员卡号
     * @return 会员信息
     */
    Member getMemberByMemberNo(String memberNo);

    /**
     * 根据OpenID查询会员
     * @param openId 微信OpenID
     * @return 会员信息
     */
    Member getMemberByOpenId(String openId);

    /**
     * 新增会员
     * @param member 会员信息
     * @return 操作结果
     */
    Result addMember(Member member);

    /**
     * 更新会员信息
     * @param member 会员信息
     * @return 操作结果
     */
    Result updateMember(Member member);

    /**
     * 更新会员密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    Result updatePassword(String oldPassword, String newPassword);

    /**
     * 重置会员密码
     * @param phone 手机号
     * @param newPassword 新密码
     * @param code 验证码
     * @return 操作结果
     */
    Result resetPassword(String phone, String newPassword, String code);

    /**
     * 删除会员
     * @param id 会员ID
     * @return 操作结果
     */
    Result deleteMember(Long id);

    /**
     * 批量删除会员
     * @param ids 会员ID列表
     * @return 操作结果
     */
    Result batchDeleteMember(List<Long> ids);

    /**
     * 冻结/解冻会员
     * @param id 会员ID
     * @param status 状态：0-冻结，1-解冻
     * @return 操作结果
     */
    Result freezeMember(Long id, Integer status);

    /**
     * 查询会员列表
     * @param name 会员姓名（可选）
     * @param phone 手机号（可选）
     * @param levelId 会员等级ID（可选）
     * @param status 状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 会员列表和分页信息
     */
    Result getMemberList(String name, String phone, String memberNo, Long levelId, Integer status, Integer page, Integer size);

    /**
     * 会员充值
     * @param memberId 会员ID
     * @param amount 充值金额
     * @return 操作结果
     */
    Result recharge(Long memberId, BigDecimal amount);

    /**
     * 会员消费
     * @param memberId 会员ID
     * @param amount 消费金额
     * @param points 获得积分
     * @return 操作结果
     */
    Result consume(Long memberId, BigDecimal amount, Integer points);

    /**
     * 根据标签查询会员列表
     * @param tag 标签
     * @return 会员列表
     */
    List<Member> getMembersByTag(String tag);

    /**
     * 会员等级升级
     * @param memberId 会员ID
     * @param newLevel 新等级
     * @return 操作结果
     */
    Result upgradeMemberLevel(Long memberId, Integer newLevel);
    
    /**
     * 上传会员头像
     * @param file 头像文件
     * @return 上传结果
     */
    Result uploadAvatar(MultipartFile file);
}