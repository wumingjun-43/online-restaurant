<template>
  <!-- 数据概览页面 -->
  <div class="dashboard-view">
    <!-- 统计卡片行 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #409EFF">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #67C23A">
            <el-icon><Shop /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalMerchants }}</div>
            <div class="stat-label">商家数量</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #E6A23C">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayOrders }}</div>
            <div class="stat-label">今日订单</div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #F56C6C">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ stats.todayRevenue }}</div>
            <div class="stat-label">今日收入</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>订单趋势（近7天）</span>
          </template>
          <div ref="chartRef" style="height: 350px"></div>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>商家占比</span>
          </template>
          <div ref="pieChartRef" style="height: 350px"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 待审核商家列表 -->
    <el-card shadow="hover" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>待审核商家</span>
          <el-button type="primary" link @click="$router.push('/merchant')">查看全部</el-button>
        </div>
      </template>
      <el-table :data="pendingMerchants" stripe>
        <el-table-column prop="name" label="商家名称" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button type="success" size="small" @click="handleApprove(row.id, true)">通过</el-button>
            <el-button type="danger" size="small" @click="handleApprove(row.id, false)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 数据概览页面
 * 展示平台核心运营数据和待办事项
 */
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Shop, Document, Money } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { approveMerchant } from '@/api/merchant'
import request from '@/utils/request'

// 统计数据
const stats = ref({
  totalUsers: 0,
  totalMerchants: 0,
  todayOrders: 0,
  todayRevenue: '0.00',
})

// 待审核商家列表
const pendingMerchants = ref([])

// 图表数据
const chartData = ref({
  orderTrend: [],
  revenueTrend: [],
  merchantDistribution: [],
})

const chartRef = ref(null)
const pieChartRef = ref(null)

let lineChart = null
let pieChart = null

/**
 * 加载仪表盘数据
 */
async function loadDashboardData() {
  try {
    const data = await request.get('/admin/dashboard/data')
    if (data) {
      stats.value = {
        totalUsers: data.totalUsers ?? 0,
        totalMerchants: data.totalMerchants ?? 0,
        todayOrders: data.todayOrders ?? 0,
        todayRevenue: (data.todayRevenue ?? '0.00').toString(),
      }
      chartData.value = {
        orderTrend: data.orderTrend ?? [],
        revenueTrend: data.revenueTrend ?? [],
        merchantDistribution: data.merchantDistribution ?? [],
      }
    }
    // 加载待审核商家
    const pending = await request.get('/admin/merchant/pending')
    if (pending) {
      pendingMerchants.value = pending.map((m) => ({
        id: m.id,
        name: m.name,
        phone: m.phone,
        address: m.address,
        createTime: m.createTime,
      }))
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  }
}

/**
 * 初始化图表
 */
function initCharts() {
  // 订单趋势折线图
  if (chartRef.value) {
    lineChart = echarts.init(chartRef.value)
    const orderTrend = chartData.value.orderTrend
    // 生成近7天的日期标签
    const today = new Date()
    const labels = []
    for (let i = 6; i >= 0; i--) {
      const d = new Date(today)
      d.setDate(d.getDate() - i)
      labels.push(`${d.getMonth() + 1}/${d.getDate()}`)
    }
    lineChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: labels,
      },
      yAxis: { type: 'value' },
      series: [
        {
          name: '订单量',
          type: 'line',
          smooth: true,
          data: orderTrend.length > 0 ? orderTrend : [0, 0, 0, 0, 0, 0, 0],
          itemStyle: { color: '#409EFF' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64,158,255,0.3)' },
              { offset: 1, color: 'rgba(64,158,255,0.05)' },
            ]),
          },
        },
      ],
    })
  }

  // 商家占比饼图
  if (pieChartRef.value) {
    pieChart = echarts.init(pieChartRef.value)
    const distribution = chartData.value.merchantDistribution
    const pieData = distribution.length > 0
      ? distribution.map(item => ({ name: item.name, value: item.value }))
      : [{ name: '暂无数据', value: 1 }]
    pieChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '0%', left: 'center' },
      series: [
        {
          name: '商家类型',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          data: pieData,
          itemStyle: {
            borderRadius: 5,
          },
        },
      ],
    })
  }
}

/**
 * 处理商家审核
 */
async function handleApprove(merchantId, approved) {
  try {
    await ElMessageBox.confirm(
      approved ? '确定要通过该商家审核吗？' : '确定要拒绝该商家申请吗？',
      '提示',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning' }
    )

    await approveMerchant(merchantId, approved, approved ? '' : '资料不完整')

    ElMessage.success(approved ? '审核通过' : '已拒绝')

    // 从列表中移除
    pendingMerchants.value = pendingMerchants.value.filter((m) => m.id !== merchantId)
  } catch {
    // 用户取消
  }
}

/**
 * 清理图表实例，防止内存泄漏
 */
function disposeCharts() {
  if (lineChart) {
    lineChart.dispose()
    lineChart = null
  }
  if (pieChart) {
    pieChart.dispose()
    pieChart = null
  }
}

onMounted(() => {
  loadDashboardData()
  initCharts()
})

onUnmounted(() => {
  disposeCharts()
})
</script>

<style lang="scss" scoped>
.dashboard-view {
  .stat-cards {
    .stat-card {
      :deep(.el-card__body) {
        display: flex;
        align-items: center;
        gap: 16px;
        padding: 20px;
      }

      .stat-icon {
        width: 56px;
        height: 56px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 24px;
      }

      .stat-value {
        font-size: 24px;
        font-weight: bold;
        color: #303133;
      }

      .stat-label {
        font-size: 13px;
        color: #909399;
        margin-top: 4px;
      }
    }
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
