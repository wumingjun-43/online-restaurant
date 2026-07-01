<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

// TabBar 页面列表
const tabBarPages = ['/pages/index/index', '/pages/orders/orders', '/pages/favorite/favorite', '/pages/profile/profile']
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
        <text class="tab-icon">{{ tab.icon }}</text>
        <text class="tab-label">{{ tab.label }}</text>
      </router-link>
    </nav>
  </div>
</template>

<script>
export default {
  data() {
    return {
      tabs: [
        { path: '/pages/index/index', label: '首页', icon: '🏠' },
        { path: '/pages/orders/orders', label: '订单', icon: '📋' },
        { path: '/pages/favorite/favorite', label: '收藏', icon: '❤️' },
        { path: '/pages/profile/profile', label: '我的', icon: '👤' },
      ],
    }
  },
}
</script>

<style lang="scss">
@import './uni.scss';

* { margin: 0; padding: 0; box-sizing: border-box; }

#app {
  max-width: 480px;
  margin: 0 auto;
  background: $bg-color;
  min-height: 100vh;
  position: relative;
  padding-bottom: 100px;
}

.tab-bar {
  position: fixed;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 100%;
  max-width: 480px;
  display: flex;
  background: #fff;
  border-top: 1rpx solid $border-color;
  z-index: 100;

  .tab-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 8px 0;
    text-decoration: none;
    color: $text-placeholder;
    transition: color 0.2s;

    &.active {
      color: $primary-color;
    }

    .tab-icon {
      font-size: 24px;
      margin-bottom: 2px;
    }

    .tab-label {
      font-size: 10px;
    }
  }
}

/* 全局样式 */
page, body {
  background-color: $bg-color;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  font-size: 14px;
  color: $text-primary;
  line-height: 1.5;
}

.card {
  background: $bg-white;
  border-radius: 12px;
  box-shadow: $shadow-card;
  padding: 16px;
  margin-bottom: 16px;
}

.text-ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.text-multi-ellipsis {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
