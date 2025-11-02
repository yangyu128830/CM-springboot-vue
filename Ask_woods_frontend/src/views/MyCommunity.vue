<template>
  <div class="my-activity-page">
    <!-- 顶部Logo和标�?-->
    <div class="header">
      <img src="@/assets/logo.jpg" alt="logo" class="logo" />
      <span class="title">我的活动</span>
    </div>

    <!-- 报名成功提示 -->
    <div v-if="showSuccess" class="success-tip">报名成功</div>

    <!-- 活动列表 -->
    <div class="activity-list">
      <div v-if="activities.length === 0 && !showSuccess" class="no-activity-tip">你没有报名活动哦~</div>
      <div
        v-for="(item, idx) in activities"
        :key="item.activity_id"
        class="activity-card mycard"
        :style="swipeStyles[idx]"
        @touchstart="onTouchStart(idx, $event)"
        @touchmove="onTouchMove(idx, $event)"
        @touchend="onTouchEnd(idx, $event)"
        @mousedown="onMouseDown(idx, $event)"
        @mousemove="onMouseMove(idx, $event)"
        @mouseup="onMouseUp(idx, $event)"
        @mouseleave="onMouseUp(idx, $event)"
      >
        <img :src="item.cover_url" class="mycard-img" @error="handleImageError" />
        <div class="mycard-info">
          <div class="mycard-title-row" style="display: flex; align-items: center;">
            <div class="mycard-title">{{ item.title }}</div>
            <button class="cancel-btn" @click="cancelActivity(item)">取消报名</button>
          </div>
          <div class="mycard-meta">
            <span>{{ item.activity_time && item.activity_time.split('T')[0] }}</span>
            <span style="margin: 0 6px;">|</span>
            <span>{{ item.location }}</span>
          </div>
        </div>
        <div class="swipe-actions" v-if="swipeActiveIdx === idx && swipeDeltaX < -60">
          <div class="swipe-info">没有更多消息啦~</div>
        </div>
      </div>
    </div>

    <!-- 更多活动按钮 -->
    <button class="more-btn" @click="goToMore">更多活动</button>

    <!-- 长按弹窗菜单 -->
    <div v-if="showActionSheet" class="action-sheet-mask" @click="closeActionSheet">
      <div class="action-sheet" @click.stop>
        <div class="action-sheet-title">请选择操作</div>
        <button class="action-sheet-btn" @click="handleAction('detail')">查看详情</button>
        <button class="action-sheet-btn cancel" @click="handleAction('cancel')">取消报名</button>
        <button class="action-sheet-btn close" @click="closeActionSheet">关闭</button>
      </div>
    </div>

    <!-- 自定义弹窗 -->
    <div class="modal-overlay" v-if="showModal" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">{{ modalTitle }}</h3>
          <button class="modal-close" @click="closeModal">×</button>
        </div>
        <div class="modal-body">
          <div class="modal-message">{{ modalMessage }}</div>
        </div>
        <div class="modal-footer">
          <button class="modal-btn" @click="closeModal">确定</button>
        </div>
      </div>
    </div>

    <!-- 确认弹窗 -->
    <div class="modal-overlay" v-if="showConfirmModal" @click="handleCancel">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">{{ confirmTitle }}</h3>
          <button class="modal-close" @click="handleCancel">×</button>
        </div>
        <div class="modal-body">
          <div class="modal-message">{{ confirmMessage }}</div>
        </div>
        <div class="modal-footer confirm-footer">
          <button class="modal-btn cancel" @click="handleCancel">取消</button>
          <button class="modal-btn confirm" @click="handleConfirm">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import logoImg from '@/assets/logo.jpg'

const activities = ref([])
const showSuccess = ref(false)
const router = useRouter()

// 弹窗状态
const showModal = ref(false)
const modalTitle = ref('')
const modalMessage = ref('')

// 确认弹窗状态
const showConfirmModal = ref(false)
const confirmTitle = ref('')
const confirmMessage = ref('')
const confirmCallback = ref(null)

