<template>
  <div class="page-member">
    <div class="member-header">
      <span class="member-title">会员中心</span>
      <div class="points-card">
        <span class="points-value">{{ userInfo?.points || 0 }}</span>
        <span class="points-label">我的积分</span>
      </div>
    </div>

    <div class="card">
      <span class="section-title">会员等级</span>
      <div class="level-tabs">
        <span class="level-tab">铜牌会员</span>
        <span class="level-tab active">银牌会员</span>
        <span class="level-tab">金牌会员</span>
        <span class="level-tab">钻石会员</span>
      </div>
    </div>

    <div class="card">
      <span class="section-title">会员权益</span>
      <div class="benefit-item">🎫 每月领取专属优惠券</div>
      <div class="benefit-item">💰 消费累积积分，兑换优惠</div>
      <div class="benefit-item">🚀 优先配送权</div>
      <div class="benefit-item">🎂 生日专属福利</div>
    </div>

    <div class="card">
      <span class="section-title">积分说明</span>
      <div class="tip-item">• 每消费1元获得1积分</div>
      <div class="tip-item">• 积分可兑换优惠券或抵扣现金</div>
      <div class="tip-item">• 积分有效期为1年</div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth.js'
import { getUserInfo } from '@/api/user.js'

const auth = useAuthStore()
const userInfo = ref(null)
onMounted(async () => {
  if (auth.isLoggedIn) { try { userInfo.value = await getUserInfo() } catch (e) { console.error(e) } }
})
</script>

<style lang="scss" scoped>
.page-member { min-height: 100vh; background: #f5f5f5; }
.member-header { background: linear-gradient(135deg, #1A56DB, #4A7AF2); padding: 40px 20px; color: #fff; text-align: center; }
.member-title { font-size: 22px; font-weight: 700; display: block; margin-bottom: 20px; }
.points-card { display: flex; flex-direction: column; align-items: center; }
.points-value { font-size: 45px; font-weight: 700; }
.points-label { font-size: 14px; opacity: 0.8; }
.section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.level-tabs { display: flex; gap: 8px; }
.level-tab { flex: 1; text-align: center; padding: 10px 0; font-size: 12px; color: #666; border: 1px solid #eee; border-radius: 8px;
  &.active { border-color: #1A56DB; color: #1A56DB; background: #f0f5ff; }
}
.benefit-item, .tip-item { font-size: 13px; color: #666; padding: 10px 0; border-bottom: 1px solid #f5f5f5; }
</style>
