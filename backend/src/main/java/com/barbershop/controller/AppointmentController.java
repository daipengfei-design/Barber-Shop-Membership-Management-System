package com.barbershop.controller;

import com.barbershop.common.Result;
import com.barbershop.entity.Appointment;
import com.barbershop.entity.Member;
import com.barbershop.service.AppointmentService;
import com.barbershop.service.MemberService;
import com.barbershop.vo.AppointmentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 预约控制器
 * 处理预约相关的HTTP请求
 */
@RestController
@RequestMapping("/appointment")
@CrossOrigin
public class AppointmentController {

    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);

    @Autowired
    private AppointmentService appointmentService;
    
    @Autowired
    private MemberService memberService;

    /**
     * 获取当前登录用户的预约列表
     * @return 预约列表
     */
    @GetMapping("/my")
    public Result getMyAppointments() {
        try {
            // 获取当前登录用户
            Member currentMember = memberService.getCurrentMember();
            if (currentMember == null) {
                logger.warn("未获取到当前登录用户信息");
                return Result.error("用户未登录");
            }
            
            logger.info("获取会员ID为 {} 的预约列表", currentMember.getId());
            List<AppointmentVO> appointments = appointmentService.getAppointmentsByMemberIdWithDetails(currentMember.getId());
            logger.info("成功获取预约列表，共 {} 条记录", appointments.size());
            return Result.success(appointments);
        } catch (Exception e) {
            logger.error("获取当前用户预约列表失败", e);
            return Result.error("获取预约列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取预约列表
     * @param memberId 可选参数，会员ID
     * @return 预约列表
     */
    @GetMapping("/list")
    public Result getAllAppointments(@RequestParam(required = false) Long memberId) {
        try {
            // 获取包含会员和员工信息的预约列表
            List<AppointmentVO> appointments = appointmentService.getAllAppointmentsWithMemberAndEmployee();
            
            logger.info("成功获取预约列表，共 {} 条记录", appointments.size());
            return Result.success(appointments);
        } catch (Exception e) {
            logger.error("获取预约列表失败", e);
            return Result.error("获取预约列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据会员ID获取预约
     * @param memberId 会员ID
     * @return 预约列表
     */
    @GetMapping("/list/member/{memberId}")
    public Result getAppointmentsByMemberId(@PathVariable Long memberId) {
        List<Appointment> appointments = appointmentService.getAppointmentsByMemberId(memberId);
        return Result.success(appointments);
    }

    /**
     * 根据员工ID获取预约
     * @param employeeId 员工ID
     * @return 预约列表
     */
    @GetMapping("/list/staff/{employeeId}")
    public Result getAppointmentsByStaffId(@PathVariable Long employeeId) {
        List<Appointment> appointments = appointmentService.getAppointmentsByStaffId(employeeId);
        return Result.success(appointments);
    }

    /**
     * 根据状态获取预约
     * @param status 预约状态：1-待确认，2-已确认，3-已完成，4-已取消
     * @return 预约列表
     */
    @GetMapping("/list/status/{status}")
    public Result getAppointmentsByStatus(@PathVariable Integer status) {
        List<Appointment> appointments = appointmentService.getAppointmentsByStatus(status);
        return Result.success(appointments);
    }

    /**
     * 根据支付状态获取预约
     * @param paymentStatus 支付状态：0-未支付，1-已支付
     * @return 预约列表
     */
    @GetMapping("/list/payment/{paymentStatus}")
    public Result getAppointmentsByPaymentStatus(@PathVariable Integer paymentStatus) {
        List<Appointment> appointments = appointmentService.getAppointmentsByPaymentStatus(paymentStatus);
        return Result.success(appointments);
    }

    /**
     * 根据ID获取预约
     * @param id 预约ID
     * @return 预约信息
     */
    @GetMapping("/{id}")
    public Result getAppointmentById(@PathVariable Long id) {
        // 获取包含会员和员工信息的预约详情
        AppointmentVO appointment = appointmentService.getAppointmentDetailWithMemberAndEmployee(id);
        if (appointment == null) {
            return Result.error("预约不存在");
        }
        return Result.success(appointment);
    }

    /**
     * 新增预约
     * @param appointment 预约信息
     * @return 操作结果
     */
    @PostMapping("/create")
    public Result addAppointment(@RequestBody Appointment appointment) {
        return appointmentService.addAppointment(appointment);
    }

    /**
     * 更新预约
     * @param appointment 预约信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public Result updateAppointment(@RequestBody Appointment appointment) {
        return appointmentService.updateAppointment(appointment);
    }

    /**
     * 删除预约
     * @param id 预约ID
     * @return 操作结果
     */
    @DeleteMapping("/delete/{id}")
    public Result deleteAppointment(@PathVariable Long id) {
        return appointmentService.deleteAppointment(id);
    }

    /**
     * 批量删除预约
     * @param ids 预约ID列表
     * @return 操作结果
     */
    @DeleteMapping("/batch")
    public Result batchDeleteAppointment(@RequestBody List<Long> ids) {
        return appointmentService.batchDeleteAppointment(ids);
    }

    /**
     * 更新预约状态
     * @param id 预约ID
     * @param status 预约状态：1-待确认，2-已确认，3-已完成，4-已取消
     * @return 操作结果
     */
    @PutMapping("/status")
    public Result updateAppointmentStatus(@RequestParam Long id, @RequestParam Integer status) {
        return appointmentService.updateAppointmentStatus(id, status);
    }

    /**
     * 更新预约支付状态
     * @param id 预约ID
     * @param paymentStatus 支付状态：0-未支付，1-已支付
     * @return 操作结果
     */
    @PutMapping("/payment/status")
    public Result updateAppointmentPaymentStatus(@RequestParam Long id, @RequestParam Integer paymentStatus) {
        return appointmentService.updateAppointmentPaymentStatus(id, paymentStatus);
    }

    /**
     * 检查员工可用时间段
     * @param staffId 员工ID
     * @param appointmentDate 预约日期
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 可用时间段列表
     */
    @GetMapping("/check/availability")
    public Result getStaffAvailableTime(@RequestParam Long staffId, 
                                       @RequestParam String appointmentDate,
                                       @RequestParam(required = false) String startTime,
                                       @RequestParam(required = false) String endTime) {
        try {
            List<String> availableTimes = appointmentService.getStaffAvailableTime(staffId, appointmentDate);
            return Result.success(availableTimes);
        } catch (Exception e) {
            logger.error("获取员工可用时间段失败", e);
            return Result.error("获取员工可用时间段失败：" + e.getMessage());
        }
    }
}