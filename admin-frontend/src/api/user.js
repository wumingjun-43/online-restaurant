/**
 * 用户管理 API
 */
import request from '@/utils/request'

/**
 * 获取用户列表（分页）
 * @param {Object} params - { currentPage, pageSize, keyword }
 */
export function getUserList(params) {
  return request.get('/admin/user', { params })
}

/**
 * 禁用/启用用户
 * @param {number} userId - 用户ID
 * @param {boolean} enabled - true:启用 false:禁用
 */
export function toggleUserStatus(userId, enabled) {
  return request.put(`/admin/user/${userId}/status`, null, { params: { enabled } })
}
