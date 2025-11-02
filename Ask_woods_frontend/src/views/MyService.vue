<template>
  <div class="activity-page activity-mobile-container">
    <!-- 页面内提示组件 -->
    <div v-if="showToast" class="toast-notification" :class="toastType">
      <div class="toast-icon">{{ toastIcon }}</div>
      <div class="toast-content">{{ toastMessage }}</div>
      <button class="toast-close" @click="hideToast">×</button>
    </div>

    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="$router.push('/servicerequest')" title="退出">退出</button>
      
      <!-- 顶部栏 -->
      <header class="activity-header">
        <button class="back-btn" @click="goBack" title="返回"><i class="icon-arrow"></i></button>
        <span class="header-title">小飞社区导航</span>
        <!-- "我的服务"按钮，高亮显示 -->
      </header>
      
      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">我的服务</h1>
        <img src="@/assets/logo.jpg" alt="社区logo" class="activity-logo-title" />
      </div>
    </div>

    <!-- 服务状态标签页 -->
    <div class="service-tabs">
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'all' }"
        @click="handleTabChange('all')"
      >
        全部服务
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'processing' }"
        @click="handleTabChange('processing')"
      >
        处理中
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'completed' }"
        @click="handleTabChange('completed')"
      >
        已完成
      </button>
      <button 
        class="tab-btn" 
        :class="{ active: activeTab === 'cancelled' }"
        @click="handleTabChange('cancelled')"
      >
        已取消
      </button>
    </div>

    <!-- 服务列表 -->
    <section class="activity-list">
      <div class="service-list-container">
        <!-- 加载状态 -->
        <div class="loading-state" v-if="loading">
          <div class="loading-icon">⏳</div>
          <p class="loading-text">正在加载服务记录...</p>
        </div>

        <!-- 服务项 -->
        <div 
          class="service-item" 
          v-for="service in paginatedServices" 
          :key="service.id"
          v-else-if="!loading"
        >
          <div class="service-icon" :class="service.typeClass">
            <i :class="service.iconClass"></i>
          </div>
          <div class="service-info" @click="goToServiceDetail(service)">
            <div class="service-header">
              <h3 class="service-title">{{ service.title }}</h3>
              <span class="service-status" :class="service.statusClass">{{ service.statusText }}</span>
            </div>
            <p class="service-desc">{{ service.description }}</p>
            <div class="service-meta">
              <span class="service-date">{{ service.date }}</span>
              <span class="service-id">编号: {{ service.id }}</span>
            </div>
          </div>
          <div class="service-actions">
            <!-- 取消按钮 - 只对待处理状态显示 -->
            <button 
              v-if="service.status === 'processing' && service.originalStatus === 1"
              class="cancel-btn"
              @click.stop="openCancelConfirm(service.type, service.originalId)"
              :title="service.type === 'problem' ? '取消反馈' : '取消报修'"
            >
              取消
            </button>
            <div class="service-arrow" @click="goToServiceDetail(service)">
              <i class="icon-right-arrow"></i>
            </div>
          </div>
        </div>

        <!-- 空状态提示 -->
        <div class="empty-state" v-if="!loading && filteredServices.length === 0">
          <div class="empty-icon">📭</div>
          <p class="empty-text">暂无相关服务记录</p>
          <button class="empty-btn" @click="goToServiceRequest">
            返回服务中心
          </button>
        </div>
      </div>
      
      <!-- 分页组件 - 移到服务列表外部 -->
      <div class="pagination-wrapper" v-if="!loading && totalPages > 1">
        <div class="pagination-container">
          <div class="pagination-info">
            共 {{ filteredServices.length }} 条记录，第 {{ currentPage }} / {{ totalPages }} 页
          </div>
          <div class="pagination-controls">
            <button 
              class="pagination-btn prev-btn" 
              @click="goToPreviousPage"
              :disabled="currentPage === 1"
            >
              ← 上一页
            </button>
            
            <div class="page-numbers">
              <button 
                v-for="page in pageNumbers" 
                :key="page"
                class="page-number-btn"
                :class="{ active: page === currentPage }"
                @click="goToPage(page)"
              >
                {{ page }}
              </button>
            </div>
            
            <button 
              class="pagination-btn next-btn" 
              @click="goToNextPage"
              :disabled="currentPage === totalPages"
            >
              下一页 →
            </button>
          </div>
        </div>
      </div>
    </section>

    <!-- 自定义弹窗 -->
    <div class="modal-overlay" v-if="showModal" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">{{ selectedService?.title }}</h3>
          <button class="modal-close" @click="closeModal">×</button>
        </div>
        <div class="modal-body">
          <div class="service-detail-content">
            <div class="detail-section">
              <h4>基本信息</h4>
              <p><strong>服务类型：</strong>{{ selectedService?.typeText }}</p>
              <p><strong>状态：</strong>{{ selectedService?.statusText }}</p>
              <p><strong>提交日期：</strong>{{ selectedService?.date }}</p>
              <p><strong>服务编号：</strong>{{ selectedService?.id }}</p>
            </div>
            
            <div class="detail-section" v-if="selectedService?.detail">
              <h4>详细信息</h4>
              <div v-if="selectedService.type === 'repair' || selectedService.type === 'problem'">
                <p><strong>位置：</strong>{{ selectedService.detail.location }}</p>
                <p><strong>描述：</strong>{{ selectedService.detail.description }}</p>
                <p v-if="selectedService.detail.urgency"><strong>紧急程度：</strong>{{ selectedService.detail.urgency }}</p>
                <p><strong>联系人：</strong>{{ selectedService.detail.contactPerson }}</p>
                <p><strong>联系方式：</strong>{{ selectedService.detail.contactInfo }}</p>
                
                <div class="progress-section">
                  <h5>处理进度</h5>
                  <div class="progress-list">
                    <div class="progress-item" v-for="(progress, index) in selectedService.detail.progress" :key="index">
                      <div class="progress-time">{{ progress.time }}</div>
                      <div class="progress-text">{{ progress.text }}</div>
                    </div>
                  </div>
                </div>
              </div>
              
              <div v-else-if="selectedService.type === 'payment'">
                <p><strong>金额：</strong>{{ selectedService.detail.amount }}</p>
                <p><strong>支付方式：</strong>{{ selectedService.detail.paymentMethod }}</p>
                <p><strong>交易ID：</strong>{{ selectedService.detail.transactionId }}</p>
                <p><strong>缴费日期：</strong>{{ selectedService.detail.date }}</p>
                <p><strong>周期：</strong>{{ selectedService.detail.period }}</p>
                <p><strong>用量：</strong>{{ selectedService.detail.usage }}</p>
              </div>
              
              <div v-else-if="selectedService.type === 'guide'">
                <p><strong>指南类型：</strong>{{ selectedService.detail.guideType }}</p>
                <div class="guide-content">
                  <h5>办理流程</h5>
                  <div class="guide-steps">{{ selectedService.detail.content }}</div>
                </div>
                <p><strong>联系方式：</strong>{{ selectedService.detail.contact }}</p>
              </div>
            </div>
          </div>
        </div>
                  <div class="modal-footer">
            <!-- 取消按钮 - 只对待处理状态显示 -->
            <button 
              v-if="selectedService?.status === 'processing' && selectedService?.originalStatus === 1"
              class="modal-cancel-btn" 
              @click="openCancelConfirm(selectedService?.type, selectedService?.originalId)"
            >
              {{ selectedService?.type === 'problem' ? '取消反馈' : '取消报修' }}
            </button>
            <button class="modal-btn" @click="closeModal">确定</button>
          </div>
      </div>
    </div>

    <!-- 自定义取消确认弹窗 -->
    <div class="modal-overlay" v-if="showConfirmCancel" @click="closeCancelConfirm">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">取消确认</h3>
          <button class="modal-close" @click="closeCancelConfirm">×</button>
        </div>
        <div class="modal-body">
          <p>{{ confirmCancelMessage }}</p>
        </div>
        <div class="modal-footer">
          <button class="modal-btn" @click="proceedCancel">确定</button>
          <button class="modal-btn" @click="closeCancelConfirm">取消</button>
        </div>
      </div>
    </div>
    <!-- 确认取消弹窗（保持在容器内，复用现有尺寸样式） -->
    <div class="modal-overlay" v-if="showConfirmCancel" @click="closeCancelConfirm">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">取消确认</h3>
          <button class="modal-close" @click="closeCancelConfirm">×</button>
        </div>
        <div class="modal-body">
          <div class="service-detail-content">
            <div class="detail-section">
              <p>{{ confirmCancelMessage }}</p>
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button class="modal-cancel-btn" @click="closeCancelConfirm">取消</button>
          <button class="modal-btn" @click="proceedCancel">确定</button>
        </div>
      </div>
    </div>
    <!-- 轻提示（Toast），不使用 alert，尺寸受容器限制 -->
    <div v-if="toast.show" class="toast" :class="toast.type">{{ toast.text }}</div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';

