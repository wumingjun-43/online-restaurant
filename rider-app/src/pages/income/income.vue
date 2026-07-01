<template>
  <div class="page-income">
    <div class="period-tabs">
      <span v-for="p in periods" :key="p.value" class="period-tab" :class="{ active: period === p.value }" @click="switchPeriod(p.value)">{{ p.label }}</span>
    </div>

    <div class="income-summary card" v-if="!loading && incomeData">
      <span class="summary-label">总收入</span>
      <span class="summary-amount">¥{{ incomeData.totalIncome || '0.00' }}</span>
      <div class="summary-stats">
        <div class="stat"><span class="stat-val">{{ incomeData.totalOrders || 0 }}</span><span class="stat-lbl">完成订单</span></div>
        <div class="stat"><span class="stat-val">{{ incomeData.dailyBreakdown?.length || 0 }}</span><span class="stat-lbl">统计天数</span></div>
      </div>
    </div>

    <div class="daily-list card" v-if="!loading && incomeData?.dailyBreakdown">
      <span class="section-title">每日明细</span>
      <div v-for="day in incomeData.dailyBreakdown" :key="day.date" class="day-item">
        <span class="day-date">{{ day.date }}</span>
        <div class="day-stats">
          <span class="day-orders">{{ day.orderCount }} 单</span>
          <span class="day-income">¥{{ day.income }}</span>
        </div>
      </div>
    </div>

    <div v-if="loading" class="loading-text">加载中...</div>
    <div v-if="!loading && !incomeData" class="empty-text">暂无收入数据</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getIncomeStatistics } from '@/api/delivery.js'

const period = ref('daily')
const incomeData = ref(null)
const loading = ref(false)
const periods = [{ label: '今日', value: 'daily' }, { label: '本周', value: 'weekly' }, { label: '本月', value: 'monthly' }]

onMounted(loadIncome)

async function loadIncome() {
  loading.value = true
  try { incomeData.value = await getIncomeStatistics({ period: period.value }) }
  catch (e) { console.error(e) }
  finally { loading.value = false }
}

function switchPeriod(p) { period.value = p; loadIncome() }
</script>

<style lang="scss" scoped>
.page-income { min-height: 100vh; background: #f5f5f5; padding: 10px; }
.period-tabs { display: flex; background: #fff; border-radius: 8px; margin-bottom: 10px; overflow: hidden; }
.period-tab { flex: 1; text-align: center; padding: 12px 0; font-size: 14px; color: #666; cursor: pointer;
  &.active { color: #FF6B35; font-weight: 600; background: #FFF3E0; }
}
.income-summary { background: linear-gradient(135deg, #FF6B35, #FF8F5E); color: #fff; text-align: center; padding: 24px; }
.summary-label { font-size: 13px; opacity: 0.8; display: block; }
.summary-amount { font-size: 45px; font-weight: 700; display: block; margin: 10px 0; }
.summary-stats { display: flex; justify-content: center; gap: 40px; }
.stat-val { font-size: 22px; font-weight: 700; display: block; }
.stat-lbl { font-size: 12px; opacity: 0.8; }
.section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.day-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #f5f5f5; }
.day-date { font-size: 14px; color: #333; }
.day-stats { display: flex; gap: 16px; align-items: center; }
.day-orders { font-size: 12px; color: #999; }
.day-income { font-size: 15px; font-weight: 600; color: #FF6B35; }
.loading-text, .empty-text { text-align: center; padding: 80px; color: #999; font-size: 14px; }
</style>
