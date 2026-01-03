import axios from 'axios'

const service = axios.create({
  baseURL: '/api', // Proxy will handle this
  timeout: 10000
})

service.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

export default service
