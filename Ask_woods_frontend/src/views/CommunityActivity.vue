<template>
  <div class="activity-page activity-mobile-container">
    <div class="activity-top-bg">
      <header class="activity-header">
        <button class="exit-btn" @click="handleExit" title="退出">退出</button>
        <span class="header-title">小飞社区导航</span>
        <button class="my-join-btn" @click="goMyJoin" title="我的报名">我的报名</button>
      </header>
      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">社区活动</h1>
        <img src="@/assets/logo.jpg" alt="logo" class="activity-logo-title" />
      </div>
      <!-- 搜索区 -->
      <div class="activity-search">
        <div class="search-row">
          <input v-model="search" @keyup.enter="doSearch" placeholder="搜索活动/关键字" class="search-input" />
          <button class="search-btn-ellipse" @click="doSearch">搜索</button>
        </div>
        <div class="search-log" v-if="searchLog">
          {{ searchLog }}
        </div>
        <div class="date-row">
          <input type="date" v-model="dateRange[0]" class="date-input" />
          <span class="date-sep">至</span>
          <input type="date" v-model="dateRange[1]" class="date-input" />
        </div>
      </div>
    </div>

    <!-- 推荐活动横滑区块，作为排行榜前三 -->
    <section class="activity-recommend">
      <div class="recommend-header">
        <div class="recommend-title">
          <i class="fire-icon">🔥</i>
          <span class="title-text">热门活动</span>
          <span class="activity-count">{{ rankList.length }}个活动</span>
          <div class="title-decoration"></div>
        </div>
        <div class="recommend-subtitle">
          <i class="star-icon">⭐</i>
          精选热门 · 限时体验
          <i class="star-icon">⭐</i>
        </div>
      </div>

      <div class="recommend-scroll-container">
        <div class="recommend-scroll" @scroll="handleScroll">
          <div
            v-for="(item, index) in rankList.slice(0, 6)"
            :key="item.activity_id"
            class="hot-horizontal-card"
            @click="goDetail(item.activity_id)"
            :style="{ animationDelay: `${index * 0.1}s` }"
          >
            <div class="hot-rank-badge">{{ index + 1 }}</div>
          <div class="hot-img-wrap">
            <img :src="item.cover_url" class="hot-img" @error="handleImageError" />
              <div class="hot-overlay"></div>
              <span v-if="item.is_hot" class="hot-flag-abs">
                <i class="fire-icon-small">🔥</i>
                HOT
              </span>
              <div class="hot-stats">
                <span class="hot-participants">
                  <i class="user-icon">👥</i>
                  {{ item.enroll_count || 0 }}
                </span>
              </div>
          </div>
          <div class="hot-info">
            <div class="hot-title">{{ item.title }}</div>
              <div class="hot-meta">
                <span class="hot-time">
                  <i class="calendar-icon">📅</i>
                  {{ item.activity_time && item.activity_time.split('T')[0] }}
                </span>
                <span class="hot-location" v-if="item.location">
                  <i class="location-icon">📍</i>
                  {{ item.location }}
                </span>
          </div>
            </div>
          </div>
        </div>

        <!-- 滚动指示器 -->
        <div class="scroll-indicator">
          <div
            class="indicator-dot"
            v-for="n in Math.ceil(rankList.length / 3)"
            :key="n"
            :class="{ active: n - 1 === activeIndicator }"
            @click="scrollToCard(n - 1)"
          ></div>
        </div>

        <!-- 滚动提示 -->
        <div v-if="rankList.length > 3" class="scroll-hint">
          <div class="scroll-arrow">← 滑动查看更多 →</div>
        </div>
      </div>
    </section>

    <!-- 分类Tab -->
    <nav class="activity-tabs-new">
      <span
        v-for="cat in CATEGORIES"
        :key="cat"
        :class="['tab-btn', {active: cat === activeTab}]"
        @click="switchTab(cat)"
      >
        {{ cat }}
      </span>
    </nav>

    <!-- 活动列表 - 分页显示 -->
    <section class="activity-list">
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <div class="loading-spinner"></div>
        <p class="loading-text">正在加载活动...</p>
      </div>

      <!-- 无数据状态 -->
      <div v-else-if="currentPageList.length === 0" class="no-activities">
        <div class="no-data-icon">📅</div>
        <h3 class="no-data-title">暂无相关活动</h3>
        <p class="no-data-desc">
          {{ search || dateRange[0] || dateRange[1] ? '试试调整搜索条件或日期范围' : '暂时没有活动，敬请期待' }}
        </p>
        <button v-if="search || dateRange[0] || dateRange[1]" class="clear-filter-btn" @click="clearFilters">
          清除筛选条件
        </button>
      </div>

      <!-- 活动列表 -->
      <div v-else v-for="item in currentPageList" :key="item.activity_id" class="activity-card horizontal-card" @click="goDetail(item.activity_id)">
        <img :src="item.cover_url" class="activity-img-horizontal" @error="handleImageError" loading="lazy" />
        <div class="activity-info-horizontal">
          <div class="activity-title">{{ item.title }}</div>
          <div class="activity-meta">
            <span class="activity-location"><i class="icon-place"></i>{{ item.location }}</span>
            <span class="activity-time">{{ item.activity_time && item.activity_time.split('T')[0] }}</span>
          </div>
        </div>
        <button
          v-if="item.status === 'not_joined'"
          class="join-btn-horizontal"
          @click.stop="askJoin(item.activity_id)"
          :disabled="loading"
        >
          {{ loading ? '处理中...' : '报名' }}
        </button>
        <span v-else class="joined-status">已报名</span>
      </div>
    </section>
    <!-- 分页导航放到页面最底部 -->
    <div class="pagination-container bottom-pagination">
      <div class="pagination-info">
        <span>第 {{ currentPage }} 页，共 {{ totalPages }} 页</span>
      </div>
      <div class="pagination-buttons">
        <button class="pagination-btn" :disabled="currentPage === 1" @click="goFirstPage">首页</button>
        <button class="pagination-btn" :disabled="currentPage === 1" @click="goPrevPage">上一页</button>
        <button class="pagination-btn" :disabled="currentPage === totalPages" @click="goNextPage">下一页</button>
        <button class="pagination-btn" :disabled="currentPage === totalPages" @click="goLastPage">末页</button>
      </div>
    </div>
    <!-- 报名确认弹窗 -->
    <div v-if="showJoinConfirm" class="modal-mask">
      <div class="modal-dialog">
        <div class="modal-title">你确定要报名吗？</div>
        <div class="modal-actions">
          <button class="modal-btn confirm" @click="doJoin">确定</button>
          <button class="modal-btn cancel" @click="cancelJoinConfirm">取消</button>
        </div>
      </div>
    </div>
    
    <!-- 报名成功提示弹窗 -->
    <div v-if="showSuccessMessage" class="modal-mask">
      <div class="modal-dialog success-dialog">
        <div class="modal-title success-title">
          <i class="success-icon">✓</i>
          报名成功！
        </div>
        <div class="modal-actions">
          <button class="modal-btn confirm" @click="closeSuccessMessage">确定</button>
        </div>
      </div>
    </div>

    <!-- 已报名提示弹窗 -->
    <div v-if="showAlreadyJoinedDialog" class="modal-mask">
      <div class="modal-dialog warning-dialog">
        <div class="modal-title warning-title">
          <i class="warning-icon">⚠️</i>
          你已经报名了这个活动！
        </div>
        <div class="modal-content">
          <p>该活动已在你的报名列表中。你可以选择：</p>
          <ul class="choice-list">
            <li>✅ <strong>保持报名</strong> - 继续参加这个活动</li>
            <li>❌ <strong>取消报名</strong> - 从报名列表中移除</li>
          </ul>
        </div>
        <div class="modal-actions">
          <button class="modal-btn cancel" @click="handleAlreadyJoinedChoice('keep')">保持报名</button>
          <button class="modal-btn confirm" @click="handleAlreadyJoinedChoice('cancel')">取消报名</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

// ==================== 常量定义 ====================
const CATEGORIES = ['全部', '公益', '亲子', '文体']
const DEFAULT_PAGE_SIZE = 3
const STORAGE_KEYS = {
  USER_ID: 'userId',
  TOKEN: 'token',
  MY_JOIN_LIST: 'myJoinList'
}
const API_ENDPOINTS = {
  ACTIVITIES: '/api/activities',
  ENROLL: '/api/participants/enroll',
  CANCEL_ENROLL: (activityId, userId) => `/api/participants/cancel/${activityId}/${userId}`
}

