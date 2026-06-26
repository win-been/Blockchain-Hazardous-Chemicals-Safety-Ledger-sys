import axios from 'axios'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import router from '../router'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' }
})

const authExpiredError = { code: 401, silent: true, message: '登录状态已失效，请重新登录' }

const handleAuthExpired = () => {
  const userStore = useUserStore()
  userStore.logout()
  if (router.currentRoute.value.path !== '/login') {
    router.replace('/login').catch(() => {})
  }
  return authExpiredError
}

api.interceptors.request.use((config) => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

api.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code && res.code !== 200) {
      if (res.code === 401) {
        return Promise.reject(handleAuthExpired())
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    if (status === 401 || error.response?.data?.code === 401) {
      return Promise.reject(handleAuthExpired())
    }
    const message = error.response?.data?.message || '网络连接失败'
    ElMessage.error(message)
    return Promise.reject({ code: status, message })
  }
)

export const userLogin = (data) => api.post('/user/login', data)
export const createProduct = (data) => api.post('/trace/create', data)
export const addTraceInfo = (data) => api.post('/trace/add', data)
export const queryTrace = (productId) => api.get(`/trace/query/${encodeURIComponent(String(productId).trim())}`)
export const getProductList = (params) => api.get('/trace/list', { params })
export const getStats = () => api.get('/trace/stats')

export default api
