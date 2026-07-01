<template>
  <div class="page-login">
    <div class="login-header">
      <span class="login-title">{{ isLogin ? '登录' : '注册' }}</span>
      <span class="login-subtitle">{{ isLogin ? '欢迎回来' : '创建新账号' }}</span>
    </div>

    <div class="login-form card">
      <div class="form-item">
        <label class="form-label">手机号</label>
        <input class="form-input" v-model="phone" type="tel" maxlength="11" placeholder="请输入手机号" />
      </div>
      <div class="form-item">
        <label class="form-label">密码</label>
        <input class="form-input" v-model="password" type="password" placeholder="请输入密码" />
      </div>
      <div class="form-item" v-if="!isLogin">
        <label class="form-label">昵称</label>
        <input class="form-input" v-model="nickname" placeholder="请输入昵称" />
      </div>
      <div class="form-item" v-if="!isLogin">
        <label class="form-label">验证码</label>
        <div class="code-row">
          <input class="form-input code-input" v-model="code" placeholder="请输入验证码" />
          <div class="send-code-btn" :class="{ disabled: countdown > 0 }" @click="sendCode">
            {{ countdown > 0 ? countdown + 's' : '获取验证码' }}
          </div>
        </div>
      </div>

      <div class="submit-btn" :class="{ loading: submitting }" @click="handleAuth">
        {{ submitting ? '处理中...' : (isLogin ? '登录' : '注册') }}
      </div>

      <div class="switch-auth" @click="isLogin = !isLogin">
        {{ isLogin ? '没有账号？去注册' : '已有账号？去登录' }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth.js'
import { register as registerApi, sendVerificationCode } from '@/api/user.js'

const router = useRouter()
const auth = useAuthStore()
const isLogin = ref(true)
const phone = ref('')
const password = ref('')
const nickname = ref('')
const code = ref('')
const countdown = ref(0)
const submitting = ref(false)

let timer = null

async function handleAuth() {
  if (!phone.value || !password.value) { alert('请填写完整信息'); return }
  submitting.value = true
  try {
    if (isLogin.value) {
      await auth.login(phone.value, password.value)
      alert('登录成功')
      setTimeout(() => router.push('/pages/index/index'), 1000)
    } else {
      if (!nickname.value) { alert('请输入昵称'); return }
      await registerApi({ phone: phone.value, password: password.value, nickname: nickname.value })
      await auth.login(phone.value, password.value)
      alert('注册成功')
      setTimeout(() => router.push('/pages/index/index'), 1000)
    }
  } catch (e) { console.error('认证失败:', e) }
  finally { submitting.value = false }
}

async function sendCode() {
  if (!phone.value) { alert('请输入手机号'); return }
  try {
    await sendVerificationCode(phone.value)
    alert('验证码已发送')
    countdown.value = 60
    timer = setInterval(() => { countdown.value--; if (countdown.value <= 0) clearInterval(timer) }, 1000)
  } catch (e) { console.error(e) }
}
</script>

<style lang="scss" scoped>
.page-login { min-height: 100vh; background: #f5f5f5; padding: 60px 20px; }
.login-header { margin-bottom: 40px; text-align: center; }
.login-title { font-size: 32px; font-weight: 700; color: #1A56DB; display: block; }
.login-subtitle { font-size: 14px; color: #999; margin-top: 8px; display: block; }
.form-item { margin-bottom: 20px; }
.form-label { font-size: 14px; color: #333; margin-bottom: 6px; display: block; }
.form-input { height: 55px; padding: 0 16px; background: #f9f9f9; border-radius: 8px; font-size: 15px; width: 100%; border: 1px solid transparent; }
.code-row { display: flex; gap: 10px; }
.code-input { flex: 1; }
.send-code-btn {
  padding: 0 16px; height: 55px; line-height: 55px; background: #1A56DB; color: #fff;
  border-radius: 8px; font-size: 13px; text-align: center; cursor: pointer;
  &.disabled { background: #ccc; }
}
.submit-btn {
  margin-top: 32px; padding: 18px 0; background: linear-gradient(135deg, #1A56DB, #4A7AF2);
  color: #fff; border-radius: 20px; text-align: center; font-size: 20px; font-weight: 600; cursor: pointer;
  &.loading { opacity: 0.6; }
}
.switch-auth { text-align: center; margin-top: 20px; font-size: 13px; color: #1A56DB; cursor: pointer; }
</style>
