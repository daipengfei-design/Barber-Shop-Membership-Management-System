<template>
  <header class="header">
    <!-- 左侧折叠按钮 -->
    <div class="header-left">
      <el-button 
        type="text" 
        @click="handleToggleCollapse"
        class="collapse-btn"
      >
        <el-icon v-if="collapse" style="font-size: 20px; color: #000;"><Expand /></el-icon>
        <el-icon v-else style="font-size: 20px; color: #000;"><Fold /></el-icon>
      </el-button>
    </div>
    
    <!-- 右侧功能区 -->
    <div class="header-right">
      <!-- 通知 -->
      <el-dropdown trigger="click">
        <el-button type="text" class="header-btn">
          <el-icon><Bell /></el-icon>
          <span class="notification-badge" v-if="notificationCount > 0">{{ notificationCount }}</span>
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item disabled>暂无通知</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      
      <!-- 用户信息 -->
      <el-dropdown trigger="click">
        <div class="user-info">
          <el-avatar :size="36" class="user-avatar">
            <img v-if="authStore.userInfo?.avatar" :src="authStore.userInfo.avatar" alt="用户头像" />
            <span v-else>{{ displayUserName.charAt(0) || 'A' }}</span>
          </el-avatar>
          <span class="user-name">{{ displayUserName }}</span>
          <el-icon><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="handleNavigateToProfile">
              <el-icon><Setting /></el-icon>
              <span>个人设置</span>
            </el-dropdown-item>
            <el-dropdown-item divided>
              <el-icon><SwitchButton /></el-icon>
              <span @click="handleLogout">退出登录</span>
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Fold, Expand, Bell, ArrowDown, Setting, SwitchButton } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 接收侧边栏折叠状态
defineProps<{
  collapse: boolean
}>()

// 定义事件
const emit = defineEmits<{
  (e: 'toggle-collapse'): void
}>()

// 从auth store获取用户信息
const authStore = useAuthStore()
const notificationCount = ref(0)
const userName = ref('管理员')

// 计算属性获取用户名
const displayUserName = computed(() => {
  if (authStore.userInfo) {
    return authStore.userInfo.realName || authStore.userInfo.username || authStore.userInfo.name || '管理员'
  }
  return '管理员'
})

// 切换侧边栏折叠
const handleToggleCollapse = () => {
  emit('toggle-collapse')
}

// 跳转到个人设置页面
const handleNavigateToProfile = () => {
  router.push('/profile-settings')
}

// 退出登录
const handleLogout = () => {
  const authStore = useAuthStore()
  authStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/')
}
</script>

<style scoped>
.header {
  height: 64px;
  background-color: var(--bg-primary);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 90;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 22px;
  color: var(--primary-color);
  padding: 8px;
  border-radius: 6px;
  transition: all 0.2s ease;
  background-color: transparent;
  border: none;
  box-shadow: none;
}

.collapse-btn:hover {
  background-color: var(--bg-secondary);
  transform: translateY(-1px);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 24px;
}

.header-btn {
  font-size: 22px;
  color: var(--text-secondary);
  position: relative;
  padding: 10px;
  border-radius: 8px;
  transition: all 0.2s ease;
}

.header-btn:hover {
  background-color: var(--bg-secondary);
  color: var(--primary-color);
}

.notification-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background-color: var(--danger-color);
  color: var(--white);
  border-radius: 50%;
  width: 18px;
  height: 18px;
  font-size: 12px;
  line-height: 18px;
  text-align: center;
  font-weight: 600;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 12px;
  transition: all 0.2s ease;
  background-color: var(--bg-secondary);
}

.user-info:hover {
  background-color: var(--bg-tertiary);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.user-avatar {
  background: linear-gradient(135deg, var(--primary-color), var(--accent-color));
  font-weight: 600;
  color: var(--white);
}

.user-name {
  color: var(--text-primary);
  font-size: 14px;
  font-weight: 600;
}

.user-info i {
  font-size: 12px;
  color: var(--text-muted);
}
</style>