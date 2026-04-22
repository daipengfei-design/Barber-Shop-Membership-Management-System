package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.AdminUser;
import com.barbershop.service.AdminUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 管理员用户控制器
 * 处理管理员用户相关的HTTP请求
 */
@RestController
@RequestMapping("/admin/user")
@CrossOrigin
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    /**
     * 管理员登录
     * @param loginRequest 登录请求参数
     * @return 登录结果
     */
    @PostMapping("/login")
    public Result login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        return adminUserService.login(username, password);
    }

    /**
     * 获取当前登录用户信息
     * @return 用户信息
     */
    @GetMapping("/current")
    public Result getCurrentUser() {
        AdminUser user = adminUserService.getCurrentUser();
        return Result.success(user);
    }

    /**
     * 新增管理员用户
     * @param adminUser 用户信息
     * @return 操作结果
     */
    @PostMapping
    public Result addAdminUser(@RequestBody AdminUser adminUser) {
        return adminUserService.addUser(adminUser);
    }

    /**
     * 更新管理员用户
     * @param adminUser 用户信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateAdminUser(@RequestBody AdminUser adminUser) {
        return adminUserService.updateUser(adminUser);
    }

    /**
     * 删除管理员用户
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result deleteAdminUser(@PathVariable Long id) {
        return adminUserService.deleteUser(id);
    }

    /**
     * 根据ID获取管理员用户
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public Result getAdminUserById(@PathVariable Long id) {
        AdminUser user = adminUserService.getById(id);
        return Result.success(user);
    }

    /**
     * 获取管理员用户列表
     * @param username 用户名（可选）
     * @param phone 手机号（可选）
     * @param status 状态（可选）
     * @param page 页码
     * @param size 每页大小
     * @return 用户列表
     */
    @GetMapping("/list")
    public Result getAdminUserList(@RequestParam(required = false) String username,
                                  @RequestParam(required = false) String phone,
                                  @RequestParam(required = false) Integer status,
                                  @RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size) {
        return adminUserService.getUserList(username, phone, status, page, size);
    }

    /**
     * 更新管理员密码
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestParam String oldPassword, @RequestParam String newPassword) {
        return adminUserService.updatePassword(oldPassword, newPassword);
    }
    
    /**
     * 上传管理员头像
     * @param file 头像文件
     * @return 上传结果，包含头像URL
     */
    @PostMapping("/upload/avatar")
    public Result uploadAvatar(@RequestParam("file") MultipartFile file) {
        return adminUserService.uploadAvatar(file);
    }
}