<template>
  <div class="spec-selector-mask" v-if="visible" @click="close">
    <div class="spec-selector-content" @click.stop>
      <div class="spec-header">
        <span class="spec-title">{{ item?.name || '' }}</span>
        <span class="spec-close" @click="close">×</span>
      </div>

      <div class="spec-section" v-if="specs.length > 0">
        <span class="spec-label">规格</span>
        <div class="spec-options">
          <div v-for="spec in specs" :key="spec.id" class="spec-option" :class="{ active: selectedSpec === spec.id }" @click="selectSpec(spec.id)">
            <span>{{ spec.name }}</span>
            <span class="spec-price" v-if="spec.priceAdjustment > 0">+¥{{ spec.priceAdjustment }}</span>
          </div>
        </div>
      </div>

      <div class="spec-section" v-if="tastes.length > 0">
        <span class="spec-label">口味</span>
        <div class="spec-options">
          <div v-for="taste in tastes" :key="taste.id" class="spec-option" :class="{ active: selectedTaste === taste.id }" @click="selectTaste(taste.id)">
            <span>{{ taste.specValue }}</span>
          </div>
        </div>
      </div>

      <div class="spec-section">
        <span class="spec-label">数量</span>
        <div class="quantity-control">
          <span class="qty-btn" :class="{ disabled: quantity <= 1 }" @click="quantity > 1 && quantity--">−</span>
          <span class="qty-value">{{ quantity }}</span>
          <span class="qty-btn" @click="quantity++">+</span>
        </div>
      </div>

      <div class="spec-section" v-if="showRemark">
        <span class="spec-label">备注</span>
        <input class="spec-remark-input" v-model="remark" placeholder="如：不要葱、少盐等" maxlength="255" />
      </div>

      <div class="spec-footer">
        <span class="spec-add-price">¥{{ totalPrice }}</span>
        <div class="spec-add-btn" @click="confirm">加入购物车</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
const props = defineProps({ visible: { type: Boolean, default: false }, item: { type: Object, default: null }, specs: { type: Array, default: () => [] }, tastes: { type: Array, default: () => [] }, showRemark: { type: Boolean, default: true } })
const emit = defineEmits(['close', 'add'])
const selectedSpec = ref(null)
const selectedTaste = ref(null)
const quantity = ref(1)
const remark = ref('')

const totalPrice = computed(() => {
  let price = props.item?.price || 0
  const s = props.specs.find(sp => sp.id === selectedSpec.value)
  if (s) price += (s.priceAdjustment || 0)
  return (price * quantity.value).toFixed(2)
})

function selectSpec(id) { selectedSpec.value = selectedSpec.value === id ? null : id }
function selectTaste(id) { selectedTaste.value = id }
function confirm() {
  emit('add', { item: props.item, specId: selectedSpec.value, tasteId: selectedTaste.value, quantity: quantity.value, remark: remark.value, totalPrice: totalPrice.value })
  emit('close')
}
function close() { emit('close') }

watch(() => props.visible, (val) => {
  if (val) { selectedSpec.value = null; selectedTaste.value = null; quantity.value = 1; remark.value = '' }
})
</script>

<style lang="scss" scoped>
.spec-selector-mask { position: fixed; inset: 0; background: rgba(0,0,0,.5); z-index: 999; display: flex; align-items: flex-end; }
.spec-selector-content { width: 100%; background: #fff; border-radius: 16px 16px 0 0; padding: 20px; max-height: 80vh; overflow-y: auto; }
.spec-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.spec-title { font-size: 16px; font-weight: 600; color: #333; }
.spec-close { font-size: 28px; color: #999; width: 35px; height: 35px; display: flex; align-items: center; justify-content: center; cursor: pointer; }
.spec-section { margin-bottom: 20px; }
.spec-label { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 10px; display: block; }
.spec-options { display: flex; flex-wrap: wrap; gap: 10px; }
.spec-option { padding: 8px 20px; border: 1px solid #ddd; border-radius: 6px; font-size: 13px; color: #666; cursor: pointer;
  &.active { border-color: #1A56DB; color: #1A56DB; background: #f0f5ff; }
}
.spec-price { font-size: 11px; color: #FF6B35; margin-left: 4px; }
.quantity-control { display: flex; align-items: center; gap: 16px; }
.qty-btn { width: 28px; height: 28px; border: 1px solid #ddd; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 18px; color: #666; cursor: pointer;
  &.disabled { opacity: 0.3; }
}
.qty-value { font-size: 18px; font-weight: 600; min-width: 20px; text-align: center; }
.spec-remark-input { width: 100%; height: 50px; padding: 0 12px; background: #f9f9f9; border-radius: 6px; font-size: 13px; }
.spec-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 16px; border-top: 1px solid #eee; }
.spec-add-price { font-size: 22px; font-weight: bold; color: #FF6B35; }
.spec-add-btn { background: linear-gradient(135deg, #1A56DB, #4A7AF2); color: #fff; padding: 10px 30px; border-radius: 20px; font-size: 14px; font-weight: 600; cursor: pointer; }
</style>
