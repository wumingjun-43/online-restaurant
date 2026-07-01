<template>
  <div class="page-delivery">
    <div class="steps">
      <div class="step-item" :class="{ active: step >= 0 }">
        <div class="step-num">1</div><span class="step-label">接单</span>
      </div>
      <div class="step-line" :class="{ active: step >= 1 }" />
      <div class="step-item" :class="{ active: step >= 1 }">
        <div class="step-num">2</div><span class="step-label">到店</span>
      </div>
      <div class="step-line" :class="{ active: step >= 2 }" />
      <div class="step-item" :class="{ active: step >= 2 }">
        <div class="step-num">3</div><span class="step-label">送达</span>
      </div>
    </div>

    <div class="section card">
      <span class="section-title">订单信息</span>
      <div class="info-row"><span>订单编号</span><span>{{ orderNo }}</span></div>
      <div class="info-row"><span>商家</span><span class="highlight">{{ order?.merchantName || '加载中...' }}</span></div>
      <div class="info-row"><span>金额</span><span class="amount">¥{{ order?.actualAmount || '0.00' }}</span></div>
    </div>

    <div class="section card">
      <span class="section-title">商家信息</span>
      <span class="merchant-name">{{ order?.merchantName || '加载中...' }}</span>
      <span class="merchant-address text-ellipsis">{{ order?.merchantAddress || '加载中...' }}</span>
      <div class="merchant-actions">
        <div class="map-btn" @click="navigateToMerchant">🗺 导航到店</div>
        <div class="call-btn" @click="callMerchant">📞 联系商家</div>
      </div>
    </div>

    <div class="section card">
      <span class="section-title">用户信息</span>
      <span class="user-name">{{ order?.receiverName || '张先生' }} {{ order?.receiverPhone || '****1234' }}</span>
      <span class="user-address text-ellipsis">{{ order?.deliveryAddress || '加载中...' }}</span>
      <div class="user-actions">
        <div class="call-btn" @click="callUser">📞 联系用户</div>
        <div class="map-btn" @click="navigateToUser">🗺 导航送达</div>
      </div>
    </div>

    <div class="action-buttons" v-if="step === 0">
      <div class="action-btn accept-btn" @click="handleAccept">确认接单</div>
    </div>
    <div class="action-buttons" v-if="step === 1">
      <div class="action-btn arrive-btn" @click="handleArrive">到达商家</div>
    </div>
    <div class="action-buttons" v-if="step === 2">
      <div class="action-btn complete-btn" @click="handleComplete">确认送达</div>
    </div>
    <div class="action-buttons" v-if="step === 3">
      <span class="done-text">✅ 配送已完成</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { acceptOrder, arriveAtMerchant, completeDelivery } from '@/api/delivery.js'

const route = useRoute()
const router = useRouter()
const orderNo = ref(route.query.orderNo || '')
const order = ref(null)
const step = ref(0)

onMounted(() => {
  if (route.query.orderNo) orderNo.value = route.query.orderNo
})

async function handleAccept() {
  try { await acceptOrder(orderNo.value); step.value = 1; uni.showToast({ title: '已接单', icon: 'success' }) }
  catch (e) { console.error(e) }
}

async function handleArrive() {
  try { await arriveAtMerchant(orderNo.value); step.value = 2; uni.showToast({ title: '已到达商家', icon: 'success' }) }
  catch (e) { console.error(e) }
}

async function handleComplete() {
  if (!confirm('确认已将餐品送达用户手中？')) return
  try {
    await completeDelivery(orderNo.value); step.value = 3
    uni.showToast({ title: '配送完成', icon: 'success' })
    setTimeout(() => router.back(), 1000)
  } catch (e) { console.error(e) }
}

function navigateToMerchant() {
  if (order.value?.merchantLatitude) uni.openLocation({ latitude: order.value.merchantLatitude, longitude: order.value.merchantLongitude, name: order.value.merchantName, address: order.value.merchantAddress })
  else alert('请先获取订单详情')
}

function callUser() {
  if (order.value?.receiverPhone) window.location.href = `tel:${order.value.receiverPhone}`
}

function callMerchant() { uni.makePhoneCall({ phoneNumber: '10086' }) }
</script>

<style lang="scss" scoped>
.page-delivery { min-height: 100vh; background: #f5f5f5; padding: 10px; padding-bottom: 20px; }
.steps { display: flex; align-items: center; justify-content: center; background: #fff; padding: 20px 0; margin-bottom: 10px; }
.step-item { display: flex; flex-direction: column; align-items: center; }
.step-num { width: 30px; height: 30px; border-radius: 50%; border: 1px solid #ddd; display: flex; align-items: center; justify-content: center; font-size: 12px; color: #999; margin-bottom: 4px;
  &.active { border-color: #FF6B35; background: #FF6B35; color: #fff; }
}
.step-label { font-size: 11px; color: #999; }
.step-item.active .step-label { color: #FF6B35; }
.step-line { width: 50px; height: 1px; background: #ddd; margin: 0 10px; margin-bottom: 24px;
  &.active { background: #FF6B35; }
}
.section { padding: 16px; margin-bottom: 10px; }
.section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.info-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 13px; color: #666; border-bottom: 1px solid #f5f5f5; }
.highlight { color: #333; font-weight: 600; }
.amount { color: #FF6B35; font-weight: 700; font-size: 16px; }
.merchant-name { font-size: 15px; font-weight: 600; color: #333; display: block; }
.merchant-address { font-size: 12px; color: #666; margin-top: 4px; display: block; }
.user-name { font-size: 14px; color: #333; display: block; margin-bottom: 6px; }
.user-address { font-size: 12px; color: #666; display: block; margin-bottom: 12px; }
.merchant-actions, .user-actions { display: flex; gap: 10px; }
.map-btn, .call-btn { flex: 1; text-align: center; padding: 10px 0; border-radius: 8px; font-size: 13px; border: 1px solid #FF6B35; color: #FF6B35; background: #fff; cursor: pointer; }
.action-buttons { padding: 0 10px; margin-top: 10px; }
.action-btn { width: 100%; text-align: center; padding: 16px 0; border-radius: 20px; font-size: 16px; font-weight: 600; color: #fff; cursor: pointer; }
.accept-btn { background: #FF6B35; }
.arrive-btn { background: #1A56DB; }
.complete-btn { background: #28A745; }
.done-text { text-align: center; color: #28A745; font-size: 16px; font-weight: 600; }
</style>
