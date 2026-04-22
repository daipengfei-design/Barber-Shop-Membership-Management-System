<template>
  <div class="app-container">
    <!-- 侧边栏 -->
    <Sidebar 
      :collapse="sidebarCollapse"
      @toggle-collapse="handleSidebarCollapse"
      :class="{ 'sidebar-hidden': isMobile && !sidebarVisible }"
    />
    
    <!-- 主内容区域 -->
    <div class="main-content" :class="{ 
      'sidebar-collapsed': sidebarCollapse, 
      'sidebar-full': isMobile && !sidebarVisible 
    }">
      <!-- 顶部导航栏 -->
      <Header 
        :collapse="sidebarCollapse"
        @toggle-collapse="handleSidebarCollapse"
      />
      
      <!-- 页面内容 -->
      <div class="content-wrapper">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'

// 侧边栏折叠状态
const sidebarCollapse = ref(false)
// 移动端侧边栏显示状态
const sidebarVisible = ref(true)

// 判断是否为移动端
const isMobile = computed(() => {
  return window.innerWidth <= 768
})

// 处理侧边栏折叠
const handleSidebarCollapse = () => {
  if (isMobile.value) {
    // 移动端切换显示/隐藏
    sidebarVisible.value = !sidebarVisible.value
  } else {
    // 桌面端切换折叠状态
    sidebarCollapse.value = !sidebarCollapse.value
  }
}
</script>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background-color: var(--bg-secondary);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: all 0.3s ease;
}

.content-wrapper {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background-color: var(--bg-secondary);
}

/* 滚动条样式 */
.content-wrapper::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}

.content-wrapper::-webkit-scrollbar-track {
  background: var(--bg-tertiary);
}

.content-wrapper::-webkit-scrollbar-thumb {
  background: var(--gray-400);
  border-radius: 4px;
}

.content-wrapper::-webkit-scrollbar-thumb:hover {
  background: var(--gray-500);
}

/* 桌面端侧边栏折叠样式 */
.main-content.sidebar-collapsed {
  margin-left: 0;
  width: 100%;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .content-wrapper {
    padding: 20px;
  }
}

@media (max-width: 768px) {
  .app-container {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
  }
  
  .main-content {
    height: auto;
    min-height: calc(100vh - 64px); /* 减去header的高度 */
  }
  
  .content-wrapper {
    padding: 16px;
  }
  
  /* 移动端侧边栏隐藏样式 */
  .sidebar-hidden {
    display: none;
  }
  
  /* 移动端主内容区域全屏样式 */
  .sidebar-full {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .content-wrapper {
    padding: 12px;
  }
}
</style>