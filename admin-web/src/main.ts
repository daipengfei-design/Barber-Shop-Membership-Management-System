import { createApp } from 'vue'
import './style.css'
import App from './App.vue'
import router from './router'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import pinia from './stores'
import { installPermissionDirective } from '@/directives/permission'

const app = createApp(App)

// 使用Element Plus
app.use(ElementPlus, {
  locale: zhCn as any,
})

// 使用路由
app.use(router)

// 使用状态管理
app.use(pinia)

// 注册权限指令
installPermissionDirective(app)

app.mount('#app')
