/**
 * 骑手端 API（H5 版本）
 */
import { get, post, put } from '@/utils/request.js'

export function riderLogin(data) {
  return post('/delivery/login', data, { requireAuth: false })
}
export function getPendingOrders() { return get('/delivery/orders/pending') }
export function getOngoingOrders() { return get('/delivery/orders/ongoing') }
export function acceptOrder(orderNo) { return put(`/delivery/order/${orderNo}/accept`) }
export function arriveAtMerchant(orderNo) { return put(`/delivery/order/${orderNo}/arrive`) }
export function completeDelivery(orderNo) { return put(`/delivery/order/${orderNo}/complete`) }
export function updateLocation(latitude, longitude) { return put('/delivery/rider/location', { latitude, longitude }) }
export function toggleOnlineStatus(online) { return put('/delivery/rider/status', {}, { params: { online } }) }
export function getIncomeStatistics(params) { return get('/delivery/statistics/income', params) }
