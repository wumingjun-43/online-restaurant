<template>
  <div class="page-orders">
    <div class="order-tabs">
      <div
        v-for="(tab, index) in tabs"
        :key="tab.label"
        class="order-tab"
        :class="{ active: activeTab === index }"
        @click="activeTab = index; loadOrders()"
      >
        {{ tab.label }}
      </div>
    </div>

    <div class="order-list" v-if="orders.length > 0">
      <div v-for="order in orders" :key="order.id" class="order-item" @click="goDetail(order.orderNo)">
        <order-card :order="order" :show-actions="false" />
      </div>
    </div>

    <empty-state v-else :text="loading ? '加载中...' : '暂无订单'" :show-button="activeTab !== 0" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getOrderList } from '@/api/user.js'
import OrderCard from '@/components/OrderCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { ORDER_STATUS } from '@/utils/constants.js'

const router = useRouter()
const tabs = [
  { label: '全部', value: null },
  { label: '待支付', value: ORDER_STATUS.PENDING_PAYMENT },
  { label: '待接单', value: ORDER_STATUS.PENDING_CONFIRMATION },
  { label: '配送中', value: ORDER_STATUS.DELIVERING },
  { label: '已完成', value: ORDER_STATUS.COMPLETED },
  { label: '已取消', value: ORDER_STATUS.CANCELLED },
]
const activeTab = ref(0)
const orders = ref([])
const loading = ref(false)

async function loadOrders() {
  if (loading.value) return
  loading.value = true
  try {
    const params = {}
    if (tabs[activeTab.value].value !== null) params.orderStatus = tabs[activeTab.value].value
    const data = await getOrderList(params)
    orders.value = data?.records || data || []
  } catch (e) {
    console.error('加载订单失败:', e)
  } finally {
    loading.value = false
  }
}

function goDetail(orderNo) {
  router.push({ path: '/pages/order-detail/order-detail', query: { orderNo } })
}

onMounted(loadOrders)
</script>

<style lang="scss" scoped>
.page-orders { min-height: 100vh; background: #f5f5f5; }
.order-tabs { display: flex; background: #fff; padding: 10px 0; border-bottom: 1px solid #eee; overflow-x: auto; }
.order-tab {
  flex-shrink: 0; padding: 8px 20px; font-size: 14px; color: #666; margin: 0 4px;
  &.active { color: #1A56DB; font-weight: 600; border-bottom: 2px solid #1A56DB; }
}
.order-list { padding: 10px; }
.order-item { margin-bottom: 12px; cursor: pointer; }
</style>
