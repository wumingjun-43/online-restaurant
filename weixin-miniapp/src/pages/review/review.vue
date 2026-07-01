<template>
  <div class="page-review">
    <div class="section card">
      <span class="section-title">评分</span>
      <star-rating :value="rating" :show-value="true" @change="rating = $event" />
    </div>

    <div class="section card">
      <span class="section-title">评价标签</span>
      <div class="tags">
        <span v-for="tag in allTags" :key="tag" class="tag" :class="{ active: tags.includes(tag) }" @click="toggleTag(tag)">{{ tag }}</span>
      </div>
    </div>

    <div class="section card">
      <span class="section-title">评价内容</span>
      <textarea class="review-textarea" v-model="content" placeholder="分享你的用餐体验" maxlength="500" />
      <span class="char-count">{{ content.length }}/500</span>
    </div>

    <div class="section card">
      <span class="section-title">上传图片（{{ images.length }}/3）</span>
      <div class="image-grid">
        <div v-for="(img, i) in images" :key="i" class="image-item">
          <img :src="img" />
          <div class="image-remove" @click="images.splice(i, 1)">×</div>
        </div>
        <div v-if="images.length < 3" class="image-add" @click="chooseImages">+</div>
      </div>
    </div>

    <div class="submit-btn" @click="handleSubmit">提交评价</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute } from 'vue-router'
import { submitReview } from '@/api/user.js'
import StarRating from '@/components/StarRating.vue'

const route = useRoute()
const rating = ref(0)
const content = ref('')
const tags = ref([])
const images = ref([])
const orderNo = ref(route.query.orderNo || '')
const allTags = ['味道好', '配送快', '包装好', '性价比高', '分量足']

function toggleTag(tag) {
  const idx = tags.value.indexOf(tag)
  if (idx >= 0) tags.value.splice(idx, 1)
  else tags.value.push(tag)
}

function chooseImages() {
  const input = document.createElement('input')
  input.type = 'file'; input.multiple = true; input.accept = 'image/*'
  input.onchange = (e) => {
    const files = Array.from(e.target.files).slice(0, 3 - images.value.length)
    images.value = [...images.value, ...files.map(f => URL.createObjectURL(f))]
  }
  input.click()
}

async function handleSubmit() {
  if (rating.value === 0) { alert('请先评分'); return }
  try {
    await submitReview({ orderNo: orderNo.value, rating: rating.value, content: content.value, images: images.value.join(',') })
    alert('评价成功')
    setTimeout(() => window.history.back(), 1000)
  } catch (e) { console.error(e) }
}
</script>

<style lang="scss" scoped>
.page-review { min-height: 100vh; background: #f5f5f5; padding-bottom: 20px; }
.section { padding: 16px; margin-bottom: 10px; }
.section-title { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 12px; display: block; }
.tags { display: flex; flex-wrap: wrap; gap: 10px; }
.tag { padding: 5px 16px; border: 1px solid #ddd; border-radius: 10px; font-size: 12px; color: #666; cursor: pointer;
  &.active { border-color: #1A56DB; color: #1A56DB; background: #f0f5ff; }
}
.review-textarea { width: 100%; min-height: 120px; font-size: 14px; padding: 10px; background: #f9f9f9; border-radius: 8px; }
.char-count { font-size: 11px; color: #999; text-align: right; margin-top: 4px; display: block; }
.image-grid { display: flex; flex-wrap: wrap; gap: 10px; }
.image-item { position: relative; width: 110px; height: 110px; border-radius: 8px; overflow: hidden; }
.image-item img { width: 100%; height: 100%; }
.image-remove { position: absolute; top: 0; right: 0; width: 25px; height: 25px; background: rgba(0,0,0,.6); color: #fff; border-radius: 0 8px 0 12px; display: flex; align-items: center; justify-content: center; font-size: 16px; cursor: pointer; }
.image-add { width: 110px; height: 110px; border: 2px dashed #ddd; border-radius: 8px; display: flex; align-items: center; justify-content: center; font-size: 40px; color: #ccc; cursor: pointer; }
.submit-btn { margin: 24px 16px; padding: 16px 0; background: linear-gradient(135deg, #1A56DB, #4A7AF2); color: #fff; border-radius: 20px; text-align: center; font-size: 16px; font-weight: 600; cursor: pointer; }
</style>
