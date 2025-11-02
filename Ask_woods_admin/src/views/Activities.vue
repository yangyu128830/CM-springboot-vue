<template>
  <div class="activities">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-main">
          <div class="header-left">
            <div class="page-title-section">
              <div class="title-icon">
                <svg class="title-icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
                  <line x1="16" y1="2" x2="16" y2="6"></line>
                  <line x1="8" y1="2" x2="8" y2="6"></line>
                  <line x1="3" y1="10" x2="21" y2="10"></line>
                  <path d="M8 14l2 2 4-4"></path>
                </svg>
              </div>
              <div class="page-title">
                <h1>活动管理</h1>
                <p class="subtitle">管理和维护所有活动信息，轻松掌控每一个精彩时刻</p>
              </div>
            </div>
            
            <div class="stats-section">
              <div class="stats-card">
                <div class="stats-item">
                  <div class="stats-icon stats-icon-total">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                      <circle cx="9" cy="7" r="4"></circle>
                      <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                      <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
                    </svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ filteredItems.length }}</div>
                    <div class="stats-label">总活动数</div>
                  </div>
                </div>
                
                <div class="stats-divider"></div>
                
                <div class="stats-item">
                  <div class="stats-icon stats-icon-active">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <circle cx="12" cy="12" r="10"></circle>
                      <polyline points="12,6 12,12 16,14"></polyline>
                    </svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ activeActivitiesCount }}</div>
                    <div class="stats-label">进行中</div>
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
              <button class="btn-secondary btn-debug" @click="testApiConnection" title="测试API连接">
                <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <circle cx="12" cy="12" r="3"></circle>
                  <path d="M12 1v6m0 6v6m11-7h-6m-6 0H1"></path>
                </svg>
                调试
              </button>
              <button class="btn-secondary btn-refresh" @click="load" :disabled="loading">
                <svg class="icon" :class="{ 'rotating': loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/>
                </svg>
                {{ loading ? '刷新中...' : '刷新数据' }}
              </button>
              <button class="btn-primary btn-create" @click="openCreate">
                <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <line x1="12" y1="5" x2="12" y2="19"></line>
                  <line x1="5" y1="12" x2="19" y2="12"></line>
                </svg>
                新建活动
              </button>
            </div>
          </div>
        </div>
        

      </div>
    </div>

    <!-- 搜索和筛选 -->
    <div class="content-container">
      <div class="search-filter-card">
        <div class="search-section">
          <div class="search-input-wrapper">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <circle cx="11" cy="11" r="8"></circle>
              <path d="m21 21-4.35-4.35"></path>
            </svg>
            <input 
              v-model="searchQuery" 
              class="search-input" 
              placeholder="搜索活动标题、描述或地点..."
              @input="handleSearch"
            />
            <button v-if="searchQuery" class="clear-search" @click="clearSearch">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
        </div>
        <div class="filter-section">
          <div class="filter-group">
            <label class="filter-label">状态筛选</label>
            <select v-model="statusFilter" class="filter-select" @change="applyFilters">
              <option value="">全部状态</option>
              <option value="1">进行中</option>
              <option value="0">已取消</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">时间筛选</label>
            <select v-model="timeFilter" class="filter-select" @change="applyFilters">
              <option value="">全部时间</option>
              <option value="upcoming">即将开始</option>
              <option value="ongoing">正在进行</option>
              <option value="past">已结束</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">参与度筛选</label>
            <select v-model="participationFilter" class="filter-select" @change="applyFilters">
              <option value="">全部</option>
              <option value="low">参与度低 (&lt;30%)</option>
              <option value="medium">参与度中 (30%-80%)</option>
              <option value="high">参与度高 (&gt;80%)</option>
            </select>
          </div>
        </div>
      </div>
      
      <!-- 骨架屏加载 -->
      <div v-if="loading" class="skeleton-container">
        <div class="skeleton-table-card">
          <div class="skeleton-table-header">
            <div class="skeleton-header-item" v-for="n in 8" :key="n"></div>
          </div>
          <div class="skeleton-table-body">
            <div class="skeleton-row" v-for="n in 5" :key="n">
              <div class="skeleton-cell skeleton-id"></div>
              <div class="skeleton-cell skeleton-photo">
                <div class="skeleton-photo-placeholder"></div>
              </div>
              <div class="skeleton-cell skeleton-title">
                <div class="skeleton-title-main"></div>
                <div class="skeleton-title-sub"></div>
              </div>
              <div class="skeleton-cell skeleton-location"></div>
              <div class="skeleton-cell skeleton-time">
                <div class="skeleton-time-item"></div>
                <div class="skeleton-time-item"></div>
              </div>
              <div class="skeleton-cell skeleton-progress">
                <div class="skeleton-circle"></div>
              </div>
              <div class="skeleton-cell skeleton-status"></div>
              <div class="skeleton-cell skeleton-actions">
                <div class="skeleton-action-btn"></div>
                <div class="skeleton-action-btn"></div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 活动列表 -->
      <div class="table-card" v-else-if="filteredItems.length">
        <div class="table-wrapper">
          <table class="modern-table">
            <thead>
              <tr>
                <th class="th-id" style="width: 80px;">ID</th>
                <th class="th-photo" style="width: 120px;">
                  <svg class="th-photo-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                    <circle cx="9" cy="9" r="2"></circle>
                    <path d="m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21"></path>
                  </svg>
                  图片
                </th>
                <th class="th-title" style="min-width: 200px;">活动信息</th>
                <th class="th-location" style="width: 150px;">地点</th>
                <th class="th-time" style="min-width: 200px;">时间安排</th>
                <th class="th-participants" style="width: 140px;">参与情况</th>
                <th class="th-status" style="width: 100px;">状态</th>
                <th class="th-actions" style="width: 140px;">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="it in paginatedItems" :key="it.activityId" class="table-row">
                <td class="td-id">
                  <span class="id-badge">#{{ it.activityId }}</span>
                </td>
                <td class="td-photo">
                  <div v-if="it.coverUrl" class="photo-cell" @click="viewPhoto(it.coverUrl, it.title)">
                    <img
                      :src="it.coverUrl"
                      :alt="it.title"
                      class="photo-thumbnail"
                      @error="handleImageError"
                      :data-fallback-src="getFallbackImage()"
                    />
                    <div class="photo-overlay">
                      <svg class="photo-view-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                        <path d="M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z"></path>
                        <path d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
                      </svg>
                    </div>
                  </div>
                  <div v-else class="no-photo">
                    <svg class="no-photo-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                      <circle cx="9" cy="9" r="2"></circle>
                      <path d="m21 15-3.086-3.086a2 2 0 0 0-2.828 0L6 21"></path>
                    </svg>
                  </div>
                </td>
                <td class="td-title">
                  <div class="activity-info">
                    <h3 class="activity-title">{{ it.title }}</h3>
                    <p class="activity-desc" v-if="it.description">{{ it.description }}</p>
                  </div>
                </td>
                <td class="td-location">
                  <div class="location-info">
                    <svg class="location-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                      <circle cx="12" cy="10" r="3"></circle>
                    </svg>
                    <span>{{ it.location || '未设置' }}</span>
                  </div>
                </td>
                <td class="td-time">
                  <div class="time-info">
                    <div class="time-item">
                      <span class="time-label">开始</span>
                      <span class="time-value">{{ formatDateTime(it.startTime) }}</span>
                    </div>
                    <div class="time-item">
                      <span class="time-label">结束</span>
                      <span class="time-value">{{ formatDateTime(it.endTime) }}</span>
                    </div>
                  </div>
                </td>
                <td class="td-participants">
                  <div class="participants-info">
                    <div class="progress-circle">
                      <svg class="progress-ring" width="40" height="40">
                        <circle
                          class="progress-ring-circle"
                          stroke="#e5e7eb"
                          stroke-width="3"
                          fill="transparent"
                          r="16"
                          cx="20"
                          cy="20"
                        />
                        <circle
                          class="progress-ring-circle progress-ring-fill"
                          :stroke="getProgressColor(it.currentParticipants, it.maxParticipants)"
                          stroke-width="3"
                          fill="transparent"
                          r="16"
                          cx="20"
                          cy="20"
                          :stroke-dasharray="getProgressDasharray(it.currentParticipants, it.maxParticipants)"
                          stroke-dashoffset="0"
                        />
                      </svg>
                      <div class="progress-text">
                        <span class="current">{{ it.currentParticipants || 0 }}</span>
                        <span class="divider">/</span>
                        <span class="max">{{ it.maxParticipants || 0 }}</span>
                      </div>
                    </div>
                  </div>
                </td>
                <td class="td-status">
                  <span :class="['status-badge', it.status === 1 ? 'status-active' : 'status-inactive']">
                    <span class="status-dot"></span>
                    {{ it.status === 1 ? '进行中' : '已取消' }}
                  </span>
                </td>
                <td class="td-actions">
                  <div class="action-buttons">
                    <button class="action-btn edit-btn" @click="edit(it)" title="编辑">
                      <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                        <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                        <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                      </svg>
                    </button>
                    <button class="action-btn delete-btn" @click="remove(it)" title="删除">
                      <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                        <polyline points="3,6 5,6 21,6"></polyline>
                        <path d="M19,6v14a2,2,0,0,1-2,2H7a2,2,0,0,1-2-2V6m3,0V4a2,2,0,0,1,2-2h4a2,2,0,0,1,2,2V6"></path>
                        <line x1="10" y1="11" x2="10" y2="17"></line>
                        <line x1="14" y1="11" x2="14" y2="17"></line>
                      </svg>
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <!-- 分页组件 -->
        <div v-if="showPagination" class="pagination-wrapper">
          <div class="pagination-info">
            <span class="pagination-text">
              显示第 {{ (pagination.currentPage - 1) * pagination.pageSize + 1 }} - 
              {{ Math.min(pagination.currentPage * pagination.pageSize, filteredItems.length) }} 条，
              共 {{ filteredItems.length }} 条记录
            </span>
          </div>
          <div class="pagination-controls">
            <button 
              class="pagination-btn pagination-btn-prev" 
              :disabled="pagination.currentPage === 1"
              @click="goToPage(pagination.currentPage - 1)"
            >
              <svg class="pagination-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <polyline points="15,18 9,12 15,6"></polyline>
              </svg>
              上一页
            </button>
            
            <div class="pagination-numbers">
              <button 
                v-for="(page, index) in visiblePages" 
                :key="index"
                :class="['pagination-number', { 'pagination-number-active': page === pagination.currentPage }]"
                :disabled="page === '...'"
                @click="page !== '...' ? goToPage(page) : null"
              >
                {{ page }}
              </button>
            </div>
            
            <button 
              class="pagination-btn pagination-btn-next" 
              :disabled="pagination.currentPage === totalPages"
              @click="goToPage(pagination.currentPage + 1)"
            >
              下一页
              <svg class="pagination-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <polyline points="9,18 15,12 9,6"></polyline>
              </svg>
            </button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <div class="empty-illustration">
          <svg class="empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
            <line x1="16" y1="2" x2="16" y2="6"></line>
            <line x1="8" y1="2" x2="8" y2="6"></line>
            <line x1="3" y1="10" x2="21" y2="10"></line>
          </svg>
        </div>
        <h3 class="empty-title">
          {{ loading ? '正在加载活动数据...' : (hasActiveFilters ? '没有找到匹配的活动' : '暂无活动') }}
        </h3>
        <p class="empty-description">
          {{ loading ? '请稍候，正在获取最新数据' : (hasActiveFilters ? '尝试调整搜索条件或筛选器' : '还没有创建任何活动，点击上方按钮开始创建第一个活动吧') }}
        </p>
        <button v-if="!loading && hasActiveFilters" class="btn-secondary" @click="clearAllFilters">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <path d="M3 6h18M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2m3 0v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
          </svg>
          清除筛选条件
        </button>
        <button v-if="!loading && !hasActiveFilters" class="btn-primary" @click="openCreate">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          创建第一个活动
        </button>
      </div>
    </div>

    <!-- 模态框 -->
    <div v-if="showModal" class="modal-overlay" @click="cancel">
      <div class="modal-container" @click.stop>
        <div class="modal-header">
          <h2 class="modal-title">
            <svg class="modal-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"></rect>
              <line x1="16" y1="2" x2="16" y2="6"></line>
              <line x1="8" y1="2" x2="8" y2="6"></line>
              <line x1="3" y1="10" x2="21" y2="10"></line>
            </svg>
            {{ form.activityId ? `编辑活动 #${form.activityId}` : '新建活动' }}
          </h2>
          <button class="modal-close" @click="cancel">
            <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-grid">
            <div class="form-group full-width">
              <label class="form-label">活动标题 <span class="required">*</span></label>
              <input 
                v-model.trim="form.title" 
                :class="['form-input', { 'form-input-error': formErrors.title }]"
                placeholder="请输入活动标题"
                maxlength="100"
                @blur="validateTitle"
                @input="clearError('title')"
              />
              <div v-if="formErrors.title" class="form-error">{{ formErrors.title }}</div>
            </div>
            
            <div class="form-group full-width">
              <label class="form-label">活动描述</label>
              <textarea 
                v-model.trim="form.description" 
                class="form-textarea" 
                placeholder="请输入活动描述"
                rows="3"
                maxlength="500"
              ></textarea>
            </div>
            
            <div class="form-group full-width">
              <label class="form-label">活动地点</label>
              <input 
                v-model.trim="form.location" 
                class="form-input" 
                placeholder="请输入活动地点"
                maxlength="200"
              />
            </div>
            
            <div class="form-group">
              <label class="form-label">开始时间 <span class="required">*</span></label>
              <input 
                type="datetime-local" 
                v-model="form.startTime" 
                :class="['form-input', { 'form-input-error': formErrors.startTime }]"
                @blur="validateStartTime"
                @change="clearError('startTime')"
              />
              <div v-if="formErrors.startTime" class="form-error">{{ formErrors.startTime }}</div>
            </div>
            
            <div class="form-group">
              <label class="form-label">结束时间 <span class="required">*</span></label>
              <input 
                type="datetime-local" 
                v-model="form.endTime" 
                :class="['form-input', { 'form-input-error': formErrors.endTime }]"
                @blur="validateEndTime"
                @change="clearError('endTime')"
              />
              <div v-if="formErrors.endTime" class="form-error">{{ formErrors.endTime }}</div>
            </div>
            
            <div class="form-group">
              <label class="form-label">最大参与人数 <span class="required">*</span></label>
              <input 
                type="number" 
                v-model.number="form.maxParticipants" 
                :class="['form-input', { 'form-input-error': formErrors.maxParticipants }]"
                min="1" 
                max="10000"
                placeholder="请输入最大参与人数"
                @blur="validateMaxParticipants"
                @input="clearError('maxParticipants')"
              />
              <div v-if="formErrors.maxParticipants" class="form-error">{{ formErrors.maxParticipants }}</div>
            </div>
            
            <div class="form-group">
              <label class="form-label">活动状态</label>
              <select v-model.number="form.status" class="form-select">
                <option value="1">进行中</option>
                <option value="0">已取消</option>
              </select>
            </div>
            
            <div class="form-group full-width">
              <label class="form-label">活动照片</label>
              <div class="photo-upload-container">
                <div class="photo-preview-area">
                  <div v-if="form.coverUrl" class="current-photo">
                    <img
                      :src="form.coverUrl"
                      alt="活动照片"
                      class="photo-preview"
                      @error="handleImageError"
                      :data-fallback-src="getFallbackImage()"
                    />
                    <div class="photo-overlay">
                      <button type="button" class="photo-action-btn" @click="removePhoto" title="删除照片">
                        <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                          <polyline points="3,6 5,6 21,6"></polyline>
                          <path d="M19,6v14a2,2,0,0,1-2,2H7a2,2,0,0,1-2-2V6m3,0V4a2,2,0,0,1,2-2h4a2,2,0,0,1,2,2V6"></path>
                        </svg>
                      </button>
                      <button type="button" class="photo-action-btn" @click="$refs.photoInput.click()" title="更换照片">
                        <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                          <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"></path>
                          <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"></path>
                        </svg>
                      </button>
                    </div>
                  </div>
                  <div v-else class="photo-upload-placeholder" @click="$refs.photoInput.click()">
                    <svg class="upload-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect>
                      <circle cx="8.5" cy="8.5" r="1.5"></circle>
                      <polyline points="21,15 16,10 5,21"></polyline>
                    </svg>
                    <p class="upload-text">点击上传活动照片</p>
                    <p class="upload-hint">支持 JPG、PNG 格式，建议尺寸 800x600</p>
                  </div>
                </div>
                <input 
                  ref="photoInput"
                  type="file" 
                  accept="image/*" 
                  class="photo-input-hidden"
                  @change="handlePhotoUpload"
                />
                <div v-if="photoUploading" class="upload-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
                  </div>
                  <span class="progress-text">上传中... {{ uploadProgress }}%</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <!-- 调试信息 (开发时使用) -->
          <div v-if="form.activityId" class="debug-info">
            <small style="color: #64748b;">
              正在编辑活动ID: {{ form.activityId }} | 
              将发送PUT请求到: /api/admin/activities/{{ form.activityId }}
            </small>
          </div>
          
          <div class="modal-actions">
            <button class="btn-secondary" @click="cancel">取消</button>
            <button class="btn-primary" @click="save">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <polyline points="20,6 9,17 4,12"></polyline>
              </svg>
              {{ form.activityId ? '更新活动' : '创建活动' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 通知组件 -->
    <div v-if="notification.show" class="notification-overlay">
      <div :class="['notification', `notification-${notification.type}`]">
        <div class="notification-icon">
          <svg v-if="notification.type === 'success'" class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <polyline points="20,6 9,17 4,12"></polyline>
          </svg>
          <svg v-else-if="notification.type === 'error'" class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="15" y1="9" x2="9" y2="15"></line>
            <line x1="9" y1="9" x2="15" y2="15"></line>
          </svg>
          <svg v-else-if="notification.type === 'warning'" class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
            <line x1="12" y1="9" x2="12" y2="13"></line>
            <line x1="12" y1="17" x2="12.01" y2="17"></line>
          </svg>
          <svg v-else class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="12" y1="16" x2="12" y2="12"></line>
            <line x1="12" y1="8" x2="12.01" y2="8"></line>
          </svg>
        </div>
        <div class="notification-content">
          <h4 class="notification-title">{{ notification.title }}</h4>
          <p class="notification-message">{{ notification.message }}</p>
        </div>
        <button class="notification-close" @click="hideNotification">
          <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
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
          <img
            :src="photoViewer.url"
            :alt="photoViewer.title"
            class="photo-viewer-image"
            @error="handleImageError"
            :data-fallback-src="getFallbackImage()"
          />
        </div>
      </div>
    </div>

    <!-- 确认对话框 -->
    <div v-if="confirmDialog.show" class="modal-overlay" @click="cancelConfirm">
      <div class="confirm-dialog" @click.stop>
        <div class="confirm-header">
          <div class="confirm-icon-wrapper">
            <svg v-if="confirmDialog.type === 'danger'" class="confirm-icon confirm-icon-danger" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path>
              <line x1="12" y1="9" x2="12" y2="13"></line>
              <line x1="12" y1="17" x2="12.01" y2="17"></line>
            </svg>
            <svg v-else-if="confirmDialog.type === 'warning'" class="confirm-icon confirm-icon-warning" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <circle cx="12" cy="12" r="10"></circle>
              <line x1="12" y1="8" x2="12" y2="12"></line>
              <line x1="12" y1="16" x2="12.01" y2="16"></line>
            </svg>
            <svg v-else class="confirm-icon confirm-icon-info" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <circle cx="12" cy="12" r="10"></circle>
              <line x1="12" y1="16" x2="12" y2="12"></line>
              <line x1="12" y1="8" x2="12.01" y2="8"></line>
            </svg>
          </div>
          <h3 class="confirm-title">{{ confirmDialog.title }}</h3>
        </div>
        <div class="confirm-body">
          <p class="confirm-message">{{ confirmDialog.message }}</p>
        </div>
        <div class="confirm-footer">
          <button class="btn-secondary" @click="cancelConfirm">{{ confirmDialog.cancelText }}</button>
          <button :class="['btn-primary', confirmDialog.type === 'danger' ? 'btn-danger' : '']" @click="handleConfirm">
            {{ confirmDialog.confirmText }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '@/utils/http'

export default {
  name: 'Activities',
  data() {
    return { 
      items: [], 
      filteredItems: [],
      showModal: false, 
      loading: false,
      searchQuery: '',
      statusFilter: '',
      timeFilter: '',
      participationFilter: '',
      searchTimeout: null,
      notification: {
        show: false,
        type: 'success', // success, error, warning, info
        title: '',
        message: ''
      },
      formErrors: {
        title: '',
        startTime: '',
        endTime: '',
        maxParticipants: ''
      },
      confirmDialog: {
        show: false,
        title: '',
        message: '',
        confirmText: '确认',
        cancelText: '取消',
        type: 'danger', // danger, warning, info
        onConfirm: null
      },
      pagination: {
        currentPage: 1,
        pageSize: 7,
        total: 0
      },
      isTokenValid: true,
      form: { 
        activityId: null, 
        title: '', 
        description: '', 
        location: '', 
        startTime: '', 
        endTime: '', 
        maxParticipants: 10, 
        status: 1,
        coverUrl: ''
      },
      photoUploading: false,
      uploadProgress: 0,
      photoViewer: {
        show: false,
        url: '',
        title: ''
      }
    }
  },
  computed: {
    hasActiveFilters() {
      return this.searchQuery || this.statusFilter || this.timeFilter || this.participationFilter
    },
    // 分页相关计算属性
    paginatedItems() {
      const start = (this.pagination.currentPage - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      return this.filteredItems.slice(start, end)
    },
    totalPages() {
      return Math.ceil(this.filteredItems.length / this.pagination.pageSize)
    },
    showPagination() {
      return this.filteredItems.length > this.pagination.pageSize
    },
    // 统计数据
    activeActivitiesCount() {
      return this.items.filter(item => item.status === 1).length
    },
    todayNewCount() {
      const today = new Date()
      today.setHours(0, 0, 0, 0)
      return this.items.filter(item => {
        // 根据后端实体类，应该使用 createdAt 字段
        // 如果 createdAt 不存在，则使用 startTime 作为备选
        let timeToCheck
        if (item.createdAt) {
          timeToCheck = new Date(item.createdAt)
        } else if (item.createTime) {
          // 兼容旧版本，如果 createdAt 不存在但有 createTime
          timeToCheck = new Date(item.createTime)
        } else if (item.startTime) {
          // 最后备选：使用 startTime（活动开始时间）
          // 注意：这种情况下统计可能不准确
          timeToCheck = new Date(item.startTime)
        } else {
          return false // 如果所有时间字段都没有，跳过
        }

        timeToCheck.setHours(0, 0, 0, 0)
        return timeToCheck.getTime() === today.getTime()
      }).length
    },
    hasTodayData() {
      return this.todayNewCount > 0
    },
    // 可见的页码数组
    visiblePages() {
      const total = this.totalPages
      const current = this.pagination.currentPage
      const delta = 2 // 当前页前后显示的页数
      
      if (total <= 7) {
        // 如果总页数小于等于7，显示所有页码
        return Array.from({ length: total }, (_, i) => i + 1)
      }
      
      let start = Math.max(1, current - delta)
      let end = Math.min(total, current + delta)
      
      // 确保显示足够的页码
      if (end - start < 4) {
        if (start === 1) {
          end = Math.min(total, start + 4)
        } else if (end === total) {
          start = Math.max(1, end - 4)
        }
      }
      
      const pages = []
      
      // 添加第一页
      if (start > 1) {
        pages.push(1)
        if (start > 2) {
          pages.push('...')
        }
      }
      
      // 添加中间页码
      for (let i = start; i <= end; i++) {
        pages.push(i)
      }
      
      // 添加最后一页
      if (end < total) {
        if (end < total - 1) {
          pages.push('...')
        }
        pages.push(total)
      }
      
      return pages
    }
  },
  async mounted() {
    // 检查token是否有效
    if (!this.checkTokenValidity()) {
      return
    }
    await this.load()

    // 添加键盘事件监听
    document.addEventListener('keydown', this.handleKeydown)
  },
  beforeDestroy() {
    // 清理定时器
    if (this.searchTimeout) {
      clearTimeout(this.searchTimeout)
      this.searchTimeout = null
    }
    // 移除键盘事件监听
    document.removeEventListener('keydown', this.handleKeydown)
  },
  methods: {
    async load() {
      this.loading = true
      try {
        console.log('=== 开始加载活动数据 ===')
        console.log('请求URL: /api/admin/activities')
        console.log('请求时间:', new Date().toLocaleString())
        
        const res = await http.get('/api/admin/activities', {
          params: { _t: Date.now() } // 添加时间戳防止缓存
        })
        
        console.log('=== API响应详情 ===')
        console.log('响应状态:', res?.status)
        console.log('响应头:', res?.headers)
        console.log('完整响应:', res)
        console.log('响应数据结构:', res?.data)
        
        const list = res?.data?.data || []
        console.log('=== 数据解析 ===')
        console.log('解析后的活动列表:', list)
        console.log('活动数量:', list.length)
        
        if (list.length > 0) {
          console.log('第一个活动示例:', list[0])
          console.log('活动ID字段:', list.map(item => ({ id: item.activityId, title: item.title })))
        }
        
        // 更新数据并重新应用筛选
        const oldItems = [...this.items]
        this.items = list

        // 清理无效的图片URL
        this.cleanInvalidImageUrls()

        this.applyFilters()
        
        console.log('=== 数据更新对比 ===')
        console.log('更新前数据:', oldItems)
        console.log('更新后数据:', this.items)
        console.log('筛选后显示:', this.filteredItems.length, '条记录')
        
        // 调试今日新增计算
        console.log('=== 今日新增调试信息 ===')
        const today = new Date()
        today.setHours(0, 0, 0, 0)
        console.log('今日日期:', today.toISOString())
        
        this.items.forEach((item, index) => {
          console.log(`活动${index + 1}:`, {
            id: item.activityId,
            title: item.title,
            createdAt: item.createdAt,
            createTime: item.createTime,
            startTime: item.startTime,
            hasCreatedAt: !!item.createdAt,
            hasCreateTime: !!item.createTime,
            hasStartTime: !!item.startTime
          })
        })
        
        console.log('今日新增计算结果:', this.todayNewCount)
        console.log('========================')
      } catch (error) {
        console.error('加载失败详情:', {
          error: error,
          response: error.response,
          data: error.response?.data,
          status: error.response?.status
        })
        
        let errorMessage = '无法获取活动数据，请重试'
        if (error.response) {
          const status = error.response.status
          const errorData = error.response.data
          
          if (status === 401) {
            // Token过期或无效
            const errorMsg = errorData?.message || error.message || ''
            if (errorMsg.includes('expired') || errorMsg.includes('Token has expired')) {
              errorMessage = 'Token已过期，正在跳转到登录页...'
              // 自动跳转到登录页
              setTimeout(() => {
                window.location.href = '/login'
              }, 1500)
            } else {
              errorMessage = '登录已过期，请重新登录'
            }
          } else if (status === 403) {
            errorMessage = '没有权限访问活动数据'
          } else if (status === 500) {
            errorMessage = '服务器内部错误，请稍后重试'
          }
        } else if (error.request) {
          errorMessage = '网络连接失败，请检查网络连接'
        }
        
        this.showNotification('error', '加载失败', errorMessage)
      } finally {
        this.loading = false
      }
    },
    openCreate() { 
      this.form = { 
        activityId: null, 
        title: '', 
        description: '', 
        location: '', 
        startTime: '', 
        endTime: '', 
        maxParticipants: 10, 
        status: 1,
        coverUrl: ''
      }
      this.clearAllErrors()
      this.photoUploading = false
      this.uploadProgress = 0
      this.showModal = true 
    },
    edit(it) { 
      console.log('=== 开始编辑活动 ===')
      console.log('原始活动数据:', it)
      
      this.form = { 
        activityId: it.activityId, 
        title: it.title, 
        description: it.description, 
        location: it.location, 
        startTime: this.formatDateTimeForInput(it.startTime), 
        endTime: this.formatDateTimeForInput(it.endTime), 
        maxParticipants: it.maxParticipants, 
        status: it.status,
        coverUrl: it.coverUrl || ''
      }
      
      console.log('表单数据已设置:', this.form)
      console.log('活动ID:', this.form.activityId)
      console.log('===================')
      
      this.clearAllErrors()
      this.photoUploading = false
      this.uploadProgress = 0
      this.showModal = true 
    },
    async save() {
      // 清除之前的错误
      this.clearAllErrors()
      
      // 表单验证
      let hasErrors = false
      
      if (!this.validateTitle()) hasErrors = true
      if (!this.validateStartTime()) hasErrors = true
      if (!this.validateEndTime()) hasErrors = true
      if (!this.validateMaxParticipants()) hasErrors = true
      
      if (hasErrors) {
        this.showNotification('warning', '表单验证失败', '请检查并修正表单中的错误信息')
        return
      }

      // 准备提交的数据
      const submitData = {
        title: this.form.title.trim(),
        description: this.form.description?.trim() || '',
        location: this.form.location?.trim() || '',
        startTime: this.form.startTime,
        endTime: this.form.endTime,
        maxParticipants: parseInt(this.form.maxParticipants),
        status: parseInt(this.form.status),
        coverUrl: this.form.coverUrl || null
      }

      try {
        let response
        if (this.form.activityId) {
          // 编辑模式 - 更新现有活动
          console.log('=== 发送更新请求 ===')
          console.log('活动ID:', this.form.activityId)
          console.log('请求URL:', `/api/admin/activities/${this.form.activityId}`)
          console.log('请求方法: PUT')
          console.log('请求数据:', submitData)
          console.log('请求头:', {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${localStorage.getItem('token') || sessionStorage.getItem('token')}`
          })
          
          response = await http.put(`/api/admin/activities/${this.form.activityId}`, submitData)
          
          console.log('=== 服务器响应 ===')
          console.log('响应状态:', response.status)
          console.log('响应数据:', response.data)
          console.log('==================')
          
          this.showNotification('success', '更新成功', '活动信息已成功更新到数据库')
        } else {
          // 创建模式 - 新建活动
          console.log('=== 发送创建请求 ===')
          console.log('请求URL: /api/admin/activities')
          console.log('请求方法: POST')
          console.log('请求数据:', submitData)
          const token = localStorage.getItem('token') || sessionStorage.getItem('token')
          console.log('请求头信息:', {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          })
          console.log('Token存在:', !!token)
          console.log('Token长度:', token?.length || 0)
          
          // 解析JWT token检查权限信息
          if (token) {
            try {
              const payload = JSON.parse(atob(token.split('.')[1]))
              console.log('Token payload:', payload)
              console.log('用户ID:', payload.userId)
              console.log('用户名:', payload.username)
              console.log('是否超级管理员:', payload.isSuperAdmin)
            } catch (e) {
              console.log('Token解析失败:', e)
            }
          }
          
          response = await http.post('/api/admin/activities', submitData)
          
          console.log('=== 服务器响应 ===')
          console.log('响应状态:', response.status)
          console.log('响应头:', response.headers)
          console.log('响应数据:', response.data)
          console.log('响应数据类型:', typeof response.data)
          console.log('响应数据结构:', JSON.stringify(response.data, null, 2))
          
          // 检查响应是否包含新创建的活动ID
          console.log('🔍 分析响应格式...')
          console.log('response.data类型:', typeof response.data)
          console.log('response.data是否为对象:', typeof response.data === 'object')
          console.log('response.data键:', response.data ? Object.keys(response.data) : 'null/undefined')
          
          // 处理后端Result.success()的响应格式
          if (response.data && response.data.code === 0) {
            console.log('✅ 创建成功，后端返回code=0')
            this.showNotification('success', '创建成功', response.data.message || '新活动已成功保存到数据库')
          } else if (response.data && response.data.data && response.data.data.activityId) {
            console.log('✅ 新活动ID:', response.data.data.activityId)
            this.showNotification('success', '创建成功', `新活动已成功保存，ID: ${response.data.data.activityId}`)
          } else if (response.data && response.data.success) {
            console.log('✅ 创建成功，但响应中没有活动ID')
            this.showNotification('success', '创建成功', '新活动已成功保存到数据库')
          } else if (response.data && response.data.code === 200) {
            console.log('✅ 创建成功，响应码200')
            this.showNotification('success', '创建成功', '新活动已成功保存到数据库')
          } else if (response.data && response.data.message) {
            console.log('✅ 创建成功，有消息:', response.data.message)
            this.showNotification('success', '创建成功', response.data.message)
          } else if (response.status === 200 || response.status === 201) {
            console.log('✅ 创建成功，HTTP状态码:', response.status)
            this.showNotification('success', '创建成功', '新活动已成功保存到数据库')
          } else {
            console.log('⚠️ 响应格式异常，可能创建失败')
            console.log('完整响应数据:', response.data)
            this.showNotification('warning', '创建状态不明', '请检查活动是否真正创建成功')
          }
          console.log('==================')
        }
        
        console.log('=== 重新加载数据 ===')
        // 关闭模态框并重新加载数据
        this.showModal = false
        
        // 添加延迟确保后端数据已经写入
        console.log('等待500ms后重新加载数据...')
        setTimeout(async () => {
          await this.load()
        }, 500)
        
      } catch (error) {
        console.error('保存失败详情:', {
          error: error,
          response: error.response,
          data: error.response?.data,
          status: error.response?.status,
          submitData: submitData
        })
        
        // 根据错误类型显示不同的错误信息
        let errorMessage = '操作失败，请重试'
        if (error.response) {
          const status = error.response.status
          const errorData = error.response.data
          
          if (status === 400) {
            errorMessage = errorData?.message || '请求数据格式错误，请检查输入信息'
          } else if (status === 401) {
            // Token过期或无效
            const errorMsg = errorData?.message || error.message || ''
            if (errorMsg.includes('expired') || errorMsg.includes('Token has expired')) {
              errorMessage = 'Token已过期，请重新登录'
              // 自动跳转到登录页
              setTimeout(() => {
                window.location.href = '/login'
              }, 2000)
            } else {
              errorMessage = '登录已过期，请重新登录'
            }
          } else if (status === 403) {
            errorMessage = '没有权限执行此操作'
          } else if (status === 404) {
            errorMessage = '活动不存在或已被删除'
          } else if (status === 500) {
            errorMessage = '服务器内部错误，请稍后重试'
          } else {
            errorMessage = errorData?.message || `服务器错误 (${status})`
          }
        } else if (error.request) {
          errorMessage = '网络连接失败，请检查网络后重试'
        }
        
        this.showNotification('error', '保存失败', errorMessage)
      }
    },
    remove(it) {
      this.showConfirm(
        '删除活动',
        `确定要删除活动"${it.title}"吗？此操作不可撤销。`,
        '删除',
        '取消',
        'danger',
        async () => {
          try {
            console.log('=== 开始删除活动 ===')
            console.log('活动ID:', it.activityId)
            console.log('活动标题:', it.title)
            console.log('请求URL:', `/api/admin/activities/${it.activityId}`)
            
            const response = await http.delete(`/api/admin/activities/${it.activityId}`)
            
            console.log('=== 删除响应 ===')
            console.log('响应状态:', response.status)
            console.log('响应数据:', response.data)
            console.log('==================')
            
            this.showNotification('success', '删除成功', '活动已成功删除')
            await this.load()
          } catch (error) {
            console.error('删除失败详情:', {
              error: error,
              response: error.response,
              data: error.response?.data,
              status: error.response?.status
            })
            
            // 根据错误类型显示不同的错误信息
            let errorMessage = '无法删除活动，请重试'
            if (error.response) {
              const status = error.response.status
              const errorData = error.response.data
              
              if (status === 401) {
                errorMessage = '登录已过期，请重新登录'
              } else if (status === 403) {
                errorMessage = '没有权限删除活动'
              } else if (status === 404) {
                errorMessage = '活动不存在或已被删除'
              } else if (status === 500) {
                errorMessage = '服务器内部错误，请稍后重试'
              } else {
                errorMessage = errorData?.message || `删除失败 (${status})`
              }
            } else if (error.request) {
              errorMessage = '网络连接失败，请检查网络后重试'
            }
            
            this.showNotification('error', '删除失败', errorMessage)
          }
        }
      )
    },
    cancel() { this.showModal = false },
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      return new Date(dateTime).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    formatDateTimeForInput(dateTime) {
      if (!dateTime) return ''
      const date = new Date(dateTime)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day}T${hours}:${minutes}`
    },
    getProgressDasharray(current, max) {
      const circumference = 2 * Math.PI * 16
      const progress = max > 0 ? (current / max) : 0
      const dashLength = circumference * progress
      return `${dashLength} ${circumference}`
    },
    getProgressColor(current, max) {
      const ratio = max > 0 ? (current / max) : 0
      if (ratio >= 0.8) return '#ef4444' // 红色 - 接近满员
      if (ratio >= 0.6) return '#f59e0b' // 橙色 - 较多人参与
      if (ratio >= 0.3) return '#10b981' // 绿色 - 适中参与
      return '#6b7280' // 灰色 - 较少参与
    },
    // 搜索和筛选功能
    handleSearch() {
      // 防抖处理
      if (this.searchTimeout) {
        clearTimeout(this.searchTimeout)
      }
      this.searchTimeout = setTimeout(() => {
        this.applyFilters()
      }, 300)
    },
    clearSearch() {
      this.searchQuery = ''
      this.applyFilters()
    },
    clearAllFilters() {
      this.searchQuery = ''
      this.statusFilter = ''
      this.timeFilter = ''
      this.participationFilter = ''
      this.applyFilters()
    },
    applyFilters() {
      let filtered = [...this.items]
      
      // 搜索筛选
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase()
        filtered = filtered.filter(item => 
          item.title?.toLowerCase().includes(query) ||
          item.description?.toLowerCase().includes(query) ||
          item.location?.toLowerCase().includes(query)
        )
      }
      
      // 状态筛选
      if (this.statusFilter !== '') {
        filtered = filtered.filter(item => item.status == this.statusFilter)
      }
      
      // 时间筛选
      if (this.timeFilter) {
        const now = new Date()
        filtered = filtered.filter(item => {
          const startTime = new Date(item.startTime)
          const endTime = new Date(item.endTime)
          
          switch (this.timeFilter) {
            case 'upcoming':
              return startTime > now
            case 'ongoing':
              return startTime <= now && endTime >= now
            case 'past':
              return endTime < now
            default:
              return true
          }
        })
      }
      
      // 参与度筛选
      if (this.participationFilter) {
        filtered = filtered.filter(item => {
          const ratio = item.maxParticipants > 0 ? (item.currentParticipants || 0) / item.maxParticipants : 0
          
          switch (this.participationFilter) {
            case 'low':
              return ratio < 0.3
            case 'medium':
              return ratio >= 0.3 && ratio <= 0.8
            case 'high':
              return ratio > 0.8
            default:
              return true
          }
        })
      }
      
      this.filteredItems = filtered
      // 筛选后重置到第一页
      this.pagination.currentPage = 1
    },
    // 通知系统
    showNotification(type, title, message) {
      this.notification = {
        show: true,
        type,
        title,
        message
      }
      // 自动隐藏通知
      setTimeout(() => {
        this.hideNotification()
      }, 5000)
    },
    hideNotification() {
      this.notification.show = false
    },
    // 表单验证方法
    validateTitle() {
      if (!this.form.title.trim()) {
        this.formErrors.title = '请输入活动标题'
        return false
      }
      if (this.form.title.length > 100) {
        this.formErrors.title = '活动标题不能超过100个字符'
        return false
      }
      this.formErrors.title = ''
      return true
    },
    validateStartTime() {
      if (!this.form.startTime) {
        this.formErrors.startTime = '请选择开始时间'
        return false
      }
      const startTime = new Date(this.form.startTime)
      const now = new Date()
      if (startTime < now) {
        this.formErrors.startTime = '开始时间不能早于当前时间'
        return false
      }
      this.formErrors.startTime = ''
      return true
    },
    validateEndTime() {
      if (!this.form.endTime) {
        this.formErrors.endTime = '请选择结束时间'
        return false
      }
      if (this.form.startTime && new Date(this.form.startTime) >= new Date(this.form.endTime)) {
        this.formErrors.endTime = '结束时间必须晚于开始时间'
        return false
      }
      this.formErrors.endTime = ''
      return true
    },
    validateMaxParticipants() {
      if (!this.form.maxParticipants || this.form.maxParticipants < 1) {
        this.formErrors.maxParticipants = '最大参与人数必须大于0'
        return false
      }
      if (this.form.maxParticipants > 10000) {
        this.formErrors.maxParticipants = '最大参与人数不能超过10000'
        return false
      }
      this.formErrors.maxParticipants = ''
      return true
    },
    clearError(field) {
      this.formErrors[field] = ''
    },
    clearAllErrors() {
      this.formErrors = {
        title: '',
        startTime: '',
        endTime: '',
        maxParticipants: ''
      }
    },
    // 确认对话框方法
    showConfirm(title, message, confirmText = '确认', cancelText = '取消', type = 'danger', onConfirm = null) {
      this.confirmDialog = {
        show: true,
        title,
        message,
        confirmText,
        cancelText,
        type,
        onConfirm
      }
    },
    handleConfirm() {
      if (this.confirmDialog.onConfirm) {
        this.confirmDialog.onConfirm()
      }
      this.cancelConfirm()
    },
    cancelConfirm() {
      this.confirmDialog.show = false
    },
    // 分页方法
    goToPage(page) {
      if (page >= 1 && page <= this.totalPages && page !== this.pagination.currentPage) {
        this.pagination.currentPage = page
      }
    },
    // Token有效性检查
    checkTokenValidity() {
      try {
        const token = localStorage.getItem('token') || sessionStorage.getItem('token')
        if (!token) {
          this.isTokenValid = false
          this.showNotification('warning', '未登录', '请先登录后再访问此页面')
          setTimeout(() => {
            window.location.href = '/login'
          }, 2000)
          return false
        }
        
        // 解析JWT token检查过期时间
        const payload = JSON.parse(atob(token.split('.')[1]))
        const currentTime = Math.floor(Date.now() / 1000)
        
        if (payload.exp && payload.exp < currentTime) {
          this.isTokenValid = false
          this.showNotification('warning', 'Token已过期', '登录已过期，正在跳转到登录页...')
          // 清除过期token
          localStorage.removeItem('token')
          sessionStorage.removeItem('token')
          setTimeout(() => {
            window.location.href = '/login'
          }, 2000)
          return false
        }
        
        this.isTokenValid = true
        return true
      } catch (error) {
        console.error('Token检查失败:', error)
        this.isTokenValid = false
        this.showNotification('error', 'Token无效', '登录信息无效，请重新登录')
        setTimeout(() => {
          window.location.href = '/login'
        }, 2000)
        return false
      }
    },
    // 网络请求测试
    async testApiConnection() {
      console.log('=== 测试API连接 ===')
      try {
        // 测试基本连接
        const response = await fetch('/api/admin/activities', {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token') || sessionStorage.getItem('token')}`,
            'Content-Type': 'application/json'
          }
        })
        
        console.log('Fetch响应状态:', response.status)
        console.log('Fetch响应头:', [...response.headers.entries()])
        
        const data = await response.text()
        console.log('Fetch响应原始数据:', data)
        
        try {
          const jsonData = JSON.parse(data)
          console.log('Fetch解析后数据:', jsonData)
        } catch (e) {
          console.log('响应不是有效JSON:', e)
        }
        
      } catch (error) {
        console.error('Fetch请求失败:', error)
      }
      console.log('==================')
    },
    // 照片上传处理
    async handlePhotoUpload(event) {
      const file = event.target.files[0]
      if (!file) return

      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        this.showNotification('error', '文件格式错误', '请选择图片文件（JPG、PNG等格式）')
        return
      }

      // 验证文件大小（限制为5MB）
      if (file.size > 5 * 1024 * 1024) {
        this.showNotification('error', '文件过大', '图片文件大小不能超过5MB')
        return
      }

      try {
        this.photoUploading = true
        this.uploadProgress = 0

        // 创建FormData
        const formData = new FormData()
        formData.append('file', file)

        // 模拟上传进度
        const progressInterval = setInterval(() => {
          if (this.uploadProgress < 90) {
            this.uploadProgress += Math.random() * 20
          }
        }, 200)

        console.log('=== 开始上传照片 ===')
        console.log('文件名:', file.name)
        console.log('文件大小:', file.size)
        console.log('文件类型:', file.type)

        // 上传到后端
        const response = await http.post('/api/admin/activities/upload-photo', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          },
          onUploadProgress: (progressEvent) => {
            this.uploadProgress = Math.round((progressEvent.loaded * 100) / progressEvent.total)
          }
        })

        clearInterval(progressInterval)
        this.uploadProgress = 100

        console.log('=== 照片上传响应 ===')
        console.log('响应数据:', response.data)

        // 处理上传成功的响应
        let uploadedUrl = null
        if (response.data && response.data.data && response.data.data.url) {
          uploadedUrl = response.data.data.url
        } else if (response.data && response.data.url) {
          uploadedUrl = response.data.url
        } else {
          throw new Error('上传响应格式异常')
        }

        // 验证上传的图片URL
        if (this.validateImageUrl(uploadedUrl)) {
          this.form.coverUrl = uploadedUrl
          this.showNotification('success', '上传成功', '活动照片已成功上传')
        } else {
          console.warn('上传的图片URL无效:', uploadedUrl)
          this.showNotification('warning', '上传成功但URL无效', '图片已上传但URL格式异常，请刷新页面查看')
          // 仍然设置URL，让用户可以看到上传结果
          this.form.coverUrl = uploadedUrl
        }

      } catch (error) {
        console.error('照片上传失败:', error)
        
        let errorMessage = '照片上传失败，请重试'
        if (error.response) {
          const status = error.response.status
          const errorData = error.response.data
          
          if (status === 400) {
            errorMessage = errorData?.message || '文件格式不支持或文件损坏'
          } else if (status === 413) {
            errorMessage = '文件过大，请选择较小的图片'
          } else if (status === 500) {
            errorMessage = '服务器错误，请稍后重试'
          }
        } else if (error.request) {
          errorMessage = '网络连接失败，请检查网络后重试'
        }
        
        this.showNotification('error', '上传失败', errorMessage)
      } finally {
        this.photoUploading = false
        this.uploadProgress = 0
        // 清除文件输入
        if (this.$refs.photoInput) {
          this.$refs.photoInput.value = ''
        }
      }
    },
    // 删除照片
    removePhoto() {
      this.form.coverUrl = ''
      this.showNotification('success', '删除成功', '活动照片已删除')
    },
    // 查看图片
    viewPhoto(url, title) {
      this.photoViewer = {
        show: true,
        url: url,
        title: title
      }
    },
    // 关闭图片查看器
    closePhotoViewer() {
      this.photoViewer.show = false
    },
    // 处理键盘事件
    handleKeydown(event) {
      if (event.key === 'Escape' && this.photoViewer.show) {
        this.closePhotoViewer()
      }
    },
    // 处理图片加载错误
    handleImageError(event) {
      const img = event.target
      const fallbackSrc = img.getAttribute('data-fallback-src')

      if (fallbackSrc && img.src !== fallbackSrc) {
        console.warn('图片加载失败，使用备用图片:', img.src)
        img.src = fallbackSrc
      } else {
        console.error('图片加载失败且无备用图片:', img.src)
        // 可以在这里显示一个错误状态或隐藏图片
        img.style.display = 'none'
        img.parentElement.classList.add('image-error')
      }
    },
    // 获取备用图片
    getFallbackImage() {
      // 返回一个简单的data URL作为备用图片，避免Unicode字符问题
      const svgString = `<svg width="100" height="100" viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
        <rect width="100" height="100" fill="#f3f4f6"/>
        <path d="M30 35 L50 25 L70 35 L70 65 L30 65 Z" fill="#d1d5db" stroke="#9ca3af" stroke-width="2"/>
        <circle cx="45" cy="45" r="8" fill="#9ca3af"/>
        <path d="M35 55 L65 55" stroke="#9ca3af" stroke-width="2" stroke-linecap="round"/>
        <text x="50" y="80" text-anchor="middle" fill="#6b7280" font-family="Arial,sans-serif" font-size="10">Image Error</text>
      </svg>`

      // 使用encodeURIComponent处理Unicode字符，然后使用btoa
      try {
        return 'data:image/svg+xml;base64,' + btoa(unescape(encodeURIComponent(svgString)))
      } catch (error) {
        console.warn('备用图片生成失败，使用纯色备用图片:', error)
        // 如果还是失败，返回一个简单的纯色图片
        return 'data:image/svg+xml;base64,' + btoa('<svg width="100" height="100" viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg"><rect width="100" height="100" fill="#f3f4f6"/><text x="50" y="50" text-anchor="middle" fill="#6b7280" font-family="Arial,sans-serif" font-size="12">Error</text></svg>')
      }
    },
    // 验证和清理图片URL
    validateImageUrl(url) {
      if (!url) return false

      try {
        const urlObj = new URL(url)

        // 检查是否是有效的图片URL
        const validExtensions = ['.jpg', '.jpeg', '.png', '.gif', '.webp', '.svg', '.bmp']
        const pathname = urlObj.pathname.toLowerCase()

        // 检查文件扩展名
        const hasValidExtension = validExtensions.some(ext => pathname.includes(ext))

        // 检查是否是data URL
        const isDataUrl = url.startsWith('data:image/')

        // 检查是否是blob URL
        const isBlobUrl = url.startsWith('blob:')

        return hasValidExtension || isDataUrl || isBlobUrl
      } catch (error) {
        console.warn('无效的图片URL:', url, error)
        return false
      }
    },
    // 清理无效的图片URL
    cleanInvalidImageUrls() {
      this.items.forEach(item => {
        if (item.coverUrl && !this.validateImageUrl(item.coverUrl)) {
          console.warn('清理无效图片URL:', item.coverUrl)
          item.coverUrl = null
        }
      })
    }
  }
}
</script>

<style scoped>
/* 全局样式 */
.activities {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  color: #1a202c;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* 页面头部 */
.page-header {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98) 0%, rgba(248, 250, 252, 0.95) 100%);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(226, 232, 240, 0.8);
  padding: 2.5rem 0;
  margin-bottom: 2rem;
  box-shadow: 0 8px 32px -8px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.page-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.03) 0%, rgba(118, 75, 162, 0.02) 100%);
  pointer-events: none;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
  position: relative;
  z-index: 1;
}

