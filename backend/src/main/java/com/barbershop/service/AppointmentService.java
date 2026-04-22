package com.barbershop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.barbershop.entity.Appointment;
import com.barbershop.vo.AppointmentVO;
import com.barbershop.common.Result;

import java.util.List;

/**
 * 预约服务接口
 * 定义预约相关的业务逻辑方法
 */
public interface AppointmentService extends IService<Appointment> {

    /**
     * 获取所有预约
     * @return 预约列表
     */
    List<Appointment> getAllAppointments();

    /**
     * 获取所有预约（包含会员和员工信息）
     * @return 预约列表
     */
    List<AppointmentVO> getAllAppointmentsWithMemberAndEmployee();

    /**
     * 根据会员ID获取预约
     * @param memberId 会员ID
     * @return 预约列表
     */
    List<Appointment> getAppointmentsByMemberId(Long memberId);
    
    /**
     * 根据会员ID获取预约列表（包含会员和员工信息）
     * @param memberId 会员ID
     * @return 预约列表
     */
    List<AppointmentVO> getAppointmentsByMemberIdWithDetails(Long memberId);

    /**
     * 根据员工ID获取预约
     * @param employeeId 员工ID
     * @return 预约列表
     */
    List<Appointment> getAppointmentsByStaffId(Long employeeId);

    /**
     * 根据状态获取预约
     * @param status 状态：1-待确认，2-已确认，3-已完成，4-已取消
     * @return 预约列表
     */
    List<Appointment> getAppointmentsByStatus(Integer status);

    /**
     * 根据支付状态获取预约
     * @param paymentStatus 支付状态：0-未支付，1-已支付
     * @return 预约列表
     */
    List<Appointment> getAppointmentsByPaymentStatus(Integer paymentStatus);

    /**
     * 根据ID获取预约
     * @param id 预约ID
     * @return 预约信息
     */
    Appointment getAppointmentById(Long id);

    /**
     * 根据ID获取预约详情（包含会员和员工信息）
     * @param id 预约ID
     * @return 预约详情
     */
    AppointmentVO getAppointmentDetailWithMemberAndEmployee(Long id);

    /**
     * 新增预约
     * @param appointment 预约信息
     * @return 操作结果
     */
    Result addAppointment(Appointment appointment);

    /**
     * 更新预约
     * @param appointment 预约信息
     * @return 操作结果
     */
    Result updateAppointment(Appointment appointment);

    /**
     * 删除预约
     * @param id 预约ID
     * @return 操作结果
     */
    Result deleteAppointment(Long id);

    /**
     * 批量删除预约
     * @param ids 预约ID列表
     * @return 操作结果
     */
    Result batchDeleteAppointment(List<Long> ids);

    /**
     * 更新预约状态
     * @param id 预约ID
     * @param status 状态：1-待确认，2-已确认，3-已完成，4-已取消
     * @return 操作结果
     */
    Result updateAppointmentStatus(Long id, Integer status);

    /**
     * 更新预约支付状态
     * @param id 预约ID
     * @param paymentStatus 支付状态：0-未支付，1-已支付
     * @return 操作结果
     */
    Result updateAppointmentPaymentStatus(Long id, Integer paymentStatus);

    /**
     * 获取员工可用时间段
     * @param employeeId 员工ID
     * @param appointmentDate 预约日期
     * @return 可用时间段列表
     */
    List<String> getStaffAvailableTime(Long employeeId, String appointmentDate);
}