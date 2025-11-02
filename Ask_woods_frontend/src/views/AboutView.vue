<template>
  <div class="about-container">
    <!-- 返回按钮 -->
    <button class="back-btn" @click="$router.back()" title="返回">
      <i class="mdi mdi-arrow-left"></i>
    </button>
    
    <!-- 头部信息 -->
    <div class="about-header">
      <div class="avatar-wrapper">
        <img class="avatar-large" src="@/assets/logo.jpg" alt="logo" />
        <div class="avatar-glow"></div>
      </div>
      <div class="about-main-info">
        <div class="about-title">社区生活服务平台</div>
        <div class="about-version">版本号：v1.0.0</div>
        <div class="about-subtitle">智慧社区 · 美好生活</div>
      </div>
    </div>
    
    <!-- 内容区域 -->
    <div class="about-content">
      <div class="about-section-card">
        <div class="section-icon">
          <i class="mdi mdi-information-outline"></i>
        </div>
        <div class="about-section-title">平台简介</div>
        <div class="about-section-content">
          本平台致力于为社区居民提供便捷的活动、报修、缴费、反馈等一站式服务，打造智慧、和谐的社区生活环境。
        </div>
      </div>
      
      <div class="about-section-card">
        <div class="section-icon">
          <i class="mdi mdi-account-group"></i>
        </div>
        <div class="about-section-title">开发团队</div>
        <div class="about-section-content">
          
        </div>
      </div>
      
      <div class="about-section-card">
        <div class="section-icon">
          <i class="mdi mdi-email-outline"></i>
        </div>
        <div class="about-section-title">联系方式</div>
        <div class="about-section-content">
          <div class="contact-item">
            <i class="mdi mdi-email"></i>
            <span>support@email.com</span>
          </div>
          <div class="contact-item">
            <i class="mdi mdi-wechat"></i>
            <span>askwoods_support</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.about-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  display: flex;
  flex-direction: column;
  border-radius: 32px;
  border: 1px solid rgba(255, 193, 7, 0.2);
  position: relative;
  overflow-y: auto;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  align-items: center;
  padding-bottom: 32px;
  font-family: 'STXinwei', '华文新魏', SimSun, '宋体', sans-serif;
  backdrop-filter: blur(15px);
  /* hidden scrollbar */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE 10+ */
  scroll-behavior: smooth;
}
.about-container::-webkit-scrollbar { /* Chrome/Safari */
  display: none;
}

.back-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(8px);
  box-shadow: 0 4px 16px rgba(255, 193, 7, 0.15);
  z-index: 100;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.98);
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.25);
}

.back-btn i {
  font-size: 20px;
  color: #FFC107;
}

.about-header {
  width: 100%;
  background: linear-gradient(180deg, rgba(255, 248, 225, 0.98) 0%, rgba(255, 243, 224, 0.95) 100%);
  display: flex;
  flex-direction: row;
  align-items: center;
  padding: 32px 24px 24px 24px;
  box-sizing: border-box;
  border-bottom: 1px solid rgba(255, 193, 7, 0.2);
  box-shadow: 0 2px 20px rgba(255, 193, 7, 0.08);
  backdrop-filter: blur(12px);
  position: relative;
  flex-shrink: 0;
  margin-top: 20px;
}

.avatar-wrapper {
  position: relative;
  margin-right: 20px;
}

.avatar-large {
  width: 80px;
  height: 80px;
  border-radius: 18px;
  background: #fff;
  box-shadow: 0 12px 32px rgba(25, 118, 210, 0.2), 0 6px 20px rgba(0, 0, 0, 0.1), inset 0 1px 0 rgba(255, 255, 255, 0.8);
  object-fit: cover;
  border: 3px solid rgba(255, 255, 255, 0.9);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 2;
}

.avatar-glow {
  position: absolute;
  top: -8px;
  left: -8px;
  right: -8px;
  bottom: -8px;
  background: linear-gradient(45deg, #FFC107, #FF9800, #FFC107);
  border-radius: 20px;
  opacity: 0.3;
  filter: blur(12px);
  animation: glowPulse 3s ease-in-out infinite;
}

.avatar-wrapper:hover .avatar-large {
  transform: scale(1.05);
  box-shadow: 0 16px 40px rgba(25, 118, 210, 0.3), 0 8px 24px rgba(0, 0, 0, 0.15);
}

.about-main-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
  flex: 1;
}

.about-title {
  font-size: 22px;
  font-weight: 700;
  color: #2E2E2E;
  margin-bottom: 6px;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  letter-spacing: 0.5px;
}

.about-version {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
  font-weight: 500;
}

.about-subtitle {
  font-size: 13px;
  color: #FFC107;
  font-weight: 600;
  text-shadow: 0 1px 2px rgba(255, 193, 7, 0.3);
}

.about-content {
  flex: 1;
  width: 100%;
  padding: 20px 24px 24px 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow-y: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.about-content::-webkit-scrollbar {
  display: none;
}

.about-section-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.85) 100%);
  border-radius: 18px;
  box-shadow: 0 8px 24px rgba(255, 193, 7, 0.12), 0 4px 16px rgba(0, 0, 0, 0.05), inset 0 1px 0 rgba(255, 255, 255, 0.6);
  padding: 20px;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(8px);
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.about-section-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 193, 7, 0.1), transparent);
  transition: left 0.5s ease;
}

.about-section-card:hover::before {
  left: 100%;
}

.about-section-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px rgba(255, 193, 7, 0.2), 0 8px 24px rgba(0, 0, 0, 0.08);
  border-color: rgba(255, 193, 7, 0.3);
}

.section-icon {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #E8F5E8 0%, #C8E6C9 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 14px;
  box-shadow: 0 4px 16px rgba(46, 125, 50, 0.12), inset 0 1px 0 rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
}

.about-section-card:hover .section-icon {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  transform: scale(1.05);
}

.section-icon i {
  font-size: 22px;
  color: #2E7D32;
}

.about-section-title {
  font-size: 17px;
  color: #1976D2;
  font-weight: 700;
  margin-bottom: 10px;
  text-shadow: 0 1px 2px rgba(25, 118, 210, 0.1);
}

.about-section-content {
  font-size: 15px;
  color: #444;
  line-height: 1.6;
  font-weight: 500;
}

.team-member {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid rgba(255, 193, 7, 0.1);
}

.team-member:last-child {
  border-bottom: none;
}

.member-name {
  font-weight: 600;
  color: #2E2E2E;
}

.member-role {
  color: #666;
  font-size: 14px;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 0;
}

.contact-item i {
  font-size: 20px;
  color: #64B5F6;
  width: 24px;
}

.contact-item span {
  color: #2E2E2E;
  font-weight: 500;
}

@keyframes glowPulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(1);
  }
  50% {
    opacity: 0.5;
    transform: scale(1.05);
  }
}
</style>
