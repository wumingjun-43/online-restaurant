<template>
  <div class="page-profile">
    <div class="profile-header" v-if="loading">
      <div class="avatar-skeleton" />
    </div>
    <div class="profile-header" v-else-if="userInfo">
      <img class="avatar" :src="userInfo.avatar || '/static/default-avatar.png'" alt="" />
      <div class="user-info">
        <span class="nickname">{{ userInfo.nickname || userInfo.phone }}</span>
        <span class="phone">{{ userInfo.phone }}</span>
      </div>
    </div>
    <div class="profile-header login-prompt" v-else @click="router.push('/pages/login/login')">
      <span class="login-text">登录/注册</span>
    </div>

    <div class="menu-group">
      <div class="menu-item" @click="navigateTo('/pages/orders/orders')">
        <span class="menu-icon">📋</span><span class="menu-label">我的订单</span><span class="menu-arrow">›</span>
      </div>
      <div class="menu-item" @click="navigateTo('/pages/address/address')">
        <span class="menu-icon">📍</span><span class="menu-label">收货地址</span><span class="menu-arrow">›</span>
      </div>
      <div class="menu-item" @click="navigateTo('/pages/coupon/coupon')">
        <span class="menu-icon">🎫</span><span class="menu-label">优惠券</span><span class="menu-arrow">›</span>
      </div>
      <div class="menu-item" @click="navigateTo('/pages/favorite/favorite')">
        <span class="menu-icon">❤️</span><span class="menu-label">我的收藏</span><span class="menu-arrow">›</span>
      </div>
      <div class="menu-item" @click="navigateTo('/pages/member/member')">
        <span class="menu-icon">⭐</span><span class="menu-label">会员中心</span><span class="menu-arrow">›</span>
      </div>
    </div>

    <div class="logout-btn" v-if="auth.isLoggedIn" @click="handleLogout">退出登录</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth.js'
import { getUserInfo } from '@/api/user.js'

const router = useRouter()
const auth = useAuthStore()
const userInfo = ref(null)
const loading = ref(true)

onMounted(async () => {
  if (auth.isLoggedIn) {
    try { userInfo.value = await getUserInfo() } catch (e) { console.error(e) }
  }
  loading.value = false
})

function navigateTo(path) {
  if (!auth.isLoggedIn) {
    alert('请先登录')
    setTimeout(() => router.push('/pages/login/login'), 500)
    return
  }
  router.push(path)
}

function handleLogout() {
  if (confirm('确定要退出登录吗？')) {
    auth.logout()
    router.push('/pages/login/login')
  }
}
</script>

<style lang="scss" scoped>
.page-profile { min-height: 100vh; background: #f5f5f5; }
.profile-header {
  display: flex; align-items: center; padding: 40px 20px;
  background: linear-gradient(135deg, #1A56DB, #4A7AF2); color: #fff;
}
.avatar-skeleton { width: 75px; height: 75px; border-radius: 50%; background: rgba(255,255,255,0.3); margin-right: 16px; }
.avatar { width: 75px; height: 75px; border-radius: 50%; margin-right: 16px; background: rgba(255,255,255,0.3); }
.user-info { flex: 1; }
.nickname { font-size: 22px; font-weight: 600; display: block; }
.phone { font-size: 14px; opacity: 0.8; margin-top: 4px; display: block; }
.login-prompt { justify-content: center; }
.login-text { font-size: 22px; font-weight: 600; }
.menu-group { margin-top: 12px; }
.menu-item {
  display: flex; align-items: center; padding: 20px; background: #fff; margin-bottom: 1px;
}
.menu-icon { font-size: 25px; margin-right: 16px; }
.menu-label { flex: 1; font-size: 15px; color: #333; }
.menu-arrow { font-size: 22px; color: #ccc; }
.logout-btn {
  margin: 24px 16px; padding: 16px; background: #fff; border-radius: 12px;
  text-align: center; font-size: 15px; color: #DC3545;
}
</style>
