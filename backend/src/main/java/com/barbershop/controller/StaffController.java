package com.barbershop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.barbershop.common.Result;
import com.barbershop.entity.Staff;
import com.barbershop.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 员工管理控制器
 */
@RestController
@RequestMapping("/staff")
@CrossOrigin
public class StaffController {
    
    @Autowired
    private StaffService staffService;
    
    /**
     * 获取可预约的员工列表（从sys_user表获取）
     * @return 员工列表
     */
    @GetMapping("/available")
    public Result getAvailableStaff() {
        try {
            // 这里应该从sys_user表获取员工作为可预约的员工
            // 暂时返回一个模拟数据，实际应该查询sys_user表
            List<Map<String, Object>> staffList = staffService.getAvailableStaffFromSysUser();
            return Result.success(staffList);
        } catch (Exception e) {
            return Result.error("获取可预约员工列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 分页查询员工列表
     * @param name 姓名
     * @param employeeId 员工工号
     * @param position 职位
     * @param status 状态
     * @param page 页码
     * @param size 每页大小
     * @return 员工列表
     */
    @GetMapping
    public Result getStaffList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            Page<Staff> pageParam = new Page<>(page, size);
            IPage<Staff> staffPage = staffService.getStaffList(name, employeeId, position, status, pageParam);
            
            Map<String, Object> data = new HashMap<>();
            data.put("records", staffPage.getRecords());
            data.put("total", staffPage.getTotal());
            data.put("totalPages", staffPage.getPages());
            data.put("current", staffPage.getCurrent());
            data.put("size", staffPage.getSize());
            
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("获取员工列表失败：" + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取员工详情
     * @param id 员工ID
     * @return 员工详情
     */
    @GetMapping("/{id}")
    public Result getStaffById(@PathVariable Long id) {
        try {
            Optional<Staff> staff = staffService.getStaffById(id);
            if (staff.isPresent()) {
                return Result.success(staff.get());
            } else {
                return Result.error("员工不存在");
            }
        } catch (Exception e) {
            return Result.error("获取员工详情失败：" + e.getMessage());
        }
    }
    
    /**
     * 添加员工
     * @param staff 员工信息
     * @return 添加结果
     */
    @PostMapping
    public Result addStaff(@Valid @RequestBody Staff staff) {
        try {
            Staff savedStaff = staffService.addStaff(staff);
            return Result.success(savedStaff);
        } catch (Exception e) {
            return Result.error("添加员工失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新员工信息
     * @param id 员工ID
     * @param staff 员工信息
     * @return 更新结果
     */
    @PutMapping("/{id}")
    public Result updateStaff(@PathVariable Long id, @Valid @RequestBody Staff staff) {
        try {
            Staff updatedStaff = staffService.updateStaff(id, staff);
            return Result.success(updatedStaff);
        } catch (Exception e) {
            return Result.error("更新员工信息失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除员工
     * @param id 员工ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public Result deleteStaff(@PathVariable Long id) {
        try {
            staffService.deleteStaff(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除员工失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查员工工号是否存在
     * @param employeeId 员工工号
     * @return 检查结果
     */
    @GetMapping("/check/employeeId")
    public Result checkEmployeeIdExists(@RequestParam String employeeId) {
        try {
            boolean exists = staffService.existsByEmployeeId(employeeId);
            return Result.success(exists);
        } catch (Exception e) {
            return Result.error("检查员工工号失败：" + e.getMessage());
        }
    }
    
    /**
     * 检查手机号是否存在
     * @param phone 手机号
     * @return 检查结果
     */
    @GetMapping("/check/phone")
    public Result checkPhoneExists(@RequestParam String phone) {
        try {
            boolean exists = staffService.existsByPhone(phone);
            return Result.success(exists);
        } catch (Exception e) {
            return Result.error("检查手机号失败：" + e.getMessage());
        }
    }
}