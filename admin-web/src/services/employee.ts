import api from './api'

// 员工接口定义
export interface Employee {
  id: number;
  username: string;
  realName: string;
  name: string; // 添加name属性，映射到realName
  phone: string;
  email?: string;
  avatar?: string;
  status: number;
  createTime?: string;
  updateTime?: string;
}

// 员工服务类
export class EmployeeService {
  /**
   * 获取员工列表
   * @param params 查询参数
   */
  async getEmployees(params?: any): Promise<any> {
    const response = await api.get('/admin/user/list', { params })
    
    // 处理返回数据，确保每个员工都有name属性
    if (response.list) {
      response.list = response.list.map((employee: any) => ({
        ...employee,
        name: employee.realName || employee.name
      }))
    }
    
    return response
  }
}

export default new EmployeeService()