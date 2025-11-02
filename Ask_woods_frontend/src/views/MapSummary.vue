<template>
  <div class="activity-page activity-mobile-container">
    <div class="activity-top-bg">
      <!-- 退出按钮 -->
      <button class="exit-btn" @click="$router.push('/chatbox')" title="退出">退出</button>
      
      <!-- 顶部栏 -->
      <header class="activity-header">

        <span class="header-title">小飞社区导航</span>
      </header>
      
      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">查地图服务</h1>
        <img src="@/assets/logo.jpg" alt="logo" class="activity-logo-title" />
      </div>
    </div>

      <!-- 装饰性背景元素 -->
  <div class="background-decoration">
    <div class="floating-circle circle-1"></div>
    <div class="floating-circle circle-2"></div>
    <div class="floating-circle circle-3"></div>
    </div>

    <!-- 地图服务卡片容器 -->
  <section class="activity-list scrollable-content">
      <!-- 查路线服务特色板块 -->
      <div class="route-hero-section" @click="goToService('route-search')">
        <div class="route-hero-container">
          <!-- 头部区域 -->
          <div class="route-hero-header">
            <div class="route-hero-icon-area">
              <div class="hero-icon-container">
                <div class="hero-main-icon">🗺️</div>
                <div class="hero-icon-ring"></div>
                <div class="hero-icon-particles">
                  <div class="hero-particle particle-1"></div>
                  <div class="hero-particle particle-2"></div>
                  <div class="hero-particle particle-3"></div>
                  <div class="hero-particle particle-4"></div>
          </div>     
              </div>
            </div>

            <div class="route-hero-title-section">
              <div class="hero-title-row">
                <h2 class="hero-main-title">
                  查路线服务
                  <span class="hero-title-accent">PRO</span>
                </h2>
                <div class="route-hero-badge">
                  <span class="badge-icon">👑</span>
                  <span class="badge-text">热推</span>
                  <div class="badge-glow"></div>
                </div>
              </div>
              <p class="hero-subtitle">
                🚀 智能路线规划，快速到达目的地
              </p>
            </div>
          </div>

          <!-- 内容区域 -->
          <div class="route-hero-body">
            <div class="hero-features-grid">
              <div class="feature-item">
                <div class="feature-icon-wrapper">
                  <span class="feature-icon">🧭</span>
                </div>
                <span class="feature-text">精准导航</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon-wrapper">
                  <span class="feature-icon">⚡</span>
                </div>
                <span class="feature-text">实时路况</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon-wrapper">
                  <span class="feature-icon">🎯</span>
                </div>
                <span class="feature-text">多路线选择</span>
              </div>
              <div class="feature-item">
                <div class="feature-icon-wrapper">
                  <span class="feature-icon">🕐</span>
                </div>
                <span class="feature-text">24小时服务</span>
              </div>
            </div>

            <!-- CTA 按钮区域 -->
            <div class="hero-actions">
              <button class="hero-cta-button">
                <span class="cta-text">立即体验</span>
                <span class="cta-arrow">→</span>
              </button>
              <div class="hero-meta">
                <span class="meta-text">已有 <strong>10万+</strong> 用户使用</span>
              </div>
            </div>
          </div>

          <!-- 装饰元素 -->
          <div class="route-hero-decorations">
            <div class="hero-sparkle sparkle-1">🌟</div>
            <div class="hero-sparkle sparkle-2">✨</div>
            <div class="hero-sparkle sparkle-3">💫</div>
            <div class="hero-shape shape-circle"></div>
            <div class="hero-shape shape-triangle"></div>
          </div>
        </div>

        <!-- 背景装饰效果 -->
        <div class="route-hero-bg">
          <div class="bg-gradient-1"></div>
          <div class="bg-gradient-2"></div>
          <div class="bg-particles">
            <div class="bg-particle bg-p-1"></div>
            <div class="bg-particle bg-p-2"></div>
            <div class="bg-particle bg-p-3"></div>
            <div class="bg-particle bg-p-4"></div>
            <div class="bg-particle bg-p-5"></div>
          </div>
        </div>

        <!-- 推荐徽章 -->
        <div class="route-hero-badge">
          <span class="badge-icon">👑</span>
          <span class="badge-text">热推服务</span>
          <div class="badge-glow"></div>
        </div>
      </div>

      <!-- 标题：懒得查 -->
      <div class="lazy-title">懒得查？直接点→</div>

      <!-- 第二行及以下：社区建筑群 -->
      <div class="service-cards-grid">
        <!-- 物业处 -->
        <div class="service-card" @click="goToBuilding('property')">
          <div class="service-icon-container">
            <div class="service-icon">🏢</div>
          </div>
          <div class="service-info">
            <div class="service-title">物业处</div>
            <div class="service-desc">社区物业服务中心位置</div>
          </div>     
        </div>

        <!-- 保安处 -->
        <div class="service-card" @click="goToBuilding('security')">
          <div class="service-icon-container">
            <div class="service-icon">🛡️</div>
          </div>
          <div class="service-info">
            <div class="service-title">保安处</div>
            <div class="service-desc">社区安保值班地点</div>
          </div>
        </div>

        <!-- 社区活动中心 -->
        <div class="service-card" @click="goToBuilding('activity')">
          <div class="service-icon-container">
            <div class="service-icon">🎭</div>
          </div>
          <div class="service-info">
            <div class="service-title">活动中心</div>
            <div class="service-desc">社区文化活动举办地</div>
          </div>
        </div>

        <!-- 停车场 -->
        <div class="service-card" @click="goToBuilding('parking')">
          <div class="service-icon-container">
            <div class="service-icon">🚗</div>
          </div>
          <div class="service-info">
            <div class="service-title">停车场</div>
            <div class="service-desc">社区内停车位分布</div>
          </div>
        </div>

        <!-- 社区医院 -->
        <div class="service-card" @click="goToBuilding('hospital')">
          <div class="service-icon-container">
            <div class="service-icon">🏥</div>
          </div>
          <div class="service-info">
            <div class="service-title">社区医院</div>
            <div class="service-desc">社区医疗服务中心</div>
          </div>
        </div>

        <!-- 快递柜 -->
        <div class="service-card" @click="goToBuilding('locker')">
          <div class="service-icon-container">
            <div class="service-icon">📦</div>
          </div>
          <div class="service-info">
            <div class="service-title">快递柜</div>
            <div class="service-desc">自助取件柜分布点</div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();



