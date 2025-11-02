import axios from 'axios'
import { getToken, logout } from './auth'

const http = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 20000,
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = 'Bearer ' + token
  }
  return config
})

http.interceptors.response.use(
  (res) => res,
  (err) => {
    const status = err?.response?.status
    if (status === 401) {
      logout()
      window.location.href = '/login'
    }
    return Promise.reject(err)
  }
)

export default http


