<template>
  <div class="page-order-detail" v-if="order">
    <div class="status-card">
      <span class="status-text">{{ ORDER_STATUS_TEXT[order.orderStatus] || '未知状态' }}</span>
      <span class="status-desc" v-if="currentStep < 5">{{ statusSteps[currentStep]?.desc || '' }}</span>
    </div>

    <div class="steps">
      <div v-for="step in statusSteps" :key="step.key" class="step-item" :class="{ active: step.key <= currentStep }">
        <div class="step-circle" :class="{ active: step.key <= currentStep }">
          <span v-if="step.key < currentStep">✓</span><span v-else>{{ step.key + 1 }}</span>
        </div>
        <span class="step-label">{{ step.label }}</span>
      </div>
    </div>

    <div class="section card" v-if="order.riderInfo">
      <span class="section-title">配送信息</span>
      <div class="rider-info">
        <span class="rider-name">{{ order.riderInfo.realName || '骑手' }}</span>
        <div class="contact-btn" @click="contactRider">📞 联系骑手</div>
      </div>
    </div>

    <div class="section card">
      <span class="section-title">订单信息</span>
      <div class="info-row"><span>订单编号</span><span>{{ order.orderNo }}</span></div>
      <div class="info-row"><span>商家</span><span>{{ order.merchantName }}</span></div>
      <div class="info-row"><span>收货地址</span><span>{{ order.deliveryAddress }}</span></div>
      <div class="info-row"><span>收货人</span><span>{{ order.receiverName }} {{ order.receiverPhone }}</span></div>
      <div class="info-row"><span>下单时间</span><span>{{ order.createTime }}</span></div>
      <div class="info-row" v-if="order.remark"><span>备注</span><span>{{ order.remark }}</span></div>
    </div>

    <div class="section card">
      <span class="section-title">商品明细</span>
      <div v-for="item in (order.items || [])" :key="item.id" class="item-row">
        <span class="item-name">{{ item.menuItemName }}</span>
        <span class="item-qty">x{{ item.quantity }}</span>
        <span class="item-price">¥{{ item.price }}</span>
      </div>
    </div>

    <div class="section card">
      <span class="section-title">费用明细</span>
      <div class="info-row"><span>商品总价</span><span>¥{{ order.totalAmount }}</span></div>
      <div class="info-row"><span>配送费</span><span>¥{{ order.deliveryFee }}</span></div>
      <div class="info-row total-row"><span>实付金额</span><span class="total-amount">¥{{ order.actualAmount }}</span></div>
    </div>

    <div class="actions" v-if="order.orderStatus === 0 || order.orderStatus === 1">
      <div class="action-btn cancel" @click="handleCancel">取消订单</div>
    </div>
    <div class="actions" v-if="order.orderStatus === 4">
      <div class="action-btn confirm" @click="handleConfirm">确认收货</div>
    </div>
    <div class="actions" v-if="order.orderStatus === 5">
      <div class="action-btn review" @click="goReview">评价订单</div>
    </div>
  </div>
  <div class="page-order-detail" v-else>
    <div style="padding: 80px; text-align: center; color: #999;">加载中...</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getOrderDetail, cancelOrder, confirmReceipt } from '@/api/user.js'
import { ORDER_STATUS_TEXT } from '@/utils/constants.js'

const route = useRoute()
const router = useRouter()
const orderNo = ref(route.query.orderNo || '')
const order = ref(null)
const loading = ref(true)

onMounted(async () => {
  if (!orderNo.value) { alert('订单号不存在'); return }
  try { order.value = await getOrderDetail(orderNo.value) }
  catch (e) { console.error(e) }
  finally { loading.value = false }
})

const statusSteps = [
  { key: 0, label: '已提交', desc: '等待支付' },
  { key: 1, label: '待商家确认', desc: '商家将尽快确认' },
  { key: 2, label: '制作中', desc: '商家正在为您制作' },
  { key: 3, label: '待取货', desc: '餐品已准备好' },
  { key: 4, label: '配送中', desc: '骑手正在赶来' },
  { key: 5, label: '已完成', desc: '感谢用餐' },
]
const currentStep = computed(() => order.value?.orderStatus ?? 0)

async function handleCancel() {
  if (!confirm('确定要取消该订单吗？')) return
  try { await cancelOrder(orderNo.value, '用户取消'); alert('订单已取消'); setTimeout(() => router.back(), 1000) }
  catch (e) { console.error(e) }
}

async function handleConfirm() {
  if (!confirm('确认已收到餐品？')) return
  try { await confirmReceipt(orderNo.value); alert('确认收货成功'); setTimeout(() => router.back(), 1000) }
  catch (e) { console.error(e) }
}

function contactRider() {
  if (order.value?.riderInfo?.phone) window.location.href = `tel:${order.value.riderInfo.phone}`
}

function goReview() { router.push({ path: '/pages/review/review', query: { orderNo: orderNo.value } }) }
</script>

<script>
export default { data() { return { ORDER_STATUS_TEXT } } }
</script>

<style lang="scss" scoped>
.page-order-detail { min-height: 100vh; background: #f5f5f5; padding-bottom: 20px; }
.status-card { padding: 30px 20px; color: #fff; background: linear-gradient(135deg, #1A56DB, #4A7AF2); }
.status-text { font-size: 25px; font-weight: 700; display: block; }
.status-desc { font-size: 13px; opacity: 0.9; margin-top: 8px; display: block; }
.steps { display: flex; background: #fff; padding: 20px 0; overflow-x: auto; }
.step-item { display: flex; flex-direction: column; align-items: center; min-width: 70px; }
.step-circle {
  width: 30px; height: 30px; border-radius: 50%; border: 1px solid #ddd; display: flex; align-items: center; justify-content: center;
  font-size: 12px; color: #999; margin-bottom: 6px;
  &.active { border-color: #1A56DB; background: #1A56DB; color: #fff; }
}
.step-label { font-size: 11px; color: #999; }
.step-item.active .step-label { color: #1A56DB; }
.section { padding: 16px; margin-bottom: 10px; }
.section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.rider-info { display: flex; justify-content: space-between; align-items: center; }
.rider-name { font-size: 14px; color: #333; }
.contact-btn { font-size: 12px; color: #1A56DB; padding: 5px 12px; border: 1px solid #1A56DB; border-radius: 10px; cursor: pointer; }
.info-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 13px; color: #666; border-bottom: 1px solid #f5f5f5; }
.total-row { border-top: 1px solid #eee; margin-top: 4px; padding-top: 12px; }
.total-amount { font-size: 20px; font-weight: bold; color: #FF6B35; }
.item-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 13px; }
.item-name { flex: 1; color: #333; }
.item-qty { color: #999; margin: 0 12px; }
.item-price { color: #FF6B35; }
.actions { display: flex; justify-content: center; gap: 16px; padding: 0 20px; margin-top: 16px; }
.action-btn { padding: 10px 30px; border-radius: 20px; font-size: 14px; text-align: center; cursor: pointer; }
.cancel { border: 1px solid #DC3545; color: #DC3545; background: #fff; }
.confirm { background: #1A56DB; color: #fff; border: 1px solid #1A56DB; }
.review { background: #FF6B35; color: #fff; border: 1px solid #FF6B35; }
</style>
