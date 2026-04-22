import api from './api'

// 分页响应接口定义
export interface PageResponse<T> {
  list: T[];
  total: number;
}

// 预约接口定义
export interface Appointment {
  id?: number;
  memberId: number;
  employeeId: number; // 使用employeeId，与后端实体类一致
  serviceId: number;
  appointmentTime: string;
  status: number;
  remark?: string;
  createTime?: string;
  updateTime?: string;
  memberName?: string; // 会员姓名
  employeeName?: string; // 员工姓名
  serviceName?: string; // 服务项目名称
  statusText?: string; // 状态文本
}

// 辅助函数：将后端返回的预约数据转换为前端需要的格式
const mapAppointmentFromBackend = (backendAppointment: any): Appointment => {
  return {
    id: backendAppointment.id || 0,
    memberId: backendAppointment.memberId || 0,
    employeeId: backendAppointment.employeeId || 0, // 使用employeeId，与后端实体类一致
    serviceId: backendAppointment.serviceId || 0,
    appointmentTime: backendAppointment.appointmentTime || '',
    status: backendAppointment.status || 0,
    remark: backendAppointment.remark || '',
    createTime: backendAppointment.createTime || '',
    updateTime: backendAppointment.updateTime || '',
    memberName: backendAppointment.memberName || '', // 会员姓名
    employeeName: backendAppointment.employeeName || '', // 员工姓名
    serviceName: backendAppointment.serviceName || '', // 服务项目名称
    statusText: backendAppointment.statusText || '' // 状态文本
  };
};

// 辅助函数：将前端预约数据转换为后端需要的格式
const mapAppointmentToBackend = (frontendAppointment: Appointment): any => {
  return {
    id: frontendAppointment.id,
    memberId: frontendAppointment.memberId,
    employeeId: frontendAppointment.employeeId, // 使用employeeId，与后端实体类一致
    serviceId: frontendAppointment.serviceId,
    appointmentTime: frontendAppointment.appointmentTime,
    status: frontendAppointment.status,
    remark: frontendAppointment.remark
  };
};

// 预约服务类
export class AppointmentService {
  /**
   * 获取预约列表
   * @param params 查询参数
   */
  async getAppointments(params?: any): Promise<PageResponse<Appointment>> {
    try {
      const response = await api.get('/appointment/list', { params });
      
      // 处理后端返回的数据格式
      // 由于API拦截器已经提取了data字段，这里response就是后端的data部分
      if (Array.isArray(response)) {
        // 如果response是数组，说明后端直接返回了预约列表
        return {
          list: response.map((item: any) => mapAppointmentFromBackend(item)),
          total: response.length
        };
      } else if (response && Array.isArray(response.records)) {
        // 如果response是包含records字段的对象（类似会员管理的格式）
        return {
          list: response.records.map((item: any) => mapAppointmentFromBackend(item)),
          total: response.total || response.records.length
        };
      } else if (response && Array.isArray(response.list)) {
        // 如果response是包含list字段的对象
        return {
          list: response.list.map((item: any) => mapAppointmentFromBackend(item)),
          total: response.total || response.list.length
        };
      } else {
        // 其他情况，返回默认值
        console.warn('未知的响应格式:', response);
        return {
          list: [],
          total: 0
        };
      }
    } catch (error) {
      console.error('获取预约列表失败:', error);
      // 发生错误时返回默认值
      return {
        list: [],
        total: 0
      };
    }
  }

  /**
   * 获取预约详情
   * @param id 预约ID
   */
  async getAppointmentDetail(id: number): Promise<Appointment> {
    const response = await api.get(`/appointment/${id}`);
    return mapAppointmentFromBackend(response);
  }

  /**
   * 创建预约
   * @param appointment 预约信息
   */
  async createAppointment(appointment: Omit<Appointment, 'id' | 'createTime' | 'updateTime'>): Promise<Appointment> {
    const response = await api.post('/appointment/create', mapAppointmentToBackend(appointment));
    return mapAppointmentFromBackend(response);
  }

  /**
   * 更新预约
   * @param appointment 预约信息
   */
  async updateAppointment(appointment: Appointment): Promise<Appointment> {
    const response = await api.put('/appointment/update', mapAppointmentToBackend(appointment));
    return mapAppointmentFromBackend(response);
  }

  /**
   * 更新预约状态
   * @param id 预约ID
   * @param status 预约状态
   */
  async updateAppointmentStatus(id: number, status: number): Promise<Appointment> {
    const response = await api.put('/appointment/status', { id, status });
    return mapAppointmentFromBackend(response);
  }

  /**
   * 删除预约
   * @param id 预约ID
   */
  async deleteAppointment(id: number): Promise<void> {
    return api.delete(`/appointment/delete/${id}`)
  }

  /**
   * 获取员工可用时间段
   * @param employeeId 员工ID
   * @param date 日期
   */
  async getStaffAvailableTime(employeeId: number, date: string): Promise<string[]> {
    const res = await api.get('/appointment/check/availability', { params: { employeeId, appointmentDate: date, startTime: '', endTime: '' } })
    return Array.isArray(res) ? res : []
  }

  /**
   * 获取会员预约记录
   * @param memberId 会员ID
   * @param params 查询参数
   */
  async getMemberAppointments(memberId: number, params?: any): Promise<Appointment[]> {
    const response = await api.get(`/appointment/list/member/${memberId}`, { params });
    return Array.isArray(response) ? response.map((item: any) => mapAppointmentFromBackend(item)) : [];
  }
}

export default new AppointmentService()