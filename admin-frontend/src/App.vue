<template>
  <!-- 管理后台根组件 -->
  <router-view />
</template>

<script setup>
/**
 * 应用根组件
 * 所有页面通过 <router-view> 动态渲染
 */
</script>

<style lang="scss">
/* 全局基础样式 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  width: 100%;
  height: 100%;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>