const router = useRouter();

// 当前激活的标签
const activeTab = ref('all');
// 弹窗状态
const showModal = ref(false);
const selectedService = ref(null);
// 自定义取消确认弹窗
const showConfirmCancel = ref(false);
const confirmCancelMessage = ref('');
const pendingCancel = ref({ type: '', id: null });
// 轻提示（替代 alert）
const toast = ref({ show: false, text: '', type: '' });

// 新增的toast属性
const showToast = ref(false);
const toastMessage = ref('');
const toastType = ref('success');
const toastIcon = ref('✓');

// 服务数据 - 改为从API获取
const servicesData = ref([]);
const loading = ref(false);

// 分页相关
const currentPage = ref(1);
const pageSize = 4;

// 在组件挂载时获取数据
onMounted(() => {
  fetchUserServices();
});

// 从后端API获取用户服务记录
const fetchUserServices = async () => {
  loading.value = true;
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      console.error('未找到用户token');
      return;
    }

    // 获取问题反馈记录
    const problemResponse = await fetch('/api/problem/feedbacks', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    // 获取设备报修记录
    const repairResponse = await fetch('/api/repair/feedbacks', {
      method: 'GET',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    let allServices = [];

    // 处理问题反馈数据
    if (problemResponse.ok) {
      const problemResult = await problemResponse.json();
      if (problemResult.code === 0 && problemResult.data) {
        // 转换问题反馈数据格式
        const problemServices = problemResult.data.map(feedback => ({
          id: `PF${feedback.feedbackId}`,
          originalId: feedback.feedbackId, // 保存原始ID用于取消操作
          originalStatus: feedback.status, // 保存原始状态
          title: getProblemTypeText(feedback.problemType),
          type: 'problem',
          typeText: '社区问题',
          typeClass: 'type-problem',
          iconClass: 'icon-problem',
          description: feedback.description,
          status: getStatusFromCode(feedback.status),
          statusText: getStatusText(feedback.status),
          statusClass: getStatusClass(feedback.status),
          date: formatDate(feedback.createdAt),
          detail: {
            location: '社区内',
            description: feedback.description,
            contactPerson: feedback.contactPerson || '未提供',
            contactInfo: feedback.contactInfo || '未提供',
            progress: [
              { time: formatDate(feedback.createdAt), text: '用户提交问题反馈' },
              { time: formatDate(feedback.updatedAt), text: getStatusText(feedback.status) }
            ]
          }
        }));
        
        allServices = [...allServices, ...problemServices];
      }
    }

    // 处理设备报修数据
    if (repairResponse.ok) {
      const repairResult = await repairResponse.json();
      if (repairResult.code === 0 && repairResult.data) {
        // 转换设备报修数据格式
        const repairServices = repairResult.data.map(feedback => ({
          id: `RF${feedback.feedbackId}`,
          originalId: feedback.feedbackId, // 保存原始ID用于取消操作
          originalStatus: feedback.status, // 保存原始状态
          title: getDeviceTypeText(feedback.deviceType),
          type: 'repair',
          typeText: '设备报修',
          typeClass: 'type-repair',
          iconClass: 'icon-repair',
          description: feedback.description,
          status: getStatusFromCode(feedback.status),
          statusText: getStatusText(feedback.status),
          statusClass: getStatusClass(feedback.status),
          date: formatDate(feedback.createdAt),
          detail: {
            location: feedback.location,
            description: feedback.description,
            urgency: getUrgencyText(feedback.urgencyLevel),
            contactPerson: feedback.contactPerson || '未提供',
            contactInfo: feedback.contactInfo || '未提供',
            progress: [
              { time: formatDate(feedback.createdAt), text: '用户提交设备报修' },
              { time: formatDate(feedback.updatedAt), text: getStatusText(feedback.status) }
            ]
          }
        }));
        
        allServices = [...allServices, ...repairServices];
      }
    }

    // 按时间排序（最新的在前）
    allServices.sort((a, b) => new Date(b.date) - new Date(a.date));
    servicesData.value = allServices;
    
  } catch (error) {
    console.error('获取服务记录失败:', error);
  } finally {
    loading.value = false;
  }
};

// 获取问题类型文本
const getProblemTypeText = (type) => {
  const typeMap = {
    'environment': '环境卫生问题',
    'facility': '公共设施问题',
    'noise': '噪音干扰问题',
    'security': '安全问题'
  };
  return typeMap[type] || '社区问题';
};

// 获取设备类型文本
const getDeviceTypeText = (type) => {
  const typeMap = {
    'elevator': '电梯故障',
    'lighting': '公共照明故障',
    'water': '供水设备故障',
    'power': '供电设备故障',
    'door': '门禁系统故障',
    'other': '其他设备故障'
  };
  return typeMap[type] || '设备故障';
};

// 获取紧急程度文本
const getUrgencyText = (urgency) => {
  const urgencyMap = {
    'general': '一般（24-48小时处理）',
    'urgent': '紧急（4-12小时处理）',
    'immediate': '立即处理（1-2小时）'
  };
  return urgencyMap[urgency] || '一般';
};

// 从状态码获取状态
const getStatusFromCode = (statusCode) => {
  switch (statusCode) {
    case 1: return 'processing';
    case 2: return 'processing';
    case 3: return 'completed';
    case 4: return 'cancelled';
    default: return 'processing';
  }
};

// 获取状态文本
const getStatusText = (statusCode) => {
  switch (statusCode) {
    case 1: return '待处理';
    case 2: return '处理中';
    case 3: return '已完成';
    case 4: return '已取消';
    default: return '待处理';
  }
};

// 获取状态样式类
const getStatusClass = (statusCode) => {
  switch (statusCode) {
    case 1: return 'status-processing';
    case 2: return 'status-processing';
    case 3: return 'status-completed';
    case 4: return 'status-cancelled';
    default: return 'status-processing';
  }
};

// 格式化日期
const formatDate = (timestamp) => {
  if (!timestamp) return '';
  const date = new Date(timestamp);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  });
};

