<template>
  <div class="activity-page activity-mobile-container">
    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="$router.push('/chatbox')" title="退出">退出</button>
      
      <!-- 顶部栏 -->
      <header class="activity-header">
        <button class="back-btn" @click="goBack" title="返回"><i class="icon-arrow"></i></button>
        <span class="header-title">小飞社区导航</span>
        <!-- 移除"我的服务"按钮 -->
      </header>
      
      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">社区服务</h1>
        <img src="@/assets/logo.jpg" alt="logo" class="activity-logo-title" />
      </div>
    </div>

    <!-- 服务卡片容器 -->
    <section class="activity-list">
      <div class="service-cards-grid">
        <!-- 解决社区问题卡片 -->
        <div class="service-card" @click="goToService('problem')">
          <img src="@/assets/解决社区问题.jpg" alt="解决问题" class="service-img" />
          <div class="service-info">
            <div class="service-title">解决社区问题</div>
            <div class="service-desc">反馈环境、设施等问题</div>
          </div>     
        </div>

        <!-- 设备报修卡片 -->
        <div class="service-card" @click="goToService('repair')">
          <img src="@/assets/设备维修.png" alt="设备报修" class="service-img" />
          <div class="service-info">
            <div class="service-title">设备报修</div>
            <div class="service-desc">电梯、照明等故障报修</div>
          </div>
        </div>

        <!-- 办事指南卡片 -->
        <div class="service-card" @click="goToService('guide')">
          <img src="@/assets/办事指南.png" alt="办事指南" class="service-img" />
          <div class="service-info">
            <div class="service-title">办事指南</div>
            <div class="service-desc">查询办证、报销等流程</div>
          </div>
        </div>

        <!-- 社区缴费卡片 -->
        <div class="service-card" @click="goToService('payment')">
          <img src="@/assets/缴纳费用.png" alt="社区缴费" class="service-img" />
          <div class="service-info">
            <div class="service-title">社区缴费</div>
            <div class="service-desc">物业费、水电费等缴费</div>
          </div>
        </div>

      </div>
    </section>

    <!-- 已删除：底部服务记录按钮 -->
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();

const goBack = () => {
  window.history.back();
};

const goToService = (type) => {
  if (type === 'problem') {
    router.push('/problem');
  } else if (type === 'repair') {
    router.push('/repair');
  } else if (type === 'guide') {
    router.push('/guide');
  } else if (type === 'payment') {
    router.push('/payment');
  }
};

// 已删除：goMyRecords 方法
</script>

<style scoped>
/* 基础样式保持不变，删除与服务记录按钮相关的样式 */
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

.activity-top-bg {
  background: #FFF8E1;
  border-top-left-radius: 32px;
  border-top-right-radius: 32px;
  box-shadow: 0 2px 12px var(--primary)11;
  padding-bottom: 8px;
  position: relative;
  z-index: 2;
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
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', 'FZKai-Z03', 'KaiTi', cursive, sans-serif;
  font-size: 30px;
  font-weight: bold;
  color: var(--primary);
  text-shadow: 0 2px 8px var(--primary)33, 0 2px 0 #fffbe7;
  letter-spacing: 3px;
  margin: 0 10px 0 0;
  display: inline-block;
}

.activity-logo-title {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 8px var(--primary)22;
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

/* 服务卡片样式 */
.service-cards-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  padding: 0 20px;
  margin-top: 16px;
  grid-template-rows: repeat(2, auto);
}

.service-card {
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: all 0.3s ease;
  position: relative;
  height: 180px;
  cursor: pointer;
}

.service-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(255, 167, 38, 0.2);
}

.service-img {
  width: 100%;
  height: 100px;
  object-fit: cover;
}

.service-info {
  padding: 12px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding-bottom: 36px;
}

.service-title {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary);
  margin-bottom: 4px;
}

.service-desc {
  font-size: 13px;
  color: #666;
  line-height: 1.4;
}

/* 箭头图标 */
.icon-arrow::before {
  content: "←";
  font-size: 18px;
}
</style>