// ==================== 响应式数据 ====================
const router = useRouter()
const search = ref('')
const searchLog = ref('')
const activeTab = ref('全部')
const currentPage = ref(1)
const pageSize = ref(DEFAULT_PAGE_SIZE)
const loading = ref(false)

// 获取动态的userId
const getCurrentUserId = () => {
  return localStorage.getItem(STORAGE_KEYS.USER_ID) || 'test001'
}
const activities = ref([])
const dateRange = ref([null, null])

// 弹窗状态
const showJoinConfirm = ref(false)
const joinTargetId = ref(null)
const showSuccessMessage = ref(false)
const showAlreadyJoinedDialog = ref(false)
const alreadyJoinedActivityId = ref(null)

// ==================== 性能优化 ====================
// 搜索防抖定时器
let searchDebounceTimer = null
const DEBOUNCE_DELAY = 300

// 缓存数据
const activitiesCache = ref([])
const lastFetchTime = ref(0)
const CACHE_DURATION = 5 * 60 * 1000 // 5分钟缓存

// ==================== 弹窗管理函数 ====================
function askJoin(activity_id) {
  const joinedSet = getJoinedSetFromLocal()
  if (joinedSet.has(activity_id)) {
    showToast('你已报名该活动，无需重复报名')
    applyJoinedStatus()
    return
  }
  joinTargetId.value = activity_id
  showJoinConfirm.value = true
}

function doJoin() {
  if (joinTargetId.value) {
    join(joinTargetId.value)
    showJoinConfirm.value = false
    joinTargetId.value = null
    showSuccessMessage.value = true
  }
}

function cancelJoinConfirm() {
  showJoinConfirm.value = false
  joinTargetId.value = null
}

function closeSuccessMessage() {
  showSuccessMessage.value = false
}

function openAlreadyJoinedDialog(activityId) {
  alreadyJoinedActivityId.value = activityId
  showAlreadyJoinedDialog.value = true
}

function handleAlreadyJoinedChoice(choice) {
  showAlreadyJoinedDialog.value = false

  if (choice === 'cancel') {
    // 用户选择取消报名
    if (alreadyJoinedActivityId.value) {
      cancelJoin(alreadyJoinedActivityId.value)
    }
  } else {
    // 用户选择保持报名
    showToast('报名状态已同步，你已报名该活动')
  }

  alreadyJoinedActivityId.value = null
}

// ==================== 错误处理函数 ====================
function showToast(message, type = 'info') {
  // 可以替换为更现代的toast组件
  const prefix = {
    error: '❌ ',
    success: '✅ ',
    warning: '⚠️ ',
    info: 'ℹ️ '
  }[type] || ''

  alert(prefix + message)
}

function handleApiError(error, context = '') {
  console.error(`API错误 ${context}:`, error)

  let message = '操作失败，请稍后重试'
  let type = 'error'

  if (error.response) {
    // 服务器响应错误
    const status = error.response.status
    const data = error.response.data

    switch (status) {
      case 400:
        message = data?.msg || '请求参数错误'
        break
      case 401:
        message = '登录已过期，请重新登录'
        // 可以在这里添加跳转到登录页面的逻辑
        break
      case 403:
        message = '权限不足，无法执行此操作'
        break
      case 404:
        message = '请求的资源不存在'
        break
      case 500:
        message = '服务器内部错误，请稍后重试'
        break
      default:
        message = data?.msg || `请求失败 (${status})`
    }
  } else if (error.request) {
    // 网络错误
    message = '网络连接失败，请检查网络连接'
  }

  showToast(message, type)
  return message
}

function validateActivityData(activity) {
  if (!activity) {
    throw new Error('活动数据为空')
  }

  const requiredFields = ['activity_id', 'title']
  for (const field of requiredFields) {
    if (!activity[field]) {
      throw new Error(`活动数据缺少必要字段: ${field}`)
    }
  }

  return true
}

function safeExecute(fn, errorHandler = null, context = '') {
  try {
    return fn()
  } catch (error) {
    console.error(`执行错误 ${context}:`, error)
    if (errorHandler) {
      errorHandler(error)
    } else {
      showToast('操作执行失败', 'error')
    }
    return null
  }
}

function getStorageItem(key, defaultValue = null) {
  try {
    const item = localStorage.getItem(key)
    return item ? JSON.parse(item) : defaultValue
  } catch (error) {
    console.warn(`Failed to parse localStorage item: ${key}`, error)
    return defaultValue
  }
}

function setStorageItem(key, value) {
  try {
    localStorage.setItem(key, JSON.stringify(value))
  } catch (error) {
    console.warn(`Failed to set localStorage item: ${key}`, error)
  }
}

// ==================== 性能优化函数 ====================
// 防抖搜索
function debouncedSearch() {
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
  }
  searchDebounceTimer = setTimeout(() => {
    // 搜索时重置到第一页
    currentPage.value = 1
    updateSearchLog()
  }, DEBOUNCE_DELAY)
}

// 更新搜索日志
function updateSearchLog() {
  if (!search.value.trim() && !dateRange.value[0] && !dateRange.value[1]) {
    searchLog.value = '请输入搜索内容或选择日期范围'
  } else {
    searchLog.value = `已为您搜索：${search.value.trim() || '全部'}`
  }
}

// 检查缓存是否有效
function isCacheValid() {
  return activitiesCache.value.length > 0 &&
         (Date.now() - lastFetchTime.value) < CACHE_DURATION
}

// 从缓存加载数据
function loadFromCache() {
  if (isCacheValid()) {
    activities.value = [...activitiesCache.value]
    applyJoinedStatus()
    console.log('从缓存加载活动数据')
    return true
  }
  return false
}

// 保存到缓存
function saveToCache(data) {
  activitiesCache.value = [...data]
  lastFetchTime.value = Date.now()
}

onMounted(() => {
  fetchActivitiesFromBackend()

  // 初始化滚动监听
  nextTick(() => {
    const scrollContainer = document.querySelector('.recommend-scroll')
    if (scrollContainer) {
      scrollContainer.addEventListener('scroll', handleScroll)
    }
  })
})

// 组件卸载时清理监听器
onUnmounted(() => {
  const scrollContainer = document.querySelector('.recommend-scroll')
  if (scrollContainer) {
    scrollContainer.removeEventListener('scroll', handleScroll)
  }
})

// ==================== 监听器 ====================
// 监听搜索输入，实现防抖
watch(search, () => {
  debouncedSearch()
})

// 滚动指示器状态
const activeIndicator = ref(0)

// 监听热门活动滚动
function handleScroll() {
  const scrollContainer = document.querySelector('.recommend-scroll')
  if (scrollContainer) {
    const scrollLeft = scrollContainer.scrollLeft
    const cardWidth = 240 + 12 // 卡片宽度 + gap (减小后的尺寸)
    const activeIndex = Math.round(scrollLeft / cardWidth)
    activeIndicator.value = Math.min(activeIndex, 5) // 最大5个指示器
  }
}

// 滚动到指定位置
function scrollToCard(index) {
  const scrollContainer = document.querySelector('.recommend-scroll')
  if (scrollContainer) {
    const cardWidth = 240 + 12 // 卡片宽度 + gap (减小后的尺寸)
    scrollContainer.scrollTo({
      left: index * cardWidth,
      behavior: 'smooth'
    })
  }
}

// 监听日期范围变化
watch(dateRange, () => {
  currentPage.value = 1
  updateSearchLog()
}, { deep: true })

// 监听活动数据变化，自动保存缓存
watch(activities, (newActivities) => {
  if (newActivities && newActivities.length > 0) {
    saveToCache(newActivities)
  }
}, { deep: true })

// ==================== API调用函数 ====================
async function apiCall(endpoint, options = {}) {
  return safeExecute(async () => {
    const token = localStorage.getItem(STORAGE_KEYS.TOKEN)
    const defaultOptions = {
      headers: {
        'Content-Type': 'application/json',
        ...(token && { 'Authorization': `Bearer ${token}` })
      },
      timeout: 10000 // 10秒超时
    }

    const response = await axios({
      url: endpoint,
      ...defaultOptions,
      ...options
    })

    // 检查响应状态
    if (response.status >= 200 && response.status < 300) {
      return response
    } else {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }
  }, (error) => {
    handleApiError(error, `调用 ${endpoint}`)
    throw error
  }, 'API调用')
}