// 筛选服务列表
const filteredServices = computed(() => {
  let filtered = [];
  if (activeTab.value === 'all') {
    filtered = servicesData.value;
  } else if (activeTab.value === 'processing') {
    filtered = servicesData.value.filter(service => service.status === 'processing');
  } else if (activeTab.value === 'completed') {
    filtered = servicesData.value.filter(service => service.status === 'completed');
  } else if (activeTab.value === 'cancelled') {
    filtered = servicesData.value.filter(service => service.status === 'cancelled');
  }
  return filtered;
});

// 分页后的服务列表
const paginatedServices = computed(() => {
  const startIndex = (currentPage.value - 1) * pageSize;
  const endIndex = startIndex + pageSize;
  return filteredServices.value.slice(startIndex, endIndex);
});

// 总页数
const totalPages = computed(() => {
  return Math.ceil(filteredServices.value.length / pageSize);
});

// 页码数组
const pageNumbers = computed(() => {
  const pages = [];
  const maxVisiblePages = 5;
  
  if (totalPages.value <= maxVisiblePages) {
    // 如果总页数小于等于最大显示页数，显示所有页码
    for (let i = 1; i <= totalPages.value; i++) {
      pages.push(i);
    }
  } else {
    // 否则显示当前页附近的页码
    let start = Math.max(1, currentPage.value - Math.floor(maxVisiblePages / 2));
    let end = Math.min(totalPages.value, start + maxVisiblePages - 1);
    
    if (end - start + 1 < maxVisiblePages) {
      start = Math.max(1, end - maxVisiblePages + 1);
    }
    
    for (let i = start; i <= end; i++) {
      pages.push(i);
    }
  }
  
  return pages;
});

