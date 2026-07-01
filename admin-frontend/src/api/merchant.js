/**
 * 商家管理 API
 */
import request from '@/utils/request'

/**
 * 获取商家列表（分页）
 * @param {Object} params - { currentPage, pageSize, keyword }
 */
export function getMerchantList(params) {
  return request.get('/admin/merchant', { params })
}

/**
 * 审核商家
 * @param {number} merchantId - 商家ID
 * @param {boolean} approved - true:通过 false:拒绝
 * @param {string} reason - 审核理由
 */
export function approveMerchant(merchantId, approved, reason) {
  return request.put(`/admin/merchant/${merchantId}/approve`, null, {
    params: { approved, reason: reason || '' },
  })
}
