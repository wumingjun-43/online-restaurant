<template>
  <div class="page-register">
    <div class="register-form card">
      <div class="form-item">
        <label class="label">真实姓名</label>
        <input class="input" v-model="form.realName" placeholder="请输入真实姓名" />
      </div>
      <div class="form-item">
        <label class="label">手机号</label>
        <input class="input" v-model="form.phone" type="tel" maxlength="11" placeholder="请输入手机号" />
      </div>
      <div class="form-item">
        <label class="label">密码</label>
        <input class="input" v-model="form.password" type="password" placeholder="请输入密码" />
      </div>
      <div class="form-item">
        <label class="label">确认密码</label>
        <input class="input" v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" />
      </div>
      <div class="form-item">
        <label class="label">身份证号</label>
        <input class="input" v-model="form.idCard" placeholder="请输入身份证号" />
      </div>
      <div class="form-item">
        <label class="label">健康证</label>
        <div class="cert-upload" @click="chooseHealthCert">
          <img v-if="healthCert" :src="healthCert" class="cert-img" />
          <span v-else>📷 上传健康证</span>
        </div>
      </div>
      <div class="submit-btn" :class="{ loading }" @click="handleRegister">
        {{ loading ? '提交中...' : '提交注册' }}
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { riderLogin } from '@/api/delivery.js'

const router = useRouter()
const form = ref({ realName: '', phone: '', password: '', confirmPassword: '', idCard: '' })
const healthCert = ref('')
const loading = ref(false)

function chooseHealthCert() {
  const input = document.createElement('input')
  input.type = 'file'; input.accept = 'image/*'
  input.onchange = (e) => { const f = e.target.files[0]; if (f) healthCert.value = URL.createObjectURL(f) }
  input.click()
}

async function handleRegister() {
  if (!form.value.realName || !form.value.phone || !form.value.password) { alert('请填写完整信息'); return }
  if (form.value.password !== form.value.confirmPassword) { alert('两次密码不一致'); return }
  loading.value = true
  try {
    // 注册后直接登录
    await riderLogin({ phone: form.value.phone, password: form.value.password })
    alert('注册成功，请登录')
    router.push('/pages/login/login')
  } catch (e) { console.error('注册失败:', e) }
  finally { loading.value = false }
}
</script>

<style lang="scss" scoped>
.page-register { min-height: 100vh; background: #f5f5f5; padding: 20px; }
.form-item { margin-bottom: 18px; }
.label { font-size: 13px; color: #666; margin-bottom: 6px; display: block; }
.input { height: 50px; padding: 0 14px; background: #f9f9f9; border-radius: 8px; font-size: 14px; width: 100%; }
.cert-upload { width: 120px; height: 120px; border: 2px dashed #ddd; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 14px; color: #999; cursor: pointer; }
.cert-img { width: 100%; height: 100%; border-radius: 8px; }
.submit-btn { margin-top: 24px; padding: 16px 0; background: #FF6B35; color: #fff; border-radius: 20px; text-align: center; font-size: 18px; font-weight: 600; cursor: pointer;
  &.loading { opacity: 0.6; }
}
</style>
