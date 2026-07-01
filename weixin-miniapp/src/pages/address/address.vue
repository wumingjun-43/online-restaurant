<template>
  <div class="page-address">
    <div v-for="addr in addresses" :key="addr.id" class="address-item card">
      <div class="addr-main">
        <span class="receiver">{{ addr.receiverName }} {{ addr.receiverPhone }}</span>
        <span class="default-badge" v-if="addr.isDefault">默认</span>
      </div>
      <span class="detail">{{ fullAddress(addr) }}</span>
      <div class="addr-actions">
        <span class="action" @click="editAddress(addr.id)">编辑</span>
        <span class="action" @click="setDefault(addr.id)" v-if="!addr.isDefault">设为默认</span>
        <span class="action danger" @click="handleDelete(addr.id)">删除</span>
      </div>
    </div>
    <div class="add-btn" @click="addAddress">
      <span>+</span><span>新增收货地址</span>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAddressList, deleteAddress, setDefaultAddress } from '@/api/user.js'

const addresses = ref([])
onMounted(async () => { try { addresses.value = await getAddressList() } catch (e) { console.error(e) } })

function fullAddress(addr) {
  return [addr.province, addr.city, addr.district, addr.detailAddress].filter(Boolean).join('')
}

async function handleDelete(id) {
  if (!confirm('确定删除该地址吗？')) return
  await deleteAddress(id)
  addresses.value = await getAddressList()
}

async function setDefault(id) {
  await setDefaultAddress(id)
  addresses.value = await getAddressList()
}

function editAddress(id) { alert('编辑地址功能 — 请对接后端 API') }
function addAddress() { alert('新增地址功能 — 请对接后端 API') }
</script>

<style lang="scss" scoped>
.page-address { min-height: 100vh; background: #f5f5f5; padding: 10px; }
.address-item { padding: 16px; margin-bottom: 10px; }
.addr-main { display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px; }
.receiver { font-size: 14px; font-weight: 600; color: #333; }
.default-badge { font-size: 11px; color: #1A56DB; border: 1px solid #1A56DB; padding: 2px 8px; border-radius: 4px; }
.detail { font-size: 12px; color: #666; display: block; margin-bottom: 10px; }
.addr-actions { display: flex; gap: 16px; }
.action { font-size: 12px; color: #1A56DB; cursor: pointer; }
.action.danger { color: #DC3545; }
.add-btn { display: flex; align-items: center; justify-content: center; gap: 8px; padding: 20px; background: #fff; border-radius: 12px; color: #1A56DB; font-size: 15px; cursor: pointer; }
</style>
