/**
 * 用户状态管理（Pinia Store）
 * 存储管理员登录信息、Token 等全局状态
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 管理员 Token
  const token = ref(localStorage.getItem('admin_token') || '')
  // 管理员用户名
  const username = ref(localStorage.getItem('admin_username') || '')
  // 管理员真实姓名
  const realName = ref(localStorage.getItem('admin_realname') || '')
  // 角色 ID
  const roleId = ref(Number(localStorage.getItem('admin_roleid')) || 0)

  /**
   * 设置登录信息（登录成功后调用）
   */
  function setLoginInfo(data) {
    token.value = data.token
    username.value = data.username
    realName.value = data.realName
    roleId.value = data.roleId || 0

    // 持久化到 localStorage
    localStorage.setItem('admin_token', data.token)
    localStorage.setItem('admin_username', data.username)
    localStorage.setItem('admin_realname', data.realName)
    localStorage.setItem('admin_roleid', String(data.roleId || 0))
  }

  /**
   * 清除登录信息（登出时调用）
   */
  function clearLoginInfo() {
    token.value = ''
    username.value = ''
    realName.value = ''
    roleId.value = 0
    localStorage.removeItem('admin_token')
    localStorage.removeItem('admin_username')
    localStorage.removeItem('admin_realname')
    localStorage.removeItem('admin_roleid')
  }

  return {
    token,
    username,
    realName,
    roleId,
    setLoginInfo,
    clearLoginInfo,
  }
})
