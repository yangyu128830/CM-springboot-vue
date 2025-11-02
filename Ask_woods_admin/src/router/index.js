import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/views/Login.vue'
import AdminLayout from '@/layouts/AdminLayout.vue'
import Dashboard from '@/views/Dashboard.vue'
import Repairs from '@/views/Repairs.vue'
import Users from '@/views/Users.vue'
import Roles from '@/views/Roles.vue'
import Activities from '@/views/Activities.vue'
import Problems from '@/views/Problems.vue'
import Audit from '@/views/Audit.vue'
import Profile from '@/views/Profile.vue'
import AIChat from '@/views/AIChat.vue'
import Guides from '@/views/Guides.vue'
import Payments from '@/views/Payments.vue'
import { isLoggedIn, isAdmin } from '@/utils/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/login', name: 'login', component: Login },
    {
      path: '/',
      redirect: '/admin/dashboard',
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        { path: 'dashboard', name: 'dashboard', component: Dashboard, meta: { requiresAuth: true, requiresAdmin: true, title: '仪表盘' } },
        { path: 'repairs', name: 'repairs', component: Repairs, meta: { requiresAuth: true, requiresAdmin: true, title: '报修管理' } },
        { path: 'users', name: 'users', component: Users, meta: { requiresAuth: true, requiresAdmin: true, title: '用户管理' } },
        { path: 'roles', name: 'roles', component: Roles, meta: { requiresAuth: true, requiresAdmin: true, title: '角色管理' } },
        { path: 'activities', name: 'activities', component: Activities, meta: { requiresAuth: true, requiresAdmin: true, title: '活动管理' } },
        { path: 'guides', name: 'guides', component: Guides, meta: { requiresAuth: true, requiresAdmin: true, title: '办事指南管理' } },
        { path: 'problems', name: 'problems', component: Problems, meta: { requiresAuth: true, requiresAdmin: true, title: '问题管理' } },
        { path: 'audit', name: 'audit', component: Audit, meta: { requiresAuth: true, requiresAdmin: true, title: '系统审计日志' } },
        { path: 'payments', name: 'payments', component: Payments, meta: { requiresAuth: true, requiresAdmin: true, title: '费用管理' } },
        { path: 'profile', name: 'profile', component: Profile, meta: { requiresAuth: true, requiresAdmin: true, title: '个人信息' } },
        { path: 'ai', name: 'ai', component: AIChat, meta: { requiresAuth: true, requiresAdmin: true, title: '智能助手' } },
      ]
    },
    { path: '/:pathMatch(.*)*', redirect: '/admin/dashboard' },
  ]
})

router.beforeEach((to, from, next) => {
  // 如果访问登录页面，直接通过
  if (to.path === '/login') {
    next()
    return
  }
  
  // 检查是否需要认证
  if (to.meta?.requiresAuth && !isLoggedIn()) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  
  // 检查是否需要管理员权限
  if (to.meta?.requiresAdmin && !isAdmin()) {
    next('/login')
    return
  }
  
  // 如果已登录且访问根路径，重定向到dashboard
  if (to.path === '/' && isLoggedIn() && isAdmin()) {
    next('/admin/dashboard')
    return
  }
  
  next()
})

export default router
