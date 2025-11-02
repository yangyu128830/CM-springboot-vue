<template>
  <div class="elegant-profile-container" ref="bgContainer">
    <!-- 页面内提示组件 -->
    <div v-if="showToast" class="toast-notification" :class="toastType">
      <div class="toast-icon">{{ toastIcon }}</div>
      <div class="toast-content">{{ toastMessage }}</div>
      <button class="toast-close" @click="hideToast">×</button>
    </div>

    <!-- 优雅的头部区域 -->
    <div class="profile-header-elegant">
      <div class="header-decoration">
        <div class="decoration-circle circle-1"></div>
        <div class="decoration-circle circle-2"></div>
        <div class="decoration-circle circle-3"></div>
      </div>

      <button class="unified-back-button" @click="handleExit">
        <div class="unified-back-icon">←</div>
      </button>
    
      <div class="profile-avatar-section">
        <div class="avatar-glow">
          <div class="avatar-container-premium">
            <img class="avatar-image" :src="avatarUrl" alt="头像" @error="handleAvatarError" />
            <div class="avatar-edit-overlay" @click="triggerAvatarUpload">
              <div class="edit-icon-premium">✨</div>
        </div>
      </div>
      </div>
        <input type="file" ref="avatarInput" @change="handleAvatarChange" accept="image/*" style="display: none" />
    </div>
    
      <div class="user-info-premium">
        <h1 class="user-name-premium">{{ nickname }}</h1>
        <p class="user-handle">@{{ username }}</p>
        <div class="user-stats">
          <div class="stat-item">
            <span class="stat-number">{{ loginTime }}</span>
            <span class="stat-label">最后登录</span>
      </div>
          <div class="stat-item">
            <span class="stat-number">{{ onlineDuration }}</span>
            <span class="stat-label">在线时长</span>
      </div>
        </div>
      </div>
    </div>
    
    <!-- 简洁的功能网格 -->
    <div class="features-grid-premium">
      <div class="feature-card-premium" @click="goToEditUserInfo">
        <div class="feature-icon-wrapper">
          <div class="feature-icon">👤</div>
        </div>
        <div class="feature-content">
          <h3 class="feature-title">个人资料</h3>
          <p class="feature-desc">完善个人信息</p>
        </div>
        <div class="feature-arrow">→</div>
    </div>
    
      <div class="feature-card-premium" @click="goToChangePassword">
        <div class="feature-icon-wrapper">
          <div class="feature-icon">🔒</div>
        </div>
        <div class="feature-content">
          <h3 class="feature-title">账户安全</h3>
          <p class="feature-desc">修改密码保护</p>
        </div>
        <div class="feature-arrow">→</div>
      </div>
      
      <div class="feature-card-premium" @click="showHelp">
        <div class="feature-icon-wrapper">
          <div class="feature-icon">💡</div>
          </div>
        <div class="feature-content">
          <h3 class="feature-title">帮助中心</h3>
          <p class="feature-desc">使用指南与支持</p>
          </div>
        <div class="feature-arrow">→</div>
          </div>

      <div class="feature-card-premium" @click="showFeedback">
        <div class="feature-icon-wrapper">
          <div class="feature-icon">💭</div>
        </div>
        <div class="feature-content">
          <h3 class="feature-title">意见反馈</h3>
          <p class="feature-desc">分享您的建议</p>
        </div>
        <div class="feature-arrow">→</div>
        </div>
      </div>
      
    <!-- 简约的底部区域 -->
    <div class="profile-footer">
      <div class="quick-actions-row">
        <button class="quick-action-btn" @click="exportUserData">
          <span class="action-icon">📊</span>
          <span class="action-text">导出数据</span>
        </button>
        <button class="quick-action-btn" @click="goToAbout">
          <span class="action-icon">ℹ️</span>
          <span class="action-text">关于</span>
        </button>
      </div>

      <button class="logout-btn-premium" @click="showLogoutDialog = true">
        <div class="logout-content">
          <span class="logout-icon">🚪</span>
          <span class="logout-text">退出登录</span>
        </div>
      </button>
    </div>
    <!-- 自定义弹窗，仅在393x852容器内居中显示 -->
    <div v-if="showLogoutDialog" class="custom-dialog-mask">
      <div class="custom-dialog-box">
        <div class="custom-dialog-title">提示</div>
        <div class="custom-dialog-content">确定要退出登录吗？</div>
        <div class="custom-dialog-actions">
          <button class="dialog-btn confirm" @click="logout">确定</button>
          <button class="dialog-btn cancel" @click="showLogoutDialog = false">取消</button>
        </div>
      </div>
    </div>
    
    <!-- 重置设置确认弹窗 -->
    <div v-if="showResetDialog" class="custom-dialog-mask">
      <div class="custom-dialog-box">
        <div class="custom-dialog-title">确认重置</div>
        <div class="custom-dialog-content">确定要重置所有个性化设置吗？</div>
        <div class="custom-dialog-actions">
          <button class="dialog-btn confirm" @click="confirmResetAllSettings">确定</button>
          <button class="dialog-btn cancel" @click="showResetDialog = false">取消</button>
        </div>
      </div>
    </div>

    <!-- 帮助中心弹窗 -->
    <div v-if="showHelpDialog" class="custom-dialog-mask">
      <div class="custom-dialog-box help-dialog">
        <div class="custom-dialog-title">帮助中心</div>
        <div class="custom-dialog-content help-content">
          <div class="help-section">
            <h4>1. 个人信息管理</h4>
            <ul>
              <li>点击头像可更换头像</li>
              <li>修改用户信息：更新个人资料</li>
              <li>修改密码：更改登录密码</li>
            </ul>
          </div>
          <div class="help-section">
            <h4>2. 个性化设置</h4>
            <ul>
              <li>背景风格：选择不同的动态背景效果</li>
              <li>快捷功能：数据导出、使用帮助、意见反馈</li>
            </ul>
          </div>
          <div class="help-section">
            <h4>3. 系统信息</h4>
            <ul>
              <li>查看登录时间和在线状态</li>
              <li>监控账户活跃情况</li>
            </ul>
          </div>
          <p class="help-footer">如有问题，请联系客服。</p>
        </div>
        <div class="custom-dialog-actions">
          <button class="dialog-btn confirm" @click="showHelpDialog = false">知道了</button>
        </div>
      </div>
    </div>

    <!-- 意见反馈弹窗 -->
    <div v-if="showFeedbackDialog" class="custom-dialog-mask">
      <div class="custom-dialog-box feedback-dialog">
        <div class="custom-dialog-title">意见反馈</div>
        <div class="custom-dialog-content feedback-content">
          <p class="feedback-welcome">感谢您使用我们的平台！</p>
          <p>如果您有任何建议或遇到问题，请通过以下方式联系我们：</p>
          <div class="contact-info">
            <div class="contact-item">
              <span class="contact-icon">📧</span>
              <span class="contact-text">邮箱：feedback@community.com</span>
            </div>
            <div class="contact-item">
              <span class="contact-icon">📱</span>
              <span class="contact-text">微信：community_feedback</span>
            </div>
            <div class="contact-item">
              <span class="contact-icon">☎️</span>
              <span class="contact-text">电话：400-123-4567</span>
            </div>
          </div>
          <p class="feedback-footer">我们会认真对待每一条反馈，持续改进产品体验。</p>
        </div>
        <div class="custom-dialog-actions">
          <button class="dialog-btn confirm" @click="showFeedbackDialog = false">知道了</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import { ApiResponse } from '@/utils/api.js'

