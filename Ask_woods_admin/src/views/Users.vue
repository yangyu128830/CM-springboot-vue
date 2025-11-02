<template>
  <div class="users">
    <!-- 页头（参考活动管理样式） -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-main">
          <div class="header-left">
            <div class="page-title-section">
              <div class="title-icon">
                <svg class="title-icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                  <circle cx="9" cy="7" r="4"></circle>
                  <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                  <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                </svg>
              </div>
              <div class="page-title">
                <h1>{{ pageTitle || '用户管理' }}</h1>
                <p class="subtitle">管理平台用户与权限，快速检索与筛选</p>
              </div>
            </div>
            <div class="stats-section">
              <div class="stats-card">
                <div class="stats-item">
                  <div class="stats-icon stats-icon-total">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><circle cx="12" cy="7" r="4"></circle><path d="M5.5 22a6.5 6.5 0 0 1 13 0"/></svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ filteredCount }}</div>
                    <div class="stats-label">当前筛选</div>
                  </div>
                </div>
                <div class="stats-divider"></div>
                <div class="stats-item">
                  <div class="stats-icon stats-icon-active">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M12 12c2.209 0 4-1.791 4-4s-1.791-4-4-4-4 1.791-4 4 1.791 4 4 4Z"/><path d="M6 22a6 6 0 0 1 12 0"/></svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ adminCount }}</div>
                    <div class="stats-label">管理员数</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="header-actions">
            <div class="quick-stats">
              <div class="quick-stat-item today-new" :class="{ 'has-data': hasTodayData }">
                <!-- 新增指示器 -->
                <div v-if="hasTodayData" class="new-indicator">
                  <div class="pulse-dot"></div>
                </div>
                <!-- 火热标签 -->
                <div v-if="hasTodayData" class="hot-badge">
                  <span class="hot-text">火热</span>
                  <div class="flame-icon">🔥</div>
                </div>
                <span class="quick-stat-label">今日新增</span>
                <span class="quick-stat-value" :class="{ 'has-data': hasTodayData }">{{ todayNewCount }}</span>
              </div>
              <div class="quick-stat-item token-status" :class="{ 'token-expired': !isTokenValid }">
                <span class="quick-stat-label">登录状态</span>
                <span class="quick-stat-value">{{ isTokenValid ? '正常' : '已过期' }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <button class="btn-secondary btn-refresh" @click="load" :disabled="loading">
                <svg class="icon" :class="{ rotating: loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/></svg>
                {{ loading ? '刷新中...' : '刷新数据' }}
              </button>
              <button class="btn-primary btn-create" @click="openCreateUser" title="新增用户">
                <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <line x1="12" y1="5" x2="12" y2="19"></line>
                  <line x1="5" y1="12" x2="19" y2="12"></line>
                </svg>
                新增用户
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- 搜索与筛选（统一为活动管理卡片样式） -->
    <div class="content-container">
      <div class="search-filter-card">
        <div class="search-section">
          <div class="search-input-wrapper">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><circle cx="11" cy="11" r="8"></circle><path d="m21 21-4.35-4.35"></path></svg>
            <input 
              class="search-input" 
              v-model.trim="searchInput" 
              @input="applySearchDebounced" 
              placeholder="搜索 用户名、昵称、手机、邮箱" />
            <button v-if="searchText" class="clear-search" @click="searchInput=''; applySearchDebounced()">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
            </button>
          </div>
        </div>
        <div class="filter-section">
          <div class="filter-group">
            <label class="filter-label">角色筛选</label>
            <select class="filter-select" v-model="adminFilter">
              <option value="all">全部</option>
              <option value="admin">管理员</option>
              <option value="user">普通用户</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">性别筛选</label>
            <select class="filter-select" v-model="sexFilter">
              <option value="all">全部</option>
              <option value="男">男</option>
              <option value="女">女</option>
              <option value="保密">保密</option>
            </select>
          </div>
        </div>
      </div>
    </div>
    <div v-if="loading" class="skeleton-table">
      <div class="skeleton-row" v-for="i in 6" :key="i">
        <div class="sk avatar"></div>
        <div class="sk line w-30"></div>
        <div class="sk line w-18"></div>
        <div class="sk line w-28"></div>
        <div class="sk line w-10"></div>
        <div class="sk line w-20"></div>
        <div class="sk badge"></div>
        <div class="sk btn"></div>
      </div>
    </div>

    <div class="table-card" v-else-if="pagedItems.length">
      <div class="table-wrapper">
        <table class="modern-table">
          <thead>
            <tr>
              <th @click="setSort('username')" :class="sortClass('username')" style="min-width: 220px"><span>用户</span><i class="ico-sort"/></th>
              <th @click="setSort('nickname')" :class="sortClass('nickname')"><span>昵称</span><i class="ico-sort"/></th>
              <th @click="setSort('phone')" :class="sortClass('phone')"><span>手机号</span><i class="ico-sort"/></th>
              <th @click="setSort('email')" :class="sortClass('email')"><span>邮箱</span><i class="ico-sort"/></th>
              <th @click="setSort('sex')" :class="sortClass('sex')"><span>性别</span><i class="ico-sort"/></th>
              <th @click="setSort('createdAt')" :class="sortClass('createdAt')"><span>注册时间</span><i class="ico-sort"/></th>
              <th @click="setSort('isSuperAdmin')" :class="sortClass('isSuperAdmin')"><span>管理员</span><i class="ico-sort"/></th>
              <th>操作</th>
            </tr>
          </thead>
          <transition-group tag="tbody" name="list">
            <tr v-for="u in pagedItems" :key="u.userId" class="table-row">
              <td>
                <div class="user-cell">
                  <div class="avatar" :style="{ background: avatarBg(u.username) }">{{ avatarText(u.username) }}</div>
                  <div class="user-lines">
                    <div class="user-main">
                      {{ u.username }}
                      <span v-if="u.isSuperAdmin" class="tag success">Admin</span>
                    </div>
                    <div class="user-sub" v-if="u.email || u.phone">{{ u.email || '-' }}<span v-if="u.phone"> · {{ u.phone }}</span></div>
                  </div>
                </div>
              </td>
              <td>{{ u.nickname || '-' }}</td>
              <td>{{ u.phone }}</td>
              <td>{{ u.email || '-' }}</td>
              <td>{{ formatSex(u.sex) }}</td>
              <td>{{ formatDateTime(u.createAt || u.createdAt) }}</td>
              <td>
                <span :class="['badge-pill', u.isSuperAdmin ? 'on' : 'off']">{{ u.isSuperAdmin ? '是' : '否' }}</span>
              </td>
              <td>
                <div class="action-buttons">
                  <button class="btn-secondary" @click="openEditUser(u)">更新用户信息</button>
                </div>
              </td>
            </tr>
          </transition-group>
        </table>
      </div>
    </div>
    <div v-else class="empty">
      <div class="empty-graphic">😌</div>
      <div class="empty-title">{{ loading ? '加载中...' : '暂无数据' }}</div>
      <div class="empty-sub">试试调整筛选条件或点击刷新</div>
    </div>

    <!-- 底部分页（与上方一致） -->
    <div v-if="!loading && pagedItems.length" class="pagination-wrapper" style="margin-top: 1rem;">
      <div class="pagination-info">
        <span class="pagination-text">
          显示第 {{ pageStart + 1 }} - {{ pageEnd }} 条，共 {{ filteredCount }} 条记录
        </span>
      </div>
      <div class="pagination-controls">
        <button 
          class="pagination-btn pagination-btn-prev" 
          :disabled="currentPage === 1"
          @click="goPrev"
        >
          <svg class="pagination-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <polyline points="15,18 9,12 15,6"></polyline>
          </svg>
          上一页
        </button>

        <div class="pagination-numbers">
          <button 
            v-for="(page, index) in pageNumbers" 
            :key="'bottom_'+index"
            :class="['pagination-number', { 'pagination-number-active': page === currentPage }]"
            :disabled="page === '…'"
            @click="page !== '…' ? goToPage(page) : null"
          >
            {{ page }}
          </button>
        </div>

        <button 
          class="pagination-btn pagination-btn-next" 
          :disabled="currentPage === totalPages"
          @click="goNext"
        >
          下一页
          <svg class="pagination-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <polyline points="9,18 15,12 9,6"></polyline>
          </svg>
        </button>

        <select class="filter-select" v-model.number="pageSize">
          <option :value="8">8/页</option>
          <option :value="16">16/页</option>
          <option :value="32">32/页</option>
        </select>
      </div>
    </div>

    
    
    <!-- 错误信息 -->
    <div v-if="error" class="error-message">
      <h4>错误信息:</h4>
      <p>{{ error }}</p>
    </div>

    <!-- 新增用户弹窗 -->
    <div v-if="showCreate" class="modal-mask">
      <div class="modal-wrapper" @click.self="showCreate=false">
        <div class="modal-container">
          <div class="modal-header">
            <h3>新增用户</h3>
            <button class="modal-close" @click="showCreate=false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-grid">
              <label>用户名 <span class="required">*</span></label>
              <input class="form-input" v-model.trim="createForm.username" placeholder="请输入用户名" autocomplete="off" />

              <label>昵称</label>
              <input class="form-input" v-model.trim="createForm.nickname" placeholder="请输入昵称" autocomplete="off" />

              <label>手机号</label>
              <input class="form-input" v-model.trim="createForm.phone" placeholder="请输入手机号" autocomplete="off" />

              <label>邮箱</label>
              <input class="form-input" v-model.trim="createForm.email" placeholder="请输入邮箱" autocomplete="off" />

              <label>性别</label>
              <select class="form-input" v-model="createForm.sex">
                <option value="保密">保密</option>
                <option value="男">男</option>
                <option value="女">女</option>
              </select>

              <label>密码 <span class="required">*</span></label>
              <div class="password-input-wrap">
                <input class="form-input" :type="showCreatePassword ? 'text' : 'password'" v-model.trim="createForm.password" placeholder="请输入密码（5-32位）" autocomplete="new-password" />
                <button class="toggle-visibility" type="button" @click="showCreatePassword = !showCreatePassword" :aria-label="showCreatePassword ? '隐藏密码' : '显示密码'">
                  {{ showCreatePassword ? '隐藏' : '显示' }}
                </button>
              </div>

              <label>管理员权限</label>
              <select class="form-input" v-model="createForm.isSuperAdmin">
                <option :value="false">普通用户</option>
                <option :value="true">管理员</option>
              </select>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="showCreate=false">取消</button>
            <button class="btn-primary" @click="submitCreate" :disabled="!createForm.username || !createForm.password">创建用户</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showEdit" class="modal-mask">
      <div class="modal-wrapper" @click.self="showEdit=false">
        <div class="modal-container">
          <div class="modal-header">
            <h3>更新用户信息</h3>
            <button class="modal-close" @click="showEdit=false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-grid">
              <label>用户名</label>
              <input class="form-input" v-model.trim="form.username" placeholder="用户名" />

              <label>昵称</label>
              <input class="form-input" v-model.trim="form.nickname" placeholder="昵称" />

              <label>手机</label>
              <input class="form-input" v-model.trim="form.phone" placeholder="手机" />

              <label>邮箱</label>
              <input class="form-input" v-model.trim="form.email" placeholder="邮箱" />

              <label>性别</label>
              <select class="form-input" v-model="form.sex">
                <option value="男">男</option>
                <option value="女">女</option>
                <option value="保密">保密</option>
              </select>

              
            </div>

            <div class="divider"></div>

            <div class="password-section">
              <h4>重置密码</h4>
              <div class="password-row">
                <div class="password-input-wrap">
                  <input class="form-input" :type="showPassword ? 'text' : 'password'" v-model.trim="pwdForm.newPassword" placeholder="新密码（5-32位）" />
                  <button class="toggle-visibility" type="button" @click="showPassword = !showPassword" :aria-label="showPassword ? '隐藏密码' : '显示密码'">
                    {{ showPassword ? '隐藏' : '显示' }}
                  </button>
                </div>
                <button class="btn-primary" :disabled="!pwdForm.newPassword" @click="submitResetPassword">重置密码</button>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="showEdit=false">取消</button>
            <button class="btn-primary" @click="submitEdit">保存</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '@/utils/http'
import { getToken, getStoredUser } from '@/utils/auth'

export default {
  name: 'Users',
  props: {
    pageTitle: { type: String, default: '' }
  },
  data() {
    return { 
      items: [], 
      loading: false,
      error: '',
      // 新增用户弹窗状态
      showCreate: false,
      createForm: { 
        username: '', 
        nickname: '', 
        phone: '', 
        email: '', 
        sex: '保密', 
        password: '', 
        isSuperAdmin: false 
      },
      showCreatePassword: false,
      // 编辑弹窗状态
      showEdit: false,
      editing: null,
      form: { userId: '', username: '', nickname: '', phone: '', email: '', sex: '保密' },
      pwdForm: { newPassword: '' },
      showPassword: false,
      searchInput: '',
      searchText: '',
      adminFilter: 'all',
      sexFilter: 'all',
      pageSize: 8,
      currentPage: 1,
      sortKey: 'createdAt',
      sortAsc: false,
      isToggling: {},
      isTokenValid: true
    }
  },
  async mounted() {
    this.checkTokenValidity()
    await this.checkAuth()
    await this.load()
  },
  beforeDestroy() {
    // 清理定时器
    if (this._searchTimer) {
      clearTimeout(this._searchTimer)
      this._searchTimer = null
    }
  },
  computed: {
    displayItems() {
      const kw = this.searchText.toLowerCase().trim()
      const byKw = (u) => !kw || [u.username, u.nickname, u.phone, u.email]
        .filter(Boolean)
        .some(v => String(v).toLowerCase().includes(kw))
      const byRole = (u) => this.adminFilter === 'all'
        || (this.adminFilter === 'admin' && u.isSuperAdmin)
        || (this.adminFilter === 'user' && !u.isSuperAdmin)
      const bySex = (u) => this.sexFilter === 'all' || this.formatSex(u.sex) === this.sexFilter
      return this.items.filter(u => byKw(u) && byRole(u) && bySex(u))
    },
    adminCount() {
      return this.items.filter(u => !!u.isSuperAdmin).length
    },
    totalCount() { return this.items.length },
    filteredCount() { return this.displayItems.length },
    totalPages() { return Math.max(1, Math.ceil(this.filteredCount / this.pageSize)) },
    pageStart() { return (this.currentPage - 1) * this.pageSize },
    pageEnd() { return Math.min(this.filteredCount, this.pageStart + this.pageSize) },
    pagedItems() { return this.displayItems.slice(this.pageStart, this.pageEnd) },
    showPagination() { return this.filteredCount > this.pageSize },
    todayNewCount() {
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      return this.items.filter(item => {
        let t = null
        if (item.createdAt) t = new Date(item.createdAt)
        else if (item.createAt) t = new Date(item.createAt)
        else return false
        if (Number.isNaN(t.getTime())) return false
        t.setHours(0, 0, 0, 0)
        return t.getTime() === today.getTime()
      }).length
    },
    hasTodayData() {
      return this.todayNewCount > 0
    },
    pageNumbers() {
      const total = this.totalPages
      const curr = this.currentPage
      const pages = []
      const push = (v) => pages.push(v)
      const addRange = (s,e) => { for (let i=s;i<=e;i++) push(i) }
      if (total <= 7) {
        addRange(1, total)
      } else {
        if (curr <= 4) {
          addRange(1, 5); push('…'); push(total)
        } else if (curr >= total - 3) {
          push(1); push('…'); addRange(total-4, total)
        } else {
          push(1); push('…'); addRange(curr-1, curr+1); push('…'); push(total)
        }
      }
      return pages
    }
  },
  methods: {
    checkTokenValidity() {
      try {
        const token = getToken()
        if (!token) {
          this.isTokenValid = false
          return false
        }
        const parts = token.split('.')
        if (parts.length !== 3) { this.isTokenValid = false; return false }
        const payload = JSON.parse(atob(parts[1]))
        const now = Math.floor(Date.now() / 1000)
        if (payload.exp && payload.exp < now) {
          this.isTokenValid = false
          return false
        }
        this.isTokenValid = true
        return true
      } catch (e) {
        console.error('Token检查失败:', e)
        this.isTokenValid = false
        return false
      }
    },
    openCreateUser() {
      try {
        console.log('打开新增用户弹窗')
        // 重置表单 - 确保所有字段都是空白的
        this.createForm = { 
          username: '', 
          nickname: '', 
          phone: '', 
          email: '', 
          sex: '保密', 
          password: '', 
          isSuperAdmin: false 
        }
        this.showCreatePassword = false
        this.showCreate = true
        
        // 使用 nextTick 确保 DOM 更新后再清空可能的自动填充
        this.$nextTick(() => {
          // 强制清空所有输入框的值
          const inputs = document.querySelectorAll('.modal-container input')
          inputs.forEach(input => {
            if (input.type !== 'checkbox' && input.type !== 'radio') {
              input.value = ''
            }
          })
        })
      } catch (e) {
        console.error('打开新增用户失败', e)
      }
    },
    async submitCreate() {
      if (!this.createForm.username || !this.createForm.password) {
        alert('请填写必填项：用户名和密码')
        return
      }
      
      if (this.createForm.password.length < 5 || this.createForm.password.length > 32) {
        alert('密码长度必须在5-32位之间')
        return
      }
      
      try {
        const payload = {
          username: this.createForm.username,
          nickname: this.createForm.nickname || '',
          phone: this.createForm.phone || '',
          email: this.createForm.email || '',
          sex: this.createForm.sex === '男' ? 1 : this.createForm.sex === '女' ? 0 : 2,
          password: this.createForm.password,
          isSuperAdmin: this.createForm.isSuperAdmin
        }
        
        console.log('创建用户请求:', payload)
        const res = await http.post('/api/admin/users', payload)
        
        if (res?.data?.data || res?.data?.code === 1) {
          alert('用户创建成功')
          this.showCreate = false
          // 重新加载用户列表
          await this.load()
        } else {
          this.error = res?.data?.msg || '创建用户失败'
        }
      } catch (e) {
        console.error('创建用户失败:', e)
        this.error = `创建用户失败: ${e?.response?.data?.msg || e.message}`
      }
    },
    openEditUser(u) {
      try {
        console.log('打开更新用户信息弹窗', u)
        this.editing = u
        this.form = {
          userId: u.userId,
          username: u.username || '',
          nickname: u.nickname || '',
          phone: u.phone || '',
          email: u.email || '',
          sex: this.formatSex(u.sex),
        }
        this.pwdForm = { newPassword: '' }
        this.showEdit = true
      } catch (e) {
        console.error('打开更新用户信息失败', e)
      }
    },
    async submitEdit() {
      if (!this.editing) return
      try {
        const payload = {
          username: this.form.username,
          nickname: this.form.nickname,
          phone: this.form.phone,
          email: this.form.email,
          sex: this.form.sex === '男' ? 1 : this.form.sex === '女' ? 0 : 2,
        }
        const res = await http.put(`/api/admin/users/${this.form.userId}`, payload)
        if (res?.data?.data) {
          // 更新本地列表条目
          const idx = this.items.findIndex(x => x.userId === this.form.userId)
          if (idx !== -1) this.items.splice(idx, 1, res.data.data)
          this.showEdit = false
        } else {
          this.error = '更新失败：响应异常'
        }
      } catch (e) {
        this.error = `更新失败: ${e?.response?.data?.msg || e.message}`
      }
    },
    async submitResetPassword() {
      if (!this.editing || !this.pwdForm.newPassword) return
      try {
        const body = { newPassword: this.pwdForm.newPassword }
        const res = await http.put(`/api/admin/users/${this.form.userId}/password`, body)
        if (res?.data?.code === 1) {
          alert('密码已重置')
          this.pwdForm.newPassword = ''
        } else {
          this.error = res?.data?.msg || '密码重置失败'
        }
      } catch (e) {
        this.error = `密码重置失败: ${e?.response?.data?.msg || e.message}`
      }
    },
    setSort(key) {
      if (this.sortKey === key) {
        this.sortAsc = !this.sortAsc
      } else {
        this.sortKey = key
        this.sortAsc = true
      }
      const dir = this.sortAsc ? 1 : -1
      const mapKey = (u) => {
        if (key === 'createdAt') return u.createAt || u.createdAt
        return u[key]
      }
      this.items = [...this.items].sort((a,b) => {
        const av = mapKey(a)
        const bv = mapKey(b)
        if (av == null && bv == null) return 0
        if (av == null) return 1
        if (bv == null) return -1
        if (typeof av === 'number' && typeof bv === 'number') return (av - bv) * dir
        return String(av).localeCompare(String(bv)) * dir
      })
    },
    sortClass(key) {
      return this.sortKey === key ? (this.sortAsc ? 'th-sort th-asc' : 'th-sort th-desc') : 'th-sort'
    },
    goPrev() { if (this.currentPage > 1) this.currentPage-- },
    goNext() { if (this.currentPage < this.totalPages) this.currentPage++ },
    goToPage(p) { this.currentPage = p },
    applySearchDebounced() {
      clearTimeout(this._searchTimer)
      this._searchTimer = setTimeout(() => {
        this.searchText = this.searchInput
        this.currentPage = 1 // 重置到第一页
      }, 300)
    },
    avatarText(name) {
      if (!name) return '?'
      const parts = String(name).trim().split(/\s+/)
      const s = parts.length >= 2 ? (parts[0][0] + parts[1][0]) : parts[0][0]
      return s.toUpperCase()
    },
    avatarBg(seed) {
      const str = String(seed || 'U')
      let hash = 0
      for (let i = 0; i < str.length; i++) hash = str.charCodeAt(i) + ((hash << 5) - hash)
      const hue = Math.abs(hash) % 360
      return `linear-gradient(135deg, hsl(${hue} 70% 60%), hsl(${(hue+30)%360} 80% 50%))`
    },
    formatSex(v) {
      if (v === 0 || v === '0' || v === '女') return '女'
      if (v === 1 || v === '1' || v === '男') return '男'
      return '保密'
    },
    formatDateTime(v) {
      if (!v) return '-'
      try {
        const d = typeof v === 'string' ? new Date(v.replace(' ', 'T')) : new Date(v)
        if (Number.isNaN(d.getTime())) return '-'
        const y = d.getFullYear()
        const m = String(d.getMonth() + 1).padStart(2, '0')
        const d2 = String(d.getDate()).padStart(2, '0')
        const hh = String(d.getHours()).padStart(2, '0')
        const mm = String(d.getMinutes()).padStart(2, '0')
        const ss = String(d.getSeconds()).padStart(2, '0')
        return `${y}-${m}-${d2} ${hh}:${mm}:${ss}`
      } catch {
        return '-'
      }
    },
    checkAuth() {
      const token = getToken()
      const user = getStoredUser()
      if (!token) {
        this.error = '未找到认证token，请重新登录'
        return false
      }
      
      if (!user?.isSuperAdmin) {
        this.error = '当前用户不是管理员，无法访问此页面'
        return false
      }
      
      this.error = ''
      return true
    },
    
    async load() {
      if (!this.checkAuth()) return
      
      this.loading = true
      this.error = ''
      
      try {
        console.log('开始请求用户列表...')
        const res = await http.get('/api/admin/users')
        console.log('用户列表响应:', res)
        
        // 修复数据提取逻辑
        if (res?.data?.data) {
          this.items = res.data.data
          console.log('用户数据:', this.items)
        } else if (res?.data) {
          // 如果响应直接是数据数组
          this.items = Array.isArray(res.data) ? res.data : []
          console.log('用户数据(直接):', this.items)
        } else {
          this.items = []
          console.log('响应中没有用户数据:', res)
        }
      } catch (err) {
        console.error('获取用户列表失败:', err)
        if (err.response?.status === 401) {
          this.error = '认证失败，请重新登录'
        } else if (err.response?.status === 403) {
          this.error = '权限不足，需要管理员权限'
        } else if (err.response?.data?.msg) {
          this.error = `请求失败: ${err.response.data.msg}`
        } else {
          this.error = `请求失败: ${err.message}`
        }
      } finally { 
        this.loading = false 
      }
    },
    
    async toggleAdmin(u) {
      if (!this.checkAuth()) return
      
      try {
        console.log('设置管理员权限:', u.userId, !u.isSuperAdmin)
        const res = await http.put(`/api/admin/users/${u.userId}/superadmin`, null, { 
          params: { enable: !u.isSuperAdmin } 
        })
        
        if (res?.data?.data) {
          u.isSuperAdmin = !u.isSuperAdmin
          console.log('权限设置成功:', u)
        } else {
          throw new Error('响应数据异常')
        }
      } catch (err) {
        console.error('设置管理员权限失败:', err)
        this.error = `设置权限失败: ${err.message}`
      }
    }
  }
}
</script>

<style scoped>
.users { min-height: 100%; background: #f6f7fb; color: #1f2328; padding: 6px 0 24px; }
.section-head { display: flex; align-items: center; justify-content: space-between; gap: 12px; padding: 4px 0 12px; }
.left { display: flex; align-items: center; gap: 10px; }
.title { font-weight: 800; letter-spacing: .2px; }
.badge { display: inline-flex; align-items: center; height: 24px; padding: 0 10px; border-radius: 999px; border: 1px solid #e6e8ef; background: #fff; color: #667085; font-size: 12px; }
.badge.muted { background: #f8fafc; }
.toolbar { display: flex; align-items: center; gap: 8px; }
.field-inline { display: inline-flex; align-items: center; }
.input { height: 36px; min-width: 260px; padding: 0 12px; border: 1px solid #e6e8ef; border-radius: 10px; outline: none; background: #fff; transition: border-color .2s ease, box-shadow .2s ease; }
.input:focus { border-color: #1677ff; box-shadow: 0 0 0 3px rgba(22,119,255,.12); }
.select { height: 36px; padding: 0 10px; border: 1px solid #e6e8ef; border-radius: 10px; background: #fff; }
.btn { padding: 8px 14px; border: none; border-radius: 10px; cursor: pointer; font-size: 14px; background: linear-gradient(90deg, #1677ff, #0e63dd); color: #fff; font-weight: 700; letter-spacing: .2px; box-shadow: 0 8px 22px rgba(22,119,255,.25); }
.btn:hover { filter: brightness(1.05); }
.btn.ghost { background: #fff; color: #1f2328; border: 1px solid #e6e8ef; box-shadow: none; }
.btn.secondary { background: #6c757d; }
.table { width: 100%; border-collapse: separate; border-spacing: 0; margin-top: 12px; background: #fff; box-shadow: 0 10px 30px rgba(0,0,0,.06); border: 1px solid #eceef3; border-radius: 16px; overflow: hidden; }
.table thead { background: linear-gradient(180deg, #fafbfe, #f5f7fb); }
.table th, .table td { padding: 14px 16px; text-align: left; border-bottom: 1px solid #f1f3f7; font-size: 14px; }
.th-sort { user-select: none; cursor: pointer; }
.th-sort span { margin-right: 6px; }
.ico-sort { display: inline-block; width: 0; height: 0; border-left: 4px solid transparent; border-right: 4px solid transparent; border-top: 6px solid #b7bec9; vertical-align: middle; opacity: .9; }
.th-asc .ico-sort { transform: rotate(180deg); border-top-color: #1677ff; }
.th-desc .ico-sort { border-top-color: #1677ff; }
.table tr:hover td { background: #fafcff; }
.table th:last-child, .table td:last-child { white-space: nowrap; }
.skeleton-table { margin-top: 12px; background: #fff; border: 1px solid #eceef3; border-radius: 16px; padding: 8px; }
.skeleton-row { display: grid; grid-template-columns: 48px 1.2fr .7fr 1fr .5fr 1fr .5fr .8fr; gap: 14px; align-items: center; padding: 10px 8px; }
.sk { border-radius: 8px; background: linear-gradient(90deg, #f4f6fa 0%, #eef1f6 50%, #f4f6fa 100%); background-size: 200% 100%; animation: sk 1.2s ease-in-out infinite; height: 14px; }
.sk.avatar { height: 36px; border-radius: 10px; }
.sk.line.w-30 { width: 30%; }
.sk.line.w-18 { width: 18%; }
.sk.line.w-28 { width: 28%; }
.sk.line.w-10 { width: 10%; }
.sk.line.w-20 { width: 20%; }
.sk.badge { width: 60px; height: 24px; border-radius: 999px; }
.sk.btn { width: 100px; height: 32px; border-radius: 10px; }
@keyframes sk { 0% { background-position: 0% 0; } 100% { background-position: 200% 0; } }

.pager { display: flex; align-items: center; justify-content: space-between; gap: 12px; margin-top: 12px; padding: 10px 12px; background: #fff; border: 1px solid #eceef3; border-radius: 12px; }
.pager-left { color: #6b7280; font-size: 12px; }
.pager-right { display: flex; align-items: center; gap: 6px; }
.page-btn { min-width: 34px; height: 34px; padding: 0 8px; border: 1px solid #e6e8ef; background: #fff; color: #1f2328; border-radius: 10px; cursor: pointer; }
.page-btn:hover { border-color: #d2d6df; }
.page-btn:disabled { opacity: .5; cursor: not-allowed; }
.page-btn.active { background: linear-gradient(90deg, #1677ff, #0e63dd); color: #fff; border-color: transparent; box-shadow: 0 8px 20px rgba(22,119,255,.22); }
.page-btn.ellipsis { cursor: default; }
.page-size { margin-left: 6px; }

.list-enter-active, .list-leave-active { transition: all .2s ease; }
.list-enter-from { opacity: 0; transform: translateY(4px); }
.list-leave-to { opacity: 0; transform: translateY(-4px); }
.user-cell { display: flex; align-items: center; gap: 12px; }
.avatar { width: 36px; height: 36px; border-radius: 10px; display: grid; place-items: center; color: #fff; font-size: 14px; font-weight: 800; box-shadow: 0 6px 16px rgba(0,0,0,.12); }
.user-lines { display: flex; flex-direction: column; line-height: 1.2; }
.user-main { display: flex; align-items: center; gap: 8px; font-weight: 700; }
.user-sub { color: #6b7280; font-size: 12px; margin-top: 4px; }
.tag { display: inline-flex; align-items: center; height: 20px; padding: 0 8px; border-radius: 999px; font-size: 11px; border: 1px solid rgba(0,0,0,.08); background: #f3f9ff; color: #1764d4; }
.tag.success { background: #e9fbf0; color: #0a7a3d; border-color: rgba(0,0,0,.06); }
.badge-pill { display: inline-flex; align-items: center; height: 24px; padding: 0 8px; border-radius: 999px; font-size: 12px; }
.badge-pill.on { background: #e9fbf0; color: #0a7a3d; border: 1px solid #c9f1d8; }
.badge-pill.off { background: #fff4f2; color: #ab2b2b; border: 1px solid #f6d5cf; }
.empty { color: #667085; padding: 36px 16px; text-align: center; }
.empty-graphic { font-size: 34px; margin-bottom: 6px; }
.empty-title { font-weight: 700; }
.empty-sub { margin-top: 6px; font-size: 12px; color: #98a2b3; }
.error-message { background: #ffebee; border: 1px solid #f44336; border-radius: 12px; padding: 14px; margin: 14px 0; }
.error-message h4 { margin: 0 0 8px; color: #d32f2f; }
@media (max-width: 640px) { .toolbar { flex-wrap: wrap; } .table th, .table td { padding: 10px 12px; } }

/* 统一：页面头部与按钮样式（参考活动管理） */
.page-header { background: linear-gradient(135deg, rgba(255,255,255,.98) 0%, rgba(248,250,252,.95) 100%); backdrop-filter: blur(20px); border-bottom: 1px solid rgba(226,232,240,.8); padding: 2.5rem 0; margin-bottom: 2rem; box-shadow: 0 8px 32px -8px rgba(0,0,0,.1); position: relative; overflow: hidden; }
.page-header::before { content: ''; position: absolute; inset: 0; background: linear-gradient(135deg, rgba(102,126,234,.03) 0%, rgba(118,75,162,.02) 100%); pointer-events: none; }
.header-content { max-width: 1200px; margin: 0 auto; padding: 0 2rem; position: relative; z-index: 1; }
.header-main { display: flex; align-items: flex-start; justify-content: space-between; gap: 3rem; }
.header-left { flex: 1; display: flex; flex-direction: column; gap: 2rem; }
.page-title-section { display: flex; align-items: flex-start; gap: 1.5rem; }
.title-icon { flex-shrink: 0; width: 3.5rem; height: 3.5rem; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 1rem; display: flex; align-items: center; justify-content: center; box-shadow: 0 8px 24px rgba(102,126,234,.3); position: relative; }
.title-icon::before { content: ''; position: absolute; inset: -2px; background: linear-gradient(135deg, #667eea, #764ba2); border-radius: 1.125rem; z-index: -1; opacity: .2; filter: blur(8px); }
.title-icon-svg { width: 1.75rem; height: 1.75rem; color: #fff; stroke-width: 2; }
.page-title h1 { margin: 0 0 .5rem 0; font-size: 2.25rem; font-weight: 800; background: linear-gradient(135deg, #1e293b 0%, #475569 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; background-clip: text; line-height: 1.2; letter-spacing: -.025em; }
.page-title .subtitle { margin: 0; color: #64748b; font-size: 1rem; line-height: 1.5; font-weight: 500; }
.stats-section { width: 100%; }
.stats-card { display: flex; align-items: center; background: rgba(255,255,255,.8); backdrop-filter: blur(10px); border: 1px solid rgba(226,232,240,.8); border-radius: 1.25rem; padding: 1.5rem; box-shadow: 0 4px 20px rgba(0,0,0,.08); transition: all .3s ease; }
.stats-card:hover { transform: translateY(-2px); box-shadow: 0 8px 30px rgba(0,0,0,.12); }
.stats-item { display: flex; align-items: center; gap: 1rem; flex: 1; }
.stats-icon { width: 2.5rem; height: 2.5rem; border-radius: .75rem; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stats-icon svg { width: 1.25rem; height: 1.25rem; stroke-width: 2; }
.stats-icon-total { background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%); color: #1e40af; }
.stats-icon-active { background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%); color: #166534; }
.stats-content { display: flex; flex-direction: column; gap: .25rem; }
.stats-number { font-size: 1.5rem; font-weight: 700; color: #1e293b; line-height: 1; }
.stats-label { font-size: .875rem; color: #64748b; font-weight: 500; }
.stats-divider { width: 1px; height: 2.5rem; background: linear-gradient(to bottom, transparent, #e2e8f0, transparent); margin: 0 1rem; }
.header-actions { display: flex; flex-direction: column; align-items: flex-end; gap: 1.5rem; }
.action-buttons { display: flex; gap: 1rem; }
.btn-primary, .btn-secondary { display: inline-flex; align-items: center; gap: .5rem; padding: .75rem 1.5rem; border-radius: .75rem; font-weight: 600; font-size: .875rem; transition: all .2s cubic-bezier(.4,0,.2,1); cursor: pointer; border: none; text-decoration: none; }
.btn-primary { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; box-shadow: 0 4px 14px 0 rgba(102,126,234,.39); }
.btn-primary:hover { transform: translateY(-2px); box-shadow: 0 8px 25px 0 rgba(102,126,234,.5); }
.btn-secondary { background: #fff; color: #64748b; border: 1px solid #e2e8f0; box-shadow: 0 1px 3px 0 rgba(0,0,0,.1); }
.btn-secondary:hover { background: #f8fafc; border-color: #cbd5e1; transform: translateY(-1px); }
.btn-secondary:disabled { opacity: .6; cursor: not-allowed; transform: none; }
.icon { width: 1rem; height: 1rem; stroke-width: 2; }
.rotating { animation: rotate 1s linear infinite; }
@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

/* 性能优化 */
* {
  /* 强制GPU加速 */
  transform: translateZ(0);
  backface-visibility: hidden;
  perspective: 1000px;
}

/* 统一：头部右侧快速统计样式 */
.quick-stats { display: flex; gap: 1rem; }
.quick-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: .25rem;
  padding: .75rem 1rem;
  background: rgba(255,255,255,.6);
  border: 1px solid rgba(226,232,240,.6);
  border-radius: .75rem;
  backdrop-filter: blur(10px);
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  /* 性能优化 */
  will-change: transform, box-shadow;
  touch-action: manipulation;
}

/* 今日新增显眼样式 */
.today-new.has-data {
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.1), rgba(22, 163, 74, 0.08));
  border-color: rgba(34, 197, 94, 0.3);
  box-shadow:
    0 8px 32px rgba(34, 197, 94, 0.15),
    0 4px 16px rgba(34, 197, 94, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  animation: dataPulse 3s ease-in-out infinite;
}

.today-new.has-data .quick-stat-value {
  color: #16a34a;
  font-weight: 900;
  text-shadow: 0 2px 4px rgba(34, 197, 94, 0.3);
  animation: numGlow 1s ease-out;
}

@keyframes dataPulse {
  0%, 100% {
    transform: scale(1);
    box-shadow:
      0 8px 32px rgba(34, 197, 94, 0.15),
      0 4px 16px rgba(34, 197, 94, 0.1),
      inset 0 1px 0 rgba(255, 255, 255, 0.9);
  }
  50% {
    transform: scale(1.02);
    box-shadow:
      0 12px 40px rgba(34, 197, 94, 0.2),
      0 6px 20px rgba(34, 197, 94, 0.15),
      inset 0 1px 0 rgba(255, 255, 255, 0.95);
  }
}

@keyframes numGlow {
  0% {
    color: #16a34a;
    text-shadow: 0 0 0 rgba(34, 197, 94, 0);
  }
  100% {
    color: #16a34a;
    text-shadow: 0 2px 4px rgba(34, 197, 94, 0.3);
  }
}

/* 新增指示器样式 */
.new-indicator {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 10px;
  height: 10px;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
  animation: indicatorPulse 1.5s ease-in-out infinite;
}

.pulse-dot {
  width: 5px;
  height: 5px;
  background: #ffffff;
  border-radius: 50%;
  animation: dotPulse 1.5s ease-in-out infinite;
}

@keyframes indicatorPulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
  }
  50% {
    transform: scale(1.2);
    box-shadow: 0 4px 16px rgba(239, 68, 68, 0.6);
  }
}

@keyframes dotPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 火热标签样式 */
.hot-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: #ffffff;
  padding: 1px 4px;
  border-radius: 6px;
  font-size: 7px;
  font-weight: 800;
  letter-spacing: 0.025em;
  text-transform: uppercase;
  display: flex;
  align-items: center;
  gap: 1px;
  box-shadow: 0 2px 8px rgba(249, 115, 22, 0.4);
  animation: badgeSlideIn 0.5s ease-out;
  z-index: 10;
}

.flame-icon {
  font-size: 5px;
  animation: flameFlicker 1.2s ease-in-out infinite alternate;
}

@keyframes badgeSlideIn {
  0% {
    transform: translateX(15px) scale(0);
    opacity: 0;
  }
  100% {
    transform: translateX(0) scale(1);
    opacity: 1;
  }
}

@keyframes flameFlicker {
  0% { opacity: 1; }
  100% { opacity: 0.7; }
}
.quick-stat-label { font-size: .75rem; color: #64748b; font-weight: 500; text-transform: uppercase; letter-spacing: .05em; }
.quick-stat-value { font-size: 1.25rem; font-weight: 700; color: #f59e0b; }
.token-status.token-expired .quick-stat-value { color: #ef4444; }
.token-status.token-expired { border-color: #fecaca; background: rgba(254, 202, 202, 0.3); }

/* 统一：搜索与筛选卡片 */
.content-container { max-width: 1200px; margin: 0 auto; padding: 0 2rem; }
.search-filter-card { background: rgba(255,255,255,.95); backdrop-filter: blur(20px); border-radius: 1.5rem; box-shadow: 0 10px 25px -5px rgba(0,0,0,.1); border: 1px solid rgba(226,232,240,.8); padding: 2rem; margin-bottom: 2rem; }
.search-section { margin-bottom: 1.5rem; }
.search-input-wrapper { position: relative; max-width: 500px; }
.search-icon { position: absolute; left: 1rem; top: 50%; transform: translateY(-50%); width: 1.25rem; height: 1.25rem; color: #94a3b8; stroke-width: 2; }
.search-input { width: 100%; padding: 1rem 1rem 1rem 3rem; border: 2px solid #e2e8f0; border-radius: 1rem; font-size: .875rem; transition: all .2s ease; background: #fff; }
.search-input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,.1); }
.clear-search { position: absolute; right: .75rem; top: 50%; transform: translateY(-50%); display: flex; align-items: center; justify-content: center; width: 1.5rem; height: 1.5rem; border: none; background: #f1f5f9; color: #64748b; border-radius: .375rem; cursor: pointer; transition: all .2s ease; }
.clear-search:hover { background: #e2e8f0; color: #475569; }
.filter-section { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1.5rem; }
.filter-group { display: flex; flex-direction: column; gap: .5rem; }
.filter-label { font-size: .875rem; font-weight: 600; color: #374151; }
.filter-select { padding: .75rem 1rem; border: 2px solid #e2e8f0; border-radius: .75rem; font-size: .875rem; background: #fff; color: #374151; cursor: pointer; transition: all .2s ease; }
.filter-select:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,.1); }

/* 统一：表格与卡片样式 */
.table-card { background: rgba(255,255,255,.95); backdrop-filter: blur(20px); border-radius: 1.5rem; box-shadow: 0 20px 25px -5px rgba(0,0,0,.1), 0 10px 10px -5px rgba(0,0,0,.04); border: 1px solid rgba(226,232,240,.8); overflow: hidden; }
.table-wrapper { overflow-x: auto; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table thead { background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%); }
.modern-table th { padding: 1.5rem 1.25rem; text-align: left; font-weight: 600; font-size: .875rem; color: #475569; text-transform: uppercase; letter-spacing: .05em; border-bottom: 2px solid #e2e8f0; }
.modern-table td { padding: 1.25rem; border-bottom: 1px solid #f1f5f9; vertical-align: top; }
.table-row { transition: all .2s ease; }
.table-row:hover { background: rgba(102,126,234,.02); transform: scale(1.001); }

/* 统一：分页组件样式 */
.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; padding: 1.5rem 2rem; border-top: 1px solid #f1f5f9; background: rgba(248,250,252,.5); }
.pagination-info { display: flex; align-items: center; }
.pagination-text { font-size: .875rem; color: #64748b; font-weight: 500; }
.pagination-controls { display: flex; align-items: center; gap: .5rem; }
.pagination-btn { display: inline-flex; align-items: center; gap: .5rem; padding: .5rem 1rem; border: 1px solid #e2e8f0; background: #fff; color: #64748b; border-radius: .5rem; font-size: .875rem; font-weight: 500; cursor: pointer; transition: all .2s ease; }
.pagination-btn:hover:not(:disabled) { background: #f8fafc; border-color: #cbd5e1; color: #475569; }
.pagination-btn:disabled { opacity: .5; cursor: not-allowed; }
.pagination-icon { width: 1rem; height: 1rem; stroke-width: 2; }
.pagination-numbers { display: flex; align-items: center; gap: .25rem; margin: 0 .5rem; }
.pagination-number { display: inline-flex; align-items: center; justify-content: center; width: 2.5rem; height: 2.5rem; border: 1px solid #e2e8f0; background: #fff; color: #64748b; border-radius: .5rem; font-size: .875rem; font-weight: 500; cursor: pointer; transition: all .2s ease; }
.pagination-number:hover { background: #f8fafc; border-color: #cbd5e1; color: #475569; }
.pagination-number-active { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-color: #667eea; color: #fff; box-shadow: 0 2px 8px rgba(102,126,234,.3); }
.pagination-number:disabled { background: transparent; border: none; color: #94a3b8; cursor: default; }

/* 统一：移动端适配（简化版） */
@media (max-width: 768px) {
  .header-content { padding: 0 1rem; }
  .header-main { flex-direction: column; gap: 2rem; }
  .content-container { padding: 0 1rem; }
  .search-filter-card { padding: 1.5rem; }
  .table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
  .modern-table { min-width: 800px; }
  .pagination-wrapper { flex-direction: column; gap: 1rem; padding: 1rem; }
}

/* 编辑弹窗样式 */
.modal-mask { position: fixed; z-index: 50; inset: 0; background: rgba(15, 23, 42, .45); display: grid; place-items: center; padding: 1rem; }
.modal-wrapper { width: 100%; max-width: 720px; }
.modal-container { background: #fff; border-radius: 1rem; box-shadow: 0 20px 40px rgba(0,0,0,.2); overflow: hidden; }
.modal-header { display: flex; align-items: center; justify-content: space-between; padding: 1rem 1.25rem; border-bottom: 1px solid #e5e7eb; }
.modal-close { border: none; background: transparent; font-size: 1.25rem; cursor: pointer; color: #64748b; }
.modal-body { padding: 1.25rem; }
.modal-footer { display: flex; justify-content: flex-end; gap: .75rem; padding: 1rem 1.25rem; border-top: 1px solid #e5e7eb; }
.form-grid { display: grid; grid-template-columns: 120px 1fr; gap: .75rem 1rem; align-items: center; }
.form-input { width: 100%; padding: .625rem .75rem; border: 1px solid #e5e7eb; border-radius: .5rem; font-size: .875rem; }
.divider { height: 1px; background: #e5e7eb; margin: 1rem 0; }
.password-section h4 { margin: 0 0 .5rem 0; }
.password-row { display: grid; grid-template-columns: 1fr auto; gap: .75rem; align-items: center; }
.password-input-wrap { position: relative; }
.toggle-visibility { position: absolute; right: .5rem; top: 50%; transform: translateY(-50%); border: none; background: transparent; color: #64748b; cursor: pointer; font-size: .875rem; padding: .25rem .5rem; }
.required { color: #ef4444; font-weight: 600; }
</style>


