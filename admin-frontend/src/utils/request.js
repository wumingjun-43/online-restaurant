/**
 * Axios 请求封装
 * 统一配置请求拦截器（自动携带 Token）和响应拦截器（统一错误处理）
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

// 创建 Axios 实例
const request = axios.create({
  baseURL: '/api',              // 所有请求的基础路径（Vite 代理到后端）
  timeout: 15000,               // 请求超时时间 15 秒
  headers: {
    'Content-Type': 'application/json',
  },
})

/**
 * 请求拦截器
 * 在发送请求前，自动在请求头中添加管理员 Token
 */
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('admin_token')
    if (token) {
      // 使用 Bearer Token 认证方式
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 统一处理 401 未授权等常见错误
 */
request.interceptors.response.use(
  (response) => {
    const { code, message, data } = response.data

    // 后端统一返回 Result<T> 对象，code=200 表示成功
    if (code === 200) {
      return data   // 直接返回数据体，简化组件中的使用
    }

    // 业务错误
    ElMessage.error(message || '请求失败')
    return Promise.reject(new Error(message))
  },
  (error) => {
    // HTTP 错误处理
    if (error.response) {
      const { status } = error.response

      if (status === 401) {
        // 未授权，清除 Token 并跳转登录页
        localStorage.removeItem('admin_token')
        router.push('/login')
        ElMessage.warning('登录已过期，请重新登录')
      } else if (status === 403) {
        ElMessage.error('权限不足')
      } else if (status >= 500) {
        ElMessage.error('服务器内部错误')
      } else {
      const msg = error.response.data && error.response.data.message
      ElMessage.error(msg || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }

    return Promise.reject(error)
  }
)

export default request
