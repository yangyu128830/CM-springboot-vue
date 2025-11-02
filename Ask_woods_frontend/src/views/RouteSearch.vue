<template>
  <div class="route-search-page activity-mobile-container">
    <!-- 顶部栏 -->
    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="$router.push('/chatbox')" title="退出">退出</button>
      <!-- 顶部栏 -->
      <header class="activity-header">
        <button class="back-btn" @click="goBack" title="返回"><i class="icon-arrow"></i></button>
        <span class="header-title">小飞社区导航</span>
        <!-- 可添加更多功能按钮 -->
      </header>
      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">查路线</h1>
        <img src="@/assets/logo.jpg" alt="logo" class="activity-logo-title" />
      </div>
    </div>

    <!-- 路线查询表单 -->
    <section class="activity-list">
      <!-- 查询表单 -->
      <div class="route-search-form" @keydown="handleKeyPress">
        <!-- 起点 -->
        <div class="form-group">
          <label class="form-label" :class="{ 'error': formErrors.origin }">
            起点
            <span v-if="formErrors.origin" class="error-icon">⚠️</span>
          </label>
          <input
            type="text"
            class="form-input"
            :class="{ 'error': formErrors.origin }"
            placeholder="请输入起点地址"
            v-model="origin"
            @input="debouncedValidation"
            aria-label="起点地址"
            autocomplete="address-line1"
          >
          <div v-if="formErrors.origin" class="error-message">{{ formErrors.origin }}</div>
        </div>

        <!-- 终点 -->
        <div class="form-group">
          <label class="form-label" :class="{ 'error': formErrors.destination }">
            终点
            <span v-if="formErrors.destination" class="error-icon">⚠️</span>
          </label>
          <input
            type="text"
            class="form-input"
            :class="{ 'error': formErrors.destination }"
            placeholder="请输入终点地址"
            v-model="destination"
            @input="debouncedValidation"
            aria-label="终点地址"
            autocomplete="address-line2"
          >
          <div v-if="formErrors.destination" class="error-message">{{ formErrors.destination }}</div>
        </div>

        <!-- 通用错误信息 -->
        <div v-if="formErrors.general" class="general-error">
          <span class="error-icon">❌</span>
          {{ formErrors.general }}
        </div>

        <!-- 查询按钮 -->
        <button
          class="search-btn"
          :class="{ 'loading': isLoading }"
          :disabled="isLoading || !isFormValid"
          @click="searchRoute"
          aria-label="开始导航"
        >
          <span v-if="!isLoading">🚗 开始导航 (高德地图)</span>
          <span v-else>正在处理...</span>
        </button>

        <!-- 辅助按钮 -->
        <div class="form-actions">
          <button type="button" class="clear-btn" @click="clearForm" aria-label="清除表单">
            🗑️ 清除
          </button>
          <div class="form-tips">
            <span class="keyboard-tip">💡 按 Enter 键快速搜索</span>
          </div>
        </div>
      </div>

      <!-- 使用说明 -->
      <div class="route-info-note">
        <p>点击"开始导航"按钮将直接打开高德地图并开始导航，无需再次输入地址</p>
      </div>

    </section>
    
    <!-- 自定义提示框 -->
    <div v-if="showMessage" class="message-modal" :class="messageType">
      <div class="message-content">
        <div class="message-icon">
          <span v-if="messageType === 'success'">✅</span>
          <span v-else-if="messageType === 'error'">❌</span>
          <span v-else>ℹ️</span>
        </div>
        <div class="message-text">{{ messageText }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter, useRoute } from 'vue-router';
import { ref, onMounted } from 'vue';
import locations from '@/locations';

const router = useRouter();
const route = useRoute();
const origin = ref("");
const destination = ref("");
const showMessage = ref(false);
const messageText = ref("");
const messageType = ref("info"); // "info", "error", "success"