// 跳转服务页面
const goToService = (type) => {
  router.push(`/${type}`);
};

// 跳转建筑群详情
const goToBuilding = (building) => {
  router.push(`/building-detail/${building}`);
};
</script>

<style scoped>
/* 复用原有样式，新增特定样式 */
.activity-page.activity-mobile-container {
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
  animation: pageSlideIn 1.2s cubic-bezier(0.16, 1, 0.3, 1);
  will-change: transform, opacity, filter;
  backface-visibility: hidden;
  perspective: 1000px;
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.2);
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

/* 顶部栏样式复用 */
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

.activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 48px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(255, 248, 225, 0.9));
  border-bottom: 2px solid transparent;
  border-image: linear-gradient(90deg, var(--primary), #FFE082, var(--primary)) 1;
  position: sticky;
  top: 0;
  z-index: 10;
  padding: 0 12px;
  position: relative;
  backdrop-filter: blur(15px);
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.1);
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--primary);
  letter-spacing: 1.5px;
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  pointer-events: none;
  text-shadow: 0 1px 2px rgba(255, 167, 38, 0.3);
  animation: titleShimmer 3s ease-in-out infinite;
}

@keyframes titleShimmer {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.8;
  }
}



.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 24px 0 24px 0;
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
  font-size: 32px;
  font-weight: bold;
  color: var(--primary);
  text-shadow:
    0 2px 8px rgba(255, 167, 38, 0.4),
    0 4px 16px rgba(255, 167, 38, 0.2),
    0 2px 0 #FFF8E1;
  letter-spacing: 4px;
  margin: 0 12px 0 0;
  display: inline-block;
  background: linear-gradient(135deg, var(--primary), #FFE082);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: titleGlow 2.5s ease-in-out infinite alternate;
}

@keyframes titleGlow {
  0% {
    filter: brightness(1) drop-shadow(0 2px 8px rgba(255, 167, 38, 0.3));
  }
  100% {
    filter: brightness(1.1) drop-shadow(0 4px 12px rgba(255, 167, 38, 0.5));
  }
}

