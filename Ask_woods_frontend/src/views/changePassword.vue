<template>
  <div class="change-container">
    <!-- 返回按钮 -->
    <button class="back-btn" @click="handleExit" title="返回">
      <i class="mdi mdi-arrow-left"></i>
    </button>
    
    <!-- 头部信息 -->
    <div class="change-header">
      <div class="change-title">修改密码</div>
    </div>
    
    <!-- 表单内容 -->
    <div class="change-content">
      <form class="change-form" @submit.prevent="handleChangePassword">
        <div class="form-section-card">
          <div class="section-icon">
            <i class="mdi mdi-lock-reset"></i>
          </div>
          <div class="form-section-title">密码修改</div>
          
          <div class="form-group">
            <label>原密码</label>
            <input type="password" v-model="oldPassword" placeholder="请输入原密码" required />
          </div>
          
          <div class="form-group">
            <label>新密码</label>
            <input type="password" v-model="newPassword" placeholder="请输入新密码" required />
          </div>
          
          <div class="form-group">
            <label>确认新密码</label>
            <input type="password" v-model="confirmPassword" placeholder="请再次输入新密码" required />
          </div>
          
          <button type="submit" class="submit-btn">提交</button>
        </div>
      </form>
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
  </div>
</template>

<script>
import authManager from '../utils/auth.js'

export default {
  name: 'ChangePassword',
  data() {
    return {
      oldPassword: '',
      newPassword: '',
      confirmPassword: '',
      // 弹窗状态
      showModal: false,
      modalTitle: '',
      modalMessage: ''
    }
  },
  methods: {
    async handleChangePassword() {
      console.log('=== 前端修改密码开始 ===');
      console.log('原密码:', this.oldPassword);
      console.log('新密码:', this.newPassword);
      console.log('确认密码:', this.confirmPassword);
      
      // 分别验证各个字段
      if (!this.oldPassword.trim()) {
        this.showCustomAlert('原密码错误', '请输入原密码');
        return;
      }
      if (!this.newPassword.trim()) {
        this.showCustomAlert('新密码错误', '请输入新密码');
        return;
      }
      if (!this.confirmPassword.trim()) {
        this.showCustomAlert('确认密码错误', '请再次输入新密码');
        return;
      }
      
      if (this.newPassword !== this.confirmPassword) {
        this.showCustomAlert('密码不一致', '两次输入的新密码不一致，请重新输入');
        return;
      }
      
      if (this.newPassword.length < 5 || this.newPassword.length > 16) {
        this.showCustomAlert('新密码格式错误', '新密码长度必须在5-16位之间');
        return;
      }
      
      try {
        const requestBody = {
          oldPassword: this.oldPassword,
          newPassword: this.newPassword
        };
        console.log('请求体:', requestBody);

        // Use authManager for authenticated requests
        const res = await authManager.makeAuthenticatedRequest('/auth/changePassword', {
          method: 'POST',
          body: JSON.stringify(requestBody)
        });

        console.log('响应状态:', res.status);
        const data = await res.json();
        console.log('响应数据:', data);
        
        if (data.code === 0) {
          this.showCustomAlert('成功', '密码修改成功，请重新登录');
          // Use authManager to properly clear authentication data
          setTimeout(() => {
            authManager.logout();
          }, 2000); // Give user time to see success message
        } else {
          // 根据后端返回的错误信息显示具体提示
          let title = '修改失败';
          let message = '';
          
          if (data.msg === '原密码错误或修改失败') {
            title = '原密码错误';
            message = '原密码不正确，请重新输入';
          } else if (data.msg && (data.msg.includes('新密码') || data.msg.includes('password'))) {
            title = '新密码错误';
            message = '新密码格式不正确，请重新输入';
          } else if (data.msg && (data.msg.includes('相同') || data.msg.includes('重复'))) {
            title = '密码相同';
            message = '新密码不能与原密码相同';
          } else {
            title = '修改失败';
            message = data.msg || '密码修改失败，请稍后重试';
          }
          
          this.showCustomAlert(title, message);
        }
      } catch (e) {
        console.error('修改密码请求失败:', e);
        
        // 根据不同的错误类型显示具体的提示信息
        let title = '修改失败';
        let message = '';
        
        if (e.response) {
          // 服务器返回了错误响应
          const status = e.response.status;
          const errorData = e.response.data;
          
          // 检查后端返回的具体错误信息
          const errorMsg = errorData?.msg || errorData?.message || errorData?.error || '';
          
          switch (status) {
            case 400:
              // 根据错误信息判断具体是原密码还是新密码的问题
              if (errorMsg === '原密码错误或修改失败') {
                title = '原密码错误';
                message = '原密码不正确，请重新输入';
              } else if (errorMsg.includes('新密码') || errorMsg.includes('password')) {
                title = '新密码错误';
                message = '新密码格式不正确，请重新输入';
              } else {
                title = '输入错误';
                message = '请检查原密码和新密码格式';
              }
              break;
            case 401:
              title = '认证失败';
              message = '登录已过期，请重新登录';
              break;
            case 403:
              title = '权限不足';
              message = '您没有权限修改密码';
              break;
            case 500:
              title = '服务器错误';
              message = '服务器暂时无法处理请求，请稍后重试';
              break;
            default:
              title = '修改失败';
              message = '密码修改失败，请稍后重试';
          }
        } else if (e.request) {
          // 网络错误
          title = '网络连接错误';
          message = '无法连接到服务器，请检查网络连接后重试';
        } else {
          // 其他错误
          title = '修改失败';
          message = e.message || '密码修改过程中发生未知错误';
        }
        
        this.showCustomAlert(title, message);
      }
    },
    handleExit() {
      this.$router.push('/utils');
    },
    
    // 显示自定义弹窗
    showCustomAlert(title, message) {
      this.modalTitle = title;
      this.modalMessage = message;
      this.showModal = true;
    },
    
    // 关闭弹窗
    closeModal() {
      this.showModal = false;
      this.modalTitle = '';
      this.modalMessage = '';
    }
  }
}
</script>