async function fetchActivitiesFromBackend(forceRefresh = false) {
  try {
    // 如果不是强制刷新，尝试从缓存加载
    if (!forceRefresh && loadFromCache()) {
      return
    }

    loading.value = true
    const response = await apiCall(API_ENDPOINTS.ACTIVITIES)

    console.log('API响应:', response.data)

    if (response.data && response.data.code === 0) {
      const payload = response.data.data
      let list = []

      if (Array.isArray(payload)) {
        list = payload
      } else if (payload && Array.isArray(payload.content)) {
        list = payload.content
      } else if (payload && Array.isArray(payload.items)) {
        list = payload.items
      } else {
        console.warn('无法识别的活动数据结构:', payload)
        list = []
      }

      const mappedActivities = list.map(mapActivity)
      activities.value = mappedActivities
      saveToCache(mappedActivities) // 保存到缓存
      applyJoinedStatus()
      console.log('解析后的活动数据:', activities.value)
    } else {
      console.warn('API返回数据格式不正确:', response.data)
      activities.value = []
    }
  } catch (error) {
    console.error('获取活动数据失败:', error)
    activities.value = []
    showToast('获取活动数据失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 验证和获取有效的图片URL
function getValidImageUrl(url) {
  if (!url || typeof url !== 'string') {
    return '/src/assets/logo.jpg'
  }

  // 检查是否是有效的HTTP/HTTPS URL且不是问题域名
  const urlPattern = /^https?:\/\/.+\.(jpg|jpeg|png|gif|webp|bmp)(\?.*)?$/i
  if (!urlPattern.test(url)) {
    return '/src/assets/logo.jpg'
  }

  // 排除已知问题域名
  const problematicDomains = ['th.bing.com', 'bing.com']
  try {
    const urlObj = new URL(url)
    if (problematicDomains.some(domain => urlObj.hostname.includes(domain))) {
      return '/src/assets/logo.jpg'
    }
    return url
  } catch {
    return '/src/assets/logo.jpg'
  }
}

// 处理图片加载错误
function handleImageError(event) {
  const img = event.target
  if (img.src.includes('picsum.photos') || img.src.includes('placeholder.com')) {
    img.src = '/src/assets/logo.jpg'
  } else if (!img.src.includes('/src/assets/')) {
    img.src = '/src/assets/logo.jpg'
  }
}

function mapActivity(act) {
  return safeExecute(() => {
    console.log('映射活动数据:', act)

    // 验证数据完整性
    if (!act) {
      throw new Error('活动数据为空')
    }

    const activity = {
      activity_id: act.activityId || act.activity_id || '',
      title: act.title || '未命名活动',
      description: act.description || '',
      // 修复：对齐后端字段名（activityTime/createdAt）并兼容旧字段
      activity_time: act.activityTime || act.createdAt || act.startTime || act.createAt || new Date().toISOString(),
      location: act.location || '未设置地点',
      category: typeof act.category === 'number' ? act.category : 0,
      // 修复：后端没有is_hot字段，根据参与人数判断
      is_hot: (act.currentParticipants || 0) > 20,
      // 修复：验证并处理cover_url字段，防止404错误
      cover_url: getValidImageUrl(act.coverUrl || act.cover_url),
      // 修复：使用currentParticipants作为enroll_count
      enroll_count: act.currentParticipants || act.enroll_count || 0,
      status: 'not_joined',
    }

    // 验证映射后的数据
    validateActivityData(activity)

    return activity
  }, (error) => {
    console.error('活动数据映射失败:', error, act)
    // 返回一个安全的默认活动对象
    return {
      activity_id: 'error_' + Date.now(),
      title: '数据加载失败',
      description: '活动信息暂时无法显示',
      activity_time: new Date().toISOString(),
      location: '未知地点',
      category: 0,
      is_hot: false,
      cover_url: '/src/assets/logo.jpg',
      enroll_count: 0,
      status: 'not_joined',
    }
  }, '活动数据映射')
}

// ==================== 本地存储管理 ====================
function getJoinedSetFromLocal() {
  const myList = getStorageItem(STORAGE_KEYS.MY_JOIN_LIST, [])
  return new Set(myList.map(a => a.activity_id))
}

function applyJoinedStatus() {
  const joinedSet = getJoinedSetFromLocal()
  activities.value = activities.value.map(activity =>
    joinedSet.has(activity.activity_id)
      ? { ...activity, status: 'joined' }
      : { ...activity, status: 'not_joined' }
  )
}

function addToJoinedList(activity) {
  const myList = getStorageItem(STORAGE_KEYS.MY_JOIN_LIST, [])
  if (!myList.some(a => a.activity_id === activity.activity_id)) {
    myList.push({
      activity_id: activity.activity_id,
      title: activity.title,
      activity_time: activity.activity_time,
      location: activity.location,
      cover_url: activity.cover_url
    })
    setStorageItem(STORAGE_KEYS.MY_JOIN_LIST, myList)
  }
}

function removeFromJoinedList(activityId) {
  const myList = getStorageItem(STORAGE_KEYS.MY_JOIN_LIST, [])
  const filteredList = myList.filter(a => a.activity_id !== activityId)
  setStorageItem(STORAGE_KEYS.MY_JOIN_LIST, filteredList)
}

// ==================== 计算属性 ====================
const activityList = computed(() => {
  let list = activities.value

  // 分类筛选
  if (activeTab.value !== '全部') {
    const tabIndex = CATEGORIES.indexOf(activeTab.value) - 1
    list = list.filter(item => item.category === tabIndex)
  }

  // 关键字搜索
  if (search.value.trim()) {
    const searchTerm = search.value.toLowerCase()
    list = list.filter(item =>
      item.title.toLowerCase().includes(searchTerm) ||
      (item.description && item.description.toLowerCase().includes(searchTerm))
    )
  }

  // 日期范围筛选
  if (dateRange.value[0] && dateRange.value[1]) {
    const start = new Date(dateRange.value[0])
    const end = new Date(dateRange.value[1])
    list = list.filter(item => {
      const activityTime = new Date(item.activity_time)
      return activityTime >= start && activityTime <= end
    })
  }

  return list
})

const rankList = computed(() => {
  return [...activityList.value]
    .sort((a, b) => (b.enroll_count || 0) - (a.enroll_count || 0))
    .slice(0, 6)
})

const currentPageList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return activityList.value.slice(start, end)
})

const totalPages = computed(() => Math.ceil(activityList.value.length / pageSize.value))
const hasMorePages = computed(() => currentPage.value < totalPages.value)
const hasPrevPage = computed(() => currentPage.value > 1)

const switchTab = (tab) => { activeTab.value = tab; currentPage.value = 1 }
const goFirstPage = () => { currentPage.value = 1 }
const goPrevPage = () => { if (hasPrevPage.value) currentPage.value-- }
const goNextPage = () => { if (hasMorePages.value) currentPage.value++ }

async function join(activityId) {
  try {
    // 二次校验避免并发重复点击
    const joinedSet = getJoinedSetFromLocal()
    if (joinedSet.has(activityId)) {
      showToast('你已报名该活动，无需重复报名')
      applyJoinedStatus()
      return
    }

    const token = localStorage.getItem(STORAGE_KEYS.TOKEN)
    if (!token) {
      showToast('请先登录')
      return
    }

    // 调用后端报名接口
    const response = await apiCall(API_ENDPOINTS.ENROLL, {
      method: 'POST',
      data: {
        activityId,
        userId: getCurrentUserId()
      }
    })

    if (response.data.code === 0) {
      // 报名成功处理
      const joinedActivity = activities.value.find(a => a.activity_id === activityId) || {
        activity_id: activityId,
        title: '活动',
        activity_time: new Date().toISOString(),
        location: '活动地点',
        cover_url: ''
      }

      // 更新UI状态
      activities.value = activities.value.map(activity =>
        activity.activity_id === activityId
          ? { ...activity, status: 'joined' }
          : activity
      )

      // 更新本地存储
      addToJoinedList(joinedActivity)

      // 刷新活动列表
      await fetchActivitiesFromBackend()
      applyJoinedStatus()

      console.log('报名成功！')
    } else {
      handleJoinError(response.data, activityId)
    }
  } catch (error) {
    console.error('报名出错:', error)
    showToast('报名出错：网络连接失败，请检查网络连接')
  }
}

function handleJoinError(result, activityId) {
  if (result.msg && result.msg.includes('已报名')) {
    // 更新本地状态为已报名
    activities.value = activities.value.map(activity =>
      activity.activity_id === activityId
        ? { ...activity, status: 'joined' }
        : activity
    )

    // 添加到本地存储
    const activity = activities.value.find(a => a.activity_id === activityId)
    if (activity) {
      addToJoinedList(activity)
    }

    // 显示自定义对话框让用户选择
    openAlreadyJoinedDialog(activityId)
  } else {
    showToast('报名失败：' + (result.msg || '未知错误'))
  }
}
async function cancelJoin(activityId) {
  try {
    const token = localStorage.getItem(STORAGE_KEYS.TOKEN)
    if (!token) {
      showToast('请先登录')
      return
    }

    // 调用后端取消报名接口
    const response = await apiCall(API_ENDPOINTS.CANCEL_ENROLL(activityId, getCurrentUserId()), {
      method: 'PUT'
    })

    if (response.data.code === 0) {
      // 取消报名成功处理
      removeFromJoinedList(activityId)

      // 更新UI状态
      activities.value = activities.value.map(activity =>
        activity.activity_id === activityId
          ? { ...activity, status: 'not_joined' }
          : activity
      )

      // 刷新活动列表
      await fetchActivitiesFromBackend()
      applyJoinedStatus()

      showToast('取消报名成功！')
    } else {
      showToast('取消报名失败：' + (response.data.msg || '未知错误'))
    }
  } catch (error) {
    console.error('取消报名出错:', error)
    showToast('取消报名出错：网络连接失败，请检查网络连接')
  }
}

const recommendList = [
  { id: 1, img: 'https://picsum.photos/300/200?random=1', title: '社区老人关怀行动', time: '6月28日 09:00', isHot: true },
  { id: 2, img: 'https://picsum.photos/300/200?random=2', title: '亲子户外探索之旅', time: '6月29日 08:30', isHot: false },
  { id: 3, img: 'https://picsum.photos/300/200?random=3', title: '环保志愿者招募', time: '6月30日 14:00', isHot: true }
]

const doSearch = () => {
  // 立即执行搜索（用于回车键）
  if (searchDebounceTimer) {
    clearTimeout(searchDebounceTimer)
  }
  currentPage.value = 1
  updateSearchLog()
}

const goBack = () => { window.history.back() }
const goMyJoin = () => {
  router.push('/mycommunity')
}

const handleExit = () => {
  console.log('退出到ChatBox页面');
  router.push('/chatbox');
}

// 跳转详情页
function goDetail(id) {
  router.push({ path: `/activity-detail/${id}` })
}

const goToPage = (page) => {
  if (page !== '...' && page !== currentPage.value) {
    currentPage.value = page
  }
}
const goLastPage = () => {
  currentPage.value = totalPages.value
}

// 清除筛选条件
const clearFilters = () => {
  search.value = ''
  dateRange.value = [null, null]
  activeTab.value = '全部'
  currentPage.value = 1
  searchLog.value = ''
}

const pageNumbers = computed(() => {
  const pages = []
  if (totalPages.value <= 7) {
    for (let i = 1; i <= totalPages.value; i++) pages.push(i)
  } else {
    if (currentPage.value <= 4) {
      pages.push(1,2,3,4,5,'...',totalPages.value)
    } else if (currentPage.value >= totalPages.value - 3) {
      pages.push(1,'...',totalPages.value-4,totalPages.value-3,totalPages.value-2,totalPages.value-1,totalPages.value)
    } else {
      pages.push(1,'...',currentPage.value-1,currentPage.value,currentPage.value+1,'...',totalPages.value)
    }
  }
  return pages
})
</script>

<style scoped>
/* ==================== CSS变量定义 ==================== */
.activity-page.activity-mobile-container {
  /* 主色调 - 保持原有背景 */
  --primary-color: #FFA726;
  --primary-hover: #ffb84d;
  --primary-light: #FFE0A3;
  --primary-bg: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);

  /* 辅助色 - 优化色彩层次 */
  --success-color: #4CAF50;
  --success-bg: #e8f5e8;
  --warning-color: #FF9800;
  --error-color: #F44336;
  --text-primary: #2D3748;
  --text-secondary: #4A5568;
  --text-muted: #718096;
  --text-light: #A0AEC0;
  --bg-white: #FFFFFF;
  --bg-light: #FEFCF7;
  --bg-muted: #F7FAFC;
  --border-light: rgba(255, 193, 7, 0.08);
  --border-medium: rgba(255, 193, 7, 0.15);
  --border-heavy: rgba(255, 193, 7, 0.25);
  --glass-bg: rgba(255, 255, 255, 0.85);
  --glass-border: rgba(255, 193, 7, 0.12);

  /* 阴影系统 - 更精细的层次和更现代的阴影 */
  --shadow-xs: 0 1px 2px rgba(255, 167, 38, 0.08), 0 1px 1px rgba(255, 167, 38, 0.04);
  --shadow-sm: 0 2px 4px rgba(255, 167, 38, 0.12), 0 1px 3px rgba(255, 167, 38, 0.08);
  --shadow-md: 0 4px 8px rgba(255, 167, 38, 0.15), 0 2px 4px rgba(255, 167, 38, 0.1);
  --shadow-lg: 0 8px 16px rgba(255, 167, 38, 0.12), 0 4px 8px rgba(255, 167, 38, 0.08);
  --shadow-xl: 0 12px 24px rgba(255, 167, 38, 0.15), 0 6px 12px rgba(255, 167, 38, 0.1);
  --shadow-glow: 0 0 24px rgba(255, 167, 38, 0.2);
  --shadow-inner: inset 0 1px 2px rgba(255, 255, 255, 0.3), inset 0 -1px 2px rgba(255, 167, 38, 0.1);

  /* 尺寸系统 - 更精细的尺寸 */
  --border-radius-xs: 6px;
  --border-radius-sm: 8px;
  --border-radius-md: 12px;
  --border-radius-lg: 16px;
  --border-radius-xl: 20px;
  --border-radius-xxl: 28px;
  --border-radius-max: 36px;

  /* 间距系统 - 更舒适的间距 */
  --spacing-1: 4px;
  --spacing-2: 6px;
  --spacing-3: 8px;
  --spacing-4: 12px;
  --spacing-5: 16px;
  --spacing-6: 20px;
  --spacing-8: 28px;
  --spacing-10: 36px;
  --spacing-12: 48px;
  --spacing-16: 56px;

  /* 字体系统 - 更优雅的字体层次 */
  --font-size-xs: 12px;
  --font-size-sm: 14px;
  --font-size-base: 16px;
  --font-size-lg: 18px;
  --font-size-xl: 22px;
  --font-size-2xl: 28px;
  --font-size-3xl: 32px;
  --font-weight-normal: 400;
  --font-weight-medium: 500;
  --font-weight-semibold: 600;
  --font-weight-bold: 700;
  --font-weight-extra-bold: 800;
  --line-height-tight: 1.2;
  --line-height-normal: 1.4;
  --line-height-relaxed: 1.6;
  --line-height-loose: 1.8;

  /* 布局尺寸 */
  --container-width: 393px;
  --container-height: 852px;
  --content-max-width: 360px;
  --content-padding: 20px;

  width: var(--container-width);
  height: var(--container-height);
  margin: 0 auto;
  background: var(--primary-bg);
  border-radius: var(--border-radius-max);
  box-shadow:
    var(--shadow-xl),
    inset 0 1px 0 rgba(255, 255, 255, 0.4),
    inset 0 -1px 0 rgba(255, 167, 38, 0.05);
  padding-bottom: var(--spacing-10);
  font-family: 'SF Pro Display', 'PingFang SC', 'Microsoft YaHei', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  overflow-y: auto;
  overflow-x: hidden;
  position: relative;
  border: 1px solid var(--border-light);
  backdrop-filter: blur(20px);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;

  /* 隐藏滚动条但保持滚动功能 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE 10+ */

  /* 优化滚动体验 */
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;

  /* 增强的视觉效果 */
  background-attachment: fixed;
  background-size: cover;
  background-position: center;

  /* 更现代的边框效果 */
  border-image: linear-gradient(135deg, rgba(255, 167, 38, 0.2), rgba(255, 167, 38, 0.1), rgba(255, 167, 38, 0.2)) 1;

  /* 高级视觉增强 */
  box-shadow:
    var(--shadow-xl),
    inset 0 1px 0 rgba(255, 255, 255, 0.4),
    inset 0 -1px 0 rgba(255, 167, 38, 0.05),
    0 0 60px rgba(255, 167, 38, 0.08);

  /* 提升渲染性能 */
  will-change: scroll-position;
}
.activity-top-bg {
  margin-bottom: 20px;
}

