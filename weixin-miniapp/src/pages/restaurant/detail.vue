<template>
  <div class="page-restaurant" v-if="merchant">
    <div class="restaurant-header">
      <div class="header-top">
        <span class="merchant-name">{{ merchant.name }}</span>
        <span class="fav-btn" :class="{ active: isFavorited }" @click="toggleFavorite">
          {{ isFavorited ? '❤️' : '🤍' }}
        </span>
      </div>
      <div class="merchant-stats">
        <span class="stat">评分 {{ merchant.averageRating || '5.0' }}</span>
        <span class="stat">月售 {{ merchant.totalSales || 0 }}+</span>
        <span class="stat">配送 ¥{{ merchant.deliveryFee || 0 }}</span>
        <span class="stat">起送 ¥{{ merchant.minOrderAmount || 0 }}</span>
      </div>
    </div>

    <div class="category-nav">
      <span v-for="cat in categories" :key="cat.id" class="category-nav-item">{{ cat.name }}</span>
    </div>

    <div class="menu-list">
      <div v-for="cat in menuWithCategories" :key="cat.id" class="menu-category">
        <span class="category-title">{{ cat.name }}</span>
        <dish-card
          v-for="item in (cat.items || [])" :key="item.id"
          :item="item"
          @click="openSpec(item)"
        />
      </div>
    </div>

    <spec-selector
      :visible="specVisible"
      :item="selectedItem"
      :specs="selectedSpecs.specs"
      :tastes="selectedSpecs.tastes"
      @close="specVisible = false"
      @add="addToCart"
    />

    <bottom-bar v-if="cartCount > 0" :total-count="cartCount" @checkout="goToCart" />
  </div>
  <div class="page-restaurant" v-else>
    <skeleton-loader type="rect" :count="3" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMerchantDetail } from '@/api/public.js'
import { addFavorite, checkFavorite } from '@/api/user.js'
import DishCard from '@/components/DishCard.vue'
import SpecSelector from '@/components/SpecSelector.vue'
import BottomBar from '@/components/BottomBar.vue'
import SkeletonLoader from '@/components/SkeletonLoader.vue'

const route = useRoute()
const router = useRouter()
const merchantId = ref(Number(route.query.id) || null)
const merchant = ref(null)
const categories = ref([])
const menuWithCategories = ref([])
const isFavorited = ref(false)
const specVisible = ref(false)
const selectedItem = ref(null)
const selectedSpecs = ref({ specs: [], tastes: [] })
const cartCount = ref(0)

onMounted(async () => {
  if (!merchantId.value) { alert('餐厅ID不存在'); return }
  try {
    const data = await getMerchantDetail(merchantId.value)
    merchant.value = data.merchant || data
    menuWithCategories.value = data.categories || data.menuWithCategories || []
    categories.value = menuWithCategories.value.map(c => ({ id: c.id, name: c.name }))
    menuWithCategories.value.forEach(cat => { if (cat.items) cartCount.value += cat.items.length })
    try { isFavorited.value = await checkFavorite(merchantId.value) } catch (e) {}
  } catch (e) { console.error('加载餐厅详情失败:', e) }
})

async function toggleFavorite() {
  if (isFavorited.value) {
    await removeFavorite(merchantId.value)
    isFavorited.value = false
  } else {
    await addFavorite(merchantId.value)
    isFavorited.value = true
  }
}

function openSpec(item) {
  selectedItem.value = item
  const specs = []
  const tastes = []
  if (item.specs) {
    item.specs.forEach(s => {
      if (s.specName === '规格' || s.specName === '份量') specs.push(s)
      else tastes.push(s)
    })
  }
  selectedSpecs.value = { specs, tastes }
  specVisible.value = true
}

function addToCart(payload) {
  cartCount.value += payload.quantity
  alert('已加入购物车')
  setTimeout(() => router.push('/pages/cart/cart'), 1000)
}

function goToCart() { router.push('/pages/cart/cart') }
</script>

<script>
import { removeFavorite } from '@/api/user.js'
export default { methods: { removeFavorite } }
</script>

<style lang="scss" scoped>
.page-restaurant { min-height: 100vh; background: #f5f5f5; padding-bottom: 80px; }
.restaurant-header { padding: 20px; color: #fff; background: #1A56DB; }
.header-top { display: flex; justify-content: space-between; align-items: center; }
.merchant-name { font-size: 25px; font-weight: 700; }
.fav-btn { font-size: 28px; &.active { transform: scale(1.2); } }
.merchant-stats { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 12px; }
.stat { font-size: 12px; background: rgba(255,255,255,0.2); padding: 2px 10px; border-radius: 10px; }
.category-nav { background: #fff; white-space: nowrap; padding: 10px 0; border-bottom: 1px solid #eee; position: sticky; top: 0; z-index: 10; overflow-x: auto; }
.category-nav-item { display: inline-block; padding: 5px 18px; margin: 0 5px; font-size: 13px; color: #666; border-radius: 10px; }
.menu-list { padding: 10px; }
.menu-category { margin-bottom: 16px; }
.category-title { font-size: 15px; font-weight: 600; color: #333; padding: 10px 0; display: block; }
</style>
