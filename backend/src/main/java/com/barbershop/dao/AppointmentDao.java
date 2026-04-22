package com.barbershop.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.barbershop.entity.Appointment;
import com.barbershop.vo.AppointmentVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 预约DAO接口
 * 用于对预约表进行数据库操作
 */
@Mapper
public interface AppointmentDao extends BaseMapper<Appointment> {

    /**
     * 根据会员ID查询预约列表
     * @param memberId 会员ID
     * @return 预约列表
     */
    List<Appointment> selectByMemberId(Long memberId);

    /**
     * 根据员工ID查询预约列表
     * @param employeeId 员工ID
     * @return 预约列表
     */
    List<Appointment> selectByStaffId(Long employeeId);

    /**
     * 更新预约状态
     * @param id 预约ID
     * @param status 预约状态
     * @return 更新结果
     */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 查询所有预约列表（包含会员和员工信息）
     * @return 预约列表
     */
    List<AppointmentVO> selectAllAppointmentsWithMemberAndEmployee();
    
    /**
     * 根据ID查询预约详情（包含会员和员工信息）
     * @param id 预约ID
     * @return 预约详情
     */
    AppointmentVO selectAppointmentDetailWithMemberAndEmployee(@Param("id") Long id);
    
    /**
     * 根据会员ID查询预约列表（包含会员和员工信息）
     * @param memberId 会员ID
     * @return 预约列表
     */
    List<AppointmentVO> selectAppointmentsByMemberIdWithDetails(@Param("memberId") Long memberId);
}