// 返回导航页
const goBack = () => {
  router.push('/myservice');
};

// 查看服务详情
const goToServiceDetail = (service) => {
  selectedService.value = service;
  showModal.value = true;
};

// 关闭弹窗
const closeModal = () => {
  showModal.value = false;
  selectedService.value = null;
};

// 返回服务请求页面
const goToServiceRequest = () => {
  router.push('/servicerequest');
};

// 分页相关方法
const goToPage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page;
  }
};

const goToPreviousPage = () => {
  if (currentPage.value > 1) {
    currentPage.value--;
  }
};

const goToNextPage = () => {
  if (currentPage.value < totalPages.value) {
    currentPage.value++;
  }
};

// 当标签切换时，重置到第一页
const handleTabChange = (tab) => {
  activeTab.value = tab;
  currentPage.value = 1;
};

// 取消问题反馈
const cancelProblemFeedback = async (feedbackId) => {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      toast.value = { show: true, text: '请先登录', type: 'error' };
      setTimeout(() => (toast.value.show = false), 1500);
      return;
    }

    const response = await fetch(`/api/problem/feedback/${feedbackId}/cancel`, {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    if (response.ok) {
      const result = await response.json();
      if (result.code === 0) {
        toast.value = { show: true, text: '反馈已取消', type: 'success' };
        setTimeout(() => (toast.value.show = false), 1500);
        // 重新获取数据
        await fetchUserServices();
      } else {
        toast.value = { show: true, text: (result.msg || '取消失败'), type: 'error' };
        setTimeout(() => (toast.value.show = false), 1500);
      }
    } else {
      toast.value = { show: true, text: '取消失败', type: 'error' };
      setTimeout(() => (toast.value.show = false), 1500);
    }
  } catch (error) {
    console.error('取消反馈失败:', error);
    toast.value = { show: true, text: '取消失败', type: 'error' };
    setTimeout(() => (toast.value.show = false), 1500);
  }
};

