package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 管理员用户DAO接口
 * 用于对管理员用户表进行数据库操作
 */
@Mapper
public interface AdminUserDao extends BaseMapper<AdminUser> {

    /**
     * 根据用户名查询用户信息
     * @param username 用户名
     * @return 管理员用户信息
     */
    AdminUser selectByUsername(String username);

    /**
     * 根据手机号查询用户信息
     * @param phone 手机号
     * @return 管理员用户信息
     */
    AdminUser selectByPhone(String phone);

    /**
     * 根据邮箱查询用户信息
     * @param email 邮箱
     * @return 管理员用户信息
     */
    AdminUser selectByEmail(String email);

    /**
     * 更新用户最后登录时间
     * @param id 用户ID
     * @param lastLoginTime 最后登录时间
     * @return 更新结果
     */
    int updateLastLoginTime(Long id, java.util.Date lastLoginTime);

    /**
     * 删除用户角色关联记录
     * @param userId 用户ID
     * @return 删除结果
     */
    int deleteUserRoleByUserId(@Param("userId") Long userId);

    /**
     * 删除员工服务关联记录
     * @param employeeId 员工ID
     * @return 删除结果
     */
    int deleteEmployeeServiceByEmployeeId(@Param("employeeId") Long employeeId);

    /**
     * 删除排班记录
     * @param employeeId 员工ID
     * @return 删除结果
     */
    int deleteScheduleByEmployeeId(@Param("employeeId") Long employeeId);
    
    /**
     * 查询用户角色信息
     * @param params 查询参数，包含userId
     * @return 用户角色信息列表
     */
    List<Map<String, Object>> selectUserRoles(Map<String, Object> params);
    
    /**
     * 插入用户角色关联
     * @param userId 用户ID
     * @param roleId 角色ID
     * @return 插入结果
     */
    int insertUserRole(@Param("userId") Long userId, @Param("roleId") Long roleId);

    /**
     * 删除预约记录
     * @param employeeId 员工ID
     * @return 删除结果
     */
    int deleteAppointmentByEmployeeId(@Param("employeeId") Long employeeId);

    /**
     * 删除订单记录
     * @param employeeId 员工ID
     * @return 删除结果
     */
    int deleteOrderByEmployeeId(@Param("employeeId") Long employeeId);
}