/* ===================== */
/* 热门活动板块样式       */
/* ===================== */

.activity-recommend {
  margin: var(--spacing-4) auto var(--spacing-5) auto;
  max-width: var(--content-max-width);
  position: relative;
}

.recommend-header {
  margin-bottom: var(--spacing-3);
  text-align: center;
}

.recommend-title {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-2);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  margin-bottom: var(--spacing-1);
  position: relative;
}

.title-text {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.activity-count {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  background: rgba(255, 167, 38, 0.1);
  padding: var(--spacing-1) var(--spacing-2);
  border-radius: var(--border-radius-md);
  border: 1px solid rgba(255, 167, 38, 0.2);
  font-weight: var(--font-weight-medium);
}

.star-icon {
  font-size: var(--font-size-sm);
  opacity: 0.8;
  animation: twinkle 3s ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% {
    opacity: 0.6;
    transform: scale(1);
  }
  50% {
    opacity: 1;
    transform: scale(1.1);
  }
}

.fire-icon {
  font-size: var(--font-size-xl);
  animation: firePulse 2s ease-in-out infinite;
}

.fire-icon-small {
  font-size: var(--font-size-sm);
  animation: firePulse 1.5s ease-in-out infinite;
}

@keyframes firePulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.title-decoration {
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, var(--primary-color), #ff6b35, var(--primary-color));
  border-radius: 2px;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.3);
}

