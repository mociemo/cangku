// 使用模拟数据服务
import { mockApi } from './mockData.js'

export function login(username, password) {
  return mockApi.login(username, password)
}

export function fetchStores() {
  return mockApi.fetchStores()
}

export function fetchInventory(storeId) {
  return mockApi.fetchInventory(storeId)
}

export function adjustInventory(storeId, productId, delta) {
  return mockApi.adjustInventory(storeId, productId, delta)
}

// 如果将来需要连接真实API，可以在这里切换
// import axios from 'axios'

// const api = axios.create({
//   baseURL: 'http://localhost:8080/api'
// })

// export function login(username, password) {
//   return api.post('/auth/login', { username, password })
// }

// export function fetchStores() {
//   return api.get('/stores')
// }

// export function fetchInventory(storeId) {
//   return api.get(`/stores/${storeId}/inventory`)
// }

// export function adjustInventory(storeId, productId, delta) {
//   return api.post(`/stores/${storeId}/inventory/${productId}/adjust`, { delta })
// }

// export default api