// 高级状态管理
const isLoading = ref(false);
const isFormValid = ref(false);
const formErrors = ref({});
const searchHistory = ref(JSON.parse(localStorage.getItem('routeSearchHistory') || '[]'));
const recentSearches = ref(JSON.parse(localStorage.getItem('recentSearches') || '[]'));

// 表单验证
const validateForm = () => {
  formErrors.value = {};

  if (!origin.value.trim()) {
    formErrors.value.origin = '请输入起点地址';
  }

  if (!destination.value.trim()) {
    formErrors.value.destination = '请输入终点地址';
  }

  if (origin.value.trim() && destination.value.trim() && origin.value.trim() === destination.value.trim()) {
    formErrors.value.general = '起点和终点不能相同';
  }

  isFormValid.value = Object.keys(formErrors.value).length === 0;
  return isFormValid.value;
};

const goBack = () => {
  router.push('/ServiceRequest');
};

function keywordMap(address) {
  // 先检查自定义社区点
  for (const key in locations) {
    if (address.includes(key)) {
      return locations[key].join(','); // 格式 "lng,lat"
    }
  }

  // 常用城市地标
  const map = {
    '大连': '121.614682,38.914003',
    '理工': '121.421882,38.986656',
    '大连理工大学': '121.421882,38.986656',
    '星海广场': '121.568436,38.878241',
    '火车站': '121.6216,38.9237',
    '大连火车站': '121.6216,38.9237',
    '周水子机场': '121.538123,38.965666',
    '东港': '121.6846,38.9212',
    '老虎滩': '121.6731,38.8602',
    '棒棰岛': '121.7181,38.8712',
    '开发区': '121.7891,39.0551',
    '金石滩': '121.7922,39.0922'
  };
  for (const key in map) {
    if (address.includes(key)) {
      return map[key]; // 直接返回经纬度
    }
  }
  return address; // 其他情况走API
}

async function getLocation(address) {
  const mapped = keywordMap(address);
  // 如果是经纬度格式，直接返回
  if (/^\d+\.\d+,\d+\.\d+$/.test(mapped)) {
    return mapped;
  }
  const key = 'cadf18596aeeeebf71dfc9488cb5dce6';
  const res = await fetch(`https://restapi.amap.com/v3/geocode/geo?address=${encodeURIComponent(mapped)}&key=${key}`);
  const data = await res.json();
  console.log('高德返回：', data); // 调试用
  if (data.geocodes && data.geocodes.length > 0) {
    return data.geocodes[0].location; // "经度,纬度"
  }
  return null;
}

async function searchRoute() {
  // 表单验证
  if (!validateForm()) {
    const errorMessages = Object.values(formErrors.value);
    showCustomMessage(errorMessages[0], 'error');
    return;
  }

  // 设置加载状态
  isLoading.value = true;

  try {
    showCustomMessage('正在解析地址...', 'info');

    // 并行解析地址以提高性能
    const [fromLoc, toLoc] = await Promise.all([
      getLocation(origin.value),
      getLocation(destination.value)
    ]);

    if (!fromLoc || !toLoc) {
      throw new Error('地址解析失败，请检查输入');
    }

    // 保存搜索记录
    saveSearchHistory({
      origin: origin.value.trim(),
      destination: destination.value.trim(),
      timestamp: Date.now()
    });

    // 使用URI API直接打开导航，无需用户再次输入
    const fromName = encodeURIComponent(origin.value);
    const toName = encodeURIComponent(destination.value);
    const url = `https://uri.amap.com/navigation?from=${fromLoc},${fromName}&to=${toLoc},${toName}&mode=car&policy=1&src=myapp&callnative=1`;

    showCustomMessage('正在打开高德地图...', 'success');

    // 添加延迟以显示成功消息
    setTimeout(() => {
      window.open(url, '_blank');
    }, 1000);

  } catch (error) {
    console.error('搜索路线失败:', error);
    showCustomMessage(error.message || '搜索失败，请重试', 'error');
  } finally {
    isLoading.value = false;
  }
}

