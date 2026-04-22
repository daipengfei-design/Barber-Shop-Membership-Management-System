package com.barbershop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.barbershop.common.Result;
import com.barbershop.dao.AppointmentDao;
import com.barbershop.entity.Appointment;
import com.barbershop.service.AppointmentService;
import com.barbershop.vo.AppointmentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 预约服务实现类
 * 实现预约相关的业务逻辑
 */
@Service
public class AppointmentServiceImpl extends ServiceImpl<AppointmentDao, Appointment> implements AppointmentService {

    @Autowired
    private AppointmentDao appointmentDao;

    /**
     * 获取所有预约
     * @return 预约列表
     */
    @Override
    public List<Appointment> getAllAppointments() {
        QueryWrapper<Appointment> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("appointment_time");
        return appointmentDao.selectList(queryWrapper);
    }

    /**
     * 根据会员ID获取预约
     * @param memberId 会员ID
     * @return 预约列表
     */
    @Override
    public List<Appointment> getAppointmentsByMemberId(Long memberId) {
        return appointmentDao.selectByMemberId(memberId);
    }
    
    /**
     * 根据会员ID获取预约列表（包含会员和员工信息）
     * @param memberId 会员ID
     * @return 预约列表
     */
    @Override
    public List<AppointmentVO> getAppointmentsByMemberIdWithDetails(Long memberId) {
        return appointmentDao.selectAppointmentsByMemberIdWithDetails(memberId);
    }

    /**
     * 根据员工ID获取预约
     * @param employeeId 员工ID
     * @return 预约列表
     */
    @Override
    public List<Appointment> getAppointmentsByStaffId(Long employeeId) {
        return appointmentDao.selectByStaffId(employeeId);
    }

    /**
     * 根据状态获取预约
     * @param status 状态：1-待确认，2-已确认，3-已完成，4-已取消
     * @return 预约列表
     */
    @Override
    public List<Appointment> getAppointmentsByStatus(Integer status) {
        QueryWrapper<Appointment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status", status);
        queryWrapper.orderByDesc("appointment_time");
        return appointmentDao.selectList(queryWrapper);
    }

    /**
     * 根据支付状态获取预约
     * @param paymentStatus 支付状态：0-未支付，1-已支付
     * @return 预约列表
     */
    @Override
    public List<Appointment> getAppointmentsByPaymentStatus(Integer paymentStatus) {
        QueryWrapper<Appointment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("pay_status", paymentStatus);
        queryWrapper.orderByDesc("appointment_time");
        return appointmentDao.selectList(queryWrapper);
    }

