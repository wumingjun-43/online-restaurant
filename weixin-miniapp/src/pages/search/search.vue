<template>
  <div class="page-search">
    <div class="search-bar">
      <div class="search-input-wrap">
        <span class="search-icon">🔍</span>
        <input class="search-input" v-model="keyword" placeholder="搜索菜品或餐厅" @keyup.enter="doSearch" />
      </div>
      <span class="search-btn" @click="doSearch">搜索</span>
    </div>

    <div class="filters" v-if="showFilters">
      <div class="filter-group">
        <span class="filter-label">价格区间</span>
        <div class="filter-options">
          <span v-for="opt in priceOpts" :key="opt.label" class="filter-opt" :class="{ active: priceRange === opt.value }" @click="priceRange = opt.value">{{ opt.label }}</span>
        </div>
      </div>
      <div class="filter-group">
        <span class="filter-label">评分</span>
        <div class="filter-options">
          <span v-for="opt in ratingOpts" :key="opt.label" class="filter-opt" :class="{ active: minRating === opt.value }" @click="minRating = opt.value">{{ opt.label }}</span>
        </div>
      </div>
    </div>

    <div class="section" v-if="!results.length && !searching">
      <div class="section-header">
        <span class="section-title">搜索历史</span>
        <span class="clear-btn" @click="clearHistory">清除</span>
      </div>
      <div class="history-tags" v-if="searchHistory.length > 0">
        <span v-for="h in searchHistory" :key="h" class="history-tag" @click="keyword = h; doSearch()">{{ h }}</span>
      </div>
      <empty-state v-else text="暂无搜索历史" />
    </div>

    <div class="section" v-if="!results.length && !searching && searchHistory.length === 0">
      <span class="section-title">热门搜索</span>
      <div class="hot-tags">
        <span v-for="w in hotKeywords" :key="w" class="hot-tag" @click="keyword = w; doSearch()">{{ w }}</span>
      </div>
    </div>

    <div class="results" v-if="results.length">
      <dish-card v-for="item in results" :key="item.id" :item="item" />
    </div>
    <div class="searching" v-if="searching">搜索中...</div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { searchItems } from '@/api/user.js'
import DishCard from '@/components/DishCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const keyword = ref(route.query.keyword || '')
const searchHistory = ref(JSON.parse(localStorage.getItem('search_history') || '[]'))
const hotKeywords = ref(['烧烤', '火锅', '麻辣烫', '披萨', '汉堡', '拉面', '沙拉', '盖浇饭'])
const results = ref([])
const searching = ref(false)
const showFilters = ref(false)
const priceRange = ref(null)
const minRating = ref(null)

const priceOpts = [{ label: '全部', value: null }, { label: '0-30元', value: 30 }, { label: '30-50元', value: 50 }, { label: '50元以上', value: 9999 }]
const ratingOpts = [{ label: '全部', value: null }, { label: '4星以上', value: 4 }, { label: '4.5星以上', value: 4.5 }]

onMounted(() => { if (keyword.value) doSearch() })

async function doSearch() {
  if (!keyword.value.trim()) return
  searching.value = true; results.value = []
  try {
    const params = { keyword: keyword.value.trim() }
    if (priceRange.value) params.maxPrice = priceRange.value
    if (minRating.value) params.minRating = minRating.value
    const data = await searchItems(params)
    results.value = data?.records || data || []
  } catch (e) { console.error('搜索失败:', e) }
  finally { searching.value = false }

  const history = [keyword.value.trim(), ...searchHistory.value.filter(h => h !== keyword.value.trim())].slice(0, 10)
  searchHistory.value = history
  localStorage.setItem('search_history', JSON.stringify(history))
}

function clearHistory() { searchHistory.value = []; localStorage.removeItem('search_history') }
</script>

<style lang="scss" scoped>
.page-search { min-height: 100vh; background: #f5f5f5; }
.search-bar { display: flex; align-items: center; padding: 12px 16px; background: #1A56DB; gap: 10px; }
.search-input-wrap { flex: 1; display: flex; align-items: center; background: rgba(255,255,255,0.95); border-radius: 20px; padding: 8px 16px; }
.search-icon { font-size: 18px; margin-right: 8px; }
.search-input { flex: 1; font-size: 14px; border: none; outline: none; background: transparent; }
.search-btn { color: #fff; font-size: 15px; cursor: pointer; }
.filters { background: #fff; padding: 16px; margin-bottom: 10px; }
.filter-group { margin-bottom: 16px; }
.filter-label { font-size: 14px; font-weight: 600; color: #333; }
.filter-options { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 8px; }
.filter-opt { padding: 5px 16px; font-size: 12px; border: 1px solid #ddd; border-radius: 10px; color: #666; cursor: pointer;
  &.active { border-color: #1A56DB; color: #1A56DB; background: #f0f5ff; }
}
.section { padding: 16px; background: #fff; margin-bottom: 10px; }
.section-header { display: flex; justify-content: space-between; align-items: center; }
.section-title { font-size: 15px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.clear-btn { font-size: 12px; color: #999; cursor: pointer; }
.history-tags, .hot-tags { display: flex; flex-wrap: wrap; gap: 10px; }
.history-tag { padding: 6px 18px; background: #f5f5f5; border-radius: 15px; font-size: 13px; color: #333; cursor: pointer; }
.hot-tag { padding: 6px 18px; background: #fff3e0; border-radius: 15px; font-size: 13px; color: #FF6B35; cursor: pointer; }
.results { padding: 10px; }
.searching { text-align: center; padding: 80px; color: #999; }
</style>