export default {
  name: 'Utils',
  data() {
    return {
      avatarUrl: '/favicon.ico',
      username: '张三',
      nickname: '小飞',
      userId: '1234567890',
      phone: '138****8888',
      email: 'zhangsan@email.com',
      gender: '2',
      showLogoutDialog: false,
      showResetDialog: false,
      showHelpDialog: false,
      showFeedbackDialog: false,
      // 新增数据
      loginTime: '2025-01-20 10:30',
      onlineDuration: '2小时15分',
      lastActive: '刚刚',
      // 页面内提示
      showToast: false,
      toastMessage: '',
      toastType: 'success',
      toastIcon: '✓',
      // 组件状态标志
      isComponentMounted: false
    }
  },
  computed: {
    displayGender() {
      // 将性别代码转换为显示文本
      const genderMap = {
        '0': '男',
        '1': '女', 
        '2': '保密'
      };
      return genderMap[this.gender] || '保密';
    }
  },
  mounted() {
    this.isComponentMounted = true;
    this.loadUserData();
  },

  beforeUnmount() {
    // 组件销毁时的清理工作
    this.isComponentMounted = false;
  },
  watch: {
    // 监听路由变化
    '$route'(to, from) {
      if (from.name === 'editUserInfo') {
        this.loadUserData();
      }
    }
  },
  methods: {
    loadUserData() {
      // 从localStorage读取用户数据
      const storedAvatar = localStorage.getItem('userAvatar');
      const storedPhone = localStorage.getItem('userPhone');
      const storedEmail = localStorage.getItem('userEmail');
      const storedGender = localStorage.getItem('userGender');
      const storedUsername = localStorage.getItem('userUsername');
      const storedNickname = localStorage.getItem('userNickname');
      const storedUserId = localStorage.getItem('userId');
      
      if (storedAvatar) {
        this.avatarUrl = storedAvatar;
      }
      if (storedPhone) {
        this.phone = storedPhone;
      }
      if (storedEmail) {
        this.email = storedEmail;
      } else {
        this.email = '未知';
      }
      if (storedGender) {
        this.gender = storedGender;
      } else {
        this.gender = '2'; // 默认保密
      }
      if (storedUsername) {
        this.username = storedUsername;
      }
      if (storedNickname) {
        this.nickname = storedNickname;
      }
      if (storedUserId) {
        this.userId = storedUserId;
      }
    },
    confirmLogout() {
      if (confirm('确定要退出登录吗？')) {
        this.logout();
      }
    },
    logout() {
      this.showLogoutDialog = false;
      localStorage.clear();
      this.$router.push('/login1');
    },
    goToChangePassword() {
      this.$router.push('/changePassword');
    },
    handleExit() {
      this.$router.push('/chatbox');
    },
    goToEditUserInfo() {
      this.$router.push('/editUserInfo');
    },
    goToAbout() {
      this.$router.push('/about');
    },
    
    triggerAvatarUpload() {
      this.$refs.avatarInput.click();
    },
    async handleAvatarChange(event) {
      const file = event.target.files[0];
      if (!file) return;

      // 检查文件类型
      if (!file.type.startsWith('image/')) {
        this.showToastMessage('请选择图片文件', 'warning');
        return;
      }

      // 检查文件大小 (最大2MB)
      if (file.size > 2 * 1024 * 1024) {
        this.showToastMessage('图片大小不能超过2MB', 'warning');
        return;
      }

      // 显示上传中提示
      this.showToastMessage('正在上传头像...', 'info');

      try {
        // 创建FormData对象
        const formData = new FormData();
        formData.append('avatar', file);

        // 发送到服务器
        const response = await axios.post('/upload/avatar', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });

        if (ApiResponse.isSuccess(response)) {
          // 上传成功
          const avatarUrl = ApiResponse.getData(response);
          this.avatarUrl = avatarUrl;

          // 保存到localStorage
          localStorage.setItem('userAvatar', avatarUrl);

          // 显示成功提示
          this.showToastMessage('头像更新成功！', 'success');

          // 刷新用户信息（如果需要的话）
          this.loadUserData();
        } else {
          // 服务器返回错误
          const errorMessage = ApiResponse.getMessage(response) || '上传失败';
          this.showToastMessage(errorMessage, 'error');
        }
      } catch (error) {
        console.error('头像上传失败:', error);
        const errorMessage = ApiResponse.handleError(error, '头像上传失败，请重试');
        this.showToastMessage(errorMessage, 'error');
      }

      // 清空文件输入框（检查组件是否还挂载且DOM元素是否存在）
      if (this.isComponentMounted && event.target && event.target.value !== undefined) {
        event.target.value = '';
      }
    },
    handleAvatarError(event) {
      console.log('头像加载失败，使用默认图片');
      // 检查DOM元素是否还存在
      if (event.target && event.target.src !== undefined) {
        event.target.src = '/favicon.ico'; // 设置一个默认的错误图片
      }
    },
    
    // 新增方法
    exportUserData() {
      const userData = {
        用户名: this.username,
        昵称: this.nickname,
        性别: this.displayGender,
        手机号: this.phone,
        邮箱: this.email,
        导出时间: new Date().toLocaleString()
      };
      
      const dataStr = JSON.stringify(userData, null, 2);
      const dataBlob = new Blob([dataStr], { type: 'application/json' });
      const url = URL.createObjectURL(dataBlob);
      
      const link = document.createElement('a');
      link.href = url;
      link.download = `用户数据_${this.username}_${new Date().toISOString().split('T')[0]}.json`;
      link.click();
      
      URL.revokeObjectURL(url);
      this.showToastMessage('用户数据导出成功！', 'success');
    },
    
    showHelp() {
      this.showHelpDialog = true;
    },

    showFeedback() {
      this.showFeedbackDialog = true;
    },
    
    resetAllSettings() {
      this.showResetDialog = true;
    },
    
    confirmResetAllSettings() {
      try {
        // 关闭弹窗
        this.showResetDialog = false;

        // 显示成功提示
        this.showToastMessage('已重置所有个性化设置', 'success');
      } catch (error) {
        console.error('重置设置失败:', error);
        this.showToastMessage('重置设置失败，请重试', 'error');
      }
    },

    // 显示toast提示的方法
    showToastMessage(message, type = 'success') {
      // 检查组件是否还挂载
      if (!this.isComponentMounted) {
        console.warn('组件已卸载，跳过toast消息:', message);
        return;
      }

      this.toastMessage = message;
      this.toastType = type;

      switch (type) {
        case 'success':
          this.toastIcon = '✓';
          break;
        case 'error':
          this.toastIcon = '✕';
          break;
        case 'warning':
          this.toastIcon = '⚠';
          break;
        default:
          this.toastIcon = 'ℹ';
      }

      this.showToast = true;

      // 3秒后自动隐藏
      setTimeout(() => {
        // 再次检查组件状态
        if (this.isComponentMounted) {
          this.hideToast();
        }
      }, 3000);
    },

    // 隐藏toast
    hideToast() {
      this.showToast = false;
    }
  }
}
</script>

