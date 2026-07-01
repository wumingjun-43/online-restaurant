import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/pages/login/login' },
  { path: '/pages/login/login', name: 'Login', component: () => import('@/pages/login/login.vue') },
  { path: '/pages/register/register', name: 'Register', component: () => import('@/pages/register/register.vue') },
  { path: '/pages/home/home', name: 'Home', component: () => import('@/pages/home/home.vue') },
  { path: '/pages/ongoing-orders/ongoing-orders', name: 'OngoingOrders', component: () => import('@/pages/ongoing-orders/ongoing-orders.vue') },
  { path: '/pages/income/income', name: 'Income', component: () => import('@/pages/income/income.vue') },
  { path: '/pages/order-detail/order-detail', name: 'OrderDetail', component: () => import('@/pages/order-detail/order-detail.vue') },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

export default router
