/**
 * 用户端 API
 * 需要用户登录后访问的接口
 */
import { get, post, put, del } from '@/utils/request.js'

// ==================== 认证 ====================

/**
 * 用户注册
 */
export function register(data) {
  return post('/user/register', data)
}

/**
 * 用户登录
 */
export function login(data) {
  return post('/user/login', data, { requireAuth: false })
}

/**
 * 获取用户信息
 */
export function getUserInfo() {
  return get('/user/info')
}

/**
 * 更新用户信息
 */
export function updateUser(data) {
  return put('/user/update', data)
}

/**
 * 发送短信验证码
 */
export function sendVerificationCode(phone) {
  return post('/user/send-code', {}, { params: { phone } })
}

// ==================== 地址 ====================

/**
 * 获取地址列表
 */
export function getAddressList() {
  return get('/user/address')
}

/**
 * 新增地址
 */
export function addAddress(data) {
  return post('/user/address', data)
}

/**
 * 更新地址
 */
export function updateAddress(id, data) {
  return put(`/user/address/${id}`, data)
}

/**
 * 删除地址
 */
export function deleteAddress(id) {
  return del(`/user/address/${id}`)
}

/**
 * 设置默认地址
 */
export function setDefaultAddress(id) {
  return put(`/user/address/${id}/default`)
}

/**
 * 获取默认地址
 */
export function getDefaultAddress() {
  return get('/user/address/default')
}

// ==================== 购物车 ====================

/**
 * 添加商品到购物车
 */
export function addToCart(data) {
  return post('/user/cart', data)
}

/**
 * 获取购物车列表
 */
export function getCartList() {
  return get('/user/cart')
}

/**
 * 更新购物车数量
 */
export function updateCartQuantity(id, quantity) {
  return put(`/user/cart/${id}`, {}, { params: { quantity } })
}

/**
 * 删除购物车项
 */
export function removeCartItem(id) {
  return del(`/user/cart/${id}`)
}

/**
 * 清空购物车
 */
export function clearCart() {
  return del('/user/cart/clear')
}

// ==================== 订单 ====================

/**
 * 创建订单
 */
export function createOrder(data) {
  return post('/user/order', data)
}

/**
 * 获取订单列表
 */
export function getOrderList(params) {
  return get('/user/order', params)
}

/**
 * 获取订单详情
 */
export function getOrderDetail(orderNo) {
  return get(`/user/order/${orderNo}`)
}

/**
 * 取消订单
 */
export function cancelOrder(orderNo, reason) {
  return put(`/user/order/${orderNo}/cancel`, {}, { params: { reason } })
}

/**
 * 确认收货
 */
export function confirmReceipt(orderNo) {
  return put(`/user/order/${orderNo}/confirm`)
}

/**
 * 支付订单
 */
export function payOrder(orderNo, paymentMethod) {
  return post(`/user/order/${orderNo}/pay`, {}, { params: { paymentMethod } })
}

/**
 * 查询订单状态
 */
export function getOrderStatus(orderNo) {
  return get(`/user/order/${orderNo}/status`)
}

// ==================== 收藏 ====================

/**
 * 获取收藏列表
 */
export function getFavoriteList() {
  return get('/user/favorite')
}

/**
 * 添加收藏
 */
export function addFavorite(merchantId, menuItemId = 0) {
  return post('/user/favorite', {}, { params: { merchantId, menuItemId } })
}

/**
 * 取消收藏
 */
export function removeFavorite(merchantId, menuItemId = 0) {
  return del('/user/favorite', {}, { params: { merchantId, menuItemId } })
}

/**
 * 检查是否已收藏
 */
export function checkFavorite(merchantId) {
  return get('/user/favorite/check', { merchantId })
}

// ==================== 搜索 ====================

/**
 * 搜索菜品
 */
export function searchItems(params) {
  return get('/user/search', params)
}

// ==================== 评价 ====================

/**
 * 提交评价
 */
export function submitReview(data) {
  return post('/user/review', data)
}

/**
 * 获取商家评价列表
 */
export function getReviews(merchantId, currentPage = 1, pageSize = 10) {
  return get('/user/review', { merchantId, currentPage, pageSize })
}

// ==================== 优惠券 ====================

/**
 * 获取可用优惠券列表
 */
export function getCouponList() {
  return get('/user/coupon')
}

/**
 * 领取优惠券
 */
export function claimCoupon(id) {
  return post(`/user/coupon/claim/${id}`)
}
