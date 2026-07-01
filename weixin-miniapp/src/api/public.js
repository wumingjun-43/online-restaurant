/**
 * 公开接口 API
 * 不需要登录即可访问的接口
 */
import { get } from '@/utils/request.js'

/**
 * 获取首页推荐数据（轮播图、热门商家、热门菜品）
 */
export function getDashboard() {
  return get('/public/dashboard')
}

/**
 * 获取商家列表
 */
export function getMerchants() {
  return get('/public/merchants')
}

/**
 * 获取推荐菜品
 */
export function getRecommendedItems() {
  return get('/public/recommended-items')
}

/**
 * 获取热门菜品
 * @param {number} limit - 返回数量
 */
export function getHotItems(limit = 10) {
  return get('/public/hot-items', { limit })
}

/**
 * 获取商家详情
 * @param {number} id - 商家ID
 */
export function getMerchantDetail(id) {
  return get(`/merchant/${id}/detail`)
}