.activity-logo-title {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow:
    0 4px 16px rgba(255, 167, 38, 0.3),
    0 2px 8px rgba(255, 193, 7, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  margin-left: 4px;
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

/* 卡片布局样式 */
.service-cards-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  padding: 0 24px;
  margin-top: 20px;
  animation: cardsFadeIn 1s ease-out 0.6s both;
}

@keyframes cardsFadeIn {
  0% {
    opacity: 0;
    transform: translateY(30px);
  }
  100% {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 第一行单独样式（只显示1个卡片居中） */
.first-row {
  grid-template-columns: 1fr; /* 单列布局 */
  max-width: 380px; /* 限制最大宽度 */
  margin: 12px auto 0; /* 水平居中 */
  animation: featuredCardFadeIn 1s ease-out 0.8s both;
}

@keyframes featuredCardFadeIn {
  0% {
    opacity: 0;
    transform: translateY(40px) scale(0.9);
  }
  100% {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 图标容器样式 */
.service-icon-container {
  width: 100%;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.1), rgba(255, 193, 7, 0.1));
  border-radius: 12px 12px 0 0;
  position: relative;
  overflow: hidden;
}

.service-icon {
  font-size: 40px;
  filter: drop-shadow(0 2px 4px rgba(255, 167, 38, 0.3));
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1);
  will-change: transform;
}

.service-card:hover .service-icon {
  transform: translate3d(0, 0, 0) scale3d(1.15, 1.15, 1) rotate(8deg);
}

.service-icon-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(45deg, transparent 30%, rgba(255, 255, 255, 0.1) 50%, transparent 70%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.service-card:hover .service-icon-container::before {
  opacity: 1;
}

/* 隐藏式滚动 */
.activity-page.activity-mobile-container::-webkit-scrollbar {
  display: none; /* Chrome, Safari, and Opera */
}

.activity-page.activity-mobile-container {
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

.scrollable-content {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
  padding-bottom: 40px;
  scroll-behavior: smooth;
  will-change: scroll-position;
  /* 优化滚动性能 */
  -webkit-overflow-scrolling: touch;
  overscroll-behavior: contain;
}

.scrollable-content::-webkit-scrollbar {
  display: none; /* Chrome, Safari, and Opera */
}

/* 无方框限制的查路线服务特色板块 - 超紧凑版 */
.route-hero-section {
  width: 100%;
  margin-bottom: 16px;
  position: relative;
  cursor: pointer;
  overflow: visible;
  border-radius: 16px;
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1),
              box-shadow 0.4s cubic-bezier(0.16, 1, 0.3, 1);
  will-change: transform, box-shadow;
  backface-visibility: hidden;
}

.route-hero-section:hover {
  transform: translate3d(0, -6px, 0);
}

/* 主容器 - 超紧凑版 */
.route-hero-container {
  position: relative;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(255, 248, 225, 0.9)),
    radial-gradient(circle at 20% 20%, rgba(255, 167, 38, 0.08), transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(255, 193, 7, 0.06), transparent 50%);
  border-radius: 16px;
  border: 1px solid transparent;
  border-image: linear-gradient(135deg, var(--primary), #FFE082, #FF6B35) 1;
  box-shadow:
    0 8px 24px rgba(255, 167, 38, 0.2),
    0 4px 12px rgba(255, 193, 7, 0.15),
    0 2px 6px rgba(255, 235, 59, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  backdrop-filter: blur(16px);
  padding: 18px 22px;
  overflow: hidden;
}

.route-hero-section:hover .route-hero-container {
  box-shadow:
    0 24px 64px rgba(255, 167, 38, 0.3),
    0 12px 32px rgba(255, 193, 7, 0.25),
    0 6px 16px rgba(255, 235, 59, 0.2),
    inset 0 2px 0 rgba(255, 255, 255, 0.8);
}

/* 头部区域布局 - 超紧凑版 */
.route-hero-header {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 14px;
  position: relative;
}

/* 左侧图标区域 */
.route-hero-icon-area {
  flex-shrink: 0;
  position: relative;
}

.hero-icon-container {
  width: 56px;
  height: 56px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    linear-gradient(135deg, rgba(255, 167, 38, 0.2), rgba(255, 193, 7, 0.15)),
    radial-gradient(circle at 30% 30%, rgba(255, 255, 255, 0.5), transparent 70%);
  border-radius: 12px;
  border: 1px solid rgba(255, 255, 255, 0.3);
  box-shadow:
    0 6px 16px rgba(255, 167, 38, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  transition: all 0.4s ease;
  overflow: hidden;
}

.route-hero-section:hover .hero-icon-container {
  transform: scale(1.05) rotate(5deg);
  box-shadow:
    0 10px 24px rgba(255, 167, 38, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

/* 标题区域 */
.route-hero-title-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.hero-title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.hero-main-title {
  font-size: 20px;
  font-weight: 800;
  color: var(--primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
  text-shadow:
    0 1px 4px rgba(255, 167, 38, 0.4),
    0 1px 2px rgba(255, 167, 38, 0.3);
  line-height: 1.2;
  letter-spacing: 0.2px;
}

.hero-title-accent {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 12px;
  font-weight: 900;
  letter-spacing: 0.5px;
  text-shadow: none;
}

.hero-subtitle {
  font-size: 12px;
  color: #666;
  font-weight: 500;
  opacity: 0.9;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 4px;
  line-height: 1.3;
}

.hero-main-icon {
  font-size: 24px;
  filter: drop-shadow(0 1px 3px rgba(255, 167, 38, 0.3));
  position: relative;
  z-index: 2;
  animation: heroIconPulse 3s cubic-bezier(0.4, 0, 0.6, 1) infinite;
  will-change: transform;
}

@keyframes heroIconPulse {
  0%, 100% {
    transform: scale3d(1, 1, 1);
  }
  50% {
    transform: scale3d(1.1, 1.1, 1);
  }
}

.hero-icon-ring {
  position: absolute;
  top: -8px;
  left: -8px;
  right: -8px;
  bottom: -8px;
  border-radius: 32px;
  background: linear-gradient(45deg, rgba(255, 167, 38, 0.3), rgba(255, 193, 7, 0.2));
  animation: ringPulse 4s ease-in-out infinite;
}

@keyframes ringPulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(1);
  }
  50% {
    opacity: 0.6;
    transform: scale(1.05);
  }
}

.hero-icon-particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.hero-particle {
  position: absolute;
  width: 6px;
  height: 6px;
  background: rgba(255, 167, 38, 0.8);
  border-radius: 50%;
  animation: heroParticleFloat 4s ease-in-out infinite;
}

.hero-particle.particle-1 {
  top: 15%;
  left: 20%;
  animation-delay: 0s;
}

.hero-particle.particle-2 {
  top: 70%;
  right: 25%;
  animation-delay: 1.5s;
}

.hero-particle.particle-3 {
  bottom: 20%;
  left: 70%;
  animation-delay: 2.5s;
}

.hero-particle.particle-4 {
  top: 40%;
  right: 15%;
  animation-delay: 3.5s;
}

@keyframes heroParticleFloat {
  0%, 100% {
    transform: translateY(0px) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: translateY(-12px) scale(1.3);
    opacity: 1;
  }
}

/* 中间文字内容区域 */
.route-hero-text {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.hero-title-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.hero-main-title {
  font-size: 32px;
  font-weight: 800;
  color: var(--primary);
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
  text-shadow:
    0 3px 8px rgba(255, 167, 38, 0.4),
    0 1px 3px rgba(255, 167, 38, 0.3);
  line-height: 1.2;
  letter-spacing: 0.5px;
}

.hero-title-accent {
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-size: 18px;
  font-weight: 900;
  letter-spacing: 2px;
  text-shadow: none;
}

.hero-subtitle {
  font-size: 16px;
  color: #666;
  font-weight: 500;
  opacity: 0.9;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* 内容区域 - 超紧凑版 */
.route-hero-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

/* 功能特性网格 */
.hero-features-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 10px;
  background: rgba(255, 167, 38, 0.08);
  border-radius: 10px;
  border: 1px solid rgba(255, 167, 38, 0.15);
  transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1),
              background-color 0.3s cubic-bezier(0.16, 1, 0.3, 1),
              box-shadow 0.3s cubic-bezier(0.16, 1, 0.3, 1),
              border-color 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  backdrop-filter: blur(5px);
  box-shadow: 0 1px 3px rgba(255, 167, 38, 0.1);
  will-change: transform, background-color, box-shadow, border-color;
}

.feature-item:hover {
  background: rgba(255, 167, 38, 0.12);
  transform: translate3d(0, -3px, 0);
  box-shadow: 0 6px 16px rgba(255, 167, 38, 0.2);
  border-color: rgba(255, 167, 38, 0.25);
}

.feature-icon-wrapper {
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.15), rgba(255, 193, 7, 0.1));
  border-radius: 5px;
  border: 1px solid rgba(255, 167, 38, 0.2);
}

.feature-icon {
  font-size: 10px;
  display: block;
}

.feature-text {
  font-size: 11px;
  font-weight: 600;
  color: var(--primary);
  flex: 1;
}

/* CTA 按钮区域 - 超紧凑版 */
.hero-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.hero-cta-button {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 14px;
  background: linear-gradient(135deg, var(--primary), #FFE082, #FF6B35);
  border-radius: 12px;
  color: white;
  font-weight: 700;
  font-size: 12px;
  box-shadow:
    0 3px 8px rgba(255, 167, 38, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  transition: transform 0.3s cubic-bezier(0.16, 1, 0.3, 1),
              box-shadow 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  border: none;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  will-change: transform, box-shadow;
  backface-visibility: hidden;
}

.hero-cta-button::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: transform 0.6s cubic-bezier(0.16, 1, 0.3, 1);
  will-change: transform;
}

.hero-cta-button:hover::before {
  transform: translateX(100%);
}

.hero-cta-button:hover {
  transform: translate3d(0, -3px, 0);
  box-shadow:
    0 8px 24px rgba(255, 167, 38, 0.5),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.cta-arrow {
  font-size: 14px;
  animation: ctaArrowBounce 2s ease-in-out infinite;
  transition: transform 0.3s ease;
}

.hero-cta-button:hover .cta-arrow {
  transform: translateX(3px);
}

@keyframes ctaArrowBounce {
  0%, 100% {
    transform: translate3d(0, 0, 0);
  }
  50% {
    transform: translate3d(4px, 0, 0);
  }
}

/* 用户统计信息 - 超紧凑版 */
.hero-meta {
  display: flex;
  align-items: center;
  gap: 4px;
  opacity: 0.8;
}

.meta-text {
  font-size: 11px;
  color: #666;
  font-weight: 500;
}

.meta-text strong {
  color: var(--primary);
  font-weight: 700;
}

/* 装饰元素 */
.route-hero-decorations {
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
  z-index: 1;
}

.hero-sparkle {
  position: absolute;
  font-size: 20px;
  animation: heroSparkleFloat 3s ease-in-out infinite;
}

.hero-sparkle.sparkle-1 {
  top: 15%;
  right: 8%;
  animation-delay: 0s;
}

.hero-sparkle.sparkle-2 {
  top: 50%;
  right: 12%;
  animation-delay: 1.5s;
  font-size: 16px;
}

.hero-sparkle.sparkle-3 {
  bottom: 20%;
  right: 6%;
  animation-delay: 2.5s;
}

@keyframes heroSparkleFloat {
  0%, 100% {
    transform: scale(1) rotate(0deg);
    opacity: 0.6;
  }
  50% {
    transform: scale(1.3) rotate(180deg);
    opacity: 1;
  }
}

.hero-shape {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.1), rgba(255, 193, 7, 0.05));
  backdrop-filter: blur(8px);
  animation: heroShapeFloat 5s ease-in-out infinite;
}

.hero-shape.shape-circle {
  width: 24px;
  height: 24px;
  top: 25%;
  right: 25%;
  animation-delay: 0s;
}

.hero-shape.shape-triangle {
  width: 18px;
  height: 18px;
  bottom: 30%;
  right: 20%;
  animation-delay: 2.5s;
  clip-path: polygon(50% 0%, 0% 100%, 100% 100%);
  background: linear-gradient(135deg, rgba(255, 193, 7, 0.12), rgba(255, 235, 59, 0.08));
}

@keyframes heroShapeFloat {
  0%, 100% {
    transform: translateY(0px) scale(1) rotate(0deg);
    opacity: 0.4;
  }
  50% {
    transform: translateY(-10px) scale(1.2) rotate(180deg);
    opacity: 0.7;
  }
}

.hero-shape {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.15), rgba(255, 193, 7, 0.1));
  backdrop-filter: blur(8px);
  animation: heroShapeFloat 5s ease-in-out infinite;
}

.hero-shape.shape-1 {
  width: 20px;
  height: 20px;
  top: 20%;
  right: 40%;
  animation-delay: 0s;
}

.hero-shape.shape-2 {
  width: 16px;
  height: 16px;
  top: 60%;
  right: 20%;
  animation-delay: 2s;
}

.hero-shape.shape-3 {
  width: 12px;
  height: 12px;
  bottom: 20%;
  right: 30%;
  animation-delay: 4s;
}

@keyframes heroShapeFloat {
  0%, 100% {
    transform: translateY(0px) scale(1);
    opacity: 0.4;
  }
  50% {
    transform: translateY(-8px) scale(1.2);
    opacity: 0.7;
  }
}

/* 背景装饰效果 */
.route-hero-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
  border-radius: 20px;
}

.bg-gradient-1 {
  position: absolute;
  top: -50%;
  left: -20%;
  width: 80%;
  height: 150%;
  background: radial-gradient(circle, rgba(255, 167, 38, 0.08) 0%, transparent 70%);
  animation: bgGradient1Move 8s ease-in-out infinite;
}

@keyframes bgGradient1Move {
  0%, 100% {
    transform: translateX(0%) translateY(0%) scale(1);
  }
  50% {
    transform: translateX(10%) translateY(-10%) scale(1.1);
  }
}

.bg-gradient-2 {
  position: absolute;
  bottom: -30%;
  right: -15%;
  width: 70%;
  height: 120%;
  background: radial-gradient(circle, rgba(255, 193, 7, 0.06) 0%, transparent 70%);
  animation: bgGradient2Move 10s ease-in-out infinite;
}

@keyframes bgGradient2Move {
  0%, 100% {
    transform: translateX(0%) translateY(0%) scale(1);
  }
  50% {
    transform: translateX(-8%) translateY(5%) scale(1.05);
  }
}

.bg-particles {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
}

.bg-particle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 167, 38, 0.3);
  animation: bgParticleFloat 6s ease-in-out infinite;
}

