<template>
  <div class="users problems-page">
    <!-- 页头 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-main">
          <div class="header-left">
            <div class="page-title-section">
              <div class="title-icon">
                <svg class="title-icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M12 9v3.75m9-.75a9 9 0 11-18 0 9 9 0 0118 0zm-9 3.75h.008v.008H12v-.008z"/>
                </svg>
              </div>
              <div class="page-title">
                <h1>{{ pageTitle || '问题管理' }}</h1>
                <p class="subtitle">管理所有问题反馈，跟踪处理进度</p>
              </div>
            </div>
            <div class="stats-section">
              <div class="stats-card">
                <div class="stats-item">
                  <div class="stats-icon stats-icon-total">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M12 22c5.523 0 10-4.477 10-10S17.523 2 12 2 2 6.477 2 12s4.477 10 10 10z"/><path d="m9 12 2 2 4-4"/></svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ filteredCount }}</div>
                    <div class="stats-label">当前筛选</div>
                  </div>
                </div>
                <div class="stats-divider"></div>
                <div class="stats-item">
                  <div class="stats-icon stats-icon-active">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ pendingCount }}</div>
                    <div class="stats-label">待处理数</div>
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
              <button class="btn-primary btn-create" @click="openCreate" :disabled="loading">
                <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                新增问题
              </button>
            </div>
          </div>
      </div>
      </div>
    </div>

    <!-- 搜索与筛选 -->
    <div class="content-container">
      <div class="search-filter-card">
        <div class="search-section">
          <div class="search-input-wrapper">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><circle cx="11" cy="11" r="8"></circle><path d="m21 21-4.35-4.35"></path></svg>
            <input 
              class="search-input" 
              v-model.trim="searchInput" 
              @input="applySearchDebounced" 
              placeholder="搜索 问题描述、问题类型" />
            <button v-if="searchText" class="clear-search" @click="searchInput=''; applySearchDebounced()">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
            </button>
          </div>
        </div>
        <div class="filter-section">
          <div class="filter-group">
            <label class="filter-label">状态筛选</label>
            <select class="filter-select" v-model.number="statusFilter">
              <option :value="0">全部</option>
              <option :value="1">待处理</option>
              <option :value="2">处理中</option>
              <option :value="3">已解决</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">问题类型</label>
            <input class="filter-select" v-model.trim="problemTypeFilter" placeholder="例如: 设施问题" />
          </div>
        </div>
      </div>
    </div>

    <!-- 加载骨架屏 -->
    <div v-if="loading" class="skeleton-table">
      <div class="skeleton-row" v-for="i in 6" :key="i">
        <div class="sk line w-10"></div>
        <div class="sk line w-30"></div>
        <div class="sk line w-20"></div>
        <div class="sk line w-20"></div>
        <div class="sk line w-15"></div>
        <div class="sk badge"></div>
        <div class="sk btn"></div>
      </div>
    </div>

    <!-- 表格 -->
    <div class="table-card" v-else-if="pagedItems.length">
      <div class="table-wrapper">
        <table class="modern-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>问题描述</th>
              <th>问题类型</th>
              <th>联系人</th>
              <th>图片</th>
              <th>提交时间</th>
              <th>更新时间</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <transition-group tag="tbody" name="list">
            <tr v-for="it in pagedItems" :key="it.feedbackId" class="table-row">
              <td>{{ it.feedbackId }}</td>
              <td>
                <div class="user-lines">
                  <div class="user-main">{{ it.description }}</div>
                </div>
              </td>
              <td>
                <div class="user-lines">
                  <div class="user-main">{{ it.problemType || 'N/A' }}</div>
                </div>
              </td>
              
              <td>
                <div class="user-lines">
                  <div class="user-main">{{ it.contactPerson || 'N/A' }}</div>
                  <div class="user-sub">{{ it.contactInfo || 'N/A' }}</div>
                </div>
              </td>
              <td>
                <div class="user-lines">
                  <div class="user-main" v-if="parseImages(it.imageUrls).length">
                    <div v-for="(img, idx) in parseImages(it.imageUrls)" :key="idx" class="photo-cell" @click="viewPhoto(img, `问题反馈 #${it.feedbackId}`)" style="margin-right:6px; display:inline-block; cursor:pointer;">
                      <img :src="img" alt="img" style="width:40px; height:40px; object-fit:cover; border-radius:6px; border:1px solid #e5e7eb;" />
                      <div class="photo-overlay">
                        <svg class="photo-view-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                          <path d="M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z"></path>
                          <path d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
                        </svg>
                      </div>
                    </div>
                  </div>
                  <div class="user-sub" v-else>无</div>
                </div>
              </td>
              <td>{{ formatDateTime(it.createdAt) }}</td>
              <td>{{ formatDateTime(it.updatedAt) }}</td>
              <td>
                <span :class="['badge-pill', statusClass(it.status)]">{{ statusText(it.status) }}</span>
              </td>
              <td>
                <div class="action-buttons">
                  <button class="btn-secondary" @click="openEdit(it)">更新状态</button>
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

    <!-- 底部分页 -->
    <div v-if="!loading && pagedItems.length" class="pagination-wrapper">
      <div class="pagination-info">
        <span class="pagination-text">
          显示第 {{ pageStart + 1 }} - {{ pageEnd }} 条，共 {{ filteredCount }} 条记录
        </span>
      </div>
      <div class="pagination-controls">
        <button class="pagination-btn" :disabled="currentPage === 1" @click="goPrev">
          <svg class="pagination-icon" viewBox="0 0 24 24"><polyline points="15,18 9,12 15,6"></polyline></svg> 上一页
        </button>
        <div class="pagination-numbers">
          <button 
            v-for="(page, index) in pageNumbers" 
            :key="index"
            :class="['pagination-number', { 'pagination-number-active': page === currentPage }]"
            :disabled="page === '…'"
            @click="page !== '…' ? goToPage(page) : null"
          >{{ page }}</button>
        </div>
        <button class="pagination-btn" :disabled="currentPage === totalPages" @click="goNext">
          下一页 <svg class="pagination-icon" viewBox="0 0 24 24"><polyline points="9,18 15,12 9,6"></polyline></svg>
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
      <div v-if="error.includes('权限不足') || error.includes('未登录') || error.includes('不是管理员')" class="error-actions">
        <button class="btn-primary" @click="$router.push('/login')">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/>
            <polyline points="10,17 15,12 10,7"/>
            <line x1="15" y1="12" x2="3" y2="12"/>
          </svg>
          前往登录
        </button>
      </div>
    </div>

    <!-- 编辑弹窗 -->
    <div v-if="showEdit" class="modal-mask">
      <div class="modal-wrapper" @click.self="showEdit=false">
        <div class="modal-container">
          <div class="modal-header">
            <h3>更新问题状态 (ID: {{ form.feedbackId }})</h3>
            <button class="modal-close" @click="showEdit=false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-grid">
              <label>新状态</label>
              <select class="form-input" v-model.number="form.status">
                <option :value="1">待处理</option>
                <option :value="2">处理中</option>
                <option :value="3">已解决</option>
              </select>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="showEdit=false">取消</button>
            <button class="btn-primary" @click="submitEdit">保存</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增问题弹窗 -->
    <div v-if="showCreate" class="modal-mask">
      <div class="modal-wrapper" @click.self="showCreate=false">
        <div class="modal-container">
          <div class="modal-header">
            <h3>新增问题反馈</h3>
            <button class="modal-close" @click="showCreate=false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-grid">
              <label>问题类型</label>
              <input class="form-input" v-model.trim="createForm.problemType" placeholder="例如：设施问题" />
              
              <label>问题描述</label>
              <textarea class="form-input" rows="4" v-model.trim="createForm.description" placeholder="请详细描述问题"></textarea>

              <label>联系人</label>
              <input class="form-input" v-model.trim="createForm.contactPerson" placeholder="联系人姓名" />

              <label>联系方式</label>
              <input class="form-input" v-model.trim="createForm.contact" placeholder="手机号或其他联系方式" />

              <label>图片(可选)</label>
              <input class="form-input" type="file" multiple @change="onFilesChange" />
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn-secondary" @click="showCreate=false">取消</button>
            <button class="btn-primary" @click="submitCreate" :disabled="creating || !createForm.description">{{ creating ? '提交中...' : '提交' }}</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 图片查看器 -->
    <div v-if="photoViewer.show" class="photo-viewer-overlay" @click="closePhotoViewer">
      <div class="photo-viewer-container" @click.stop>
        <div class="photo-viewer-header">
          <h3 class="photo-viewer-title">{{ photoViewer.title }}</h3>
          <button class="photo-viewer-close" @click="closePhotoViewer">
            <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
        <div class="photo-viewer-body">
          <img :src="photoViewer.url" :alt="photoViewer.title" class="photo-viewer-image" />
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '@/utils/http'
import { getToken } from '@/utils/auth'