<style scoped>
.elegant-profile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  display: flex;
  flex-direction: column;
  border-radius: 32px;
  position: relative;
  overflow-y: auto;
  box-shadow:
    0 25px 80px rgba(255, 167, 38, 0.12),
    0 12px 40px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.3);
  border: 1px solid rgba(255, 193, 7, 0.15);
  scrollbar-width: none;
  -ms-overflow-style: none;
  scroll-behavior: smooth;
  backdrop-filter: blur(15px);
}

.elegant-profile-container::-webkit-scrollbar {
  display: none;
}

/* 统一的返回按钮样式 */
.unified-back-button {
  position: absolute;
  top: 20px;
  left: 20px;
  width: 48px;
  height: 48px;
  background: rgba(255, 248, 225, 0.9);
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(255, 193, 7, 0.15);
  z-index: 100;
}

.unified-back-button:hover {
  background: rgba(255, 248, 225, 1);
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 12px 40px rgba(255, 193, 7, 0.25);
}

.unified-back-icon {
  font-size: 24px;
  color: #FFC107;
  font-weight: 300;
}

/* 优雅的头部区域 */
.profile-header-elegant {
  position: relative;
  padding: 40px 30px 60px;
  text-align: center;
  overflow: hidden;
}

.header-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 193, 7, 0.08);
  backdrop-filter: blur(20px);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 120px;
  height: 120px;
  top: 20px;
  left: 20px;
  animation-delay: 0s;
}

