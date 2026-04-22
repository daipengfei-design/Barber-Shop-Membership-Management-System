import { defineStore } from 'pinia'
import api from '@/services/api'

// 用户认证状态接口
interface AuthState {
  token: string | null
  userInfo: any | null
  isLoggedIn: boolean
  permissions: string[] // 用户权限列表
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    token: localStorage.getItem('token'),
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'), // 从本地存储加载用户信息
    isLoggedIn: !!localStorage.getItem('token'),
    permissions: JSON.parse(localStorage.getItem('permissions') || '[]') // 从本地存储加载权限
  }),

  actions: {
    // 登录
    async login(username: string, password: string) {
      try {
        // 调用后端登录API
        const response = await api.post('/admin/user/login', {
          username,
          password
        })
        
        console.log('登录响应:', response)
        
        // 响应拦截器已经处理了错误情况，这里直接处理成功的响应
        this.token = response.token // 直接使用response中的token
        this.userInfo = response.user || response.data?.user // 兼容不同格式
        this.isLoggedIn = true
        localStorage.setItem('token', this.token)
        localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        
        console.log('登录成功，token:', this.token)
        console.log('用户信息:', this.userInfo)
        
        // 登录成功后获取用户权限
        await this.loadUserPermissions()
        
        return response
      } catch (error) {
        console.error('登录失败:', error)
        throw error
      }
    },

    // 登出
  logout() {
    this.token = null
    this.userInfo = null
    this.isLoggedIn = false
    this.permissions = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('permissions')
  },

    // 更新用户信息
    updateUserInfo(userInfo: any) {
      this.userInfo = userInfo
    },

    // 加载用户权限
    async loadUserPermissions() {
      try {
        // 调用后端API获取用户权限
        const response = await api.get('/permission/user-permissions')
        console.log('权限接口响应:', response)
        
        // 简化权限处理逻辑，响应拦截器已经处理了错误情况
        if (Array.isArray(response)) {
          // 如果直接返回权限数组
          this.permissions = response
        } else if (Array.isArray(response.data)) {
          // 如果权限在data字段中
          this.permissions = response.data
        } else if (response.permissions) {
          // 如果权限在permissions字段中
          this.permissions = response.permissions
        } else {
          console.warn('权限格式不匹配，使用默认权限')
          // 使用默认权限列表
          this.permissions = this.getDefaultPermissions()
        }
        
        // 确保权限不为空
        if (!this.permissions || this.permissions.length === 0) {
          console.warn('权限数组为空，使用默认权限')
          this.permissions = this.getDefaultPermissions()
        }
        
        // 保存权限到本地存储
        localStorage.setItem('permissions', JSON.stringify(this.permissions))
        console.log('权限加载成功:', this.permissions)
        
      } catch (error) {
        console.error('获取用户权限失败:', error)
        // 出错时使用默认权限，确保用户可以看到基本菜单
        this.permissions = this.getDefaultPermissions()
        localStorage.setItem('permissions', JSON.stringify(this.permissions))
        console.log('使用默认权限:', this.permissions)
      }
    },
    
    // 获取默认权限列表
    getDefaultPermissions(): string[] {
      // 提供基本的权限列表，确保用户可以看到基本菜单
      return [
        'system:manage',    // 系统管理权限（控制首页、个人设置等）
        'member:manage',    // 会员管理权限
        'appointment:manage', // 预约管理权限
        'service:manage',   // 服务管理权限
        'user:manage',      // 用户管理权限
        'order:manage',     // 订单管理权限
        'inventory:manage', // 库存管理权限
        'role:manage',      // 角色管理权限
        'permission:manage' // 权限管理权限
      ]
    },

    // 检查用户是否拥有权限
    hasPermission(permission: string | string[]): boolean {
      if (!this.permissions || this.permissions.length === 0) {
        return false
      }
      
      if (Array.isArray(permission)) {
        // 数组形式：需要拥有任意一个权限
        return permission.some(p => this.permissions.includes(p))
      } else {
        // 字符串形式：需要拥有指定权限
        return this.permissions.includes(permission)
      }
    },

    // 检查用户是否拥有所有权限
    hasAllPermissions(permissions: string[]): boolean {
      if (!this.permissions || this.permissions.length === 0) {
        return false
      }
      
      return permissions.every(p => this.permissions.includes(p))
    }
  }
})