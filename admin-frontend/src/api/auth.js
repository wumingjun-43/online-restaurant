/**
 * 管理员认证 API
 * 封装登录、获取信息、登出等接口调用
 */
import request from '@/utils/request'

/**
 * 管理员登录
 * @param {Object} data - { username, password }
 * @returns {Promise} 返回登录响应数据
 */
export function login(data) {
  return request.post('/admin/auth/login', data)
}

/**
 * 获取当前管理员信息
 * @returns {Promise} 返回管理员信息
 */
export function getAdminInfo() {
  return request.get('/admin/auth/info')
}

/**
 * 管理员登出
 * @returns {Promise}
 */
export function logout() {
  return request.post('/admin/auth/logout')
}