.header-main {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 3rem;
}

.header-left {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 标题区域 */
.page-title-section {
  display: flex;
  align-items: flex-start;
  gap: 1.5rem;
}

.title-icon {
  flex-shrink: 0;
  width: 3.5rem;
  height: 3.5rem;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 1rem;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
  position: relative;
}

.title-icon::before {
  content: '';
  position: absolute;
  inset: -2px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 1.125rem;
  z-index: -1;
  opacity: 0.2;
  filter: blur(8px);
}

.title-icon-svg {
  width: 1.75rem;
  height: 1.75rem;
  color: white;
  stroke-width: 2;
}

.page-title h1 {
  margin: 0 0 0.5rem 0;
  font-size: 2.25rem;
  font-weight: 800;
  background: linear-gradient(135deg, #1e293b 0%, #475569 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.2;
  letter-spacing: -0.025em;
}

.page-title .subtitle {
  margin: 0;
  color: #64748b;
  font-size: 1rem;
  line-height: 1.5;
  font-weight: 500;
}

/* 统计卡片 */
.stats-section {
  width: 100%;
}

.stats-card {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(226, 232, 240, 0.8);
  border-radius: 1.25rem;
  padding: 1.5rem;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.stats-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stats-item {
  display: flex;
  align-items: center;
  gap: 1rem;
  flex: 1;
}

.stats-icon {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 0.75rem;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stats-icon svg {
  width: 1.25rem;
  height: 1.25rem;
  stroke-width: 2;
}

.stats-icon-total {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
  color: #1e40af;
}

.stats-icon-active {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #166534;
}

.stats-content {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}

.stats-number {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1e293b;
  line-height: 1;
}

.stats-label {
  font-size: 0.875rem;
  color: #64748b;
  font-weight: 500;
}

.stats-divider {
  width: 1px;
  height: 2.5rem;
  background: linear-gradient(to bottom, transparent, #e2e8f0, transparent);
  margin: 0 1rem;
}

/* 右侧操作区域 */
.header-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 1.5rem;
}

.quick-stats {
  display: flex;
  gap: 1rem;
}

/* 性能优化 */
* {
  /* 强制GPU加速 */
  transform: translateZ(0);
  backface-visibility: hidden;
  perspective: 1000px;
}

.quick-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
  padding: 0.75rem 1rem;
  background: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 0.75rem;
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

.quick-stat-label {
  font-size: 0.75rem;
  color: #64748b;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.quick-stat-value {
  font-size: 1.25rem;
  font-weight: 700;
  color: #f59e0b;
}

.token-status.token-expired .quick-stat-value {
  color: #ef4444;
}

.token-status.token-expired {
  border-color: #fecaca;
  background: rgba(254, 202, 202, 0.3);
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

.btn-refresh, .btn-create {
  position: relative;
  overflow: hidden;
}

.btn-refresh::before, .btn-create::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.btn-refresh:hover::before, .btn-create:hover::before {
  left: 100%;
}

.rotating {
  animation: rotate 1s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}



/* 按钮样式 */
.btn-primary, .btn-secondary {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 0.75rem;
  font-weight: 600;
  font-size: 0.875rem;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  border: none;
  text-decoration: none;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 14px 0 rgba(102, 126, 234, 0.39);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px 0 rgba(102, 126, 234, 0.5);
}

.btn-secondary {
  background: white;
  color: #64748b;
  border: 1px solid #e2e8f0;
  box-shadow: 0 1px 3px 0 rgba(0, 0, 0, 0.1);
}

.btn-secondary:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
  transform: translateY(-1px);
}

.btn-secondary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.icon {
  width: 1rem;
  height: 1rem;
  stroke-width: 2;
}

/* 内容容器 */
.content-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 2rem;
}

/* 搜索和筛选卡片 */
.search-filter-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 1.5rem;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(226, 232, 240, 0.8);
  padding: 2rem;
  margin-bottom: 2rem;
}

.search-section {
  margin-bottom: 1.5rem;
}

.search-input-wrapper {
  position: relative;
  max-width: 500px;
}

.search-icon {
  position: absolute;
  left: 1rem;
  top: 50%;
  transform: translateY(-50%);
  width: 1.25rem;
  height: 1.25rem;
  color: #94a3b8;
  stroke-width: 2;
}

.search-input {
  width: 100%;
  padding: 1rem 1rem 1rem 3rem;
  border: 2px solid #e2e8f0;
  border-radius: 1rem;
  font-size: 0.875rem;
  transition: all 0.2s ease;
  background: white;
}

.search-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.clear-search {
  position: absolute;
  right: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 1.5rem;
  height: 1.5rem;
  border: none;
  background: #f1f5f9;
  color: #64748b;
  border-radius: 0.375rem;
  cursor: pointer;
  transition: all 0.2s ease;
}

.clear-search:hover {
  background: #e2e8f0;
  color: #475569;
}

.filter-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 1.5rem;
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.filter-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #374151;
}

.filter-select {
  padding: 0.75rem 1rem;
  border: 2px solid #e2e8f0;
  border-radius: 0.75rem;
  font-size: 0.875rem;
  background: white;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
}

.filter-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

/* 骨架屏样式 */
.skeleton-container {
  margin-bottom: 2rem;
}

.skeleton-table-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 1.5rem;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(226, 232, 240, 0.8);
  overflow: hidden;
}

