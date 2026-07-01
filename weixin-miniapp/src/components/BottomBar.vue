<template>
  <div class="bottom-bar" v-if="!isEmpty">
    <div class="bar-left">
      <div class="cart-total">
        <span class="total-label">合计</span>
        <span class="total-amount">¥{{ totalAmount }}</span>
      </div>
      <span class="item-count" v-if="totalCount > 0">已选 {{ totalCount }} 件</span>
    </div>
    <div class="bar-right" @click="$emit('checkout')">
      <span class="checkout-text">去结算</span>
    </div>
  </div>
</template>

<script setup>
defineProps({ totalAmount: { type: [String, Number], default: '0.00' }, totalCount: { type: Number, default: 0 }, isEmpty: { type: Boolean, default: false } })
defineEmits(['checkout'])
</script>

<style lang="scss" scoped>
.bottom-bar { position: fixed; bottom: 50px; left: 50%; transform: translateX(-50%); width: 100%; max-width: 480px; display: flex; align-items: center; justify-content: space-between; background: #fff; padding: 10px 20px; box-shadow: 0 -1px 4px rgba(0,0,0,0.08); z-index: 100; }
.bar-left { display: flex; flex-direction: column; }
.cart-total { display: flex; align-items: baseline; }
.total-label { font-size: 12px; color: #666; margin-right: 4px; }
.total-amount { font-size: 20px; font-weight: bold; color: #FF6B35; }
.item-count { font-size: 11px; color: #999; margin-top: 2px; }
.bar-right { background: linear-gradient(135deg, #1A56DB, #4A7AF2); padding: 8px 24px; border-radius: 20px; cursor: pointer; }
.checkout-text { font-size: 14px; color: #fff; font-weight: 600; }
</style>
