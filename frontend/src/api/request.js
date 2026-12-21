import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 前端统一 Axios 实例
 * - baseURL 统一为 /api，开发环境由 Vite 代理到 Spring Boot
 * - withCredentials 确保跨域请求携带 JSESSIONID，维持 HttpSession 登录态
 * - 响应拦截器统一解包 Result<T>：{ code, message, data }
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  withCredentials: true
})

const USER_STORAGE_KEY = 'scenic_user'

function clearSessionAndRedirect() {
  localStorage.removeItem(USER_STORAGE_KEY)
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && res.code === 200) {
      return res.data
    }

    // 兼容后端以 HTTP 200 返回业务 401 的情况
    if (res && res.code === 401) {
      clearSessionAndRedirect()
    }

    const message = res?.message || '请求失败'
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      clearSessionAndRedirect()
    }

    const message = error.response?.data?.message || error.message || '网络异常，请稍后重试'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
