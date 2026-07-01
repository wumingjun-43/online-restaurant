/**
 * 骑手端认证状态管理（H5 版本）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { riderLogin as riderLoginApi } from '@/api/delivery.js'

export const useRiderAuthStore = defineStore('riderAuth', () => {
  const token = ref(localStorage.getItem('rider_token') || sessionStorage.getItem('rider_token') || '')
  const riderId = ref(localStorage.getItem('rider_id') ? Number(localStorage.getItem('rider_id')) : null)
  const riderInfo = ref(null)
  const isOnline = ref(false)

  const isLoggedIn = () => !!token.value && !!riderId.value

  async function login(phone, password) {
    const data = await riderLoginApi({ phone, password })
    token.value = data.token
    riderId.value = data.userId
    localStorage.setItem('rider_token', data.token)
    sessionStorage.setItem('rider_token', data.token)
    localStorage.setItem('rider_id', String(data.userId))
    sessionStorage.setItem('rider_id', String(data.userId))
    return data
  }

  function logout() {
    token.value = ''
    riderId.value = null
    riderInfo.value = null
    isOnline.value = false
    localStorage.removeItem('rider_token')
    sessionStorage.removeItem('rider_token')
    localStorage.removeItem('rider_id')
    sessionStorage.removeItem('rider_id')
  }

  return { token, riderId, riderInfo, isOnline, isLoggedIn, login, logout }
})
