/**
 * 路由配置文件
 * 定义管理后台的所有页面路由和导航守卫
 */
import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  // 登录页（公共路由，无需登录）
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { title: '登录' },
  },
  // 后台主页（需要登录）
  {
    path: '/',
    component: () => import('@/components/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '数据概览', icon: 'Odometer' },
      },
      // 用户管理
      {
        path: 'user',
        name: 'UserManage',
        component: () => import('@/views/user/UserManageView.vue'),
        meta: { title: '用户管理', icon: 'User' },
      },
      // 商家管理
      {
        path: 'merchant',
        name: 'MerchantManage',
        component: () => import('@/views/merchant/MerchantManageView.vue'),
        meta: { title: '商家管理', icon: 'Shop' },
      },
      // 订单管理
      {
        path: 'order',
        name: 'OrderManage',
        component: () => import('@/views/order/OrderManageView.vue'),
        meta: { title: '订单管理', icon: 'List' },
      },
      // 系统设置
      {
        path: 'settings',
        name: 'Settings',
        component: () => import('@/views/settings/SettingsView.vue'),
        meta: { title: '系统设置', icon: 'Setting' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

/**
 * 全局前置守卫（路由导航前执行）
 * 用于检查登录状态，未登录则跳转到登录页
 */
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 餐饮管理后台` : '餐饮管理后台'

  // 登录页直接放行
  if (to.path === '/login') {
    next()
    return
  }

  // 从 localStorage 获取 Token
  const token = localStorage.getItem('admin_token')

  if (!token) {
    // 未登录，跳转到登录页
    ElMessage.warning('请先登录')
    next('/login')
  } else {
    // 已登录，放行
    next()
  }
})

export default router
