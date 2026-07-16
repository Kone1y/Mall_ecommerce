import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const appRequest = axios.create({ baseURL: '/app-api', timeout: 10000 })
const adminRequest = axios.create({ baseURL: '/admin-api', timeout: 10000 })

function setupInterceptors(instance) {
  instance.interceptors.request.use(config => {
    const token = localStorage.getItem('token')
    if (token) config.headers.Authorization = `Bearer ${token}`
    return config
  })
  instance.interceptors.response.use(
    response => {
      const res = response.data
      if (res.code === 200) return res
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    },
    error => {
      if (error.response?.status === 401) {
        localStorage.removeItem('token')
        router.push('/login')
      }
      ElMessage.error(error.response?.data?.message || '网络错误')
      return Promise.reject(error)
    }
  )
}

setupInterceptors(appRequest)
setupInterceptors(adminRequest)

export { appRequest, adminRequest }