// 保存搜索历史
function saveSearchHistory(searchData) {
  try {
    // 更新搜索历史
    searchHistory.value.unshift(searchData);
    searchHistory.value = searchHistory.value.slice(0, 10); // 保留最近10条

    // 更新最近搜索
    const searchKey = `${searchData.origin} → ${searchData.destination}`;
    const existingIndex = recentSearches.value.indexOf(searchKey);
    if (existingIndex > 0) {
      recentSearches.value.splice(existingIndex, 1);
    }
    if (existingIndex !== 0) {
      recentSearches.value.unshift(searchKey);
    }
    recentSearches.value = recentSearches.value.slice(0, 5); // 保留最近5个不同的搜索

    // 保存到本地存储
    localStorage.setItem('routeSearchHistory', JSON.stringify(searchHistory.value));
    localStorage.setItem('recentSearches', JSON.stringify(recentSearches.value));
  } catch (error) {
    console.warn('保存搜索历史失败:', error);
  }
}

function showCustomMessage(text, type) {
  messageText.value = text;
  messageType.value = type;
  showMessage.value = true;

  // 根据消息类型设置不同的显示时间
  const duration = type === 'error' ? 4000 : type === 'success' ? 2500 : 3000;

  setTimeout(() => {
    showMessage.value = false;
  }, duration);
}

// 键盘事件处理
function handleKeyPress(event) {
  if (event.key === 'Enter' && !event.shiftKey) {
    event.preventDefault();
    if (!isLoading.value && isFormValid.value) {
      searchRoute();
    }
  }
}

// 清除表单
function clearForm() {
  origin.value = '';
  destination.value = '';
  formErrors.value = {};
  isFormValid.value = false;
}

// 快速填充常用地址
function fillAddress(type, address) {
  if (type === 'origin') {
    origin.value = address;
  } else {
    destination.value = address;
  }
  validateForm();
}

// 性能优化：防抖验证
let validationTimer = null;
function debouncedValidation() {
  if (validationTimer) {
    clearTimeout(validationTimer);
  }
  validationTimer = setTimeout(() => {
    validateForm();
  }, 300);
}

// 当组件挂载时检查URL参数
onMounted(() => {
  // 检查URL参数
  if (route.query.start && route.query.end) {
    origin.value = route.query.start;
    destination.value = route.query.end;
    // 自动搜索路线
    searchRoute();
  }
});
</script>

<style scoped>
/* 基础样式 */
.route-search-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow:
    0 12px 32px rgba(255, 167, 38, 0.15),
    0 4px 16px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: pageSlideIn 1.2s cubic-bezier(0.16, 1, 0.3, 1);
  will-change: transform, opacity, filter;
  backface-visibility: hidden;
  perspective: 1000px;
}

@keyframes pageSlideIn {
  0% {
    opacity: 0;
    transform: translate3d(0, 60px, 0) scale3d(0.95, 0.95, 1);
    filter: blur(8px);
  }
  50% {
    opacity: 0.8;
    transform: translate3d(0, 20px, 0) scale3d(0.98, 0.98, 1);
    filter: blur(2px);
  }
  100% {
    opacity: 1;
    transform: translate3d(0, 0, 0) scale3d(1, 1, 1);
    filter: blur(0);
  }
}

