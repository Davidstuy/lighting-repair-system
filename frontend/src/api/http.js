import axios from 'axios'
import { ElMessage } from 'element-plus'
import { showToast } from 'vant'
import router from '../router'
import { useUserStore } from '../store/user'

const http = axios.create({ baseURL: '/api', timeout: 10000 })

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.satoken = token
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body.code !== 0) {
      notifyError(body.message)
      return Promise.reject(new Error(body.message))
    }
    return body.data
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      useUserStore().logout()
      router.push('/')
    }
    notifyError('网络错误')
    return Promise.reject(error)
  }
)

function notifyError(message) {
  if (router.currentRoute.value.path.startsWith('/h5')) {
    showToast(message)
  } else {
    ElMessage.error(message)
  }
}

export default http