.recommend-subtitle {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
  opacity: 0.8;
  letter-spacing: 0.5px;
}

.recommend-scroll-container {
  position: relative;
  background: var(--glass-bg);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--glass-border);
  padding: var(--spacing-3);
  overflow: hidden;
}

.recommend-scroll {
  display: flex;
  gap: var(--spacing-3);
  overflow-x: auto;
  overflow-y: hidden;
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
  scrollbar-width: none;
  -ms-overflow-style: none;
  padding-bottom: var(--spacing-2);
  margin-bottom: var(--spacing-2);
}

.recommend-scroll::-webkit-scrollbar {
  display: none;
}

.hot-horizontal-card {
  display: flex;
  flex-direction: row;
  align-items: center;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: var(--border-radius-md);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  min-width: 240px;
  max-width: 280px;
  height: 90px;
  padding: var(--spacing-3);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255, 167, 38, 0.1);
  position: relative;
  overflow: hidden;
  flex-shrink: 0;
  animation: slideInFromBottom 0.6s cubic-bezier(0.4, 0, 0.2, 1) both;
}

.hot-horizontal-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 167, 38, 0.05), transparent);
  transition: left 0.6s ease;
  pointer-events: none;
}

.hot-horizontal-card:hover {
  box-shadow:
    var(--shadow-xl),
    0 0 40px rgba(255, 167, 38, 0.15);
  transform: translateY(-6px) scale(1.02);
  border-color: rgba(255, 167, 38, 0.3);
  background: rgba(255, 255, 255, 0.98);
}

.hot-horizontal-card:hover::before {
  left: 100%;
}

.hot-rank-badge {
  position: absolute;
  top: var(--spacing-1);
  left: var(--spacing-1);
  width: 22px;
  height: 22px;
  background: linear-gradient(135deg, #ff6b35, #ff4757);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-bold);
  box-shadow: var(--shadow-sm);
  z-index: 3;
  animation: rankBadgePulse 2s ease-in-out infinite;
}

@keyframes rankBadgePulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: var(--shadow-sm);
  }
  50% {
    transform: scale(1.1);
    box-shadow: var(--shadow-md);
  }
}

.hot-img-wrap {
  position: relative;
  width: 60px;
  height: 60px;
  border-radius: var(--border-radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  border: 2px solid rgba(255, 255, 255, 0.8);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  flex-shrink: 0;
  margin-right: var(--spacing-2);
}

.hot-img-wrap:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow-lg);
}

.hot-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: inherit;
  transition: transform 0.4s ease;
}

.hot-horizontal-card:hover .hot-img {
  transform: scale(1.1);
}

.hot-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.1), rgba(0, 0, 0, 0.2));
  opacity: 0;
  transition: opacity 0.3s ease;
  border-radius: inherit;
}

.hot-horizontal-card:hover .hot-overlay {
  opacity: 1;
}

.hot-flag-abs {
  position: absolute;
  top: var(--spacing-1);
  right: var(--spacing-1);
  background: linear-gradient(135deg, #ff4757, #ff3838);
  color: #fff;
  border-radius: var(--border-radius-sm);
  padding: var(--spacing-1) var(--spacing-1);
  font-size: 10px;
  font-weight: var(--font-weight-bold);
  z-index: 2;
  box-shadow: var(--shadow-sm);
  border: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  gap: 2px;
}

.hot-stats {
  position: absolute;
  bottom: var(--spacing-1);
  right: var(--spacing-1);
  z-index: 2;
}

.hot-participants {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: var(--spacing-1) var(--spacing-1);
  border-radius: var(--border-radius-sm);
  font-size: 9px;
  font-weight: var(--font-weight-medium);
  backdrop-filter: blur(8px);
}

.hot-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  z-index: 1;
  min-width: 0;
}

.hot-title {
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  font-size: var(--font-size-sm);
  margin-bottom: var(--spacing-1);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: var(--line-height-tight);
  transition: color 0.3s ease;
}

.hot-horizontal-card:hover .hot-title {
  color: var(--primary-color);
}

.hot-meta {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-1);
}

.hot-time,
.hot-location {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 10px;
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
}

.calendar-icon,
.location-icon,
.user-icon {
  font-size: 10px;
  opacity: 0.7;
}

/* 滚动指示器 */
.scroll-indicator {
  display: flex;
  justify-content: center;
  gap: var(--spacing-2);
  margin-top: var(--spacing-2);
  padding: var(--spacing-1);
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: var(--border-radius-md);
  border: 1px solid rgba(255, 167, 38, 0.2);
}

.indicator-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: rgba(255, 167, 38, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  border: 1px solid rgba(255, 167, 38, 0.2);
}

.indicator-dot::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: var(--primary-color);
  transform: translate(-50%, -50%);
  transition: all 0.3s ease;
}

.indicator-dot.active {
  background: var(--primary-color);
  transform: scale(1.3);
  box-shadow:
    0 0 12px rgba(255, 167, 38, 0.6),
    0 2px 6px rgba(255, 167, 38, 0.3);
  border-color: var(--primary-color);
}

.indicator-dot.active::before {
  width: 6px;
  height: 6px;
}

.indicator-dot:hover {
  background: var(--primary-hover);
  transform: scale(1.2);
  box-shadow: 0 0 8px rgba(255, 167, 38, 0.4);
}

/* 滚动提示 */
.scroll-hint {
  margin-top: var(--spacing-1);
  text-align: center;
}

.scroll-arrow {
  display: inline-flex;
  align-items: center;
  gap: var(--spacing-1);
  padding: var(--spacing-1) var(--spacing-3);
  background: rgba(255, 167, 38, 0.1);
  backdrop-filter: blur(8px);
  border-radius: var(--border-radius-md);
  border: 1px solid rgba(255, 167, 38, 0.2);
  color: var(--primary-color);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-medium);
  animation: bounce 2s ease-in-out infinite;
  cursor: default;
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

/* 卡片进入动画 */
@keyframes slideInFromBottom {
  0% {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.activity-rank,
.activity-search,
.activity-tabs,
.activity-list,
.pagination-container,
.page-info {
  margin-bottom: var(--spacing-4);
}
.activity-rank {
  margin-bottom: 28px;
}
.rank-list {
  display: flex;
  gap: 20px;
  justify-content: space-between;
}
.rank-card {
  flex: 1;
  min-width: 0;
}
.activity-search {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  justify-content: flex-start;
  background: var(--glass-bg);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--shadow-md);
  width: var(--content-max-width);
  max-width: 100%;
  margin: 0 auto var(--spacing-4) auto;
  padding: var(--spacing-3) var(--spacing-4);
  border: 1px solid var(--glass-border);
  position: relative;
  overflow: hidden;
}

.activity-search::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02), rgba(255, 167, 38, 0.01));
  pointer-events: none;
}

.search-row {
  display: flex;
  width: 100%;
  align-items: center;
  gap: var(--spacing-2);
  position: relative;
  z-index: 1;
}

.search-input {
  flex: 1;
  border: 2px solid transparent;
  outline: none;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(8px);
  font-size: var(--font-size-sm);
  padding: var(--spacing-2) var(--spacing-3);
  border-radius: var(--border-radius-md);
  height: 36px;
  min-width: 0;
  box-sizing: border-box;
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-inner);
}