// 取消设备报修
const cancelRepairFeedback = async (feedbackId) => {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      toast.value = { show: true, text: '请先登录', type: 'error' };
      setTimeout(() => (toast.value.show = false), 1500);
      return;
    }

    const response = await fetch(`/api/repair/feedback/${feedbackId}/cancel`, {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });

    if (response.ok) {
      const result = await response.json();
      if (result.code === 0) {
        toast.value = { show: true, text: '报修申请已取消', type: 'success' };
      setTimeout(() => (toast.value.show = false), 1500);
        // 重新获取数据
        await fetchUserServices();
      } else {
        toast.value = { show: true, text: (result.msg || '取消失败'), type: 'error' };
        setTimeout(() => (toast.value.show = false), 1500);
      }
    } else {
      toast.value = { show: true, text: '取消失败', type: 'error' };
      setTimeout(() => (toast.value.show = false), 1500);
    }
  } catch (error) {
    console.error('取消报修申请失败:', error);
    toast.value = { show: true, text: '取消失败', type: 'error' };
    setTimeout(() => (toast.value.show = false), 1500);
  }
};

  // 弹窗中取消反馈
  const handleCancelFeedback = async () => {
    if (!selectedService.value) return;
    
    const isProblem = selectedService.value.type === 'problem';
    const confirmMessage = isProblem ? '确定要取消这个反馈吗？取消后将无法恢复。' : '确定要取消这个报修申请吗？取消后将无法恢复。';
    // 改为自定义弹窗，尺寸受控
    openCancelConfirm(isProblem ? 'problem' : 'repair', selectedService.value.originalId);
    return;
    
    /* 旧内置确认逻辑保留作参考，已被自定义弹窗替代
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        ElMessage.warning('请先登录');
        return;
      }

      const apiUrl = isProblem 
        ? `/api/problem/feedback/${selectedService.value.originalId}/cancel`
        : `/api/repair/feedback/${selectedService.value.originalId}/cancel`;

      const response = await fetch(apiUrl, {
        method: 'PUT',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      });

      if (response.ok) {
        const result = await response.json();
        if (result.code === 0) {
          ElMessage.success(isProblem ? '反馈已取消' : '报修申请已取消');
          // 关闭弹窗
          closeModal();
          // 重新获取数据
          await fetchUserServices();
        } else {
          ElMessage.error(result.msg || '取消失败');
        }
      } else {
        ElMessage.error('取消失败');
      }
    } catch (error) {
      console.error('取消失败:', error);
      ElMessage.error('取消失败');
    }
  };
  */
  };

// 自定义取消确认弹窗（受容器尺寸约束）
const openCancelConfirm = (type, id) => {
  pendingCancel.value = { type, id };
  confirmCancelMessage.value = type === 'problem'
    ? '确定要取消这个反馈吗？取消后将无法恢复。'
    : '确定要取消这个报修申请吗？取消后将无法恢复。';
  showConfirmCancel.value = true;
};