.activity-top-bg {
  background: linear-gradient(135deg, #FFF3E0 0%, #FFECB3 70%, #FFE082 100%);
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow:
    0 4px 20px rgba(255, 167, 38, 0.2),
    0 2px 8px rgba(255, 193, 7, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  padding-bottom: 8px;
  position: relative;
  z-index: 2;
  animation: headerGlow 2s ease-in-out infinite alternate;
}

/* 内容区域样式 */
.activity-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 0 20px 0;
  /* 确保内容可以正常滚动 */
  min-height: 0;
  animation: contentSlideIn 1.2s ease-out 0.2s both;
}

@keyframes contentSlideIn {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  background: #fff;
  border-bottom: 1.5px solid #FFE0A3;
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 0 12px;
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
  animation: titleRowFadeIn 1.2s ease-out 0.4s both;
}

@keyframes titleRowFadeIn {
  0% {
    opacity: 0;
    transform: translateY(20px) scale(0.9);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', 'FZKai-Z03', 'KaiTi', cursive, sans-serif;
  font-size: 30px;
  font-weight: bold;
  color: var(--primary);
  text-shadow:
    0 2px 8px rgba(255, 167, 38, 0.4),
    0 4px 16px rgba(255, 167, 38, 0.2),
    0 2px 0 #FFF8E1;
  letter-spacing: 3px;
  margin: 0 10px 0 0;
  display: inline-block;
  background: linear-gradient(135deg, var(--primary), #FFE082);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: titleGlow 2.5s ease-in-out infinite alternate;
}

.activity-logo-title {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow:
    0 4px 16px rgba(255, 167, 38, 0.3),
    0 2px 8px rgba(255, 193, 7, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  margin-left: 2px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  animation: logoFloat 3s ease-in-out infinite;
  transition: transform 0.3s ease;
}

.activity-logo-title:hover {
  transform: scale(1.05);
}

@keyframes logoFloat {
  0%, 100% {
    transform: translateY(0px);
  }
  50% {
    transform: translateY(-3px);
  }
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

/* 路线查询表单样式 */
.route-search-form {
  padding: 24px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(255, 248, 225, 0.9)),
    radial-gradient(circle at 20% 20%, rgba(255, 167, 38, 0.08), transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(255, 193, 7, 0.06), transparent 50%);
  border-radius: 20px;
  box-shadow:
    0 8px 32px rgba(255, 167, 38, 0.15),
    0 4px 16px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  margin: 24px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  border: 1px solid rgba(255, 167, 38, 0.1);
  backdrop-filter: blur(12px);
  position: relative;
  overflow: hidden;
  animation: formSlideIn 0.8s cubic-bezier(0.16, 1, 0.3, 1) 0.6s both;
}

.route-search-form::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02), rgba(255, 193, 7, 0.01));
  pointer-events: none;
  border-radius: inherit;
}

@keyframes formSlideIn {
  0% {
    opacity: 0;
    transform: translateY(30px) scale(0.95);
    filter: blur(4px);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
    filter: blur(0);
  }
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  position: relative;
}

.form-label {
  font-size: 16px;
  color: var(--primary);
  font-weight: 600;
  letter-spacing: 0.3px;
  display: flex;
  align-items: center;
  gap: 8px;
  transition: color 0.3s ease;
}

.form-label::before {
  content: '';
  width: 6px;
  height: 6px;
  background: linear-gradient(135deg, var(--primary), #FFE082);
  border-radius: 50%;
  box-shadow: 0 0 8px rgba(255, 167, 38, 0.4);
  animation: labelDotPulse 2s ease-in-out infinite;
}

@keyframes labelDotPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.8;
  }
}

.form-input {
  width: 100%;
  padding: 16px 20px;
  border: 2px solid rgba(255, 167, 38, 0.2);
  border-radius: 16px;
  font-size: 16px;
  font-family: inherit;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  box-shadow:
    inset 0 2px 4px rgba(255, 167, 38, 0.08),
    0 2px 8px rgba(255, 167, 38, 0.06);
  transition: all 0.4s cubic-bezier(0.16, 1, 0.3, 1);
  outline: none;
  position: relative;
  overflow: hidden;
}

.form-input::placeholder {
  color: rgba(102, 102, 102, 0.7);
  font-weight: 400;
}

.form-input:focus {
  border-color: var(--primary);
  background: rgba(255, 255, 255, 0.98);
  box-shadow:
    inset 0 2px 4px rgba(255, 167, 38, 0.12),
    0 4px 16px rgba(255, 167, 38, 0.2),
    0 0 0 3px rgba(255, 167, 38, 0.1);
  transform: translateY(-2px);
}

.form-input:focus + .form-label {
  color: #E65100;
}

