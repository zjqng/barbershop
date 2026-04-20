import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'member',
        name: 'Member',
        component: () => import('@/views/member/MemberList.vue'),
        meta: { title: '会员管理', icon: 'User' }
      },
      {
        path: 'booking',
        name: 'Booking',
        component: () => import('@/views/booking/BookingList.vue'),
        meta: { title: '预约管理', icon: 'Calendar' }
      },
      {
        path: 'product',
        name: 'Product',
        component: () => import('@/views/product/ProductList.vue'),
        meta: { title: '商品管理', icon: 'Goods' }
      },
      {
        path: 'service',
        name: 'Service',
        component: () => import('@/views/service/ServiceList.vue'),
        meta: { title: '服务管理', icon: 'Operation' }
      },
      {
        path: 'staff',
        name: 'Staff',
        component: () => import('@/views/staff/StaffList.vue'),
        meta: { title: '员工管理', icon: 'UserFilled' }
      },
      {
        path: 'scanPay',
        name: 'ScanPay',
        component: () => import('@/views/scanPay/ScanPay.vue'),
        meta: { title: '扫码收款', icon: 'Scan' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 理发店管理` : '理发店管理系统'

  const userStore = useUserStore()
  if (to.path !== '/login' && !userStore.token) {
    next('/login')
  } else {
    next()
  }
})

export default router