const closeCancelConfirm = () => {
  showConfirmCancel.value = false;
  pendingCancel.value = { type: '', id: null };
  confirmCancelMessage.value = '';
};

const proceedCancel = async () => {
  if (!pendingCancel.value.id) {
    closeCancelConfirm();
    return;
  }
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      toast.value = { show: true, text: '请先登录', type: 'error' };
      setTimeout(() => (toast.value.show = false), 1500);
      closeCancelConfirm();
      return;
    }
    const isProblem = pendingCancel.value.type === 'problem';
    const apiUrl = isProblem
      ? `/api/problem/feedback/${pendingCancel.value.id}/cancel`
      : `/api/repair/feedback/${pendingCancel.value.id}/cancel`;

    const response = await fetch(apiUrl, {
      method: 'PUT',
      headers: { 'Authorization': `Bearer ${token}` }
    });

    if (response.ok) {
      const result = await response.json();
      if (result.code === 0) {
        toast.value = { show: true, text: (isProblem ? '反馈已取消' : '报修申请已取消'), type: 'success' };
        setTimeout(() => (toast.value.show = false), 1500);
        if (showModal.value) closeModal();
        await fetchUserServices();
      } else {
        toast.value = { show: true, text: (result.msg || '取消失败'), type: 'error' };
        setTimeout(() => (toast.value.show = false), 1500);
      }
    } else {
      toast.value = { show: true, text: '取消失败', type: 'error' };
      setTimeout(() => (toast.value.show = false), 1500);
    }
  } catch (e) {
    console.error('取消失败:', e);
    toast.value = { show: true, text: '取消失败', type: 'error' };
    setTimeout(() => (toast.value.show = false), 1500);
  } finally {
    closeCancelConfirm();
  }
};

// 显示toast提示的方法
const showToastMessage = (message, type = 'success') => {
  toastMessage.value = message;
  toastType.value = type;

  switch (type) {
    case 'success':
      toastIcon.value = '✓';
      break;
    case 'error':
      toastIcon.value = '✕';
      break;
    case 'warning':
      toastIcon.value = '⚠';
      break;
    default:
      toastIcon.value = 'ℹ';
  }

  showToast.value = true;

  // 3秒后自动隐藏
  setTimeout(() => {
    hideToast();
  }, 3000);
};

// 隐藏toast
const hideToast = () => {
  showToast.value = false;
};
</script>

<style scoped>
/* 基础样式复用 */
.activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  /* 隐藏式滚动：允许滚动但不显示滚动条 */
  overflow-y: auto;
  -ms-overflow-style: none; /* IE/Edge */
  scrollbar-width: none;    /* Firefox */
  position: relative;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(15px);
}

.activity-page.activity-mobile-container::-webkit-scrollbar { /* Chrome/Safari */
  display: none;
}



.activity-top-bg {
  background: #FFF8E1;
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow: 0 2px 12px var(--primary)11;
  padding-bottom: 16px;
  position: relative;
}

/* 顶部栏样式 */
.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  background: #fff;
  border-bottom: 1.5px solid #FFE0A3;
  padding: 0 14px;
  position: relative;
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

.back-btn, .my-join-btn {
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
}

.back-btn {
  text-align: left;
  padding-right: 10px;
}

.my-join-btn {
  text-align: right;
  padding-left: 10px;
}

.my-join-btn.active {
  background: #FFF8E1;
  color: #FF7D00;
}

.back-btn:hover, .my-join-btn:hover {
  background: #fff3e0;
}

/* 艺术字标题 */
.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 18px 0;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', cursive;
  font-size: 28px;
  font-weight: bold;
  color: var(--primary);
  text-shadow: 0 2px 8px rgba(255, 167, 38, 0.3);
  letter-spacing: 2px;
  margin-right: 10px;
  line-height: 1.2;
}

.activity-logo-title {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.2);
  margin-left: 2px;
}

/* 退出按钮 */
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
  box-shadow: 0 2px 8px var(--primary)22;
  cursor: pointer;
  transition: background 0.2s, transform 0.2s;
  padding: 0;
  letter-spacing: 2px;
}

.exit-btn:hover {
  background: var(--primary-light);
  transform: scale(1.08);
}

