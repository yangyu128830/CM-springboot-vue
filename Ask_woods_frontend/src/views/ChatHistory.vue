<template>
  <div class="chat-history-container mobile-container scrollable">
    <!-- 顶部栏 -->
    <div class="history-header">
      <button class="back-btn" @click="$router.back()" title="返回">←</button>
      <span class="history-title">对话历史</span>
    </div>

    <div class="messages-wrapper">
      <div v-if="!messages.length" class="empty-text">暂无记录</div>
      <div v-for="(msg, idx) in pagedMessages" :key="idx" :class="['history-row', msg.role]">
        <span class="role-label">{{ msg.role === 'user' ? '我' : '小飞' }}：</span>
        <span class="msg-content">{{ msg.content }}</span>
        <button class="del-btn" @click="deleteMsg(idx)" title="删除">🗑️</button>
      </div>
    </div>

    <!-- 分页与清空 -->
    <div class="history-footer" v-if="messages.length">
      <button class="pager-btn" :disabled="currentPage===1" @click="prevPage">上一页</button>
      <span class="page-indicator">{{ currentPage }}/{{ totalPages }}</span>
      <button class="pager-btn" :disabled="currentPage===totalPages" @click="nextPage">下一页</button>
      <button class="clear-btn" @click="showConfirmDialog">清空</button>
    </div>

    <!-- 自定义确认对话框 -->
    <div v-if="showConfirm" class="confirm-overlay">
      <div class="confirm-dialog">
        <div class="confirm-title">确认操作</div>
        <div class="confirm-message">确定清空所有历史记录?</div>
        <div class="confirm-buttons">
          <button class="confirm-btn cancel" @click="cancelClear">取消</button>
          <button class="confirm-btn confirm" @click="confirmClear">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';

const messages = ref([]);
const currentPage = ref(1);
const pageSize = 10;
const showConfirm = ref(false);

// 计算分页后的消息
const pagedMessages = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return messages.value.slice().reverse().slice(start, start + pageSize);
});

const totalPages = computed(() => Math.ceil(messages.value.length / pageSize) || 1);

function loadMessages() {
  const stored = localStorage.getItem('chatMessages');
  if (stored) {
    try {
      messages.value = JSON.parse(stored) || [];
    } catch {}
  }
  // 保证当前页不超过总页数
  if (currentPage.value > totalPages.value) currentPage.value = totalPages.value;
}

onMounted(loadMessages);

function saveMessages() {
  localStorage.setItem('chatMessages', JSON.stringify(messages.value));
  loadMessages();
}

function prevPage() {
  if (currentPage.value > 1) currentPage.value--;
}

function nextPage() {
  if (currentPage.value < totalPages.value) currentPage.value++;
}

function deleteMsg(idx) {
  // idx is index in pagedMessages (reverse order), compute original index
  const globalIndex = messages.value.length - 1 - ((currentPage.value - 1) * pageSize + idx);
  messages.value.splice(globalIndex, 1);
  saveMessages();
}

function showConfirmDialog() {
  showConfirm.value = true;
}

function cancelClear() {
  showConfirm.value = false;
}

function confirmClear() {
  messages.value = [];
  saveMessages();
  showConfirm.value = false;
}
</script>

<style scoped>
/* ==================== CSS变量定义 ==================== */
.chat-history-container {
  /* 主色调 - 与ChatBox保持一致 */
  --primary-color: #FFA726;
  --primary-hover: #ffb84d;
  --primary-light: #FFE0A3;
  --primary-bg: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);

  /* 辅助色 */
  --success-color: #4CAF50;
  --error-color: #F44336;
  --text-primary: #2D3748;
  --text-secondary: #4A5568;
  --text-muted: #718096;
  --bg-white: #FFFFFF;
  --bg-glass: rgba(255, 255, 255, 0.85);
  --border-light: rgba(255, 193, 7, 0.15);

  /* 阴影系统 */
  --shadow-xs: 0 1px 2px rgba(255, 167, 38, 0.08);
  --shadow-sm: 0 2px 4px rgba(255, 167, 38, 0.12);
  --shadow-md: 0 4px 8px rgba(255, 167, 38, 0.15);
  --shadow-lg: 0 8px 16px rgba(255, 167, 38, 0.12);
  --shadow-xl: 0 12px 24px rgba(255, 167, 38, 0.15);

  /* 尺寸系统 */
  --border-radius-sm: 8px;
  --border-radius-md: 12px;
  --border-radius-lg: 16px;
  --border-radius-xl: 20px;
  --border-radius-max: 36px;

  /* 间距系统 */
  --spacing-1: 4px;
  --spacing-2: 8px;
  --spacing-3: 12px;
  --spacing-4: 16px;
  --spacing-5: 20px;
  --spacing-6: 24px;

  /* 字体系统 */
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

  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: var(--primary-bg);
  border-radius: var(--border-radius-max);
  border: 1px solid var(--border-light);
  box-shadow:
    var(--shadow-xl),
    inset 0 1px 0 rgba(255, 255, 255, 0.4),
    inset 0 -1px 0 rgba(255, 167, 38, 0.05);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  position: relative;

  /* 隐藏滚动条但保持滚动功能 */
  scrollbar-width: none;
  -ms-overflow-style: none;

  /* 优化滚动体验 */
  scroll-behavior: smooth;
  -webkit-overflow-scrolling: touch;
}

