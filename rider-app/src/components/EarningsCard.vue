<template>
  <div class="earnings-card card">
    <div class="earnings-header">
      <span class="earnings-title">今日收入</span>
      <span class="earnings-period">{{ period }}</span>
    </div>
    <span class="earnings-amount">¥{{ totalIncome }}</span>
    <div class="earnings-stats">
      <div class="stat">
        <span class="stat-value">{{ totalOrders }}</span>
        <span class="stat-label">完成订单</span>
      </div>
      <div class="divider" />
      <div class="stat">
        <span class="stat-value">{{ avgIncome }}</span>
        <span class="stat-label">平均订单</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ totalIncome: { type: String, default: '0.00' }, totalOrders: { type: Number, default: 0 }, period: { type: String, default: '今日' } })
const avgIncome = computed(() => props.totalOrders === 0 ? '0.00' : (parseFloat(props.totalIncome) / props.totalOrders).toFixed(2))
</script>

<style lang="scss" scoped>
.earnings-card { background: linear-gradient(135deg, #FF6B35, #FF8F5E); color: #fff; }
.earnings-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
.earnings-title { font-size: 14px; opacity: 0.9; }
.earnings-period { font-size: 12px; opacity: 0.7; }
.earnings-amount { font-size: 45px; font-weight: 700; display: block; margin-bottom: 16px; }
.earnings-stats { display: flex; align-items: center; justify-content: space-around; }
.stat-value { font-size: 22px; font-weight: 600; display: block; }
.stat-label { font-size: 12px; opacity: 0.8; }
.divider { width: 1px; height: 30px; background: rgba(255,255,255,0.3); }
</style>
