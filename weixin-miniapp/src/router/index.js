import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/pages/index/index' },
  { path: '/pages/index/index', name: 'Index', component: () => import('@/pages/index/index.vue') },
  { path: '/pages/orders/orders', name: 'Orders', component: () => import('@/pages/orders/orders.vue') },
  { path: '/pages/favorite/favorite', name: 'Favorite', component: () => import('@/pages/favorite/favorite.vue') },
  { path: '/pages/profile/profile', name: 'Profile', component: () => import('@/pages/profile/profile.vue') },
  { path: '/pages/login/login', name: 'Login', component: () => import('@/pages/login/login.vue') },
  { path: '/pages/restaurant/detail', name: 'RestaurantDetail', component: () => import('@/pages/restaurant/detail.vue') },
  { path: '/pages/search/search', name: 'Search', component: () => import('@/pages/search/search.vue') },
  { path: '/pages/cart/cart', name: 'Cart', component: () => import('@/pages/cart/cart.vue') },
  { path: '/pages/order-confirm/order-confirm', name: 'OrderConfirm', component: () => import('@/pages/order-confirm/order-confirm.vue') },
  { path: '/pages/order-detail/order-detail', name: 'OrderDetail', component: () => import('@/pages/order-detail/order-detail.vue') },
  { path: '/pages/review/review', name: 'Review', component: () => import('@/pages/review/review.vue') },
  { path: '/pages/address/address', name: 'Address', component: () => import('@/pages/address/address.vue') },
  { path: '/pages/coupon/coupon', name: 'Coupon', component: () => import('@/pages/coupon/coupon.vue') },
  { path: '/pages/member/member', name: 'Member', component: () => import('@/pages/member/member.vue') },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 }),
})

export default router
