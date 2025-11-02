<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand">
        <div class="logo">CE</div>
        <div class="brand-text">
          <strong>CE Management</strong>
          <span>社区管理后台</span>
        </div>
      </div>
      <nav class="menu">
        <RouterLink to="/admin/dashboard" class="item">
          <span class="dot"></span>
          <span>仪表盘</span>
        </RouterLink>
        <RouterLink to="/admin/repairs" class="item">
          <span class="dot"></span>
          <span>报修管理</span>
        </RouterLink>
        <RouterLink to="/admin/users" class="item">
          <span class="dot"></span>
          <span>用户管理</span>
        </RouterLink>
        <RouterLink to="/admin/roles" class="item">
          <span class="dot"></span>
          <span>角色管理</span>
        </RouterLink>
        <RouterLink to="/admin/activities" class="item">
          <span class="dot"></span>
          <span>活动管理</span>
        </RouterLink>
        <RouterLink to="/admin/guides" class="item">
          <span class="dot"></span>
          <span>办事指南管理</span>
        </RouterLink>
        <RouterLink to="/admin/problems" class="item">
          <span class="dot"></span>
          <span>问题管理</span>
        </RouterLink>
        <RouterLink to="/admin/payments" class="item">
          <span class="dot"></span>
          <span>费用管理</span>
        </RouterLink>
        <RouterLink to="/admin/ai" class="item">
          <span class="dot"></span>
          <span>智能助手</span>
        </RouterLink>
        <RouterLink to="/admin/audit" class="item">
          <span class="dot"></span>
          <span>审计日志</span>
        </RouterLink>
      </nav>
      <div class="sidebar-footer">
        <button class="logout" @click="logoutNow">退出登录</button>
      </div>
    </aside>
    <div class="main">
      <header class="topbar">
        <div class="left">
          <nav class="breadcrumb">
            <span class="crumb">首页</span>
            <span class="sep">/</span>
            <span class="crumb active">{{ currentTitle }}</span>
          </nav>
        </div>
        <div class="tools">
          <input class="quick-search" v-model.trim="q" placeholder="快速搜索 (Ctrl+/)" @keydown.enter="goSearch" />
          <button class="theme-toggle" @click="toggleTheme" :aria-label="'切换到' + (theme === 'dark' ? '浅色' : '深色')">
            <span v-if="theme !== 'dark'" class="icon sun" aria-hidden="true"></span>
            <span v-else class="icon moon" aria-hidden="true"></span>
          </button>
          <div class="user" role="button" tabindex="0" @click="goProfile" @keydown.enter="goProfile">
            <div class="avatar">{{ usernameInitials }}</div>
            <div class="meta">
              <strong>{{ username || '管理员' }}</strong>
              <span>Super Admin</span>
            </div>
          </div>
        </div>
      </header>
      <main class="content">
        <RouterView />
      </main>
    </div>
  </div>
  </template>

<script>
import { logout } from '@/utils/auth'

export default {
  name: 'AdminLayout',
  data() {
    return { q: '', theme: (localStorage.getItem('theme') || 'light') }
  },
  computed: {
    currentTitle() {
      return this.$route.meta?.title || '管理后台'
    },
    themeLabel() { return this.theme === 'dark' ? '浅色' : '深色' },
    username() { return localStorage.getItem('username') || '' },
    usernameInitials() { return (this.username || 'Admin').slice(0,2).toUpperCase() }
  },
  mounted() {
    window.addEventListener('keydown', this.onKey)
    this.applyTheme(true)
  },
  beforeUnmount() {
    window.removeEventListener('keydown', this.onKey)
  },
  methods: {
    onKey(e) {
      if ((e.ctrlKey || e.metaKey) && e.key === '/') {
        e.preventDefault()
        const el = this.$el.querySelector('.quick-search')
        if (el) el.focus()
      }
    },
    goSearch() {
      if (!this.q) return
      // 简单搜索跳转，可根据需要扩展
      const text = this.q.toLowerCase()
      const map = [
        { path: '/admin/dashboard', key: ['仪表盘', 'dashboard'] },
        { path: '/admin/repairs', key: ['报修', 'repair', '报修管理'] },
        { path: '/admin/users', key: ['用户', 'user', '用户管理'] },
        { path: '/admin/roles', key: ['角色', 'role', '角色管理'] },
        { path: '/admin/activities', key: ['活动', 'activity', '活动管理'] },
        { path: '/admin/guides', key: ['办事指南', '指南', 'guide', '办事指南管理'] },
        { path: '/admin/problems', key: ['问题', 'problem', '问题管理'] },
        { path: '/admin/payments', key: ['费用', 'payment', '费用管理'] },
        { path: '/admin/audit', key: ['审计', '日志', 'audit'] },
        { path: '/admin/profile', key: ['个人信息', 'profile', '账号', '账户'] }
      ]
      const hit = map.find(m => m.key.some(k => text.includes(k)))
      if (hit) this.$router.push(hit.path)
    },
    logoutNow() {
      logout()
      this.$router.replace('/login')
    },
    toggleTheme() {
      this.theme = this.theme === 'dark' ? 'light' : 'dark'
      localStorage.setItem('theme', this.theme)
      this.applyTheme()
    },
    applyTheme(initial = false) {
      const root = document.documentElement
      if (!initial) root.classList.add('theme-transition')
      if (this.theme === 'dark') root.setAttribute('data-theme', 'dark')
      else root.removeAttribute('data-theme')
      if (!initial) setTimeout(() => root.classList.remove('theme-transition'), 280)
    },
    goProfile() {
      this.$router.push('/admin/profile')
    }
  }
}
</script>