.search-input:focus {
  border-color: var(--primary-color);
  background: rgba(255, 255, 255, 0.95);
  box-shadow:
    var(--shadow-inner),
    0 0 0 3px rgba(255, 167, 38, 0.1);
  transform: translateY(-1px);
}

.search-input::placeholder {
  color: var(--text-muted);
  font-weight: var(--font-weight-normal);
}

.search-btn-ellipse {
  height: 36px;
  min-width: 64px;
  padding: 0 var(--spacing-3);
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  border: none;
  border-radius: var(--border-radius-md);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  cursor: pointer;
  box-shadow: var(--shadow-md);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.search-btn-ellipse::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.search-btn-ellipse:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.search-btn-ellipse:hover::before {
  left: 100%;
}

.search-btn-ellipse:active {
  transform: translateY(0);
}
.search-log {
  margin: var(--spacing-2) 0 0 0;
  width: 100%;
  min-height: 36px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  border: 1px solid var(--primary-color);
  border-radius: var(--border-radius-md);
  color: var(--text-primary);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  line-height: var(--line-height-normal);
  display: flex;
  align-items: center;
  padding: var(--spacing-2) var(--spacing-3);
  box-sizing: border-box;
  white-space: pre-wrap;
  word-break: break-all;
  letter-spacing: 0.5px;
  box-shadow: var(--shadow-inner);
  position: relative;
  z-index: 1;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.search-log::before {
  content: '🔍';
  margin-right: var(--spacing-2);
  font-size: var(--font-size-lg);
  opacity: 0.7;
}

.date-row {
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  margin-top: var(--spacing-2);
  position: relative;
  z-index: 1;
}

.date-input {
  width: 110px;
  min-width: 0;
  padding: var(--spacing-2) var(--spacing-3);
  font-size: var(--font-size-xs);
  border-radius: var(--border-radius-sm);
  border: 1px solid transparent;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(8px);
  box-sizing: border-box;
  font-weight: var(--font-weight-medium);
  color: var(--text-primary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-inner);
  cursor: pointer;
  height: 32px;
}

.date-input:focus {
  border-color: var(--primary-color);
  background: rgba(255, 255, 255, 0.95);
  box-shadow:
    var(--shadow-inner),
    0 0 0 3px rgba(255, 167, 38, 0.1);
  transform: translateY(-1px);
}

.date-input:hover {
  border-color: var(--primary-color);
  background: rgba(255, 255, 255, 0.9);
}

.date-sep {
  color: var(--primary-color);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  margin: 0 var(--spacing-1);
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}
.activity-tabs-new {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  padding: var(--spacing-1);
  margin: 0 auto var(--spacing-5) auto;
  max-width: var(--content-max-width);
  border: 1px solid var(--glass-border);
  gap: var(--spacing-1);
  height: 48px;
  position: relative;
  overflow: hidden;
}

.activity-tabs-new::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02), rgba(255, 167, 38, 0.01));
  pointer-events: none;
}

.tab-btn {
  flex: 1;
  text-align: center;
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  color: var(--text-secondary);
  background: transparent;
  border: none;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-2) 0;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  height: 40px;
  line-height: 36px;
  position: relative;
  z-index: 1;
  backdrop-filter: blur(4px);
}

.tab-btn:hover {
  color: var(--primary-color);
  background: rgba(255, 167, 38, 0.05);
  transform: translateY(-1px);
}

.tab-btn.active {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  box-shadow:
    var(--shadow-md),
    0 0 0 1px rgba(255, 167, 38, 0.2);
  font-weight: var(--font-weight-semibold);
  transform: translateY(-1px);
}

.tab-btn.active::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0.05));
  border-radius: inherit;
  pointer-events: none;
}
.activity-list {
  width: 100%;
}
.activity-card.horizontal-card {
  display: flex;
  flex-direction: row;
  align-items: center;
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  margin-bottom: var(--spacing-6);
  padding: var(--spacing-4) var(--spacing-5);
  gap: var(--spacing-4);
  width: 100%;
  min-height: 80px;
  max-width: var(--content-max-width);
  margin-left: auto;
  margin-right: auto;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  border: 1px solid var(--glass-border);
  position: relative;
  overflow: hidden;
}

.activity-card.horizontal-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02), rgba(255, 167, 38, 0.01));
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

.activity-card.horizontal-card:hover {
  box-shadow:
    var(--shadow-xl),
    0 0 40px rgba(255, 167, 38, 0.15);
  transform: translateY(-4px) scale(1.01);
  border-color: rgba(255, 167, 38, 0.2);
  background: rgba(255, 255, 255, 0.95);
}

.activity-card.horizontal-card:hover::before {
  opacity: 1;
}
.activity-img-horizontal {
  width: 72px;
  height: 72px;
  border-radius: var(--border-radius-lg);
  object-fit: cover;
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
  border: 2px solid rgba(255, 255, 255, 0.8);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 1;
}

.activity-img-horizontal:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow-lg);
}

.activity-info-horizontal {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: var(--spacing-2);
  min-width: 0;
  position: relative;
  z-index: 1;
}

.activity-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: var(--line-height-tight);
  margin-bottom: var(--spacing-1);
  transition: color 0.3s ease;
}

.activity-card.horizontal-card:hover .activity-title {
  color: var(--primary-color);
}

.activity-meta {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: var(--spacing-3);
  font-weight: var(--font-weight-medium);
}

.activity-meta::before {
  content: '📍';
  font-size: var(--font-size-base);
  margin-right: var(--spacing-1);
}
.join-btn-horizontal {
  margin-left: var(--spacing-4);
  width: 64px;
  height: 32px;
  padding: 0;
  font-size: var(--font-size-sm);
  border-radius: var(--border-radius-md);
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  font-weight: var(--font-weight-semibold);
  border: none;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  align-self: center;
  box-shadow: var(--shadow-md);
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.join-btn-horizontal::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s;
}

.join-btn-horizontal:hover:not(:disabled) {
  transform: translateY(-2px) scale(1.05);
  box-shadow: var(--shadow-lg);
}

.join-btn-horizontal:hover:not(:disabled)::before {
  left: 100%;
}

.join-btn-horizontal:active:not(:disabled) {
  transform: translateY(0) scale(1.02);
}
.pagination-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: var(--spacing-8);
  padding: var(--spacing-4) var(--spacing-6);
}

.pagination-info {
  margin-bottom: var(--spacing-3);
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  background: var(--glass-bg);
  backdrop-filter: blur(8px);
  padding: var(--spacing-2) var(--spacing-4);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--glass-border);
}

.pagination-buttons {
  display: flex;
  gap: var(--spacing-2);
  align-items: center;
}

.pagination-btn {
  background: var(--glass-bg);
  backdrop-filter: blur(8px);
  color: var(--primary-color);
  border: 2px solid transparent;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-2) var(--spacing-4);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  min-width: 36px;
  height: 36px;
  margin: 0;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-sm);
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
}

.pagination-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.05), rgba(255, 167, 38, 0.02));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.pagination-btn:hover:not(:disabled) {
  border-color: var(--primary-color);
  background: rgba(255, 167, 38, 0.05);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.pagination-btn:hover:not(:disabled)::before {
  opacity: 1;
}

.pagination-btn.disabled,
.pagination-btn:disabled {
  background: rgba(255, 255, 255, 0.5);
  color: var(--text-muted);
  border: 1px solid var(--border-light);
  cursor: not-allowed;
  box-shadow: none;
  transform: none;
}

.pagination-btn.active {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  border-color: var(--primary-color);
  font-weight: var(--font-weight-semibold);
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.pagination-btn.active::before {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.1), rgba(255, 255, 255, 0.05));
  opacity: 1;
}
.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  background: var(--glass-bg);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-bottom: 1px solid var(--glass-border);
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0 var(--spacing-6);
  position: relative;
  box-shadow: var(--shadow-sm);
  border-radius: 0 0 var(--border-radius-lg) var(--border-radius-lg);
  margin-bottom: var(--spacing-4);
}


.activity-logo {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  margin: 0 10px 0 4px;
  box-shadow: 0 2px 8px #FFA72622;
}
.header-title {
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
  letter-spacing: 0.5px;
  flex: 1;
  text-align: center;
  margin-left: 0;
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-hover) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}