.circle-2 {
  width: 80px;
  height: 80px;
  top: 60px;
  right: 40px;
  animation-delay: 2s;
}

.circle-3 {
  width: 60px;
  height: 60px;
  bottom: 40px;
  left: 60px;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% { transform: translateY(0px) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(180deg); }
}

.back-button-elegant {
  position: absolute;
  top: 20px;
  left: 20px;
  width: 48px;
  height: 48px;
  background: rgba(255, 248, 225, 0.9);
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(255, 193, 7, 0.15);
}

.back-button-elegant:hover {
  background: rgba(255, 248, 225, 1);
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 12px 40px rgba(255, 193, 7, 0.25);
}

.back-icon {
  font-size: 24px;
  color: #FFC107;
  font-weight: 300;
}

/* 头像区域 */
.profile-avatar-section {
  margin-bottom: 24px;
}

.avatar-glow {
  display: inline-block;
  position: relative;
}

.avatar-glow::before {
  content: '';
  position: absolute;
  top: -8px;
  left: -8px;
  right: -8px;
  bottom: -8px;
  background: linear-gradient(45deg, #FFC107, #FF9800, #FFB74D, #FFD54F);
  border-radius: 50%;
  opacity: 0.3;
  filter: blur(12px);
  animation: glow 4s ease-in-out infinite alternate;
}

@keyframes glow {
  0% { transform: scale(1); opacity: 0.3; }
  100% { transform: scale(1.1); opacity: 0.6; }
}

.avatar-container-premium {
  position: relative;
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid rgba(255, 255, 255, 0.2);
  box-shadow:
    0 20px 40px rgba(0, 0, 0, 0.2),
    0 10px 20px rgba(0, 0, 0, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
}

.avatar-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.avatar-edit-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.avatar-container-premium:hover .avatar-edit-overlay {
  opacity: 1;
}

.avatar-container-premium:hover .avatar-image {
  transform: scale(1.05);
}

.edit-icon-premium {
  font-size: 24px;
  color: white;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.3));
}

