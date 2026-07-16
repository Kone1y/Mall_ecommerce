import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', component: () => import('@/views/Home.vue') },
  { path: '/login', component: () => import('@/views/Login.vue') },
  { path: '/register', component: () => import('@/views/Register.vue') },
  { path: '/product', component: () => import('@/views/ProductList.vue') },
  { path: '/product/:id', component: () => import('@/views/ProductDetail.vue') },
  { path: '/cart', component: () => import('@/views/Cart.vue') },
  { path: '/order', component: () => import('@/views/OrderList.vue') },
  { path: '/center', component: () => import('@/views/UserCenter.vue') },
  // 后台管理
  { path: '/admin', component: () => import('@/views/admin/Layout.vue'), children: [
    { path: '', redirect: '/admin/dashboard' },
    { path: 'dashboard', component: () => import('@/views/admin/Dashboard.vue') },
    { path: 'brand', component: () => import('@/views/admin/BrandManage.vue') },
    { path: 'category', component: () => import('@/views/admin/CategoryManage.vue') },
    { path: 'spu', component: () => import('@/views/admin/SpuManage.vue') },
    { path: 'coupon', component: () => import('@/views/admin/CouponManage.vue') },
    { path: 'order', component: () => import('@/views/admin/OrderManage.vue') },
  ]}
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
