<template>
  <div class="page-home">
    <!-- 顶部搜索栏 -->
    <div class="search-bar">
      <router-link to="/pages/search/search" class="search-input">
        <span class="search-icon">🔍</span>
        <span class="search-placeholder">搜索菜品或餐厅</span>
      </router-link>
    </div>

    <!-- 轮播图 -->
    <div class="banner-swiper">
      <img v-for="banner in banners" :key="banner.id" :src="banner.image" class="banner-image" alt="" />
    </div>

    <div v-if="loading">
      <skeleton-loader type="rect" :count="3" />
    </div>
    <template v-else>
      <!-- 分类标签 -->
      <div class="category-scroll">
        <span
          v-for="cat in categories"
          :key="cat"
          class="category-tag"
          :class="{ active: activeCategory === cat }"
          @click="selectCategory(cat)"
        >{{ cat }}</span>
      </div>

      <!-- 推荐餐厅 -->
      <div class="section">
        <div class="section-header">
          <span class="section-title">推荐餐厅</span>
          <router-link to="/pages/search/search" class="section-more">查看全部 ›</router-link>
        </div>
        <div class="merchant-scroll">
          <merchant-card v-for="m in merchants.slice(0, 6)" :key="m.id" :item="m" />
        </div>
      </div>

      <!-- 热门推荐 -->
      <div class="section">
        <div class="section-header">
          <span class="section-title">热门推荐</span>
        </div>
        <div class="dish-grid">
          <dish-card v-for="item in hotItems" :key="item.id" :item="item" @click="goDetail(item)" />
        </div>
      </div>

      <!-- 新品推荐 -->
      <div class="section" v-if="recommendedItems.length > 0">
        <div class="section-header">
          <span class="section-title">新品尝鲜</span>
        </div>
        <div class="dish-grid">
          <dish-card v-for="item in recommendedItems.slice(0, 4)" :key="item.id" :item="item" @click="goDetail(item)" />
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getMerchants, getRecommendedItems, getHotItems } from '@/api/public.js'
import MerchantCard from '@/components/MerchantCard.vue'
import DishCard from '@/components/DishCard.vue'
import SkeletonLoader from '@/components/SkeletonLoader.vue'

const router = useRouter()
const banners = ref([
  { id: 1, image: '', title: '新用户立减20元' },
  { id: 2, image: '', title: '精选餐厅特惠' },
  { id: 3, image: '', title: '限时免配送费' },
])
const merchants = ref([])
const recommendedItems = ref([])
const hotItems = ref([])
const categories = ref(['全部', '烧烤', '火锅', '快餐', '面食', '茶饮', '甜品', '粤菜', '川菜', '湘菜'])
const activeCategory = ref('全部')
const loading = ref(true)

onMounted(async () => {
  try {
    const [merchantData, recData, hotData] = await Promise.all([
      getMerchants(), getRecommendedItems(), getHotItems(8),
    ])
    merchants.value = merchantData || []
    recommendedItems.value = recData || []
    hotItems.value = hotData || []
  } catch (e) {
    console.error('加载首页数据失败:', e)
  } finally {
    loading.value = false
  }
})

function selectCategory(cat) {
  activeCategory.value = cat
  if (cat !== '全部') {
    router.push({ path: '/pages/search/search', query: { keyword: cat } })
  }
}

function goDetail(item) {
  if (item.merchantId) {
    router.push({ path: '/pages/restaurant/detail', query: { id: item.merchantId } })
  }
}
</script>

<style lang="scss" scoped>
.page-home { padding-bottom: 20px; }

.search-bar { padding: 12px 16px; background: #1A56DB; }
.search-input {
  display: flex; align-items: center; background: rgba(255,255,255,0.95);
  border-radius: 20px; padding: 10px 16px; gap: 8px;
}
.search-icon { font-size: 18px; }
.search-placeholder { font-size: 14px; color: #999; }

.banner-swiper { height: 180px; border-radius: 0; overflow: hidden; }
.banner-image { width: 100%; height: 100%; object-fit: cover; }

.category-scroll {
  display: flex; flex-wrap: wrap; gap: 10px; background: #fff;
  padding: 12px 16px; overflow-x: auto;
}
.category-tag {
  display: inline-block; padding: 6px 18px; font-size: 13px; color: #666;
  border: 1px solid #eee; border-radius: 15px; white-space: nowrap;
  &.active { background: #1A56DB; color: #fff; border-color: #1A56DB; }
}

.section { padding: 12px 16px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.section-title { font-size: 18px; font-weight: 700; color: #333; }
.section-more { font-size: 12px; color: #1A56DB; }

.merchant-scroll { display: flex; gap: 12px; overflow-x: auto; }
.dish-grid { display: flex; flex-direction: column; gap: 12px; }
</style>
