<template>
  <div class="online-toggle">
    <span class="toggle-label">{{ isOnline ? '已上线' : '已下线' }}</span>
    <div class="toggle-switch" :class="{ active: isOnline }" @click="$emit('toggle')">
      <div class="toggle-knob" />
    </div>
  </div>
</template>

<script setup>
defineProps({ isOnline: { type: Boolean, default: false } })
defineEmits(['toggle'])
</script>

<style lang="scss" scoped>
.online-toggle { display: flex; align-items: center; gap: 10px; }
.toggle-label { font-size: 16px; font-weight: 600; color: #333; }
.toggle-switch {
  width: 55px; height: 32px; background: #ccc; border-radius: 16px; position: relative; transition: background 0.3s; cursor: pointer;
  &.active { background: #FF6B35; }
}
.toggle-knob {
  width: 28px; height: 28px; background: #fff; border-radius: 50%; position: absolute; top: 2px; left: 2px; transition: left 0.3s;
}
.toggle-switch.active .toggle-knob { left: 25px; }
</style>