// 滑动相关
const swipeActiveIdx = ref(null)
const swipeStartX = ref(0)
const swipeDeltaX = ref(0)
const swipeStyles = ref([])
const isMouseDown = ref(false)

// 长按相关
const pressTimer = ref(null)
const showActionSheet = ref(false)
const selectedItem = ref(null)

const userId = localStorage.getItem('userId') || 'test001' // 从localStorage获取用户ID

const myJoinListRaw = ref('')

function resetSwipe() {
  swipeActiveIdx.value = null
  swipeDeltaX.value = 0
  swipeStyles.value = activities.value.map(() => ({}))
}

// 处理图片加载错误
function handleImageError(event) {
  const img = event.target
  if (!img.src.includes('/src/assets/')) {
    img.src = '/src/assets/logo.jpg'
  }
}

function onTouchStart(idx, e) {
  swipeStartX.value = e.touches[0].clientX
  swipeDeltaX.value = 0
  swipeActiveIdx.value = idx
}
function onTouchMove(idx, e) {
  if (swipeActiveIdx.value !== idx) return
  const delta = e.touches[0].clientX - swipeStartX.value
  swipeDeltaX.value = delta
  if (delta < 0 && Math.abs(delta) <= 100) {
    setSwipeStyle(idx, `translateX(${delta}px)`)
  }
}
function onTouchEnd(idx, e) {
  if (swipeActiveIdx.value !== idx) return
  if (swipeDeltaX.value < -60) {
    setSwipeStyle(idx, 'translateX(-80px)')
    swipeActiveIdx.value = idx
  } else {
    resetSwipe()
  }
}
function onMouseDown(idx, e) {
  isMouseDown.value = true
  swipeStartX.value = e.clientX
  swipeDeltaX.value = 0
  swipeActiveIdx.value = idx
}
function onMouseMove(idx, e) {
  if (!isMouseDown.value || swipeActiveIdx.value !== idx) return
  const delta = e.clientX - swipeStartX.value
  swipeDeltaX.value = delta
  if (delta < 0 && Math.abs(delta) <= 100) {
    setSwipeStyle(idx, `translateX(${delta}px)`)
  }
}
function onMouseUp(idx, e) {
  if (!isMouseDown.value || swipeActiveIdx.value !== idx) return
  isMouseDown.value = false
  if (swipeDeltaX.value < -60) {
    setSwipeStyle(idx, 'translateX(-80px)')
    swipeActiveIdx.value = idx
  } else {
    resetSwipe()
  }
}
function setSwipeStyle(idx, transform) {
  swipeStyles.value = activities.value.map((_, i) =>
    i === idx ? { transform, transition: 'transform 0.2s' } : {}
  )
}

// 点击空白处收�?
window.addEventListener('click', (e) => {
  if (!e.target.className || typeof e.target.className !== 'string') return
  if (!e.target.className.includes('swipe-cancel-btn')) {
    resetSwipe()
  }
})

function startPress(item, e) {
  // 防止多次触发
  cancelPress()
  selectedItem.value = item
  pressTimer.value = setTimeout(() => {
    showActionSheet.value = true
  }, 600) // 600ms 触发长按
}
function cancelPress() {
  if (pressTimer.value) {
    clearTimeout(pressTimer.value)
    pressTimer.value = null
  }
}
function closeActionSheet() {
  showActionSheet.value = false
  selectedItem.value = null
}
function handleAction(type) {
  if (!selectedItem.value) return
  if (type === 'detail') {
    viewDetail(selectedItem.value)
  } else if (type === 'cancel') {
    cancelActivity(selectedItem.value)
  }
  closeActionSheet()
}

onMounted(() => {
  myJoinListRaw.value = localStorage.getItem('myJoinList') || ''
  fetchActivitiesFromLocal()
  syncWithBackend()
})