/* 服务状态标签页 */
.service-tabs {
  display: flex;
  gap: 8px;
  overflow-x: auto;
  padding: 12px 20px;
  margin-bottom: 12px;
  scrollbar-width: none; /* 隐藏滚动条 */
  background: #fff;
  position: relative;
}

.service-tabs::-webkit-scrollbar {
  display: none;
}

.tab-btn {
  padding: 8px 16px;
  background: #fff;
  border: 1.5px solid #FFE0A3;
  border-radius: 20px;
  color: #666;
  font-size: 14px;
  white-space: nowrap;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn.active {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}

/* 服务列表容器 */
.service-list-container {
  padding: 0 20px;
  margin-top: 12px;
}



/* 服务项 */
.service-item {
  display: flex;
  gap: 12px;
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  cursor: pointer;
  transition: transform 0.2s;
  margin-bottom: 12px;
}

.service-item:hover {
  transform: translateY(-2px);
}

/* 服务类型图标 */
.service-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  flex-shrink: 0;
}

.type-repair {
  background: #FF7D00;
}

.type-problem {
  background: #FF5252;
}

.type-payment {
  background: #26A69A;
}

.type-guide {
  background: #5C6BC0;
}

.icon-repair::before {
  content: "🛠️";
}

.icon-problem::before {
  content: "⚠️";
}

.icon-payment::before {
  content: "💸";
}

.icon-guide::before {
  content: "📖";
}

/* 服务信息 */
.service-info {
  flex: 1;
}

.service-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.service-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.service-status {
  font-size: 13px;
  padding: 2px 8px;
  border-radius: 4px;
}

.status-processing {
  background: #FFF3E0;
  color: #FF7D00;
}

.status-completed {
  background: #E0F2F1;
  color: #26A69A;
}

.status-cancelled {
  background: #ECEFF1;
  color: #607D8B;
}

.service-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
  line-height: 1.4;
}

.service-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
}

/* 服务操作区域 */
.service-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 取消按钮 */
.cancel-btn {
  background: #ff4757;
  color: #fff;
  border: none;
  border-radius: 6px;
  padding: 6px 12px;
  font-size: 12px;
  cursor: pointer;
  transition: background 0.2s;
  white-space: nowrap;
}

.cancel-btn:hover {
  background: #ff3742;
}

/* 右侧箭头 */
.service-arrow {
  display: flex;
  align-items: center;
  color: #ccc;
  cursor: pointer;
}

.icon-right-arrow::before {
  content: "→";
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
  text-align: center;
}

.loading-icon {
  font-size: 48px;
  margin-bottom: 12px;
  animation: spin 1s linear infinite;
}

.loading-text {
  font-size: 15px;
  margin-bottom: 20px;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
  text-align: center;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.empty-text {
  font-size: 15px;
  margin-bottom: 20px;
}

.empty-btn {
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 24px;
  padding: 10px 24px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.3);
  transition: background 0.2s;
}

.empty-btn:hover {
  background: var(--primary-light);
}

/* 自定义弹窗样式 */
.modal-overlay {
  position: absolute;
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
  border-radius: 32px;
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  box-sizing: border-box;
  overflow: hidden;
}

.modal-content {
  background: #fff;
  border-radius: 16px;
  width: 85%;
  max-width: 340px;
  max-height: 600px;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  animation: modalSlideIn 0.3s ease-out;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: scale(0.8) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0);
  }
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #FFF8E1;
}

.modal-title {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary);
  margin: 0;
  flex: 1;
}

.modal-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #999;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: background 0.2s;
}

.modal-close:hover {
  background: #f0f0f0;
}

.modal-body {
  padding: 20px;
  max-height: 60vh;
  overflow-y: auto;
}

.service-detail-content {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
}

.detail-section {
  margin-bottom: 20px;
}

.detail-section h4 {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary);
  margin-bottom: 12px;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 8px;
}

.detail-section p {
  margin-bottom: 8px;
}

.detail-section strong {
  color: #333;
}

.progress-section {
  margin-top: 16px;
}

.progress-section h5 {
  font-size: 14px;
  font-weight: bold;
  color: #666;
  margin-bottom: 8px;
}

.progress-list {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 12px;
}

.progress-item {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}

.progress-item:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.progress-time {
  font-size: 12px;
  color: #999;
  min-width: 80px;
  flex-shrink: 0;
}

.progress-text {
  font-size: 13px;
  color: #333;
  flex: 1;
}

