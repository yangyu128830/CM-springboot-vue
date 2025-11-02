<template>
  <div class="activity-page activity-mobile-container activity-detail-page">
    <div class="activity-detail-top-bg">
      <header class="activity-header">
        <button class="back-btn" @click="goBack" title="返回">
          <span class="back-icon">←</span>
        </button>
        <span class="header-title">活动详情</span>
        <div class="header-actions">
          <button class="share-btn" @click="openQr" title="分享">
            <i class="icon-share">📤</i>
          </button>
        </div>
      </header>
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">{{ detail.title }}</h1>
      </div>
    </div>
    
    <!-- 可滚动内容区域 -->
    <div class="activity-detail-scroll-container">
      <div class="activity-detail-content">
        <!-- 活动封面图片 -->
        <div class="activity-cover-section">
          <img :src="detail.cover_url" class="activity-detail-img" alt="活动图片" @error="handleImageError" @click="viewPhoto(detail.cover_url, detail.title)" style="cursor: pointer;" />
          <div class="photo-overlay" @click="viewPhoto(detail.cover_url, detail.title)">
            <svg class="photo-view-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
              <path d="M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z"></path>
              <path d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"></path>
            </svg>
          </div>
          <div class="activity-status-badge" v-if="detail.is_hot === 1">
            <span class="hot-badge">热门活动</span>
          </div>
        </div>
        
        <!-- 活动基本信息 -->
        <div class="activity-info-card">
          <div class="card-title">
            <i class="icon-info">ℹ️</i>
            基本信息
          </div>
          <div class="activity-detail-row">
            <span class="activity-detail-label">活动时间：</span>
            <span class="activity-detail-value">{{ formatDateTime(detail.activity_time) }}</span>
          </div>
          <div class="activity-detail-row">
            <span class="activity-detail-label">活动地点：</span>
            <span class="activity-detail-value">{{ detail.location }}</span>
          </div>
          <div class="activity-detail-row">
            <span class="activity-detail-label">活动类型：</span>
            <span class="activity-detail-value">{{ categoryText(detail.category) }}</span>
          </div>
          <div class="activity-detail-row">
            <span class="activity-detail-label">报名人数：</span>
            <span class="activity-detail-value">{{ detail.enroll_count }} 人</span>
          </div>
        </div>
        
        <!-- 活动描述 -->
        <div class="activity-description-card">
          <div class="card-title">
            <i class="icon-desc">📝</i>
            活动简介
          </div>
          <div class="description-content">
            {{ detail.description }}
          </div>
        </div>
        
        <!-- 报名按钮 -->
        <div class="activity-actions-card">
          <div class="action-buttons">
            <button class="action-btn enroll-btn" @click="enrollActivity" :disabled="isEnrolling">
              <i class="btn-icon" v-if="!isEnrolling">📝</i>
              <i class="btn-icon loading-icon" v-else>⏳</i>
              {{ isEnrolling ? '报名中...' : '报名活动' }}
            </button>
          </div>
        </div>
        
        <!-- 底部间距 -->
        <div class="bottom-spacer"></div>
      </div>
            </div>

        <!-- 消息提示 -->
        <div v-if="message.show" class="message-toast" :class="`message-${message.type}`">
          <div class="message-content">
            <span class="message-icon">
              <i v-if="message.type === 'success'">✅</i>
              <i v-else-if="message.type === 'error'">❌</i>
              <i v-else>ℹ️</i>
            </span>
            <span class="message-text">{{ message.text }}</span>
            <button class="message-close" @click="hideMessage">
              <svg class="icon" viewBox="0 0 24 24" fill="none" stroke="currentColor">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
              </svg>
            </button>
          </div>
        </div>

        <!-- 分享二维码弹窗 -->
        <div v-if="showQr" class="modal-mask" @click.self="closeQr">
      <div class="modal-dialog">
        <div class="modal-title">
          <i class="share-icon">📱</i>
          扫码分享活动
        </div>
        <div class="qr-container">
          <QrcodeVue :value="shareUrl" :size="120" />
        </div>
        <div class="share-tip">
          长按保存或微信扫码分享
        </div>
        <button class="modal-btn cancel" @click="closeQr">关闭</button>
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

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'
import QrcodeVue from 'qrcode.vue'

const route = useRoute()
const router = useRouter()
const detail = ref({
  title: '',
  cover_url: '',
  activity_time: '',
  location: '',
  organizer_id: '',
  category: 0,
  is_hot: 0,
  enroll_count: 0,
  description: ''
})

const showQr = ref(false)
const shareUrl = ref(window.location.href)

// 提示消息
const message = ref({
  show: false,
  type: 'success', // success, error, info
  text: ''
})

// 加载状态
const isEnrolling = ref(false)

// 图片查看器
const photoViewer = ref({
  show: false,
  url: '',
  title: ''
})

const openQr = () => { showQr.value = true }
const closeQr = () => { showQr.value = false }

