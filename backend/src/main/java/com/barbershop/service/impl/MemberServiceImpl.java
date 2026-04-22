package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.dao.MemberDao;
import com.barbershop.entity.Member;
import com.barbershop.service.MemberService;
import com.barbershop.service.WxMiniappService;
import com.barbershop.dto.WxLoginResult;
import com.barbershop.common.Result;
import com.barbershop.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 会员服务实现类
 * 实现会员相关的业务逻辑
 */
@Service
public class MemberServiceImpl extends ServiceImpl<MemberDao, Member> implements MemberService {

    @Autowired
    private MemberDao memberDao;
    
    @Autowired
    private WxMiniappService wxMiniappService;
    
    @Autowired
    private JwtUtils jwtUtils;

    @Value("${system.upload-path}")
    private String uploadPath;

    @Override
    public Result register(String phone, String password) {
        // 验证手机号是否已存在
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        Member existMember = memberDao.selectOne(queryWrapper);
        if (existMember != null) {
            return Result.error("手机号已被注册");
        }

        // 创建新会员
        Member member = new Member();
        member.setPhone(phone);
        member.setPassword(DigestUtils.md5DigestAsHex(password.getBytes()));
        member.setMemberNo(generateMemberNo());
        member.setBalance(new BigDecimal("0"));
        member.setPoints(0);
        member.setMemberLevel(1); // 默认等级
        member.setStatus(1); // 正常状态
        member.setCreateTime(new java.util.Date());
        member.setUpdateTime(new java.util.Date());

        int result = memberDao.insert(member);
        if (result > 0) {
            return Result.success("注册成功");
        } else {
            return Result.error("注册失败");
        }
    }

    @Override
    public Result login(String phone, String password) {
        // 验证手机号和密码
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        Member member = memberDao.selectOne(queryWrapper);
        
        if (member == null) {
            return Result.error("用户不存在");
        }
        
        if (!member.getPassword().equals(DigestUtils.md5DigestAsHex(password.getBytes()))) {
            return Result.error("密码错误");
        }
        
        if (member.getStatus() == 0) {
            return Result.error("账户已被冻结");
        }

        // 更新最后登录时间
        member.setLastLoginTime(new java.util.Date());
        member.setUpdateTime(new java.util.Date());
        memberDao.updateById(member);

        // 生成token
        String token = jwtUtils.generateToken(member.getId(), member.getPhone(), 2); // 2表示会员类型

        // 创建返回数据
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("token", token);
        data.put("user", member);

        // 返回登录结果
        return Result.success("登录成功", data);
    }

    @Override
    public Result wxLogin(String code) {
        try {
            // 调用微信API，通过code获取用户的openid和session_key
            WxLoginResult wxResult = wxMiniappService.login(code);
            if (wxResult == null || wxResult.getOpenid() == null) {
                return Result.error("微信登录失败");
            }
            
            String openId = wxResult.getOpenid();
            String sessionKey = wxResult.getSessionKey();
            
            // 根据openid查询会员
            Member member = memberDao.selectByOpenId(openId);
            
            if (member == null) {
                // 用户不存在，自动注册
                member = new Member();
                member.setOpenId(openId);
                member.setSessionKey(sessionKey);
                member.setMemberNo(generateMemberNo());
                member.setNickname("微信用户");
                member.setBalance(new BigDecimal("0"));
                member.setPoints(0);
                member.setMemberLevel(1); // 默认等级
                member.setStatus(1); // 正常状态
                member.setCreateTime(new java.util.Date());
                member.setUpdateTime(new java.util.Date());
                
                memberDao.insert(member);
            } else {
                // 用户存在，检查状态
                if (member.getStatus() == 0) {
                    return Result.error("账户已被冻结");
                }
                
                // 更新session_key和最后登录时间
                member.setSessionKey(sessionKey);
                member.setLastLoginTime(new java.util.Date());
                member.setUpdateTime(new java.util.Date());
                memberDao.updateById(member);
            }

            // 生成token
            String token = jwtUtils.generateToken(member.getId(), member.getPhone(), 2); // 2表示会员类型

            // 创建返回数据
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("token", token);
            data.put("user", member);

            // 返回登录结果
            return Result.success("登录成功", data);
        } catch (Exception e) {
            return Result.error("微信登录异常：" + e.getMessage());
        }
    }

