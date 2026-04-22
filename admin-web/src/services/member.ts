import request from '@/utils/request'

// 会员接口定义
export interface Member {
  id?: number
  memberNo: string
  name: string
  phone: string
  gender?: number
  birthday?: string
  avatar?: string
  level: number
  levelName?: string
  points: number
  balance: number
  status: number
  createTime?: string
  updateTime?: string
  lastVisitTime?: string
  totalConsumption?: number
  visitCount?: number
}

// 会员等级接口定义
export interface MemberLevel {
  id?: number
  levelKey: string
  name: string
  minPoints: number
  discount: number
  description?: string
  status?: number
}

// 分页响应接口定义
export interface PageResponse<T> {
  list: T[]
  total: number
}

// 获取会员列表
export function getMemberList(params: {
  name?: string
  phone?: string
  level?: number
  status?: number
  page?: number
  size?: number
}) {
  return request({
    url: '/member/list',
    method: 'get',
    params
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data: { list, total } }
    return response.data || { list: [], total: 0 }
  })
}

// 根据ID获取会员
export function getMemberById(id: number) {
  return request({
    url: `/member/${id}`,
    method: 'get'
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response.data || null
  })
}

// 新增会员
export function addMember(data: Member) {
  return request({
    url: '/member',
    method: 'post',
    data
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 更新会员
export function updateMember(data: Member) {
  return request({
    url: '/member',
    method: 'put',
    data
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 删除会员
export function deleteMember(id: number) {
  return request({
    url: `/member/${id}`,
    method: 'delete'
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 获取会员等级列表
export function getMemberLevels() {
  return request({
    url: '/member-level/list',
    method: 'get'
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response.data || []
  })
}

// 更新会员等级
export function updateMemberLevel(data: MemberLevel) {
  return request({
    url: '/member/level',
    method: 'put',
    data
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 获取会员统计信息
export function getMemberStatistics(params?: { timeRange?: number }) {
  return request({
    url: '/member/statistics',
    method: 'get',
    params
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response.data || {}
  })
}

// 充值会员余额
export function rechargeBalance(memberId: number, amount: number) {
  return request({
    url: '/member/recharge',
    method: 'post',
    data: { memberId, amount }
  }).then((response: any) => {
    // 后端返回的数据结构为 { code, message, data }
    return response
  })
}

// 检查手机号是否存在
export function checkPhoneExists(phone: string) {
  return request({
    url: '/member/check/phone',
    method: 'get',
    params: { phone }
  })
}

// 检查会员号是否存在
export function checkMemberNoExists(memberNo: string) {
  return request({
    url: '/member/check/memberNo',
    method: 'get',
    params: { memberNo }
  })
}

// 导出会员数据
export function exportMembers(params: {
  name?: string
  phone?: string
  level?: number
  status?: number
}) {
  return request({
    url: '/member/export',
    method: 'get',
    params,
    responseType: 'blob'
  })
}

// 默认导出
export default {
  getMemberList,
  getMemberById,
  addMember,
  updateMember,
  deleteMember,
  getMemberLevels,
  updateMemberLevel,
  getMemberStatistics,
  rechargeBalance,
  checkPhoneExists,
  checkMemberNoExists,
  exportMembers
}