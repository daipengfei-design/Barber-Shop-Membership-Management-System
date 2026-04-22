package com.barbershop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.barbershop.entity.Staff;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 员工服务接口
 */
public interface StaffService {
    
    /**
     * 获取可预约的员工列表（从sys_user表获取）
     * @return 员工列表
     */
    List<Map<String, Object>> getAvailableStaffFromSysUser();
    
    /**
     * 分页查询员工列表
     * @param name 姓名
     * @param employeeId 员工工号
     * @param position 职位
     * @param status 状态
     * @param page 分页参数
     * @return 员工列表
     */
    IPage<Staff> getStaffList(String name, String employeeId, String position, Integer status, Page<Staff> page);
    
    /**
     * 根据ID获取员工详情
     * @param id 员工ID
     * @return 员工信息
     */
    Optional<Staff> getStaffById(Long id);
    
    /**
     * 根据员工工号获取员工详情
     * @param employeeId 员工工号
     * @return 员工信息
     */
    Optional<Staff> getStaffByEmployeeId(String employeeId);
    
    /**
     * 添加员工
     * @param staff 员工信息
     * @return 添加后的员工信息
     */
    Staff addStaff(Staff staff);
    
    /**
     * 更新员工信息
     * @param id 员工ID
     * @param staff 员工信息
     * @return 更新后的员工信息
     */
    Staff updateStaff(Long id, Staff staff);
    
    /**
     * 删除员工
     * @param id 员工ID
     */
    void deleteStaff(Long id);
    
    /**
     * 检查员工工号是否存在
     * @param employeeId 员工工号
     * @return 是否存在
     */
    boolean existsByEmployeeId(String employeeId);
    
    /**
     * 检查手机号是否存在
     * @param phone 手机号
     * @return 是否存在
     */
    boolean existsByPhone(String phone);
}