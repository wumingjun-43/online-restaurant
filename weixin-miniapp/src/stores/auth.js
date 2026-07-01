/**
 * 认证状态管理（H5 版本）
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo as getUserInfoApi } from '@/api/user.js'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(sessionStorage.getItem('user_token') || localStorage.getItem('user_token') || '')
  const userId = ref(sessionStorage.getItem('user_id') || localStorage.getItem('user_id') || '')
  const userInfo = ref(sessionStorage.getItem('user_info') ? JSON.parse(sessionStorage.getItem('user_info')) : localStorage.getItem('user_info') ? JSON.parse(localStorage.getItem('user_info')) : null)

  const isLoggedIn = computed(() => !!token.value && !!userId.value)

  async function login(phone, password) {
    const data = await loginApi({ phone, password })
    token.value = data.token
    userId.value = data.userId
    userInfo.value = null
    sessionStorage.setItem('user_token', data.token)
    localStorage.setItem('user_token', data.token)
    sessionStorage.setItem('user_id', String(data.userId))
    localStorage.setItem('user_id', String(data.userId))
    return data
  }

  async function fetchUserInfo() {
    const data = await getUserInfoApi()
    userInfo.value = data
    sessionStorage.setItem('user_info', JSON.stringify(data))
    localStorage.setItem('user_info', JSON.stringify(data))
    return data
  }

  function logout() {
    token.value = ''
    userId.value = ''
    userInfo.value = null
    sessionStorage.removeItem('user_token')
    localStorage.removeItem('user_token')
    sessionStorage.removeItem('user_id')
    localStorage.removeItem('user_id')
    sessionStorage.removeItem('user_info')
    localStorage.removeItem('user_info')
  }

  return { token, userId, userInfo, isLoggedIn, login, fetchUserInfo, logout }
})