export default {
  name: 'Problems',
  props: {
    pageTitle: { type: String, default: '' }
  },
  data() {
    return { 
      items: [], 
      loading: false,
      error: '',
      showEdit: false,
      form: { feedbackId: null, status: 1 },
      showCreate: false,
      creating: false,
      createForm: { problemType: '', description: '', contactPerson: '', contact: '' },
      createFiles: [],
      // 筛选
      searchInput: '',
      searchText: '',
      statusFilter: 0,
      problemTypeFilter: '',
      // 分页
      pageSize: 8,
      currentPage: 1,
      // 登录状态
      isTokenValid: true,
      // 图片查看器
      photoViewer: {
        show: false,
        url: '',
        title: ''
      }
    }
  },
  async mounted() {
    this.checkTokenValidity()
    const ok = await this.checkAuthStatus()
    if (!ok) return
    await this.load()

    // 添加键盘事件监听
    document.addEventListener('keydown', this.handleKeydown)
  },
  beforeDestroy() {
    // 清理定时器
    if (this._searchTimer) {
      clearTimeout(this._searchTimer)
      this._searchTimer = null
    }
    // 移除键盘事件监听
    document.removeEventListener('keydown', this.handleKeydown)
  },
  computed: {
    displayItems() {
      const kw = this.searchText.toLowerCase().trim()
      const byKw = (it) => !kw || [it.description, it.problemType, it.contactPerson, it.contactInfo]
        .filter(Boolean)
        .some(v => String(v).toLowerCase().includes(kw))
      
      const byStatus = (it) => this.statusFilter === 0 || it.status === this.statusFilter
      const byProblemType = (it) => !this.problemTypeFilter || String(it.problemType).toLowerCase().includes(this.problemTypeFilter.toLowerCase())

      return this.items.filter(it => byKw(it) && byStatus(it) && byProblemType(it))
    },
    pendingCount() {
      return this.items.filter(it => it.status === 1).length
    },
    filteredCount() { return this.displayItems.length },
    totalPages() { return Math.max(1, Math.ceil(this.filteredCount / this.pageSize)) },
    pageStart() { return (this.currentPage - 1) * this.pageSize },
    pageEnd() { return Math.min(this.filteredCount, this.pageStart + this.pageSize) },
    pagedItems() { return this.displayItems.slice(this.pageStart, this.pageEnd) },
    todayNewCount() {
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      return this.items.filter(item => {
        if (!item.createdAt) return false
        const createdDate = new Date(item.createdAt)
        if (isNaN(createdDate.getTime())) return false
        createdDate.setHours(0, 0, 0, 0)
        return createdDate.getTime() === today.getTime()
      }).length
    },
    hasTodayData() {
      return this.todayNewCount > 0
    },
    pageNumbers() {
      const total = this.totalPages, curr = this.currentPage, pages = []
      const push = (v) => pages.push(v)
      const addRange = (s,e) => { for (let i=s;i<=e;i++) push(i) }
      if (total <= 7) {
        addRange(1, total)
      } else {
        if (curr <= 4) { addRange(1, 5); push('…'); push(total) }
        else if (curr >= total - 3) { push(1); push('…'); addRange(total-4, total) }
        else { push(1); push('…'); addRange(curr-1, curr+1); push('…'); push(total) }
      }
      return pages
    }
  },
  methods: {
    parseImages(imageUrls) {
      if (!imageUrls) return []
      try {
        return String(imageUrls)
          .split(',')
          .map(s => s.trim())
          .filter(Boolean)
      } catch { return [] }
    },
    checkTokenValidity() {
      try {
        const token = getToken()
        if (!token) {
          this.isTokenValid = false
          return
        }
        const parts = token.split('.')
        if (parts.length !== 3) {
          this.isTokenValid = false
          return
        }
        const payload = JSON.parse(atob(parts[1]))
        const now = Math.floor(Date.now() / 1000)
        this.isTokenValid = !payload.exp || payload.exp >= now
      } catch (e) {
        console.error('Token检查失败:', e)
        this.isTokenValid = false
      }
    },
    async checkAuthStatus() {
      const token = getToken()
      const isAdmin = localStorage.getItem('userIsSuperAdmin') === 'true'
      const userInfo = localStorage.getItem('userInfo')
      
      console.log('Auth Status Check:', {
        hasToken: !!token,
        isAdmin: isAdmin,
        userInfo: userInfo ? JSON.parse(userInfo) : null
      })
      
      if (!token) {
        this.error = '未登录，请先登录管理员账号'
        return false
      }
      
      // 验证token中的管理员权限
      try {
        const parts = token.split('.')
        if (parts.length === 3) {
          const payload = JSON.parse(atob(parts[1]))
          const tokenIsAdmin = payload.isSuperAdmin === true
          
          console.log('Token payload:', payload)
          console.log('Token admin status:', tokenIsAdmin)
          
          // 若明确为false，直接拒绝；若为null/undefined，尝试从后端获取用户信息兜底
          if (payload.isSuperAdmin === false) {
            this.error = '当前账号不是管理员，无法访问此页面'
            return false
          }
          if (payload.isSuperAdmin === null || payload.isSuperAdmin === undefined) {
            try {
              const infoRes = await http.get('/auth/user/info')
              const user = infoRes?.data?.data
              if (user?.isSuperAdmin === true) {
                // 同步到本地
                localStorage.setItem('userIsSuperAdmin', 'true')
                try { localStorage.setItem('userInfo', JSON.stringify(user)) } catch {}
                console.log('从后端确认管理员身份，已同步本地状态')
              } else {
                this.error = '当前账号不是管理员，无法访问此页面'
                return false
              }
            } catch (e) {
              console.error('获取用户信息失败:', e)
              this.error = '无法确认管理员身份，请重新登录'
              return false
            }
          }
          
          // 同步localStorage和token中的管理员状态
          if (isAdmin !== tokenIsAdmin) {
            localStorage.setItem('userIsSuperAdmin', String(tokenIsAdmin))
            console.log('同步管理员状态:', tokenIsAdmin)
          }
        }
      } catch (e) {
        console.error('Token解析失败:', e)
        this.error = 'Token无效，请重新登录'
        return false
      }
      return true
    },
    openEdit(it) {
      this.form.feedbackId = it.feedbackId
      this.form.status = it.status
      this.showEdit = true
    },
    openCreate() {
      this.createForm = { problemType: '', description: '', contactPerson: '', contact: '' }
      this.createFiles = []
      this.showCreate = true
    },
    onFilesChange(e) {
      const files = Array.from(e.target.files || [])
      this.createFiles = files
    },
    async submitEdit() {
      if (!this.form.feedbackId) return
      try {
        await http.put(`/api/admin/problem/feedback/${this.form.feedbackId}/status`, null, { 
          params: { status: this.form.status } 
        })
        const idx = this.items.findIndex(x => x.feedbackId === this.form.feedbackId)
        if (idx !== -1) this.items[idx].status = this.form.status
        this.showEdit = false
      } catch (e) {
        this.error = `更新失败: ${e?.response?.data?.msg || e.message}`
      }
    },
    async submitCreate() {
      if (!this.createForm.description || !this.createForm.contactPerson || !this.createForm.contact) {
        this.error = '请完整填写问题描述、联系人和联系方式'
        return
      }
      try {
        this.creating = true
        const fd = new FormData()
        fd.append('type', this.createForm.problemType || '')
        fd.append('description', this.createForm.description)
        fd.append('contactPerson', this.createForm.contactPerson)
        fd.append('contact', this.createForm.contact)
        this.createFiles.forEach(f => fd.append('images', f))
        const res = await http.post('/api/problem/feedback', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
        if (res?.data?.code === 0) {
          this.showCreate = false
          await this.load()
        } else {
          this.error = res?.data?.message || '提交失败'
        }
      } catch (e) {
        this.error = `提交失败: ${e?.response?.data?.message || e.message}`
      } finally {
        this.creating = false
      }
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
    statusText(s) { 
      return {1:'待处理',2:'处理中',3:'已解决',4:'已取消'}[s] || '未知'
    },
    statusClass(s) {
      return {1: 'off', 2: 'on', 3: 'success'}[s] || ''
    },
    formatDateTime(v) {
      if (!v) return '-'
      try {
        const d = new Date(v)
        if (isNaN(d.getTime())) return '-'
        return d.toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
      } catch { return '-' }
    },
    parseImages(urls) {
      if (!urls || typeof urls !== 'string') return [];
      return urls.split(',').map(url => url.trim()).filter(url => url);
    },
    // 图片查看器方法
    viewPhoto(url, title) {
      this.photoViewer = {
        show: true,
        url: url,
        title: title
      }
    },
    closePhotoViewer() {
      this.photoViewer.show = false
    },
    // 处理键盘事件
    handleKeydown(event) {
      if (event.key === 'Escape' && this.photoViewer.show) {
        this.closePhotoViewer()
      }
    },
    async load() {
      this.loading = true
      this.error = ''
      try {
        // 在请求前再次检查认证状态
        const token = getToken()
        if (!token) {
          this.error = '未登录，请先登录管理员账号'
          this.items = []
          return
        }

        console.log('发送API请求到: /api/admin/problem/feedbacks')
        console.log('请求头包含token:', token ? '是' : '否')
        
        const res = await http.get('/api/admin/problem/feedbacks')
        console.log('Problems API Response:', res) // Debug log
        
        // Check if the response indicates permission error
        if (res?.data?.code === 1 && res?.data?.message?.includes('权限不足')) {
          this.error = '权限不足，需要管理员权限。请检查：1) 是否已登录管理员账号 2) Token是否有效 3) 账号是否具有管理员权限'
          this.items = []
          console.error('Permission denied:', res.data)
          
          // 额外的调试信息
          try {
            const parts = token.split('.')
            if (parts.length === 3) {
              const payload = JSON.parse(atob(parts[1]))
              console.error('当前Token payload:', payload)
              console.error('Token中的isSuperAdmin:', payload.isSuperAdmin)
            }
          } catch (e) {
            console.error('无法解析Token:', e)
          }
          return
        }
        
        // Handle different possible response structures
        let dataList = null
        if (res?.data?.data) {
          // Check if it's a paginated response like repairs
          if (res.data.data.content && Array.isArray(res.data.data.content)) {
            dataList = res.data.data.content
          } 
          // Check if it's a direct array
          else if (Array.isArray(res.data.data)) {
            dataList = res.data.data
          }
          // Check if data is at the root level
          else if (Array.isArray(res.data)) {
            dataList = res.data
          }
        }
        // Fallback: check if response itself is an array
        else if (Array.isArray(res)) {
          dataList = res
        }

        if (Array.isArray(dataList)) {
          this.items = dataList.sort((a, b) => new Date(b.createdAt || 0) - new Date(a.createdAt || 0))
          console.log('Loaded problems:', this.items.length) // Debug log
        } else {
          this.items = []
          this.error = `返回的数据格式不正确。响应结构: ${JSON.stringify(res?.data || res, null, 2)}`
          console.error('Unexpected response structure:', res)
        }
      } catch (err) {
        console.error('API request failed:', err)
        if (err.response?.status === 401) {
          this.error = '认证失败，请重新登录'
        } else if (err.response?.status === 403) {
          this.error = '权限不足，需要管理员权限'
        } else {
          this.error = `请求失败: ${err.response?.data?.message || err.message}`
        }
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
/* 样式与Repairs.vue完全一致 */
.problems-page { min-height: 100%; background: #f6f7fb; color: #1f2328; padding: 6px 0 24px; }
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
.stats-icon-active { background: linear-gradient(135deg, #fef9c3 0%, #fde047 100%); color: #854d0e; }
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
.filter-select { padding: .75rem 1rem; border: 2px solid #e2e8f0; border-radius: .75rem; font-size: .875rem; background: #fff; color: #374151; cursor: pointer; transition: all .2s ease; -webkit-appearance: none; appearance: none; }
.filter-select:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 3px rgba(102,126,234,.1); }

.skeleton-table { margin-top: 12px; background: #fff; border: 1px solid #eceef3; border-radius: 16px; padding: 8px; }
.skeleton-row { display: grid; grid-template-columns: .5fr 1.5fr 1fr 1fr .8fr .5fr .8fr; gap: 14px; align-items: center; padding: 10px 8px; }
.sk { border-radius: 8px; background: linear-gradient(90deg, #f4f6fa 0%, #eef1f6 50%, #f4f6fa 100%); background-size: 200% 100%; animation: sk 1.2s ease-in-out infinite; height: 14px; }
.sk.line.w-10 { width: 10%; }
.sk.line.w-15 { width: 15%; }
.sk.line.w-20 { width: 20%; }
.sk.line.w-30 { width: 30%; }
.sk.badge { width: 80px; height: 24px; border-radius: 999px; }
.sk.btn { width: 100px; height: 32px; border-radius: 10px; }
@keyframes sk { 0% { background-position: 0% 0; } 100% { background-position: 200% 0; } }

.table-card { background: rgba(255,255,255,.95); backdrop-filter: blur(20px); border-radius: 1.5rem; box-shadow: 0 20px 25px -5px rgba(0,0,0,.1), 0 10px 10px -5px rgba(0,0,0,.04); border: 1px solid rgba(226,232,240,.8); overflow: hidden; }
.table-wrapper { overflow-x: auto; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table thead { background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%); }
.modern-table th { padding: 1.5rem 1.25rem; text-align: left; font-weight: 600; font-size: .875rem; color: #475569; text-transform: uppercase; letter-spacing: .05em; border-bottom: 2px solid #e2e8f0; }
.modern-table td { padding: 1.25rem; border-bottom: 1px solid #f1f5f9; vertical-align: top; }
.table-row { transition: all .2s ease; }
.table-row:hover { background: rgba(102,126,234,.02); }
.user-lines { display: flex; flex-direction: column; line-height: 1.4; }
.user-main { font-weight: 600; color: #334155; }
.user-sub { color: #64748b; font-size: .875rem; margin-top: 4px; }
.badge-pill { display: inline-flex; align-items: center; height: 24px; padding: 0 10px; border-radius: 999px; font-size: 12px; font-weight: 500; }
.badge-pill.on { background: #e0f2fe; color: #0369a1; border: 1px solid #bae6fd; } /* 处理中 */
.badge-pill.off { background: #fefce8; color: #a16207; border: 1px solid #fde047; } /* 待处理 */
.badge-pill.success { background: #dcfce7; color: #15803d; border: 1px solid #bbf7d0; } /* 已解决 */
.badge-pill.muted { background: #f1f5f9; color: #64748b; border: 1px solid #e2e8f0; } /* 已关闭 */

.empty { color: #667085; padding: 36px 16px; text-align: center; }
.empty-graphic { font-size: 34px; margin-bottom: 6px; }
.empty-title { font-weight: 700; }
.empty-sub { margin-top: 6px; font-size: 12px; color: #98a2b3; }
.error-message { background: #ffebee; border: 1px solid #f44336; border-radius: 12px; padding: 14px; margin: 14px 0; }
.error-message h4 { margin: 0 0 8px; color: #d32f2f; }
.error-actions { margin-top: 12px; display: flex; gap: 8px; }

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

@media (max-width: 768px) {
  .header-content, .content-container { padding: 0 1rem; }
  .header-main { flex-direction: column; gap: 2rem; }
  .search-filter-card { padding: 1.5rem; }
  .table-wrapper { overflow-x: auto; -webkit-overflow-scrolling: touch; }
  .modern-table { min-width: 800px; }
  .pagination-wrapper { flex-direction: column; gap: 1rem; padding: 1rem; }
}

.modal-mask { position: fixed; z-index: 50; inset: 0; background: rgba(15, 23, 42, .45); display: grid; place-items: center; padding: 1rem; }
.modal-wrapper { width: 100%; max-width: 520px; }
.modal-container { background: #fff; border-radius: 1rem; box-shadow: 0 20px 40px rgba(0,0,0,.2); overflow: hidden; }
.modal-header { display: flex; align-items: center; justify-content: space-between; padding: 1rem 1.25rem; border-bottom: 1px solid #e5e7eb; }
.modal-close { border: none; background: transparent; font-size: 1.25rem; cursor: pointer; color: #64748b; }
.modal-body { padding: 1.25rem; }
.modal-footer { display: flex; justify-content: flex-end; gap: .75rem; padding: 1rem 1.25rem; border-top: 1px solid #e5e7eb; }
.form-grid { display: grid; grid-template-columns: 100px 1fr; gap: .75rem 1rem; align-items: center; }
.form-input { width: 100%; padding: .625rem .75rem; border: 1px solid #e5e7eb; border-radius: .5rem; font-size: .875rem; }
.form-input[rows] { align-self: start; resize: vertical; min-height: 80px; }

.list-enter-active, .list-leave-active { transition: all .2s ease; }
.list-enter-from, .list-leave-to { opacity: 0; transform: translateY(4px); }

/* 图片查看器样式 */
.photo-cell {
  position: relative;
  display: inline-block;
  border-radius: 0.5rem;
  overflow: hidden;
  transition: all 0.2s ease;
  border: 2px solid transparent;
}

.photo-cell:hover {
  transform: scale(1.05);
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

.photo-cell img {
  transition: transform 0.3s ease;
}

.photo-cell:hover img {
  transform: scale(1.05);
}

.photo-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(102, 126, 234, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.2s ease;
  border-radius: 0.375rem;
}

.photo-cell:hover .photo-overlay {
  opacity: 1;
}

.photo-view-icon {
  width: 1.25rem;
  height: 1.25rem;
  color: white;
  stroke-width: 2;
}

/* 图片查看器模态框样式 */
.photo-viewer-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.95);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1200;
  animation: modalFadeIn 0.3s ease-out;
  padding: 2rem;
}

.photo-viewer-container {
  position: relative;
  max-width: 90vw;
  max-height: 90vh;
  background: transparent;
  border-radius: 1rem;
  overflow: hidden;
  animation: modalSlideIn 0.4s ease-out;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.8);
}

.photo-viewer-header {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.5rem 2rem;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.7) 0%, rgba(0, 0, 0, 0.5) 100%);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  z-index: 1;
}

.photo-viewer-title {
  margin: 0;
  font-size: 1.125rem;
  font-weight: 600;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.5);
}

.photo-viewer-close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.3);
  background: rgba(255, 255, 255, 0.1);
  color: white;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.photo-viewer-close:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.5);
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.2);
}

.photo-viewer-body {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  padding: 4rem 2rem 2rem 2rem;
}

.photo-viewer-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  border-radius: 0.5rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.3);
  transition: transform 0.3s ease;
}

.photo-viewer-image:hover {
  transform: scale(1.02);
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    backdrop-filter: blur(0px);
  }
  to {
    opacity: 1;
    backdrop-filter: blur(20px);
  }
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: scale(0.9) translateY(20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}
</style>


