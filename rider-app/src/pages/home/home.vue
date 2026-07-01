<template>
  <div class="page-home">
    <div class="online-section card">
      <div class="online-header">
        <span class="online-title">配送状态</span>
        <OnlineToggle :is-online="isOnline" @toggle="toggleStatus" />
      </div>
      <span class="online-tip" v-if="!isOnline">点击切换上线，开始接收配送订单</span>
      <span class="online-tip online-tip-active" v-else>✅ 您已上线，正在等待新订单...</span>
    </div>

    <EarningsCard :total-income="todayIncome" :total-orders="todayOrders" period="今日" />

    <NewOrderPopup
      v-if="newOrder"
      :visible="showPopup"
      :order-no="newOrder.orderNo"
      :merchant-name="newOrder.merchantName"
      :total-amount="newOrder.totalAmount"
      :delivery-address="newOrder.deliveryAddress"
      @accept="acceptOrder"
      @reject="rejectOrder"
    />

    <div class="section" v-if="isOnline && pendingOrders.length > 0">
      <span class="section-title">待配送订单 ({{ pendingOrders.length }})</span>
      <div v-for="order in pendingOrders" :key="order.orderNo" class="order-item card" @click="goDetail(order.orderNo)">
        <span class="order-merchant">{{ order.merchantName }}</span>
        <span class="order-address text-ellipsis">{{ order.deliveryAddress }}</span>
        <span class="order-amount">¥{{ order.actualAmount }}</span>
      </div>
    </div>

    <div class="quick-actions card" v-if="isOnline">
      <span class="section-title">快捷操作</span>
      <div class="action-grid">
        <div class="action-item" @click="router.push('/pages/ongoing-orders/ongoing-orders')">
          <span class="action-icon">📦</span><span class="action-label">进行中订单</span>
        </div>
        <div class="action-item" @click="router.push('/pages/income/income')">
          <span class="action-icon">💰</span><span class="action-label">收入统计</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useRiderAuthStore } from '@/stores/auth.js'
import { toggleOnlineStatus, getPendingOrders } from '@/api/delivery.js'
import OnlineToggle from '@/components/OnlineToggle.vue'
import EarningsCard from '@/components/EarningsCard.vue'
import NewOrderPopup from '@/components/NewOrderPopup.vue'

const router = useRouter()
const auth = useRiderAuthStore()
const isOnline = ref(false)
const pendingOrders = ref([])
const todayIncome = ref('0.00')
const todayOrders = ref(0)
const newOrder = ref(null)
const showPopup = ref(false)

onMounted(() => {
  if (!auth.isLoggedIn()) router.push('/pages/login/login')
})

function toggleStatus() {
  isOnline.value = !isOnline.value
  toggleOnlineStatus(isOnline.value)
  uni.showToast({ title: isOnline.value ? '已上线，可接收订单' : '已下线' })
  if (isOnline.value) {
    loadPendingOrders()
    setTimeout(() => {
      newOrder.value = { orderNo: 'ORD20260630001', merchantName: '麦当劳（测试店）', totalAmount: '68.00', deliveryAddress: '朝阳区建国路88号' }
      showPopup.value = true
      startCountdown()
    }, 3000)
  }
}

async function loadPendingOrders() {
  try { pendingOrders.value = await getPendingOrders() } catch (e) { console.error(e) }
}

function acceptOrder() {
  showPopup.value = false
  uni.showToast({ title: '订单已接单', icon: 'success' })
  setTimeout(() => router.push({ path: '/pages/order-detail/order-detail', query: { orderNo: newOrder.value.orderNo } }), 1000)
}

function rejectOrder() { showPopup.value = false }

let countdownTimer = null
function startCountdown() {
  countdownTimer = setInterval(() => {
    if (--countdown.value <= 0) { clearInterval(countdownTimer); rejectOrder() }
  }, 1000)
}
</script>

<style lang="scss" scoped>
.page-home { min-height: 100vh; background: #f5f5f5; padding: 10px; }
.online-section { background: linear-gradient(135deg, #FF6B35, #FF8F5E); color: #fff; }
.online-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.online-title { font-size: 16px; font-weight: 700; color: #fff; }
.online-tip { font-size: 12px; opacity: 0.8; margin-top: 8px; display: block; }
.online-tip-active { opacity: 1; }
.section { padding: 16px; }
.section-title { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.order-item { padding: 14px; margin-bottom: 10px; cursor: pointer; }
.order-merchant { font-size: 14px; font-weight: 600; color: #333; display: block; }
.order-address { font-size: 12px; color: #666; margin-top: 4px; display: block; }
.order-amount { font-size: 18px; color: #FF6B35; font-weight: 700; margin-top: 6px; display: block; }
.quick-actions { padding: 16px; }
.action-grid { display: flex; gap: 16px; }
.action-item { flex: 1; text-align: center; padding: 20px 0; background: #f9f9f9; border-radius: 12px; cursor: pointer; }
.action-icon { font-size: 30px; display: block; margin-bottom: 8px; }
.action-label { font-size: 13px; color: #333; }
</style>