// 消息提示方法
const showMessage = (text, type = 'info') => {
  message.value = {
    show: true,
    type,
    text
  }
  // 3秒后自动隐藏
  setTimeout(() => {
    message.value.show = false
  }, 3000)
}

const hideMessage = () => {
  message.value.show = false
}

// 图片查看器方法
const viewPhoto = (url, title) => {
  photoViewer.value = {
    show: true,
    url: url,
    title: title
  }
}

const closePhotoViewer = () => {
  photoViewer.value.show = false
}

// 处理图片加载错误
const handleImageError = (event) => {
  const img = event.target
  if (!img.src.includes('/src/assets/')) {
    img.src = '/src/assets/logo.jpg'
  }
}

function categoryText(val) {
  if (val === 0) return '公益';
  if (val === 1) return '亲子';
  if (val === 2) return '文体';
  return '未知';
}

function formatDateTime(dateTimeStr) {
  if (!dateTimeStr) return '未设置';
  try {
    const date = new Date(dateTimeStr);
    if (isNaN(date.getTime())) return dateTimeStr;
    
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    
    return `${year}年${month}月${day}日 ${hours}:${minutes}`;
  } catch (e) {
    return dateTimeStr;
  }
}

onMounted(async () => {
  const id = route.params.id
  try {
    const res = await axios.get(`/api/activities/${id}`)
    console.log('接口返回数据：', res.data);
    if (res.data && res.data.data) {
      const d = res.data.data
      detail.value = {
        title: d.title,
        cover_url: d.cover_url || d.coverUrl || '',
        activity_time: d.activity_time || d.activityTime || '',
        location: d.location || '',
        organizer_id: d.organizer_id || d.organizerId || '',
        category: d.category,
        is_hot: d.is_hot,
        enroll_count: d.enroll_count || d.enrollCount || 0,
        description: d.description || ''
      }
    }
  } catch (e) {
    detail.value.title = '活动详情加载失败'
  }

  // 添加键盘事件监听
  document.addEventListener('keydown', handleKeydown)
})

// 添加键盘事件处理函数
const handleKeydown = (event) => {
  if (event.key === 'Escape' && photoViewer.value.show) {
    closePhotoViewer()
  }
}

// 在组件销毁前移除事件监听
onBeforeUnmount(() => {
  document.removeEventListener('keydown', handleKeydown)
})

function goBack() {
  router.push('/community-activity')
}

async function enrollActivity() {
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      showMessage('请先登录', 'error')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
      return
    }

    const token = localStorage.getItem('token')
    if (!token) {
      showMessage('请先登录', 'error')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
      return
    }

    isEnrolling.value = true

    const response = await axios.post('/api/participants/enroll', {
      activityId: parseInt(route.params.id),
      userId: String(userId)
    }, {
      headers: {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json'
      }
    })

    if (response.data && response.data.code === 0) {
      showMessage('报名成功！', 'success')
      // 更新报名人数
      detail.value.enroll_count = (detail.value.enroll_count || 0) + 1
    } else {
      showMessage(response.data.msg || '报名失败，请重试', 'error')
    }
  } catch (error) {
    console.error('报名失败:', error)
    if (error.response && error.response.data && error.response.data.msg) {
      showMessage(error.response.data.msg, 'error')
    } else {
      showMessage('报名失败，请检查网络连接', 'error')
    }
  } finally {
    isEnrolling.value = false
  }
}
</script>

<style scoped>
.activity-page.activity-mobile-container.activity-detail-page {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(15px);
}

.activity-detail-top-bg {
  flex-shrink: 0;
  background: linear-gradient(135deg, #fff 0%, #fff8e1 100%);
  border-bottom: 2px solid #FFE0A3;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.1);
}

.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  padding: 0 20px;
  position: relative;
}

.back-btn {
  width: 44px;
  height: 36px;
  background: rgba(255, 248, 225, 0.9);
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(20px);
  box-shadow: 0 4px 16px rgba(255, 193, 7, 0.15);
}

.back-btn:hover {
  background: rgba(255, 248, 225, 1);
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 12px 40px rgba(255, 193, 7, 0.25);
}

.back-icon {
  font-size: 20px;
  color: #FFC107;
  font-weight: 300;
}

.share-btn {
  background: linear-gradient(90deg, #FFA726 0%, #FFB74D 100%);
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.3);
  display: flex;
  align-items: center;
  gap: 4px;
}

.share-btn:hover {
  background: linear-gradient(90deg, #FF9800 0%, #FFA726 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.4);
}

.header-title {
  font-size: 20px;
  font-weight: bold;
  color: #FFA726;
  letter-spacing: 2px;
  flex: 1;
  text-align: center;
  text-shadow: 0 1px 2px rgba(255, 167, 38, 0.2);
}

.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px 0;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', 'FZKai-Z03', 'KaiTi', cursive, sans-serif;
  font-size: 28px;
  font-weight: bold;
  color: #FFA726;
  text-shadow: 0 2px 8px #FFA72633, 0 2px 0 #fffbe7;
  letter-spacing: 3px;
  margin: 0;
  line-height: 1.3;
  word-wrap: break-word;
  max-width: 320px;
}

