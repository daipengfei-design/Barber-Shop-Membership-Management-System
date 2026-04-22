package com.barbershop.controller;

import com.barbershop.entity.Member;
import com.barbershop.service.MemberService;
import com.barbershop.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 会员控制器
 * 处理会员相关的HTTP请求
 */
@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    /**
     * 会员注册
     * @param params 注册参数
     * @return 注册结果
     */
    @PostMapping("/register")
    public Result register(@RequestBody java.util.Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");
        return memberService.register(phone, password);
    }

    /**
     * 会员登录
     * @param params 登录参数
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result login(@RequestBody java.util.Map<String, String> params) {
        String phone = params.get("phone");
        String password = params.get("password");
        return memberService.login(phone, password);
    }

    /**
     * 微信小程序登录
     * @param params 登录参数
     * @return 登录结果
     */
    @PostMapping("/wxLogin")
    public Result wxLogin(@RequestBody java.util.Map<String, String> params) {
        String code = params.get("code");
        return memberService.wxLogin(code);
    }

    /**
     * 获取当前登录会员信息
     * @return 当前会员信息
     */
    @GetMapping("/current")
    public Result getCurrentMember() {
        Member member = memberService.getCurrentMember();
        if (member != null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("member", member);
            return Result.success("获取会员信息成功", data);
        } else {
            return Result.error("未获取到会员信息");
        }
    }

    /**
     * 根据ID查询会员详情
     * @param id 会员ID
     * @return 会员详情
     */
    @GetMapping("/detail/{id}")
    public Result getMemberDetail(@PathVariable Long id) {
        Member member = memberService.getMemberById(id);
        if (member != null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("member", member);
            return Result.success("查询会员详情成功", data);
        } else {
            return Result.error("会员不存在");
        }
    }

    /**
     * 根据手机号查询会员
     * @param phone 手机号
     * @return 会员信息
     */
    @GetMapping("/phone/{phone}")
    public Result getMemberByPhone(@PathVariable String phone) {
        Member member = memberService.getMemberByPhone(phone);
        if (member != null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("member", member);
            return Result.success("查询会员成功", data);
        } else {
            return Result.error("会员不存在");
        }
    }

    /**
     * 根据会员卡号查询会员
     * @param memberNo 会员卡号
     * @return 会员信息
     */
    @GetMapping("/memberNo/{memberNo}")
    public Result getMemberByMemberNo(@PathVariable String memberNo) {
        Member member = memberService.getMemberByMemberNo(memberNo);
        if (member != null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("member", member);
            return Result.success("查询会员成功", data);
        } else {
            return Result.error("会员不存在");
        }
    }

    /**
     * 根据OpenID查询会员
     * @param openId 微信OpenID
     * @return 会员信息
     */
    @GetMapping("/openId/{openId}")
    public Result getMemberByOpenId(@PathVariable String openId) {
        Member member = memberService.getMemberByOpenId(openId);
        if (member != null) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("member", member);
            return Result.success("查询会员成功", data);
        } else {
            return Result.error("会员不存在");
        }
    }

    /**
     * 新增会员
     * @param member 会员信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public Result addMember(@RequestBody Member member) {
        return memberService.addMember(member);
    }

    /**
     * 更新会员信息
     * @param member 会员信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result updateMember(@RequestBody Member member) {
        return memberService.updateMember(member);
    }

    /**
     * 更新会员密码
     * @param params 密码参数
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody java.util.Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        return memberService.updatePassword(oldPassword, newPassword);
    }

    /**
     * 重置会员密码
     * @param params 重置参数
     * @return 操作结果
     */
    @PostMapping("/resetPassword")
    public Result resetPassword(@RequestBody java.util.Map<String, String> params) {
        String phone = params.get("phone");
        String newPassword = params.get("newPassword");
        String code = params.get("code");
        return memberService.resetPassword(phone, newPassword, code);
    }

    /**
     * 删除会员
     * @param id 会员ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteMember(@PathVariable Long id) {
        return memberService.deleteMember(id);
    }

    /**
     * 批量删除会员
     * @param ids 会员ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batchDelete")
    public Result batchDeleteMember(@RequestBody java.util.List<Long> ids) {
        return memberService.batchDeleteMember(ids);
    }

    /**
     * 冻结/解冻会员
     * @param params 冻结参数
     * @return 操作结果
     */
    @PutMapping("/freeze")
    public Result freezeMember(@RequestBody java.util.Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        Integer status = (Integer) params.get("status");
        return memberService.freezeMember(id, status);
    }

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
    @GetMapping("/list")
    public Result getMemberList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String memberNo,
            @RequestParam(required = false) Long levelId,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size
    ) {
        return memberService.getMemberList(name, phone, memberNo, levelId, status, page, size);
    }

    /**
     * 会员充值
     * @param params 充值参数
     * @return 操作结果
     */
    @PostMapping("/recharge")
    public Result recharge(@RequestBody java.util.Map<String, Object> params) {
        Long memberId = Long.valueOf(params.get("memberId").toString());
        java.math.BigDecimal amount = new java.math.BigDecimal(params.get("amount").toString());
        return memberService.recharge(memberId, amount);
    }

    /**
     * 会员消费
     * @param params 消费参数
     * @return 操作结果
     */
    @PostMapping("/consume")
    public Result consume(@RequestBody java.util.Map<String, Object> params) {
        Long memberId = Long.valueOf(params.get("memberId").toString());
        java.math.BigDecimal amount = new java.math.BigDecimal(params.get("amount").toString());
        Integer points = (Integer) params.get("points");
        return memberService.consume(memberId, amount, points);
    }

    /**
     * 根据标签查询会员列表
     * @param tag 标签
     * @return 会员列表
     */
    @GetMapping("/tag/{tag}")
    public Result getMembersByTag(@PathVariable String tag) {
        java.util.List<Member> members = memberService.getMembersByTag(tag);
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("members", members);
        return Result.success("查询会员列表成功", data);
    }

    /**
     * 会员等级升级
     * @param params 升级参数
     * @return 操作结果
     */
    @PostMapping("/upgrade")
    public Result upgradeMemberLevel(@RequestBody java.util.Map<String, Object> params) {
        Long memberId = Long.valueOf(params.get("memberId").toString());
        Integer newLevel = (Integer) params.get("newLevel");
        return memberService.upgradeMemberLevel(memberId, newLevel);
    }
    
    /**
     * 上传会员头像
     * @param file 头像文件
     * @return 上传结果
     */
    @PostMapping("/upload/avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        return memberService.uploadAvatar(file);
    }
}