.my-join-btn {
  background: none;
  border: none;
  color: var(--primary-color);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-medium);
  cursor: pointer;
  padding: var(--spacing-2) var(--spacing-3);
  border-radius: var(--border-radius-md);
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}
.my-join-btn:hover {
  background: rgba(255, 167, 38, 0.1);
  transform: translateY(-1px);
  color: var(--primary-hover);
}
.my-join-btn:active {
  transform: translateY(0);
}
.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: var(--spacing-8) 0 var(--spacing-6) 0;
  padding: var(--spacing-4) var(--spacing-6);
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--glass-border);
  position: relative;
  overflow: hidden;
}

.activity-art-title-row::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.03), rgba(255, 167, 38, 0.01), rgba(255, 167, 38, 0.03));
  pointer-events: none;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', 'FZKai-Z03', 'KaiTi', cursive, sans-serif;
  font-size: var(--font-size-3xl);
  font-weight: var(--font-weight-extra-bold);
  color: var(--primary-color);
  text-shadow:
    0 3px 12px rgba(255, 167, 38, 0.4),
    0 2px 4px rgba(255, 167, 38, 0.3),
    0 1px 2px rgba(255, 255, 255, 0.8);
  letter-spacing: 4px;
  margin: 0 var(--spacing-4) 0 0;
  display: inline-block;
  line-height: var(--line-height-tight);
  position: relative;
  z-index: 1;
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.activity-logo-title {
  width: 52px;
  height: 52px;
  border-radius: var(--border-radius-lg);
  object-fit: cover;
  box-shadow:
    var(--shadow-lg),
    0 0 0 2px rgba(255, 167, 38, 0.15);
  margin-left: var(--spacing-2);
  position: relative;
  z-index: 1;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 2px solid rgba(255, 255, 255, 0.8);
}

.activity-logo-title:hover {
  transform: scale(1.05);
  box-shadow:
    var(--shadow-xl),
    0 0 0 3px rgba(255, 167, 38, 0.2);
}
.bottom-pagination {
  margin-top: 36px;
  margin-bottom: 0;
}
.exit-btn {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  border: none;
  border-radius: var(--border-radius-lg);
  width: 68px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  box-shadow: var(--shadow-md);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  padding: 0;
  letter-spacing: 1px;
  position: relative;
  overflow: hidden;
}

.exit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.exit-btn:hover {
  background: linear-gradient(135deg, var(--primary-hover), #ffc947);
  transform: translateY(-2px) scale(1.08);
  box-shadow: var(--shadow-lg);
}

.exit-btn:hover::before {
  left: 100%;
}

.exit-btn:active {
  transform: translateY(0) scale(1.05);
}
.pagination-btn.ellipsis {
  cursor: default;
  background: none;
  color: #aaa;
}
.hot-horizontal-card {
  display: flex;
  flex-direction: row;
  align-items: center;
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  cursor: pointer;
  min-width: 300px;
  max-width: 340px;
  height: 100px;
  padding: var(--spacing-3) var(--spacing-4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--glass-border);
  position: relative;
  overflow: hidden;
}

.hot-horizontal-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.03), rgba(255, 167, 38, 0.01));
  opacity: 0;
  transition: opacity 0.3s ease;
  pointer-events: none;
}

.hot-horizontal-card:hover {
  box-shadow:
    var(--shadow-xl),
    0 0 50px rgba(255, 167, 38, 0.2);
  transform: translateY(-4px) scale(1.02);
  border-color: rgba(255, 167, 38, 0.2);
  background: rgba(255, 255, 255, 0.98);
}

.hot-horizontal-card:hover::before {
  opacity: 1;
}
.hot-img-wrap {
  position: relative;
  width: 130px;
  height: 74px;
  flex-shrink: 0;
  border-radius: var(--border-radius-lg);
  overflow: hidden;
  margin-right: var(--spacing-4);
  box-shadow: var(--shadow-md);
  border: 2px solid rgba(255, 255, 255, 0.8);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.hot-img-wrap:hover {
  transform: scale(1.05);
  box-shadow: var(--shadow-lg);
}

.hot-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: inherit;
  transition: transform 0.3s ease;
}

.hot-horizontal-card:hover .hot-img {
  transform: scale(1.1);
}

.hot-flag-abs {
  position: absolute;
  top: var(--spacing-2);
  left: var(--spacing-2);
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  border-radius: var(--border-radius-md);
  padding: var(--spacing-1) var(--spacing-3);
  font-size: var(--font-size-xs);
  font-weight: var(--font-weight-bold);
  z-index: 2;
  box-shadow: var(--shadow-sm);
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.hot-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.hot-title {
  font-weight: var(--font-weight-bold);
  color: var(--primary-color);
  font-size: var(--font-size-lg);
  margin-bottom: var(--spacing-2);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  line-height: var(--line-height-tight);
  transition: color 0.3s ease;
}

.hot-horizontal-card:hover .hot-title {
  color: var(--primary-hover);
}

.hot-time {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  font-weight: var(--font-weight-medium);
}
.modal-mask {
  position: absolute;
  left: 0; 
  top: 0; 
  right: 0; 
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  overflow: hidden;
  box-sizing: border-box;
  animation: modalFadeIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.modal-dialog {
  background: var(--glass-bg);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-radius: var(--border-radius-xxl);
  box-shadow:
    var(--shadow-xl),
    0 0 0 1px rgba(255, 255, 255, 0.2);
  padding: var(--spacing-6) var(--spacing-8);
  min-width: 200px;
  max-width: 320px;
  width: 85%;
  max-height: 240px;
  overflow: hidden;
  text-align: center;
  position: relative;
  margin: auto;
  box-sizing: border-box;
  border: 1px solid var(--glass-border);
  animation: modalSlideIn 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.modal-title {
  font-size: 15px;
  color: #FFA726;
  margin-bottom: 14px;
  font-weight: 600;
  line-height: 1.4;
  /* 防止文字溢出 */
  word-wrap: break-word;
  overflow-wrap: break-word;
}
.modal-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}
.modal-btn {
  padding: var(--spacing-3) var(--spacing-5);
  border-radius: var(--border-radius-lg);
  border: 2px solid transparent;
  font-size: var(--font-size-base);
  cursor: pointer;
  font-weight: var(--font-weight-semibold);
  min-width: 64px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-sizing: border-box;
  white-space: nowrap;
  position: relative;
  overflow: hidden;
}

.modal-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.modal-btn.confirm {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  box-shadow: var(--shadow-md);
}

.modal-btn.confirm:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: var(--shadow-lg);
}

.modal-btn.confirm:hover::before {
  left: 100%;
}

.modal-btn.confirm:active {
  transform: translateY(0) scale(1.02);
}

.modal-btn.cancel {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  color: var(--primary-color);
  border: 2px solid var(--primary-color);
  box-shadow: var(--shadow-sm);
}

.modal-btn.cancel:hover {
  background: rgba(255, 167, 38, 0.1);
  transform: translateY(-2px) scale(1.05);
  box-shadow: var(--shadow-md);
}

.modal-btn.cancel:hover::before {
  left: 100%;
}

.modal-btn.cancel:active {
  transform: translateY(0) scale(1.02);
}

/* 成功弹窗样式 */
.success-dialog {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(76, 175, 80, 0.05));
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 2px solid var(--success-color);
  box-shadow:
    var(--shadow-xl),
    0 0 0 1px rgba(255, 255, 255, 0.2),
    0 0 24px rgba(76, 175, 80, 0.2);
  padding: var(--spacing-5) var(--spacing-6);
  max-height: 160px;
  border-radius: var(--border-radius-xxl);
  position: relative;
  overflow: hidden;
}

/* 警告弹窗样式 */
.warning-dialog {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(255, 167, 38, 0.05));
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border: 2px solid var(--warning-color);
  box-shadow:
    var(--shadow-xl),
    0 0 0 1px rgba(255, 255, 255, 0.2),
    0 0 24px rgba(255, 167, 38, 0.2);
  padding: var(--spacing-5) var(--spacing-6);
  max-height: 280px;
  border-radius: var(--border-radius-xxl);
  position: relative;
  overflow: hidden;
}

.success-dialog::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.03), rgba(76, 175, 80, 0.01));
  pointer-events: none;
}

.success-title {
  color: var(--success-color) !important;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-2);
  margin-bottom: var(--spacing-3);
  position: relative;
  z-index: 1;
}

.success-icon {
  display: inline-block;
  width: 24px;
  height: 24px;
  background: linear-gradient(135deg, var(--success-color), #66bb6a);
  color: white;
  border-radius: 50%;
  line-height: 24px;
  text-align: center;
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-bold);
  animation: successPulse 0.8s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
}