    @Override
    public Member getCurrentMember() {
        try {
            // 从当前请求中获取token
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) {
                return null;
            }
            
            HttpServletRequest request = attributes.getRequest();
            String token = request.getHeader("Authorization");
            
            if (!StringUtils.hasText(token)) {
                return null;
            }
            
            // 去除Bearer前缀
            if (token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            
            // 从token中获取用户ID
            Long userId = jwtUtils.getUserIdFromToken(token);
            if (userId == null) {
                return null;
            }
            
            // 根据用户ID查询会员信息
            return memberDao.selectById(userId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Member getMemberById(Long id) {
        if (id == null) {
            return null;
        }
        return baseMapper.selectById(id);
    }

    @Override
    public Member getMemberByPhone(String phone) {
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        return memberDao.selectOne(queryWrapper);
    }

    @Override
    public Member getMemberByMemberNo(String memberNo) {
        return memberDao.selectByMemberNo(memberNo);
    }

    @Override
    public Member getMemberByOpenId(String openId) {
        return memberDao.selectByOpenId(openId);
    }

    @Override
    public Result addMember(Member member) {
        // 验证手机号是否已存在
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", member.getPhone());
        Member existMember = memberDao.selectOne(queryWrapper);
        if (existMember != null) {
            return Result.error("手机号已被注册");
        }

        // 设置默认值
        if (member.getMemberNo() == null || member.getMemberNo().isEmpty()) {
            member.setMemberNo(generateMemberNo());
        }
        if (member.getBalance() == null) {
            member.setBalance(new BigDecimal("0"));
        }
        if (member.getPoints() == null) {
            member.setPoints(0);
        }
        if (member.getMemberLevel() == null) {
            member.setMemberLevel(1);
        }
        if (member.getStatus() == null) {
            member.setStatus(1);
        }
        if (member.getCreateTime() == null) {
            member.setCreateTime(new java.util.Date());
        }
        if (member.getUpdateTime() == null) {
            member.setUpdateTime(new java.util.Date());
        }

        // 加密密码
        if (member.getPassword() != null && !member.getPassword().isEmpty()) {
            member.setPassword(DigestUtils.md5DigestAsHex(member.getPassword().getBytes()));
        }

        int result = memberDao.insert(member);
        if (result > 0) {
            return Result.success("添加会员成功");
        } else {
            return Result.error("添加会员失败");
        }
    }

    @Override
    public Result updateMember(Member member) {
        // 打印接收到的数据，便于调试
        System.out.println("接收到的会员信息: " + member.toString());
        System.out.println("邮箱: " + member.getEmail());
        System.out.println("真实姓名: " + member.getRealName());
        
        // 查询原会员信息
        Member originalMember = memberDao.selectById(member.getId());
        if (originalMember == null) {
            return Result.error("会员不存在");
        }

        // 更新字段
        if (member.getNickname() != null) {
            originalMember.setNickname(member.getNickname());
        }
        if (member.getRealName() != null) {
            originalMember.setRealName(member.getRealName());
        }
        if (member.getAvatar() != null) {
            originalMember.setAvatar(member.getAvatar());
        }
        if (member.getGender() != null) {
            originalMember.setGender(member.getGender());
        }
        if (member.getBirthday() != null) {
            originalMember.setBirthday(member.getBirthday());
        }
        if (member.getAddress() != null) {
            originalMember.setAddress(member.getAddress());
        }
        if (member.getEmail() != null) {
            originalMember.setEmail(member.getEmail());
        }
        if (member.getMemberLevel() != null) {
            originalMember.setMemberLevel(member.getMemberLevel());
        }
        if (member.getCardType() != null) {
            originalMember.setCardType(member.getCardType());
        }
        if (member.getBalance() != null) {
            originalMember.setBalance(member.getBalance());
        }
        if (member.getStatus() != null) {
            originalMember.setStatus(member.getStatus());
        }
        if (member.getRemark() != null) {
            originalMember.setRemark(member.getRemark());
        }
        if (member.getOpenId() != null) {
            originalMember.setOpenId(member.getOpenId());
        }

        originalMember.setUpdateTime(new java.util.Date());

        int result = memberDao.updateById(originalMember);
        if (result > 0) {
            return Result.success("更新会员信息成功");
        } else {
            return Result.error("更新会员信息失败");
        }
    }

    @Override
    public Result updatePassword(String oldPassword, String newPassword) {
        // TODO: 从当前会话获取会员信息
        // 这里简化处理
        return Result.error("功能未实现");
    }

    @Override
    public Result resetPassword(String phone, String newPassword, String code) {
        // 验证手机号
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        Member member = memberDao.selectOne(queryWrapper);
        if (member == null) {
            return Result.error("用户不存在");
        }

        // TODO: 验证验证码
        // 这里简化处理，跳过验证码验证

        // 更新密码
        member.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        member.setUpdateTime(new java.util.Date());
        int result = memberDao.updateById(member);
        if (result > 0) {
            return Result.success("密码重置成功");
        } else {
            return Result.error("密码重置失败");
        }
    }

    @Override
    public Result deleteMember(Long id) {
        int result = memberDao.deleteById(id);
        if (result > 0) {
            return Result.success("删除会员成功");
        } else {
            return Result.error("删除会员失败");
        }
    }

    @Override
    public Result batchDeleteMember(List<Long> ids) {
        int result = memberDao.deleteBatchIds(ids);
        if (result > 0) {
            return Result.success("批量删除会员成功");
        } else {
            return Result.error("批量删除会员失败");
        }
    }

    @Override
    public Result freezeMember(Long id, Integer status) {
        Member member = memberDao.selectById(id);
        if (member == null) {
            return Result.error("会员不存在");
        }

        member.setStatus(status);
        member.setUpdateTime(new java.util.Date());
        int result = memberDao.updateById(member);
        if (result > 0) {
            return Result.success(status == 0 ? "冻结会员成功" : "解冻会员成功");
        } else {
            return Result.error("操作失败");
        }
    }

    @Override
    public Result getMemberList(String name, String phone, String memberNo, Long levelId, Integer status, Integer page, Integer size) {
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        
        if (StringUtils.hasText(name)) {
            queryWrapper.like("real_name", name);
        }
        if (StringUtils.hasText(phone)) {
            queryWrapper.like("phone", phone);
        }
        if (StringUtils.hasText(memberNo)) {
            queryWrapper.like("member_no", memberNo);
        }
        if (levelId != null) {
            queryWrapper.eq("member_level", levelId);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        
        queryWrapper.orderByDesc("create_time");
        
        Page<Member> pageParam = new Page<>(page, size);
        Page<Member> resultPage = memberDao.selectPage(pageParam, queryWrapper);
        
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("total", resultPage.getTotal());
        data.put("records", resultPage.getRecords());
        
        return Result.success("查询会员列表成功", data);
    }

    @Override
    public Result recharge(Long memberId, BigDecimal amount) {
        try {
            Member member = memberDao.selectById(memberId);
            if (member == null) {
                return Result.error("会员不存在");
            }
            
            // 更新余额
            BigDecimal newBalance = member.getBalance().add(amount);
            member.setBalance(newBalance);
            member.setUpdateTime(new java.util.Date());
            
            memberDao.updateById(member);
            
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("balance", newBalance);
            
            return Result.success("充值成功", data);
        } catch (Exception e) {
            return Result.error("充值失败：" + e.getMessage());
        }
    }

    @Override
    public Result consume(Long memberId, BigDecimal amount, Integer points) {
        try {
            Member member = memberDao.selectById(memberId);
            if (member == null) {
                return Result.error("会员不存在");
            }

            // 检查余额是否足够
            if (member.getBalance().compareTo(amount) < 0) {
                return Result.error("余额不足");
            }

            // 更新余额和积分
            BigDecimal newBalance = member.getBalance().subtract(amount);
            member.setBalance(newBalance);
            member.setPoints(member.getPoints() + points);
            member.setUpdateTime(new java.util.Date());
            
            memberDao.updateById(member);
            
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("balance", newBalance);
            data.put("points", member.getPoints());
            
            return Result.success("消费成功", data);
        } catch (Exception e) {
            return Result.error("消费失败：" + e.getMessage());
        }
    }

    @Override
    public List<Member> getMembersByTag(String tag) {
        QueryWrapper<Member> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("remark", tag);
        return memberDao.selectList(queryWrapper);
    }

    @Override
    public Result upgradeMemberLevel(Long memberId, Integer newLevel) {
        try {
            Member member = memberDao.selectById(memberId);
            if (member == null) {
                return Result.error("会员不存在");
            }
            
            // 更新会员等级
            member.setMemberLevel(newLevel);
            member.setUpdateTime(new java.util.Date());
            
            memberDao.updateById(member);
            
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("level", newLevel);
            
            return Result.success("升级成功", data);
        } catch (Exception e) {
            return Result.error("升级失败：" + e.getMessage());
        }
    }

    @Override
    public Result uploadAvatar(MultipartFile file) {
        try {
            // 获取当前登录会员信息
            Member member = getCurrentMember();
            if (member == null) {
                return Result.error("请先登录");
            }

            // 检查文件是否为空
            if (file.isEmpty()) {
                return Result.error("上传文件不能为空");
            }

            // 获取文件名和扩展名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = StringUtils.getFilenameExtension(originalFilename);

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + "." + fileExtension;

            // 保存文件到本地（实际项目中应该保存到云存储）
            String avatarDir = uploadPath + "avatar/";
            File dir = new File(avatarDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File dest = new File(avatarDir + fileName);
            file.transferTo(dest);

            // 更新会员头像路径
            String avatarUrl = "/upload/avatar/" + fileName;
            member.setAvatar(avatarUrl);
            member.setUpdateTime(new Date());
            memberDao.updateById(member);

            // 返回头像URL
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("avatar", avatarUrl);
            return Result.success("上传成功", data);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }

    /**
     * 生成会员卡号
     * @return 会员卡号
     */
    private String generateMemberNo() {
        // 格式：MB + 年月日 + 4位随机数
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyyMMdd");
        String dateStr = sdf.format(new java.util.Date());
        String randomStr = String.format("%04d", (int)(Math.random() * 10000));
        return "MB" + dateStr + randomStr;
    }
}