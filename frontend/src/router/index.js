import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const routes = [
  { path: '/', redirect: '/login' },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { title: '用户登录', requiresAuth: false }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '系统首页', requiresAuth: true }
  },
  {
    path: '/product/create',
    name: 'ProductCreate',
    component: () => import('../views/ProductCreate.vue'),
    meta: { title: '创建产品批次', requiresAuth: true, roles: ['farmer'] }
  },
  {
    path: '/trace/add',
    name: 'TraceAdd',
    component: () => import('../views/TraceAdd.vue'),
    meta: { title: '溯源信息上链', requiresAuth: true, roles: ['farmer', 'processor', 'logistics', 'seller', 'regulator'] }
  },
  {
    path: '/trace/query',
    name: 'TraceQuery',
    component: () => import('../views/TraceQuery.vue'),
    meta: { title: '溯源查询', requiresAuth: true }
  },
  {
    path: '/product/list',
    name: 'ProductList',
    component: () => import('../views/ProductList.vue'),
    meta: { title: '产品列表', requiresAuth: true }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 农产品质量追溯系统` : '农产品质量追溯系统'
  const userStore = useUserStore()
  if (to.meta.requiresAuth && !userStore.isLoggedIn) {
    next('/login')
  } else if (to.path === '/login' && userStore.isLoggedIn) {
    next('/dashboard')
  } else if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router
