<template>
  <div class="page-login">
    <div class="login-header">
      <span class="logo-text">🛵</span>
      <span class="title">骑手端登录</span>
      <span class="subtitle">在线餐饮配送平台</span>
    </div>

    <div class="login-form card">
      <div class="form-item">
        <input class="form-input" v-model="phone" type="tel" maxlength="11" placeholder="手机号" />
      </div>
      <div class="form-item">
        <input class="form-input" v-model="password" type="password" placeholder="密码" />
      </div>
      <div class="submit-btn" :class="{ loading }" @click="handleLogin">
        {{ loading ? '登录中...' : '登录' }}
      </div>
      <router-link to="/pages/register/register" class="switch-link">还没有账号？立即注册</router-link>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useRiderAuthStore } from '@/stores/auth.js'

const router = useRouter()
const auth = useRiderAuthStore()
const phone = ref('')
const password = ref('')
const loading = ref(false)

async function handleLogin() {
  if (!phone.value || !password.value) { alert('请填写完整信息'); return }
  loading.value = true
  try {
    await auth.login(phone.value, password.value)
    alert('登录成功')
    setTimeout(() => router.push('/pages/home/home'), 1000)
  } catch (e) { console.error('登录失败:', e) }
  finally { loading.value = false }
}
</script>

<style lang="scss" scoped>
.page-login { min-height: 100vh; background: linear-gradient(180deg, #FF6B35, #FF8F5E); display: flex; flex-direction: column; align-items: center; padding-top: 80px; }
.login-header { text-align: center; margin-bottom: 50px; }
.logo-text { font-size: 60px; display: block; }
.title { font-size: 30px; font-weight: 700; color: #fff; display: block; margin-top: 12px; }
.subtitle { font-size: 14px; color: rgba(255,255,255,0.8); margin-top: 6px; display: block; }
.form-item { margin-bottom: 16px; }
.form-input { height: 55px; padding: 0 16px; background: #f9f9f9; border-radius: 8px; font-size: 15px; width: 100%; }
.submit-btn { margin-top: 30px; padding: 16px 0; background: #FF6B35; color: #fff; border-radius: 20px; text-align: center; font-size: 18px; font-weight: 600; cursor: pointer;
  &.loading { opacity: 0.6; }
}
.switch-link { text-align: center; margin-top: 20px; font-size: 13px; color: #fff; text-decoration: underline; }
</style>