// 同步本地数据与后端数据
async function syncWithBackend() {
  try {
    const token = localStorage.getItem('token');
    if (!token) {
      return; // 未登录，跳过同步
    }

    let myList = []
    try { myList = JSON.parse(localStorage.getItem('myJoinList') || '[]') } catch {}
    
    if (myList.length === 0) {
      return; // 本地没有数据，跳过同步
    }

    // 检查每个本地活动是否在后端存在
    for (let i = myList.length - 1; i >= 0; i--) {
      const activity = myList[i];
      try {
        const response = await fetch(`/api/participants/check/${activity.activity_id}/${userId}`, {
          headers: {
            'Authorization': `Bearer ${token}`
          }
        });
        
        if (response.ok) {
          // 检查响应内容类型
          const contentType = response.headers.get('content-type');
          if (contentType && contentType.includes('application/json')) {
            const result = await response.json();
            if (result.msg && result.msg.includes('未报名')) {
              // 后端没有该报名记录，从本地移除
              myList.splice(i, 1);
              console.log(`移除不存在的报名记录：活动ID ${activity.activity_id}`);
            }
          } else {
            // 如果不是JSON响应，可能是服务器错误或未运行
            console.warn(`服务器返回非JSON响应，跳过检查活动ID ${activity.activity_id}`);
          }
        } else {
          // 响应状态不是200，可能是服务器未运行
          console.warn(`检查报名状态失败，HTTP状态: ${response.status}，活动ID: ${activity.activity_id}`);
        }
      } catch (error) {
        console.error('检查报名状态失败:', error);
        // 如果是网络错误或服务器未运行，跳过同步，保持本地数据
        console.warn('网络错误或服务器未运行，跳过数据同步');
        break; // 跳出循环，避免继续尝试
      }
    }
    
    // 更新本地存储
    localStorage.setItem('myJoinList', JSON.stringify(myList));
    fetchActivitiesFromLocal();
  } catch (error) {
    console.error('同步数据失败:', error);
  }
}

function fetchActivitiesFromLocal() {
  let myList = []
  try { myList = JSON.parse(localStorage.getItem('myJoinList') || '[]') } catch {}
  activities.value = myList
}

function goToMore() {
  router.push('/community-activity')
}
function viewDetail(item) {
  // �?localStorage 查找报名人数
  let allList = []
  try {
    allList = JSON.parse(localStorage.getItem('allList') || '[]')
  } catch {}
  const found = allList.find(act => act.id === item.id)
  const joinCount = found ? found.joinCount : '未知'
  showCustomAlert('活动详情',`查看活动详情：\n报名人数�?{joinCount}\n时间�?{item.date}\n地点�?{item.place}`)
  localStorage.setItem('allList', JSON.stringify(allList))
}
async function cancelActivity(item) {
  // 显示确认弹窗
  showConfirmDialog('确认取消', `确定要取消报名"${item.title}"吗？`, async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        showCustomAlert('提示', '请先登录');
        return;
      }

      // 调用后端取消接口
      console.log('取消活动请求：', {
        activityId: item.activity_id,
        userId: userId,
        token: token ? '已设置' : '未设置'
      });
      
      const response = await fetch(`/api/participants/cancel/${item.activity_id}`, {
        method: 'PUT',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        }
      });

      if (response.ok) {
        // 检查响应内容类型
        const contentType = response.headers.get('content-type');
        if (contentType && contentType.includes('application/json')) {
          const result = await response.json();
          if (result.code === 0) {
            // 从本地存储移除
            let myList = []
            try { myList = JSON.parse(localStorage.getItem('myJoinList') || '[]') } catch {}
            myList = myList.filter(a => a.activity_id !== item.activity_id)
            localStorage.setItem('myJoinList', JSON.stringify(myList))
            fetchActivitiesFromLocal()
            showSuccess.value = false
            
            // 显示成功提示
            showCustomAlert('取消成功', '已成功取消活动报名');
          } else {
            // 如果取消失败，可能是数据不一致，从本地存储中移除该活动
            if (result.msg && result.msg.includes('未报名')) {
              let myList = []
              try { myList = JSON.parse(localStorage.getItem('myJoinList') || '[]') } catch {}
              myList = myList.filter(a => a.activity_id !== item.activity_id)
              localStorage.setItem('myJoinList', JSON.stringify(myList))
              fetchActivitiesFromLocal()
              showCustomAlert('数据同步', '检测到数据不一致，已从本地记录中移除该活动');
            } else {
              showCustomAlert('取消失败', result.msg || '取消失败');
            }
          }
        } else {
          // 如果不是JSON响应，可能是服务器错误
          showCustomAlert('取消失败', '服务器返回错误响应，请检查后端服务是否正常运行');
        }
      } else {
        showCustomAlert('取消失败', `网络错误，HTTP状态: ${response.status}，请重试`);
      }
    } catch (error) {
      console.error('取消活动失败:', error);
      showCustomAlert('取消失败', '网络错误，请重试');
    }
  });
}

