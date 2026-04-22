package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.common.BusinessException;
import com.barbershop.common.Result;
import com.barbershop.common.UserContext;
import com.barbershop.dao.AdminUserDao;
import com.barbershop.entity.AdminUser;
import com.barbershop.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 管理员用户服务实现类
 * 实现管理员用户相关的业务逻辑
 */
@Service
public class AdminUserServiceImpl extends ServiceImpl<AdminUserDao, AdminUser> implements AdminUserService {

    @Autowired
    private AdminUserDao adminUserDao;

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果，包含token和用户信息
     */
    @Override
    public Result login(String username, String password) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            return Result.badRequest("用户名和密码不能为空");
        }

        // 根据用户名查询用户
        AdminUser user = adminUserDao.selectByUsername(username);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        // 验证密码
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!md5Password.equals(user.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            return Result.error("用户已被禁用");
        }

        // 更新最后登录时间
        user.setLastLoginTime(new Date());
        adminUserDao.updateById(user);

        // 生成token（这里简化处理，实际项目中应该使用JWT等方式生成）
        String token = "admin_token_" + user.getId();

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("token", token);
        resultMap.put("user", user);

        return Result.success(resultMap);
    }

    /**
     * 获取当前登录用户信息
     * @return 当前用户信息
     */
    @Override
    public AdminUser getCurrentUser() {
        // 从请求上下文中获取当前用户信息
        // 这里使用ThreadLocal存储用户信息，在拦截器中设置
        AdminUser currentUser = UserContext.getCurrentUser();
        if (currentUser != null) {
            return currentUser;
        }
        
        // 如果没有获取到用户信息，返回null
        return null;
    }

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    @Override
    public AdminUser getUserByUsername(String username) {
        return adminUserDao.selectByUsername(username);
    }

    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户信息
     */
    @Override
    public AdminUser getUserByPhone(String phone) {
        return adminUserDao.selectByPhone(phone);
    }

    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户信息
     */
    @Override
    public AdminUser getUserByEmail(String email) {
        return adminUserDao.selectByEmail(email);
    }

    @Override
    public AdminUser getById(Serializable id) {
        // 调用父类的方法获取用户基本信息
        AdminUser user = super.getById(id);
        if (user != null) {
            // 查询用户角色ID
            Map<String, Object> params = new HashMap<>();
            params.put("user_id", id);
            List<Map<String, Object>> roleMaps = adminUserDao.selectUserRoles(params);
            
            // 初始化角色信息为默认值
            user.setRoleId(null);
            user.setRoleName(null);
            
            if (roleMaps != null && !roleMaps.isEmpty() && roleMaps.get(0) != null) {
                // 安全地设置角色ID和角色名称
                Object roleIdObj = roleMaps.get(0).get("role_id");
                Object roleNameObj = roleMaps.get(0).get("role_name");
                
                if (roleIdObj != null) {
                    try {
                        user.setRoleId(Long.valueOf(roleIdObj.toString()));
                    } catch (NumberFormatException e) {
                        // 处理类型转换异常
                    }
                }
                
                if (roleNameObj != null) {
                    user.setRoleName(roleNameObj.toString());
                }
            }
        }
        return user;
    }

    /**
     * 新增用户
     * @param adminUser 用户信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addUser(AdminUser adminUser) {
        // 验证用户名是否已存在
        if (adminUserDao.selectByUsername(adminUser.getUsername()) != null) {
            return Result.badRequest("用户名已存在");
        }

        // 验证手机号是否已存在
        if (adminUserDao.selectByPhone(adminUser.getPhone()) != null) {
            return Result.badRequest("手机号已存在");
        }

        // 验证邮箱是否已存在
        if (adminUserDao.selectByEmail(adminUser.getEmail()) != null) {
            return Result.badRequest("邮箱已存在");
        }

        // 加密密码
        String md5Password = DigestUtils.md5DigestAsHex(adminUser.getPassword().getBytes());
        adminUser.setPassword(md5Password);

        // 设置创建时间和更新时间
        Date now = new Date();
        adminUser.setCreateTime(now);
        adminUser.setUpdateTime(now);

        // 保存用户信息
        int result = adminUserDao.insert(adminUser);
        if (result > 0) {
            // 如果设置了角色ID，添加用户角色关联
            if (adminUser.getRoleId() != null) {
                adminUserDao.insertUserRole(adminUser.getId(), adminUser.getRoleId());
            }
            return Result.success("用户创建成功");
        } else {
            return Result.error("用户创建失败");
        }
    }

    /**
     * 更新用户信息
     * @param adminUser 用户信息
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result updateUser(AdminUser adminUser) {
        // 验证用户是否存在
        AdminUser existingUser = adminUserDao.selectById(adminUser.getId());
        if (existingUser == null) {
            return Result.error("用户不存在");
        }

        // 验证用户名是否已被其他用户使用
        if (!existingUser.getUsername().equals(adminUser.getUsername())) {
            if (adminUserDao.selectByUsername(adminUser.getUsername()) != null) {
                return Result.badRequest("用户名已存在");
            }
        }

        // 验证手机号是否已被其他用户使用
        if (!existingUser.getPhone().equals(adminUser.getPhone())) {
            if (adminUserDao.selectByPhone(adminUser.getPhone()) != null) {
                return Result.badRequest("手机号已存在");
            }
        }

        // 验证邮箱是否已被其他用户使用
        if (!existingUser.getEmail().equals(adminUser.getEmail())) {
            if (adminUserDao.selectByEmail(adminUser.getEmail()) != null) {
                return Result.badRequest("邮箱已存在");
            }
        }

        // 设置更新时间
        adminUser.setUpdateTime(new Date());

        // 更新用户信息
        int result = adminUserDao.updateById(adminUser);
        if (result > 0) {
            // 先删除旧的用户角色关联
            adminUserDao.deleteUserRoleByUserId(adminUser.getId());
            
            // 如果设置了新的角色ID，添加用户角色关联
            if (adminUser.getRoleId() != null) {
                adminUserDao.insertUserRole(adminUser.getId(), adminUser.getRoleId());
            }
            return Result.success("用户更新成功");
        } else {
            return Result.error("用户更新失败");
        }
    }

    /**
     * 更新用户密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    @Override
    public Result updatePassword(String oldPassword, String newPassword) {
        // 获取当前用户
        AdminUser currentUser = getCurrentUser();
        if (currentUser == null) {
            return Result.error("用户未登录");
        }

        // 验证旧密码
        String md5OldPassword = DigestUtils.md5DigestAsHex(oldPassword.getBytes());
        if (!md5OldPassword.equals(currentUser.getPassword())) {
            return Result.badRequest("旧密码错误");
        }

        // 加密新密码
        String md5NewPassword = DigestUtils.md5DigestAsHex(newPassword.getBytes());
        currentUser.setPassword(md5NewPassword);
        currentUser.setUpdateTime(new Date());

        // 更新密码
        int result = adminUserDao.updateById(currentUser);
        if (result > 0) {
            return Result.success("密码更新成功");
        } else {
            return Result.error("密码更新失败");
        }
    }
    
    @Override
    public Result uploadAvatar(MultipartFile file) {
        // 验证文件
        if (file == null || file.isEmpty()) {
            return Result.badRequest("请选择要上传的头像文件");
        }
        
        // 验证文件大小（限制为2MB）
        if (file.getSize() > 2 * 1024 * 1024) {
            return Result.badRequest("头像文件大小不能超过2MB");
        }
        
        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.badRequest("只支持图片格式的头像");
        }
        
        // 获取当前用户
        AdminUser user = getCurrentUser();
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        try {
            // 创建上传目录
            String uploadDir = "d:/uploads/admin/avatar/";
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }
            
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;
            
            // 保存文件
            File dest = new File(uploadDir + filename);
            file.transferTo(dest);
            
            // 构建头像URL
            String avatarUrl = "/uploads/admin/avatar/" + filename;
            
            // 更新用户头像
            user.setAvatar(avatarUrl);
            user.setUpdateTime(new Date());
            adminUserDao.updateById(user);
            
            // 返回结果
            Map<String, String> result = new HashMap<>();
            result.put("avatar", avatarUrl);
            return Result.success(result);
            
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("头像上传失败，请重试");
        }
    }

    /**
     * 删除用户
     * @param id 用户ID
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result deleteUser(Long id) {
        // 防止删除超级管理员
        if (id == 1L) {
            return Result.error("超级管理员不能删除");
        }

        try {
            // 先删除用户相关的关联记录，避免外键约束错误
            adminUserDao.deleteUserRoleByUserId(id);
            adminUserDao.deleteEmployeeServiceByEmployeeId(id);
            adminUserDao.deleteScheduleByEmployeeId(id);
            adminUserDao.deleteAppointmentByEmployeeId(id);
            adminUserDao.deleteOrderByEmployeeId(id);

            // 最后删除用户记录
            int result = adminUserDao.deleteById(id);
            if (result > 0) {
                return Result.success("用户删除成功");
            } else {
                return Result.error("用户删除失败");
            }
        } catch (Exception e) {
            // 如果删除过程中出现异常，事务会回滚
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result batchDeleteUser(List<Long> ids) {
        // 检查是否包含超级管理员
        if (ids.contains(1L)) {
            return Result.error("超级管理员不能删除");
        }

        try {
            // 批量删除用户相关的关联记录，避免外键约束错误
            for (Long id : ids) {
                adminUserDao.deleteUserRoleByUserId(id);
                adminUserDao.deleteEmployeeServiceByEmployeeId(id);
                adminUserDao.deleteScheduleByEmployeeId(id);
                adminUserDao.deleteAppointmentByEmployeeId(id);
                adminUserDao.deleteOrderByEmployeeId(id);
            }

            // 最后批量删除用户记录
            int result = adminUserDao.deleteBatchIds(ids);
            if (result > 0) {
                return Result.success("批量删除成功");
            } else {
                return Result.error("批量删除失败");
            }
        } catch (Exception e) {
            // 如果删除过程中出现异常，事务会回滚
            return Result.error("批量删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户列表
     * @param username 用户名（可选）
     * @param phone 手机号（可选）
     * @param status 状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 用户列表和分页信息
     */
    @Override
    public Result getUserList(String username, String phone, Integer status, Integer page, Integer size) {
        // 创建查询条件
        QueryWrapper<AdminUser> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(username)) {
            queryWrapper.like("username", username);
        }
        if (StringUtils.hasText(phone)) {
            queryWrapper.like("phone", phone);
        }
        if (status != null) {
            queryWrapper.eq("status", status);
        }
        queryWrapper.orderByDesc("create_time");

        // 创建分页对象
        Page<AdminUser> pageInfo = new Page<>(page, size);

        // 执行分页查询
        Page<AdminUser> userPage = adminUserDao.selectPage(pageInfo, queryWrapper);
        
        // 为每个用户查询角色信息
        List<AdminUser> users = userPage.getRecords();
        for (AdminUser user : users) {
            // 查询用户角色ID
            Map<String, Object> params = new HashMap<>();
            params.put("user_id", user.getId());
            List<Map<String, Object>> roleMaps = adminUserDao.selectUserRoles(params);
            
            // 初始化角色信息为默认值
            user.setRoleId(null);
            user.setRoleName(null);
            
            if (roleMaps != null && !roleMaps.isEmpty() && roleMaps.get(0) != null) {
                // 安全地设置角色ID和角色名称
                Object roleIdObj = roleMaps.get(0).get("role_id");
                Object roleNameObj = roleMaps.get(0).get("role_name");
                
                if (roleIdObj != null) {
                    try {
                        user.setRoleId(Long.valueOf(roleIdObj.toString()));
                    } catch (NumberFormatException e) {
                        // 处理类型转换异常
                    }
                }
                
                if (roleNameObj != null) {
                    user.setRoleName(roleNameObj.toString());
                }
            }
        }

        // 构造返回结果
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("total", userPage.getTotal());
        resultMap.put("list", users);

        return Result.success(resultMap);
    }
}