.chat-history-container::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}
.history-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  border-bottom: 1px solid var(--border-light);
  background: var(--bg-glass);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: var(--shadow-sm);
  border-radius: 0 0 var(--border-radius-lg) var(--border-radius-lg);
  margin-bottom: var(--spacing-2);
  z-index: 10;
}
.back-btn {
  position: absolute;
  left: var(--spacing-4);
  background: var(--bg-glass);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid var(--border-light);
  border-radius: var(--border-radius-lg);
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  cursor: pointer;
  color: var(--primary-color);
  font-weight: var(--font-weight-bold);
  box-shadow: var(--shadow-sm);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 15;
}

.back-btn:hover {
  background: var(--bg-white);
  transform: translateY(-2px) scale(1.05);
  box-shadow: var(--shadow-md);
}

.history-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 2px 8px rgba(255, 167, 38, 0.3);
  position: relative;
  z-index: 1;
}
.messages-wrapper {
  padding: var(--spacing-4) var(--spacing-5);
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;
}

/* 隐藏滚动条但保持滚动功能 */
.messages-wrapper {
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.messages-wrapper::-webkit-scrollbar {
  display: none;
  width: 0;
  height: 0;
}
.history-row {
  margin-bottom: var(--spacing-4);
  font-size: var(--font-size-base);
  line-height: 1.6;
  color: var(--text-primary);
  background: var(--bg-glass);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-radius: var(--border-radius-lg);
  padding: var(--spacing-4) var(--spacing-5);
  box-shadow: var(--shadow-md);
  border: 1px solid rgba(255, 167, 38, 0.1);
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: slideInFromBottom 0.5s cubic-bezier(0.4, 0, 0.2, 1) both;
}

.history-row:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
  border-color: rgba(255, 167, 38, 0.2);
}

.history-row.assistant .role-label {
  color: var(--primary-color);
}

.history-row.user {
  background: linear-gradient(135deg, rgba(255, 248, 225, 0.9), rgba(255, 240, 210, 0.8));
  border-color: rgba(255, 167, 38, 0.15);
}

.history-row.assistant {
  background: linear-gradient(135deg, rgba(255, 236, 179, 0.9), rgba(255, 224, 130, 0.8));
  border-color: rgba(255, 167, 38, 0.15);
}

.role-label {
  font-weight: var(--font-weight-bold);
  margin-right: var(--spacing-2);
  font-size: var(--font-size-sm);
  opacity: 0.8;
}

@keyframes slideInFromBottom {
  0% {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}
.empty-text {
  text-align: center;
  color: var(--text-muted);
  margin-top: var(--spacing-12);
  background: var(--bg-glass);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  padding: var(--spacing-6);
  border-radius: var(--border-radius-xl);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-medium);
  box-shadow: var(--shadow-md);
  border: 1px solid var(--border-light);
  position: relative;
  overflow: hidden;
}

.empty-text::before {
  content: '💬';
  font-size: var(--font-size-3xl);
  display: block;
  margin-bottom: var(--spacing-3);
  opacity: 0.7;
}

.del-btn {
  background: rgba(244, 67, 54, 0.1);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  border: 1px solid rgba(244, 67, 54, 0.2);
  border-radius: var(--border-radius-sm);
  cursor: pointer;
  margin-left: var(--spacing-2);
  font-size: var(--font-size-sm);
  color: var(--error-color);
  position: absolute;
  right: var(--spacing-3);
  top: var(--spacing-3);
  padding: var(--spacing-1) var(--spacing-2);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--shadow-sm);
}

.del-btn:hover {
  background: rgba(244, 67, 54, 0.2);
  color: #b71c1c;
  transform: translateY(-1px);
  box-shadow: var(--shadow-md);
}
.history-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-3);
  padding: var(--spacing-4) var(--spacing-5) var(--spacing-6);
  border-top: 1px solid var(--border-light);
  background: var(--bg-glass);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow: var(--shadow-sm);
}

