<template>
  <div class="page-coupon">
    <div v-if="coupons.length === 0" class="empty-text">暂无优惠券</div>
    <div v-for="c in coupons" :key="c.id" class="coupon-item card">
      <div class="coupon-left">
        <span class="coupon-amount">¥{{ c.discountValue }}</span>
        <span class="coupon-label" v-if="c.type === 1">满{{ c.minAmount }}可用</span>
        <span class="coupon-label" v-else>无门槛</span>
      </div>
      <div class="coupon-right">
        <span class="coupon-name">{{ c.name }}</span>
        <span class="coupon-valid">{{ c.validFrom }} ~ {{ c.validTo }}</span>
        <span class="coupon-status" :class="getStatusClass(c.status)">{{ getStatusText(c.status) }}</span>
      </div>
      <div class="coupon-cut" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getCouponList } from '@/api/user.js'

const coupons = ref([])
onMounted(async () => { try { coupons.value = await getCouponList() } catch (e) { console.error(e) } })

function getStatusClass(s) { return ['unused', 'used', 'expired'][s] || '' }
function getStatusText(s) { return ['可用', '已使用', '已过期'][s] || '未知' }
</script>

<style lang="scss" scoped>
.page-coupon { min-height: 100vh; background: #f5f5f5; padding: 10px; }
.coupon-item { display: flex; margin-bottom: 16px; position: relative; overflow: hidden; }
.coupon-left { width: 100px; display: flex; flex-direction: column; align-items: center; justify-content: center; background: linear-gradient(135deg, #FF6B35, #FF8F5E); color: #fff; padding: 16px; }
.coupon-amount { font-size: 30px; font-weight: 700; }
.coupon-label { font-size: 11px; margin-top: 4px; }
.coupon-right { flex: 1; padding: 16px; display: flex; flex-direction: column; justify-content: center; }
.coupon-name { font-size: 14px; font-weight: 600; color: #333; }
.coupon-valid { font-size: 11px; color: #999; margin-top: 4px; }
.coupon-status { font-size: 11px; margin-top: 4px; padding: 2px 8px; border-radius: 6px; display: inline-block; width: fit-content; }
.coupon-status.unused { background: #E8F5E9; color: #28A745; }
.coupon-status.used { background: #f5f5f5; color: #999; }
.coupon-status.expired { background: #FFEBEE; color: #DC3545; }
.coupon-cut { width: 15px; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.coupon-cut::before, .coupon-cut::after { content: ''; width: 15px; height: 15px; background: #f5f5f5; border-radius: 50%; }
.empty-text { text-align: center; padding: 80px; color: #999; }
</style>
