<template>
  <!-- 系统设置页面 -->
  <div class="settings-view">
    <el-tabs v-model="activeTab">
      <!-- 系统配置 -->
      <el-tab-pane label="系统配置" name="config">
        <el-card>
          <el-form :model="configForm" label-width="160px" style="max-width: 600px">
            <el-form-item label="平台佣金比例">
              <el-input-number v-model="configForm.commissionRate" :min="0" :max="100" :step="1" />
              <span style="margin-left: 12px; color: #909399">%</span>
            </el-form-item>
            <el-form-item label="单笔订单最高补贴">
              <el-input-number v-model="configForm.maxSubsidy" :min="0" :precision="2" />
              <span style="margin-left: 12px; color: #909399">元</span>
            </el-form-item>
            <el-form-item label="订单超时时间">
              <el-input-number v-model="configForm.timeoutMinutes" :min="5" :max="60" :step="5" />
              <span style="margin-left: 12px; color: #909399">分钟</span>
            </el-form-item>
            <el-form-item label="未支付自动取消">
              <el-input-number v-model="configForm.autoCancelMinutes" :min="5" :max="60" :step="5" />
              <span style="margin-left: 12px; color: #909399">分钟</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveConfig">保存配置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-tab-pane>

      <!-- 轮播图管理 -->
      <el-tab-pane label="轮播图管理" name="banner">
        <el-card>
          <el-button type="primary" size="small" style="margin-bottom: 16px" @click="addBanner">
            添加轮播图
          </el-button>
          <el-table :data="banners" stripe>
            <el-table-column prop="title" label="标题" />
            <el-table-column label="图片" width="120">
              <template #default="{ row }">
                <el-image
                  style="width: 80px; height: 45px"
                  :src="row.imageUrl"
                  fit="cover"
                />
              </template>
            </el-table-column>
            <el-table-column label="排序" width="80">
              <template #default="{ row }">
                <el-input-number v-model="row.sortOrder" :min="0" size="small" />
              </template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-switch v-model="row.enabled" active-text="启用" inactive-text="停用" />
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="danger" size="small" link @click="removeBanner(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>

      <!-- 敏感词管理 -->
      <el-tab-pane label="敏感词管理" name="sensitive">
        <el-card>
          <el-button type="primary" size="small" style="margin-bottom: 16px" @click="addSensitiveWord">
            添加敏感词
          </el-button>
          <el-table :data="sensitiveWords" stripe>
            <el-table-column prop="word" label="敏感词" />
            <el-table-column label="操作" width="100">
              <template #default="{ row }">
                <el-button type="danger" size="small" link @click="removeSensitiveWord(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
/**
 * 系统设置页面
 * 包含系统配置、轮播图管理、敏感词管理等子页面
 */
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('config')

// 系统配置表单
const configForm = ref({
  commissionRate: 15,
  maxSubsidy: 5.00,
  timeoutMinutes: 30,
  autoCancelMinutes: 15,
})

// 轮播图列表
const banners = ref([
  { id: 1, title: '新用户首单立减10元', imageUrl: '/upload/banner1.jpg', sortOrder: 1, enabled: true },
  { id: 2, title: '周末家庭套餐特惠', imageUrl: '/upload/banner2.jpg', sortOrder: 2, enabled: true },
])

// 敏感词列表
const sensitiveWords = ref(['违法', '诈骗', '赌博'])

/**
 * 保存系统配置
 */
function handleSaveConfig() {
  ElMessage.success('配置已保存')
}

/**
 * 添加轮播图
 */
function addBanner() {
  ElMessage.info('请选择轮播图图片和链接')
}

/**
 * 删除轮播图
 */
function removeBanner(row) {
  banners.value = banners.value.filter((b) => b.id !== row.id)
  ElMessage.success('已删除')
}

/**
 * 添加敏感词
 */
function addSensitiveWord() {
  const word = prompt('请输入敏感词:')
  if (word) {
    sensitiveWords.value.push(word)
    ElMessage.success('已添加')
  }
}

/**
 * 删除敏感词
 */
function removeSensitiveWord(row) {
  sensitiveWords.value = sensitiveWords.value.filter((w) => w !== row.word)
  ElMessage.success('已删除')
}
</script>

<style lang="scss" scoped>
.settings-view {
  :deep(.el-card) {
    margin-bottom: 16px;
  }
}
</style>
