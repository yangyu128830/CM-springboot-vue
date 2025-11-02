<template>
  <div class="activity-page activity-mobile-container" @click="closeExportDropdown">
    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="$router.push('/chatbox')" title="退出">退出</button>

      <!-- 顶部栏 -->
      <header class="activity-header">
        <button class="back-btn" @click="goBack" title="返回"><i class="icon-arrow"></i></button>
        <span class="header-title">社区缴费</span>
        <!-- 网络状态指示器 -->
        <div class="network-status" :class="{ 'offline': !isOnline, 'error': networkError }">
          <span class="status-dot" :class="{ 'online': isOnline && !networkError, 'offline': !isOnline, 'error': networkError }"></span>
          <span class="status-text">{{ isOnline ? (networkError ? '服务器异常' : '在线') : '离线' }}</span>
        </div>
      </header>

      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">社区缴费</h1>
        <img src="@/assets/logo.jpg" alt="logo" class="activity-logo-title" />
      </div>
    </div>

    <!-- 统计信息 -->
    <section class="statistics-section" v-if="statistics" style="animation: fadeInUp 0.6s ease-out 0.2s both">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon pending">⏳</div>
          <div class="stat-content">
            <div class="stat-number">{{ statistics.pendingCount }}</div>
            <div class="stat-label">待缴费</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon overdue" :class="{ 'has-overdue': statistics.overdueCount > 0 }">
            <span v-if="statistics.overdueCount > 0" class="warning-indicator">⚠️</span>
            📅
          </div>
          <div class="stat-content">
            <div class="stat-number">{{ statistics.overdueCount }}</div>
            <div class="stat-label">逾期</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon paid">✅</div>
          <div class="stat-content">
            <div class="stat-number">{{ statistics.paidCount }}</div>
            <div class="stat-label">已缴费</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon amount">💰</div>
          <div class="stat-content">
            <div class="stat-number">¥{{ formatAmount(statistics.totalPendingAmount) }}</div>
            <div class="stat-label">待缴金额</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 数据可视化图表 -->
    <section class="chart-section" v-if="statistics" style="animation: fadeInUp 0.6s ease-out 0.3s both">
      <div class="chart-container">
        <div class="chart-header">
          <h3>缴费概览</h3>
          <div class="chart-toggle">
            <button
              class="chart-type-btn"
              :class="{ active: chartType === 'pie' }"
              @click="chartType = 'pie'">
              🥧 饼图
            </button>
            <button
              class="chart-type-btn"
              :class="{ active: chartType === 'bar' }"
              @click="chartType = 'bar'">
              📊 柱状图
            </button>
          </div>
        </div>

        <!-- 饼图 -->
        <div v-if="chartType === 'pie'" class="pie-chart-container">
          <div class="pie-chart">
            <div
              v-for="(segment, index) in chartData"
              :key="segment.label"
              class="pie-segment"
              :style="getPieSegmentStyle(segment, index)">
              <div class="segment-tooltip">
                {{ segment.label }}: {{ segment.value }} ({{ segment.percentage }}%)
              </div>
            </div>
            <div class="pie-center">
              <div class="total-amount">¥{{ formatAmount(statistics.totalPendingAmount) }}</div>
              <div class="total-label">待缴总额</div>
            </div>
          </div>
        </div>

        <!-- 柱状图 -->
        <div v-else class="bar-chart-container">
          <div class="bar-chart">
            <div
              v-for="segment in chartData"
              :key="segment.label"
              class="bar-item">
              <div class="bar-label">{{ segment.label }}</div>
              <div class="bar-wrapper">
                <div
                  class="bar-fill"
                  :style="getBarStyle(segment)">
                  <span class="bar-value">{{ segment.value }}</span>
                </div>
              </div>
              <div class="bar-percentage">{{ segment.percentage }}%</div>
            </div>
          </div>
        </div>

        <!-- 图表图例 -->
        <div class="chart-legend">
          <div
            v-for="segment in chartData"
            :key="segment.label"
            class="legend-item">
            <div
              class="legend-color"
              :style="{ backgroundColor: segment.color }"></div>
            <span class="legend-text">{{ segment.label }}</span>
            <span class="legend-value">{{ segment.value }}</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 标签页切换 -->
    <section class="tab-section" style="animation: fadeInUp 0.6s ease-out 0.4s both">
      <div class="tab-buttons">
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'pending' }"
          @click="switchTab('pending')">
          待缴费
        </button>
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'overdue' }"
          @click="switchTab('overdue')">
          逾期账单
        </button>
        <button
          class="tab-btn"
          :class="{ active: activeTab === 'history' }"
          @click="switchTab('history')">
          缴费记录
        </button>
      </div>
    </section>

    <!-- 搜索和筛选区域 -->
    <section class="search-filter-section" v-if="currentPayments && currentPayments.length > 0" style="animation: fadeInUp 0.4s ease-out 0.5s both">
      <div class="search-filter-container">
        <!-- 紧凑的搜索和筛选栏 -->
        <div class="compact-search-filter">
          <!-- 搜索框 -->
          <div class="search-box">
            <input
              type="text"
              v-model="searchQuery"
              placeholder="🔍 搜索..."
              class="search-input"
              @input="onSearchInput"
            />
            <button v-if="searchQuery" class="clear-search" @click="clearSearch">×</button>
          </div>

          <!-- 紧凑筛选选项 -->
          <div class="compact-filters">
            <select v-model="filterCategory" class="filter-select compact" @change="applyFilters">
              <option value="">类型</option>
              <option value="water">水费</option>
              <option value="electricity">电费</option>
              <option value="gas">燃气费</option>
              <option value="property">物业费</option>
              <option value="parking">停车费</option>
              <option value="other">其他</option>
            </select>

            <select v-model="filterAmountRange" class="filter-select compact" @change="applyFilters">
              <option value="">金额</option>
              <option value="0-100">¥0-100</option>
              <option value="100-500">¥100-500</option>
              <option value="500-1000">¥500-1000</option>
              <option value="1000+">¥1000+</option>
            </select>

            <select v-model="sortBy" class="filter-select compact" @change="applySort">
              <option value="dueDate">期限</option>
              <option value="amount">金额</option>
              <option value="createTime">时间</option>
            </select>
          </div>

          <!-- 操作按钮组 -->
          <div class="action-buttons">
            <button class="action-btn refresh-btn" @click="refreshData" :disabled="refreshing" title="刷新数据">
              <span v-if="refreshing" class="loading-spinner small"></span>
              {{ refreshing ? '' : '🔄' }}
            </button>
            <div class="export-dropdown">
              <button class="action-btn export-btn" @click="toggleExportDropdown" title="导出数据">
                📊
              </button>
              <div v-if="showExportDropdown" class="export-options compact">
                <button @click="exportToExcel" :disabled="exporting">📄 Excel</button>
                <button @click="exportToPDF" :disabled="exporting">📋 PDF</button>
                <button @click="exportToCSV" :disabled="exporting">📊 CSV</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 筛选结果统计 - 更紧凑 -->
        <div class="filter-results compact" v-if="filteredCount !== currentPayments.length">
          <span class="filter-text">{{ filteredCount }}/{{ currentPayments.length }}</span>
          <button v-if="hasFilters" class="clear-filters-btn" @click="clearAllFilters" title="清除筛选">✕</button>
        </div>
      </div>
    </section>

    <!-- 缴费列表 -->
    <section class="payment-list-section">
      <!-- 网络错误状态 -->
      <div v-if="networkError && !loading" class="network-error-state">
        <div class="error-icon">⚠️</div>
        <h3>网络连接异常</h3>
        <p>{{ isOnline ? '服务器暂时不可用' : '网络连接已断开' }}</p>
        <div class="error-actions">
          <button @click="showRetryDialog" class="retry-btn" :disabled="!isOnline">
            <span v-if="retryCount > 0" class="loading-spinner small"></span>
            重试连接
          </button>
          <button @click="refreshData" class="refresh-btn">手动刷新</button>
        </div>
      </div>

      <!-- 加载状态 -->
      <div v-else-if="loading" class="loading-state">
        <div class="loading-spinner"></div>
        <!-- 进度条 -->
        <div class="loading-progress">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: loadingProgress + '%' }"></div>
          </div>
          <div class="progress-text">{{ loadingProgress }}%</div>
        </div>
        <p>{{ loadingText }}</p>
      </div>

      <!-- 空状态 -->
      <div v-else-if="!currentPayments || currentPayments.length === 0" class="empty-state">
        <div class="empty-icon">📄</div>
        <h3>{{ getEmptyMessage() }}</h3>
        <p>{{ getEmptyDescription() }}</p>
      </div>

      <!-- 缴费列表 -->
      <div v-else class="payment-list" style="animation: fadeInUp 0.6s ease-out 0.8s both">
        <div class="payment-item"
             v-for="payment in filteredPayments"
             :key="payment.id"
             :class="{ 'overdue-item': isOverdue(payment.dueDate) }">

          <div class="payment-header">
            <div class="payment-category">
              <span class="category-badge" :class="payment.category">
                {{ getCategoryLabel(payment.category) }}
              </span>
              <span class="payment-id">#{{ payment.paymentId }}</span>
            </div>
            <div class="payment-status">
              <span class="status-badge" :class="payment.status">
                {{ getStatusLabel(payment.status) }}
              </span>
            </div>
          </div>

          <div class="payment-body">
            <div class="payment-info">
              <div class="payment-amount">¥{{ formatAmount(payment.amount) }}</div>
              <div class="payment-address">{{ formatAddress(payment.address) }}</div>
              <div class="payment-due-date" :class="{ 'overdue-text': isOverdue(payment.dueDate) }">
                应缴日期: {{ formatDate(payment.dueDate) }}
                <span v-if="isOverdue(payment.dueDate)" class="overdue-indicator">逾期</span>
              </div>
              <div v-if="payment.description" class="payment-desc">
                {{ payment.description }}
              </div>
            </div>
          </div>

          <div class="payment-actions">
            <button
              v-if="activeTab !== 'history'"
              class="pay-btn"
              @click="payBill(payment)"
              :disabled="payingPaymentId === payment.id">
              <span v-if="payingPaymentId === payment.id" class="loading-spinner small"></span>
              {{ payingPaymentId === payment.id ? '支付中...' : '立即缴费' }}
            </button>
            <button class="detail-btn" @click="viewPaymentDetail(payment)">
              查看详情
            </button>
          </div>
        </div>
      </div>

      <!-- 批量操作 -->
      <div v-if="activeTab === 'pending' && filteredPayments && filteredPayments.length > 1" class="batch-actions">
        <button class="batch-pay-btn" @click="batchPay" :disabled="batchPaying">
          <span v-if="batchPaying" class="loading-spinner small"></span>
          批量缴费 ({{ filteredPayments.length }}笔)
        </button>
      </div>
    </section>

    <!-- 缴费详情模态框 -->
    <div v-if="showDetailModal" class="modal-overlay" @click="closeDetailModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>缴费详情</h3>
          <button class="modal-close" @click="closeDetailModal">×</button>
        </div>
        <div class="modal-body" v-if="detailPayment">
          <div class="detail-grid">
            <div class="detail-item">
              <label>费用编号</label>
              <span>{{ detailPayment.paymentId }}</span>
            </div>
            <div class="detail-item">
              <label>费用类型</label>
              <span>{{ getCategoryLabel(detailPayment.category) }}</span>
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
            <div class="detail-item">
              <label>住址</label>
              <span>{{ formatAddress(detailPayment.address) }}</span>
            </div>
            <div class="detail-item full-width" v-if="detailPayment.description">
              <label>费用说明</label>
              <span>{{ detailPayment.description }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import http from '@/utils/http';
import { ElMessage, ElMessageBox } from 'element-plus';

const router = useRouter();

// 响应式数据
const loading = ref(false);
const statistics = ref(null);
const activeTab = ref('pending');
const pendingPayments = ref([]);
const overduePayments = ref([]);
const historyPayments = ref([]);
const showDetailModal = ref(false);
const detailPayment = ref(null);
const payingPaymentId = ref(null);
const batchPaying = ref(false);

// 搜索和筛选数据
const searchQuery = ref('');
const filterCategory = ref('');
const filterAmountRange = ref('');
const sortBy = ref('dueDate');
const sortOrder = ref('asc'); // asc 或 desc
const refreshing = ref(false);

// 导出相关数据
const showExportDropdown = ref(false);
const exporting = ref(false);

// 错误处理相关数据
const networkError = ref(false);
const retryCount = ref(0);
const maxRetries = 3;
const isOnline = ref(navigator.onLine);
const lastError = ref(null);

// 图表相关数据
const chartType = ref('pie'); // 'pie' 或 'bar'

// 进度条相关数据
const loadingProgress = ref(0);
const loadingText = ref('加载中...');

// 缓存原始数据
const originalPendingPayments = ref([]);
const originalOverduePayments = ref([]);
const originalHistoryPayments = ref([]);

// 计算属性
const currentPayments = computed(() => {
  switch (activeTab.value) {
    case 'pending':
      return pendingPayments.value;
    case 'overdue':
      return overduePayments.value;
    case 'history':
      return historyPayments.value;
    default:
      return [];
  }
});

// 筛选和排序后的数据
const filteredPayments = computed(() => {
  let data = [...currentPayments.value];

  // 搜索过滤
  if (searchQuery.value.trim()) {
    const query = searchQuery.value.toLowerCase().trim();
    data = data.filter(payment => {
      return (
        payment.paymentId?.toLowerCase().includes(query) ||
        payment.category?.toLowerCase().includes(query) ||
        getCategoryLabel(payment.category)?.toLowerCase().includes(query) ||
        formatAddress(payment.address)?.toLowerCase().includes(query) ||
        payment.description?.toLowerCase().includes(query)
      );
    });
  }

  // 类别过滤
  if (filterCategory.value) {
    data = data.filter(payment => payment.category === filterCategory.value);
  }

  // 金额范围过滤
  if (filterAmountRange.value) {
    data = data.filter(payment => {
      const amount = parseFloat(payment.amount || 0);
      switch (filterAmountRange.value) {
        case '0-100':
          return amount >= 0 && amount <= 100;
        case '100-500':
          return amount > 100 && amount <= 500;
        case '500-1000':
          return amount > 500 && amount <= 1000;
        case '1000+':
          return amount > 1000;
        default:
          return true;
      }
    });
  }

  // 排序
  data.sort((a, b) => {
    let aValue, bValue;

    switch (sortBy.value) {
      case 'amount':
        aValue = parseFloat(a.amount || 0);
        bValue = parseFloat(b.amount || 0);
        break;
      case 'dueDate':
        aValue = new Date(a.dueDate || 0);
        bValue = new Date(b.dueDate || 0);
        break;
      case 'createTime':
        aValue = new Date(a.createTime || a.dueDate || 0);
        bValue = new Date(b.createTime || b.dueDate || 0);
        break;
      default:
        return 0;
    }

    if (sortOrder.value === 'asc') {
      return aValue > bValue ? 1 : -1;
    } else {
      return aValue < bValue ? 1 : -1;
    }
  });

  return data;
});

// 筛选结果统计
const filteredCount = computed(() => filteredPayments.value.length);

// 是否有筛选条件
const hasFilters = computed(() => {
  return !!(searchQuery.value || filterCategory.value || filterAmountRange.value);
});

// 图表数据
const chartData = computed(() => {
  if (!statistics.value) return [];

  const total = statistics.value.pendingCount + statistics.value.overdueCount + statistics.value.paidCount;
  if (total === 0) return [];

  return [
    {
      label: '待缴费',
      value: statistics.value.pendingCount,
      percentage: Math.round((statistics.value.pendingCount / total) * 100),
      color: '#fbbf24',
      amount: statistics.value.totalPendingAmount || 0
    },
    {
      label: '逾期账单',
      value: statistics.value.overdueCount,
      percentage: Math.round((statistics.value.overdueCount / total) * 100),
      color: '#ef4444',
      amount: 0
    },
    {
      label: '已缴费',
      value: statistics.value.paidCount,
      percentage: Math.round((statistics.value.paidCount / total) * 100),
      color: '#10b981',
      amount: 0
    }
  ].filter(item => item.value > 0);
});

// 工具方法
const goBack = () => {
  window.history.back();
};

// 自定义提示信息方法 - 在容器内显示
const showCustomMessage = (message, type = 'info') => {
  // 移除现有的自定义消息
  const existingMessage = document.querySelector('.custom-message');
  if (existingMessage) {
    existingMessage.remove();
  }

  // 创建自定义消息元素
  const messageEl = document.createElement('div');
  messageEl.className = `custom-message custom-message-${type}`;

  // 设置消息内容和样式
  messageEl.innerHTML = `
    <div class="custom-message-content">
      <span class="custom-message-icon">${type === 'success' ? '✅' : type === 'error' ? '❌' : 'ℹ️'}</span>
      <span class="custom-message-text">${message}</span>
    </div>
  `;

  // 添加到页面容器中
  const container = document.querySelector('.activity-page.activity-mobile-container');
  if (container) {
    container.appendChild(messageEl);

    // 自动移除消息
    setTimeout(() => {
      if (messageEl.parentNode) {
        messageEl.remove();
      }
    }, 3000);
  }
};

const formatAmount = (amount) => {
  return parseFloat(amount || 0).toFixed(2);
};

const formatDate = (date) => {
  if (!date) return '未设置';
  try {
    return new Date(date).toLocaleDateString('zh-CN');
  } catch {
    return '无效日期';
  }
};

const formatDateTime = (dateTime) => {
  if (!dateTime) return '未设置';
  try {
    return new Date(dateTime).toLocaleString('zh-CN');
  } catch {
    return '无效日期';
  }
};

const isOverdue = (dueDate) => {
  if (!dueDate) return false;
  try {
    const due = new Date(dueDate);
    const now = new Date();
    now.setHours(0, 0, 0, 0);
    due.setHours(0, 0, 0, 0);
    return due < now;
  } catch {
    return false;
  }
};

const formatAddress = (address) => {
  if (!address) return '未填写';
  if (typeof address === 'string') return address;

  const parts = [];
  if (address.unit) parts.push(`${address.unit}单元`);
  if (address.building) parts.push(`${address.building}栋`);
  if (address.floor) parts.push(`${address.floor}楼`);
  if (address.room) parts.push(`${address.room}号`);

  return parts.length > 0 ? parts.join(' ') : '未填写';
};

const getCategoryLabel = (category) => {
  const labels = {
    water: '水费',
    electricity: '电费',
    gas: '燃气费',
    property: '物业费',
    parking: '停车费',
    other: '其他'
  };
  return labels[category] || category;
};

const getStatusLabel = (status) => {
  const labels = {
    pending: '待缴费',
    paid: '已缴费',
    overdue: '逾期',
    cancelled: '已取消'
  };
  return labels[status] || status;
};

const getPaymentMethodLabel = (method) => {
  const labels = {
    cash: '现金',
    bank: '银行卡',
    wechat: '微信',
    alipay: '支付宝',
    online: '在线支付',
    other: '其他'
  };
  return labels[method] || method;
};

const getEmptyMessage = () => {
  switch (activeTab.value) {
    case 'pending':
      return '暂无待缴费账单';
    case 'overdue':
      return '暂无逾期账单';
    case 'history':
      return '暂无缴费记录';
    default:
      return '暂无数据';
  }
};

const getEmptyDescription = () => {
  switch (activeTab.value) {
    case 'pending':
      return '您的所有账单都已缴清，保持良好记录！';
    case 'overdue':
      return '太好了，没有逾期账单需要处理';
    case 'history':
      return '还没有缴费记录，快去缴费吧';
    default:
      return '暂无相关数据';
  }
};

// 图表样式方法
const getPieSegmentStyle = (segment, index) => {
  const data = chartData.value;
  let startAngle = 0;

  // 计算起始角度
  for (let i = 0; i < index; i++) {
    startAngle += (data[i].percentage / 100) * 360;
  }

  const angle = (segment.percentage / 100) * 360;

  return {
    background: `conic-gradient(${segment.color} ${startAngle}deg ${startAngle + angle}deg, transparent ${startAngle + angle}deg)`,
    transform: `rotate(${startAngle}deg)`
  };
};

const getBarStyle = (segment) => {
  const maxValue = Math.max(...chartData.value.map(d => d.value));
  const percentage = (segment.value / maxValue) * 100;

  return {
    width: `${percentage}%`,
    backgroundColor: segment.color,
    animation: `barGrow 1.5s ease-out ${Math.random() * 0.5}s both`
  };
};

// API调用方法
const loadStatistics = async () => {
  try {
    const response = await http.get('/api/user/payments/statistics');
    if (response.data && response.data.code === 0) {
      statistics.value = response.data.data;
      networkError.value = false; // 成功时清除网络错误状态
    } else {
      throw new Error(response.data?.message || '加载统计信息失败');
    }
  } catch (error) {
    handleApiError(error, '加载统计信息');
    throw error; // 重新抛出错误供调用方处理
  }
};

const loadPayments = async () => {
  loading.value = true;
  loadingProgress.value = 0;
  loadingText.value = '正在连接服务器...';

  try {
    // 模拟进度更新
    const progressInterval = setInterval(() => {
      if (loadingProgress.value < 80) {
        loadingProgress.value += Math.random() * 15;
        if (loadingProgress.value < 30) {
          loadingText.value = '正在连接服务器...';
        } else if (loadingProgress.value < 60) {
          loadingText.value = '正在加载数据...';
        } else {
          loadingText.value = '正在处理数据...';
        }
      }
    }, 200);

    // 并行加载不同状态的账单
    const [pendingRes, overdueRes, historyRes] = await Promise.all([
      http.get('/api/user/payments/pending'),
      http.get('/api/user/payments/overdue'),
      http.get('/api/user/payments/history')
    ]);

    clearInterval(progressInterval);
    loadingProgress.value = 90;
    loadingText.value = '数据加载完成';

    // 处理待缴费数据
    if (pendingRes.data && pendingRes.data.code === 0) {
      const pendingData = pendingRes.data.data || [];
      pendingPayments.value = pendingData;
      originalPendingPayments.value = [...pendingData]; // 缓存原始数据
    } else {
      throw new Error(pendingRes.data?.message || '加载待缴费数据失败');
    }

    // 处理逾期数据
    if (overdueRes.data && overdueRes.data.code === 0) {
      const overdueData = overdueRes.data.data || [];
      overduePayments.value = overdueData;
      originalOverduePayments.value = [...overdueData]; // 缓存原始数据
    } else {
      throw new Error(overdueRes.data?.message || '加载逾期数据失败');
    }

    // 处理历史数据
    if (historyRes.data && historyRes.data.code === 0) {
      const historyData = historyRes.data.data || [];
      historyPayments.value = historyData;
      originalHistoryPayments.value = [...historyData]; // 缓存原始数据
    } else {
      throw new Error(historyRes.data?.message || '加载历史数据失败');
    }

    networkError.value = false; // 成功时清除网络错误状态

    // 完成进度
    setTimeout(() => {
      loadingProgress.value = 100;
      loadingText.value = '加载完成！';
    }, 200);

  } catch (error) {
    handleApiError(error, '加载缴费数据');
    throw error; // 重新抛出错误供调用方处理
  } finally {
    // 延迟隐藏加载状态，让用户看到完成状态
    setTimeout(() => {
      loading.value = false;
      loadingProgress.value = 0;
      loadingText.value = '加载中...';
    }, 800);
  }
};

// 交互方法
const switchTab = (tab) => {
  activeTab.value = tab;
  // 切换标签页时清除搜索和筛选状态
  searchQuery.value = '';
  filterCategory.value = '';
  filterAmountRange.value = '';
  sortBy.value = 'dueDate';
  sortOrder.value = 'asc';
};

// 搜索和筛选方法
const onSearchInput = () => {
  // 搜索时自动应用筛选
  applyFilters();
};

const clearSearch = () => {
  searchQuery.value = '';
  applyFilters();
};

const applyFilters = () => {
  // 筛选逻辑在计算属性中处理，这里可以添加额外的逻辑
};

const applySort = () => {
  // 排序逻辑在计算属性中处理
  // 可以在这里添加切换排序顺序的逻辑
  if (sortBy.value === 'amount' || sortBy.value === 'dueDate') {
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc';
  }
};

const clearAllFilters = () => {
  searchQuery.value = '';
  filterCategory.value = '';
  filterAmountRange.value = '';
  sortBy.value = 'dueDate';
  sortOrder.value = 'asc';
};

const refreshData = async () => {
  refreshing.value = true;
  try {
    await Promise.all([
      loadStatistics(),
      loadPayments()
    ]);
    // 使用自定义的容器内提示信息
    showCustomMessage('数据已刷新', 'success');
  } catch (error) {
    console.error('刷新数据失败:', error);
    showCustomMessage('刷新失败，请稍后重试', 'error');
  } finally {
    refreshing.value = false;
  }
};

// 导出相关方法
const toggleExportDropdown = () => {
  showExportDropdown.value = !showExportDropdown.value;
};

// 点击其他地方关闭下拉菜单
const closeExportDropdown = () => {
  showExportDropdown.value = false;
};

const exportToExcel = async () => {
  if (!filteredPayments.value || filteredPayments.value.length === 0) {
    showCustomMessage('没有数据可导出', 'error');
    return;
  }

  exporting.value = true;
  closeExportDropdown();

  try {
    // 动态导入xlsx库
    const XLSX = await import('xlsx');

    // 准备导出数据
    const exportData = filteredPayments.value.map(payment => ({
      '缴费编号': payment.paymentId,
      '费用类型': getCategoryLabel(payment.category),
      '金额(元)': parseFloat(payment.amount || 0),
      '应缴日期': formatDate(payment.dueDate),
      '缴费日期': payment.paymentDate ? formatDateTime(payment.paymentDate) : '未缴费',
      '状态': getStatusLabel(payment.status),
      '住址': formatAddress(payment.address),
      '缴费方式': payment.paymentMethod ? getPaymentMethodLabel(payment.paymentMethod) : '未缴费',
      '备注': payment.description || ''
    }));

    // 创建工作簿
    const ws = XLSX.utils.json_to_sheet(exportData);
    const wb = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(wb, ws, '缴费记录');

    // 设置列宽
    const colWidths = [
      { wch: 15 }, // 缴费编号
      { wch: 10 }, // 费用类型
      { wch: 12 }, // 金额
      { wch: 12 }, // 应缴日期
      { wch: 18 }, // 缴费日期
      { wch: 8 },  // 状态
      { wch: 20 }, // 住址
      { wch: 10 }, // 缴费方式
      { wch: 20 }  // 备注
    ];
    ws['!cols'] = colWidths;

    // 生成文件名
    const fileName = `缴费记录_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')}.xlsx`;

    // 保存文件
    XLSX.writeFile(wb, fileName);
    showCustomMessage('Excel文件导出成功', 'success');
  } catch (error) {
    console.error('导出Excel失败:', error);
    showCustomMessage('导出Excel失败，请稍后重试', 'error');
  } finally {
    exporting.value = false;
  }
};

const exportToPDF = async () => {
  if (!filteredPayments.value || filteredPayments.value.length === 0) {
    showCustomMessage('没有数据可导出', 'error');
    return;
  }

  exporting.value = true;
  closeExportDropdown();

  try {
    // 动态导入jspdf和html2canvas
    const { jsPDF } = await import('jspdf');
    const html2canvas = await import('html2canvas');

    // 创建PDF文档
    const doc = new jsPDF();

    // 添加标题
    doc.setFontSize(18);
    doc.text('社区缴费记录', 20, 20);

    // 添加导出信息
    doc.setFontSize(12);
    doc.text(`导出时间: ${new Date().toLocaleString('zh-CN')}`, 20, 35);
    doc.text(`记录数量: ${filteredPayments.value.length}`, 20, 45);

    // 准备表格数据
    let yPosition = 60;
    const lineHeight = 8;
    const pageHeight = doc.internal.pageSize.height;

    // 表头
    doc.setFontSize(10);
    doc.text('编号', 20, yPosition);
    doc.text('类型', 45, yPosition);
    doc.text('金额', 70, yPosition);
    doc.text('应缴日期', 90, yPosition);
    doc.text('状态', 130, yPosition);
    doc.text('住址', 150, yPosition);

    yPosition += lineHeight;

    // 绘制表头分隔线
    doc.line(20, yPosition, 190, yPosition);
    yPosition += lineHeight;

    // 添加数据行
    filteredPayments.value.forEach((payment, index) => {
      if (yPosition > pageHeight - 20) {
        doc.addPage();
        yPosition = 20;
      }

      doc.text(payment.paymentId.substring(0, 8) + '...', 20, yPosition);
      doc.text(getCategoryLabel(payment.category), 45, yPosition);
      doc.text(`¥${formatAmount(payment.amount)}`, 70, yPosition);
      doc.text(formatDate(payment.dueDate), 90, yPosition);
      doc.text(getStatusLabel(payment.status), 130, yPosition);
      doc.text(formatAddress(payment.address).substring(0, 15) + '...', 150, yPosition);

      yPosition += lineHeight;
    });

    // 生成文件名
    const fileName = `缴费记录_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')}.pdf`;

    // 保存文件
    doc.save(fileName);
    showCustomMessage('PDF文件导出成功', 'success');
  } catch (error) {
    console.error('导出PDF失败:', error);
    showCustomMessage('导出PDF失败，请稍后重试', 'error');
  } finally {
    exporting.value = false;
  }
};

const exportToCSV = async () => {
  if (!filteredPayments.value || filteredPayments.value.length === 0) {
    showCustomMessage('没有数据可导出', 'error');
    return;
  }

  exporting.value = true;
  closeExportDropdown();

  try {
    // 准备CSV数据
    const headers = [
      '缴费编号',
      '费用类型',
      '金额(元)',
      '应缴日期',
      '缴费日期',
      '状态',
      '住址',
      '缴费方式',
      '备注'
    ];

    const csvData = filteredPayments.value.map(payment => [
      payment.paymentId,
      getCategoryLabel(payment.category),
      parseFloat(payment.amount || 0),
      formatDate(payment.dueDate),
      payment.paymentDate ? formatDateTime(payment.paymentDate) : '未缴费',
      getStatusLabel(payment.status),
      `"${formatAddress(payment.address)}"`,
      payment.paymentMethod ? getPaymentMethodLabel(payment.paymentMethod) : '未缴费',
      `"${payment.description || ''}"`
    ]);

    // 转换为CSV字符串
    const csvContent = [
      headers.join(','),
      ...csvData.map(row => row.join(','))
    ].join('\n');

    // 创建Blob并下载
    const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
    const link = document.createElement('a');
    const url = URL.createObjectURL(blob);

    link.setAttribute('href', url);
    link.setAttribute('download', `缴费记录_${new Date().toLocaleDateString('zh-CN').replace(/\//g, '-')}.csv`);
    link.style.visibility = 'hidden';

    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    showCustomMessage('CSV文件导出成功', 'success');
  } catch (error) {
    console.error('导出CSV失败:', error);
    showCustomMessage('导出CSV失败，请稍后重试', 'error');
  } finally {
    exporting.value = false;
  }
};

const viewPaymentDetail = (payment) => {
  detailPayment.value = payment;
  showDetailModal.value = true;
};

const closeDetailModal = () => {
  showDetailModal.value = false;
  detailPayment.value = null;
};

const payBill = async (payment) => {
  try {
    const confirm = await ElMessageBox.confirm(
      `确认缴费 ¥${formatAmount(payment.amount)} 吗？\n费用类型: ${getCategoryLabel(payment.category)}\n费用编号: ${payment.paymentId}`,
      '确认缴费',
      {
        confirmButtonText: '确认缴费',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    if (confirm) {
      payingPaymentId.value = payment.id;

      const response = await http.put(`/api/user/payments/${payment.id}/pay`, {
        paymentMethod: 'online'
      });

      if (response.data && response.data.code === 0) {
        showCustomMessage('缴费成功！', 'success');
        await loadPayments();
        await loadStatistics();
      } else {
        throw new Error(response.data?.message || '缴费失败');
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      handleApiError(error, '缴费');
    }
  } finally {
    payingPaymentId.value = null;
  }
};

const batchPay = async () => {
  if (!filteredPayments.value || filteredPayments.value.length === 0) {
    ElMessage.warning('没有可缴费的账单');
    return;
  }

  const totalAmount = filteredPayments.value.reduce((sum, payment) =>
    sum + parseFloat(payment.amount || 0), 0
  );

  // 如果有筛选条件，显示额外提示
  const filterWarning = hasFilters.value ? '\n注意：将只对筛选结果中的账单进行缴费' : '';

  try {
    const confirm = await ElMessageBox.confirm(
      `确认批量缴费 ${filteredPayments.value.length} 笔账单吗？\n总金额: ¥${formatAmount(totalAmount)}${filterWarning}`,
      '批量缴费确认',
      {
        confirmButtonText: '确认缴费',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );

    if (confirm) {
      batchPaying.value = true;

      const paymentIds = filteredPayments.value.map(payment => payment.id);
      const response = await http.put('/api/user/payments/batch-pay', {
        paymentIds,
        paymentMethod: 'online'
      });

      if (response.data && response.data.code === 0) {
        ElMessage.success(`成功缴费 ${response.data.data} 笔账单！`);
        await loadPayments();
        await loadStatistics();
      } else {
        throw new Error(response.data?.message || '批量缴费失败');
      }
    }
  } catch (error) {
    if (error !== 'cancel') {
      handleApiError(error, '批量缴费');
    }
  } finally {
    batchPaying.value = false;
  }
};

// 网络状态监听
const updateOnlineStatus = () => {
  isOnline.value = navigator.onLine;
  if (isOnline.value && networkError.value) {
    // 重新连接时自动重试
    retryLoadData();
  }
};

window.addEventListener('online', updateOnlineStatus);
window.addEventListener('offline', updateOnlineStatus);

// 错误处理方法
const handleApiError = (error, operation = '操作') => {
  console.error(`${operation}失败:`, error);

  // 检测网络错误
  if (!navigator.onLine || error.code === 'NETWORK_ERROR' || error.message?.includes('network')) {
    networkError.value = true;
    lastError.value = error;
    ElMessage.warning('网络连接失败，请检查网络后重试');
    return;
  }

  // 服务器错误
  if (error.response?.status >= 500) {
    networkError.value = true;
    lastError.value = error;
    ElMessage.error('服务器暂时不可用，请稍后重试');
    return;
  }

  // 认证错误
  if (error.response?.status === 401) {
    ElMessage.error('登录已过期，请重新登录');
    // 可以在这里添加跳转到登录页面的逻辑
    return;
  }

  // 其他错误
  const errorMessage = error.response?.data?.message || error.message || `${operation}失败`;
  ElMessage.error(errorMessage);
};

const retryLoadData = async () => {
  if (retryCount.value >= maxRetries) {
    ElMessage.error('重试次数过多，请手动刷新');
    return;
  }

  if (!isOnline.value) {
    ElMessage.warning('网络未连接，无法重试');
    return;
  }

  retryCount.value++;
  networkError.value = false;
  lastError.value = null;

  ElMessage.info(`正在重试 (${retryCount.value}/${maxRetries})...`);

  try {
    await Promise.all([
      loadStatistics(),
      loadPayments()
    ]);
    ElMessage.success('数据加载成功');
    retryCount.value = 0; // 重置重试计数
  } catch (error) {
    handleApiError(error, '数据重试加载');
    if (retryCount.value < maxRetries) {
      // 延迟重试
      setTimeout(() => retryLoadData(), 2000 * retryCount.value);
    }
  }
};

const showRetryDialog = () => {
  if (!networkError.value) return;

  ElMessageBox.confirm(
    '检测到网络或服务器错误，是否重试？',
    '连接错误',
    {
      confirmButtonText: '重试',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(() => {
    retryLoadData();
  }).catch(() => {
    // 用户取消重试
  });
};

// 生命周期钩子
onMounted(async () => {
  await Promise.all([
    loadStatistics(),
    loadPayments()
  ]);
});
</script>

<style scoped>
/* CSS变量定义 */
:root {
  --primary: #ff9800;
  --primary-light: #ffb74d;
  --primary-dark: #f57c00;
  --success: #4caf50;
  --warning: #ff9800;
  --error: #f44336;
  --info: #2196f3;
  --glass-bg: rgba(255, 255, 255, 0.8);
  --glass-border: rgba(255, 193, 7, 0.1);
  --shadow-light: 0 4px 16px rgba(0, 0, 0, 0.08);
  --shadow-medium: 0 8px 32px rgba(0, 0, 0, 0.08);
  --shadow-heavy: 0 20px 60px rgba(0, 0, 0, 0.12);
  --transition-fast: 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  --transition-normal: 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  --transition-slow: 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 全局动画类 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes scaleIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 通用悬停效果 */
.glass-hover {
  transition: var(--transition-normal);
}

.glass-hover:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-medium);
}

/* 基础样式 */
.activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background:
    radial-gradient(circle at 20% 50%, rgba(255, 248, 225, 0.95) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(255, 236, 179, 0.95) 0%, transparent 50%),
    radial-gradient(circle at 40% 80%, rgba(255, 193, 7, 0.9) 0%, transparent 50%),
    linear-gradient(135deg,
      #FFF8E1 0%,
      #FFF3E0 20%,
      #FFECB3 40%,
      #FFE082 60%,
      #FFD54F 80%,
      #FFCA28 100%);
  border-radius: 32px;
  box-shadow:
    0 32px 100px rgba(255, 167, 38, 0.15),
    0 16px 50px rgba(255, 193, 7, 0.1),
    0 8px 25px rgba(255, 215, 64, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.4),
    inset 0 -1px 0 rgba(0, 0, 0, 0.05);
  padding-bottom: 32px;
  font-family: 'SF Pro Display', 'PingFang SC', 'Microsoft YaHei', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  /* 隐藏滚动条但保持滚动功能 */
  overflow-y: auto;
  overflow-x: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.2);
  backdrop-filter: blur(20px) saturate(1.2);
  animation: containerGlow 3s ease-in-out infinite alternate;
  /* 自定义滚动条样式 */
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.activity-page.activity-mobile-container::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}

@keyframes containerGlow {
  0% {
    box-shadow:
      0 32px 100px rgba(255, 167, 38, 0.15),
      0 16px 50px rgba(255, 193, 7, 0.1),
      0 8px 25px rgba(255, 215, 64, 0.08),
      inset 0 1px 0 rgba(255, 255, 255, 0.4),
      inset 0 -1px 0 rgba(0, 0, 0, 0.05);
  }
  100% {
    box-shadow:
      0 40px 120px rgba(255, 167, 38, 0.2),
      0 20px 60px rgba(255, 193, 7, 0.15),
      0 10px 30px rgba(255, 215, 64, 0.12),
      inset 0 1px 0 rgba(255, 255, 255, 0.5),
      inset 0 -1px 0 rgba(0, 0, 0, 0.03);
  }
}

.activity-top-bg {
  background:
    linear-gradient(135deg,
      rgba(255, 248, 225, 0.95) 0%,
      rgba(255, 243, 224, 0.9) 50%,
      rgba(255, 236, 179, 0.85) 100%);
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow:
    0 4px 20px rgba(255, 193, 7, 0.15),
    0 2px 10px rgba(255, 215, 64, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  padding-bottom: 8px;
  position: relative;
  z-index: 2;
  backdrop-filter: blur(10px) saturate(1.1);
  border: 1px solid rgba(255, 193, 7, 0.1);
  border-bottom: none;
}

.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  background: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(255, 224, 163, 0.3);
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 0 12px;
  position: relative;
  backdrop-filter: blur(20px) saturate(1.2);
  box-shadow:
    0 2px 10px rgba(255, 193, 7, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  border-radius: 0 0 16px 16px;
  margin: 0 8px;
  margin-bottom: 4px;
}

/* 网络状态指示器样式 */
.network-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  background: #f0fdf4;
  color: #166534;
  transition: all 0.3s ease;
}

.network-status.offline {
  background: #fef2f2;
  color: #dc2626;
}

.network-status.error {
  background: #fef3c7;
  color: #92400e;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #10b981;
  animation: pulse 2s infinite;
  transition: background 0.3s ease;
}

.status-dot.offline {
  background: #ef4444;
  animation: none;
}

.status-dot.error {
  background: #f59e0b;
  animation: none;
}

.status-text {
  font-weight: 500;
}

@keyframes pulse {
  0% {
    opacity: 1;
  }
  50% {
    opacity: 0.5;
  }
  100% {
    opacity: 1;
  }
}

.header-title {
  font-size: 15px;
  font-weight: bold;
  color: var(--primary);
  letter-spacing: 1px;
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
}

.back-btn {
  background: none;
  border: none;
  color: var(--primary);
  font-size: 16px;
  cursor: pointer;
  padding: 4px 6px;
  border-radius: 8px;
  transition: background 0.2s;
  z-index: 10;
  white-space: nowrap;
  width: auto;
  min-width: 60px;
  text-align: left;
  padding-right: 10px;
}

.back-btn:hover {
  background: #fff3e0;
}

.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 18px 0 18px 0;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', 'FZKai-Z03', 'KaiTi', cursive, sans-serif;
  font-size: 30px;
  font-weight: bold;
  color: var(--primary);
  text-shadow: 0 2px 8px rgba(255, 193, 7, 0.33), 0 2px 0 #fffbe7;
  letter-spacing: 3px;
  margin: 0 10px 0 0;
  display: inline-block;
}

.activity-logo-title {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.22);
  margin-left: 2px;
}

.exit-btn {
  position: absolute;
  top: 8px;
  left: 18px;
  z-index: 100;
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 16px;
  width: 60px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.22);
  cursor: pointer;
  transition: background 0.2s, transform 0.2s;
  padding: 0;
  letter-spacing: 2px;
}

.exit-btn:hover {
  background: #ffb300;
  transform: scale(1.08);
}

/* 统计信息样式 */
.statistics-section {
  padding: 0 20px 16px 20px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 16px;
  padding: 16px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(255, 193, 7, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  display: flex;
  align-items: center;
  gap: 12px;
  backdrop-filter: blur(20px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(255, 193, 7, 0.6) 50%,
    transparent 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px) scale(1.02);
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.12),
    0 8px 24px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

.stat-card:hover::before {
  opacity: 1;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
  position: relative;
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.stat-icon::after {
  content: '';
  position: absolute;
  inset: -2px;
  border-radius: 16px;
  background: linear-gradient(45deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.stat-icon:hover::after {
  opacity: 1;
}

.stat-icon.pending {
  background: linear-gradient(135deg, #fbbf24, #f59e0b, #d97706);
  box-shadow:
    0 4px 16px rgba(251, 191, 36, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.stat-icon.overdue {
  background: linear-gradient(135deg, #ef4444, #dc2626, #b91c1c);
  position: relative;
  box-shadow:
    0 4px 16px rgba(239, 68, 68, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  animation: pulse-red 2s infinite;
}

.stat-icon.overdue .warning-indicator {
  position: absolute;
  top: -3px;
  right: -3px;
  font-size: 14px;
  background: #fff;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  animation: bounce 1s infinite;
}

.stat-icon.paid {
  background: linear-gradient(135deg, #10b981, #059669, #047857);
  box-shadow:
    0 4px 16px rgba(16, 185, 129, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.stat-icon.amount {
  background: linear-gradient(135deg, #8b5cf6, #7c3aed, #6d28d9);
  box-shadow:
    0 4px 16px rgba(139, 92, 246, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

@keyframes pulse-red {
  0%, 100% {
    transform: scale(1);
    box-shadow:
      0 4px 16px rgba(239, 68, 68, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.3);
  }
  50% {
    transform: scale(1.05);
    box-shadow:
      0 6px 20px rgba(239, 68, 68, 0.4),
      inset 0 1px 0 rgba(255, 255, 255, 0.3);
  }
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-4px);
  }
  60% {
    transform: translateY(-2px);
  }
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 20px;
  font-weight: 800;
  color: #1f2937;
  line-height: 1;
  margin-bottom: 2px;
}

.stat-label {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

/* 数据可视化图表样式 */
.chart-section {
  padding: 0 20px 20px 20px;
}

.chart-container {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  padding: 24px;
  backdrop-filter: blur(20px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(255, 193, 7, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.chart-header h3 {
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
  margin: 0;
  letter-spacing: 0.5px;
}

.chart-toggle {
  display: flex;
  gap: 8px;
  background: rgba(243, 244, 246, 0.8);
  border-radius: 12px;
  padding: 4px;
}

.chart-type-btn {
  background: transparent;
  border: none;
  padding: 8px 16px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #6b7280;
}

.chart-type-btn.active {
  background: white;
  color: #1f2937;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 饼图样式 */
.pie-chart-container {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.pie-chart {
  position: relative;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: conic-gradient(
    #fbbf24 0% 33%,
    #ef4444 33% 66%,
    #10b981 66% 100%
  );
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.15),
    inset 0 4px 16px rgba(255, 255, 255, 0.3);
}

.pie-segment {
  position: absolute;
  width: 100%;
  height: 100%;
  border-radius: 50%;
  clip-path: polygon(50% 50%, 50% 0%, 100% 0%, 100% 100%, 0% 100%, 0% 50%);
  transition: all 0.3s ease;
}

.segment-tooltip {
  position: absolute;
  top: -40px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  pointer-events: none;
  transition: opacity 0.3s ease;
}

.pie-segment:hover .segment-tooltip {
  opacity: 1;
}

.pie-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  width: 120px;
  height: 120px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.1),
    inset 0 2px 8px rgba(255, 255, 255, 0.5);
}

.total-amount {
  font-size: 16px;
  font-weight: 800;
  color: #1f2937;
  line-height: 1;
}

.total-label {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
  margin-top: 4px;
}

/* 柱状图样式 */
.bar-chart-container {
  margin-bottom: 24px;
}

.bar-chart {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-label {
  min-width: 80px;
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.bar-wrapper {
  flex: 1;
  height: 24px;
  background: rgba(243, 244, 246, 0.8);
  border-radius: 12px;
  overflow: hidden;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.1);
}

.bar-fill {
  height: 100%;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-right: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.bar-value {
  color: white;
  font-size: 12px;
  font-weight: 700;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.bar-percentage {
  min-width: 50px;
  text-align: right;
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
}

@keyframes barGrow {
  from {
    width: 0%;
  }
  to {
    width: var(--bar-width);
  }
}

/* 图表图例样式 */
.chart-legend {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  justify-content: center;
  padding-top: 16px;
  border-top: 1px solid rgba(229, 231, 235, 0.5);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(255, 255, 255, 0.8);
  padding: 8px 12px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.legend-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.legend-text {
  font-size: 14px;
  font-weight: 500;
  color: #374151;
}

.legend-value {
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
  margin-left: auto;
}

/* 标签页样式 */
.tab-section {
  padding: 0 20px 16px 20px;
}

/* 全局滚动条隐藏样式 */
* {
  -webkit-overflow-scrolling: touch;
}

/* 隐藏所有元素的滚动条 */
*::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}

* {
  -ms-overflow-style: none;
  scrollbar-width: none;
}

/* 确保页面主体可以滚动 */
html, body {
  overflow: hidden;
  height: 100%;
  margin: 0;
  padding: 0;
}

/* 确保页面内容区域可以正常显示 */
.activity-page {
  min-height: 100vh;
  height: auto;
}

/* 搜索和筛选样式 */
.search-filter-section {
  padding: 0 16px 12px 16px;
}

.search-filter-container {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  padding: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(15px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
}

/* 紧凑搜索筛选栏 */
.compact-search-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

/* 搜索框样式 - 紧凑版 */
.search-box {
  position: relative;
  flex: 1;
  min-width: 120px;
}

.search-input {
  width: 100%;
  padding: 8px 32px 8px 32px;
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 20px;
  font-size: 13px;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
}

.search-input:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(255, 193, 7, 0.15);
  background: rgba(255, 255, 255, 0.95);
}

.search-input::placeholder {
  color: #9ca3af;
  font-size: 12px;
}

.clear-search {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 14px;
  color: #9ca3af;
  cursor: pointer;
  padding: 2px;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;
}

.clear-search:hover {
  background: rgba(255, 193, 7, 0.1);
  color: var(--primary);
}

/* 紧凑筛选选项样式 */
.compact-filters {
  display: flex;
  gap: 6px;
  align-items: center;
}

.filter-select.compact {
  padding: 6px 10px;
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 16px;
  font-size: 12px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  cursor: pointer;
  transition: all 0.3s ease;
  color: #6b7280;
  min-width: 70px;
  height: 32px;
}

.filter-select.compact:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 0 0 2px rgba(255, 193, 7, 0.15);
  background: rgba(255, 255, 255, 0.95);
}

.filter-select.compact:hover {
  border-color: rgba(255, 193, 7, 0.4);
  background: rgba(255, 255, 255, 0.95);
}

/* 紧凑操作按钮样式 */
.action-buttons {
  display: flex;
  gap: 4px;
  align-items: center;
}

.action-btn {
  width: 32px;
  height: 32px;
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #6b7280;
}

.action-btn:hover {
  border-color: rgba(255, 193, 7, 0.4);
  background: rgba(255, 255, 255, 0.95);
  transform: scale(1.05);
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.refresh-btn {
  border-color: rgba(107, 114, 128, 0.3);
}

.refresh-btn:hover:not(:disabled) {
  border-color: rgba(107, 114, 128, 0.5);
  background: rgba(107, 114, 128, 0.1);
}

.export-btn {
  border-color: rgba(5, 150, 105, 0.3);
  position: relative;
}

.export-btn:hover {
  border-color: rgba(5, 150, 105, 0.5);
  background: rgba(5, 150, 105, 0.1);
}

/* 紧凑导出选项 */
.export-options.compact {
  position: absolute;
  top: 100%;
  right: 0;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(15px);
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
  border: 1px solid rgba(255, 193, 7, 0.1);
  z-index: 100;
  min-width: 100px;
  margin-top: 4px;
}

.export-options.compact button {
  width: 100%;
  background: none;
  border: none;
  padding: 8px 12px;
  text-align: left;
  font-size: 12px;
  color: #374151;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.export-options.compact button:first-child {
  border-radius: 8px 8px 0 0;
}

.export-options.compact button:last-child {
  border-radius: 0 0 8px 8px;
}

.export-options.compact button:only-child {
  border-radius: 8px;
}

.export-options.compact button:hover:not(:disabled) {
  background: rgba(255, 193, 7, 0.1);
  color: var(--primary);
}

.export-options.compact button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 紧凑筛选结果统计样式 */
.filter-results.compact {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 6px 0;
  border-top: 1px solid rgba(255, 193, 7, 0.1);
  margin-top: 8px;
}

.filter-text {
  font-size: 11px;
  color: #9ca3af;
  font-weight: 500;
  background: rgba(255, 193, 7, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
}

.clear-filters-btn {
  background: none;
  border: none;
  color: #9ca3af;
  padding: 2px;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  margin-left: 8px;
}

.clear-filters-btn:hover {
  background: rgba(255, 193, 7, 0.1);
  color: var(--primary);
  transform: scale(1.1);
}

/* 标签页样式 */
.tab-section {
  padding: 0 20px 16px 20px;
}

.tab-buttons {
  display: flex;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 16px;
  padding: 4px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(255, 193, 7, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(20px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
  position: relative;
  overflow: hidden;
}

.tab-buttons::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg,
    rgba(255, 193, 7, 0.05) 0%,
    rgba(255, 215, 64, 0.03) 100%);
  pointer-events: none;
}

.tab-btn {
  flex: 1;
  background: transparent;
  border: none;
  padding: 12px 20px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  color: #6b7280;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
  letter-spacing: 0.5px;
}

.tab-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: radial-gradient(circle, rgba(255, 193, 7, 0.1) 0%, transparent 70%);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  transition: all 0.3s ease;
  z-index: -1;
}

.tab-btn:hover::before {
  width: 100%;
  height: 100%;
}

.tab-btn.active {
  background: linear-gradient(135deg, #ff9800, #f57c00, #e65100);
  color: white;
  box-shadow:
    0 4px 20px rgba(255, 152, 0, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  transform: translateY(-1px);
}

.tab-btn.active::before {
  background: radial-gradient(circle, rgba(255, 255, 255, 0.2) 0%, transparent 70%);
}

.tab-btn:hover:not(.active) {
  background: rgba(243, 244, 246, 0.8);
  color: #374151;
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 缴费列表样式 */
.payment-list-section {
  flex: 1;
  padding: 0 20px;
  /* 移除overflow-y: auto，让内容可以随页面滚动 */
}

/* 网络错误状态样式 */
.network-error-state {
  text-align: center;
  padding: 40px 20px;
  background: #fef3c7;
  border-radius: 12px;
  margin: 20px;
  border: 2px solid #f59e0b;
}

.error-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.network-error-state h3 {
  color: #92400e;
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.network-error-state p {
  color: #78350f;
  font-size: 14px;
  margin: 0 0 20px 0;
}

.error-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.error-actions button {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
}

.retry-btn {
  background: linear-gradient(135deg, #059669, #047857);
  color: white;
}

.retry-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #047857, #065f46);
  transform: translateY(-1px);
}

.retry-btn:disabled {
  background: #9ca3af;
  cursor: not-allowed;
  transform: none;
}

.error-actions .refresh-btn {
  background: #f3f4f6;
  color: #374151;
  border: 1px solid #d1d5db;
}

.error-actions .refresh-btn:hover {
  background: #e5e7eb;
  transform: translateY(-1px);
}

.loading-state {
  text-align: center;
  padding: 40px 20px;
  color: #6b7280;
}

/* 进度条样式 */
.loading-progress {
  margin: 20px 0;
}

.progress-bar {
  width: 200px;
  height: 8px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  overflow: hidden;
  margin: 0 auto 12px auto;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.1);
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #ff9800, #ffb74d, #ffca28);
  border-radius: 4px;
  transition: width 0.3s ease;
  box-shadow: 0 2px 8px rgba(255, 152, 0, 0.3);
  position: relative;
}

.progress-fill::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.3) 50%,
    transparent 100%);
  animation: progressShine 2s ease-in-out infinite;
}

@keyframes progressShine {
  0% {
    transform: translateX(-100%);
  }
  100% {
    transform: translateX(100%);
  }
}

.progress-text {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
  margin-bottom: 8px;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #f3f4f6;
  border-top: 3px solid var(--primary);
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 16px auto;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 20px;
  backdrop-filter: blur(20px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(255, 193, 7, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  margin: 20px;
  position: relative;
  overflow: hidden;
}

.empty-state::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255, 193, 7, 0.05) 0%, transparent 70%);
  animation: rotate 20s linear infinite;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.empty-icon {
  font-size: 64px;
  margin-bottom: 20px;
  opacity: 0.7;
  animation: float 3s ease-in-out infinite;
  position: relative;
  z-index: 1;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-10px);
  }
}

.empty-state h3 {
  color: #374151;
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 12px 0;
  position: relative;
  z-index: 1;
  letter-spacing: 0.5px;
}

.empty-state p {
  color: #6b7280;
  font-size: 16px;
  margin: 0;
  position: relative;
  z-index: 1;
  line-height: 1.6;
}

.payment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-bottom: 20px;
}

.payment-item {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 20px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(255, 193, 7, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(20px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.payment-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg,
    transparent 0%,
    rgba(255, 193, 7, 0.4) 30%,
    rgba(255, 193, 7, 0.6) 70%,
    transparent 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.payment-item:hover {
  transform: translateY(-6px) scale(1.01);
  box-shadow:
    0 20px 60px rgba(0, 0, 0, 0.12),
    0 12px 32px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.7);
}

.payment-item:hover::before {
  opacity: 1;
}

.payment-item.overdue-item {
  border-left: 4px solid #ef4444;
  background: linear-gradient(135deg,
    rgba(239, 68, 68, 0.08) 0%,
    rgba(220, 38, 38, 0.04) 50%,
    rgba(239, 68, 68, 0.06) 100%);
  box-shadow:
    0 8px 32px rgba(239, 68, 68, 0.15),
    0 4px 16px rgba(239, 68, 68, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);
  animation: overdue-pulse 3s ease-in-out infinite;
}

@keyframes overdue-pulse {
  0%, 100% {
    box-shadow:
      0 8px 32px rgba(239, 68, 68, 0.15),
      0 4px 16px rgba(239, 68, 68, 0.1),
      inset 0 1px 0 rgba(255, 255, 255, 0.5);
  }
  50% {
    box-shadow:
      0 12px 40px rgba(239, 68, 68, 0.2),
      0 8px 24px rgba(239, 68, 68, 0.15),
      inset 0 1px 0 rgba(255, 255, 255, 0.6);
  }
}

.payment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.payment-category {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-badge {
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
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

.payment-id {
  font-size: 12px;
  color: #6b7280;
  font-weight: 500;
}

.payment-status .status-badge {
  padding: 4px 8px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.status-badge.pending {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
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

.payment-body {
  margin-bottom: 12px;
}

.payment-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.payment-amount {
  font-size: 20px;
  font-weight: 800;
  color: #1f2937;
}

.payment-address {
  font-size: 14px;
  color: #6b7280;
}

.payment-due-date {
  font-size: 14px;
  color: #6b7280;
}

.payment-due-date.overdue-text {
  color: #ef4444;
  font-weight: 600;
}

.overdue-indicator {
  display: inline-block;
  margin-left: 4px;
  padding: 2px 6px;
  background: linear-gradient(135deg, #fef2f2, #fee2e2);
  color: #ef4444;
  border: 1px solid #fca5a5;
  border-radius: 4px;
  font-size: 10px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.payment-desc {
  font-size: 13px;
  color: #6b7280;
  font-style: italic;
}

.payment-actions {
  display: flex;
  gap: 8px;
}

.pay-btn, .detail-btn {
  flex: 1;
  padding: 12px 20px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: none;
  position: relative;
  overflow: hidden;
  letter-spacing: 0.5px;
}

.pay-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.2) 0%, transparent 70%);
  border-radius: 50%;
  transform: translate(-50%, -50%);
  transition: all 0.4s ease;
}

.pay-btn:hover:not(:disabled)::before {
  width: 200px;
  height: 200px;
}

.pay-btn {
  background: linear-gradient(135deg, #10b981, #059669, #047857);
  color: white;
  box-shadow:
    0 4px 16px rgba(16, 185, 129, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.pay-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #059669, #047857, #065f46);
  transform: translateY(-2px);
  box-shadow:
    0 8px 24px rgba(16, 185, 129, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
}

.detail-btn {
  background: rgba(243, 244, 246, 0.8);
  color: #374151;
  border: 1px solid rgba(209, 213, 219, 0.5);
  backdrop-filter: blur(10px);
}

.detail-btn:hover {
  background: rgba(229, 231, 235, 0.9);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: rgba(156, 163, 175, 0.5);
}

.pay-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.loading-spinner.small {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top: 2px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-right: 6px;
}

/* 批量操作样式 */
.batch-actions {
  padding: 16px 0;
  text-align: center;
}

.batch-pay-btn {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
  border: none;
  border-radius: 12px;
  padding: 12px 24px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.batch-pay-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #1d4ed8, #1e40af);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(59, 130, 246, 0.4);
}

.batch-pay-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

/* 模态框样式 */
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
  padding: 20px;
}

.modal-content {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  width: 100%;
  max-width: 400px;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow:
    0 32px 80px rgba(0, 0, 0, 0.15),
    0 16px 40px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(25px) saturate(1.3);
  border: 1px solid rgba(255, 193, 7, 0.15);
  position: relative;
  animation: modalSlideIn 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  /* 隐藏模态框滚动条 */
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.modal-content::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.modal-header {
  padding: 20px 24px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 700;
  color: #1f2937;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #6b7280;
  padding: 4px;
  border-radius: 6px;
  transition: all 0.2s ease;
}

.modal-close:hover {
  background: #f3f4f6;
  color: #374151;
}

.modal-body {
  padding: 20px 24px;
}

.detail-grid {
  display: grid;
  gap: 16px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-item.full-width {
  grid-column: 1 / -1;
}

.detail-item label {
  font-size: 14px;
  font-weight: 600;
  color: #374151;
}

.detail-item span {
  font-size: 16px;
  color: #1f2937;
  font-weight: 500;
}

.amount-text {
  font-size: 20px;
  font-weight: 800;
  color: #1f2937;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .activity-page.activity-mobile-container {
    width: 100%;
    height: 100vh;
    border-radius: 0;
    /* 确保移动端也能滚动 */
    overflow-y: auto;
    overflow-x: hidden;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .activity-page.activity-mobile-container::-webkit-scrollbar {
    display: none;
    width: 0;
    height: 0;
  }

  .search-filter-section {
    padding: 0 12px 8px 12px;
  }

  .compact-search-filter {
    gap: 4px;
  }

  .search-box {
    min-width: 100px;
    flex: 2;
  }

  .compact-filters {
    gap: 4px;
    flex: 3;
  }

  .filter-select.compact {
    min-width: 60px;
    font-size: 11px;
    padding: 4px 8px;
    height: 28px;
  }

  .action-buttons {
    gap: 2px;
  }

  .action-btn {
    width: 28px;
    height: 28px;
    font-size: 12px;
  }

  .stats-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .stat-card {
    padding: 12px;
  }

  .payment-actions {
    gap: 6px;
  }

  .pay-btn, .detail-btn {
    padding: 8px 16px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .activity-page.activity-mobile-container {
    width: 100%;
    height: 100vh;
    border-radius: 0;
    /* 确保小屏幕设备也能滚动 */
    overflow-y: auto;
    overflow-x: hidden;
    scrollbar-width: none;
    -ms-overflow-style: none;
  }

  .activity-page.activity-mobile-container::-webkit-scrollbar {
    display: none;
    width: 0;
    height: 0;
  }

  .compact-search-filter {
    flex-direction: column;
    align-items: stretch;
  }

  .search-box {
    min-width: auto;
    flex: none;
  }

  .compact-filters {
    justify-content: space-between;
    flex: none;
  }

  .filter-select.compact {
    flex: 1;
  }

  .action-buttons {
    justify-content: center;
    flex: none;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .payment-actions {
    flex-direction: column;
    gap: 4px;
  }

  .pay-btn, .detail-btn {
    flex: none;
    width: 100%;
  }
}

/* 箭头图标 */
.icon-arrow::before {
  content: "←";
  font-size: 18px;
}

/* 自定义提示信息样式 */
.custom-message {
  position: fixed;
  top: 60px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 2000;
  animation: messageSlideIn 0.3s ease-out;
  max-width: 320px;
  width: auto;
  min-width: 200px;
}

.custom-message-content {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  border-radius: 12px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.15),
    0 4px 16px rgba(255, 193, 7, 0.1);
  backdrop-filter: blur(20px) saturate(1.2);
  border: 1px solid rgba(255, 193, 7, 0.1);
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
}

.custom-message-success .custom-message-content {
  background: rgba(16, 185, 129, 0.95);
  color: white;
}

.custom-message-error .custom-message-content {
  background: rgba(239, 68, 68, 0.95);
  color: white;
}

.custom-message-info .custom-message-content {
  background: rgba(59, 130, 246, 0.95);
  color: white;
}

.custom-message-icon {
  font-size: 16px;
  flex-shrink: 0;
}

.custom-message-text {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .custom-message {
    max-width: 280px;
    min-width: 180px;
  }

  .custom-message-content {
    padding: 10px 14px;
    font-size: 13px;
  }
}
</style>
