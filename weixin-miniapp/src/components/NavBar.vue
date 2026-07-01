<template>
  <div class="nav-bar" :style="{ paddingTop: statusBarHeight + 'px' }">
    <div class="nav-content" :style="{ height: navHeight + 'px' }">
      <span class="nav-back" v-if="showBack" @click="goBack">←</span>
      <span class="nav-title" v-if="title">{{ title }}</span>
      <div class="nav-right" v-if="$slots.right"><slot name="right" /></div>
    </div>
  </div>
</template>

<script setup>
const props = defineProps({
  title: { type: String, default: '' },
  showBack: { type: Boolean, default: true },
  bgColor: { type: String, default: '#1A56DB' },
  textColor: { type: String, default: '#ffffff' },
})

function goBack() {
  if (window.history.length > 1) window.history.back()
  else window.location.hash = '/pages/index/index'
}
</script>

<style lang="scss" scoped>
.nav-bar { background-color: v-bind('props.bgColor'); color: v-bind('props.textColor'); }
.nav-content { display: flex; align-items: center; justify-content: space-between; padding: 0 10px; }
.nav-back { width: 35px; height: 35px; display: flex; align-items: center; justify-content: center; font-size: 20px; cursor: pointer; }
.nav-title { flex: 1; text-align: center; font-size: 16px; font-weight: 600; color: v-bind('props.textColor'); }
.nav-right { width: 35px; }
</style>
