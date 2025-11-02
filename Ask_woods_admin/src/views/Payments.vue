<template>
  <div class="payments page-enter-active">
    <!-- 逾期费用全局提示 -->
    <div v-if="overdueCount > 0 && showOverdueAlert" class="overdue-global-alert">
      <div class="alert-content">
        <div class="alert-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <circle cx="12" cy="12" r="10"></circle>
            <line x1="12" y1="8" x2="12" y2="12"></line>
            <line x1="12" y1="16" x2="12.01" y2="16"></line>
          </svg>
        </div>
        <div class="alert-text">
          <strong>⚠️ 重要提醒：</strong> 当前有 <span class="alert-count">{{ overdueCount }}</span> 笔费用已逾期，请及时处理！
        </div>
        <button class="alert-close" @click="dismissOverdueAlert" title="关闭提示">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
            <line x1="18" y1="6" x2="6" y2="18"></line>
            <line x1="6" y1="6" x2="18" y2="18"></line>
          </svg>
        </button>
      </div>
    </div>

    <!-- 页头 -->
    <div class="page-header">
      <div class="header-content">
        <div class="header-main">
          <div class="header-left">
            <div class="page-title-section">
              <div class="title-icon">
                <svg class="title-icon-svg" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <rect x="2" y="3" width="20" height="14" rx="2" ry="2"></rect>
                  <line x1="8" y1="21" x2="16" y2="21"></line>
                  <line x1="12" y1="17" x2="12" y2="21"></line>
                </svg>
              </div>
              <div class="page-title">
                <h1>{{ pageTitle || '费用管理' }}</h1>
                <p class="subtitle">管理社区费用，跟踪缴费状态与统计</p>
              </div>
            </div>
            <div class="stats-section">
              <div class="stats-card">
                <div class="stats-item">
                  <div class="stats-icon stats-icon-total gentle-pulse">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <rect x="2" y="3" width="20" height="14" rx="2" ry="2"></rect>
                      <line x1="8" y1="21" x2="16" y2="21"></line>
                      <line x1="12" y1="17" x2="12" y2="21"></line>
                    </svg>
                  </div>
                  <div class="stats-content">
                    <div class="stats-number">{{ filteredCount }}</div>
                    <div class="stats-label">当前筛选</div>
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
                    <div class="stats-number">{{ pendingCount }}</div>
                    <div class="stats-label">待缴费</div>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="header-actions">
            <div class="quick-stats">
              <div class="quick-stat-item overdue-alert" :class="{ 'has-data': overdueCount > 0 }">
                <div v-if="overdueCount > 0" class="alert-indicator">
                  <div class="pulse-dot"></div>
                </div>
                <span class="quick-stat-label">逾期费用</span>
                <span class="quick-stat-value" :class="{ 'has-data': overdueCount > 0 }">{{ overdueCount }}</span>
              </div>
              <div class="quick-stat-item token-status" :class="{ 'token-expired': !isTokenValid }">
                <span class="quick-stat-label">登录状态</span>
                <span class="quick-stat-value">{{ isTokenValid ? '正常' : '已过期' }}</span>
              </div>
            </div>
            <div class="action-buttons">
              <button class="btn-secondary btn-refresh" @click="load" :disabled="loading">
                <svg class="icon" :class="{ rotating: loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/>
                </svg>
                {{ loading ? '刷新中...' : '刷新数据' }}
              </button>
              <button class="btn-primary btn-create glow-effect" @click="openCreatePayment" title="新增费用">
                <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                  <line x1="12" y1="5" x2="12" y2="19"></line>
                  <line x1="5" y1="12" x2="19" y2="12"></line>
                </svg>
                新增费用
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 搜索与筛选 -->
    <div class="content-container">
      <!-- 装饰性分割线 -->
      <div class="decorative-line" style="margin: 1rem auto; width: 200px;"></div>

      <div class="search-filter-card hover-lift">
        <div class="search-section">
          <div class="search-input-wrapper">
            <svg class="search-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <circle cx="11" cy="11" r="8"></circle>
              <path d="m21 21-4.35-4.35"></path>
            </svg>
            <input
              class="search-input"
              v-model.trim="searchInput"
              @input="applySearchDebounced"
              placeholder="搜索 费用编号、用户名、描述" />
            <button v-if="searchText" class="clear-search" @click="searchInput=''; applySearchDebounced()">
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
            <select class="filter-select" v-model="statusFilter">
              <option value="all">全部</option>
              <option value="pending">待缴费</option>
              <option value="paid">已缴费</option>
              <option value="overdue">逾期</option>
              <option value="cancelled">已取消</option>
            </select>
          </div>
          <div class="filter-group">
            <label class="filter-label">类别筛选</label>
            <select class="filter-select" v-model="categoryFilter">
              <option value="all">全部</option>
              <option value="water">水费</option>
              <option value="electricity">电费</option>
              <option value="gas">燃气费</option>
              <option value="property">物业费</option>
              <option value="parking">停车费</option>
              <option value="other">其他</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <!-- 骨架屏 -->
    <div v-if="loading" class="skeleton-table">
      <div class="skeleton-row" v-for="i in 6" :key="i">
        <div class="sk line w-20"></div>
        <div class="sk line w-15"></div>
        <div class="sk line w-18"></div>
        <div class="sk line w-25"></div>
        <div class="sk line w-15"></div>
        <div class="sk line w-10"></div>
        <div class="sk badge"></div>
        <div class="sk btn"></div>
      </div>
    </div>

    <!-- 数据表格 -->
    <div v-else-if="pagedItems.length">
      <div class="table-card">
      <div class="table-wrapper" :class="{ 'virtual-scroll': isVirtualScrollEnabled }" @scroll="handleVirtualScroll">
        <table class="modern-table" v-if="!isVirtualScrollEnabled">
          <thead>
            <tr>
              <th @click="setSort('paymentId')" :class="sortClass('paymentId')" style="min-width: 180px">
                <span>费用编号</span><i class="ico-sort"/>
              </th>
              <th @click="setSort('username')" :class="sortClass('username')">
                <span>用户名</span><i class="ico-sort"/>
              </th>
              <th style="min-width: 160px">
                <span>住址</span>
              </th>
              <th @click="setSort('category')" :class="sortClass('category')">
                <span>费用类别</span><i class="ico-sort"/>
              </th>
              <th @click="setSort('amount')" :class="sortClass('amount')" style="min-width: 120px">
                <span>金额</span><i class="ico-sort"/>
              </th>
              <th @click="setSort('status')" :class="sortClass('status')">
                <span>状态</span><i class="ico-sort"/>
              </th>
              <th @click="setSort('dueDate')" :class="sortClass('dueDate')" style="min-width: 120px">
                <span>应缴日期</span><i class="ico-sort"/>
              </th>
              <th @click="setSort('createdAt')" :class="sortClass('createdAt')" style="min-width: 140px">
                <span>创建时间</span><i class="ico-sort"/>
              </th>
              <th>操作</th>
            </tr>
          </thead>
          <transition-group tag="tbody" name="list" :css="false">
            <tr v-for="payment in pagedItems" :key="payment.id" class="table-row" :class="{ 'overdue-row': isOverdue(payment.dueDate) }">
              <td>
                <div class="payment-id-cell">
                  <span class="payment-id">{{ payment.paymentId }}</span>
                </div>
              </td>
              <td>
                <div class="user-info-cell">
                  <span class="username">{{ payment.username || '未知用户' }}</span>
                </div>
              </td>
              <td>
                <div class="address-cell">
                  <span class="address-text">{{ formatAddress(payment.address) }}</span>
                </div>
              </td>
              <td>
                <span class="category-badge" :class="payment.category">
                  {{ getCategoryLabel(payment.category) }}
                </span>
              </td>
              <td>
                <div class="amount-cell">
                  <span class="amount">¥{{ formatAmount(payment.amount) }}</span>
                </div>
              </td>
              <td>
                <span class="status-badge" :class="payment.status">
                  {{ getStatusLabel(payment.status) }}
                </span>
              </td>
              <td>
                <div class="date-cell">
                  <span :class="{ 'overdue-text': isOverdue(payment.dueDate) }">
                    {{ formatDate(payment.dueDate) }}
                  </span>
                  <span v-if="isOverdue(payment.dueDate)" class="overdue-indicator">逾期</span>
                </div>
              </td>
              <td>
                <div class="date-cell">
                  {{ formatDateTime(payment.createdAt) }}
                </div>
              </td>
              <td>
                <div class="action-buttons">
                  <button class="btn-action btn-view" @click="viewPayment(payment)" title="查看详情">
                    <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                      <circle cx="12" cy="12" r="3"/>
                    </svg>
                  </button>
                  <button class="btn-action btn-edit" @click="editPayment(payment)" title="编辑">
                    <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                      <path d="m18.5 2.5 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                    </svg>
                  </button>
                  <button
                    v-if="payment.status === 'pending'"
                    class="btn-action btn-pay"
                    @click="markAsPaid(payment)"
                    title="标记为已缴费">
                    <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <polyline points="20,6 9,17 4,12"/>
                    </svg>
                  </button>
                  <button class="btn-action btn-delete" @click="deletePayment(payment)" title="删除">
                    <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                      <polyline points="3,6 5,6 21,6"/>
                      <path d="m19,6v14a2,2 0 0,1-2,2H7a2,2 0 0,1-2-2V6m3,0V4a2,2 0 0,1,2-2h4a2,2 0 0,1,2,2v2"/>
                      <line x1="10" y1="11" x2="10" y2="17"/>
                      <line x1="14" y1="11" x2="14" y2="17"/>
                    </svg>
                  </button>
                </div>
              </td>
            </tr>
          </transition-group>
        </table>
      </div>

      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="totalPages > 1">
        <div class="pagination">
          <button class="page-btn" @click="goToPage(currentPage - 1)" :disabled="currentPage === 1 || isPageChanging">
            <svg v-if="!isPageChanging" class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <polyline points="15,18 9,12 15,6"/>
            </svg>
            <svg v-else class="icon rotating" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/>
            </svg>
          </button>
          <template v-for="page in visiblePages">
            <button
              class="page-btn"
              :class="{ active: page === currentPage }"
              @click="goToPage(page)"
              :disabled="isPageChanging"
              v-if="page !== '...'"
              :key="'btn-' + page"
            >
              <span v-if="!isPageChanging">{{ page }}</span>
              <svg v-else class="icon rotating" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/>
              </svg>
            </button>
            <span v-else class="page-dots" :key="'dots-' + page">{{ page }}</span>
          </template>
          <button class="page-btn" @click="goToPage(currentPage + 1)" :disabled="currentPage === totalPages || isPageChanging">
            <svg v-if="!isPageChanging" class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <polyline points="9,18 15,12 9,6"/>
            </svg>
            <svg v-else class="icon rotating" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/>
            </svg>
          </button>
        </div>
      </div>
    </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state">
      <div class="empty-icon">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
          <rect x="2" y="3" width="20" height="14" rx="2" ry="2"></rect>
          <line x1="8" y1="21" x2="16" y2="21"></line>
          <line x1="12" y1="17" x2="12" y2="21"></line>
        </svg>
      </div>
      <h3>暂无费用记录</h3>
      <p>还没有费用记录，点击"新增费用"开始管理</p>
      <button class="btn-primary" @click="openCreatePayment">
        <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
          <line x1="12" y1="5" x2="12" y2="19"></line>
          <line x1="5" y1="12" x2="19" y2="12"></line>
        </svg>
        新增费用
      </button>
    </div>

    <!-- 新增/编辑费用模态框 -->
    <div v-if="showModal" class="modal-overlay" @click="closeModal" @keydown.esc="closeModal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
      <div class="modal-content glow-effect" @click.stop role="document">
        <div class="modal-header">
          <h3 id="modal-title">{{ isEditing ? '编辑费用' : '新增费用' }}</h3>
          <button class="modal-close" @click="closeModal" aria-label="关闭模态框">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="savePayment" class="payment-form">
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">用户ID *</label>
                <input
                  v-model="form.userId"
                  type="text"
                  class="form-input"
                  placeholder="输入用户ID"
                  required />
              </div>
              <div class="form-group">
                <label class="form-label">用户名</label>
                <input
                  v-model="form.username"
                  type="text"
                  class="form-input"
                  placeholder="输入用户名" />
              </div>
            </div>
            <div class="form-row address-row">
              <div class="form-group">
                <label class="form-label">单元</label>
                <select v-model="form.address.unit" class="form-select">
                  <option value="">请选择单元</option>
                  <option value="1">1单元</option>
                  <option value="2">2单元</option>
                  <option value="3">3单元</option>
                  <option value="4">4单元</option>
                  <option value="5">5单元</option>
                  <option value="6">6单元</option>
                  <option value="7">7单元</option>
                  <option value="8">8单元</option>
                  <option value="9">9单元</option>
                  <option value="10">10单元</option>
                  <option value="11">11单元</option>
                  <option value="12">12单元</option>
                  <option value="13">13单元</option>
                  <option value="14">14单元</option>
                  <option value="15">15单元</option>
                  <option value="16">16单元</option>
                  <option value="17">17单元</option>
                  <option value="18">18单元</option>
                  <option value="19">19单元</option>
                  <option value="20">20单元</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">栋</label>
                <select v-model="form.address.building" class="form-select">
                  <option value="">请选择栋</option>
                  <option value="A">A栋</option>
                  <option value="B">B栋</option>
                  <option value="C">C栋</option>
                  <option value="D">D栋</option>
                  <option value="E">E栋</option>
                  <option value="F">F栋</option>
                  <option value="G">G栋</option>
                  <option value="H">H栋</option>
                  <option value="I">I栋</option>
                  <option value="J">J栋</option>
                  <option value="K">K栋</option>
                  <option value="L">L栋</option>
                  <option value="M">M栋</option>
                  <option value="N">N栋</option>
                  <option value="O">O栋</option>
                  <option value="P">P栋</option>
                  <option value="Q">Q栋</option>
                  <option value="R">R栋</option>
                  <option value="S">S栋</option>
                  <option value="T">T栋</option>
                  <option value="U">U栋</option>
                  <option value="V">V栋</option>
                  <option value="W">W栋</option>
                  <option value="X">X栋</option>
                  <option value="Y">Y栋</option>
                  <option value="Z">Z栋</option>
                  <option value="1">1栋</option>
                  <option value="2">2栋</option>
                  <option value="3">3栋</option>
                  <option value="4">4栋</option>
                  <option value="5">5栋</option>
                  <option value="6">6栋</option>
                  <option value="7">7栋</option>
                  <option value="8">8栋</option>
                  <option value="9">9栋</option>
                  <option value="10">10栋</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">楼</label>
                <select v-model="form.address.floor" class="form-select">
                  <option value="">请选择楼层</option>
                  <option value="1">1楼</option>
                  <option value="2">2楼</option>
                  <option value="3">3楼</option>
                  <option value="4">4楼</option>
                  <option value="5">5楼</option>
                  <option value="6">6楼</option>
                  <option value="7">7楼</option>
                  <option value="8">8楼</option>
                  <option value="9">9楼</option>
                  <option value="10">10楼</option>
                  <option value="11">11楼</option>
                  <option value="12">12楼</option>
                  <option value="13">13楼</option>
                  <option value="14">14楼</option>
                  <option value="15">15楼</option>
                  <option value="16">16楼</option>
                  <option value="17">17楼</option>
                  <option value="18">18楼</option>
                  <option value="19">19楼</option>
                  <option value="20">20楼</option>
                  <option value="21">21楼</option>
                  <option value="22">22楼</option>
                  <option value="23">23楼</option>
                  <option value="24">24楼</option>
                  <option value="25">25楼</option>
                  <option value="26">26楼</option>
                  <option value="27">27楼</option>
                  <option value="28">28楼</option>
                  <option value="29">29楼</option>
                  <option value="30">30楼</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">号</label>
                <select v-model="form.address.room" class="form-select">
                  <option value="">请选择房间号</option>
                  <option value="101">101</option>
                  <option value="102">102</option>
                  <option value="103">103</option>
                  <option value="104">104</option>
                  <option value="105">105</option>
                  <option value="106">106</option>
                  <option value="107">107</option>
                  <option value="108">108</option>
                  <option value="109">109</option>
                  <option value="110">110</option>
                  <option value="111">111</option>
                  <option value="112">112</option>
                  <option value="113">113</option>
                  <option value="114">114</option>
                  <option value="115">115</option>
                  <option value="116">116</option>
                  <option value="117">117</option>
                  <option value="118">118</option>
                  <option value="119">119</option>
                  <option value="120">120</option>
                  <option value="201">201</option>
                  <option value="202">202</option>
                  <option value="203">203</option>
                  <option value="204">204</option>
                  <option value="205">205</option>
                  <option value="206">206</option>
                  <option value="207">207</option>
                  <option value="208">208</option>
                  <option value="209">209</option>
                  <option value="210">210</option>
                  <option value="211">211</option>
                  <option value="212">212</option>
                  <option value="213">213</option>
                  <option value="214">214</option>
                  <option value="215">215</option>
                  <option value="216">216</option>
                  <option value="217">217</option>
                  <option value="218">218</option>
                  <option value="219">219</option>
                  <option value="220">220</option>
                  <option value="301">301</option>
                  <option value="302">302</option>
                  <option value="303">303</option>
                  <option value="304">304</option>
                  <option value="305">305</option>
                  <option value="306">306</option>
                  <option value="307">307</option>
                  <option value="308">308</option>
                  <option value="309">309</option>
                  <option value="310">310</option>
                  <option value="311">311</option>
                  <option value="312">312</option>
                  <option value="313">313</option>
                  <option value="314">314</option>
                  <option value="315">315</option>
                  <option value="316">316</option>
                  <option value="317">317</option>
                  <option value="318">318</option>
                  <option value="319">319</option>
                  <option value="320">320</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">费用类别 *</label>
                <select v-model="form.category" class="form-select" required>
                  <option value="">请选择类别</option>
                  <option value="water">水费</option>
                  <option value="electricity">电费</option>
                  <option value="gas">燃气费</option>
                  <option value="property">物业费</option>
                  <option value="parking">停车费</option>
                  <option value="other">其他</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">金额 *</label>
                <input
                  v-model.number="form.amount"
                  type="number"
                  step="0.01"
                  min="0"
                  class="form-input"
                  placeholder="输入金额"
                  required />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">应缴日期</label>
                <input
                  v-model="form.dueDate"
                  type="date"
                  class="form-input" />
              </div>
              <div class="form-group">
                <label class="form-label">状态</label>
                <select v-model="form.status" class="form-select">
                  <option value="pending">待缴费</option>
                  <option value="paid">已缴费</option>
                  <option value="overdue">逾期</option>
                  <option value="cancelled">已取消</option>
                </select>
              </div>
            </div>
            <div class="form-group">
              <label class="form-label">费用说明</label>
              <textarea
                v-model="form.description"
                class="form-textarea"
                placeholder="输入费用说明"
                rows="3"></textarea>
            </div>
          </form>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn-secondary" @click="closeModal">取消</button>
          <button type="button" class="btn-primary" @click="savePayment" :disabled="saving">
            {{ saving ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 查看详情模态框 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal" @keydown.esc="closeDetailModal" role="dialog" aria-modal="true" aria-labelledby="detail-modal-title">
      <div class="modal-content detail-modal" @click.stop role="document">
        <div class="modal-header">
          <h3 id="detail-modal-title">费用详情</h3>
          <button class="modal-close" @click="closeDetailModal" aria-label="关闭详情模态框">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
        <div class="modal-body" v-if="detailPayment">
          <div class="detail-grid">
            <div class="detail-item">
              <label>费用编号</label>
              <span>{{ detailPayment.paymentId }}</span>
            </div>
            <div class="detail-item">
              <label>用户ID</label>
              <span>{{ detailPayment.userId }}</span>
            </div>
            <div class="detail-item">
              <label>用户名</label>
              <span>{{ detailPayment.username || '未知用户' }}</span>
            </div>
            <div class="detail-item">
              <label>住址</label>
              <span>{{ formattedAddress }}</span>
            </div>
            <div class="detail-item">
              <label>费用类别</label>
              <span class="category-badge" :class="detailPayment.category">
                {{ getCategoryLabel(detailPayment.category) }}
              </span>
            </div>
            <div class="detail-item">
              <label>金额</label>
              <span class="amount-text">¥{{ formatAmount(detailPayment.amount) }}</span>
            </div>
            <div class="detail-item">
              <label>状态</label>
              <span class="status-badge" :class="detailPayment.status">
                {{ getStatusLabel(detailPayment.status) }}
              </span>
            </div>
            <div class="detail-item">
              <label>应缴日期</label>
              <span>{{ formatDate(detailPayment.dueDate) }}</span>
            </div>
            <div class="detail-item" v-if="detailPayment.paymentDate">
              <label>缴费日期</label>
              <span>{{ formatDateTime(detailPayment.paymentDate) }}</span>
            </div>
            <div class="detail-item" v-if="detailPayment.paymentMethod">
              <label>支付方式</label>
              <span>{{ getPaymentMethodLabel(detailPayment.paymentMethod) }}</span>
            </div>
            <div class="detail-item" v-if="detailPayment.invoiceNumber">
              <label>发票号码</label>
              <span>{{ detailPayment.invoiceNumber }}</span>
            </div>
            <div class="detail-item full-width">
              <label>费用说明</label>
              <span>{{ detailPayment.description || '无' }}</span>
            </div>
            <div class="detail-item">
              <label>创建时间</label>
              <span>{{ formatDateTime(detailPayment.createdAt) }}</span>
            </div>
            <div class="detail-item">
              <label>更新时间</label>
              <span>{{ formatDateTime(detailPayment.updatedAt) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '@/utils/http'

export default {
  name: 'Payments',
  data() {
    return {
      pageTitle: '费用管理',
      loading: false,
      saving: false,
      payments: [],
      filteredItems: [],
      searchText: '',
      searchInput: '',
      statusFilter: 'all',
      categoryFilter: 'all',
      sortField: 'createdAt',
      sortOrder: 'desc',
      currentPage: 1,
      pageSize: 15,
      showModal: false,
      showDetailModal: false,
      isEditing: false,
      detailPayment: null,
      form: {
        id: null,
        userId: '',
        username: '',
        address: {
          unit: '',
          building: '',
          floor: '',
          room: ''
        },
        category: '',
        amount: null,
        status: 'pending',
        dueDate: '',
        description: ''
      },
      statistics: {
        pendingCount: 0,
        paidCount: 0,
        overdueCount: 0,
        totalAmount: 0
      },
      showOverdueAlert: true,
      // 性能优化相关
      dataCache: new Map(),
      cacheTimeout: 5 * 60 * 1000, // 5分钟缓存
      lastFetchTime: null,
      isVirtualScrollEnabled: false,
      virtualScrollStart: 0,
      virtualScrollEnd: 50,
      searchDebounceTimer: null,
      // 分页优化
      isPageChanging: false,
      previousPageItems: null
    }
  },
  computed: {
    filteredCount() {
      return this.filteredItems.length
    },
    pendingCount() {
      return this.statistics.pendingCount || 0
    },
    overdueCount() {
      return this.statistics.overdueCount || 0
    },
    pagedItems() {
      if (this.isVirtualScrollEnabled) {
        // 虚拟滚动模式
        return this.filteredItems.slice(this.virtualScrollStart, this.virtualScrollEnd)
      } else {
        // 普通分页模式 - 优化性能
        const start = (this.currentPage - 1) * this.pageSize
        const end = start + this.pageSize
        const result = this.filteredItems.slice(start, end)

        // 缓存结果避免不必要的重新计算
        if (!this.isPageChanging) {
          this.previousPageItems = result
        }

        return result
      }
    },

    // 虚拟滚动相关计算属性
    virtualScrollItems() {
      if (!this.isVirtualScrollEnabled) return this.filteredItems
      return this.filteredItems.slice(
        Math.max(0, this.virtualScrollStart - 10),
        Math.min(this.filteredItems.length, this.virtualScrollEnd + 10)
      )
    },

    virtualScrollOffset() {
      return this.virtualScrollStart * 48 // 假设每行48px高度
    },
    totalPages() {
      return Math.ceil(this.filteredItems.length / this.pageSize)
    },
    visiblePages() {
      const pages = []
      const total = this.totalPages
      const current = this.currentPage

      if (total <= 7) {
        for (let i = 1; i <= total; i++) {
          pages.push(i)
        }
      } else {
        if (current <= 4) {
          for (let i = 1; i <= 5; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        } else if (current >= total - 3) {
          pages.push(1)
          pages.push('...')
          for (let i = total - 4; i <= total; i++) {
            pages.push(i)
          }
        } else {
          pages.push(1)
          pages.push('...')
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        }
      }
      return pages
    },
    isTokenValid() {
      return !!localStorage.getItem('token')
    },
    hasTodayData() {
      return this.payments.length > 0
    },
    formattedAddress() {
      if (this.detailPayment && this.detailPayment.address) {
        const addr = this.detailPayment.address
        if (typeof addr === 'object') {
          const parts = []
          if (addr.unit) parts.push(`${addr.unit}单元`)
          if (addr.building) parts.push(`${addr.building}栋`)
          if (addr.floor) parts.push(`${addr.floor}楼`)
          if (addr.room) parts.push(`${addr.room}号`)
          return parts.length > 0 ? parts.join(' ') : '未填写'
        }
        return addr || '未填写'
      }
      return '未填写'
    }
  },
  watch: {
    statusFilter() {
      this.applyFilters()
    },
    categoryFilter() {
      this.applyFilters()
    }
  },
  async mounted() {
    await this.load()
  },
  methods: {
    // 原生 debounce 实现
    debounce(func, wait) {
      let timeout
      return function executedFunction(...args) {
        const later = () => {
          clearTimeout(timeout)
          func(...args)
        }
        clearTimeout(timeout)
        timeout = setTimeout(later, wait)
      }
    },

    // 缓存管理方法
    getCacheKey() {
      return 'payments_data_' + Date.now().toString().slice(0, -3) // 按分钟缓存
    },

    isCacheValid() {
      return this.lastFetchTime && (Date.now() - this.lastFetchTime) < this.cacheTimeout
    },

    setCache(data, stats) {
      const cacheKey = this.getCacheKey()
      this.dataCache.set(cacheKey, {
        payments: data,
        statistics: stats,
        timestamp: Date.now()
      })
      this.lastFetchTime = Date.now()

      // 清理过期缓存
      this.cleanExpiredCache()
    },

    getCache() {
      const cacheKey = this.getCacheKey()
      const cached = this.dataCache.get(cacheKey)
      if (cached && (Date.now() - cached.timestamp) < this.cacheTimeout) {
        return cached
      }
      return null
    },

    cleanExpiredCache() {
      const now = Date.now()
      for (const [key, value] of this.dataCache.entries()) {
        if (now - value.timestamp > this.cacheTimeout) {
          this.dataCache.delete(key)
        }
      }
    },

    async load(force = false) {
      // 检查缓存
      if (!force && this.isCacheValid()) {
        const cached = this.getCache()
        if (cached) {
          this.payments = cached.payments
          this.statistics = cached.statistics
          this.applyFilters()
          // 确保 loading 状态被正确重置
          this.loading = false
          return
        }
      }

      this.loading = true
      try {
        const [paymentsRes, statsRes] = await Promise.all([
          http.get('/api/admin/payments'),
          http.get('/api/admin/payments/statistics')
        ])

        // 处理API响应数据
        let paymentsData = []
        if (paymentsRes.data?.data) {
          paymentsData = Array.isArray(paymentsRes.data.data) ? paymentsRes.data.data : paymentsRes.data.data || []
        } else {
          paymentsData = paymentsRes.data ? (Array.isArray(paymentsRes.data) ? paymentsRes.data : []) : []
        }

        const statsData = statsRes.data?.data || statsRes.data || {}

        // 缓存数据
        this.setCache(paymentsData, statsData)

        this.payments = paymentsData
        this.statistics = statsData

        // 启用虚拟滚动当数据量大时
        this.isVirtualScrollEnabled = this.payments.length > 100

        // 如果没有数据，显示空状态而不是模拟数据
        if (!this.payments || this.payments.length === 0) {
          this.$message?.warning('暂无费用数据')
        }

        this.applyFilters()
      } catch (error) {
        console.error('加载费用数据失败:', error)

        // 不要自动加载模拟数据，让用户看到真实的错误信息
        if (error?.response?.status === 403) {
          this.$message?.error('权限不足，请重新登录')
          // 可以在这里触发重新登录逻辑
        } else if (error?.response?.status === 401) {
          this.$message?.error('认证失败，请重新登录')
        } else {
          this.$message?.error(`加载数据失败: ${error?.response?.data?.message || error.message}`)
        }

        // 清空数据，显示空状态
        this.payments = []
        this.statistics = {}
        this.applyFilters()
      } finally {
        this.loading = false
      }
    },


    applySearchDebounced() {
      // 清除之前的定时器
      if (this.searchDebounceTimer) {
        clearTimeout(this.searchDebounceTimer)
      }

      // 设置新的定时器
      this.searchDebounceTimer = setTimeout(() => {
        this.searchText = this.searchInput
        this.applyFilters()
        this.currentPage = 1
        this.searchDebounceTimer = null
      }, 300)
    },

    applyFilters() {
      let filtered = [...this.payments]

      // 搜索过滤
      if (this.searchText) {
        const search = this.searchText.toLowerCase()
        filtered = filtered.filter(payment =>
          payment.paymentId?.toLowerCase().includes(search) ||
          payment.username?.toLowerCase().includes(search) ||
          payment.description?.toLowerCase().includes(search)
        )
      }

      // 状态过滤
      if (this.statusFilter !== 'all') {
        filtered = filtered.filter(payment => payment.status === this.statusFilter)
      }

      // 类别过滤
      if (this.categoryFilter !== 'all') {
        filtered = filtered.filter(payment => payment.category === this.categoryFilter)
      }

      // 排序
      filtered.sort((a, b) => {
        let aVal = a[this.sortField]
        let bVal = b[this.sortField]

        if (this.sortField === 'amount') {
          aVal = parseFloat(aVal) || 0
          bVal = parseFloat(bVal) || 0
        } else if (this.sortField.includes('Date') || this.sortField.includes('At')) {
          aVal = new Date(aVal || 0)
          bVal = new Date(bVal || 0)
        }

        if (aVal < bVal) return this.sortOrder === 'asc' ? -1 : 1
        if (aVal > bVal) return this.sortOrder === 'asc' ? 1 : -1
        return 0
      })

      this.filteredItems = filtered
      this.currentPage = 1
    },

    setSort(field) {
      if (this.sortField === field) {
        this.sortOrder = this.sortOrder === 'asc' ? 'desc' : 'asc'
      } else {
        this.sortField = field
        this.sortOrder = 'desc'
      }
      this.applyFilters()
    },

    sortClass(field) {
      return {
        'sortable': true,
        'sort-asc': this.sortField === field && this.sortOrder === 'asc',
        'sort-desc': this.sortField === field && this.sortOrder === 'desc'
      }
    },

    goToPage(page) {
      if (page >= 1 && page <= this.totalPages && page !== this.currentPage) {
        // 防止快速连续点击导致的卡顿
        if (this.isPageChanging) return

        this.isPageChanging = true
        this.currentPage = page

        // 使用 nextTick 确保页面更新后再重置状态
        this.$nextTick(() => {
          setTimeout(() => {
            this.isPageChanging = false
          }, 50) // 短暂延迟防止快速点击
        })
      }
    },

    openCreatePayment() {
      this.isEditing = false
      this.form = {
        id: null,
        userId: '',
        username: '',
        address: {
          unit: '',
          building: '',
          floor: '',
          room: ''
        },
        category: '',
        amount: null,
        status: 'pending',
        dueDate: '',
        description: ''
      }
      this.showModal = true
    },

    editPayment(payment) {
      this.isEditing = true
      this.form = {
        id: payment.id,
        userId: payment.userId || '',
        username: payment.username || '',
        address: payment.address || {
          unit: '',
          building: '',
          floor: '',
          room: ''
        },
        category: payment.category || '',
        amount: payment.amount || null,
        status: payment.status || 'pending',
        dueDate: this.formatDateForInput(payment.dueDate),
        description: payment.description || ''
      }
      this.showModal = true
    },

    viewPayment(payment) {
      this.detailPayment = payment
      this.showDetailModal = true
    },

    closeModal() {
      this.showModal = false
      this.isEditing = false
    },

    closeDetailModal() {
      this.showDetailModal = false
      this.detailPayment = null
    },

    async savePayment() {
      // 更全面的表单验证
      const errors = []

      if (!this.form.userId?.trim()) {
        errors.push('用户ID不能为空')
      }

      if (!this.form.category) {
        errors.push('请选择费用类别')
      }

      if (!this.form.amount || this.form.amount <= 0) {
        errors.push('请输入有效的金额')
      }

      if (this.form.amount && this.form.amount > 100000) {
        errors.push('金额不能超过100,000元')
      }

      if (this.form.dueDate && new Date(this.form.dueDate) < new Date()) {
        errors.push('应缴日期不能早于今天')
      }

      if (errors.length > 0) {
        this.$message?.error(errors.join('；'))
        return
      }

      this.saving = true
      try {
        const payload = {
          ...this.form,
          dueDate: this.form.dueDate ? new Date(this.form.dueDate).toISOString().split('T')[0] : null
        }

        // 对于创建新记录，删除id字段，让后端自动生成
        if (!this.isEditing) {
          delete payload.id
        }

        if (this.isEditing) {
          await http.put(`/api/admin/payments/${this.form.id}`, payload)
          this.$message?.success('费用更新成功')
        } else {
          await http.post('/api/admin/payments', payload)
          this.$message?.success('费用创建成功')
        }

        this.closeModal()
        await this.load()
      } catch (error) {
        console.error('保存费用失败:', error)
        console.error('错误详情:', {
          message: error.message,
          status: error.response?.status,
          statusText: error.response?.statusText,
          data: error.response?.data
        })
        this.$message?.error(`保存失败: ${error.response?.data?.message || error.message}`)
      } finally {
        this.saving = false
      }
    },

    async markAsPaid(payment) {
      try {
        await http.put(`/api/admin/payments/${payment.id}/status`, {
          status: 'paid',
          paymentMethod: 'cash'
        })
        this.$message?.success('标记为已缴费成功')
        await this.load()
      } catch (error) {
        console.error('标记缴费失败:', error)
        this.$message?.error('操作失败')
      }
    },

    async deletePayment(payment) {
      if (!confirm(`确定要删除费用记录 ${payment.paymentId} 吗？`)) {
        return
      }

      try {
        await http.delete(`/api/admin/payments/${payment.id}`)
        this.$message?.success('删除成功')
        await this.load()
      } catch (error) {
        console.error('删除费用失败:', error)
        this.$message?.error('删除失败')
      }
    },

    // 工具方法
    getCategoryLabel(category) {
      const labels = {
        water: '水费',
        electricity: '电费',
        gas: '燃气费',
        property: '物业费',
        parking: '停车费',
        other: '其他'
      }
      return labels[category] || category
    },

    getStatusLabel(status) {
      const labels = {
        pending: '待缴费',
        paid: '已缴费',
        overdue: '逾期',
        cancelled: '已取消'
      }
      return labels[status] || status
    },

    getPaymentMethodLabel(method) {
      const labels = {
        cash: '现金',
        bank: '银行卡',
        wechat: '微信',
        alipay: '支付宝',
        other: '其他'
      }
      return labels[method] || method
    },

    formatAmount(amount) {
      return parseFloat(amount || 0).toFixed(2)
    },

    formatDate(date) {
      if (!date) return '-'
      try {
        return new Date(date).toLocaleDateString('zh-CN')
      } catch {
        return '-'
      }
    },

    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      try {
        return new Date(dateTime).toLocaleString('zh-CN')
      } catch {
        return '-'
      }
    },

    formatDateForInput(date) {
      if (!date) return ''
      try {
        return new Date(date).toISOString().split('T')[0]
      } catch {
        return ''
      }
    },

    isOverdue(dueDate) {
      if (!dueDate) return false
      try {
        const due = new Date(dueDate)
        const now = new Date()
        now.setHours(0, 0, 0, 0)
        due.setHours(0, 0, 0, 0)
        return due < now
      } catch {
        return false
      }
    },

    formatAddress(address) {
      if (!address) return '未填写'

      if (typeof address === 'object') {
        const parts = []
        if (address.unit) parts.push(`${address.unit}单元`)
        if (address.building) parts.push(`${address.building}栋`)
        if (address.floor) parts.push(`${address.floor}楼`)
        if (address.room) parts.push(`${address.room}号`)
        return parts.length > 0 ? parts.join(' ') : '未填写'
      }

      return address || '未填写'
    },

    dismissOverdueAlert() {
      this.showOverdueAlert = false
    },

    // 虚拟滚动处理方法
    handleVirtualScroll(event) {
      if (!this.isVirtualScrollEnabled) return

      const scrollTop = event.target.scrollTop
      const itemHeight = 48 // 每行高度
      const containerHeight = event.target.clientHeight
      const visibleCount = Math.ceil(containerHeight / itemHeight)

      const start = Math.floor(scrollTop / itemHeight)
      const end = start + visibleCount + 10 // 多渲染一些行避免闪烁

      this.virtualScrollStart = Math.max(0, start)
      this.virtualScrollEnd = Math.min(this.filteredItems.length, end)
    },

    // 优化刷新方法
    async refresh(force = false) {
      await this.load(force)
    },


    // 组件销毁时清理定时器和资源
    beforeDestroy() {
      if (this.searchDebounceTimer) {
        clearTimeout(this.searchDebounceTimer)
      }
      this.cleanExpiredCache()

      // 清理数据引用，防止内存泄漏
      this.payments = []
      this.filteredItems = []
      this.dataCache.clear()
      this.detailPayment = null
    },

    // 添加错误边界处理
    handleError(error, context) {
      console.error(`Error in ${context}:`, error)
      this.$message?.error(`操作失败: ${error.message || '未知错误'}`)

      // 可以在这里添加错误上报逻辑
      // this.reportError(error, context)
    },

    // 添加网络状态检测
    isOnline() {
      return navigator.onLine
    },

    // 网络状态变化处理
    handleOnlineStatus() {
      if (!this.isOnline()) {
        this.$message?.warning('网络连接已断开，请检查网络连接')
      } else {
        this.$message?.success('网络连接已恢复')
      }
    }
  }
}
</script>

<style scoped>
/* CSS 变量定义 - 统一设计语言 */
.payments {
  --primary-color: #3b82f6;
  --primary-dark: #1d4ed8;
  --primary-light: #dbeafe;
  --secondary-color: #6b7280;
  --secondary-light: #f3f4f6;
  --success-color: #10b981;
  --success-light: #d1fae5;
  --warning-color: #f59e0b;
  --warning-light: #fef3c7;
  --danger-color: #ef4444;
  --danger-light: #fef2f2;
  --text-primary: #1f2937;
  --text-secondary: #6b7280;
  --text-muted: #9ca3af;
  --bg-primary: #ffffff;
  --bg-secondary: #f8fafc;
  --bg-tertiary: #f3f4f6;
  --border-color: #e5e7eb;
  --border-light: #f3f4f6;
  --shadow-sm: 0 1px 2px rgba(0, 0, 0, 0.05);
  --shadow-md: 0 4px 6px rgba(0, 0, 0, 0.07);
  --shadow-lg: 0 10px 15px rgba(0, 0, 0, 0.1);
  --shadow-xl: 0 20px 25px rgba(0, 0, 0, 0.1);
  --radius-sm: 4px;
  --radius-md: 8px;
  --radius-lg: 12px;
  --radius-xl: 16px;
  --space-xs: 0.25rem;
  --space-sm: 0.5rem;
  --space-md: 1rem;
  --space-lg: 1.5rem;
  --space-xl: 2rem;
  --space-2xl: 3rem;
}

/* 基础布局 */
.payments {
  min-height: 100vh;
  background: linear-gradient(135deg, var(--bg-secondary) 0%, #f1f5f9 100%);
  padding: var(--space-xl) var(--space-lg);
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  line-height: 1.5;
  color: var(--text-primary);
}

/* 逾期费用全局提示 */
.overdue-global-alert {
  background: linear-gradient(135deg, var(--danger-light), #fee2e2);
  border: 2px solid #fca5a5;
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-xl);
  box-shadow: var(--shadow-lg);
  animation: overdue-alert-slide-in 0.5s ease-out;
  position: relative;
  overflow: hidden;
}

.overdue-global-alert::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(239, 68, 68, 0.1), transparent);
  animation: overdue-alert-shimmer 2s ease-in-out infinite;
}

.alert-content {
  display: flex;
  align-items: center;
  gap: 1rem;
  position: relative;
  z-index: 1;
}

.alert-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  animation: alert-icon-pulse 2s ease-in-out infinite;
}

.alert-icon svg {
  width: 20px;
  height: 20px;
}

  .alert-text {
    flex: 1;
    color: #7f1d1d;
    font-weight: 600;
    font-size: 0.95rem;
    line-height: 1.4;
  }

  .alert-count {
    color: var(--danger-color);
    font-weight: 800;
    font-size: 1.1em;
    text-shadow: 0 1px 2px rgba(220, 38, 38, 0.3);
  }

.alert-close {
  background: rgba(239, 68, 68, 0.1);
  border: none;
  border-radius: 8px;
  padding: 0.5rem;
  cursor: pointer;
  color: #dc2626;
  transition: all 0.2s ease;
  flex-shrink: 0;
}

.alert-close:hover {
  background: rgba(239, 68, 68, 0.2);
  transform: scale(1.1);
}

.alert-close svg {
  width: 16px;
  height: 16px;
}

/* 页头样式 */
.page-header {
  background: var(--bg-primary);
  border-radius: var(--radius-xl);
  padding: var(--space-2xl);
  margin-bottom: var(--space-xl);
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--border-light);
}


.header-content {
  max-width: 1400px;
  margin: 0 auto;
}

.header-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 2rem;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 2rem;
  flex: 1;
}