<style scoped>
.layout { display: grid; grid-template-columns: 240px 1fr; min-height: 100vh; background: var(--bg); color: var(--text); }
.sidebar { position: sticky; top: 0; align-self: start; height: 100vh; display: flex; flex-direction: column; gap: 12px; padding: 16px; background: linear-gradient(180deg, #0f5ed3 0%, #1677ff 40%, #2b87ff 100%); color: #fff; box-shadow: 2px 0 16px rgba(0,0,0,.06); }
.brand { display: flex; align-items: center; gap: 10px; padding: 6px 6px 12px; border-bottom: 1px solid rgba(255,255,255,.18); }
.logo { width: 36px; height: 36px; border-radius: 10px; background: #fff; color: #1677ff; display: grid; place-items: center; font-weight: 800; }
.brand-text { display: flex; flex-direction: column; line-height: 1.2; }
.brand-text span { opacity: .85; font-size: 12px; }
.menu { display: flex; flex-direction: column; gap: 4px; margin-top: 8px; }
.item { display: flex; align-items: center; gap: 10px; padding: 10px 12px; border-radius: 10px; color: #eaf2ff; text-decoration: none; transition: background .15s ease, color .15s ease; }
.item .dot { width: 8px; height: 8px; border-radius: 999px; background: rgba(255,255,255,.55); }
.item:hover { background: rgba(255,255,255,.10); color: #fff; }
.item.router-link-active { background: rgba(255,255,255,.18); color: #fff; }
.sidebar-footer { margin-top: auto; padding-top: 8px; border-top: 1px solid rgba(255,255,255,.18); }
.logout { width: 100%; height: 36px; border-radius: 10px; border: 1px solid rgba(255,255,255,.28); background: rgba(255,255,255,.18); color: #fff; font-weight: 600; cursor: pointer; }

.main { display: flex; flex-direction: column; min-width: 0; }
.topbar { position: sticky; top: 0; z-index: 5; display: flex; justify-content: space-between; align-items: center; gap: 10px; padding: 12px 16px; background: var(--topbar-bg); backdrop-filter: saturate(160%) blur(8px); border-bottom: 1px solid rgba(0,0,0,.06); }
.left { display: flex; align-items: center; min-width: 0; }
.breadcrumb { display: flex; align-items: center; gap: 6px; color: #64748b; }
.crumb.active { color: #111827; font-weight: 700; }
.sep { opacity: .6; }
.tools { display: flex; align-items: center; gap: 10px; }
.quick-search { width: 260px; max-width: 40vw; height: 36px; padding: 0 12px; border-radius: 10px; border: 1px solid #e6e8ef; outline: none; transition: border .15s ease, box-shadow .15s ease; }
.quick-search:focus { border-color: #1677ff; box-shadow: 0 0 0 4px rgba(22,119,255,.12); }
.theme-toggle { height: 34px; width: 34px; display: inline-grid; place-items: center; border-radius: 999px; border: 1px solid #e6e8ef; background: var(--surface); color: var(--text); box-shadow: var(--shadow-sm); transition: transform .08s ease, background .15s ease, border-color .15s ease; }
.theme-toggle:hover { border-color: #dcdfea; }
.theme-toggle:active { transform: translateY(1px); }
.icon { display: inline-block; width: 18px; height: 18px; position: relative; }
.icon.sun { background: radial-gradient(circle at center, #facc15 50%, transparent 51%), conic-gradient(from 0deg, #facc15 0 25%, transparent 25% 50%, #facc15 50% 75%, transparent 75% 100%); border-radius: 50%; }
.icon.moon { background: radial-gradient(circle at 40% 40%, #93c5fd 55%, transparent 56%), radial-gradient(circle at 70% 60%, rgba(147,197,253,.4) 20%, transparent 21%); border-radius: 50%; }
.user { display: flex; align-items: center; gap: 10px; padding-left: 10px; margin-left: 4px; border-left: 1px solid #e6e8ef; }
.avatar { width: 28px; height: 28px; border-radius: 8px; background: #1d4ed8; color: #fff; display: grid; place-items: center; font-size: 12px; font-weight: 800; box-shadow: var(--shadow-sm); }
.meta { display: flex; flex-direction: column; line-height: 1.1; font-size: 12px; color: #64748b; }
.meta strong { color: #111827; }
.content { padding: 16px; }

.user { cursor: pointer; }

@media (max-width: 860px) {
  .layout { grid-template-columns: 1fr; }
  .sidebar { position: static; height: auto; border-bottom-left-radius: 0; border-bottom-right-radius: 0; }
}
</style>