/* 滚动容器 */
.activity-detail-scroll-container {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

/* Webkit浏览器隐藏滚动条 */
.activity-detail-scroll-container::-webkit-scrollbar {
  display: none;
}

.activity-detail-content {
  padding: 20px 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 活动封面区域 */
.activity-cover-section {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.activity-detail-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  display: block;
}

.activity-status-badge {
  position: absolute;
  top: 12px;
  right: 12px;
}

.hot-badge {
  background: #ff6b6b;
  color: white;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 12px;
  font-weight: 500;
}

/* 信息卡片 */
.activity-info-card,
.activity-description-card,
.activity-actions-card {
  background: white;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  border: 1px solid #f0f0f0;
  transition: all 0.2s ease;
}

.activity-info-card:hover,
.activity-description-card:hover,
.activity-actions-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: bold;
  color: #FFA726;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 2px solid #FFE0A3;
}

.activity-detail-row {
  display: flex;
  align-items: flex-start;
  margin-bottom: 12px;
  font-size: 15px;
  line-height: 1.5;
}

.activity-detail-label {
  color: #666;
  font-weight: 500;
  min-width: 100px;
  flex-shrink: 0;
}

.activity-detail-value {
  color: #333;
  flex: 1;
  word-break: break-all;
}

/* 描述内容 */
.description-content {
  color: #555;
  font-size: 15px;
  line-height: 1.6;
  text-align: justify;
  word-wrap: break-word;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  height: 44px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
}

.enroll-btn {
  background: linear-gradient(90deg, #FFA726 0%, #FFB74D 100%);
  color: white;
}

.enroll-btn:hover:not(:disabled) {
  background: linear-gradient(90deg, #FF9800 0%, #FFA726 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(255, 167, 38, 0.4);
}

.enroll-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
  transform: none;
}

.loading-icon {
  animation: spin 1s linear infinite;
}

.btn-icon {
  font-size: 16px;
}

/* 底部间距 */
.bottom-spacer {
  height: 40px;
}

/* 模态框样式 */
.modal-mask {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  width: 100%;
  height: 100%;
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  box-sizing: border-box;
  overflow: hidden;
}

.modal-dialog {
  background: white;
  border-radius: 16px;
  padding: 24px;
  max-width: 340px;
  width: 85%;
  max-height: 80vh;
  overflow-y: auto;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  animation: modalSlideIn 0.3s ease-out;
  box-sizing: border-box;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-20px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.modal-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 20px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #333;
}

.share-icon {
  font-size: 20px;
}

.qr-container {
  display: flex;
  justify-content: center;
  margin: 20px 0;
}

.share-tip {
  text-align: center;
  color: #888;
  font-size: 14px;
  margin-bottom: 20px;
}



.modal-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  min-width: 80px;
}

.modal-btn.confirm {
  background: #e74c3c;
  color: white;
}

.modal-btn.confirm:hover {
  background: #c0392b;
}

.modal-btn.cancel {
  background: #f5f5f5;
  color: #666;
}

.modal-btn.cancel:hover {
  background: #e8e8e8;
}

/* 响应式设计 */
@media (max-width: 400px) {
  .activity-page.activity-mobile-container.activity-detail-page {
    width: 100%;
    border-radius: 0;
  }
  
  .activity-detail-content {
    padding: 16px 20px;
  }
  
  .card-title {
    font-size: 15px;
  }
  
  .activity-detail-row {
    font-size: 14px;
  }
}

/* 图片查看器样式 */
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
  border-radius: 0.5rem;
}

.activity-cover-section:hover .photo-overlay {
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
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  box-sizing: border-box;
}

.photo-viewer-container {
  position: relative;
  max-width: 85vw;
  max-height: 85vh;
  background: transparent;
  border-radius: 1rem;
  overflow: hidden;
  animation: modalSlideIn 0.4s ease-out;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.8);
  box-sizing: border-box;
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

/* 消息提示样式 */
.message-toast {
  position: fixed;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  z-index: 2000;
  min-width: 300px;
  max-width: 90%;
  animation: messageSlideIn 0.3s ease-out;
}

.message-content {
  display: flex;
  align-items: center;
  gap: 12px;
  background: white;
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
}

.message-success {
  border-left: 4px solid #4CAF50;
}

.message-error {
  border-left: 4px solid #f44336;
}

.message-info {
  border-left: 4px solid #2196F3;
}

.message-icon {
  font-size: 18px;
  flex-shrink: 0;
}

.message-text {
  flex: 1;
  font-size: 14px;
  color: #333;
  line-height: 1.4;
}

.message-close {
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: 50%;
  color: #999;
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.message-close:hover {
  background: rgba(0, 0, 0, 0.05);
  color: #666;
}

.message-close .icon {
  width: 16px;
  height: 16px;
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

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}
</style>