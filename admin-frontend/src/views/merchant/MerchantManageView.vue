<template>
  <!-- 商家管理页面 -->
  <div class="merchant-manage-view">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="关键词">
          <el-input
            v-model="searchForm.keyword"
            placeholder="商家名称"
            clearable
            style="width: 240px"
          />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.approvalStatus" placeholder="全部" clearable style="width: 160px">
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon> 重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="商家名称" width="180" />
        <el-table-column prop="phone" label="联系电话" width="140" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="审核状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getApprovalTagType(row.approvalStatus)">
              {{ getApprovalText(row.approvalStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="营业状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.businessStatus === 1 ? 'success' : 'info'">
              {{ row.businessStatus === 1 ? '营业中' : '打烊' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalSales" label="总销量" width="100" />
        <el-table-column prop="createTime" label="入驻时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.approvalStatus === 0">
              <el-button type="success" size="small" @click="handleApprove(row.id, true)">通过</el-button>
              <el-button type="danger" size="small" @click="handleApprove(row.id, false)">拒绝</el-button>
            </template>
            <el-button type="primary" size="small" plain @click="handleView(row)">查看详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- 商家详情对话框 -->
    <el-dialog v-model="dialogVisible" title="商家详情" width="600px">
      <el-descriptions :column="2" border v-if="currentMerchant">
        <el-descriptions-item label="商家名称">{{ currentMerchant.name }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentMerchant.phone }}</el-descriptions-item>
        <el-descriptions-item label="店铺地址" :span="2">{{ currentMerchant.address }}</el-descriptions-item>
        <el-descriptions-item label="配送半径">{{ currentMerchant.deliveryRadius }} km</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ currentMerchant.deliveryFee }}</el-descriptions-item>
        <el-descriptions-item label="起送金额">¥{{ currentMerchant.minOrderAmount }}</el-descriptions-item>
        <el-descriptions-item label="总销量">{{ currentMerchant.totalSales }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 商家管理页面
 * 展示商家列表、搜索、审核商家
 */
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getMerchantList, approveMerchant } from '@/api/merchant'

const searchForm = ref({ keyword: '', approvalStatus: null })
const tableData = ref([])
const loading = ref(false)

const pagination = ref({
  currentPage: 1,
  pageSize: 10,
  total: 0,
})

const dialogVisible = ref(false)
const currentMerchant = ref(null)

/**
 * 加载商家列表
 */
async function loadData() {
  loading.value = true
  try {
    const data = await getMerchantList({
      currentPage: pagination.value.currentPage,
      pageSize: pagination.value.pageSize,
      keyword: searchForm.value.keyword,
    })
    tableData.value = data.list
    pagination.value.total = data.total
  } catch (error) {
    console.error('加载商家列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 审核商家
 */
async function handleApprove(merchantId, approved) {
  try {
    await approveMerchant(merchantId, approved, approved ? '' : '不符合入驻标准')
    ElMessage.success(approved ? '审核通过' : '已拒绝')
    loadData()
  } catch {
    // 错误已在拦截器中处理
  }
}

/**
 * 查看商家详情
 */
function handleView(row) {
  currentMerchant.value = row
  dialogVisible.value = true
}

/**
 * 重置搜索
 */
function resetSearch() {
  searchForm.value.keyword = ''
  searchForm.value.approvalStatus = null
  pagination.value.currentPage = 1
  loadData()
}

/**
 * 获取审核状态文本
 */
function getApprovalText(status) {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

/**
 * 获取审核状态标签类型
 */
function getApprovalTagType(status) {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.merchant-manage-view {
  .search-card {
    :deep(.el-card__body) {
      padding-bottom: 2px;
    }
  }

  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
