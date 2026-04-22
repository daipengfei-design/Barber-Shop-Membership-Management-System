package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.barbershop.entity.Staff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 员工DAO接口
 * 用于对员工表进行数据库操作
 */
@Mapper
public interface StaffDao extends BaseMapper<Staff> {

    /**
     * 根据员工工号查询员工信息
     * @param employeeId 员工工号
     * @return 员工信息
     */
    Staff selectByEmployeeId(String employeeId);

    /**
     * 根据手机号查询员工信息
     * @param phone 手机号
     * @return 员工信息
     */
    Staff selectByPhone(String phone);

    /**
     * 多条件分页查询员工
     * @param page 分页参数
     * @param name 姓名
     * @param employeeId 员工工号
     * @param position 职位
     * @param status 状态
     * @return 员工列表
     */
    IPage<Staff> selectByMultipleConditions(
            Page<Staff> page,
            @Param("name") String name,
            @Param("employeeId") String employeeId,
            @Param("position") String position,
            @Param("status") Integer status);

    /**
     * 根据职位查询员工列表
     * @param position 职位
     * @return 员工列表
     */
    List<Staff> selectByPosition(String position);

    /**
     * 根据状态查询员工列表
     * @param status 状态
     * @return 员工列表
     */
    List<Staff> selectByStatus(Integer status);
}