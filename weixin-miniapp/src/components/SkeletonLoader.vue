<template>
  <div class="skeleton-loader">
    <div class="skeleton-block" :style="blockStyle" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ type: { type: String, default: 'rect' }, count: { type: Number, default: 1 } })
const blockStyle = computed(() => {
  const base = { animation: 'skeleton-loading 1.5s ease-in-out infinite' }
  if (props.type === 'circle') return { ...base, width: '75px', height: '75px', borderRadius: '37px' }
  if (props.type === 'text') return { ...base, height: '20px', width: '130px', borderRadius: '5px' }
  return { ...base, height: '180px', borderRadius: '8px' }
})
</script>

<style lang="scss" scoped>
.skeleton-block { background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%); background-size: 400% 100%; margin-bottom: 10px; }
@keyframes skeleton-loading { 0% { background-position: 100% 50%; } 100% { background-position: 0 50%; } }
</style>