.bg-particle.bg-p-1 {
  width: 8px;
  height: 8px;
  top: 20%;
  left: 15%;
  animation-delay: 0s;
}

.bg-particle.bg-p-2 {
  width: 6px;
  height: 6px;
  top: 70%;
  right: 25%;
  animation-delay: 2s;
}

.bg-particle.bg-p-3 {
  width: 5px;
  height: 5px;
  bottom: 30%;
  left: 60%;
  animation-delay: 4s;
}

.bg-particle.bg-p-4 {
  width: 7px;
  height: 7px;
  top: 40%;
  right: 10%;
  animation-delay: 1s;
}

.bg-particle.bg-p-5 {
  width: 4px;
  height: 4px;
  bottom: 20%;
  left: 30%;
  animation-delay: 3s;
}

@keyframes bgParticleFloat {
  0%, 100% {
    transform: translateY(0px) scale(1);
    opacity: 0.3;
  }
  50% {
    transform: translateY(-15px) scale(1.2);
    opacity: 0.6;
  }
}

/* 推荐徽章 */
.route-hero-badge {
  background: linear-gradient(135deg, #FF6B35, #FF8C42, #FFA726);
  color: white;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 700;
  display: flex;
  align-items: center;
  gap: 6px;
  box-shadow:
    0 6px 16px rgba(255, 107, 53, 0.4),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  position: relative;
  overflow: hidden;
  animation: heroBadgePulse 3s ease-in-out infinite;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.badge-glow {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  animation: badgeShine 3s ease-in-out infinite;
}

@keyframes heroBadgePulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 6px 16px rgba(255, 107, 53, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 8px 20px rgba(255, 107, 53, 0.6);
  }
}

@keyframes badgeShine {
  0% {
    left: -100%;
  }
  100% {
    left: 100%;
  }
}

.first-row .service-icon-container {
  width: 90px;
  height: 90px;
  flex-shrink: 0;
  border-radius: 20px;
  margin-right: 20px;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.15), rgba(255, 193, 7, 0.1));
  border: 2px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.2);
  position: relative;
  overflow: hidden;
}

