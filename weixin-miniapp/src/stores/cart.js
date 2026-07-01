/**
 * 购物车状态管理（H5 版本）
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCartList, addToCart: addToCartApi, updateCartQuantity: updateQtyApi, removeCartItem: removeCartItemApi, clearCart: clearCartApi } from '@/api/user.js'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const loading = ref(false)

  const totalAmount = computed(() => items.value.reduce((sum, i) => sum + ((i.price || 0) * (i.quantity || 1)), 0))
  const totalCount = computed(() => items.value.reduce((sum, i) => sum + (i.quantity || 0), 0))
  const isEmpty = computed(() => items.value.length === 0)

  async function loadCart() {
    loading.value = true
    try { items.value = await getCartList() } catch (e) { console.error(e) }
    finally { loading.value = false }
  }

  async function addItem(data) { await addToCartApi(data); await loadCart() }
  async function updateQuantity(id, quantity) {
    if (quantity <= 0) await removeItem(id)
    else await updateQtyApi(id, quantity)
    await loadCart()
  }
  async function removeItem(id) { await removeCartItemApi(id); await loadCart() }
  async function clear() { await clearCartApi(); items.value = [] }

  return { items, loading, totalAmount, totalCount, isEmpty, loadCart, addItem, updateQuantity, removeItem, clear }
})