.page-title-section {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.title-icon {
  width: 60px;
  height: 60px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.title-icon-svg {
  width: 28px;
  height: 28px;
  color: white;
}

.page-title h1 {
  font-size: 2.5rem;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 0.5rem 0;
}

.subtitle {
  color: #6b7280;
  font-size: 1rem;
  margin: 0;
}

.stats-section {
  flex-shrink: 0;
}

.stats-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 2rem;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.stats-item {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.stats-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.stats-icon-total {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
}

.stats-icon-active {
  background: linear-gradient(135deg, #10b981, #059669);
}

.stats-icon svg {
  width: 28px;
  height: 28px;
  color: white;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
}

.stats-content {
  text-align: center;
}

.stats-number {
  font-size: 2.25rem;
  font-weight: 800;
  color: #1f2937;
  line-height: 1;
  background: linear-gradient(135deg, #1f2937 0%, #374151 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.stats-label {
  font-size: 0.875rem;
  color: #6b7280;
  font-weight: 600;
  letter-spacing: 0.025em;
  text-transform: uppercase;
}

.stats-divider {
  width: 1px;
  height: 40px;
  background: #e5e7eb;
}

.header-actions {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  align-items: flex-end;
}

.quick-stats {
  display: flex;
  gap: 1.5rem;
}

.quick-stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.25rem;
}

.quick-stat-item.overdue-alert {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1), rgba(220, 38, 38, 0.05));
  border-radius: 12px;
  padding: 1rem;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.quick-stat-item.overdue-alert.has-data {
  border-color: rgba(239, 68, 68, 0.3);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.2);
  animation: overdue-alert-glow 2s ease-in-out infinite;
}

.quick-stat-label {
  font-size: 0.75rem;
  color: #6b7280;
  font-weight: 500;
}

.quick-stat-value {
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
}

.quick-stat-value.has-data {
  color: #ef4444;
  font-weight: 800;
  font-size: 1.25rem;
  text-shadow: 0 1px 2px rgba(239, 68, 68, 0.3);
  animation: overdue-value-pulse 2s ease-in-out infinite;
}

.action-buttons {
  display: flex;
  gap: 1rem;
}

/* 按钮样式 */
.btn-primary, .btn-secondary {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 8px;
  font-weight: 600;
  font-size: 0.875rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  text-decoration: none;
  white-space: nowrap;
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
  box-shadow: 0 2px 4px rgba(59, 130, 246, 0.2);
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(59, 130, 246, 0.3);
}

.btn-secondary {
  background: white;
  color: #374151;
  border: 1px solid rgba(0, 0, 0, 0.1);
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.btn-secondary:hover:not(:disabled) {
  background: #f9fafb;
  transform: translateY(-1px);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.btn-icon {
  width: 16px;
  height: 16px;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none !important;
}

/* 搜索和筛选 */
.content-container {
  max-width: 1400px;
  margin: 0 auto 2rem auto;
}

.search-filter-card {
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.9) 100%),
    radial-gradient(circle at 20% 80%, rgba(59, 130, 246, 0.05) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(16, 185, 129, 0.03) 0%, transparent 50%);
  backdrop-filter: blur(25px);
  -webkit-backdrop-filter: blur(25px);
  border-radius: 24px;
  padding: 2.5rem;
  box-shadow:
    0 20px 40px rgba(0, 0, 0, 0.12),
    0 0 0 1px rgba(255, 255, 255, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.4);
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.search-filter-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.8) 50%, transparent 100%);
}

