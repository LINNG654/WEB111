import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/PublicLayout.vue'),
    children: [
      {
        path: '',
        redirect: '/dashboard'
      },
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '游客看板' }
      }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/board',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'board',
        name: 'AdminBoard',
        component: () => import('@/views/admin/Board.vue'),
        meta: { title: '实时看板', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'areas',
        name: 'AdminAreas',
        component: () => import('@/views/admin/Areas.vue'),
        meta: { title: '区域管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'warnings',
        name: 'AdminWarnings',
        component: () => import('@/views/admin/Warnings.vue'),
        meta: { title: '预警管理', requiresAuth: true, requiresAdmin: true }
      },
      {
        path: 'stats',
        name: 'AdminStats',
        component: () => import('@/views/admin/Stats.vue'),
        meta: { title: '数据统计', requiresAuth: true, requiresAdmin: true }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

function readCachedUser() {
  try {
    return JSON.parse(localStorage.getItem('scenic_user') || 'null')
  } catch (e) {
    return null
  }
}

router.beforeEach((to) => {
  document.title = to.meta.title
    ? `${to.meta.title} - 景区游客量智慧管理系统`
    : '景区游客量智慧管理系统'

  const user = readCachedUser()
  const isAdmin = user?.role === 'ADMIN'

  // 已登录用户访问登录页时，按角色跳转到各自首页
  if (to.meta.guestOnly && user) {
    return isAdmin ? '/admin/board' : '/dashboard'
  }

  // 未登录访问需要登录的页面时跳转登录页，并记录来源地址
  if (to.meta.requiresAuth && !user) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  // 普通游客访问管理后台时拦截并提示
  if (to.meta.requiresAdmin && !isAdmin) {
    ElMessage.warning('仅管理员可访问管理后台')
    return '/dashboard'
  }

  return true
})

export default router
