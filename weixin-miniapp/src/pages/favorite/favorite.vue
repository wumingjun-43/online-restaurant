<template>
  <div class="page-favorite">
    <div class="fav-tabs">
      <span class="fav-tab" :class="{ active: activeTab === 0 }" @click="activeTab = 0">餐厅收藏</span>
      <span class="fav-tab" :class="{ active: activeTab === 1 }" @click="activeTab = 1">菜品收藏</span>
    </div>

    <div v-if="loading" class="loading-text">加载中...</div>
    <template v-else>
      <div class="fav-list" v-if="activeTab === 0">
        <merchant-card v-for="r in restaurants" :key="r.id" :item="r" @click="goDetail(r, false)" />
        <empty-state v-if="restaurants.length === 0" text="还没有收藏餐厅" />
      </div>
      <div class="fav-list" v-if="activeTab === 1">
        <dish-card v-for="d in dishes" :key="d.id" :item="d" @click="goDetail(d, true)" />
        <empty-state v-if="dishes.length === 0" text="还没有收藏菜品" />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getFavoriteList } from '@/api/user.js'
import MerchantCard from '@/components/MerchantCard.vue'
import DishCard from '@/components/DishCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const activeTab = ref(0)
const restaurants = ref([])
const dishes = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    const data = await getFavoriteList()
    restaurants.value = (data || []).filter(f => !f.menuItemId || f.menuItemId === 0)
    dishes.value = (data || []).filter(f => f.menuItemId && f.menuItemId > 0)
  } catch (e) { console.error('加载收藏失败:', e) }
  finally { loading.value = false }
})

function goDetail(item, isDish) {
  router.push({ path: '/pages/restaurant/detail', query: { id: isDish ? item.merchantId : item.id } })
}
</script>

<style lang="scss" scoped>
.page-favorite { min-height: 100vh; background: #f5f5f5; }
.fav-tabs { display: flex; background: #fff; border-bottom: 1px solid #eee; }
.fav-tab { flex: 1; text-align: center; padding: 12px 0; font-size: 15px; color: #666;
  &.active { color: #1A56DB; font-weight: 600; border-bottom: 2px solid #1A56DB; }
}
.fav-list { padding: 10px; }
.loading-text { text-align: center; padding: 80px; color: #999; }
</style>
