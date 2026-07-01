<template>
  <!-- 订单管理页面 -->
  <div class="order-manage-view">
    <el-card shadow="never" class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单编号">
          <el-input v-model="searchForm.orderNo" placeholder="输入订单编号" clearable style="width: 220px" />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.orderStatus" placeholder="全部" clearable style="width: 160px">
            <el-option label="待支付" :value="0" />
            <el-option label="待确认" :value="1" />
            <el-option label="制作中" :value="2" />
            <el-option label="待取餐" :value="3" />
            <el-option label="配送中" :value="4" />
            <el-option label="已完成" :value="5" />
            <el-option label="已取消" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon> 搜索
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="orderNo" label="订单编号" width="200" />
        <el-table-column label="商家" width="150">
          <template #default="{ row }">{{ row.merchantName }}</template>
        </el-table-column>
        <el-table-column label="实付金额" width="120">
          <template #default="{ row }">
            <span style="color: #F56C6C; font-weight: bold">¥{{ row.actualAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.orderStatus)">
              {{ getStatusText(row.orderStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="deliveryAddress" label="收货地址" show-overflow-tooltip />
        <el-table-column prop="createTime" label="下单时间" width="180" />
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" link @click="handleView(row)">查看</el-button>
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

    <!-- 订单详情对话框 -->
    <el-dialog v-model="dialogVisible" :title="'订单详情 - ' + currentOrder.orderNo" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusTagType(currentOrder.orderStatus)">
            {{ getStatusText(currentOrder.orderStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商家">{{ currentOrder.merchantName }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.deliveryAddress }}</el-descriptions-item>
        <el-descriptions-item label="订单金额">¥{{ currentOrder.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="配送费">¥{{ currentOrder.deliveryFee }}</el-descriptions-item>
        <el-descriptions-item label="优惠金额">¥{{ currentOrder.discountAmount }}</el-descriptions-item>
        <el-descriptions-item label="实付金额" :span="2">
          <span style="color: #F56C6C; font-size: 18px; font-weight: bold">¥{{ currentOrder.actualAmount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentOrder.remark || '无' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ currentOrder.createTime }}</el-descriptions-item>
        <el-descriptions-item label="预计送达">{{ currentOrder.estimatedDeliveryTime || '未设置' }}</el-descriptions-item>
      </el-descriptions>

      <!-- 订单明细 -->
      <div style="margin-top: 20px">
        <h4 style="margin-bottom: 12px">订单明细</h4>
        <el-table :data="currentOrder.items || []" border size="small">
          <el-table-column prop="menuItemName" label="菜品" />
          <el-table-column prop="price" label="单价" width="80" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column label="小计" width="80">
            <template #default="{ row }">¥{{ (row.price * row.quantity).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 订单管理页面
 * 展示订单列表、搜索、查看订单详情
 */
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import request from '@/utils/request'

// 订单列表数据
const searchForm = ref({ orderNo: '', orderStatus: null })
const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const currentOrder = ref({})

const pagination = ref({ currentPage: 1, pageSize: 10, total: 0 })

/**
 * 加载订单列表
 */
async function loadData() {
  loading.value = true
  try {
    const data = await request.get('/admin/order', {
      params: {
        currentPage: pagination.value.currentPage,
        pageSize: pagination.value.pageSize,
        orderNo: searchForm.value.orderNo,
        orderStatus: searchForm.value.orderStatus,
      },
    })
    tableData.value = (data && data.list) || data || []
    pagination.value.total = (data && data.total) || 0
  } catch (error) {
    console.error('加载订单列表失败:', error)
    tableData.value = []
    pagination.value.total = 0
  } finally {
    loading.value = false
  }
}

async function handleView(row) {
  try {
    const detail = await request.get(`/admin/order/${row.orderNo}`)
    currentOrder.value = detail || row
    dialogVisible.value = true
  } catch {
    currentOrder.value = row
    dialogVisible.value = true
  }
}

function getStatusText(status) {
  const map = { 0: '待支付', 1: '待确认', 2: '制作中', 3: '待取餐', 4: '配送中', 5: '已完成', 6: '已取消' }
  return map[status] || '未知'
}

function getStatusTagType(status) {
  const map = { 0: 'info', 1: 'warning', 2: '', 3: '', 4: 'primary', 5: 'success', 6: 'danger' }
  return map[status] || 'info'
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.order-manage-view {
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
