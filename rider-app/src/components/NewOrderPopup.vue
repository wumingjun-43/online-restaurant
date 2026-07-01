<template>
  <div class="new-order-popup" v-if="visible" @click.stop>
    <div class="popup-content" @click.stop>
      <div class="popup-header">
        <span class="popup-title">🔔 新订单</span>
        <span class="popup-countdown">⏱ {{ countdown }}s</span>
      </div>
      <div class="popup-body">
        <span class="popup-order-no">订单号: {{ orderNo }}</span>
        <span class="popup-merchant">商家: {{ merchantName }}</span>
        <span class="popup-amount">金额: ¥{{ totalAmount }}</span>
        <span class="popup-address">地址: {{ deliveryAddress }}</span>
      </div>
      <div class="popup-actions">
        <div class="popup-btn reject" @click="$emit('reject')">拒单</div>
        <div class="popup-btn accept" @click="$emit('accept')">接单</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
const props = defineProps({ visible: { type: Boolean, default: false }, orderNo: { type: String, default: '' }, merchantName: { type: String, default: '' }, totalAmount: { type: String, default: '0.00' }, deliveryAddress: { type: String, default: '' } })
defineEmits(['accept', 'reject'])
const countdown = ref(15)
let timer = null
onMounted(() => { if (props.visible) startCountdown() })
onUnmounted(() => { if (timer) clearInterval(timer) })
function startCountdown() {
  countdown.value = 15
  timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) { clearInterval(timer); $emit('reject') }
  }, 1000)
}
</script>

<style lang="scss" scoped>
.new-order-popup { position: fixed; inset: 0; background: rgba(0,0,0,.6); z-index: 999; display: flex; align-items: center; justify-content: center; }
.popup-content { width: 85%; background: #fff; border-radius: 16px; padding: 30px; animation: popup-in 0.3s ease-out; }
@keyframes popup-in { from { transform: scale(0.8); opacity: 0; } to { transform: scale(1); opacity: 1; } }
.popup-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.popup-title { font-size: 22px; font-weight: 700; color: #333; }
.popup-countdown { font-size: 16px; color: #FF6B35; font-weight: 600; }
.popup-body { margin-bottom: 24px; }
.popup-order-no { font-size: 13px; color: #999; display: block; margin-bottom: 8px; }
.popup-merchant { font-size: 16px; font-weight: 600; color: #333; display: block; margin-bottom: 6px; }
.popup-amount { font-size: 22px; color: #FF6B35; font-weight: 700; display: block; margin-bottom: 6px; }
.popup-address { font-size: 13px; color: #666; display: block; }
.popup-actions { display: flex; gap: 16px; }
.popup-btn { flex: 1; text-align: center; padding: 14px 0; border-radius: 20px; font-size: 16px; font-weight: 600; cursor: pointer; }
.popup-btn.reject { border: 2px solid #DC3545; color: #DC3545; background: #fff; }
.popup-btn.accept { background: #FF6B35; color: #fff; border: 2px solid #FF6B35; }
</style>
