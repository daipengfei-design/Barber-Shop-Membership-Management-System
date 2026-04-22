package com.barbershop.vo;

import com.barbershop.entity.Appointment;
import java.util.Date;

/**
 * 预约信息VO类
 * 用于封装预约列表和详情页面所需的数据
 */
public class AppointmentVO extends Appointment {
    // 会员姓名
    private String memberName;
    // 会员手机号
    private String memberPhone;
    // 员工姓名
    private String employeeName;
    // 服务项目名称
    private String serviceName;
    // 状态文本
    private String statusText;

    public String getMemberName() {
        return memberName;
    }

    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }

    public String getMemberPhone() {
        return memberPhone;
    }

    public void setMemberPhone(String memberPhone) {
        this.memberPhone = memberPhone;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getStatusText() {
        return statusText;
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText;
    }
}