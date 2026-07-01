<template>
  <div class="page-cart">
    <div class="cart-header">
      <span class="cart-count">{{ totalCount }}件商品</span>
      <span class="clear-btn" @click="handleClearCart">清空</span>
    </div>

    <div class="cart-list" v-if="!loading">
      <empty-state v-if="items.length === 0" text="购物车空空如也" :show-button="true" button-text="去逛逛" @action="router.push('/pages/index/index')" />
      <div v-for="item in items" :key="item.id" class="cart-item card">
        <div class="item-info">
          <span class="item-name">{{ item.menuItemName }}</span>
          <span class="item-spec" v-if="item.specNames">{{ item.specNames }}</span>
          <span class="item-remark" v-if="item.remark">备注: {{ item.remark }}</span>
        </div>
        <div class="item-right">
          <span class="item-price">¥{{ item.price }}</span>
          <div class="qty-control">
            <span class="qty-btn" :class="{ disabled: item.quantity <= 1 }" @click="updateQty(item.id, -1)">−</span>
            <span class="qty-value">{{ item.quantity }}</span>
            <span class="qty-btn" @click="updateQty(item.id, 1)">+</span>
          </div>
        </div>
        <span class="item-delete" @click="handleRemove(item.id)">×</span>
      </div>
    </div>

    <div class="cart-footer" v-if="items.length > 0">
      <div class="footer-left">
        <span class="total-label">合计</span>
        <span class="total-amount">¥{{ totalAmount }}</span>
      </div>
      <div class="checkout-btn" @click="goToCheckout">去结算</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getCartList, updateCartQuantity, removeCartItem, clearCart as clearCartApi } from '@/api/user.js'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const items = ref([])
const loading = ref(true)

const totalAmount = computed(() => items.value.reduce((sum, i) => sum + (i.price * i.quantity), 0).toFixed(2))
const totalCount = computed(() => items.value.reduce((sum, i) => sum + i.quantity, 0))

onMounted(loadCart)

async function loadCart() {
  loading.value = true
  try { items.value = await getCartList() } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function updateQty(id, delta) {
  const item = items.value.find(i => i.id === id)
  if (!item) return
  const newQty = item.quantity + delta
  if (newQty <= 0) await removeCartItem(id)
  else await updateCartQuantity(id, newQty)
  await loadCart()
}

async function handleRemove(id) {
  if (confirm('确定删除该商品吗？')) { await removeCartItem(id); await loadCart() }
}

async function handleClearCart() {
  if (confirm('确定清空购物车吗？')) { await clearCartApi(); await loadCart() }
}

function goToCheckout() { router.push('/pages/order-confirm/order-confirm') }
</script>

<style lang="scss" scoped>
.page-cart { min-height: 100vh; background: #f5f5f5; padding-bottom: 100px; }
.cart-header { display: flex; justify-content: space-between; align-items: center; padding: 16px; background: #fff; }
.cart-count { font-size: 14px; color: #333; }
.clear-btn { font-size: 13px; color: #1A56DB; cursor: pointer; }
.cart-item { display: flex; align-items: center; padding: 16px; margin: 10px; position: relative; }
.item-info { flex: 1; min-width: 0; }
.item-name { font-size: 14px; font-weight: 600; color: #333; display: block; }
.item-spec { font-size: 11px; color: #999; margin-top: 2px; display: block; }
.item-remark { font-size: 11px; color: #FF6B35; margin-top: 2px; display: block; }
.item-right { display: flex; flex-direction: column; align-items: flex-end; gap: 8px; }
.item-price { font-size: 20px; font-weight: bold; color: #FF6B35; }
.qty-control { display: flex; align-items: center; gap: 10px; }
.qty-btn { width: 28px; height: 28px; border: 1px solid #ddd; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 18px; color: #666; cursor: pointer;
  &.disabled { opacity: 0.3; }
}
.qty-value { font-size: 18px; font-weight: 600; min-width: 20px; text-align: center; }
.item-delete { position: absolute; right: 12px; top: 12px; font-size: 20px; color: #ccc; cursor: pointer; }
.cart-footer {
  position: fixed; bottom: 50px; left: 50%; transform: translateX(-50%); width: 100%; max-width: 480px;
  display: flex; justify-content: space-between; align-items: center; padding: 12px 20px; background: #fff;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.08);
}
.total-label { font-size: 12px; color: #666; margin-right: 4px; }
.total-amount { font-size: 22px; font-weight: bold; color: #FF6B35; }
.checkout-btn { background: linear-gradient(135deg, #1A56DB, #4A7AF2); color: #fff; padding: 10px 30px; border-radius: 20px; font-size: 14px; font-weight: 600; cursor: pointer; }
</style>
