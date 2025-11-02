<template>
  <div class="audit">
    <div class="page-header">
      <div class="header-content">
        <div class="header-main">
          <div class="header-left">
            <div class="page-title-section">
              <div class="title-icon">
                <svg class="title-icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M3 3h18v18H3z"/><path d="m9 12 2 2 4-4"/>
                </svg>
              </div>
              <div class="page-title">
                <h1>系统审计日志</h1>
                <p class="subtitle">关键操作留痕，支持搜索与筛选</p>
              </div>
            </div>
          </div>
          <div class="header-actions">
            <div class="action-buttons">
              <button class="btn-secondary btn-refresh" @click="load" :disabled="loading">
                <svg class="icon" :class="{ rotating: loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/></svg>
                {{ loading ? '刷新中...' : '刷新' }}
              </button>
            </div>
          </div>
        </div>
        <div class="filters">
          <div class="search-input-wrapper">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><circle cx="11" cy="11" r="8"></circle><path d="m21 21-4.35-4.35"></path></svg>
            <input class="search-input" v-model.trim="searchInput" @input="applySearchDebounced" placeholder="搜索 操作者、动作、目标、详情" />
            <button v-if="searchText" class="clear-search" @click="searchInput=''; applySearchDebounced()">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
            </button>
          </div>
          <div class="filter-group">
            <label class="filter-label">动作</label>
            <select class="filter-select" v-model="actionFilter">
              <option value="">全部</option>
              <option v-for="a in actionOptions" :key="a" :value="a">{{ a }}</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <div class="cards-overview">
      <div class="ov-card">
        <div class="ov-title">近7天总操作</div>
        <div class="ov-num">{{ ov.total7d }}</div>
      </div>
      <div class="ov-card">
        <div class="ov-title">近7天高风险</div>
        <div class="ov-num warn">{{ ov.risk7d }}</div>
      </div>
      <div class="ov-card">
        <div class="ov-title">删除操作</div>
        <div class="ov-num">{{ ov.delete7d }}</div>
      </div>
      <div class="ov-card">
        <div class="ov-title">权限变更</div>
        <div class="ov-num">{{ ov.permission7d }}</div>
      </div>
    </div>

    <div v-if="loading" class="skeleton-table">
      <div class="skeleton-row" v-for="i in 6" :key="i">
        <div class="sk line w-10"></div>
        <div class="sk line w-15"></div>
        <div class="sk line w-15"></div>
        <div class="sk line w-20"></div>
        <div class="sk line w-10"></div>
        <div class="sk line w-30"></div>
        <div class="sk line w-15"></div>
      </div>
    </div>

    <div class="table-card" v-else-if="pagedItems.length">
      <div class="table-wrapper">
        <table class="modern-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>操作者</th>
          <th>动作</th>
          <th>目标类型</th>
          <th>目标ID</th>
          <th>详情</th>
          <th>时间</th>
        </tr>
      </thead>
      <tbody>
            <tr v-for="it in pagedItems" :key="it.id" class="table-row">
          <td>{{ it.id }}</td>
              <td><span class="badge">{{ getOperatorName(it.operatorId) }}</span></td>
              <td><span class="tag" :class="tagClass(it.action)">{{ it.action }}</span></td>
          <td>{{ it.targetType }}</td>
          <td>{{ it.targetId }}</td>
              <td class="detail-cell" :title="it.detail">{{ it.detail }}</td>
              <td>{{ formatDateTime(it.createdAt) }}</td>
        </tr>
      </tbody>
    </table>
      </div>
    </div>

    <div v-else class="empty">
      <div class="empty-graphic">🗂️</div>
      <div class="empty-title">{{ loading ? '加载中...' : '暂无日志' }}</div>
      <div class="empty-sub">操作日志将在关键变更时自动记录</div>
    </div>

    <div v-if="!loading && pagedItems.length" class="pagination-wrapper">
      <div class="pagination-info">
        <span class="pagination-text">显示第 {{ pageStart + 1 }} - {{ pageEnd }} 条，共 {{ filteredCount }} 条记录</span>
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
  </div>
</template>

