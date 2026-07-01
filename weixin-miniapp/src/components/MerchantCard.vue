<template>
  <router-link :to="'/pages/restaurant/detail?id=' + item.id" class="merchant-card">
    <img class="merchant-logo" :src="item.logo || ''" alt="" />
    <div class="merchant-info">
      <span class="merchant-name">{{ item.name }}</span>
      <div class="merchant-meta">
        <span class="merchant-rating">评分 {{ item.averageRating || '5.0' }}</span>
        <span class="merchant-divider">|</span>
        <span class="merchant-sales">月售 {{ item.totalSales || 0 }}+</span>
      </div>
      <div class="merchant-details">
        <span class="merchant-delivery">配送 ¥{{ item.deliveryFee || 0 }}</span>
        <span class="merchant-time">约{{ item.estimatedTime || 30 }}分钟</span>
      </div>
      <span class="merchant-address text-ellipsis" v-if="item.address">{{ item.address }}</span>
    </div>
  </router-link>
</template>

<script setup>
defineProps({ item: { type: Object, required: true } })
</script>

<style lang="scss" scoped>
.merchant-card { display: flex; padding: 12px; background: #fff; border-radius: 8px; margin-bottom: 10px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); text-decoration: none; color: inherit; }
.merchant-logo { width: 90px; height: 90px; border-radius: 8px; flex-shrink: 0; background: #f5f5f5; object-fit: cover; }
.merchant-info { flex: 1; margin-left: 12px; display: flex; flex-direction: column; justify-content: space-between; min-width: 0; }
.merchant-name { font-size: 16px; font-weight: 600; color: #333; }
.merchant-meta { display: flex; align-items: center; margin-top: 4px; }
.merchant-rating { font-size: 12px; color: #FFC107; }
.merchant-divider { font-size: 10px; color: #ccc; margin: 0 6px; }
.merchant-sales { font-size: 12px; color: #999; }
.merchant-details { display: flex; gap: 10px; margin-top: 2px; }
.merchant-delivery, .merchant-time { font-size: 11px; color: #666; }
.merchant-address { font-size: 11px; color: #999; margin-top: 2px; }
</style>
