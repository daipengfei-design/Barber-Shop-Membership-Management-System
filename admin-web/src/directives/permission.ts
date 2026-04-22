import { DirectiveBinding } from 'vue'
import { useAuthStore } from '@/stores/auth'

/**
 * 权限指令
 * 用法：v-permission="'user:add'" 或 v-permission="['user:add', 'user:edit']"
 * 逻辑：用户需要拥有指定权限才能显示元素
 */
export const permission = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    const authStore = useAuthStore()
    
    if (!value) {
      throw new Error('权限指令需要指定权限编码')
    }
    
    // 获取用户权限列表
    const userPermissions = authStore.permissions || []
    
    // 检查权限
    let hasPermission = false
    
    if (Array.isArray(value)) {
      // 数组形式：需要拥有任意一个权限
      hasPermission = value.some(permission => userPermissions.includes(permission))
    } else {
      // 字符串形式：需要拥有指定权限
      hasPermission = userPermissions.includes(value)
    }
    
    // 如果没有权限，隐藏元素
    if (!hasPermission) {
      el.style.display = 'none'
    }
  },
  
  updated(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    const authStore = useAuthStore()
    
    if (!value) {
      throw new Error('权限指令需要指定权限编码')
    }
    
    // 获取用户权限列表
    const userPermissions = authStore.permissions || []
    
    // 检查权限
    let hasPermission = false
    
    if (Array.isArray(value)) {
      // 数组形式：需要拥有任意一个权限
      hasPermission = value.some(permission => userPermissions.includes(permission))
    } else {
      // 字符串形式：需要拥有指定权限
      hasPermission = userPermissions.includes(value)
    }
    
    // 根据权限状态显示或隐藏元素
    if (hasPermission) {
      el.style.display = ''
    } else {
      el.style.display = 'none'
    }
  }
}

/**
 * 权限指令安装函数
 */
export function installPermissionDirective(app: any) {
  app.directive('permission', permission)
}