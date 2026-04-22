package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.AdminUser;
import com.barbershop.common.Result;

import java.util.List;

/**
 * 管理员用户服务接口
 * 定义管理员用户相关的业务逻辑方法
 */
public interface AdminUserService extends IService<AdminUser> {

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录结果，包含token和用户信息
     */
    Result login(String username, String password);

    /**
     * 获取当前登录用户信息
     * @return 当前用户信息
     */
    AdminUser getCurrentUser();

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    AdminUser getUserByUsername(String username);

    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户信息
     */
    AdminUser getUserByPhone(String phone);

    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户信息
     */
    AdminUser getUserByEmail(String email);

    /**
     * 新增用户
     * @param adminUser 用户信息
     * @return 操作结果
     */
    Result addUser(AdminUser adminUser);

    /**
     * 更新用户信息
     * @param adminUser 用户信息
     * @return 操作结果
     */
    Result updateUser(AdminUser adminUser);

    /**
     * 更新用户密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    Result updatePassword(String oldPassword, String newPassword);
    
    /**
     * 上传用户头像
     * @param file 头像文件
     * @return 上传结果，包含头像URL
     */
    Result uploadAvatar(org.springframework.web.multipart.MultipartFile file);

    /**
     * 删除用户
     * @param id 用户ID
     * @return 操作结果
     */
    Result deleteUser(Long id);

    /**
     * 批量删除用户
     * @param ids 用户ID列表
     * @return 操作结果
     */
    Result batchDeleteUser(List<Long> ids);

    /**
     * 查询用户列表
     * @param username 用户名（可选）
     * @param phone 手机号（可选）
     * @param status 状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 用户列表和分页信息
     */
    Result getUserList(String username, String phone, Integer status, Integer page, Integer size);
}