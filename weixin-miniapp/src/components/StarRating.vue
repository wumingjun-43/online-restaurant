<template>
  <div class="star-rating">
    <span v-for="star in 5" :key="star" class="star" @click="$emit('change', star)">
      <span class="star-icon" :class="{ filled: star <= value }">{{ star <= value ? '★' : '☆' }}</span>
    </span>
    <span class="star-value" v-if="showValue">{{ value.toFixed(1) }}</span>
  </div>
</template>

<script setup>
defineProps({ value: { type: Number, default: 0 }, readonly: { type: Boolean, default: false }, showValue: { type: Boolean, default: false } })
defineEmits(['change'])
</script>

<style lang="scss" scoped>
.star-rating { display: flex; align-items: center; gap: 4px; }
.star { cursor: pointer; }
.star-icon { font-size: 25px; color: #ddd; transition: color 0.2s;
  &.filled { color: #FFC107; }
}
.star:not(:first-child) { margin-left: 2px; }
.star-value { font-size: 12px; color: #FFC107; margin-left: 4px; }
</style>
