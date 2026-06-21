import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页', requiresAuth: true }
  },
  {
    path: '/vehicles',
    name: 'Vehicles',
    component: () => import('@/views/Vehicles.vue'),
    meta: { title: '我的车辆', requiresAuth: true }
  },
  {
    path: '/vehicle/add',
    name: 'VehicleAdd',
    component: () => import('@/views/VehicleAdd.vue'),
    meta: { title: '添加车辆', requiresAuth: true }
  },
  {
    path: '/parking',
    name: 'Parking',
    component: () => import('@/views/Parking.vue'),
    meta: { title: '临时停车', requiresAuth: true }
  },
  {
    path: '/parking/register',
    name: 'ParkingRegister',
    component: () => import('@/views/ParkingRegister.vue'),
    meta: { title: '停车登记', requiresAuth: true }
  },
  {
    path: '/parking/code/:code',
    name: 'ParkingCode',
    component: () => import('@/views/ParkingCode.vue'),
    meta: { title: '停车码' }
  },
  {
    path: '/move/request',
    name: 'MoveRequest',
    component: () => import('@/views/MoveRequest.vue'),
    meta: { title: '发起挪车', requiresAuth: true }
  },
  {
    path: '/move/records',
    name: 'MoveRecords',
    component: () => import('@/views/MoveRecords.vue'),
    meta: { title: '挪车记录', requiresAuth: true }
  },
  {
    path: '/move/detail/:id',
    name: 'MoveDetail',
    component: () => import('@/views/MoveDetail.vue'),
    meta: { title: '挪车详情', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
