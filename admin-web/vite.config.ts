import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, './src')
    }
  },
  // 开发服务器配置 - 热重载优化
  server: {
    port: 3000,
    host: '0.0.0.0',
    open: true, // 自动打开浏览器
    cors: true,
    // 热重载配置
    hmr: {
      overlay: true // 显示错误覆盖层
    }
  },
  // 构建配置
  build: {
    sourcemap: true,
    chunkSizeWarningLimit: 1000
  }
})