.first-row .service-icon {
  font-size: 40px;
  filter: drop-shadow(0 2px 4px rgba(255, 167, 38, 0.3));
  position: relative;
  z-index: 2;
}

.first-row .service-info {
  flex: 1;
  padding: 0;
  background: none;
  text-align: left;
}

/* 查路线专用样式 */
.route-card {
  position: relative;
  transition: all 0.4s cubic-bezier(0.25, 0.46, 0.45, 0.94);
}

.route-card:hover {
  transform: translateY(-4px) scale(1.02);
  box-shadow:
    0 20px 40px rgba(255, 167, 38, 0.3),
    0 10px 20px rgba(255, 193, 7, 0.25),
    inset 0 2px 0 rgba(255, 255, 255, 0.9),
    0 0 0 1px rgba(255, 167, 38, 0.2);
}

.route-card:hover .route-badge {
  animation: badgeBounce 0.6s ease-in-out infinite;
}

.route-card:hover .route-sparkle {
  animation: sparkleFloat 2s ease-in-out infinite;
}

.route-card:hover .icon-glow {
  animation: glowPulse 1.5s ease-in-out infinite;
}

.route-card:active {
  transform: translateY(-2px) scale(0.98);
  transition: all 0.1s ease;
}

.route-icon {
  animation: iconPulse 2s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

.icon-glow {
  position: absolute;
  top: -10px;
  left: -10px;
  right: -10px;
  bottom: -10px;
  background: radial-gradient(circle, rgba(255, 167, 38, 0.3) 0%, transparent 70%);
  border-radius: 30px;
  animation: glowPulse 3s ease-in-out infinite;
}

@keyframes glowPulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(1);
  }
  50% {
    opacity: 0.6;
    transform: scale(1.1);
  }
}