.form-input:hover:not(:focus) {
  border-color: rgba(255, 167, 38, 0.4);
  box-shadow:
    inset 0 2px 4px rgba(255, 167, 38, 0.1),
    0 4px 12px rgba(255, 167, 38, 0.15);
}

.search-btn {
  width: 100%;
  padding: 16px 20px;
  background: linear-gradient(135deg, var(--primary), #FFE082, #FF6B35);
  color: white;
  border: none;
  border-radius: 16px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  margin-top: 24px;
  transition: all 0.4s cubic-bezier(0.16, 1, 0.3, 1);
  box-shadow:
    0 4px 16px rgba(255, 167, 38, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  position: relative;
  overflow: hidden;
  letter-spacing: 0.5px;
  text-transform: uppercase;
  font-size: 15px;
  min-height: 52px;
}

.search-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.6s cubic-bezier(0.16, 1, 0.3, 1);
}

.search-btn:hover {
  background: linear-gradient(135deg, #FF6B35, var(--primary), #FFE082);
  transform: translateY(-3px) scale(1.02);
  box-shadow:
    0 8px 24px rgba(255, 167, 38, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.search-btn:hover::before {
  left: 100%;
}

.search-btn:active {
  transform: translateY(-1px) scale(1.01);
  transition: all 0.1s ease;
}

.search-btn:disabled {
  background: linear-gradient(135deg, #BDBDBD, #E0E0E0);
  cursor: not-allowed;
  transform: none;
  box-shadow:
    0 2px 8px rgba(189, 189, 189, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);
}

.search-btn:disabled:hover {
  background: linear-gradient(135deg, #BDBDBD, #E0E0E0);
  transform: none;
  box-shadow:
    0 2px 8px rgba(189, 189, 189, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);
}

/* 加载状态 */
.search-btn.loading {
  pointer-events: none;
  position: relative;
}

.search-btn.loading::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 20px;
  height: 20px;
  margin: -10px 0 0 -10px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top: 2px solid white;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 表单验证错误样式 */
.form-label.error {
  color: #f44336;
}

.form-input.error {
  border-color: #f44336;
  box-shadow:
    inset 0 2px 4px rgba(244, 67, 54, 0.08),
    0 2px 8px rgba(244, 67, 54, 0.15),
    0 0 0 3px rgba(244, 67, 54, 0.1);
}

.error-icon {
  margin-left: 8px;
  font-size: 14px;
}

.error-message {
  color: #f44336;
  font-size: 12px;
  margin-top: 4px;
  font-weight: 500;
  animation: errorShake 0.5s ease-in-out;
}

@keyframes errorShake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-2px); }
  75% { transform: translateX(2px); }
}

.general-error {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.1), rgba(244, 67, 54, 0.05));
  border: 1px solid rgba(244, 67, 54, 0.2);
  border-radius: 12px;
  padding: 12px 16px;
  color: #d32f2f;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  animation: errorSlideIn 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes errorSlideIn {
  0% {
    opacity: 0;
    transform: translateY(-10px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 表单辅助操作 */
.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid rgba(255, 167, 38, 0.1);
}

.clear-btn {
  background: rgba(158, 158, 158, 0.1);
  border: 1px solid rgba(158, 158, 158, 0.3);
  color: #666;
  border-radius: 12px;
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.clear-btn:hover {
  background: rgba(158, 158, 158, 0.2);
  border-color: rgba(158, 158, 158, 0.5);
  transform: translateY(-1px);
}

.form-tips {
  font-size: 12px;
  color: rgba(102, 102, 102, 0.8);
}

.keyboard-tip {
  background: rgba(255, 167, 38, 0.1);
  padding: 4px 8px;
  border-radius: 8px;
  border: 1px solid rgba(255, 167, 38, 0.2);
}

/* 表单组动画 */
.form-group {
  animation: formGroupFadeIn 0.6s cubic-bezier(0.16, 1, 0.3, 1) both;
}

.form-group:nth-child(1) { animation-delay: 0.1s; }
.form-group:nth-child(2) { animation-delay: 0.2s; }

@keyframes formGroupFadeIn {
  0% {
    opacity: 0;
    transform: translateX(-20px);
  }
  100% {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 搜索按钮增强交互 */
.search-btn:not(:disabled):active {
  transform: translateY(-2px) scale(0.98);
  transition: all 0.1s ease;
}

/* 加载状态的视觉反馈 */
.search-btn.loading {
  background: linear-gradient(135deg, #666, #999);
  cursor: not-allowed;
  animation: loadingPulse 1.5s ease-in-out infinite;
}

@keyframes loadingPulse {
  0%, 100% {
    box-shadow:
      0 4px 16px rgba(102, 102, 102, 0.3),
      inset 0 1px 0 rgba(255, 255, 255, 0.1);
  }
  50% {
    box-shadow:
      0 6px 20px rgba(102, 102, 102, 0.4),
      inset 0 1px 0 rgba(255, 255, 255, 0.2);
  }
}

/* 成功状态反馈 */
.form-input:focus:valid {
  border-color: #4CAF50;
  box-shadow:
    inset 0 2px 4px rgba(76, 175, 80, 0.08),
    0 4px 16px rgba(76, 175, 80, 0.2),
    0 0 0 3px rgba(76, 175, 80, 0.1);
}

/* 路线结果展示区域样式 */
.route-result {
  padding: 20px;
  margin-top: 16px;
  position: relative;
}

.result-info {
  margin-bottom: 16px;
}

.result-info p {
  margin: 4px 0;
  font-size: 14px;
  color: #333;
}

/* 箭头图标 */
.icon-arrow::before {
  content: "←";
  font-size: 18px;
}

.open-map-btn {
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 16px;
  font-size: 12px;
  padding: 2px 14px;
  margin: 8px 0 0 8px;
  cursor: pointer;
  box-shadow: 0 2px 8px var(--primary)33;
  transition: background 0.2s;
  height: 28px;
  min-width: 80px;
}

.open-map-btn:hover {
  background: var(--primary-light);
}

/* 3D 地图容器样式 */
.preview-map {
  width: 100%;
  height: 200px;
  border-radius: 16px;
  border: 1.5px solid var(--primary);
  margin-top: 16px;
  background: #f3f3f3;
  overflow: hidden;
  position: relative;
}

.map-label {
  position: absolute;
  bottom: 8px;
  right: 8px;
  background: rgba(255, 255, 255, 0.8);
  color: var(--primary);
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
  font-weight: bold;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

/* 悬浮规划面板 */
.plan-overlay {
  position: absolute;
  top: 12px;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.07);
  padding: 8px 12px;
  display: flex;
  gap: 8px;
  z-index: 1000;
  align-items: center;
}

.plan-input {
  width: 100px;
  padding: 4px 8px;
  border: 1px solid #FFE0A3;
  border-radius: 8px;
  font-size: 14px;
}

.plan-btn {
  background: var(--primary);
  color: #fff;
  border: none;
  border-radius: 8px;
  padding: 4px 12px;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
}

.plan-btn:hover {
  background: var(--primary-light);
}

/* 路线信息面板样式 */
.route-info-panel {
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 8px;
  padding: 8px 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  font-size: 14px;
  color: #333;
  line-height: 1.5;
  max-width: 200px;
  text-align: left;
}

.route-info-title {
  font-weight: bold;
  margin-bottom: 8px;
  padding-bottom: 4px;
  border-bottom: 1px solid #eee;
}

.route-info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
}

.info-label {
  font-weight: 500;
  color: #555;
}

.info-value {
  font-weight: bold;
  color: var(--primary);
}

/* 路线指引样式 */
.route-guide {
  margin: 20px 20px 0;
}

.guide-title {
  font-size: 16px;
  color: var(--primary);
  font-weight: bold;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.guide-title::before {
  content: "📍";
  margin-right: 8px;
}

.guide-steps {
  background: #fff8e1;
  border-radius: 16px;
  padding: 16px;
}

.step-item {
  display: flex;
  margin-bottom: 16px;
  align-items: flex-start;
}

.step-item:last-child {
  margin-bottom: 0;
}

.step-number {
  background: var(--primary);
  color: white;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
  margin-right: 12px;
  flex-shrink: 0;
}

.step-content {
  color: #333;
  font-size: 14px;
  line-height: 1.5;
}

.route-info-note {
  text-align: center;
  margin: 24px;
  padding: 16px 20px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.9), rgba(255, 248, 225, 0.8)),
    radial-gradient(circle at 50% 50%, rgba(255, 167, 38, 0.06), transparent 70%);
  border-radius: 16px;
  font-size: 14px;
  color: #555;
  line-height: 1.6;
  border: 1px solid rgba(255, 167, 38, 0.1);
  box-shadow:
    0 4px 12px rgba(255, 167, 38, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(8px);
  position: relative;
  animation: noteSlideIn 0.8s cubic-bezier(0.16, 1, 0.3, 1) 0.8s both;
}

.route-info-note::before {
  content: '💡';
  font-size: 18px;
  margin-right: 8px;
  vertical-align: middle;
  display: inline-block;
  animation: tipGlow 3s ease-in-out infinite;
}

@keyframes noteSlideIn {
  0% {
    opacity: 0;
    transform: translateY(20px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes tipGlow {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
}

/* 自定义提示框样式 */
.message-modal {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 1000;
  animation: modalSlideIn 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  pointer-events: none;
}

.message-content {
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(255, 248, 225, 0.95)),
    radial-gradient(circle at 30% 30%, rgba(255, 167, 38, 0.08), transparent 70%);
  border-radius: 24px;
  padding: 24px 28px;
  box-shadow:
    0 16px 48px rgba(0, 0, 0, 0.15),
    0 8px 24px rgba(255, 167, 38, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  min-width: 240px;
  max-width: 320px;
  border: 2px solid transparent;
  backdrop-filter: blur(20px);
  position: relative;
  overflow: hidden;
}

.message-content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02), rgba(255, 193, 7, 0.01));
  pointer-events: none;
  border-radius: inherit;
}

.message-icon {
  font-size: 36px;
  filter: drop-shadow(0 2px 8px rgba(0, 0, 0, 0.1));
  animation: iconBounce 0.6s cubic-bezier(0.68, -0.55, 0.265, 1.55);
  position: relative;
  z-index: 1;
}

.message-text {
  font-size: 17px;
  font-weight: 600;
  text-align: center;
  color: #333;
  line-height: 1.5;
  position: relative;
  z-index: 1;
  letter-spacing: 0.2px;
}

.message-modal.success .message-content {
  border-color: #4CAF50;
  box-shadow:
    0 16px 48px rgba(0, 0, 0, 0.15),
    0 8px 24px rgba(76, 175, 80, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.message-modal.success .message-content::before {
  background: linear-gradient(135deg, rgba(76, 175, 80, 0.03), rgba(76, 175, 80, 0.01));
}

.message-modal.error .message-content {
  border-color: #f44336;
  box-shadow:
    0 16px 48px rgba(0, 0, 0, 0.15),
    0 8px 24px rgba(244, 67, 54, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.message-modal.error .message-content::before {
  background: linear-gradient(135deg, rgba(244, 67, 54, 0.03), rgba(244, 67, 54, 0.01));
}

.message-modal.info .message-content {
  border-color: #2196F3;
  box-shadow:
    0 16px 48px rgba(0, 0, 0, 0.15),
    0 8px 24px rgba(33, 150, 243, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.message-modal.info .message-content::before {
  background: linear-gradient(135deg, rgba(33, 150, 243, 0.03), rgba(33, 150, 243, 0.01));
}

@keyframes modalSlideIn {
  0% {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0.7) rotate(-5deg);
  }
  50% {
    opacity: 0.9;
    transform: translate(-50%, -50%) scale(1.05) rotate(1deg);
  }
  100% {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1) rotate(0deg);
  }
}

@keyframes iconBounce {
  0% {
    transform: scale(0.3) rotate(-180deg);
    opacity: 0;
  }
  50% {
    transform: scale(1.1) rotate(0deg);
    opacity: 1;
  }
  70% {
    transform: scale(0.95);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translate(-50%, -50%) scale(0.8);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

/* 高级响应式设计 */
@media (max-width: 480px) {
  .route-search-page.activity-mobile-container {
    width: 100%;
    height: 100vh;
    border-radius: 0;
  }

  .route-search-form {
    margin: 16px;
    padding: 20px;
  }

  .form-input {
    padding: 14px 16px;
    font-size: 16px; /* 防止iOS缩放 */
  }

  .search-btn {
    padding: 14px 16px;
    font-size: 14px;
    min-height: 48px;
  }

  .route-info-note {
    margin: 16px;
    padding: 14px 16px;
    font-size: 13px;
  }

  .message-content {
    min-width: 200px;
    max-width: 280px;
    padding: 20px 24px;
  }
}

@media (max-width: 360px) {
  .route-search-form {
    margin: 12px;
    padding: 16px;
  }

  .form-input {
    padding: 12px 14px;
  }

  .search-btn {
    padding: 12px 14px;
    min-height: 44px;
  }
}

/* 增强无障碍访问 */
@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}

/* 高对比度模式支持 */
@media (prefers-contrast: high) {
  .form-input {
    border: 2px solid #000;
  }

  .search-btn {
    border: 2px solid #000;
  }

  .route-info-note {
    border: 2px solid #000;
  }
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .route-search-form {
    background:
      linear-gradient(135deg, rgba(45, 45, 45, 0.95), rgba(30, 30, 30, 0.9)),
      radial-gradient(circle at 20% 20%, rgba(255, 167, 38, 0.05), transparent 50%);
    border-color: rgba(255, 167, 38, 0.2);
  }

  .form-input {
    background: rgba(60, 60, 60, 0.9);
    border-color: rgba(255, 167, 38, 0.3);
    color: #fff;
  }

  .form-input::placeholder {
    color: rgba(200, 200, 200, 0.7);
  }

  .route-info-note {
    background:
      linear-gradient(135deg, rgba(45, 45, 45, 0.9), rgba(30, 30, 30, 0.8));
    border-color: rgba(255, 167, 38, 0.2);
    color: #ddd;
  }
}

/* 触摸设备优化 */
@media (hover: none) and (pointer: coarse) {
  .form-input {
    padding: 18px 20px; /* 增加触摸区域 */
  }

  .search-btn {
    min-height: 56px; /* 增加触摸区域 */
  }
}

/* 聚焦可见性增强 */
.form-input:focus-visible,
.search-btn:focus-visible {
  outline: 2px solid var(--primary);
  outline-offset: 2px;
}

/* 打印样式 */
@media print {
  .route-search-form,
  .route-info-note {
    background: white !important;
    box-shadow: none !important;
    border: 1px solid #ccc !important;
  }
}

/* 顶部发光动画 */
@keyframes headerGlow {
  0% {
    box-shadow:
      0 4px 20px rgba(255, 167, 38, 0.2),
      0 2px 8px rgba(255, 193, 7, 0.15),
      inset 0 1px 0 rgba(255, 255, 255, 0.4);
  }
  100% {
    box-shadow:
      0 6px 24px rgba(255, 167, 38, 0.3),
      0 3px 12px rgba(255, 193, 7, 0.25),
      inset 0 1px 0 rgba(255, 255, 255, 0.6);
  }
}

/* 标题发光动画 */
@keyframes titleGlow {
  0% {
    filter: brightness(1) drop-shadow(0 2px 8px rgba(255, 167, 38, 0.3));
  }
  100% {
    filter: brightness(1.1) drop-shadow(0 4px 12px rgba(255, 167, 38, 0.5));
  }
}
</style>


