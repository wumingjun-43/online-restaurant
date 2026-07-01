/**
 * 订单状态管理（H5 版本）
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getOrderList, getOrderDetail, createOrder, cancelOrder } from '@/api/user.js'

export const useOrderStore = defineStore('order', () => {
  const orderList = ref([])
  const currentOrder = ref(null)
  const loading = ref(false)

  async function fetchOrderList(params = {}) {
    loading.value = true
    try {
      const data = await getOrderList(params)
      orderList.value = data?.records || data || []
      return orderList.value
    } catch (e) { console.error(e); return [] }
    finally { loading.value = false }
  }

  async function fetchOrderDetail(orderNo) {
    loading.value = true
    try {
      const data = await getOrderDetail(orderNo)
      currentOrder.value = data
      return data
    } catch (e) { console.error(e); return null }
    finally { loading.value = false }
  }

  async function create(data) { return await createOrder(data) }
  async function cancel(orderNo, reason) { await cancelOrder(orderNo, reason) }

  return { orderList, currentOrder, loading, fetchOrderList, fetchOrderDetail, create, cancel }
})