.route-info {
  position: relative;
  z-index: 2;
}

.route-title {
  font-size: 20px !important;
  font-weight: 700 !important;
  color: var(--primary) !important;
  margin-bottom: 8px !important;
  letter-spacing: 1px !important;
  text-shadow: 0 1px 3px rgba(255, 167, 38, 0.4) !important;
  line-height: 1.2 !important;
  -webkit-text-stroke: 0.5px rgba(255, 255, 255, 0.3);
}

.route-desc {
  font-size: 14px !important;
  color: #555 !important;
  line-height: 1.4 !important;
  opacity: 0.9 !important;
  font-weight: 500 !important;
}

.route-badge {
  position: absolute;
  top: -8px;
  right: -8px;
  background: linear-gradient(135deg, #FF6B35, #FF8C42);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  box-shadow: 0 2px 8px rgba(255, 107, 53, 0.3);
  animation: badgeBounce 2s ease-in-out infinite;
}

@keyframes badgeBounce {
  0%, 100% {
    transform: translateY(0) scale(1);
  }
  50% {
    transform: translateY(-2px) scale(1.05);
  }
}

.route-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.route-sparkle {
  position: absolute;
  font-size: 16px;
  animation: sparkleFloat 4s ease-in-out infinite;
}

.sparkle-1 {
  top: 15px;
  right: 20px;
  animation-delay: 0s;
}

.sparkle-2 {
  top: 40px;
  right: 35px;
  animation-delay: 1s;
  font-size: 12px;
}

@keyframes sparkleFloat {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.6;
  }
  50% {
    transform: translateY(-8px) rotate(180deg);
    opacity: 1;
  }
}