/* 用户信息 */
.user-info-premium {
  color: #2E2E2E;
}

.user-name-premium {
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 8px 0;
  background: linear-gradient(135deg, #FF6F00 0%, #FFC107 50%, #FFB74D 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: 0 2px 4px rgba(255, 193, 7, 0.2);
}

.user-handle {
  font-size: 16px;
  color: #666;
  margin: 0 0 20px 0;
  font-weight: 400;
}

.user-stats {
  display: flex;
  justify-content: center;
  gap: 32px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #FF9800;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  color: #666;
  font-weight: 400;
}

/* 功能网格 */
.features-grid-premium {
  padding: 0 24px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 16px;
  margin-bottom: 40px;
}

.feature-card-premium {
  display: flex;
  align-items: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 193, 7, 0.15);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(255, 193, 7, 0.12);
  position: relative;
  overflow: hidden;
}

.feature-card-premium::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 193, 7, 0.1), transparent);
  transition: left 0.5s;
}

.feature-card-premium:hover::before {
  left: 100%;
}

.feature-card-premium:hover {
  background: rgba(255, 255, 255, 1);
  border-color: rgba(255, 193, 7, 0.25);
  transform: translateY(-4px) scale(1.02);
  box-shadow: 0 20px 40px rgba(255, 193, 7, 0.2);
}

.feature-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(255, 193, 7, 0.1) 0%, rgba(255, 193, 7, 0.05) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  transition: all 0.3s ease;
}

.feature-card-premium:hover .feature-icon-wrapper {
  transform: scale(1.1) rotate(5deg);
  background: linear-gradient(135deg, rgba(255, 193, 7, 0.2) 0%, rgba(255, 193, 7, 0.1) 100%);
}

.feature-icon {
  font-size: 24px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
}

.feature-content {
  flex: 1;
  color: #2E2E2E;
}