<script>
import http from '@/utils/http'

export default {
  name: 'Audit',
  data() {
    return { items: [], loading: false, searchInput: '', searchText: '', actionFilter: '', pageSize: 8, currentPage: 1, userMap: {}, ov: { total7d: 0, risk7d: 0, delete7d: 0, permission7d: 0 } }
  },
  async mounted() { await this.load() },
  computed: {
    actionOptions() {
      const set = new Set((this.items || []).map(x => x.action).filter(Boolean))
      return Array.from(set)
    },
    displayItems() {
      const kw = this.searchText.toLowerCase().trim()
      const byKw = (it) => {
        const name = this.getOperatorName(it.operatorId)
        return !kw || [name, it.operatorId, it.action, it.targetType, it.targetId, it.detail]
          .filter(Boolean)
          .some(v => String(v).toLowerCase().includes(kw))
      }
      const byAction = (it) => !this.actionFilter || it.action === this.actionFilter
      return (this.items || []).filter(it => byKw(it) && byAction(it))
    },
    filteredCount() { return this.displayItems.length },
    totalPages() { return Math.max(1, Math.ceil(this.filteredCount / this.pageSize)) },
    pageStart() { return (this.currentPage - 1) * this.pageSize },
    pageEnd() { return Math.min(this.filteredCount, this.pageStart + this.pageSize) },
    pagedItems() { return this.displayItems.slice(this.pageStart, this.pageEnd) },
    pageNumbers() {
      const total = this.totalPages, curr = this.currentPage, pages = []
      const push = (v) => pages.push(v)
      const addRange = (s,e) => { for (let i=s;i<=e;i++) push(i) }
      if (total <= 7) { addRange(1, total) }
      else if (curr <= 4) { addRange(1, 5); push('…'); push(total) }
      else if (curr >= total - 3) { push(1); push('…'); addRange(total-4, total) }
      else { push(1); push('…'); addRange(curr-1, curr+1); push('…'); push(total) }
      return pages
    }
  },
  methods: {
    applySearchDebounced() {
      clearTimeout(this._t)
      this._t = setTimeout(() => { this.searchText = this.searchInput; this.currentPage = 1 }, 220)
    },
    formatDateTime(v) {
      if (!v) return '-'
      try {
        const d = new Date(v)
        if (isNaN(d.getTime())) return '-'
        return d.toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
      } catch { return '-' }
    },
    tagClass(a) {
      if (!a) return ''
      const m = { CREATE: 'tag-green', UPDATE: 'tag-blue', DELETE: 'tag-red', LOGIN: 'tag-purple', PERMISSION: 'tag-amber' }
      return m[a] || 'tag-gray'
    },
    getOperatorName(userId) {
      if (!userId) return '-'
      return this.userMap[userId] || userId
    },
    goPrev() { if (this.currentPage > 1) this.currentPage-- },
    goNext() { if (this.currentPage < this.totalPages) this.currentPage++ },
    goToPage(p) { this.currentPage = p },
    async load() {
      this.loading = true
      try {
        const [auditRes, usersRes] = await Promise.all([
          http.get('/api/admin/audit'),
          http.get('/api/admin/users')
        ])
        this.items = auditRes?.data?.data || []
        const users = Array.isArray(usersRes?.data?.data) ? usersRes.data.data : []
        const map = {}
        users.forEach(u => {
          const name = u?.nickname || u?.username || u?.userId
          if (u?.userId && name) map[u.userId] = name
        })
        this.userMap = map
        // 7天窗口统计
        const now = Date.now()
        const is7d = (t) => { const x = new Date(t).getTime(); return !isNaN(x) && (now - x) <= 7*24*3600*1000 }
        const logs7d = (this.items || []).filter(x => is7d(x.createdAt))
        const riskSet = new Set(['PERMISSION', 'DELETE', 'LOGIN_FAIL'])
        this.ov = {
          total7d: logs7d.length,
          risk7d: logs7d.filter(x => riskSet.has(x.action)).length,
          delete7d: logs7d.filter(x => x.action === 'DELETE').length,
          permission7d: logs7d.filter(x => x.action === 'PERMISSION').length
        }
        this.currentPage = 1
      } finally { this.loading = false }
    }
  }
}
</script>