.warning-title {
  color: var(--warning-color) !important;
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-2);
  margin-bottom: var(--spacing-3);
  position: relative;
  z-index: 1;
}

.warning-icon {
  display: inline-block;
  width: 24px;
  height: 24px;
  background: linear-gradient(135deg, var(--warning-color), #ffb74d);
  color: white;
  border-radius: 50%;
  line-height: 24px;
  text-align: center;
  font-size: var(--font-size-sm);
  animation: warningPulse 0.8s ease-in-out infinite;
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
}

@keyframes warningPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

.modal-content {
  margin: var(--spacing-3) 0;
  color: var(--text-secondary);
  line-height: var(--line-height-relaxed);
  position: relative;
  z-index: 1;
}

.choice-list {
  margin: var(--spacing-3) 0;
  padding-left: var(--spacing-4);
}

.choice-list li {
  margin-bottom: var(--spacing-2);
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
}

@keyframes successPulse {
  0% {
    transform: scale(0.8) rotate(-180deg);
    opacity: 0.8;
  }
  50% {
    transform: scale(1.3) rotate(0deg);
    opacity: 1;
  }
  100% {
    transform: scale(1) rotate(0deg);
    opacity: 1;
  }
}

/* 弹窗动画效果 */
@keyframes modalFadeIn {
  from {
    opacity: 0;
    backdrop-filter: blur(0px);
  }
  to {
    opacity: 1;
    backdrop-filter: blur(8px);
  }
}

@keyframes modalSlideIn {
  from {
    transform: translateY(-30px) scale(0.85);
    opacity: 0;
  }
  to {
    transform: translateY(0) scale(1);
    opacity: 1;
  }
}

/* 加载状态样式 */
.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-12) var(--spacing-6);
  gap: var(--spacing-5);
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--glass-border);
  margin: var(--spacing-6) auto;
  max-width: var(--content-max-width);
}

.loading-spinner {
  width: 48px;
  height: 48px;
  border: 4px solid rgba(255, 167, 38, 0.2);
  border-top: 4px solid var(--primary-color);
  border-radius: 50%;
  animation: spin 1.2s cubic-bezier(0.4, 0, 0.2, 1) infinite;
  box-shadow: var(--shadow-sm);
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
    border-top-color: var(--primary-color);
  }
  25% {
    border-top-color: var(--primary-hover);
  }
  50% {
    border-top-color: #ffca28;
  }
  75% {
    border-top-color: var(--primary-hover);
  }
  100% {
    transform: rotate(360deg);
    border-top-color: var(--primary-color);
  }
}

/* 页面进入动画 */
@keyframes pageEnter {
  0% {
    opacity: 0;
    transform: translateY(20px) scale(0.98);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 元素渐现动画 */
@keyframes fadeInUp {
  0% {
    opacity: 0;
    transform: translateY(30px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 高级呼吸效果 */
@keyframes breathe {
  0%, 100% {
    transform: scale(1);
    box-shadow: var(--shadow-lg);
  }
  50% {
    transform: scale(1.005);
    box-shadow: var(--shadow-xl);
  }
}

/* 应用页面进入动画 */
.activity-page.activity-mobile-container {
  animation: pageEnter 0.6s cubic-bezier(0.34, 1.56, 0.64, 1);
}

/* 为关键元素添加渐现动画 - 带延迟 */
.activity-header {
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  animation-delay: 0.1s;
  animation-fill-mode: both;
}

.activity-art-title-row {
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  animation-delay: 0.2s;
  animation-fill-mode: both;
}

.activity-recommend {
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  animation-delay: 0.25s;
  animation-fill-mode: both;
}

.activity-search {
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  animation-delay: 0.35s;
  animation-fill-mode: both;
}

.activity-tabs-new {
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  animation-delay: 0.45s;
  animation-fill-mode: both;
}

.activity-card {
  animation: fadeInUp 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  animation-delay: 0.55s;
  animation-fill-mode: both;
}

/* 为标题添加呼吸效果 */
.activity-art-title {
  animation: breathe 4s ease-in-out infinite;
}

.loading-text {
  color: var(--text-secondary);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-medium);
  letter-spacing: 0.5px;
}

/* 无数据状态样式 */
.no-activities {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--spacing-16) var(--spacing-6);
  text-align: center;
  gap: var(--spacing-5);
  background: var(--glass-bg);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-radius: var(--border-radius-xl);
  box-shadow: var(--shadow-lg);
  border: 1px solid var(--glass-border);
  margin: var(--spacing-6) auto;
  max-width: var(--content-max-width);
  position: relative;
  overflow: hidden;
}

.no-activities::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02), rgba(255, 167, 38, 0.01));
  pointer-events: none;
}

.no-data-icon {
  font-size: 56px;
  opacity: 0.7;
  filter: drop-shadow(0 2px 4px rgba(255, 167, 38, 0.2));
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-6px);
  }
}

.no-data-title {
  color: var(--text-primary);
  font-size: var(--font-size-xl);
  font-weight: var(--font-weight-semibold);
  margin: 0;
  position: relative;
  z-index: 1;
}

.no-data-desc {
  color: var(--text-secondary);
  font-size: var(--font-size-base);
  line-height: var(--line-height-relaxed);
  margin: 0;
  max-width: 300px;
  position: relative;
  z-index: 1;
}

.clear-filter-btn {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  border: none;
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-3) var(--spacing-5);
  font-size: var(--font-size-base);
  font-weight: var(--font-weight-semibold);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-md);
  margin-top: var(--spacing-2);
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.clear-filter-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.clear-filter-btn:hover {
  transform: translateY(-2px) scale(1.05);
  box-shadow: var(--shadow-lg);
}

.clear-filter-btn:hover::before {
  left: 100%;
}

.clear-filter-btn:active {
  transform: translateY(0) scale(1.02);
}

/* 已报名状态样式 */
.joined-status {
  color: var(--success-color);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  align-self: center;
  padding: var(--spacing-2) var(--spacing-3);
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.1), rgba(76, 175, 80, 0.05));
  backdrop-filter: blur(8px);
  border-radius: var(--border-radius-md);
  border: 2px solid var(--success-color);
  box-shadow: var(--shadow-sm);
  display: flex;
  align-items: center;
  gap: var(--spacing-1);
}

.joined-status::before {
  content: '✓';
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-bold);
}

/* 活动时间显示 */
.activity-time {
  color: var(--text-muted);
  font-size: var(--font-size-xs);
  margin-left: var(--spacing-2);
  font-weight: var(--font-weight-medium);
  opacity: 0.8;
}

/* 报名按钮禁用状态 */
.join-btn-horizontal:disabled {
  background: rgba(128, 128, 128, 0.5);
  cursor: not-allowed;
  opacity: 0.6;
  box-shadow: none;
  transform: none;
}

.join-btn-horizontal:disabled:hover {
  background: rgba(128, 128, 128, 0.5);
  transform: none;
  box-shadow: none;
}

.join-btn-horizontal:disabled::before {
  display: none;
}

/* Chrome/Safari滚动条隐藏 */
.activity-page.activity-mobile-container::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}

/* 增强流畅度 - GPU加速 */
.activity-page.activity-mobile-container,
.activity-card,
.hot-horizontal-card,
.activity-search,
.activity-tabs-new,
.recommend-scroll-container {
  transform: translateZ(0);
  -webkit-transform: translateZ(0);
  will-change: transform;
}

/* 优化动画性能 */
* {
  -webkit-backface-visibility: hidden;
  backface-visibility: hidden;
  -webkit-perspective: 1000px;
  perspective: 1000px;
}

/* 高级微交互效果 */
.search-input::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 167, 38, 0.1), transparent);
  transition: left 0.5s ease;
  pointer-events: none;
  z-index: -1;
}

.search-input:focus::before {
  left: 100%;
}

/* 按钮高级悬停效果 */
.search-btn-ellipse:active,
.join-btn-horizontal:active,
.clear-filter-btn:active {
  transform: translateY(-1px) scale(0.98);
}

/* 卡片触摸反馈 */
@media (hover: none) and (pointer: coarse) {
  .activity-card.horizontal-card:active,
  .hot-horizontal-card:active {
    transform: scale(0.98);
    transition: transform 0.1s ease;
  }
}

/* 高级阴影过渡 */
.activity-card,
.hot-horizontal-card,
.activity-search,
.activity-tabs-new {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

/* 优化文字渲染 */
.activity-title,
.hot-title,
.activity-meta,
.hot-time {
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>