// 显示自定义弹窗
const showCustomAlert = (title, message) => {
  modalTitle.value = title
  modalMessage.value = message
  showModal.value = true
}

// 关闭弹窗
const closeModal = () => {
  showModal.value = false
  modalTitle.value = ''
  modalMessage.value = ''
}

// 显示确认弹窗
const showConfirmDialog = (title, message, callback) => {
  confirmTitle.value = title
  confirmMessage.value = message
  confirmCallback.value = callback
  showConfirmModal.value = true
}

// 确认操作
const handleConfirm = () => {
  if (confirmCallback.value) {
    confirmCallback.value()
  }
  closeConfirmModal()
}

// 取消操作
const handleCancel = () => {
  closeConfirmModal()
}

// 关闭确认弹窗
const closeConfirmModal = () => {
  showConfirmModal.value = false
  confirmTitle.value = ''
  confirmMessage.value = ''
  confirmCallback.value = null
}
</script>

<style scoped>
.my-activity-page {
  width: 393px;
  min-height: 852px;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  margin: 0 auto;
  padding: 0 0 24px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(15px);
}
.header {
  display: flex;
  align-items: center;
  margin-top: 32px;
  margin-bottom: 16px;
}
.logo {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  margin-right: 12px;
}
.title {
  font-size: 28px;
  font-weight: bold;
  color: var(--primary);
}
.success-tip {
  color: var(--primary);
  font-size: 18px;
  margin-bottom: 12px;
}
.activity-list {
  width: 90%;
}
.activity-card {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 2px 8px var(--primary)22;
  margin-bottom: 18px;
  padding: 12px;
  position: relative;
}
.activity-img {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  object-fit: cover;
  margin-right: 12px;
}
.activity-info {
  flex: 1;
}
.activity-title {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
.activity-meta {
  font-size: 14px;
  color: #888;
  margin-top: 4px;
}
.activity-status {
  font-size: 15px;
  font-weight: 600;
  border-radius: 12px;
  padding: 4px 12px;
  margin-left: 8px;
}
.status-pending {
  background: #fff7e6;
  color: var(--primary);
  border: 1px solid var(--primary);
}
.status-done {
  background: #e6f7ee;
  color: #4CAF50;
  border: 1px solid #4CAF50;
}
.status-detail {
  background: #fffbe6;
  color: var(--primary);
  border: 1px solid var(--primary);
}
.detail-btn {
  background: linear-gradient(90deg, var(--primary) 0%, #FFB74D 100%);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  border: none;
  border-radius: 12px;
  padding: 4px 16px;
  margin-left: 8px;
  cursor: pointer;
  transition: background 0.2s;
}
.detail-btn:hover {
  background: var(--primary);
}
.cancel-btn {
  min-width: 60px;
  height: 28px;
  font-size: 13px;
  padding: 0 10px;
  margin-left: 8px;
  border-radius: 8px;
  background: linear-gradient(90deg, #FFA726 0%, #FFB74D 100%);
  color: #fff;
  border: none;
  font-weight: 600;
  cursor: pointer;
  transition: background 0.2s;
}
.cancel-btn:hover {
  background: var(--primary);
}
.more-btn {
  width: 90%;
  height: 44px;
  background: linear-gradient(90deg, var(--primary) 0%, #FFB74D 100%);
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  border: none;
  border-radius: 22px;
  margin-top: 12px;
  cursor: pointer;
}
/* 长按弹窗样式 */
.action-sheet-mask {
  position: fixed;
  left: 0; top: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.25);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}
.action-sheet {
  width: 90vw;
  max-width: 340px;
  background: #fff;
  border-radius: 18px 18px 0 0;
  box-shadow: 0 2px 16px var(--primary)22;
  padding: 24px 16px 16px 16px;
  display: flex;
  flex-direction: column;
  align-items: stretch;
  margin-bottom: 24px;
}
.action-sheet-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--primary);
  margin-bottom: 16px;
  text-align: center;
}
.action-sheet-btn {
  background: #fff;
  color: var(--primary);
  font-size: 16px;
  font-weight: 600;
  border: 1px solid var(--primary);
  border-radius: 12px;
  padding: 10px 0;
  margin-bottom: 12px;
  cursor: pointer;
  transition: background 0.2s;
}
.action-sheet-btn.cancel {
  color: #fff;
  background: linear-gradient(90deg, var(--primary) 0%, #FFB74D 100%);
  border: none;
}
.action-sheet-btn.close {
  color: #888;
  border: none;
  background: none;
  margin-bottom: 0;
}
.action-sheet-btn:active {
  background: #FFE0B2;
}
.swipe-card {
  position: relative;
  transition: transform 0.2s;
  will-change: transform;
  overflow: visible;
}
.swipe-actions {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  z-index: 10;
}
.swipe-info {
  background: #fffbe6;
  color: var(--primary);
  font-size: 15px;
  font-weight: 600;
  border: 1px solid var(--primary);
  border-radius: 12px;
  padding: 6px 18px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px var(--primary)22;
}
.swipe-cancel-btn {
  background: linear-gradient(90deg, var(--primary) 0%, #FFB74D 100%);
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  border: none;
  border-radius: 12px;
  padding: 8px 20px;
  cursor: pointer;
  box-shadow: 0 2px 8px var(--primary)22;
  transition: background 0.2s;
}
.swipe-cancel-btn:hover {
  background: var(--primary);
}
.no-activity-tip {
  width: 100%;
  text-align: center;
  color: var(--primary);
  font-size: 18px;
  margin: 40px 0 20px 0;
  letter-spacing: 1px;
}
.mycard {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 2px 12px var(--primary)22;
  margin-bottom: 18px;
  padding: 10px 18px;
  min-height: 90px;
  position: relative;
}
.mycard-img {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 12px;
  margin-right: 16px;
}
.mycard-info {
  flex: 1;
  min-width: 0;
  width: 100%;
}
.mycard-title {
  font-size: 18px;
  font-weight: bold;
  color: var(--primary);
  margin-bottom: 6px;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.mycard-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}
.mycard-title-row .cancel-btn {
  margin-left: 8px;
}
.mycard-meta {
  display: flex;
  flex-direction: row;
  gap: 8px;
  font-size: 14px;
  color: #888;
  margin-top: 4px;
  white-space: nowrap;
  align-items: center;
}
.mycard-meta span {
  white-space: nowrap;
  display: inline-block;
}
.detail-btn,
.cancel-btn,
.more-btn,
.action-sheet-btn,
.action-sheet-btn.cancel {
  background: linear-gradient(90deg, #FFA726 0%, #FFB74D 100%) !important;
  color: #fff !important;
  border: none !important;
  font-weight: 600;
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
  border-radius: 24px;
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
  max-height: 400px;
  overflow-y: auto;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
  animation: modalSlideIn 0.3s ease-out;
  box-sizing: border-box;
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
  max-height: 200px;
  overflow-y: auto;
}

.modal-message {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  white-space: pre-line;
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

.modal-btn.cancel {
  background: #f5f5f5;
  color: #666;
}

.modal-btn.cancel:hover {
  background: #e0e0e0;
}

.modal-btn.confirm {
  background: var(--primary);
  color: #fff;
}

.modal-btn.confirm:hover {
  background: var(--primary-light);
}

.confirm-footer {
  display: flex;
  justify-content: space-between;
  gap: 12px;
}

.confirm-footer .modal-btn {
  flex: 1;
  min-width: 0;
}
</style> 


