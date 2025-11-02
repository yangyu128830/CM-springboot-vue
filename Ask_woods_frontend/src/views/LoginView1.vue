<template>
  <div class="page-background">
    <div class="login-container">
      <!-- 应用图标及标题 -->
      <div class="app-info" style="justify-content: center;">
        <div class="logo-wrapper">
          <img src="@/assets/logo.jpg" alt="logo" class="logo-img" />
        </div>
      </div>
      <div class="welcome-text">
        你好！我是小飞，很高兴为您服务！
      </div>
      <!-- 登录表单 -->
      <div class="login-form">
        <label for="username">用户名</label>
        <input
          type="text"
          id="username"
          v-model="username"
          placeholder="请输入用户名"
          class="input-field"
          autocomplete="username"
        >
        <label for="password">密码</label>
        <input
          type="password"
          id="password"
          v-model="password"
          placeholder="请输入密码"
          class="input-field"
          autocomplete="current-password"
        >
        
        <!-- 记住用户名和密码 勾选框，已上移 -->
        <div class="remember-options mb-3">
          <input type="checkbox" id="rememberUsername" v-model="rememberUsername">
          <label for="rememberUsername" class="mr-3">记住用户名</label>
          <input type="checkbox" id="rememberPassword" v-model="rememberPassword">
          <label for="rememberPassword">记住密码</label>
        </div>
        
        <button type="button" class="login-button" @click="handleLogin">
          登录
        </button>
        <!-- 忘记密码 -->
        <div class="forgot-password">
          <span @click="handleForgotPassword">忘记密码？</span>
        </div>
        <!-- 用户协议勾选框，已下移 -->
        <div class="agreement mt-3 mb-4">
          <input
            type="checkbox"
            id="agreement"
            v-model="isAgreed"
            class="mr-2"
          >
          <label for="agreement" class="text-sm text-gray-500">
            已阅读并同意 
            <span class="text-gray-800 font-bold cursor-pointer" @click="showUserAgreement">用户协议</span> 
            和
            <span class="text-gray-800 font-bold cursor-pointer" @click="showPrivacyPolicy">隐私政策</span>
          </label>
        </div>
      </div>
      <!-- 注册相关 -->
      <div class="register-section">
        <button
          type="button"
          @click="handleRegister"
          class="register-button"
        >
          注册
        </button>
        <p class="extra-info">
          另外，建议使用
          <a href="https://example.com/guide" target="_blank">安全引导</a> 
        </p>
      </div>
      
      <!-- 版权信息 -->
      <div class="mall-footer">
        copyright 2025 Community 社区环境平台
      </div>
    </div>

    <!-- 自定义弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ modalTitle }}</h3>
        </div>
        <div class="modal-body">
          <p>{{ modalMessage }}</p>
        </div>
        <div class="modal-footer">
          <button @click="closeModal" class="modal-button">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'
import authManager from '../utils/auth.js'

