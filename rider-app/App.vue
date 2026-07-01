<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const tabBarPages = ['/pages/home/home', '/pages/ongoing-orders/ongoing-orders', '/pages/income/income']
const isTabBar = computed(() => tabBarPages.includes(route.path))
</script>

<template>
  <div id="app">
    <router-view v-slot="{ Component }">
      <keep-alive>
        <component :is="Component" />
      </keep-alive>
    </router-view>

    <!-- TabBar -->
    <nav class="tab-bar" v-if="isTabBar">
      <router-link v-for="tab in tabs" :key="tab.path" :to="tab.path" class="tab-item" :class="{ active: route.path === tab.path }">
        <span class="tab-icon">{{ tab.icon }}</span>
        <span class="tab-label">{{ tab.label }}</span>
      </router-link>
    </nav>
  </div>
</template>

<script>
export default {
  data() {
    return {
      tabs: [
        { path: '/pages/home/home', label: '首页', icon: '🏠' },
        { path: '/pages/ongoing-orders/ongoing-orders', label: '配送', icon: '📦' },
        { path: '/pages/income/income', label: '收入', icon: '💰' },
      ],
    }
  },
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { max-width: 480px; margin: 0 auto; background: #f5f5f5; }
#app { min-height: 100vh; position: relative; padding-bottom: 80px; }
.card { background: #fff; border-radius: 12px; box-shadow: 0 2px 8px rgba(0,0,0,0.06); padding: 16px; margin-bottom: 16px; }
.text-ellipsis { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
