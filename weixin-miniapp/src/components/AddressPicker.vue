<template>
  <div class="address-picker">
    <div v-for="addr in addresses" :key="addr.id" class="address-item" @click="$emit('select', addr)">
      <div class="address-main">
        <span class="receiver">{{ addr.receiverName }} {{ addr.receiverPhone }}</span>
        <span class="default-tag" v-if="addr.isDefault">默认</span>
      </div>
      <span class="address-detail">{{ fullAddress(addr) }}</span>
    </div>
    <div class="add-address" @click="$emit('add')"><span>+ 新增地址</span></div>
  </div>
</template>

<script setup>
defineProps({ addresses: { type: Array, default: () => [] } })
defineEmits(['select', 'add'])
function fullAddress(addr) {
  return [addr.province, addr.city, addr.district, addr.detailAddress].filter(Boolean).join('')
}
</script>

<style lang="scss" scoped>
.address-item { padding: 16px; background: #fff; border-radius: 8px; margin-bottom: 10px; cursor: pointer; }
.address-main { display: flex; justify-content: space-between; align-items: center; margin-bottom: 4px; }
.receiver { font-size: 14px; font-weight: 600; color: #333; }
.default-tag { font-size: 10px; color: #1A56DB; border: 1px solid #1A56DB; padding: 1px 8px; border-radius: 3px; }
.address-detail { font-size: 12px; color: #666; }
.add-address { text-align: center; padding: 16px; color: #1A56DB; font-size: 14px; background: #fff; border-radius: 8px; cursor: pointer; }
</style>