export default {
  name: 'LoginPage',
  data() {
    return {
      username: '',
      password: '',
      isAgreed: false,
      rememberUsername: false,
      rememberPassword: false,
      showModal: false,
      modalTitle: '',
      modalMessage: ''
    }
  },
  mounted() {
    console.log('LoginView1 组件已挂载');
    console.log('Vue版本:', this.$root?.$options?.version || '未知');
    console.log('组件实例:', this);
    
    // 验证方法是否存在
    this.verifyMethods();
    
    // 添加全局错误处理
    window.addEventListener('error', (event) => {
      console.log('全局错误:', event.error);
      console.log('错误信息:', event.message);
      console.log('错误堆栈:', event.error?.stack);
    });
    
    // 添加未处理的Promise错误处理
    window.addEventListener('unhandledrejection', (event) => {
      console.log('未处理的Promise错误:', event.reason);
    });
    
    // 自动填充
    const savedUsername = localStorage.getItem('rememberedUsername');
    const savedPassword = localStorage.getItem('rememberedPassword');
    if (savedUsername) {
      this.username = savedUsername;
      this.rememberUsername = true;
    }
    if (savedPassword) {
      this.password = savedPassword;
      this.rememberPassword = true;
    }
    // 新增：从路由参数自动填充用户名
    if (this.$route && this.$route.query && this.$route.query.username) {
      this.username = this.$route.query.username;
    }
  },
  methods: {
    // 验证所有方法是否存在
    verifyMethods() {
      const methods = ['handleLogin', 'handleRegister', 'showUserAgreement', 'showPrivacyPolicy'];
      methods.forEach(method => {
        if (typeof this[method] === 'function') {
          console.log(`√ ${method} 方法存在且可调用`);
        } else {
          console.error(`× ${method} 方法不存在或不可调用`);
        }
      });
    },
    
    async handleLogin() {
      console.log('=== handleLogin 被调用 ===');
      const username = String(this.username || '');
      const password = String(this.password || '');
      const isAgreed = Boolean(this.isAgreed);
      console.log('用户名', username);
      console.log('密码:', password);
      console.log('协议同意:', isAgreed);
      // 分别验证用户名和密码
      if (!username.trim()) {
        this.showCustomAlert('用户名错误', '请输入用户名');
        return;
      }
      if (!password.trim()) {
        this.showCustomAlert('密码错误', '请输入密码');
        return;
      }
      if (username.length < 5 || username.length > 16) {
        this.showCustomAlert('用户名格式错误', '用户名长度必须在5-16位之间');
        return;
      }
      if (password.length < 5 || password.length > 16) {
        this.showCustomAlert('密码格式错误', '密码长度必须在5-16位之间');
        return;
      }
      if (!isAgreed) {
        this.showCustomAlert('提示', '请先同意用户协议和隐私政策');
        return;
      }
      try {
        // 1. 发送登录请求（JSON格式）
        const res = await axios.post('/auth/login', {
          username: this.username,
          password: this.password
        }, {
          headers: { 'Content-Type': 'application/json' }
        });
        // 2. 登录成功，保存token到localStorage
        const token = res.data.data;
        if (!token) {
          this.showCustomAlert('登录失败', res.data.msg || '未知错误');
          return;
        }
        localStorage.setItem('token', token);
        // 3. 用token请求用户信息并保存到localStorage
        const userRes = await axios.get('/auth/user/info', {
          headers: { 'Authorization': 'Bearer ' + token }
        });
        const user = userRes.data.data;
        if (!user) {
          this.showCustomAlert('错误', '用户信息获取失败，请联系管理员');
          return;
        }
        localStorage.setItem('userId', user.userId);
        localStorage.setItem('userUsername', user.username);
        localStorage.setItem('userNickname', user.nickname);
        localStorage.setItem('userPhone', user.phone);
        localStorage.setItem('userEmail', user.email);
        localStorage.setItem('userGender', user.sex);
        localStorage.setItem('userAvatar', user.avatar);
        localStorage.setItem('userCreateAt', user.createAt);
        localStorage.setItem('userIsSuperAdmin', user.isSuperAdmin);

        // Initialize token expiration warning system
        authManager.initializeWarningSystem();

        // 4. 跳转到个人中心
        if (this.$router) {
          this.$router.push('/chatbox');
        } else {
          console.log('路由不可用，无法跳转');
        }
        if (this.rememberUsername) {
          localStorage.setItem('rememberedUsername', this.username);
        } else {
          localStorage.removeItem('rememberedUsername');
        }
        if (this.rememberPassword) {
          localStorage.setItem('rememberedPassword', this.password);
        } else {
          localStorage.removeItem('rememberedPassword');
        }
      } catch (err) {
        console.error('登录错误:', err);
        console.error('错误响应:', err.response);
        console.error('错误数据:', err.response?.data);
        
        // 根据不同的错误类型显示具体的提示信息
        let title = '登录失败';
        let message = '';
        
        if (err.response) {
          // 服务器返回了错误响应
          const status = err.response.status;
          const errorData = err.response.data;
          
          console.log('错误状态码:', status);
          console.log('错误数据:', errorData);
          
          // 检查后端返回的具体错误信息
          const errorMsg = errorData?.msg || errorData?.message || errorData?.error || '';
          console.log('提取的错误信息:', errorMsg);
          
          switch (status) {
            case 400:
              // 根据后端返回的具体错误信息判断
              if (errorMsg === '用户不存在') {
                title = '账号错误';
                message = '账号不存在，请检查后重新输入';
              } else if (errorMsg === '密码错误') {
                title = '密码错误';
                message = '密码不正确，请重新输入';
              } else if (errorMsg === '用户名和密码长度需5-16位') {
                title = '格式错误';
                message = '用户名和密码长度需5-16位';
              } else {
                title = '输入错误';
                message = errorMsg || '请检查用户名和密码格式';
              }
              break;
            case 401:
              // 401通常是认证失败
              title = '认证失败';
              message = errorMsg || '账号或密码错误，请重新输入';
              break;
            case 403:
              title = '账户被禁用';
              message = errorMsg || '您的账户已被禁用，请联系管理员';
              break;
            case 404:
              title = '账号错误';
              message = errorMsg || '该账号不存在，请检查后重新输入';
              break;
            case 429:
              title = '登录过于频繁';
              message = errorMsg || '登录尝试次数过多，请稍后再试';
              break;
            case 500:
              title = '服务器错误';
              message = errorMsg || '服务器暂时无法处理请求，请稍后重试';
              break;
            default:
              title = '登录失败';
              message = errorMsg || '登录失败，请稍后重试';
          }
        } else if (err.request) {
          // 网络错误
          title = '网络连接错误';
          message = '无法连接到服务器，请检查网络连接后重试';
        } else {
          // 其他错误
          title = '登录失败';
          message = err.message || '登录过程中发生未知错误';
        }
        
        console.log('最终显示的错误标题:', title);
        console.log('最终显示的错误信息:', message);
        
        this.showCustomAlert(title, message);
      }
    },
    
    handleRegister() {
      console.log('=== handleRegister 被调用 ===');
      
      // 使用更兼容的路由跳转方式
      if (this.$router) {
        this.$router.push('/register');
      } else {
        console.log('路由不可用，无法跳转');
      }
    },
    
    showUserAgreement() {
      console.log('=== showUserAgreement 被调用 ===');
      this.showCustomAlert('用户协议', '这里将显示用户协议内容');
    },
    
    showPrivacyPolicy() {
      console.log('=== showPrivacyPolicy 被调用 ===');
      this.showCustomAlert('隐私政策', '这里将显示隐私政策内容');
    },
    handleForgotPassword() {
      this.showCustomAlert('提示', '如需重置密码，请联系管理员或使用找回密码功能。');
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
.page-background {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'STXinwei', '华文新魏', SimSun, '宋体', sans-serif;
  overflow: hidden;
  position: relative;
  backdrop-filter: blur(15px);
  border: 1px solid rgba(255, 193, 7, 0.2);
}

.login-container {
  width: 393px;
  height: 852px;
  background: transparent;
  border-radius: 32px;
  text-align: center;
  padding: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  position: relative;
  border: none;
  box-shadow: none;
}

.app-info {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 32px;
  width: 100%;
}

.logo-wrapper {
  position: relative;
  display: inline-block;
}

.logo-img {
  width: 160px;
  height: 160px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: -60px;
  border: 4px solid rgba(255, 193, 7, 0.8);
  box-shadow: 0 0 32px 0 rgba(255, 193, 7, 0.4), 0 4px 24px rgba(255, 193, 7, 0.3);
  transition: all 0.3s ease;
}

.logo-img:hover {
  transform: scale(1.05);
  box-shadow: 0 0 40px 0 rgba(255, 193, 7, 0.5), 0 6px 30px rgba(255, 193, 7, 0.4);
}

.welcome-text {
  font-size: 14px;
  color: #666;
  margin-top: 50px;
  font-family: '华文新魏', 'STXinwei', 'Arial', sans-serif;
  font-weight: 500;
}

.login-form {
  margin-bottom: 40px;
  text-align: left;
  width: 100%;
  padding: 0 20px;
}

label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  font-size: 15px;
  color: #2E2E2E;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  letter-spacing: 0.5px;
}

.input-field {
  width: 100%;
  padding: 14px 12px;
  margin-bottom: 18px;
  border: 2px solid rgba(255, 193, 7, 0.3);
  border-radius: 12px;
  font-size: 16px;
  background: rgba(255, 255, 255, 0.9);
  color: #2E2E2E;
  transition: all 0.3s ease;
  box-sizing: border-box;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.1);
}

.input-field:focus {
  outline: none;
  border-color: #FFC107;
  box-shadow: 0 0 0 3px rgba(255, 193, 7, 0.15);
  background: rgba(255, 255, 255, 0.95);
  transform: translateY(-1px);
}

.remember-options {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
  margin: 5px 0 5px 0;
}

.remember-options input {
  margin-right: 8px;
  transform: scale(1.2);
  accent-color: #FFC107;
}

.remember-options label {
  cursor: pointer;
  margin: 0;
  font-weight: normal;
}

.agreement {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #666;
  margin: 0px 0 0px 0;
}

.agreement input {
  margin-right: 8px;
  transform: scale(1.2);
  accent-color: #FFC107;
}

.agreement label {
  cursor: pointer;
  margin: 0;
  font-weight: normal;
}

.agreement span {
  color: #2E2E2E;
  font-weight: 600;
  cursor: pointer;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

.agreement span:hover {
  text-decoration: underline;
  color: #FFC107;
}

.login-button {
  width: 100%;
  padding: 12px 0;
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 8px 24px rgba(100, 181, 246, 0.3);
  transition: all 0.3s ease;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  letter-spacing: 1px;
}

.login-button:hover {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-2px);
  box-shadow: 0 12px 32px rgba(100, 181, 246, 0.4);
}

.login-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.register-section {
  margin-top: 25px;
  text-align: center;
  width: 100%;
  padding: 0 20px;
}

.register-button {
  background: transparent;
  border: none;
  color: #FFC107;
  cursor: pointer;
  margin-left: 8px;
  font-size: 17px;
  font-weight: 600;
  text-decoration: underline;
  transition: color 0.3s ease;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  letter-spacing: 0.5px;
}

.register-button:hover {
  color: #FF9800;
}

.extra-info {
  font-size: 14px;
  color: #999;
  margin-top: 16px;
}

.extra-info a {
  color: #FFC107;
  text-decoration: none;
  transition: color 0.3s ease;
  font-weight: 500;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

.extra-info a:hover {
  text-decoration: underline;
  color: #FF9800;
}

.mall-footer {
  margin-top: 20px;
  padding: 15px 0;
  text-align: center;
  font-size: 12px;
  color: #999;
  width: 100%;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  font-weight: 500;
}

.forgot-password {
  text-align: right;
  margin-top: 8px;
  margin-bottom: 8px;
}
.forgot-password span {
  color: #FFC107;
  font-size: 14px;
  cursor: pointer;
  text-decoration: underline;
  transition: color 0.3s;
  font-weight: 500;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}
.forgot-password span:hover {
  color: #FF9800;
}

/* 增加间距 */
.remember-options .mr-3 {
  margin-right: 32px;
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
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 100%);
}

.modal-header h3 {
  font-size: 16px;
  font-weight: bold;
  color: #FFC107;
  margin: 0;
  flex: 1;
}

.modal-body {
  padding: 20px;
  max-height: 200px;
  overflow-y: auto;
}

.modal-body p {
  font-size: 14px;
  line-height: 1.6;
  color: #333;
  margin: 0;
  white-space: pre-line;
}

.modal-footer {
  padding: 16px 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
}

.modal-button {
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  padding: 8px 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(100, 181, 246, 0.25);
}

.modal-button:hover {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(100, 181, 246, 0.35);
}
</style>


