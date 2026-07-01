<template>
  <div class="empty-state">
    <div class="empty-icon">📭</div>
    <span class="empty-text">{{ text }}</span>
    <div class="empty-action" v-if="showButton" @click="$emit('action')">
      {{ buttonText }}
    </div>
  </div>
</template>

<script setup>
defineProps({ text: { type: String, default: '暂无数据' }, showButton: { type: Boolean, default: false }, buttonText: { type: String, default: '去看看' } })
defineEmits(['action'])
</script>

<style lang="scss" scoped>
.empty-state { display: flex; flex-direction: column; align-items: center; padding: 80px 20px; }
.empty-icon { font-size: 60px; margin-bottom: 20px; opacity: 0.6; }
.empty-text { font-size: 14px; color: #999; margin-bottom: 20px; }
.empty-action { padding: 10px 30px; border: 1px solid #1A56DB; border-radius: 20px; font-size: 14px; color: #1A56DB; cursor: pointer; }
</style>
