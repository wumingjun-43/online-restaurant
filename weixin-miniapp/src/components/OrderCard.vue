<template>
  <div class="order-card card" @click="$emit('click', order)">
    <div class="order-header">
      <span class="order-merchant">{{ order.merchantName }}</span>
      <span class="order-status" :class="'status-' + order.orderStatus">{{ statusText }}</span>
    </div>
    <div class="order-items text-ellipsis">{{ orderItemsText }}</div>
    <div class="order-footer">
      <span class="order-total">共 {{ order.items?.length || 0 }} 件</span>
      <span class="order-amount">¥{{ order.actualAmount }}</span>
    </div>
    <div class="order-actions" v-if="showActions">
      <slot name="actions" :order="order" />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { ORDER_STATUS_TEXT } from '@/utils/constants.js'
const props = defineProps({ order: { type: Object, required: true }, showActions: { type: Boolean, default: true } })
defineEmits(['click'])
const statusText = computed(() => ORDER_STATUS_TEXT[props.order.orderStatus] || '未知状态')
const orderItemsText = computed(() => props.order.items?.map(i => i.menuItemName + ' x' + i.quantity).join('、') || '订单详情')
</script>

<style lang="scss" scoped>
.order-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.order-merchant { font-size: 15px; font-weight: 600; color: #333; }
.order-status { font-size: 11px; padding: 2px 10px; border-radius: 10px; }
.status-0 { background: #FFF3E0; color: #FF9800; } .status-1 { background: #E3F2FD; color: #2196F3; }
.status-2 { background: #F3E5F5; color: #9C27B0; } .status-3 { background: #E8F5E9; color: #4CAF50; }
.status-4 { background: #E3F2FD; color: #1A56DB; } .status-5 { background: #E8F5E9; color: #28A745; }
.status-6 { background: #FFEBEE; color: #DC3545; }
.order-items { font-size: 12px; color: #666; margin-bottom: 8px; }
.order-footer { display: flex; justify-content: space-between; align-items: baseline; }
.order-total { font-size: 11px; color: #999; }
.order-amount { font-size: 18px; font-weight: bold; color: #FF6B35; }
.order-actions { display: flex; justify-content: flex-end; gap: 10px; margin-top: 10px; padding-top: 10px; border-top: 1px solid #f0f0f0; }
</style>