.feature-title {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 4px 0;
  color: #2E2E2E;
}

.feature-desc {
  font-size: 14px;
  margin: 0;
  color: #666;
  font-weight: 400;
}

.feature-arrow {
  font-size: 20px;
  color: #FF9800;
  transition: all 0.3s ease;
}

.feature-card-premium:hover .feature-arrow {
  transform: translateX(4px);
  color: #FF6F00;
}

/* 底部区域 */
.profile-footer {
  padding: 20px 24px 40px;
}

.quick-actions-row {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
}

.quick-action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 193, 7, 0.15);
  border-radius: 16px;
  color: #666;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.quick-action-btn:hover {
  background: rgba(255, 255, 255, 1);
  border-color: rgba(255, 193, 7, 0.25);
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(255, 193, 7, 0.15);
}

.action-icon {
  font-size: 16px;
  color: #FF9800;
}

.action-text {
  font-weight: 600;
}

.logout-btn-premium {
  width: 100%;
  padding: 18px;
  background: linear-gradient(135deg, rgba(255, 87, 34, 0.8) 0%, rgba(255, 87, 34, 0.6) 100%);
  border: 1px solid rgba(255, 87, 34, 0.3);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(20px);
  box-shadow: 0 8px 32px rgba(255, 87, 34, 0.2);
}

.logout-btn-premium:hover {
  background: linear-gradient(135deg, rgba(255, 87, 34, 0.9) 0%, rgba(255, 87, 34, 0.7) 100%);
  border-color: rgba(255, 87, 34, 0.5);
  transform: translateY(-2px);
  box-shadow: 0 16px 40px rgba(255, 87, 34, 0.3);
}

.logout-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: white;
}

.logout-icon {
  font-size: 20px;
}

.logout-text {
  font-size: 16px;
  font-weight: 600;
}

/* 优雅的弹窗 */
.custom-dialog-mask {
  position: fixed;
  left: 0;
  top: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  backdrop-filter: blur(20px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: modalFadeIn 0.4s cubic-bezier(0.34, 1.56, 0.64, 1);
}

.custom-dialog-box {
  width: 340px;
  background:
    linear-gradient(135deg,
      rgba(255, 248, 225, 0.98) 0%,
      rgba(255, 248, 225, 0.95) 50%,
      rgba(255, 248, 225, 0.98) 100%);
  border-radius: 28px;
  box-shadow:
    0 32px 64px rgba(255, 167, 38, 0.15),
    0 16px 32px rgba(255, 193, 7, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.5);
  padding: 36px 32px 28px 32px;
  display: flex;
  flex-direction: column;
  align-items: center;
  border: 1px solid rgba(255, 193, 7, 0.2);
  backdrop-filter: blur(30px);
  animation: modalSlideIn 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  position: relative;
  overflow: hidden;
}

.custom-dialog-box::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: linear-gradient(45deg,
    transparent 30%,
    rgba(255, 193, 7, 0.08) 50%,
    transparent 70%);
  animation: shimmer 3s ease-in-out infinite;
  pointer-events: none;
}

.custom-dialog-title {
  font-size: 22px;
  font-weight: 700;
  background: linear-gradient(135deg, #FF6F00 0%, #FFC107 50%, #FFB74D 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 16px;
  text-align: center;
  position: relative;
  z-index: 1;
}

.custom-dialog-content {
  font-size: 16px;
  color: #666;
  margin-bottom: 32px;
  text-align: center;
  line-height: 1.6;
  position: relative;
  z-index: 1;
}

.custom-dialog-actions {
  display: flex;
  gap: 16px;
  width: 100%;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.dialog-btn {
  flex: 1;
  padding: 14px 0;
  border: none;
  border-radius: 16px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1);
  position: relative;
  overflow: hidden;
}

.dialog-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  transition: left 0.5s;
}

.dialog-btn:hover::before {
  left: 100%;
}