.first-row .service-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  animation: cardShimmer 4s ease-in-out infinite;
  z-index: 1;
}

.first-row .service-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.05), rgba(255, 193, 7, 0.03));
  border-radius: 24px;
  z-index: 0;
}

.first-row .service-info {
  position: relative;
  z-index: 2;
}

@keyframes cardShimmer {
  0% {
    left: -100%;
  }
  100% {
    left: 100%;
  }
}

/* 懒得查标题 */
.lazy-title {
  font-size: 18px;
  color: var(--primary);
  font-weight: 600;
  padding: 0 24px;
  margin-top: 32px;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  letter-spacing: 1px;
  animation: lazyTitleFadeIn 1s ease-out 1s both;
  text-shadow: 0 1px 3px rgba(255, 167, 38, 0.3);
}

.lazy-title::before {
  content: "✨";
  display: inline-block;
  margin-right: 10px;
  animation: sparkle 2s ease-in-out infinite;
}

@keyframes lazyTitleFadeIn {
  0% {
    opacity: 0;
    transform: translateX(-20px);
  }
  100% {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes sparkle {
  0%, 100% {
    transform: scale(1) rotate(0deg);
    opacity: 1;
  }
  50% {
    transform: scale(1.2) rotate(180deg);
    opacity: 0.8;
  }
}

/* 卡片样式（与ServiceRequest保持一致） */
.service-card {
  display: flex;
  flex-direction: column;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(255, 248, 225, 0.9));
  border-radius: 20px;
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.08),
    0 4px 12px rgba(255, 167, 38, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  overflow: hidden;
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1),
              box-shadow 0.4s cubic-bezier(0.16, 1, 0.3, 1),
              border-color 0.4s cubic-bezier(0.16, 1, 0.3, 1);
  position: relative;
  height: 160px;
  cursor: pointer;
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(8px);
  will-change: transform, box-shadow, border-color;
  backface-visibility: hidden;
}

.service-card:hover {
  transform: translate3d(0, -10px, 0) scale3d(1.02, 1.02, 1);
  box-shadow:
    0 20px 48px rgba(255, 167, 38, 0.25),
    0 10px 24px rgba(255, 193, 7, 0.2),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  border-color: rgba(255, 167, 38, 0.3);
}

.service-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: linear-gradient(90deg, var(--primary), #FFE082, var(--primary));
  opacity: 0;
  transition: opacity 0.3s ease;
}

.service-card:hover::before {
  opacity: 1;
}

.service-img {
  width: 100%;
  height: 80px;
  object-fit: cover;
  transition: transform 0.4s ease;
}

.service-card:hover .service-img {
  transform: scale(1.05);
}

.service-info {
  padding: 14px;
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding-bottom: 20px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.1), rgba(255, 248, 225, 0.1));
}

.service-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--primary);
  margin-bottom: 6px;
  letter-spacing: 0.5px;
  transition: color 0.3s ease;
}

.service-card:hover .service-title {
  color: #E65100;
}

.service-desc {
  font-size: 12px;
  color: #666;
  line-height: 1.5;
  opacity: 0.9;
  transition: opacity 0.3s ease;
}

.service-card:hover .service-desc {
  opacity: 1;
}

/* 页面滚动优化 */
.activity-list {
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

/* 响应式优化 */
@media (max-width: 420px) {
  .activity-page.activity-mobile-container {
    width: 95%;
    margin: 0 auto;
  }

.service-cards-grid {
    grid-template-columns: 1fr;
    gap: 16px;
    padding: 0 16px;
  }

  .activity-art-title {
    font-size: 28px;
  }
}

/* 微交互增强 */
.service-card:active {
  transform: translateY(-6px) scale(0.98);
  transition: all 0.1s ease;
}

/* 背景装饰元素 */
.background-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  overflow: hidden;
  z-index: 0;
}

.floating-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.1), rgba(255, 193, 7, 0.05));
  backdrop-filter: blur(20px);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 120px;
  height: 120px;
  top: 10%;
  left: -5%;
  animation-delay: 0s;
}

.circle-2 {
  width: 80px;
  height: 80px;
  top: 60%;
  right: -3%;
  animation-delay: 2s;
}

.circle-3 {
  width: 100px;
  height: 100px;
  bottom: 20%;
  left: 10%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.3;
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
    opacity: 0.6;
  }
}

