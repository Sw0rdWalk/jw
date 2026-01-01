import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router' // 引入路由用于跳转

const request = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api', // 建议使用环境变量
  timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 假设后端返回格式为 { code: 200, data: ..., message: ... }
    if (res.code === 200 || res.code === 0) {
      return res
    } else {
      ElMessage.error(res.message || '业务逻辑出错')
      return Promise.reject(new Error(res.message || 'Error'))
    }
  },
  error => {
    const { response } = error
    if (response) {
      switch (response.status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          localStorage.removeItem('role')
          router.push('/login')
          break
        case 403:
          ElMessage.error('权限不足，无法访问此功能')
          break
        case 404:
          ElMessage.error('请求的接口不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(response.data?.message || '系统繁忙，请稍后再试')
      }
    } else {
      ElMessage.error('网络连接异常，请检查您的网络')
    }
    return Promise.reject(error)
  }
)

export default request