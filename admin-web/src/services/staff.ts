import request from '@/utils/request'

// 获取员工列表
export function getStaffList(params) {
  return request({
    url: '/staff',
    method: 'get',
    params
  })
}

// 获取员工详情
export function getStaffDetail(id) {
  return request({
    url: `/staff/${id}`,
    method: 'get'
  })
}

// 添加员工
export function addStaff(data) {
  return request({
    url: '/staff',
    method: 'post',
    data
  })
}

// 更新员工
export function updateStaff(id, data) {
  return request({
    url: `/staff/${id}`,
    method: 'put',
    data
  })
}

// 删除员工
export function deleteStaff(id) {
  return request({
    url: `/staff/${id}`,
    method: 'delete'
  })
}

// 检查员工工号是否存在
export function checkEmployeeIdExists(employeeId) {
  return request({
    url: '/staff/check/employeeId',
    method: 'get',
    params: { employeeId }
  })
}

// 检查手机号是否存在
export function checkPhoneExists(phone) {
  return request({
    url: '/staff/check/phone',
    method: 'get',
    params: { phone }
  })
}