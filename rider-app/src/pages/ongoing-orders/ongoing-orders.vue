<template>
  <div class="page-ongoing">
    <div class="order-list" v-if="!loading">
      <div v-if="orders.length === 0" class="empty-text">暂无进行中的订单</div>
      <div v-for="order in orders" :key="order.orderNo" class="order-item card" @click="goDetail(order.orderNo)">
        <div class="order-top">
          <span class="order-no">{{ order.orderNo }}</span>
          <span class="order-status">{{ statusText(order.orderStatus) }}</span>
        </div>
        <span class="order-merchant">{{ order.merchantName }}</span>
        <span class="order-address text-ellipsis">{{ order.deliveryAddress }}</span>
        <div class="order-bottom">
          <span class="order-amount">¥{{ order.actualAmount }}</span>
          <span class="order-time">{{ order.createTime }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOngoingOrders } from '@/api/delivery.js'
import { ORDER_STATUS_TEXT } from '@/utils/constants.js'

const router = useRouter()
const orders = ref([])
const loading = ref(true)

onMounted(async () => {
  try { orders.value = await getOngoingOrders() } catch (e) { console.error(e) }
  finally { loading.value = false }
})

function goDetail(orderNo) { router.push({ path: '/pages/order-detail/order-detail', query: { orderNo } }) }
function statusText(code) { return ORDER_STATUS_TEXT[code] || '未知' }
</script>

<style lang="scss" scoped>
.page-ongoing { min-height: 100vh; background: #f5f5f5; padding: 10px; }
.order-item { padding: 14px; margin-bottom: 10px; cursor: pointer; }
.order-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.order-no { font-size: 12px; color: #999; }
.order-status { font-size: 11px; padding: 2px 10px; border-radius: 10px; background: #FFF3E0; color: #FF6B35; }
.order-merchant { font-size: 15px; font-weight: 600; color: #333; display: block; }
.order-address { font-size: 12px; color: #666; margin-top: 4px; display: block; }
.order-bottom { display: flex; justify-content: space-between; align-items: center; margin-top: 12px; padding-top: 12px; border-top: 1px solid #f0f0f0; }
.order-amount { font-size: 18px; font-weight: 700; color: #FF6B35; }
.order-time { font-size: 11px; color: #999; }
.empty-text { text-align: center; padding: 80px; color: #999; }
</style>
