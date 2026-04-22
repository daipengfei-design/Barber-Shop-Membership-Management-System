import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const routes = [
  // 登录页面
  {
    path: '/',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  // 主布局，包含侧边栏和顶部导航
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      // 首页
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页' }
      },
      // 会员管理
      {
        path: 'member',
        name: 'Member',
        component: () => import('@/views/member/Member.vue'),
        meta: { title: '会员管理' }
      },
      // 服务管理
      {
        path: 'service',
        name: 'Service',
        component: () => import('@/views/service/Service.vue'),
        meta: { title: '服务管理' }
      },
      // 产品管理
      {
        path: 'inventory',
        name: 'Inventory',
        component: () => import('@/views/inventory/Inventory.vue'),
        meta: { title: '产品管理' }
      },
      // 订单管理
      {
        path: 'order',
        name: 'Order',
        component: () => import('@/views/order/Order.vue'),
        meta: { title: '订单管理' }
      },
      // 预约管理
      {
        path: 'appointment',
        name: 'Appointment',
        component: () => import('@/views/appointment/Appointment.vue'),
        meta: { title: '预约管理' }
      },
      // 促销活动
      {
        path: 'promotion',
        name: 'Promotion',
        component: () => import('@/views/promotion/Promotion.vue'),
        meta: { title: '促销活动' }
      },

      // 员工管理
      {
        path: 'staff',
        name: 'Staff',
        component: () => import('@/views/staff/StaffManagement.vue'),
        meta: { title: '员工管理' }
      },
      // 用户管理
      {
        path: 'admin-user',
        name: 'AdminUser',
        component: () => import('@/views/admin/AdminUserManagement.vue'),
        meta: { title: '用户管理', requiredPermission: 'user:manage' }
      },
      // 角色管理
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/admin/RoleManagement.vue'),
        meta: { title: '角色管理', requiredPermission: 'role:manage' }
      },
      // 权限管理
      {
        path: 'permission',
        name: 'Permission',
        component: () => import('@/views/admin/PermissionManagement.vue'),
        meta: { title: '权限管理', requiredPermission: 'permission:manage' }
      },
      // 个人设置
      {
        path: 'profile-settings',
        name: 'ProfileSettings',
        component: () => import('@/views/admin/ProfileSettings.vue'),
        meta: { title: '个人设置' }
      }
    ]
  },
  // 404页面
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在' }
  }
]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title} - 理发店会员管理系统`
  
  // 检查是否需要登录
  if (to.matched.some(record => record.meta.requiresAuth)) {
    // 这里可以根据实际情况检查token是否存在
    const token = localStorage.getItem('token')
    if (!token) {
      // 未登录，跳转到登录页面
      next({
        path: '/',
        query: { redirect: to.fullPath }
      })
      return
    }
    
    // 检查是否需要特定权限
    if (to.matched.some(record => record.meta.requiredPermission)) {
      // 从auth store获取用户权限
      const authStore = useAuthStore()
      
      // 获取所需权限
      const requiredPermissions = to.matched
        .filter(record => record.meta.requiredPermission)
        .map(record => record.meta.requiredPermission)
      
      // 检查用户是否有所需权限
      if (authStore.hasPermission(requiredPermissions)) {
        next()
      } else {
        // 没有权限，重定向到首页
        ElMessage.warning('您没有权限访问该页面')
        next({
          path: '/dashboard'
        })
      }
    } else {
      // 不需要特定权限，直接通过
      next()
    }
  } else {
    // 不需要登录，直接通过
    next()
  }
})

export default router