.skeleton-table-header {
  display: grid;
  grid-template-columns: 80px 100px 1fr 150px 200px 120px 100px 120px;
  gap: 1rem;
  padding: 1.5rem 1.25rem;
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  border-bottom: 2px solid #e2e8f0;
}

.skeleton-header-item {
  height: 1rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.25rem;
}

.skeleton-table-body {
  padding: 0;
}

.skeleton-row {
  display: grid;
  grid-template-columns: 80px 100px 1fr 150px 200px 120px 100px 120px;
  gap: 1rem;
  padding: 1.25rem;
  border-bottom: 1px solid #f1f5f9;
}

.skeleton-cell {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.skeleton-id {
  height: 1.5rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.5rem;
}

.skeleton-photo {
  display: flex;
  align-items: center;
  justify-content: center;
}

.skeleton-photo-placeholder {
  width: 3rem;
  height: 3rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.5rem;
}

.skeleton-title-main {
  height: 1rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.25rem;
  margin-bottom: 0.25rem;
}

.skeleton-title-sub {
  height: 0.75rem;
  width: 70%;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.25rem;
}

.skeleton-location {
  height: 1rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.25rem;
}

.skeleton-time-item {
  height: 0.75rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.25rem;
}

.skeleton-circle {
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 50%;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-status {
  height: 1.5rem;
  width: 80%;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.75rem;
}

.skeleton-actions {
  display: flex;
  gap: 0.5rem;
}

.skeleton-action-btn {
  width: 2.25rem;
  height: 2.25rem;
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  border-radius: 0.5rem;
}

@keyframes shimmer {
  0% {
    background-position: -200% 0;
  }
  100% {
    background-position: 200% 0;
  }
}

/* 通知组件样式 */
.notification-overlay {
  position: fixed;
  top: 2rem;
  right: 2rem;
  z-index: 1100;
  animation: slideInRight 0.3s ease-out;
}

.notification {
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  min-width: 320px;
  max-width: 480px;
  padding: 1.5rem;
  background: white;
  border-radius: 1rem;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border-left: 4px solid;
}

.notification-success {
  border-left-color: #10b981;
}

.notification-error {
  border-left-color: #ef4444;
}

.notification-warning {
  border-left-color: #f59e0b;
}

.notification-info {
  border-left-color: #3b82f6;
}

.notification-icon {
  flex-shrink: 0;
  width: 2rem;
  height: 2rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notification-success .notification-icon {
  background: #dcfce7;
  color: #166534;
}

.notification-error .notification-icon {
  background: #fef2f2;
  color: #991b1b;
}

.notification-warning .notification-icon {
  background: #fef3c7;
  color: #92400e;
}

.notification-info .notification-icon {
  background: #dbeafe;
  color: #1e40af;
}

.notification-content {
  flex: 1;
}

.notification-title {
  margin: 0 0 0.25rem 0;
  font-size: 0.875rem;
  font-weight: 600;
  color: #1f2937;
}

.notification-message {
  margin: 0;
  font-size: 0.875rem;
  color: #6b7280;
  line-height: 1.4;
}

.notification-close {
  flex-shrink: 0;
  width: 1.5rem;
  height: 1.5rem;
  border: none;
  background: none;
  color: #9ca3af;
  cursor: pointer;
  border-radius: 0.25rem;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notification-close:hover {
  background: #f3f4f6;
  color: #6b7280;
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(100%);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 确认对话框样式 */
.confirm-dialog {
  background: white;
  border-radius: 1.5rem;
  width: 100%;
  max-width: 28rem;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  animation: slideIn 0.3s ease-out;
}

.confirm-header {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 2rem 2rem 1rem 2rem;
  text-align: center;
}

.confirm-icon-wrapper {
  margin-bottom: 1rem;
}

.confirm-icon {
  width: 3rem;
  height: 3rem;
  stroke-width: 2;
}

.confirm-icon-danger {
  color: #ef4444;
  background: #fef2f2;
  border-radius: 50%;
  padding: 0.75rem;
}

.confirm-icon-warning {
  color: #f59e0b;
  background: #fef3c7;
  border-radius: 50%;
  padding: 0.75rem;
}

.confirm-icon-info {
  color: #3b82f6;
  background: #dbeafe;
  border-radius: 50%;
  padding: 0.75rem;
}

.confirm-title {
  margin: 0;
  font-size: 1.25rem;
  font-weight: 600;
  color: #1f2937;
}

.confirm-body {
  padding: 0 2rem 1.5rem 2rem;
  text-align: center;
}

.confirm-message {
  margin: 0;
  color: #6b7280;
  line-height: 1.5;
}

.confirm-footer {
  display: flex;
  gap: 1rem;
  padding: 1rem 2rem 2rem 2rem;
  justify-content: center;
}

.btn-danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  box-shadow: 0 4px 14px 0 rgba(239, 68, 68, 0.39);
}

.btn-danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px 0 rgba(239, 68, 68, 0.5);
}

/* 分页组件样式 */
.pagination-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1.5rem 2rem;
  border-top: 1px solid #f1f5f9;
  background: rgba(248, 250, 252, 0.5);
}

.pagination-info {
  display: flex;
  align-items: center;
}

.pagination-text {
  font-size: 0.875rem;
  color: #64748b;
  font-weight: 500;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.pagination-btn {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.5rem 1rem;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pagination-btn:hover:not(:disabled) {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #475569;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.pagination-icon {
  width: 1rem;
  height: 1rem;
  stroke-width: 2;
}

.pagination-numbers {
  display: flex;
  align-items: center;
  gap: 0.25rem;
  margin: 0 0.5rem;
}

.pagination-number {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 2.5rem;
  height: 2.5rem;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
  border-radius: 0.5rem;
  font-size: 0.875rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.pagination-number:hover {
  background: #f8fafc;
  border-color: #cbd5e1;
  color: #475569;
}

.pagination-number-active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: #667eea;
  color: white;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.pagination-number-active:hover {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

/* 省略号样式 */
.pagination-number:disabled {
  background: transparent;
  border: none;
  color: #94a3b8;
  cursor: default;
}

.pagination-number:disabled:hover {
  background: transparent;
  color: #94a3b8;
  transform: none;
  box-shadow: none;
}

/* 表格卡片 */
.table-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 1.5rem;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  border: 1px solid rgba(226, 232, 240, 0.8);
  overflow: hidden;
}

.table-wrapper {
  overflow-x: auto;
}

.modern-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
}

.modern-table thead {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
}

.modern-table th {
  padding: 1.5rem 1.25rem;
  text-align: left;
  font-weight: 600;
  font-size: 0.875rem;
  color: #475569;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  border-bottom: 2px solid #e2e8f0;
}

.modern-table td {
  padding: 1.25rem;
  border-bottom: 1px solid #f1f5f9;
  vertical-align: top;
}

.table-row {
  transition: all 0.2s ease;
  min-height: 80px;
}

.table-row:hover {
  background: rgba(102, 126, 234, 0.02);
  transform: scale(1.001);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.08);
}

/* 表格头部样式 */
.th-photo {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  font-weight: 600;
}

.th-photo-icon {
  width: 1rem;
  height: 1rem;
  stroke-width: 2;
  color: #64748b;
}

/* 图片列 */
.td-photo {
  text-align: center;
  vertical-align: middle;
}

.photo-cell {
  position: relative;
  display: inline-block;
  cursor: pointer;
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

.photo-thumbnail {
  width: 3rem;
  height: 3rem;
  object-fit: cover;
  border-radius: 0.375rem;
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

.no-photo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 3rem;
  height: 3rem;
  background: linear-gradient(135deg, #f8fafc 0%, #f1f5f9 100%);
  border: 1px solid #e2e8f0;
  border-radius: 0.5rem;
  color: #94a3b8;
  transition: all 0.2s ease;
}

.no-photo:hover {
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  border-color: #cbd5e1;
}

.no-photo-icon {
  width: 1.5rem;
  height: 1.5rem;
  stroke-width: 1.5;
}

/* 表格单元格样式 */
.id-badge {
  display: inline-flex;
  align-items: center;
  padding: 0.375rem 0.75rem;
  background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
  color: #3730a3;
  border-radius: 0.5rem;
  font-weight: 600;
  font-size: 0.75rem;
  justify-content: center;
  min-width: 60px;
}

.td-id {
  text-align: center;
  vertical-align: middle;
}

.td-photo {
  text-align: center;
  vertical-align: middle;
  padding: 0.75rem 0.5rem;
}

.td-status {
  text-align: center;
  vertical-align: middle;
}

.td-actions {
  text-align: center;
  vertical-align: middle;
  padding: 0.75rem 0.5rem;
}

.activity-info {
  max-width: 300px;
}

.activity-title {
  margin: 0 0 0.25rem 0;
  font-size: 1rem;
  font-weight: 600;
  color: #1e293b;
  line-height: 1.4;
}

.activity-desc {
  margin: 0;
  font-size: 0.875rem;
  color: #64748b;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.location-info {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: #64748b;
}

.location-icon {
  width: 1rem;
  height: 1rem;
  stroke-width: 2;
  color: #94a3b8;
}

.time-info {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.time-item {
  display: flex;
  flex-direction: column;
  gap: 0.125rem;
}

.time-label {
  font-size: 0.75rem;
  color: #94a3b8;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.time-value {
  font-size: 0.875rem;
  color: #475569;
  font-weight: 500;
}

/* 参与情况进度环 */
.participants-info {
  display: flex;
  justify-content: center;
}

.progress-circle {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.progress-ring {
  transform: rotate(-90deg);
}

.progress-ring-circle {
  transition: stroke-dasharray 0.35s;
}

.progress-text {
  position: absolute;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.75rem;
  font-weight: 600;
  color: #475569;
}

.progress-text .current {
  color: #1e293b;
}

.progress-text .divider {
  margin: 0 1px;
  color: #94a3b8;
}

.progress-text .max {
  color: #64748b;
}

/* 状态徽章 */
.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 0.375rem;
  padding: 0.5rem 0.875rem;
  border-radius: 0.75rem;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.status-active {
  background: linear-gradient(135deg, #dcfce7 0%, #bbf7d0 100%);
  color: #166534;
  border: 1px solid #86efac;
}

.status-inactive {
  background: linear-gradient(135deg, #fef2f2 0%, #fecaca 100%);
  color: #991b1b;
  border: 1px solid #fca5a5;
}

.status-dot {
  width: 0.5rem;
  height: 0.5rem;
  border-radius: 50%;
}

.status-active .status-dot {
  background: #22c55e;
  box-shadow: 0 0 0 2px rgba(34, 197, 94, 0.2);
}

.status-inactive .status-dot {
  background: #ef4444;
  box-shadow: 0 0 0 2px rgba(239, 68, 68, 0.2);
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 0.5rem;
}

.action-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 0.5rem;
  border: 1px solid #e2e8f0;
  background: white;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
}

.action-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.edit-btn:hover {
  background: #f0f9ff;
  border-color: #0ea5e9;
  color: #0ea5e9;
}

.delete-btn:hover {
  background: #fef2f2;
  border-color: #ef4444;
  color: #ef4444;
}

.action-btn .icon {
  width: 1rem;
  height: 1rem;
  stroke-width: 2;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 4rem 2rem;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 1.5rem;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(226, 232, 240, 0.8);
}

.empty-illustration {
  margin-bottom: 2rem;
}

.empty-icon {
  width: 4rem;
  height: 4rem;
  color: #cbd5e1;
  stroke-width: 1.5;
}

.empty-title {
  margin: 0 0 1rem 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: #1e293b;
}

.empty-description {
  margin: 0 0 2rem 0;
  color: #64748b;
  font-size: 1rem;
  line-height: 1.6;
  max-width: 32rem;
  margin-left: auto;
  margin-right: auto;
}

/* 模态框 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.2s ease-out;
}

.modal-container {
  background: white;
  border-radius: 1.5rem;
  width: 100%;
  max-width: 42rem;
  max-height: 90vh;
  overflow: hidden;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  animation: slideIn 0.3s ease-out;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 2rem 2rem 1rem 2rem;
  border-bottom: 1px solid #f1f5f9;
}

.modal-title {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: #1e293b;
}

.modal-icon {
  width: 1.5rem;
  height: 1.5rem;
  color: #667eea;
  stroke-width: 2;
}

.modal-close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 2.5rem;
  height: 2.5rem;
  border-radius: 0.5rem;
  border: none;
  background: #f8fafc;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s ease;
}

.modal-close:hover {
  background: #f1f5f9;
  color: #475569;
}

.modal-body {
  padding: 1rem 2rem 2rem 2rem;
  max-height: 60vh;
  overflow-y: auto;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1.5rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-group.full-width {
  grid-column: 1 / -1;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #374151;
}

.required {
  color: #ef4444;
}

.form-input, .form-textarea, .form-select {
  padding: 0.875rem 1rem;
  border: 1px solid #d1d5db;
  border-radius: 0.75rem;
  font-size: 0.875rem;
  transition: all 0.2s ease;
  background: white;
}

.form-input:focus, .form-textarea:focus, .form-select:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.form-input-error, .form-textarea-error, .form-select-error {
  border-color: #ef4444;
  box-shadow: 0 0 0 3px rgba(239, 68, 68, 0.1);
}

.form-error {
  margin-top: 0.25rem;
  font-size: 0.75rem;
  color: #ef4444;
  display: flex;
  align-items: center;
  gap: 0.25rem;
}

.form-textarea {
  resize: vertical;
  min-height: 5rem;
}

.modal-footer {
  padding: 1rem 2rem 2rem 2rem;
  border-top: 1px solid #f1f5f9;
}

.debug-info {
  margin-bottom: 1rem;
  padding: 0.75rem;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 0.5rem;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 1rem;
}

/* 动画 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-1rem) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 照片上传组件样式 */
.photo-upload-container {
  width: 100%;
}

.photo-preview-area {
  position: relative;
  width: 100%;
  min-height: 200px;
  border: 2px dashed #e2e8f0;
  border-radius: 1rem;
  overflow: hidden;
  transition: all 0.3s ease;
}

.photo-preview-area:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.02);
}

.current-photo {
  position: relative;
  width: 100%;
  height: 200px;
  overflow: hidden;
  border-radius: 0.875rem;
}

.photo-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.current-photo:hover .photo-preview {
  transform: scale(1.05);
}

.photo-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.current-photo:hover .photo-overlay {
  opacity: 1;
}

.photo-action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 3rem;
  height: 3rem;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 50%;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
  backdrop-filter: blur(10px);
}

.photo-action-btn:hover {
  background: white;
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.photo-action-btn .icon {
  width: 1.25rem;
  height: 1.25rem;
  stroke-width: 2;
}

.photo-upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 200px;
  cursor: pointer;
  transition: all 0.3s ease;
  padding: 2rem;
  text-align: center;
}

.photo-upload-placeholder:hover {
  background: rgba(102, 126, 234, 0.05);
  border-color: #667eea;
}

.upload-icon {
  width: 3rem;
  height: 3rem;
  color: #94a3b8;
  stroke-width: 1.5;
  margin-bottom: 1rem;
  transition: all 0.3s ease;
}

.photo-upload-placeholder:hover .upload-icon {
  color: #667eea;
  transform: scale(1.1);
}

.upload-text {
  margin: 0 0 0.5rem 0;
  font-size: 1rem;
  font-weight: 600;
  color: #374151;
}

.upload-hint {
  margin: 0;
  font-size: 0.875rem;
  color: #64748b;
  line-height: 1.4;
}

.photo-input-hidden {
  display: none;
}

.upload-progress {
  margin-top: 1rem;
  padding: 1rem;
  background: rgba(102, 126, 234, 0.05);
  border-radius: 0.75rem;
  border: 1px solid rgba(102, 126, 234, 0.2);
}

.progress-bar {
  width: 100%;
  height: 0.5rem;
  background: #e2e8f0;
  border-radius: 0.25rem;
  overflow: hidden;
  margin-bottom: 0.5rem;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 0.25rem;
  transition: width 0.3s ease;
  position: relative;
}

.progress-fill::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  bottom: 0;
  right: 0;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  animation: shimmer 1.5s infinite;
}

.progress-text {
  font-size: 0.875rem;
  color: #667eea;
  font-weight: 600;
  text-align: center;
  display: block;
}

@keyframes shimmer {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

/* 图片查看器样式 */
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

/* 图片错误状态样式 */
.image-error {
  position: relative;
}

.image-error::after {
  content: '图片加载失败';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #ef4444;
  font-size: 0.75rem;
  font-weight: 500;
  background: rgba(255, 255, 255, 0.9);
  padding: 0.25rem 0.5rem;
  border-radius: 0.25rem;
  border: 1px solid #fecaca;
  pointer-events: none;
  z-index: 1;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .page-header {
    padding: 2rem 0;
  }

  .header-content {
    padding: 0 1rem;
  }

  .header-main {
    flex-direction: column;
    gap: 2rem;
  }

  .page-title-section {
    gap: 1rem;
  }

  .title-icon {
    width: 3rem;
    height: 3rem;
  }

  .title-icon-svg {
    width: 1.5rem;
    height: 1.5rem;
  }

  .page-title h1 {
    font-size: 1.75rem;
  }

  .page-title .subtitle {
    font-size: 0.875rem;
  }

  .stats-card {
    padding: 1rem;
  }

  .stats-icon {
    width: 2rem;
    height: 2rem;
  }

  .stats-icon svg {
    width: 1rem;
    height: 1rem;
  }

  .stats-number {
    font-size: 1.25rem;
  }

  .header-actions {
    align-items: stretch;
    gap: 1rem;
  }

  .quick-stats {
    justify-content: center;
  }

  .action-buttons {
    justify-content: center;
  }

  .content-container {
    padding: 0 1rem;
  }

  /* 搜索筛选区域移动端优化 */
  .search-filter-card {
    padding: 1.5rem;
  }
  .filter-section {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  .search-input-wrapper {
    max-width: 100%;
  }
  
  /* 表格移动端优化 */
  .table-wrapper {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  .modern-table {
    min-width: 800px;
  }
  
  /* 骨架屏移动端优化 */
  .skeleton-table-header,
  .skeleton-row {
    grid-template-columns: 60px 80px 1fr 120px 150px 80px 80px 100px;
    gap: 0.5rem;
    padding: 1rem 0.75rem;
  }
  
  /* 通知移动端优化 */
  .notification-overlay {
    top: 1rem;
    right: 1rem;
    left: 1rem;
  }
  .notification {
    min-width: auto;
    max-width: none;
  }
  
  /* 确认对话框移动端优化 */
  .confirm-dialog {
    margin: 1rem;
    max-width: calc(100% - 2rem);
  }

  /* 分页移动端优化 */
  .pagination-wrapper {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }
  
  .pagination-info {
    text-align: center;
  }
  
  .pagination-controls {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .pagination-btn {
    padding: 0.375rem 0.75rem;
    font-size: 0.8rem;
  }
  
  .pagination-numbers {
    margin: 0 0.25rem;
  }
  
  .pagination-number {
    width: 2rem;
    height: 2rem;
    font-size: 0.8rem;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .modal-container {
    margin: 1rem;
    max-width: calc(100% - 2rem);
  }

  .modal-header, .modal-body, .modal-footer {
    padding-left: 1.5rem;
    padding-right: 1.5rem;
  }

  .modern-table th,
  .modern-table td {
    padding: 1rem 0.75rem;
  }

  .activity-info {
    max-width: 200px;
  }

  .photo-thumbnail {
    width: 2.5rem;
    height: 2.5rem;
  }

  .no-photo {
    width: 2.5rem;
    height: 2.5rem;
  }

  /* 图片查看器移动端优化 */
  .photo-viewer-container {
    width: 95%;
    margin: 1rem;
    max-height: 85vh;
  }

  .photo-viewer-header {
    padding: 1.5rem 1.5rem 1rem 1.5rem;
  }

  .photo-viewer-body {
    padding: 0.5rem;
    min-height: 300px;
    max-height: 60vh;
  }

  .photo-viewer-image {
    border-radius: 0.5rem;
  }
}

@media (max-width: 480px) {
  .page-header {
    padding: 1.5rem 0;
  }

  .page-title h1 {
    font-size: 1.5rem;
  }

  .page-title .subtitle {
    font-size: 0.8rem;
  }

  .title-icon {
    width: 2.5rem;
    height: 2.5rem;
  }

  .title-icon-svg {
    width: 1.25rem;
    height: 1.25rem;
  }

  .stats-card {
    flex-direction: column;
    gap: 1rem;
    padding: 1rem;
  }

  .stats-divider {
    width: 100%;
    height: 1px;
    margin: 0;
  }

  .quick-stat-item {
    padding: 0.5rem 0.75rem;
  }

  .quick-stat-value {
    font-size: 1rem;
  }

  .btn-primary, .btn-secondary {
    padding: 0.625rem 1.25rem;
    font-size: 0.8rem;
  }

  .modern-table {
    font-size: 0.875rem;
  }

  .activity-info {
    max-width: 150px;
  }

  .photo-thumbnail {
    width: 2rem;
    height: 2rem;
  }

  .no-photo {
    width: 2rem;
    height: 2rem;
  }

  /* 骨架屏480px优化 */
  .skeleton-table-header,
  .skeleton-row {
    grid-template-columns: 50px 60px 1fr 100px 120px 60px 60px 80px;
    gap: 0.25rem;
    padding: 0.75rem 0.5rem;
  }

  .skeleton-photo-placeholder {
    width: 2rem;
    height: 2rem;
  }

  .activity-title {
    font-size: 0.875rem;
  }

  .activity-desc {
    font-size: 0.75rem;
  }

  /* 照片上传移动端优化 */
  .photo-preview-area {
    min-height: 150px;
  }

  .current-photo {
    height: 150px;
  }

  .photo-upload-placeholder {
    height: 150px;
    padding: 1rem;
  }

  .upload-icon {
    width: 2rem;
    height: 2rem;
  }

  .upload-text {
    font-size: 0.875rem;
  }

  .upload-hint {
    font-size: 0.75rem;
  }

  .photo-action-btn {
    width: 2.5rem;
    height: 2.5rem;
  }

  .photo-action-btn .icon {
    width: 1rem;
    height: 1rem;
  }
}
</style>


