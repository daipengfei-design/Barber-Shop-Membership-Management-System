import request from '@/utils/request'

// 管理员用户接口定义
export interface AdminUser {
  id?: number
  username: string
  password?: string
  realName: string
  phone: string
  email?: string
  avatar?: string
  gender?: number
  roleId?: number // 角色ID
  roleName?: string // 角色名称
  status: number
  createTime?: string
  updateTime?: string
  lastLoginTime?: string
  loginCount?: number
}

// 分页响应接口定义
export interface PageResponse<T> {
  list: T[]
  total: number
}

// 管理员登录
export function adminLogin(username: string, password: string) {
  return request({
    url: '/admin/user/login',
    method: 'post',
    data: { username, password }
  })
}

// 获取当前登录用户信息
export function getCurrentUser() {
  return request({
    url: '/admin/user/current',
    method: 'get'
  })
}

// 获取管理员用户列表
export function getAdminUserList(params: {
  username?: string
  phone?: string
  status?: number
  page?: number
  size?: number
}) {
  return request({
    url: '/admin/user/list',
    method: 'get',
    params
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data: { list, total } }
    return response.data || { list: [], total: 0 }
  })
}

// 根据ID获取管理员用户
export function getAdminUserById(id: number) {
  return request({
    url: `/admin/user/${id}`,
    method: 'get'
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response.data || null
  })
}

// 新增管理员用户
export function addAdminUser(data: AdminUser) {
  return request({
    url: '/admin/user',
    method: 'post',
    data
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 更新管理员用户
export function updateAdminUser(data: AdminUser) {
  return request({
    url: '/admin/user',
    method: 'put',
    data
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 角色接口定义
export interface Role {
  id: number
  roleName: string
}

// 获取角色列表
export function getRoleList() {
  return request({
    url: '/role/list',
    method: 'get'
  }).then((response: any) => {
    // 后端返回的数据结构为 { data: [roles], total, success }
    // 提取角色列表数据
    if (response.data && Array.isArray(response.data)) {
      return response.data;
    } else if (response.data && Array.isArray(response.data.data)) {
      // 兼容数据嵌套在data.data中的情况
      return response.data.data;
    }
    return [];
  }).catch((error: any) => {
    console.error('获取角色列表失败:', error);
    throw error;
  });
}

// 删除管理员用户
export function deleteAdminUser(id: number) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 更新用户密码
export function updateUserPassword(oldPassword: string, newPassword: string) {
  return request({
    url: '/admin/user/password',
    method: 'put',
    data: { oldPassword, newPassword }
  })
}

// 检查用户名是否存在
export function checkUsernameExists(username: string) {
  return request({
    url: '/admin/user/check/username',
    method: 'get',
    params: { username }
  })
}

// 检查手机号是否存在
export function checkPhoneExists(phone: string) {
  return request({
    url: '/admin/user/check/phone',
    method: 'get',
    params: { phone }
  })
}

// 检查邮箱是否存在
export function checkEmailExists(email: string) {
  return request({
    url: '/admin/user/check/email',
    method: 'get',
    params: { email }
  })
}