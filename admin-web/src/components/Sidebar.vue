<template>
  <aside class="sidebar" :class="{ 'sidebar-collapsed': collapse }">
    <!-- 品牌标识 -->
    <div class="sidebar-header">
      <div class="logo">
        <i class="el-icon-cut"></i>
        <span v-if="!collapse">理发店管理</span>
      </div>
    </div>
    
    <!-- 导航菜单 -->
    <nav class="sidebar-nav">
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical-demo"
        background-color="#001529"
        text-color="#fff"
        active-text-color="#409EFF"
        @select="handleMenuSelect"
        :collapse="collapse"
      >
        <!-- 动态菜单项 -->
        <template v-for="menu in dynamicMenus" :key="menu.index">
          <!-- 普通菜单项 -->
          <el-menu-item v-if="!menu.children" :index="menu.index">
            <template #icon>
              <i :class="menu.icon"></i>
            </template>
            <template #title>{{ menu.title }}</template>
          </el-menu-item>
          
          <!-- 子菜单项 -->
          <el-sub-menu v-else :index="menu.index">
            <template #title>
              <i :class="menu.icon"></i>
              <span>{{ menu.title }}</span>
            </template>
            <el-menu-item 
              v-for="child in menu.children" 
              :key="child.index" 
              :index="child.index"
            >
              <template #icon>
                <i :class="child.icon"></i>
              </template>
              <template #title>{{ child.title }}</template>
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </nav>
  </aside>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

// 接收侧边栏折叠状态
defineProps<{
  collapse: boolean
}>()

// 定义事件
const emit = defineEmits<{
  (e: 'toggle-collapse'): void
}>()

// 路由实例
const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

// 当前激活的菜单
const activeMenu = computed(() => {
  return route.path
})

// 菜单选择事件
const handleMenuSelect = (index: string) => {
  router.push(index)
}

// 完整的菜单配置
const allMenus = [
  {
    index: '/dashboard',
    title: '首页',
    icon: 'el-icon-s-home',
    permission: 'system:manage' // 使用系统管理权限控制首页访问
  },
  {
    index: '/member',
    title: '会员管理',
    icon: 'el-icon-user',
    permission: 'member:manage'
  },
  {
    index: '/appointment',
    title: '预约管理',
    icon: 'el-icon-date',
    permission: 'appointment:manage'
  },
  {
    index: '/order',
    title: '订单管理',
    icon: 'el-icon-s-order',
    permission: 'order:manage'
  },
  {
    index: '/service',
    title: '服务管理',
    icon: 'el-icon-s-operation',
    permission: 'service:manage'
  },
  {
    index: '/staff',
    title: '员工管理',
    icon: 'el-icon-s-custom',
    permission: 'user:manage' // 使用用户管理权限控制员工管理
  },
  {
    index: '/inventory',
    title: '库存管理',
    icon: 'el-icon-box',
    permission: 'inventory:manage'
  },
  {
    index: 'system',
    title: '系统设置',
    icon: 'el-icon-setting',
    permission: 'system:manage',
    children: [
      {
        index: '/role',
        title: '角色管理',
        icon: 'el-icon-s-management',
        permission: 'role:manage'
      },
      {
        index: '/permission',
        title: '权限管理',
        icon: 'el-icon-lock',
        permission: 'permission:manage'
      },
      {
        index: '/admin-user',
        title: '用户管理',
        icon: 'el-icon-user-solid',
        permission: 'user:manage'
      },
      {
        index: '/profile-settings',
        title: '个人设置',
        icon: 'el-icon-edit',
        permission: 'system:manage' // 使用系统管理权限控制个人设置
      }
    ]
  }
]

// 根据权限过滤菜单
const dynamicMenus = computed(() => {
  // 添加调试日志
  console.log('用户权限列表:', authStore.permissions)
  console.log('所有菜单配置:', allMenus)
  
  return allMenus.filter(menu => {
    // 如果菜单没有权限要求，直接显示
    if (!menu.permission) {
      return true
    }
    
    // 检查用户是否有权限访问该菜单
    if (authStore.hasPermission(menu.permission)) {
      console.log(`菜单 ${menu.title} 有权限 ${menu.permission}，显示`)
      return true
    }
    
    console.log(`菜单 ${menu.title} 需要权限 ${menu.permission}，用户无权限`)
    
    // 如果有子菜单，检查是否有权限访问任一子菜单
    if (menu.children && menu.children.length > 0) {
      const hasChildPermission = menu.children.some(child => {
        if (!child.permission) {
          return true
        }
        return authStore.hasPermission(child.permission)
      })
      console.log(`菜单 ${menu.title} 的子菜单权限检查结果:`, hasChildPermission)
      return hasChildPermission
    }
    
    return false
  }).map(menu => {
    // 如果有子菜单，过滤掉没有权限的子菜单
    if (menu.children) {
      return {
        ...menu,
        children: menu.children.filter(child => 
          // 如果子菜单没有权限要求或用户有权限，则显示
          !child.permission || authStore.hasPermission(child.permission)
        )
      }
    }
    return menu
  })
})
</script>

<style scoped>
.sidebar {
  width: 240px;
  height: 100vh;
  background-color: var(--primary-color);
  color: var(--white);
  transition: all 0.3s ease;
  overflow: auto;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

/* 移动端响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 100%;
    height: auto;
    position: relative;
  }
}

.sidebar-collapsed {
  width: 0;
  min-width: 0;
  overflow: hidden;
  transform: translateX(-100%);
}

.sidebar-header {
  padding: 24px 0;
  text-align: center;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  background-color: rgba(0, 0, 0, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  color: var(--white);
}

.logo i {
  margin-right: 12px;
  color: var(--accent-color);
  font-size: 28px;
}

.sidebar-nav {
  padding-top: 24px;
}

.el-menu {
  background-color: transparent;
  border-right: none;
}

.el-menu-item,
.el-sub-menu__title {
  height: 56px;
  line-height: 56px;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
  border-radius: 0 12px 12px 0;
  margin: 4px 0;
}

.el-menu-item:hover,
.el-sub-menu__title:hover {
  background-color: rgba(255, 255, 255, 0.1) !important;
  color: var(--white) !important;
}

.el-menu-item.is-active {
  background-color: var(--accent-color) !important;
  color: var(--white) !important;
}

.el-menu-item.is-active i {
  color: var(--white) !important;
}

.el-menu-item i,
.el-sub-menu__title i {
  font-size: 18px;
  margin-right: 12px;
  width: 20px;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
}

/* 折叠状态样式 */
.sidebar-collapsed .el-menu-item,
.sidebar-collapsed .el-sub-menu__title {
  padding-left: 28px !important;
  justify-content: center;
}

.sidebar-collapsed .logo {
  font-size: 28px;
}

.sidebar-collapsed .logo span {
  display: none;
}

/* 确保折叠状态下的菜单标题完全隐藏 */
.sidebar-collapsed .el-menu-item .el-sub-menu__title span {
  display: none !important;
}

/* 确保折叠状态下的图标居中显示 */
.sidebar-collapsed .el-menu-item i,
.sidebar-collapsed .el-sub-menu__title i {
  margin-right: 0 !important;
}
</style>