<style scoped>
.audit { min-height: 100%; background: radial-gradient(1200px 600px at 10% -10%, rgba(22,119,255,.05), transparent 60%), radial-gradient(1000px 500px at 110% 10%, rgba(255,159,26,.08), transparent 60%), linear-gradient(180deg, #f7f8fb 0%, #ffffff 100%); color: #1f2328; }
.page-header { background: linear-gradient(135deg, rgba(255,255,255,.98) 0%, rgba(248,250,252,.95) 100%); backdrop-filter: saturate(160%) blur(14px); border-bottom: 1px solid rgba(226,232,240,.8); padding: 2rem 0 1.25rem; margin-bottom: 1.25rem; box-shadow: 0 10px 30px -10px rgba(0,0,0,.10); position: relative; overflow: hidden; }
.page-header::before { content: ''; position: absolute; inset: 0; background: linear-gradient(135deg, rgba(102,126,234,.03) 0%, rgba(118,75,162,.02) 100%); pointer-events: none; }
.header-content { max-width: 1200px; margin: 0 auto; padding: 0 2rem; position: relative; z-index: 1; }
.header-main { display: flex; align-items: center; justify-content: space-between; gap: 2rem; }
.page-title-section { display: flex; align-items: center; gap: 1rem; }
.title-icon { width: 3rem; height: 3rem; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-radius: 1rem; display: flex; align-items: center; justify-content: center; box-shadow: 0 8px 24px rgba(102,126,234,.3); }
.title-icon-svg { width: 1.5rem; height: 1.5rem; color: #fff; stroke-width: 2; }
.page-title h1 { margin: 0 0 .25rem 0; font-size: 1.6rem; font-weight: 900; background: linear-gradient(135deg, #1e293b 0%, #475569 100%); -webkit-background-clip: text; -webkit-text-fill-color: transparent; letter-spacing: .25px; }
.subtitle { margin: 0; color: #64748b; font-size: .9rem; }
.header-actions { display: flex; align-items: center; gap: .75rem; }
.action-buttons { display: flex; gap: .75rem; }
.btn-secondary { background: rgba(255,255,255,.85); color: #475569; border: 1px solid #e2e8f0; box-shadow: 0 2px 8px rgba(0,0,0,.06); border-radius: .8rem; padding: .6rem 1rem; font-weight: 700; transition: background .18s ease, box-shadow .18s ease, transform .12s ease, border-color .18s ease; backdrop-filter: saturate(140%) blur(6px); }
.btn-secondary:hover { background: rgba(255,255,255,.95); border-color: #dbe2ea; transform: translateY(-1px); box-shadow: 0 8px 22px rgba(0,0,0,.08); }
.btn-secondary:focus-visible { outline: none; box-shadow: 0 0 0 4px rgba(99,102,241,.15); }
.icon { width: 1rem; height: 1rem; stroke-width: 2; }
.rotating { animation: rotate 1s linear infinite; }
@keyframes rotate { from { transform: rotate(0deg); } to { transform: rotate(360deg); } }

.filters { display: flex; align-items: center; gap: 1rem; margin-top: 1rem; }
.search-input-wrapper { position: relative; max-width: 520px; flex: 1; }
.search-icon { position: absolute; left: 1rem; top: 50%; transform: translateY(-50%); width: 1.1rem; height: 1.1rem; color: #94a3b8; stroke-width: 2; }
.search-input { width: 100%; padding: .85rem .95rem .85rem 2.6rem; border: 2px solid #e2e8f0; border-radius: .9rem; font-size: .95rem; background: #fff; transition: border-color .18s ease, box-shadow .18s ease; }
.search-input:hover { border-color: #d6dce4; }
.search-input:focus { outline: none; border-color: #667eea; box-shadow: 0 0 0 4px rgba(102,126,234,.12); }
.clear-search { position: absolute; right: .6rem; top: 50%; transform: translateY(-50%); display: grid; place-items: center; width: 1.7rem; height: 1.7rem; border: none; background: #f1f5f9; color: #64748b; border-radius: .5rem; cursor: pointer; transition: background .15s ease; }
.clear-search:hover { background: #e7edf6; }
.filter-group { display: flex; align-items: center; gap: .5rem; }
.filter-label { font-size: .85rem; font-weight: 700; color: #374151; letter-spacing: .2px; }
.filter-select { padding: .65rem .85rem; border: 2px solid #e2e8f0; border-radius: .7rem; font-size: .9rem; background: #fff; color: #374151; cursor: pointer; transition: border-color .15s ease; }
.filter-select:hover, .filter-select:focus { border-color: #dbe2ea; }

.cards-overview { max-width: 1200px; margin: 0 auto 16px; padding: 0 2rem; display: grid; grid-template-columns: repeat(auto-fill, minmax(240px, 1fr)); gap: 16px; }
.ov-card { background: linear-gradient(180deg, rgba(255,255,255,.92), rgba(255,255,255,.88)); border: 1px solid #e6ebf2; border-radius: 16px; padding: 18px 20px; box-shadow: 0 12px 28px rgba(0,0,0,.06), 0 4px 12px rgba(0,0,0,.04); backdrop-filter: saturate(160%) blur(8px); transition: transform .16s ease, box-shadow .2s ease; }
.ov-card:hover { transform: translateY(-2px); box-shadow: 0 18px 36px rgba(0,0,0,.10), 0 8px 16px rgba(0,0,0,.06); }
.ov-title { color: #64748b; font-size: 13px; font-weight: 800; letter-spacing: .25px; }
.ov-num { margin-top: 8px; font-size: 32px; font-weight: 900; color: #0b1220; letter-spacing: .3px; line-height: 1; }
.ov-num.warn { color: #b45309; }

@media (max-width: 640px) {
  .cards-overview { grid-template-columns: 1fr; padding: 0 1rem; gap: 12px; }
  .ov-card { padding: 16px; }
  .ov-num { font-size: 28px; }
}

.skeleton-table { margin: 12px auto 0; background: rgba(255,255,255,.96); border: 1px solid #eceef3; border-radius: 16px; padding: 10px; max-width: 1200px; box-shadow: 0 8px 20px rgba(0,0,0,.05); }
.skeleton-row { display: grid; grid-template-columns: .8fr 1.2fr 1fr 1fr 1fr 2fr 1.2fr; gap: 14px; align-items: center; padding: 10px 8px; }
.sk { border-radius: 8px; background: linear-gradient(90deg, #f4f6fa 0%, #eef1f6 50%, #f4f6fa 100%); background-size: 200% 100%; animation: sk 1.2s ease-in-out infinite; height: 14px; }
.sk.line.w-10, .sk.line.w-15, .sk.line.w-20, .sk.line.w-30 { width: 100%; }
@keyframes sk { 0% { background-position: 0% 0; } 100% { background-position: 200% 0; } }

.table-card { position: relative; background: linear-gradient(180deg, rgba(255,255,255,.90), rgba(255,255,255,.86)); backdrop-filter: saturate(160%) blur(12px); border-radius: 18px; box-shadow: 0 20px 28px -6px rgba(0,0,0,.10), 0 10px 12px -8px rgba(0,0,0,.06); border: 1px solid rgba(226,232,240,.85); overflow: hidden; max-width: 1200px; margin: 12px auto 0; }
.table-card::before { content: ''; position: absolute; inset: 0; border-radius: 18px; padding: 1px; background: linear-gradient(120deg, rgba(226,232,240,.9), rgba(147,197,253,.45)); -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0); -webkit-mask-composite: xor; mask-composite: exclude; pointer-events: none; }
.table-wrapper { overflow-x: auto; }
.modern-table { width: 100%; border-collapse: separate; border-spacing: 0; }
.modern-table thead { position: sticky; top: 0; z-index: 1; background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%); box-shadow: 0 1px 0 #e2e8f0; }
.modern-table th { padding: 14px 16px; text-align: left; font-weight: 800; font-size: .86rem; color: #475569; text-transform: uppercase; letter-spacing: .06em; border-bottom: 2px solid #e2e8f0; }
.modern-table td { padding: 13px 16px; border-bottom: 1px solid #f1f5f9; vertical-align: top; font-size: .96rem; color: #1f2937; }
.modern-table tbody tr:nth-child(even) td { background: #fafbfc; }
.table-row:hover td { background: #f6f9ff; }
.modern-table th:first-child, .modern-table td:first-child { padding-left: 20px; }
.modern-table th:last-child, .modern-table td:last-child { padding-right: 20px; }
.detail-cell { max-width: 520px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; color: #475569; }
.badge { display: inline-flex; align-items: center; height: 24px; padding: 0 10px; border-radius: 999px; font-size: 12px; font-weight: 800; background: #eef2ff; color: #3730a3; border: 1px solid #e0e7ff; box-shadow: 0 1px 0 rgba(55,48,163,.08); }
.tag { display: inline-flex; align-items: center; height: 22px; padding: 0 10px; border-radius: 999px; font-size: 12px; font-weight: 800; border: 1px solid transparent; }
.tag-green { background: #e8fff3; color: #065f46; border-color: #c7f9db; }
.tag-blue { background: #eaf6ff; color: #075985; border-color: #cfeafe; }
.tag-red { background: #fff1f2; color: #991b1b; border-color: #fecdd3; }
.tag-purple { background: #f5f3ff; color: #6b21a8; border-color: #e9d5ff; }
.tag-amber { background: #fff7ed; color: #92400e; border-color: #fed7aa; }
.tag-gray { background: #f8fafc; color: #334155; border-color: #e2e8f0; }

.empty { color: #667085; padding: 36px 16px; text-align: center; }
.empty-graphic { font-size: 34px; margin-bottom: 6px; }
.empty-title { font-weight: 800; }
.empty-sub { margin-top: 6px; font-size: 12px; color: #98a2b3; }

.pagination-wrapper { display: flex; justify-content: space-between; align-items: center; padding: 14px 20px; border-top: 1px solid #f1f5f9; background: rgba(248,250,252,.65); max-width: 1200px; margin: 0 auto; border-bottom-left-radius: 18px; border-bottom-right-radius: 18px; backdrop-filter: saturate(160%) blur(4px); }
.pagination-info { display: flex; align-items: center; }
.pagination-text { font-size: .9rem; color: #64748b; font-weight: 700; }
.pagination-controls { display: flex; align-items: center; gap: .6rem; }
.pagination-btn { display: inline-flex; align-items: center; gap: .5rem; padding: .55rem 1rem; border: 1px solid #e2e8f0; background: #fff; color: #64748b; border-radius: .7rem; font-size: .9rem; font-weight: 700; cursor: pointer; transition: all .2s ease; box-shadow: 0 1px 2px rgba(0,0,0,.04); }
.pagination-btn:hover:not(:disabled) { background: #f8fafc; border-color: #cbd5e1; color: #475569; transform: translateY(-1px); }
.pagination-btn:disabled { opacity: .5; cursor: not-allowed; }
.pagination-icon { width: 1rem; height: 1rem; stroke-width: 2; }
.pagination-numbers { display: flex; align-items: center; gap: .25rem; margin: 0 .5rem; }
.pagination-number { display: inline-flex; align-items: center; justify-content: center; width: 2.5rem; height: 2.5rem; border: 1px solid #e2e8f0; background: #fff; color: #64748b; border-radius: .7rem; font-size: .9rem; font-weight: 800; cursor: pointer; transition: all .2s ease; }
.pagination-number:hover { background: #f8fafc; border-color: #cbd5e1; color: #475569; }
.pagination-number-active { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border-color: #667eea; color: #fff; box-shadow: 0 2px 8px rgba(102,126,234,.3); }
.pagination-number:disabled { background: transparent; border: none; color: #94a3b8; cursor: default; }

@media (prefers-reduced-motion: reduce) {
  .btn-secondary, .skeleton-row .sk, .table-card, .pagination-btn, .pagination-number { transition: none !important; animation: none !important; }
}
</style>