    /**
     * 根据ID获取预约
     * @param id 预约ID
     * @return 预约信息
     */
    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentDao.selectById(id);
    }

    /**
     * 获取所有预约（包含会员和员工信息）
     * @return 预约列表
     */
    @Override
    public List<AppointmentVO> getAllAppointmentsWithMemberAndEmployee() {
        return appointmentDao.selectAllAppointmentsWithMemberAndEmployee();
    }

    /**
     * 根据ID获取预约详情（包含会员和员工信息）
     * @param id 预约ID
     * @return 预约详情
     */
    @Override
    public AppointmentVO getAppointmentDetailWithMemberAndEmployee(Long id) {
        return appointmentDao.selectAppointmentDetailWithMemberAndEmployee(id);
    }

    /**
     * 新增预约
     * @param appointment 预约信息
     * @return 操作结果
     */
    @Override
    public Result addAppointment(Appointment appointment) {
        // 验证参数
        if (appointment.getMemberId() == null) {
            return Result.badRequest("会员ID不能为空");
        }
        if (appointment.getEmployeeId() == null) {
            return Result.badRequest("服务人员ID不能为空");
        }
        if (appointment.getServiceId() == null) {
            return Result.badRequest("服务项目ID不能为空");
        }

        // 设置默认值
        if (appointment.getStatus() == null) {
            appointment.setStatus(1); // 默认待确认
        }

        // 设置创建时间和更新时间
        Date now = new Date();
        appointment.setCreateTime(now);
        appointment.setUpdateTime(now);

        // 保存预约信息
        int result = appointmentDao.insert(appointment);
        if (result > 0) {
            return Result.success("预约创建成功");
        } else {
            return Result.error("预约创建失败");
        }
    }

    /**
     * 更新预约
     * @param appointment 预约信息
     * @return 操作结果
     */
    @Override
    public Result updateAppointment(Appointment appointment) {
        // 验证预约是否存在
        Appointment existingAppointment = appointmentDao.selectById(appointment.getId());
        if (existingAppointment == null) {
            return Result.error("预约不存在");
        }

        // 设置更新时间
        appointment.setUpdateTime(new Date());

        // 更新预约信息
        int result = appointmentDao.updateById(appointment);
        if (result > 0) {
            return Result.success("预约更新成功");
        } else {
            return Result.error("预约更新失败");
        }
    }

    /**
     * 删除预约
     * @param id 预约ID
     * @return 操作结果
     */
    @Override
    public Result deleteAppointment(Long id) {
        int result = appointmentDao.deleteById(id);
        if (result > 0) {
            return Result.success("预约删除成功");
        } else {
            return Result.error("预约删除失败");
        }
    }

    /**
     * 批量删除预约
     * @param ids 预约ID列表
     * @return 操作结果
     */
    @Override
    public Result batchDeleteAppointment(List<Long> ids) {
        int result = appointmentDao.deleteBatchIds(ids);
        if (result > 0) {
            return Result.success("预约删除成功");
        } else {
            return Result.error("预约删除失败");
        }
    }

    /**
     * 更新预约状态
     * @param id 预约ID
     * @param status 状态：1-待确认，2-已确认，3-已完成，4-已取消
     * @return 操作结果
     */
    @Override
    public Result updateAppointmentStatus(Long id, Integer status) {
        Appointment appointment = new Appointment();
        appointment.setId(id);
        appointment.setStatus(status);
        appointment.setUpdateTime(new Date());

        int result = appointmentDao.updateById(appointment);
        if (result > 0) {
            return Result.success("预约状态更新成功");
        } else {
            return Result.error("预约状态更新失败");
        }
    }

    /**
     * 更新预约支付状态
     * @param id 预约ID
     * @param paymentStatus 支付状态：0-未支付，1-已支付
     * @return 操作结果
     */
    @Override
    public Result updateAppointmentPaymentStatus(Long id, Integer paymentStatus) {
        return Result.success("支付功能暂未实现");
    }

    /**
     * 获取员工可用时间段
     * @param employeeId 员工ID
     * @param appointmentDate 预约日期
     * @return 可用时间段列表
     */
    @Override
    public List<String> getStaffAvailableTime(Long employeeId, String appointmentDate) {
        // 获取该员工在指定日期的所有预约
        QueryWrapper<Appointment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("employee_id", employeeId);
        queryWrapper.like("appointment_time", appointmentDate);
        queryWrapper.in("status", 1, 2); // 待确认和已确认的预约
        List<Appointment> appointments = appointmentDao.selectList(queryWrapper);

        // 定义所有可能的时间段（这里简化处理，实际应该根据营业时间设置）
        List<String> allTimeSlots = Arrays.asList(
            "09:00", "09:30", "10:00", "10:30", "11:00", "11:30",
            "14:00", "14:30", "15:00", "15:30", "16:00", "16:30",
            "17:00", "17:30", "18:00", "18:30"
        );

        // 提取已占用的时间段
        List<String> occupiedTimeSlots = appointments.stream()
            .filter(appointment -> appointment.getAppointmentTime() != null) // 过滤掉预约时间为null的记录
            .map(appointment -> {
                // 从appointment_time中提取时间部分
                String timeStr = appointment.getAppointmentTime().toString();
                return timeStr.substring(11, 16); // 提取HH:MM部分
            })
            .collect(Collectors.toList());

        // 返回未被占用的时间段
        return allTimeSlots.stream()
            .filter(timeSlot -> !occupiedTimeSlots.contains(timeSlot))
            .collect(Collectors.toList());
    }

    /**
     * 生成预约编号
     * @return 预约编号
     */
    private String generateAppointmentNo() {
        // 生成规则：前缀+时间戳+随机数
        String prefix = "AP"; // Appointment的缩写
        String timestamp = String.valueOf(System.currentTimeMillis()).substring(5);
        String random = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        return prefix + timestamp + random;
    }
}