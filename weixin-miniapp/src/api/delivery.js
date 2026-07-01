/**
 * 骑手端 API（供骑手端小程序使用）
 */
import { get, post, put } from '@/utils/request.js'

/**
 * 骑手登录
 */
export function riderLogin(data) {
  return post('/delivery/login', data, { requireAuth: false })
}

/**
 * 获取待配送订单
 */
export function getPendingOrders() {
  return get('/delivery/orders/pending')
}

/**
 * 获取进行中订单
 */
export function getOngoingOrders() {
  return get('/delivery/orders/ongoing')
}

/**
 * 接单
 */
export function acceptOrder(orderNo) {
  return put(`/delivery/order/${orderNo}/accept`)
}

/**
 * 到达商家
 */
export function arriveAtMerchant(orderNo) {
  return put(`/delivery/order/${orderNo}/arrive`)
}

/**
 * 完成配送
 */
export function completeDelivery(orderNo) {
  return put(`/delivery/order/${orderNo}/complete`)
}

/**
 * 更新位置
 */
export function updateLocation(latitude, longitude) {
  return put('/delivery/rider/location', { latitude, longitude })
}

/**
 * 切换在线状态
 */
export function toggleOnlineStatus(online) {
  return put('/delivery/rider/status', {}, { params: { online } })
}

/**
 * 获取收入统计
 */
export function getIncomeStatistics(params) {
  return get('/delivery/statistics/income', params)
}
