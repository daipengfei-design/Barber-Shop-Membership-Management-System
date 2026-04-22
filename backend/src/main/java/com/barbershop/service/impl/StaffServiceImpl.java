package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.barbershop.dao.StaffDao;
import com.barbershop.dao.SysUserDao;
import com.barbershop.entity.Staff;
import com.barbershop.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 员工服务实现类
 */
@Service
public class StaffServiceImpl implements StaffService {
    
    @Autowired
    private StaffDao staffDao;
    
    @Autowired
    private SysUserDao sysUserDao;
    
    @Override
    public List<Map<String, Object>> getAvailableStaffFromSysUser() {
        return sysUserDao.getAvailableUsers();
    }
    
    @Override
    public IPage<Staff> getStaffList(String name, String employeeId, String position, Integer status, Page<Staff> page) {
        return staffDao.selectByMultipleConditions(page, name, employeeId, position, status);
    }
    
    @Override
    public Optional<Staff> getStaffById(Long id) {
        Staff staff = staffDao.selectById(id);
        return Optional.ofNullable(staff);
    }
    
    @Override
    public Optional<Staff> getStaffByEmployeeId(String employeeId) {
        Staff staff = staffDao.selectByEmployeeId(employeeId);
        return Optional.ofNullable(staff);
    }
    
    @Override
    public Staff addStaff(Staff staff) {
        // 检查员工工号是否已存在
        if (existsByEmployeeId(staff.getEmployeeId())) {
            throw new RuntimeException("员工工号已存在");
        }
        
        // 检查手机号是否已存在
        if (existsByPhone(staff.getPhone())) {
            throw new RuntimeException("手机号已存在");
        }
        
        // 设置创建时间
        staff.setCreateTime(new Date());
        staff.setUpdateTime(new Date());
        
        staffDao.insert(staff);
        return staff;
    }
    
    @Override
    public Staff updateStaff(Long id, Staff staff) {
        Staff existingStaff = staffDao.selectById(id);
        if (existingStaff == null) {
            throw new RuntimeException("员工不存在");
        }
        
        // 如果员工工号有变化，检查新的工号是否已存在
        if (!existingStaff.getEmployeeId().equals(staff.getEmployeeId()) && 
            existsByEmployeeId(staff.getEmployeeId())) {
            throw new RuntimeException("员工工号已存在");
        }
        
        // 如果手机号有变化，检查新的手机号是否已存在
        if (!existingStaff.getPhone().equals(staff.getPhone()) && 
            existsByPhone(staff.getPhone())) {
            throw new RuntimeException("手机号已存在");
        }
        
        // 设置ID和更新时间
        staff.setId(id);
        staff.setUpdateTime(new Date());
        
        staffDao.updateById(staff);
        return staff;
    }
    
    @Override
    public void deleteStaff(Long id) {
        if (staffDao.selectById(id) == null) {
            throw new RuntimeException("员工不存在");
        }
        staffDao.deleteById(id);
    }
    
    @Override
    public boolean existsByEmployeeId(String employeeId) {
        if (!StringUtils.hasText(employeeId)) {
            return false;
        }
        QueryWrapper<Staff> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("employee_id", employeeId);
        return staffDao.selectCount(queryWrapper) > 0;
    }
    
    @Override
    public boolean existsByPhone(String phone) {
        if (!StringUtils.hasText(phone)) {
            return false;
        }
        QueryWrapper<Staff> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        return staffDao.selectCount(queryWrapper) > 0;
    }
}