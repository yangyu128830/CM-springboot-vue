<template>
  <!-- 统一容器类名�?"activity-page activity-mobile-container" -->
  <div class="activity-page activity-mobile-container">
    <div class="success-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="goToServiceList" title="退出">退出</button>
      <!-- 顶部栏 -->
      <header class="activity-header">
        <span class="header-title">提交结果</span>
      </header>
      <!-- 成功图标和标题 -->
      <div class="success-icon-container">
        <div class="success-icon">✔</div>
        <h1 class="success-title">提交成功</h1>
        <p class="success-desc">我们已收到您的反馈</p>
        <p>工作人员将尽快为您处理</p>
      </div>
    </div>

    <!-- 处理进度信息 -->
    <div class="progress-container">
      <div class="progress-item active">
        <div class="progress-step">1</div>
        <div class="progress-text">反馈提交</div>
      </div>
      <div class="progress-line active"></div>
      <div class="progress-item">
        <div class="progress-step">2</div>
        <div class="progress-text">工作人员受理</div>
      </div>
      <div class="progress-line"></div>
      <div class="progress-item">
        <div class="progress-step">3</div>
        <div class="progress-text">问题处理</div>
      </div>
      <div class="progress-line"></div>
      <div class="progress-item">
        <div class="progress-step">4</div>
        <div class="progress-text">处理完成</div>
      </div>
    </div>

    <!-- 预计处理时间 -->
    <div class="estimated-time">
      <i class="time-icon">⏰</i>
      <span>预计处理时间：3-5个工作日</span>
    </div>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <button class="action-btn primary" @click="goToMyServices">
        查看我的记录
      </button>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router';

export default {
  name: 'FeedbackSuccess',
  setup() {
    const router = useRouter();

    return {
      goToServiceList() {
        router.push('/ServiceRequest');
      },
      goToMyServices() {
        router.push('/myservice');
      }
    }
  }
}
</script>

<style scoped>
/* 核心：复用ServiceRequest页面的容器样式，固定宽高393px×852px */
.activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(15px);
}

.success-top-bg {
  background: #FFF8E1;
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow: 0 2px 12px var(--primary)11;
  padding-bottom: 30px;
  position: relative;
  text-align: center;
}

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



.success-icon-container {
  margin-top: 30px;
  padding: 0 20px;
}

.success-icon {
  width: 80px;
  height: 80px;
  background: #4CAF50;
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  margin: 0 auto 20px;
  box-shadow: 0 4px 12px rgba(76, 175, 80, 0.3);
}

.success-title {
  font-size: 24px;
  color: var(--primary);
  text-align: center;
  margin-bottom: 10px;
  font-weight: bold;
}

.success-desc {
  font-size: 15px;
  color: #666;
  text-align: center;
  line-height: 1.5;
  max-width: 280px;
  margin: 0 auto;
}

/* 进度条容器宽度限制（适配393px页面�?*/
.progress-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 30px 15px 10px; /* 左右padding减少�?5px，避免溢�?*/
  position: relative;
  margin-top: 10px;
  width: 100%; /* 强制宽度100%，适应容器 */
  box-sizing: border-box; /* 包含padding计算 */
}

.progress-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  z-index: 2;
  width: 20%;
}

.progress-step {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: #f5f5f5;
  color: #999;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  margin-bottom: 8px;
  border: 2px solid #e0e0e0;
}

.progress-text {
  font-size: 12px;
  color: #999;
  text-align: center;
  white-space: nowrap;
}

.progress-line {
  flex: 1;
  height: 2px;
  background: #e0e0e0;
  margin: 0 4px;
}

/* 激活状态样�?*/
.progress-item.active .progress-step {
  background: var(--primary);
  color: white;
  border-color: var(--primary);
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.3);
}

.progress-item.active .progress-text {
  color: var(--primary);
  font-weight: 500;
}

.progress-line.active {
  background: var(--primary);
}

.estimated-time {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 10px auto 30px;
  padding: 8px 16px;
  background: #f9f9f9;
  border-radius: 16px;
  font-size: 14px;
  color: #666;
  border: 1px solid #f0f0f0;
}

.time-icon {
  margin-right: 6px;
  font-size: 16px;
}

/* 按钮容器适配页面宽度 */
.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 0 20px;
  margin-top: auto;
  margin-bottom: 30px;
  box-sizing: border-box;
}

.action-btn {
  padding: 14px 0;
  border-radius: 24px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
  width: 100%; /* 按钮宽度100%，适应容器 */
}

.action-btn:not(.primary) {
  background: white;
  color: var(--primary);
  border: 1.5px solid var(--primary);
}

.action-btn.primary {
  background: var(--primary);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.3);
}

.action-btn:hover {
  transform: translateY(-2px);
}

.action-btn:not(.primary):hover {
  background: #fff8e1;
}

.action-btn.primary:hover {
  background: var(--primary-light);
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

.icon-arrow::before {
  content: "";
  font-size: 18px;
}
</style>