.pager-btn, .clear-btn {
  background: linear-gradient(135deg, var(--primary-color), var(--primary-hover));
  color: #fff;
  border: none;
  border-radius: var(--border-radius-md);
  padding: var(--spacing-2) var(--spacing-4);
  font-size: var(--font-size-sm);
  cursor: pointer;
  font-weight: var(--font-weight-semibold);
  box-shadow: var(--shadow-sm);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.pager-btn::before, .clear-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.pager-btn:hover:not(:disabled)::before, .clear-btn:hover::before {
  left: 100%;
}

.pager-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.pager-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.clear-btn {
  background: linear-gradient(135deg, var(--error-color), #e53935);
}

.clear-btn:hover {
  background: linear-gradient(135deg, #c62828, #b71c1c);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.page-indicator {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  font-weight: var(--font-weight-semibold);
  background: var(--bg-white);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  padding: var(--spacing-2) var(--spacing-4);
  border-radius: var(--border-radius-lg);
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
}

/* 自定义确认对话框样式 */
.confirm-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  border-radius: var(--border-radius-max);
  animation: fadeIn 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.confirm-dialog {
  background: var(--bg-glass);
  backdrop-filter: blur(24px);
  -webkit-backdrop-filter: blur(24px);
  border-radius: var(--border-radius-xl);
  padding: var(--spacing-6);
  max-width: 320px;
  width: 90%;
  box-shadow:
    var(--shadow-xl),
    0 0 0 1px rgba(255, 255, 255, 0.2);
  border: 1px solid var(--border-light);
  animation: slideInFromTop 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
  position: relative;
  overflow: hidden;
}

.confirm-dialog::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.05), rgba(255, 167, 38, 0.02));
  pointer-events: none;
}

.confirm-title {
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  color: var(--text-primary);
  text-align: center;
  margin-bottom: var(--spacing-3);
  position: relative;
  z-index: 1;
}

.confirm-title::before {
  content: '⚠️';
  display: block;
  font-size: var(--font-size-2xl);
  margin-bottom: var(--spacing-2);
  opacity: 0.8;
}

.confirm-message {
  font-size: var(--font-size-base);
  color: var(--text-secondary);
  text-align: center;
  margin-bottom: var(--spacing-5);
  line-height: 1.6;
  position: relative;
  z-index: 1;
}

.confirm-buttons {
  display: flex;
  gap: var(--spacing-3);
  justify-content: center;
}

.confirm-btn {
  padding: var(--spacing-3) var(--spacing-5);
  border: 2px solid transparent;
  border-radius: var(--border-radius-lg);
  font-size: var(--font-size-sm);
  font-weight: var(--font-weight-semibold);
  cursor: pointer;
  min-width: 80px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.confirm-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.confirm-btn.cancel {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  color: var(--text-secondary);
  border-color: var(--border-light);
  box-shadow: var(--shadow-sm);
}

.confirm-btn.cancel:hover {
  background: var(--bg-white);
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.confirm-btn.cancel:hover::before {
  left: 100%;
}

.confirm-btn.confirm {
  background: linear-gradient(135deg, var(--error-color), #e53935);
  color: #fff;
  box-shadow: var(--shadow-md);
}

.confirm-btn.confirm:hover {
  background: linear-gradient(135deg, #c62828, #b71c1c);
  transform: translateY(-2px);
  box-shadow: var(--shadow-lg);
}

.confirm-btn.confirm:hover::before {
  left: 100%;
}

@keyframes fadeIn {
  0% {
    opacity: 0;
  }
  100% {
    opacity: 1;
  }
}

@keyframes slideInFromTop {
  0% {
    opacity: 0;
    transform: translateY(-30px) scale(0.9);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* GPU加速优化 */
.chat-history-container,
.history-row,
.confirm-dialog {
  transform: translateZ(0);
  -webkit-transform: translateZ(0);
  will-change: transform;
}

/* 优化文字渲染 */
.history-title,
.history-row,
.confirm-title,
.confirm-message {
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

/* 微交互优化 */
.history-row:active {
  transform: translateY(-1px) scale(0.99);
  transition: transform 0.1s ease;
}

/* 移动端优化 */
@media (max-width: 768px) {
  .chat-history-container {
    width: 100%;
    height: 100vh;
    border-radius: 0;
  }

  .confirm-dialog {
    width: 95%;
    margin: 0 10px;
  }
}
</style> 