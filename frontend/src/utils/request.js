import axios from 'axios'
import store from '../store'
import router from '../router'
import { Message } from 'element-ui'

const request = axios.create({ baseURL: '/api', timeout: 300000 })

request.interceptors.request.use(config => {
  if (store.state.token) config.headers.Authorization = 'Bearer ' + store.state.token
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      Message.error(res.message || '请求失败')
      return Promise.reject(res)
    }
    return res
  },
  error => {
    if (error.response && error.response.status === 401) {
      store.commit('LOGOUT')
      router.push('/login')
      Message.error('登录已过期，请重新登录')
    }
    return Promise.reject(error)
  }
)

export default request