.guide-content {
  margin-top: 12px;
}

.guide-content h5 {
  font-size: 14px;
  font-weight: bold;
  color: #666;
  margin-bottom: 8px;
}

.guide-steps {
  background: #f9f9f9;
  border-radius: 8px;
  padding: 12px;
  white-space: pre-line;
  font-size: 13px;
  line-height: 1.5;
}

.modal-footer {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
}

.modal-btn {
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 8px 20px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.modal-btn:hover {
  background: var(--primary-light);
}

.modal-cancel-btn {
  background: #ff4757;
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 8px 20px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
  margin-right: 12px;
}

.modal-cancel-btn:hover {
  background: #ff3742;
}

/* 轻提示（Toast） */
.toast {
  position: absolute;
  bottom: 20px;
  left: 50%;
  transform: translateX(-50%);
  max-width: 80%;
  background: rgba(0, 0, 0, 0.8);
  color: #fff;
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 13px;
  z-index: 1200;
}
.toast.success { background: rgba(76, 175, 80, 0.9); }
.toast.error { background: rgba(244, 67, 54, 0.9); }

/* 箭头图标 */
.icon-arrow::before {
  content: "←";
  font-size: 18px;
}

/* 分页组件样式 */
.pagination-container {
  margin-top: 20px;
  padding: 16px 0;
  border-top: 1px solid #f0f0f0;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  position: relative;
  z-index: 10; /* 降低z-index，确保不会覆盖标签 */
  margin-bottom: 20px; /* 底部留出空间 */
  flex-shrink: 0; /* 防止分页组件被压缩 */
  /* 确保分页组件不会遮挡上方内容 */
  clear: both;
  width: 100%;
}

.pagination-info {
  text-align: center;
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}

.pagination-controls {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  flex-wrap: wrap;
}

.pagination-btn {
  padding: 8px 12px;
  background: #fff;
  border: 1.5px solid #FFE0A3;
  border-radius: 8px;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.pagination-btn:hover:not(:disabled) {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}

.pagination-btn:disabled {
  background: #f5f5f5;
  color: #ccc;
  border-color: #eee;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-number-btn {
  width: 36px;
  height: 36px;
  background: #fff;
  border: 1.5px solid #FFE0A3;
  border-radius: 8px;
  color: #666;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-number-btn:hover {
  background: #FFF3E0;
  border-color: var(--primary);
}

.page-number-btn.active {
  background: var(--primary);
  color: #fff;
  border-color: var(--primary);
}

/* 响应式设计 */
@media (max-width: 400px) {
  .pagination-controls {
    flex-direction: column;
    gap: 12px;
  }
  
  .page-numbers {
    order: 2;
  }
  
  .pagination-btn {
    order: 1;
  }
}

/* 页面内提示样式 */
.toast-notification {
  position: fixed;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 16px;
  padding: 16px 20px;
  display: flex;
  align-items: center;
  gap: 12px;
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(255, 193, 7, 0.15);
  z-index: 1000;
  max-width: 320px;
  animation: toastSlideIn 0.4s ease-out;
}

.toast-notification.success {
  border-color: rgba(76, 175, 80, 0.3);
  box-shadow: 0 8px 32px rgba(76, 175, 80, 0.15);
}

.toast-notification.error {
  border-color: rgba(244, 67, 54, 0.3);
  box-shadow: 0 8px 32px rgba(244, 67, 54, 0.15);
}

.toast-notification.warning {
  border-color: rgba(255, 152, 0, 0.3);
  box-shadow: 0 8px 32px rgba(255, 152, 0, 0.15);
}

.toast-icon {
  font-size: 20px;
  font-weight: bold;
  min-width: 24px;
  text-align: center;
}

.toast-notification.success .toast-icon {
  color: #4CAF50;
}

.toast-notification.error .toast-icon {
  color: #F44336;
}

.toast-notification.warning .toast-icon {
  color: #FF9800;
}

.toast-content {
  flex: 1;
  font-size: 14px;
  color: #333;
  line-height: 1.4;
}

.toast-close {
  background: none;
  border: none;
  font-size: 18px;
  color: #666;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.2s ease;
}

.toast-close:hover {
  background: rgba(0, 0, 0, 0.1);
  color: #333;
}

@keyframes toastSlideIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(-20px);
  }
}
</style>  


