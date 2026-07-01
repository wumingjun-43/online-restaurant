<template>
  <div class="dish-card" @click="$emit('click', item)">
    <img class="dish-image" :src="item.image || ''" alt="" />
    <div class="dish-info">
      <span class="dish-name text-ellipsis">{{ item.name }}</span>
      <span class="dish-desc text-multi-ellipsis" v-if="item.description">{{ item.description }}</span>
      <div class="dish-meta">
        <div class="dish-price">
          <span class="price-current">¥{{ item.price }}</span>
          <span class="price-original" v-if="item.originalPrice">¥{{ item.originalPrice }}</span>
        </div>
        <div class="dish-sales">
          <span class="sales-text">月售 {{ item.sales || 0 }}+</span>
          <span class="rating-text" v-if="item.rating">评分 {{ item.rating }}</span>
        </div>
      </div>
      <div class="dish-tags" v-if="item.tags">
        <span v-for="(tag, i) in tagList" :key="i" class="tag-tag">{{ tag }}</span>
      </div>
    </div>
    <slot name="action" :item="item" />
  </div>
</template>

<script setup>
import { computed } from 'vue'
const props = defineProps({ item: { type: Object, required: true } })
const tagList = computed(() => props.item.tags ? props.item.tags.split(',').filter(t => t.trim()) : [])
</script>

<style lang="scss" scoped>
.dish-card { display: flex; padding: 12px; background: #fff; border-radius: 8px; margin-bottom: 10px; box-shadow: 0 1px 4px rgba(0,0,0,0.06); cursor: pointer; }
.dish-image { width: 100px; height: 100px; border-radius: 8px; flex-shrink: 0; background: #f5f5f5; object-fit: cover; }
.dish-info { flex: 1; margin-left: 12px; display: flex; flex-direction: column; justify-content: space-between; min-width: 0; }
.dish-name { font-size: 15px; font-weight: 600; color: #333; }
.dish-desc { font-size: 11px; color: #999; margin-top: 2px; }
.dish-meta { display: flex; justify-content: space-between; align-items: baseline; margin-top: 6px; }
.price-current { font-size: 20px; font-weight: bold; color: #FF6B35; }
.price-original { font-size: 11px; color: #999; text-decoration: line-through; margin-left: 4px; }
.sales-text { font-size: 11px; color: #999; }
.rating-text { font-size: 11px; color: #FFC107; margin-left: 8px; }
.dish-tags { display: flex; flex-wrap: wrap; gap: 4px; margin-top: 6px; }
.tag-tag { font-size: 10px; color: #FF6B35; border: 1px solid #FF6B35; padding: 1px 6px; border-radius: 3px; }
</style>
