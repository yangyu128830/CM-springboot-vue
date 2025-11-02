<template>
  <div class="guides-page">
    <!-- 页头 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-main">
          <div class="header-left">
            <div class="page-title-section">
              <div class="title-icon">
                <svg class="title-icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.746 0 3.332.477 4.5 1.253v13C19.832 18.477 18.246 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
                </svg>
              </div>
              <div class="page-title">
                <h1>办事指南管理</h1>
                <p class="subtitle">管理社区办事指南，提供居民便捷服务</p>
              </div>
            </div>
            <div class="stats-section">
              <div class="stats-card">
                <div class="stats-item">
                  <div class="stats-icon stats-icon-total">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M12 22c5.523 0 10-4.477 10-10S17.523 2 12 2 2 6.477 2 12s4.477 10 10 10z"/><path d="m9 12 2 2 4-4"/></svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ guides.length }}</div>
                    <div class="stats-label">总指南数</div>
                  </div>
                </div>
                <div class="stats-divider"></div>
                <div class="stats-item">
                  <div class="stats-icon stats-icon-active">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><circle cx="12" cy="12" r="10"/><path d="m9 12 2 2 4-4"/></svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ activeGuidesCount }}</div>
                    <div class="stats-label">启用指南</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="header-actions">
            <div class="quick-stats">
              <div class="quick-stat-item token-status" :class="{ 'token-expired': !isTokenValid }">
                <span class="quick-stat-label">登录状态</span>
                <span class="quick-stat-value">{{ isTokenValid ? '正常' : '已过期' }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <button class="btn-secondary btn-refresh" @click="loadGuides" :disabled="loading">
                <svg class="icon" :class="{ rotating: loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/></svg>
                {{ loading ? '刷新中...' : '刷新数据' }}
              </button>
              <button class="btn-primary btn-create" @click="openCreateModal" :disabled="loading">
                <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
                新增指南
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
              v-model.trim="searchText"
              placeholder="搜索 指南标题、内容、分类" />
            <button v-if="searchText" class="clear-search" @click="searchText=''">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
            </button>
          </div>
        </div>
        <div class="filter-section">
          <div class="filter-group">
            <label class="filter-label">状态筛选</label>
            <select class="filter-select" v-model="statusFilter">
              <option value="">全部</option>
              <option value="active">启用</option>
              <option value="inactive">禁用</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">分类筛选</label>
            <select class="filter-select" v-model="categoryFilter">
              <option value="">全部分类</option>
              <option value="生活服务">生活服务</option>
              <option value="物业管理">物业管理</option>
              <option value="社区活动">社区活动</option>
              <option value="便民服务">便民服务</option>
              <option value="其他">其他</option>
            </select>
          </div>
        </div>
      </div>

      <!-- 指南列表 -->
      <div class="table-container">
        <table class="data-table">
          <thead>
            <tr>
              <th>标题</th>
              <th>分类</th>
              <th>状态</th>
              <th>创建时间</th>
              <th>更新时间</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="guide in filteredGuides" :key="guide.id">
              <td>
                <div class="guide-title">{{ guide.title }}</div>
                <div class="guide-summary">{{ guide.summary || '暂无摘要' }}</div>
              </td>
              <td>{{ guide.category }}</td>
              <td>
                <span class="status-badge" :class="guide.status === 'active' ? 'active' : 'inactive'">
                  {{ guide.status === 'active' ? '启用' : '禁用' }}
                </span>
              </td>
              <td>{{ formatDate(guide.createTime) }}</td>
              <td>{{ formatDate(guide.updateTime) }}</td>
              <td>
                <div class="action-buttons">
                  <button class="btn-action btn-edit" @click="openEditModal(guide)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="m18.5 2.5 3 3L12 15l-4 1 1-4 9.5-9.5z"/></svg>
                    编辑
                  </button>
                  <button class="btn-action btn-toggle" @click="toggleGuideStatus(guide)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <circle cx="12" cy="12" r="10"/>
                      <path d="m9 12 2 2 4-4"/>
                    </svg>
                    {{ guide.status === 'active' ? '禁用' : '启用' }}
                  </button>
                  <button class="btn-action btn-delete" @click="deleteGuide(guide)">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M3 6h18"/><path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/><line x1="10" y1="11" x2="10" y2="17"/><line x1="14" y1="11" x2="14" y2="17"/></svg>
                    删除
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>

        <div v-if="filteredGuides.length === 0" class="empty-state">
          <div class="empty-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.746 0 3.332.477 4.5 1.253v13C19.832 18.477 18.246 18 16.5 18c-1.746 0-3.332.477-4.5 1.253"/>
            </svg>
          </div>
          <h3>暂无办事指南</h3>
          <p>点击"新增指南"按钮开始创建第一个办事指南</p>
        </div>
      </div>
    </div>

    <!-- 新增/编辑模态框 -->
    <div v-if="showModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ isEditing ? '编辑办事指南' : '新增办事指南' }}</h3>
          <button class="modal-close" @click="closeModal">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveGuide">
            <div class="form-group">
              <label class="form-label">指南标题 *</label>
              <input
                type="text"
                class="form-input"
                v-model="guideForm.title"
                placeholder="请输入办事指南标题"
                required />
            </div>
            <div class="form-group">
              <label class="form-label">分类 *</label>
              <select class="form-select" v-model="guideForm.category" required>
                <option value="">请选择分类</option>
                <option value="生活服务">生活服务</option>
                <option value="物业管理">物业管理</option>
                <option value="社区活动">社区活动</option>
                <option value="便民服务">便民服务</option>
                <option value="其他">其他</option>
              </select>
            </div>
            <div class="form-group">
              <label class="form-label">摘要</label>
              <input
                type="text"
                class="form-input"
                v-model="guideForm.summary"
                placeholder="简要描述指南内容（可选）" />
            </div>
            <div class="form-group">
              <label class="form-label">详细内容 *</label>
              <textarea
                class="form-textarea"
                v-model="guideForm.content"
                placeholder="请输入详细的办事指南内容"
                rows="8"
                required></textarea>
            </div>
            <div class="form-group">
              <label class="form-label">状态</label>
              <div class="radio-group">
                <label class="radio-label">
                  <input type="radio" v-model="guideForm.status" value="active" />
                  <span class="radio-text">启用</span>
                </label>
                <label class="radio-label">
                  <input type="radio" v-model="guideForm.status" value="inactive" />
                  <span class="radio-text">禁用</span>
                </label>
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="closeModal">取消</button>
              <button type="submit" class="btn-primary" :disabled="saving">
                {{ saving ? '保存中...' : '保存' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { isLoggedIn } from '@/utils/auth'
import http from '@/utils/http'

export default {
  name: 'Guides',
  data() {
    return {
      loading: false,
      saving: false,
      searchText: '',
      statusFilter: '',
      categoryFilter: '',
      guides: [],
      showModal: false,
      isEditing: false,
      guideForm: {
        id: null,
        title: '',
        category: '',
        summary: '',
        content: '',
        status: 'active'
      }
    }
  },
  computed: {
    isTokenValid() {
      return isLoggedIn()
    },
    activeGuidesCount() {
      return this.guides.filter(guide => guide.status === 'active').length
    },
    filteredGuides() {
      return this.guides.filter(guide => {
        const matchesSearch = !this.searchText ||
          guide.title.toLowerCase().includes(this.searchText.toLowerCase()) ||
          guide.content.toLowerCase().includes(this.searchText.toLowerCase()) ||
          guide.category.toLowerCase().includes(this.searchText.toLowerCase())

        const matchesStatus = !this.statusFilter || guide.status === this.statusFilter
        const matchesCategory = !this.categoryFilter || guide.category === this.categoryFilter

        return matchesSearch && matchesStatus && matchesCategory
      })
    }
  },
  mounted() {
    this.loadGuides()
  },
  methods: {
    async loadGuides() {
      this.loading = true
      try {
        // 这里应该调用后端API获取办事指南列表
        // 暂时使用模拟数据
        this.guides = [
          {
            id: 1,
            title: '物业报修流程指南',
            category: '物业管理',
            summary: '详细介绍物业报修的完整流程',
            content: '1. 登录社区管理系统\n2. 点击报修申请\n3. 填写报修信息\n4. 提交申请\n5. 等待物业处理',
            status: 'active',
            createTime: new Date('2024-01-15'),
            updateTime: new Date('2024-01-15')
          },
          {
            id: 2,
            title: '社区活动报名指南',
            category: '社区活动',
            summary: '如何报名参加社区各类活动',
            content: '社区活动报名详细指南内容...',
            status: 'active',
            createTime: new Date('2024-01-16'),
            updateTime: new Date('2024-01-16')
          }
        ]
      } catch (error) {
        console.error('加载办事指南失败:', error)
        // 可以在这里显示错误提示
      } finally {
        this.loading = false
      }
    },
    openCreateModal() {
      this.isEditing = false
      this.guideForm = {
        id: null,
        title: '',
        category: '',
        summary: '',
        content: '',
        status: 'active'
      }
      this.showModal = true
    },
    openEditModal(guide) {
      this.isEditing = true
      this.guideForm = { ...guide }
      this.showModal = true
    },
    closeModal() {
      this.showModal = false
      this.guideForm = {
        id: null,
        title: '',
        category: '',
        summary: '',
        content: '',
        status: 'active'
      }
    },
    async saveGuide() {
      this.saving = true
      try {
        if (this.isEditing) {
          // 更新指南
          const index = this.guides.findIndex(g => g.id === this.guideForm.id)
          if (index !== -1) {
            this.guides[index] = {
              ...this.guideForm,
              updateTime: new Date()
            }
          }
        } else {
          // 新增指南
          const newGuide = {
            ...this.guideForm,
            id: Date.now(), // 临时ID生成
            createTime: new Date(),
            updateTime: new Date()
          }
          this.guides.unshift(newGuide)
        }
        this.closeModal()
      } catch (error) {
        console.error('保存办事指南失败:', error)
      } finally {
        this.saving = false
      }
    },
    async toggleGuideStatus(guide) {
      try {
        const newStatus = guide.status === 'active' ? 'inactive' : 'active'
        const index = this.guides.findIndex(g => g.id === guide.id)
        if (index !== -1) {
          this.guides[index] = {
            ...guide,
            status: newStatus,
            updateTime: new Date()
          }
        }
      } catch (error) {
        console.error('切换指南状态失败:', error)
      }
    },
    async deleteGuide(guide) {
      if (!confirm('确定要删除这个办事指南吗？此操作不可恢复。')) {
        return
      }

      try {
        // 从列表中移除
        const index = this.guides.findIndex(g => g.id === guide.id)
        if (index !== -1) {
          this.guides.splice(index, 1)
        }
      } catch (error) {
        console.error('删除办事指南失败:', error)
      }
    },
    formatDate(date) {
      if (!date) return '-'
      return new Date(date).toLocaleString('zh-CN')
    }
  }
}
</script>

<style scoped>
.guides-page {
  min-height: 100vh;
  background: var(--bg);
}

/* 页头样式 */
.page-header {
  background: var(--surface);
  border-bottom: 1px solid rgba(0,0,0,.06);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.header-main {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;
}

.header-left {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 24px;
}

.page-title-section {
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.title-icon-svg {
  width: 24px;
  height: 24px;
}

.page-title h1 {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  color: var(--text);
}

.subtitle {
  margin: 4px 0 0 0;
  color: #64748b;
  font-size: 14px;
}

.stats-section {
  display: flex;
  align-items: center;
}

.stats-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: var(--surface);
  border-radius: 12px;
  border: 1px solid rgba(0,0,0,.06);
}

.stats-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stats-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stats-icon-total {
  background: #10b981;
}

.stats-icon-active {
  background: #3b82f6;
}

.stats-icon svg {
  width: 20px;
  height: 20px;
}

.stats-content {
  display: flex;
  flex-direction: column;
}

.stats-number {
  font-size: 24px;
  font-weight: 700;
  color: var(--text);
}

.stats-label {
  font-size: 12px;
  color: #64748b;
}

.stats-divider {
  width: 1px;
  height: 40px;
  background: rgba(0,0,0,.1);
}

.header-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 16px;
}

.quick-stats {
  display: flex;
  gap: 16px;
}

.quick-stat-item {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.quick-stat-label {
  font-size: 12px;
  color: #64748b;
}

.quick-stat-value {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

.token-expired .quick-stat-value {
  color: #ef4444;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.btn-secondary, .btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 8px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s ease;
  border: none;
}

.btn-secondary {
  background: var(--surface);
  border: 1px solid rgba(0,0,0,.1);
  color: var(--text);
}

.btn-secondary:hover {
  background: rgba(0,0,0,.05);
}

.btn-primary {
  background: #1677ff;
  color: white;
}

.btn-primary:hover {
  background: #0d5cd7;
}

.btn-secondary:disabled, .btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.icon {
  width: 16px;
  height: 16px;
}

.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 内容区域样式 */
.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.search-filter-card {
  background: var(--surface);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid rgba(0,0,0,.06);
}

.search-section {
  margin-bottom: 20px;
}

.search-input-wrapper {
  position: relative;
  max-width: 400px;
}

.search-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: #64748b;
}

.search-input {
  width: 100%;
  padding: 12px 40px;
  border: 1px solid rgba(0,0,0,.1);
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.15s ease;
}

.search-input:focus {
  border-color: #1677ff;
}

.clear-search {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  color: #64748b;
  transition: background-color 0.15s ease;
}

.clear-search:hover {
  background: rgba(0,0,0,.05);
}

.filter-section {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-label {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

.filter-select {
  padding: 8px 12px;
  border: 1px solid rgba(0,0,0,.1);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  min-width: 120px;
}

.filter-select:focus {
  border-color: #1677ff;
}

/* 表格样式 */
.table-container {
  background: var(--surface);
  border-radius: 12px;
  border: 1px solid rgba(0,0,0,.06);
  overflow: hidden;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table thead {
  background: rgba(0,0,0,.02);
}

.data-table th {
  padding: 16px;
  text-align: left;
  font-weight: 600;
  color: var(--text);
  border-bottom: 1px solid rgba(0,0,0,.06);
}

.data-table td {
  padding: 16px;
  border-bottom: 1px solid rgba(0,0,0,.06);
  vertical-align: top;
}

.guide-title {
  font-weight: 600;
  color: var(--text);
  margin-bottom: 4px;
}

.guide-summary {
  font-size: 12px;
  color: #64748b;
}

.status-badge {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
}

.status-badge.active {
  background: #dcfce7;
  color: #166534;
}

.status-badge.inactive {
  background: #fef2f2;
  color: #991b1b;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.btn-action {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  border: none;
  transition: all 0.15s ease;
}

.btn-edit {
  background: #f3f4f6;
  color: #374151;
}

.btn-edit:hover {
  background: #e5e7eb;
}

.btn-toggle {
  background: #dbeafe;
  color: #1e40af;
}

.btn-toggle:hover {
  background: #bfdbfe;
}

.btn-delete {
  background: #fef2f2;
  color: #dc2626;
}

.btn-delete:hover {
  background: #fecaca;
}

.btn-action svg {
  width: 12px;
  height: 12px;
}

/* 空状态样式 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  width: 64px;
  height: 64px;
  margin: 0 auto 20px;
  color: #d1d5db;
}

.empty-icon svg {
  width: 100%;
  height: 100%;
}

.empty-state h3 {
  margin: 0 0 8px 0;
  color: var(--text);
  font-size: 18px;
}

.empty-state p {
  margin: 0;
  color: #64748b;
}

/* 模态框样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0,0,0,.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: var(--surface);
  border-radius: 12px;
  width: 90%;
  max-width: 600px;
  max-height: 90vh;
  overflow: hidden;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,.1);
}

.modal-header {
  padding: 20px 24px;
  border-bottom: 1px solid rgba(0,0,0,.06);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: var(--text);
}

.modal-close {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  color: #64748b;
  transition: background-color 0.15s ease;
}

.modal-close:hover {
  background: rgba(0,0,0,.05);
}

.modal-body {
  padding: 24px;
  max-height: 70vh;
  overflow-y: auto;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: var(--text);
  font-size: 14px;
}

.form-input, .form-select, .form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid rgba(0,0,0,.1);
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.15s ease;
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  border-color: #1677ff;
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
}

.radio-group {
  display: flex;
  gap: 16px;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.radio-text {
  font-size: 14px;
  color: var(--text);
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 20px;
  border-top: 1px solid rgba(0,0,0,.06);
}

@media (max-width: 768px) {
  .header-main {
    flex-direction: column;
    align-items: stretch;
  }

  .stats-card {
    justify-content: center;
  }

  .header-actions {
    align-items: stretch;
  }

  .action-buttons {
    flex-direction: column;
  }

  .filter-section {
    flex-direction: column;
  }

  .data-table {
    font-size: 12px;
  }

  .data-table th,
  .data-table td {
    padding: 8px;
  }

  .action-buttons {
    flex-direction: column;
  }
}
</style>