.dialog-btn.confirm {
  background: linear-gradient(135deg, #4CAF50 0%, #45A049 100%);
  color: #fff;
}

.dialog-btn.cancel {
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 100%);
  color: #666;
  border: 1px solid rgba(255, 193, 7, 0.2);
}

.dialog-btn.confirm:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(76, 175, 80, 0.3);
}

.dialog-btn.cancel:hover {
  background: linear-gradient(135deg, #FFF3E0 0%, #FFE0B2 100%);
  border-color: rgba(255, 193, 7, 0.3);
  transform: translateY(-3px);
  box-shadow: 0 12px 28px rgba(255, 193, 7, 0.15);
}

/* 动画效果 */
@keyframes modalFadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: scale(0.8) translateY(30px) rotate(-2deg);
  }
  to {
    opacity: 1;
    transform: scale(1) translateY(0) rotate(0deg);
  }
}

@keyframes shimmer {
  0% { transform: translateX(-100%) translateY(-100%) rotate(45deg); }
  100% { transform: translateX(100%) translateY(100%) rotate(45deg); }
}



/* 响应式设计 */
@media (max-width: 420px) {
  .elegant-profile-container {
    width: 100%;
    height: 100vh;
    border-radius: 0;
  }

  .profile-header-elegant {
    padding: 30px 20px 40px;
  }

  .back-button-elegant {
    top: 15px;
    left: 15px;
    width: 44px;
    height: 44px;
  }

  .avatar-container-premium {
    width: 100px;
    height: 100px;
  }

  .user-name-premium {
    font-size: 24px;
  }

  .features-grid-premium {
    padding: 0 20px;
  }

  .feature-card-premium {
    padding: 16px;
  }
  
  .feature-icon-wrapper {
    width: 48px;
    height: 48px;
    margin-right: 16px;
  }

  .feature-title {
    font-size: 16px;
  }

  .feature-desc {
    font-size: 13px;
  }

  .profile-footer {
    padding: 16px 20px 30px;
  }

  .quick-actions-row {
    flex-direction: column;
    gap: 12px;
  }

  .custom-dialog-box {
    width: 90%;
    margin: 20px;
    padding: 28px 24px 20px 24px;
  }

  .custom-dialog-title {
    font-size: 20px;
  }

  .custom-dialog-content {
    font-size: 15px;
  }

  .user-stats {
    gap: 24px;
  }

  .stat-number {
    font-size: 13px;
  }

  .stat-label {
    font-size: 11px;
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

/* 帮助中心弹窗样式 */
.help-dialog {
  max-width: 500px;
}

.help-content {
  max-height: 400px;
  overflow-y: auto;
}

.help-section {
  margin-bottom: 20px;
}

.help-section h4 {
  color: #FF6F00;
  margin: 0 0 8px 0;
  font-size: 16px;
  font-weight: 600;
}

.help-section ul {
  margin: 0;
  padding-left: 20px;
}

.help-section li {
  margin-bottom: 4px;
  color: #666;
  font-size: 14px;
  line-height: 1.4;
}

.help-footer {
  margin-top: 16px;
  padding-top: 12px;
  border-top: 1px solid rgba(255, 193, 7, 0.2);
  color: #999;
  font-size: 13px;
  text-align: center;
}

/* 意见反馈弹窗样式 */
.feedback-dialog {
  max-width: 480px;
}

.feedback-content {
  text-align: center;
}

.feedback-welcome {
  font-size: 16px;
  font-weight: 600;
  color: #FF6F00;
  margin-bottom: 12px;
}

.feedback-content p {
  margin: 8px 0;
  color: #666;
  line-height: 1.5;
}

.contact-info {
  background: rgba(255, 193, 7, 0.05);
  border-radius: 12px;
  padding: 16px;
  margin: 16px 0;
}

.contact-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
  padding: 8px 0;
}

.contact-item:last-child {
  margin-bottom: 0;
}

.contact-icon {
  font-size: 18px;
  width: 24px;
  text-align: center;
}

.contact-text {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.feedback-footer {
  font-size: 13px;
  color: #999;
  font-style: italic;
}
</style>