.search-filter-card:hover {
  transform: translateY(-2px);
  box-shadow:
    0 25px 50px rgba(0, 0, 0, 0.15),
    0 0 0 1px rgba(255, 255, 255, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

.search-section {
  margin-bottom: 2rem;
}

.search-input-wrapper {
  position: relative;
  max-width: 500px;
}

.search-input {
  width: 100%;
  padding: 1.25rem 3.5rem 1.25rem 3.5rem;
  border: 2px solid rgba(229, 231, 235, 0.8);
  border-radius: 16px;
  font-size: 0.875rem;
  font-weight: 500;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 255, 255, 0.95) 100%),
    radial-gradient(circle at 50% 50%, rgba(59, 130, 246, 0.02) 0%, transparent 50%);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.search-input:focus {
  outline: none;
  border-color: rgba(59, 130, 246, 0.6);
  box-shadow:
    0 0 0 3px rgba(59, 130, 246, 0.15),
    0 8px 24px rgba(59, 130, 246, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  transform: translateY(-1px);
}

.search-input::placeholder {
  color: #9ca3af;
  font-weight: 400;
}

.search-icon {
  position: absolute;
  left: 1.25rem;
  top: 50%;
  transform: translateY(-50%);
  width: 20px;
  height: 20px;
  color: #9ca3af;
  transition: all 0.3s ease;
}

.search-input:focus + .search-icon,
.search-input:focus ~ .search-icon {
  color: #3b82f6;
  transform: translateY(-50%) scale(1.1);
}

.clear-search {
  position: absolute;
  right: 1.25rem;
  top: 50%;
  transform: translateY(-50%);
  background:
    linear-gradient(135deg, rgba(243, 244, 246, 0.8) 0%, rgba(229, 231, 235, 0.9) 100%);
  border: none;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 10px;
  color: #9ca3af;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.clear-search:hover {
  background:
    linear-gradient(135deg, rgba(229, 231, 235, 0.9) 0%, rgba(209, 213, 219, 1) 100%);
  color: #6b7280;
  transform: translateY(-50%) scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.clear-search svg {
  width: 16px;
  height: 16px;
}

.filter-section {
  display: flex;
  gap: 2rem;
  flex-wrap: wrap;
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
  padding: 1rem 1.25rem;
  border: 2px solid rgba(229, 231, 235, 0.8);
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 500;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 255, 255, 0.95) 100%),
    radial-gradient(circle at 50% 50%, rgba(16, 185, 129, 0.02) 0%, transparent 50%);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-position: right 0.75rem center;
  background-repeat: no-repeat;
  background-size: 1.5em 1.5em;
  padding-right: 3rem;
}

.filter-select:focus {
  outline: none;
  border-color: rgba(16, 185, 129, 0.6);
  box-shadow:
    0 0 0 3px rgba(16, 185, 129, 0.15),
    0 8px 24px rgba(16, 185, 129, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  transform: translateY(-1px);
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%2310b981' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
}

.filter-select:hover {
  border-color: rgba(16, 185, 129, 0.4);
  box-shadow:
    0 6px 16px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

/* 表格样式 */
.table-card {
  background: var(--bg-primary);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-color);
  overflow: hidden;
}

/* 虚拟滚动样式 */
.table-wrapper.virtual-scroll {
  max-height: 600px;
  overflow-y: auto;
  overflow-x: auto;
}

.table-wrapper.virtual-scroll table {
  margin-bottom: 0;
}

.table-wrapper {
  overflow-x: auto;
}

.modern-table {
  width: 100%;
  border-collapse: collapse;
}

.modern-table th {
  background: #f9fafb;
  padding: 1rem 1.25rem;
  text-align: left;
  font-weight: 600;
  font-size: 0.875rem;
  color: #374151;
  border-bottom: 1px solid #e5e7eb;
}

.modern-table th.sortable {
  cursor: pointer;
  user-select: none;
}

.modern-table th.sortable:hover {
  background: #f3f4f6;
}

.ico-sort {
  display: inline-block;
  width: 14px;
  height: 14px;
  margin-left: 0.75rem;
  opacity: 0.6;
  transition: all 0.3s ease;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
}

.modern-table th.sort-asc .ico-sort,
.modern-table th.sort-desc .ico-sort {
  opacity: 1;
  color: #3b82f6;
}

.modern-table th.sort-asc .ico-sort {
  transform: rotate(180deg);
}

.modern-table td {
  padding: 1rem 1.25rem;
  border-bottom: 1px solid #f3f4f6;
  vertical-align: middle;
}

.table-row:hover {
  background: #f9fafb;
}

.table-row.overdue-row {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.08), rgba(220, 38, 38, 0.05));
  border-left: 4px solid #ef4444;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.15);
  animation: overdue-pulse 3s ease-in-out infinite;
}