/* 加载状态动画 */
@keyframes pulse {
  0%, 100% {
    opacity: 1;
  }
  50% {
    opacity: 0.7;
  }
}

.service-card:nth-child(odd) {
  animation-delay: 0.1s;
}

.service-card:nth-child(even) {
  animation-delay: 0.2s;
}

/* 页面整体优化 */
.activity-page.activity-mobile-container {
  position: relative;
  z-index: 1;
}

/* 增强的视觉层次 */
.activity-list {
  position: relative;
  z-index: 2;
}

/* 无方框查路线板块响应式设计 - 超紧凑版 */
@media (max-width: 768px) {
  .route-hero-container {
    padding: 16px 16px;
  }

  .route-hero-header {
    flex-direction: column;
    gap: 10px;
    text-align: center;
  }

  .route-hero-icon-area {
    align-self: center;
  }

  .hero-icon-container {
    width: 50px;
    height: 50px;
  }

  .hero-main-icon {
    font-size: 22px;
  }

  .hero-main-title {
    font-size: 18px;
    justify-content: center;
  }

  .hero-title-accent {
    font-size: 11px;
  }

  .hero-subtitle {
    font-size: 11px;
  }

  .route-hero-body {
    gap: 10px;
  }

  .hero-features-grid {
    grid-template-columns: 1fr;
    gap: 6px;
  }

  .hero-actions {
    flex-direction: column;
    gap: 10px;
    align-items: center;
  }

  .route-hero-decorations {
    display: none;
  }

  .bg-gradient-1,
  .bg-gradient-2,
  .bg-particles {
    opacity: 0.5;
  }
}

@media (max-width: 480px) {
  .route-hero-container {
    padding: 14px 14px;
  }

  .route-hero-header {
    gap: 8px;
  }

  .hero-icon-container {
    width: 45px;
    height: 45px;
  }

  .hero-main-icon {
    font-size: 20px;
  }

  .hero-main-title {
    font-size: 16px;
    flex-direction: column;
    gap: 3px;
  }

  .hero-title-accent {
    font-size: 10px;
  }

  .hero-subtitle {
    font-size: 10px;
    text-align: center;
  }

  .route-hero-body {
    gap: 8px;
  }

  .hero-features-grid {
    gap: 5px;
  }

  .feature-item {
    padding: 6px 8px;
    gap: 6px;
  }

  .feature-icon-wrapper {
    width: 18px;
    height: 18px;
  }

  .feature-icon {
    font-size: 10px;
  }

  .feature-text {
    font-size: 10px;
  }

  .hero-cta-button {
    padding: 7px 12px;
    font-size: 11px;
  }

  .hero-meta {
    font-size: 10px;
  }
}

@media (max-width: 360px) {
  .route-hero-container {
    padding: 12px 12px;
  }

  .route-hero-header {
    gap: 6px;
  }

  .hero-icon-container {
    width: 42px;
    height: 42px;
  }

  .hero-main-icon {
    font-size: 18px;
  }

  .hero-main-title {
    font-size: 14px;
  }

  .hero-title-accent {
    font-size: 9px;
  }

  .hero-subtitle {
    font-size: 9px;
  }

  .route-hero-body {
    gap: 6px;
  }

  .hero-features-grid {
    gap: 4px;
  }

  .feature-item {
    padding: 5px 7px;
  }

  .feature-icon-wrapper {
    width: 16px;
    height: 16px;
  }

  .feature-icon {
    font-size: 9px;
  }

  .feature-text {
    font-size: 9px;
  }

  .hero-cta-button {
    padding: 6px 10px;
    font-size: 10px;
  }

  .hero-meta {
    font-size: 9px;
  }
}

/* ============ 全局性能优化 ============ */

/* 优化盒模型 */
* {
  box-sizing: border-box;
}

/* GPU加速优化 */
.gpu-accelerated {
  transform: translate3d(0, 0, 0);
  backface-visibility: hidden;
  perspective: 1000px;
}

/* 流畅滚动优化 */
@media (prefers-reduced-motion: no-preference) {
  html {
    scroll-behavior: smooth;
  }

  /* 优化触摸滚动性能 */
  * {
    -webkit-overflow-scrolling: touch;
  }
}

/* 减少重绘的优化 */
.no-select {
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  user-select: none;
}

/* 图片渲染优化 */
img {
  max-width: 100%;
  height: auto;
  image-rendering: -webkit-optimize-contrast;
  image-rendering: optimize-contrast;
}

/* 优化文字渲染 */
.activity-page {
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-rendering: optimizeLegibility;
}

/* 减少闪烁 */
* {
  -webkit-tap-highlight-color: transparent;
}

/* 优化输入性能 */
input, textarea, select {
  -webkit-appearance: none;
  appearance: none;
  border-radius: 0;
}
</style>


