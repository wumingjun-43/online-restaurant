<template>
  <div class="page-confirm" v-if="!loading">
    <div class="section card" @click="router.push('/pages/address/address')">
      <span class="section-title">收货地址</span>
      <div v-if="selectedAddress">
        <span class="receiver">{{ selectedAddress.receiverName }} {{ selectedAddress.receiverPhone }}</span>
        <span class="detail">{{ fullAddress(selectedAddress) }}</span>
      </div>
      <span v-else class="empty-text">请选择收货地址</span>
      <span class="arrow">›</span>
    </div>

    <div class="section card">
      <span class="section-title">配送时间</span>
      <div class="time-options">
        <div class="time-opt" :class="{ active: deliveryTime === 'now' }" @click="deliveryTime = 'now'">立即配送</div>
        <div class="time-opt" :class="{ active: deliveryTime === 'scheduled' }" @click="deliveryTime = 'scheduled'">预约配送</div>
      </div>
      <input v-if="deliveryTime === 'scheduled'" class="time-input" type="time" v-model="scheduledTime" />
    </div>

    <div class="section card">
      <span class="section-title">费用明细</span>
      <div class="fee-row"><span>商品合计</span><span>¥{{ subtotal.toFixed(2) }}</span></div>
      <div class="fee-row"><span>配送费</span><span>¥{{ deliveryFee.toFixed(2) }}</span></div>
      <div class="fee-row" v-if="discount > 0"><span>优惠抵扣</span><span class="discount">-¥{{ discount.toFixed(2) }}</span></div>
      <div class="fee-row total"><span>应付金额</span><span class="total-amount">¥{{ totalAmount.toFixed(2) }}</span></div>
    </div>

    <div class="section card">
      <span class="section-title">支付方式</span>
      <div class="pay-options">
        <div class="pay-opt" :class="{ active: paymentMethod === 'wechat' }" @click="paymentMethod = 'wechat'">微信支付</div>
        <div class="pay-opt" :class="{ active: paymentMethod === 'alipay' }" @click="paymentMethod = 'alipay'">支付宝</div>
        <div class="pay-opt" :class="{ active: paymentMethod === 'balance' }" @click="paymentMethod = 'balance'">余额支付</div>
      </div>
    </div>

    <div class="section card">
      <span class="section-title">订单备注</span>
      <textarea class="remark-input" v-model="remark" placeholder="如有特殊要求请备注" maxlength="255" />
    </div>

    <div class="submit-bar">
      <div class="submit-info">
        <span class="submit-label">合计：</span>
        <span class="submit-amount">¥{{ totalAmount.toFixed(2) }}</span>
      </div>
      <div class="submit-btn" :class="{ submitting }" @click="handleSubmit">
        {{ submitting ? '提交中...' : '提交订单' }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getAddressList, getDefaultAddress, createOrder } from '@/api/user.js'

const router = useRouter()
const selectedAddress = ref(null)
const deliveryTime = ref('now')
const scheduledTime = ref('')
const paymentMethod = ref('wechat')
const remark = ref('')
const loading = ref(true)
const submitting = ref(false)
const deliveryFee = ref(0)
const subtotal = ref(0)
const discount = ref(0)

onMounted(async () => {
  try {
    const addrData = await getDefaultAddress().catch(() => null)
    if (addrData) selectedAddress.value = addrData
  } catch (e) { console.error(e) }
  finally { loading.value = false }
})

const totalAmount = computed(() => subtotal.value + deliveryFee.value - discount.value)

function fullAddress(addr) {
  const parts = [addr.province, addr.city, addr.district, addr.detailAddress].filter(Boolean)
  return parts.join('')
}

async function handleSubmit() {
  if (!selectedAddress.value) { alert('请选择收货地址'); return }
  submitting.value = true
  try {
    const orderNo = await createOrder({
      addressId: selectedAddress.value.id,
      paymentMethod: paymentMethod.value,
      remark: remark.value,
    })
    alert('下单成功')
    setTimeout(() => router.push({ path: '/pages/order-detail/order-detail', query: { orderNo } }), 1000)
  } catch (e) { console.error('下单失败:', e) }
  finally { submitting.value = false }
}
</script>

<style lang="scss" scoped>
.page-confirm { min-height: 100vh; background: #f5f5f5; padding-bottom: 100px; }
.section { padding: 16px; margin-bottom: 10px; }
.section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.receiver { font-size: 14px; color: #333; display: block; }
.detail { font-size: 12px; color: #666; margin-top: 4px; display: block; }
.empty-text { font-size: 13px; color: #999; }
.arrow { float: right; font-size: 22px; color: #ccc; }
.time-options { display: flex; gap: 10px; }
.time-opt { flex: 1; text-align: center; padding: 10px; border: 1px solid #ddd; border-radius: 8px; font-size: 13px; color: #666; cursor: pointer;
  &.active { border-color: #1A56DB; color: #1A56DB; background: #f0f5ff; }
}
.time-input { margin-top: 10px; height: 45px; padding: 0 12px; background: #f9f9f9; border-radius: 8px; font-size: 14px; }
.fee-row { display: flex; justify-content: space-between; padding: 8px 0; font-size: 13px; color: #666; }
.discount { color: #FF6B35; }
.total { border-top: 1px solid #eee; padding-top: 12px; margin-top: 4px; }
.total-amount { font-size: 22px; font-weight: bold; color: #FF6B35; }
.pay-options { display: flex; flex-direction: column; gap: 8px; }
.pay-opt { padding: 10px 16px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; color: #333; cursor: pointer;
  &.active { border-color: #1A56DB; background: #f0f5ff; color: #1A56DB; }
}
.remark-input { width: 100%; height: 80px; padding: 10px 12px; background: #f9f9f9; border-radius: 8px; font-size: 13px; }
.submit-bar {
  position: fixed; bottom: 50px; left: 50%; transform: translateX(-50%); width: 100%; max-width: 480px;
  display: flex; justify-content: space-between; align-items: center; padding: 12px 20px; background: #fff;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.08);
}
.submit-label { font-size: 13px; color: #666; }
.submit-amount { font-size: 22px; font-weight: bold; color: #FF6B35; }
.submit-btn { background: linear-gradient(135deg, #1A56DB, #4A7AF2); color: #fff; padding: 12px 36px; border-radius: 20px; font-size: 15px; font-weight: 600; cursor: pointer;
  &.submitting { opacity: 0.6; }
}
</style>