<style scoped>
.change-container {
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

.change-container::-webkit-scrollbar { /* Chrome/Safari */
  display: none;
}

.back-btn {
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

.back-btn:hover {
  background: rgba(255, 248, 225, 1);
  transform: translateY(-2px) scale(1.05);
  box-shadow: 0 12px 40px rgba(255, 193, 7, 0.25);
}

.back-btn i {
  font-size: 24px;
  color: #FFC107;
  font-weight: 300;
}

.change-header {
  width: 100%;
  background: linear-gradient(180deg, rgba(255, 248, 225, 0.98) 0%, rgba(255, 243, 224, 0.95) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 36px 24px 28px 24px;
  box-sizing: border-box;
  border-bottom: 1px solid rgba(255, 193, 7, 0.2);
  box-shadow: 0 2px 20px rgba(255, 193, 7, 0.08);
  backdrop-filter: blur(12px);
  position: relative;
  flex-shrink: 0;
  margin-top: 20px;
}

.change-title {
  font-size: 24px;
  font-weight: 700;
  color: #2E2E2E;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  letter-spacing: 0.5px;
  position: relative;
}

.change-title::after {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: linear-gradient(90deg, #FFC107, #FF9800);
  border-radius: 2px;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.3);
}

.change-content {
  flex: 1;
  width: 100%;
  padding: 20px 20px 28px 20px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.change-content::-webkit-scrollbar {
  display: none;
}

.form-section-card {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.85) 100%);
  border-radius: 20px;
  box-shadow: 0 12px 32px rgba(255, 193, 7, 0.15), 0 6px 20px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.6);
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(8px);
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.form-section-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 193, 7, 0.1), transparent);
  transition: left 0.5s ease;
}

.form-section-card:hover::before {
  left: 100%;
}

.form-section-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 16px 40px rgba(255, 193, 7, 0.2), 0 8px 24px rgba(0, 0, 0, 0.08);
  border-color: rgba(255, 193, 7, 0.3);
}

.section-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #E8F5E8 0%, #C8E6C9 100%);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 16px;
  box-shadow: 0 6px 20px rgba(46, 125, 50, 0.15), inset 0 1px 0 rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
  align-self: center;
}

.form-section-card:hover .section-icon {
  background: linear-gradient(135deg, #C8E6C9 0%, #A5D6A7 100%);
  transform: scale(1.08);
  box-shadow: 0 8px 24px rgba(46, 125, 50, 0.2);
}

.section-icon i {
  font-size: 24px;
  color: #2E7D32;
}

.form-section-title {
  font-size: 17px;
  color: #1976D2;
  font-weight: 700;
  margin-bottom: 20px;
  text-shadow: 0 1px 2px rgba(25, 118, 210, 0.1);
  text-align: center;
  position: relative;
}

.form-section-title::before {
  content: '';
  position: absolute;
  bottom: -8px;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 2px;
  background: linear-gradient(90deg, #1976D2, #64B5F6);
  border-radius: 1px;
}

.form-group {
  margin-bottom: 18px;
  position: relative;
}

.form-group label {
  display: block;
  margin-bottom: 7px;
  font-size: 14px;
  color: #1976d2;
  font-weight: 600;
  position: relative;
}

.form-group label::before {
  content: '';
  position: absolute;
  left: -6px;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 3px;
  background: #FFC107;
  border-radius: 50%;
}

.form-group input[type="password"] {
  width: 100%;
  padding: 12px 16px;
  border-radius: 12px;
  border: 2px solid rgba(255, 193, 7, 0.3);
  font-size: 14px;
  outline: none;
  background: rgba(255, 255, 255, 0.9);
  transition: all 0.3s ease;
  box-sizing: border-box;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.1);
}

.form-group input:focus {
  border-color: #FFC107;
  box-shadow: 0 0 0 4px rgba(255, 193, 7, 0.15);
  background: rgba(255, 255, 255, 0.95);
  transform: translateY(-1px);
}

.submit-btn {
  margin-top: 28px;
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  color: #fff;
  border: none;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  padding: 14px 0;
  cursor: pointer;
  box-shadow: 0 10px 30px rgba(100, 181, 246, 0.3);
  transition: all 0.3s ease;
  width: 100%;
  position: relative;
  overflow: hidden;
}

.submit-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.submit-btn:hover::before {
  left: 100%;
}

.submit-btn:hover {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-3px);
  box-shadow: 0 16px 40px rgba(100, 181, 246, 0.4);
}

.submit-btn:active {
  transform: translateY(-1px);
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
  border-radius: 32px;
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  box-sizing: border-box;
  overflow: hidden;
}

.modal-content {
  background: #fff;
  border-radius: 18px;
  width: 85%;
  max-width: 340px;
  max-height: 400px;
  overflow-y: auto;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.2);
  animation: modalSlideIn 0.3s ease-out;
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
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 100%);
}

.modal-title {
  font-size: 16px;
  font-weight: bold;
  color: #1976D2;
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
  max-height: 300px;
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
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  padding: 10px 24px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(100, 181, 246, 0.25);
}

.modal-btn:hover {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(100, 181, 246, 0.35);
}
</style>



