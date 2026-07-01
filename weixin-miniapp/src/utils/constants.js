/**
 * 常量定义（H5 版本）
 */
export const BASE_URL = '/api'

export const PRIMARY_COLOR = '#1A56DB'
export const ACCENT_COLOR = '#FF6B35'
export const SUCCESS_COLOR = '#28A745'
export const WARNING_COLOR = '#FFC107'
export const DANGER_COLOR = '#DC3545'

export const ORDER_STATUS = {
  PENDING_PAYMENT: 0,
  PENDING_CONFIRMATION: 1,
  MAKING: 2,
  PICKUP_READY: 3,
  DELIVERING: 4,
  COMPLETED: 5,
  CANCELLED: 6,
}

export const ORDER_STATUS_TEXT = {
  0: '待支付', 1: '待确认', 2: '制作中',
  3: '待取餐', 4: '配送中', 5: '已完成', 6: '已取消',
}

export const REVIEW_TAGS = ['味道好', '配送快', '包装好', '性价比高', '分量足']
export const SEARCH_HISTORY_MAX = 10
export const REVIEW_IMAGE_MAX = 3
export const PAYMENT_TIMEOUT_MINUTES = 15
