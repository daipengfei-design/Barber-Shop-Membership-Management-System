import request from './api'

/**
 * 角色信息接口
 */
export interface AdminRole {
  id?: number
  roleName: string
  roleKey: string
  sort: number
  dataScope: number
  status: number
  createTime?: string
  updateTime?: string
  remark?: string
}

/**
 * 权限信息接口
 */
export interface SysPermission {
  permissionId?: number
  permissionName: string
  permissionCode: string
  permissionType: number
  parentId?: number
  menuPath?: string
  apiPath?: string
  sort: number
  icon?: string
  status: number
  description?: string
  createTime?: string
  updateTime?: string
  children?: SysPermission[]
}

/**
 * 角色列表响应接口
 */
export interface RoleListResponse {
  data: AdminRole[]
  total: number
  success: boolean
  message?: string
}

/**
 * 权限树响应接口
 */
export interface PermissionTreeResponse {
  data: SysPermission[]
  success: boolean
  message?: string
}

// 权限ID响应接口
export interface PermissionIdsResponse {
  // API响应拦截器处理后，直接返回权限ID数组
}

/**
 * 获取角色列表
 */
export const getRoleList = (params: any): Promise<RoleListResponse> => {
  return request({
    url: '/role/list',
    method: 'get',
    params
  })
}

/**
 * 添加角色
 */
export const addRole = (data: AdminRole): Promise<any> => {
  return request({
    url: '/role',
    method: 'post',
    data
  })
}

/**
 * 更新角色
 */
export const updateRole = (data: AdminRole): Promise<any> => {
  return request({
    url: '/role',
    method: 'put',
    data
  })
}

/**
 * 删除角色
 */
export const deleteRole = (id: number): Promise<any> => {
  return request({
    url: `/role/${id}`,
    method: 'delete'
  })
}

/**
 * 获取权限树
 */
export const getPermissionTree = (): Promise<PermissionTreeResponse> => {
  return request({
    url: '/permission/tree',
    method: 'get'
  })
}

/**
 * 根据ID获取角色详情
 */
export const getRoleById = (id: number): Promise<any> => {
  return request({
    url: `/role/${id}`,
    method: 'get'
  })
}

/**
 * 获取角色权限ID列表
 */
export const getRolePermissionIds = (roleId: number): Promise<number[]> => {
  return request({
    url: `/role/${roleId}/permissions`,
    method: 'get'
  })
}

/**
 * 分配权限
 */
export const assignPermissions = (roleId: number, permissionIds: number[]): Promise<any> => {
  return request({
    url: `/role/${roleId}/permissions`,
    method: 'post',
    data: permissionIds
  })
}

/**
 * 添加权限
 */
export const addPermission = (data: SysPermission): Promise<any> => {
  return request({
    url: '/permission',
    method: 'post',
    data
  })
}

/**
 * 更新权限
 */
export const updatePermission = (data: SysPermission): Promise<any> => {
  return request({
    url: '/permission',
    method: 'put',
    data
  })
}

/**
 * 删除权限
 */
export const deletePermission = (id: number): Promise<any> => {
  return request({
    url: `/permission/${id}`,
    method: 'delete'
  })
}