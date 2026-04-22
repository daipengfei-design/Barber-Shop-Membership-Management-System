import axios, { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 创建axios实例
const request: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api', // 后端API基础路径，支持环境变量
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const authStore = useAuthStore()
    // 如果有token，添加到请求头
    if (authStore.token) {
      config.headers = config.headers || {}
      config.headers['Authorization'] = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    
    // 添加调试日志
    console.log('API响应拦截器 - 响应数据:', res)
    
    // 处理两种响应格式：
    // 1. 后端Result对象格式（包含code字段）
    if (res.code !== undefined) {
      // 如果响应码不是200，显示错误信息
      if (res.code !== 200) {
        ElMessage({
          message: res.message || 'Error',
          type: 'error',
          duration: 3 * 1000
        })
        
        // 如果是401未授权，跳转到登录页
        if (res.code === 401) {
          const authStore = useAuthStore()
          authStore.logout()
          router.push('/')
        }
        
        return Promise.reject(new Error(res.message || 'Error'))
      }
      // 响应码为200时，返回res
      return res
    }
    
    // 2. 直接返回后端数据（适用于Map<String, Object>格式的响应）
    return res
  },
  (error) => {
    console.error('API请求错误:', error)
    // 增强错误处理，区分不同类型的错误
    let errorMessage = '网络错误'
    if (error.response) {
      // 服务器响应了，但状态码不是2xx
      errorMessage = error.response.data?.message || `服务器错误 (${error.response.status})`
    } else if (error.request) {
      // 请求已发送，但没有收到响应
      errorMessage = '服务器无响应，请检查网络连接'
    } else if (error.message) {
      // 请求配置出错
      errorMessage = error.message
    }
    
    ElMessage({
      message: errorMessage,
      type: 'error',
      duration: 3 * 1000
    })
    return Promise.reject(error)
  }
)

export default request