.table-row.overdue-row:hover {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.12), rgba(220, 38, 38, 0.08));
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.25);
}

/* 状态和类别徽章 */
.status-badge, .category-badge {
  padding: 0.25rem 0.75rem;
  border-radius: 6px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  display: inline-block;
}

.status-badge.pending {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.status-badge.paid {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.status-badge.overdue {
  background: linear-gradient(135deg, #ef4444, #dc2626);
  color: white;
}

.status-badge.cancelled {
  background: linear-gradient(135deg, #6b7280, #4b5563);
  color: white;
}

.category-badge.water {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
}

.category-badge.electricity {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.category-badge.gas {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  color: white;
}

.category-badge.property {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
}

.category-badge.parking {
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: white;
}

.category-badge.other {
  background: linear-gradient(135deg, #6b7280, #4b5563);
  color: white;
}

/* 金额和日期样式 */
.amount-cell {
  font-weight: 600;
  color: #1f2937;
}

.amount {
  font-size: 1rem;
}

/* 地址样式 */
.address-cell {
  color: #374151;
  font-size: 0.875rem;
}

.address-text {
  line-height: 1.4;
  word-break: break-word;
}

.date-cell {
  color: #6b7280;
  font-size: 0.875rem;
}

.overdue-text {
  color: #ef4444;
  font-weight: 700;
  text-shadow: 0 1px 2px rgba(239, 68, 68, 0.3);
  position: relative;
}

.overdue-text::after {
  content: '⚠️';
  position: absolute;
  right: -20px;
  top: -2px;
  font-size: 0.8em;
  animation: warning-blink 1.5s ease-in-out infinite;
}

.overdue-indicator {
  display: inline-block;
  margin-left: 0.5rem;
  padding: 0.125rem 0.375rem;
  background: linear-gradient(135deg, #fef2f2, #fee2e2);
  color: #ef4444;
  border: 2px solid #fca5a5;
  border-radius: 6px;
  font-size: 0.625rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 4px rgba(239, 68, 68, 0.2);
  animation: overdue-indicator-pulse 2s ease-in-out infinite;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 0.75rem;
}

.btn-action {
  padding: 0.5rem;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: transparent;
}

.btn-action:hover {
  background: #f3f4f6;
}

.btn-view:hover {
  background: #dbeafe;
  color: #1d4ed8;
}

.btn-edit:hover {
  background: #fef3c7;
  color: #d97706;
}

.btn-pay:hover {
  background: #d1fae5;
  color: #059669;
}

.btn-delete:hover {
  background: #fef2f2;
  color: #dc2626;
}

.btn-action svg {
  width: 18px;
  height: 18px;
  position: relative;
  z-index: 1;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
}

/* 分页 */
.pagination-wrapper {
  padding: 2rem;
  display: flex;
  justify-content: center;
}

.pagination {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.page-btn {
  padding: 0.75rem 1rem;
  border: 2px solid rgba(229, 231, 235, 0.8);
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(249, 250, 251, 1) 100%),
    radial-gradient(circle at 50% 50%, rgba(59, 130, 246, 0.02) 0%, transparent 50%);
  color: #374151;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 600;
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 0 0 1px rgba(255, 255, 255, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  position: relative;
  overflow: hidden;
}

.page-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(59, 130, 246, 0.1), transparent);
  transition: left 0.4s ease;
}

.page-btn:hover:not(:disabled)::before {
  left: 100%;
}

.page-btn:hover:not(:disabled) {
  border-color: rgba(59, 130, 246, 0.6);
  background:
    linear-gradient(135deg, rgba(219, 234, 254, 0.9) 0%, rgba(191, 219, 254, 1) 100%),
    radial-gradient(circle at 50% 50%, rgba(59, 130, 246, 0.08) 0%, transparent 50%);
  color: #1e40af;
  transform: translateY(-2px) scale(1.05);
  box-shadow:
    0 8px 20px rgba(59, 130, 246, 0.15),
    0 0 0 1px rgba(59, 130, 246, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.page-btn.active {
  background:
    linear-gradient(135deg, #3b82f6 0%, #1d4ed8 50%, #1e40af 100%),
    radial-gradient(circle at 50% 50%, rgba(255, 255, 255, 0.2) 0%, transparent 50%);
  border-color: rgba(59, 130, 246, 0.8);
  color: white;
  box-shadow:
    0 8px 24px rgba(59, 130, 246, 0.4),
    0 0 0 1px rgba(59, 130, 246, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-dots {
  padding: 0.5rem 0.75rem;
  color: #9ca3af;
}

/* 空状态 */
.empty-state {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 4rem 2rem;
  text-align: center;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.empty-icon {
  width: 80px;
  height: 80px;
  margin: 0 auto 2rem auto;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.empty-icon svg {
  width: 40px;
  height: 40px;
  color: white;
}

.empty-state h3 {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 1rem 0;
}

.empty-state p {
  color: #6b7280;
  font-size: 1rem;
  margin: 0 0 2rem 0;
}

/* 模态框 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 1rem;
}

.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.2);
  max-width: 600px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
}

.detail-modal {
  max-width: 700px;
}

.modal-header {
  padding: 2rem 2.5rem;
  border-bottom: 1px solid rgba(229, 231, 235, 0.8);
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1) 0%, transparent 100%);
}

.modal-header::before {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent 0%, rgba(255, 255, 255, 0.8) 50%, transparent 100%);
}

.modal-header h3 {
  font-size: 1.5rem;
  font-weight: 800;
  color: #1f2937;
  margin: 0;
  background: linear-gradient(135deg, #1f2937 0%, #374151 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  letter-spacing: -0.025em;
}

.modal-close {
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(249, 250, 251, 1) 100%),
    radial-gradient(circle at 50% 50%, rgba(239, 68, 68, 0.05) 0%, transparent 50%);
  border: none;
  cursor: pointer;
  padding: 0.75rem;
  border-radius: 12px;
  color: #9ca3af;
  transition: all 0.3s ease;
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.08),
    0 0 0 1px rgba(255, 255, 255, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  position: relative;
  overflow: hidden;
}

.modal-close::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(239, 68, 68, 0.1), transparent);
  transition: left 0.4s ease;
}

.modal-close:hover::before {
  left: 100%;
}

.modal-close:hover {
  background:
    linear-gradient(135deg, #fef2f2 0%, #fecaca 100%),
    radial-gradient(circle at 50% 50%, rgba(239, 68, 68, 0.1) 0%, transparent 50%);
  color: #dc2626;
  transform: scale(1.05) rotate(90deg);
  box-shadow:
    0 8px 20px rgba(239, 68, 68, 0.15),
    0 0 0 1px rgba(239, 68, 68, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
}

.modal-close svg {
  width: 20px;
  height: 20px;
  position: relative;
  z-index: 1;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
}

.modal-body {
  padding: 2rem;
}

.modal-footer {
  padding: 1.5rem 2rem;
  border-top: 1px solid #e5e7eb;
  display: flex;
  gap: 1rem;
  justify-content: flex-end;
}

/* 表单样式 */
.payment-form {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.form-row.address-row {
  grid-template-columns: 1fr 1fr 1fr 1fr;
  gap: 0.75rem;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.form-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #374151;
}

.form-input, .form-select, .form-textarea {
  padding: 1rem 1.25rem;
  border: 2px solid rgba(229, 231, 235, 0.8);
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 500;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.9) 0%, rgba(255, 255, 255, 0.95) 100%),
    radial-gradient(circle at 50% 50%, rgba(59, 130, 246, 0.02) 0%, transparent 50%);
  backdrop-filter: blur(10px);
  -webkit-backdrop-filter: blur(10px);
  transition: all 0.3s ease;
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  outline: none;
  border-color: rgba(59, 130, 246, 0.6);
  box-shadow:
    0 0 0 3px rgba(59, 130, 246, 0.15),
    0 8px 24px rgba(59, 130, 246, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  transform: translateY(-1px);
}

.form-select {
  appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-position: right 1rem center;
  background-repeat: no-repeat;
  background-size: 1.5em 1.5em;
  padding-right: 3rem;
}

.form-select:focus {
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%233b82f6' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
}

.form-textarea {
  resize: vertical;
  min-height: 80px;
}

/* 详情网格 */
.detail-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 1.5rem;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-item label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #6b7280;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.detail-item span {
  font-size: 1rem;
  color: #1f2937;
  font-weight: 500;
}

.amount-text {
  font-size: 1.25rem;
  font-weight: 700;
  color: #1f2937;
}

/* 骨架屏 */
.skeleton-table {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 2rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.skeleton-row {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr 1fr 0.8fr 0.8fr 0.8fr 1.2fr;
  gap: 1rem;
  padding: 1.5rem 0;
  border-bottom: 1px solid #f3f4f6;
}

.skeleton-row:last-child {
  border-bottom: none;
}

.sk {
  background: #f3f4f6;
  border-radius: 8px;
  animation: pulse 2s cubic-bezier(0.4, 0, 0.6, 1) infinite;
}

.sk.line {
  height: 16px;
}

.sk.w-10 { width: 60%; }
.sk.w-15 { width: 75%; }
.sk.w-18 { width: 90%; }
.sk.w-20 { width: 100%; }
.sk.w-25 { width: 85%; }
.sk.w-28 { width: 70%; }
.sk.w-30 { width: 80%; }

.sk.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.sk.badge {
  width: 60px;
  height: 24px;
  border-radius: 12px;
}

.sk.btn {
  width: 80px;
  height: 32px;
  border-radius: 8px;
}

@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: .5;
  }
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .overdue-global-alert {
    margin-bottom: 1.5rem;
    padding: 0.75rem;
  }

  .alert-content {
    gap: 0.75rem;
  }

  .alert-text {
    font-size: 0.9rem;
  }
}

@media (max-width: 1024px) {
  .header-main {
    flex-direction: column;
    gap: 1.5rem;
    align-items: stretch;
  }

  .stats-card {
    justify-content: center;
  }

  .header-actions {
    align-items: center;
  }

  .filter-section {
    flex-direction: column;
    gap: 1rem;
  }

  .form-row {
    grid-template-columns: 1fr;
  }

  .form-row.address-row {
    grid-template-columns: 1fr 1fr;
    gap: 0.75rem;
  }

  .detail-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .payments {
    padding: 1rem 0.5rem;
  }

  .page-header, .search-filter-card, .table-card, .empty-state {
    margin: 0 0 1rem 0;
    border-radius: 16px;
    padding: 1.5rem;
  }

  /* 逾期提醒优化 */
  .overdue-global-alert {
    margin-bottom: 1rem;
    padding: 0.75rem;
    border-radius: 12px;
  }

  .alert-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 0.5rem;
  }

  .alert-icon {
    width: 32px;
    height: 32px;
  }

  .alert-icon svg {
    width: 16px;
    height: 16px;
  }

  .alert-text {
    font-size: 0.85rem;
    line-height: 1.3;
  }

  .alert-close {
    position: absolute;
    top: 0.5rem;
    right: 0.5rem;
  }

  .page-title h1 {
    font-size: 2rem;
  }

  .stats-card {
    flex-direction: column;
    gap: 1rem;
  }

  .stats-divider {
    width: 100%;
    height: 1px;
  }

  .quick-stats {
    flex-direction: column;
    gap: 1rem;
    align-items: center;
  }

  .action-buttons {
    flex-direction: column;
    width: 100%;
  }

  .btn-primary, .btn-secondary {
    width: 100%;
    justify-content: center;
  }

  .modern-table {
    font-size: 0.875rem;
  }

  .modern-table th, .modern-table td {
    padding: 1rem 0.5rem;
  }

  .modern-table th:nth-child(3), .modern-table td:nth-child(3) {
    padding: 0.75rem 0.25rem;
    min-width: 120px;
  }

  .address-text {
    font-size: 0.75rem;
    line-height: 1.2;
  }

  .pagination {
    flex-wrap: wrap;
    justify-content: center;
  }

  .modal-content {
    margin: 1rem;
    max-height: calc(100vh - 2rem);
  }

  .modal-header, .modal-body, .modal-footer {
    padding: 1rem 1.5rem;
  }

  .form-row.address-row {
    grid-template-columns: 1fr;
    gap: 0.5rem;
  }
}

@media (max-width: 480px) {
  .page-title h1 {
    font-size: 1.75rem;
  }

  .title-icon {
    width: 50px;
    height: 50px;
  }

  .title-icon-svg {
    width: 24px;
    height: 24px;
  }

  .stats-number {
    font-size: 1.5rem;
  }

  /* 逾期提醒在小屏幕上的优化 */
  .overdue-global-alert {
    position: relative;
    margin: 0 -0.5rem 1rem -0.5rem;
    border-radius: 8px;
    padding: 0.5rem;
  }

  .alert-content {
    gap: 0.25rem;
  }

  .alert-icon {
    width: 24px;
    height: 24px;
    flex-shrink: 0;
  }

  .alert-icon svg {
    width: 12px;
    height: 12px;
  }

  .alert-text {
    font-size: 0.75rem;
    font-weight: 500;
  }

  .alert-count {
    font-size: 0.9em;
  }

  .alert-close {
    top: 0.25rem;
    right: 0.25rem;
  }

  .alert-close svg {
    width: 12px;
    height: 12px;
  }

  .filter-section {
    gap: 0.75rem;
  }

  .skeleton-row {
    grid-template-columns: 1fr 1fr 1fr 1fr 0.8fr 0.8fr 0.8fr 1fr;
    gap: 0.5rem;
  }

  .action-buttons {
    flex-direction: column;
    gap: 0.25rem;
  }

  .btn-action {
    padding: 0.375rem;
  }

  .btn-action svg {
    width: 14px;
    height: 14px;
  }
}

/* 指示器样式 */
.new-indicator, .alert-indicator {
  position: relative;
}

.pulse-dot {
  width: 8px;
  height: 8px;
  background: #ef4444;
  border-radius: 50%;
  animation: pulse-dot 2s infinite;
}

@keyframes pulse-dot {
  0% {
    transform: scale(0.8);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.7;
  }
  100% {
    transform: scale(0.8);
    opacity: 1;
  }
}

@keyframes overdue-pulse {
  0% {
    box-shadow: 0 2px 8px rgba(239, 68, 68, 0.15);
  }
  50% {
    box-shadow: 0 4px 16px rgba(239, 68, 68, 0.25);
  }
  100% {
    box-shadow: 0 2px 8px rgba(239, 68, 68, 0.15);
  }
}

@keyframes overdue-value-pulse {
  0% {
    transform: scale(1);
    text-shadow: 0 1px 2px rgba(239, 68, 68, 0.3);
  }
  50% {
    transform: scale(1.05);
    text-shadow: 0 2px 4px rgba(239, 68, 68, 0.5);
  }
  100% {
    transform: scale(1);
    text-shadow: 0 1px 2px rgba(239, 68, 68, 0.3);
  }
}

@keyframes overdue-alert-glow {
  0% {
    box-shadow: 0 4px 12px rgba(239, 68, 68, 0.2);
    border-color: rgba(239, 68, 68, 0.3);
  }
  50% {
    box-shadow: 0 8px 20px rgba(239, 68, 68, 0.4);
    border-color: rgba(239, 68, 68, 0.5);
  }
  100% {
    box-shadow: 0 4px 12px rgba(239, 68, 68, 0.2);
    border-color: rgba(239, 68, 68, 0.3);
  }
}

@keyframes warning-blink {
  0%, 50%, 100% {
    opacity: 1;
    transform: scale(1);
  }
  25%, 75% {
    opacity: 0.7;
    transform: scale(1.1);
  }
}

@keyframes overdue-indicator-pulse {
  0% {
    box-shadow: 0 2px 4px rgba(239, 68, 68, 0.2);
    transform: scale(1);
  }
  50% {
    box-shadow: 0 4px 8px rgba(239, 68, 68, 0.4);
    transform: scale(1.05);
  }
  100% {
    box-shadow: 0 2px 4px rgba(239, 68, 68, 0.2);
    transform: scale(1);
  }
}

@keyframes overdue-alert-slide-in {
  0% {
    opacity: 0;
    transform: translateY(-20px) scale(0.95);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@keyframes overdue-alert-shimmer {
  0% {
    left: -100%;
  }
  100% {
    left: 100%;
  }
}

@keyframes alert-icon-pulse {
  0% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0.4);
  }
  50% {
    transform: scale(1.1);
    box-shadow: 0 0 0 8px rgba(239, 68, 68, 0);
  }
  100% {
    transform: scale(1);
    box-shadow: 0 0 0 0 rgba(239, 68, 68, 0);
  }
}

.token-expired .quick-stat-value {
  color: #ef4444;
}

/* 列表动画 */
.list-enter-active, .list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from {
  opacity: 0;
  transform: translateY(-10px);
}

.list-leave-to {
  opacity: 0;
  transform: translateY(10px);
}

.list-move {
  transition: transform 0.3s ease;
}

/* 渐变文本效果 */
.gradient-text {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

</style>

