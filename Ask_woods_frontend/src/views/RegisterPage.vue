<template>
  <div class="page-background">
    <div class="register-container">
      <!-- 应用图标及标题 -->
      <div class="app-info" style="justify-content: center;">
        <div class="logo-wrapper">
          <img src="@/assets/logo.jpg" alt="logo" class="logo-img" />
          <div class="welcome-text">
            你好！我是小飞，很高兴为您服务！
          </div>
        </div>
      </div>

      <!-- 注册表单 -->
      <form class="register-form" @submit.prevent="handleRegister">
        
        <!-- 用户名 -->
        <div class="form-group">
          <label for="username">用户名</label>
          <input
            type="text"
            id="username"
            v-model="form.username"
            placeholder="请输入用户名"
            class="input-field"
            required
          >
          <div v-if="errors.username" class="error-text">{{ errors.username }}</div>
        </div>

        <!-- 手机号 -->
        <div class="form-group">
          <label for="phone">手机号</label>
          <input
            type="tel"
            id="phone"
            v-model="form.phone"
            placeholder="请输入手机号"
            class="input-field"
            required
          >
          <div v-if="errors.phone" class="error-text">{{ errors.phone }}</div>
        </div>

        <!-- 密码 -->
        <div class="form-group">
          <label for="password">密码</label>
          <div class="password-input">
            <input
              :type="passwordVisible ? 'text' : 'password'"
              id="password"
              v-model="form.password"
              placeholder="请输入密码"
              class="input-field"
              required
            >
            <button
              type="button"
              @click="passwordVisible = !passwordVisible"
              class="password-toggle"
              title="切换密码可见性"
            >
              <svg v-if="passwordVisible" width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <line x1="1" y1="1" x2="23" y2="23" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </button>
          </div>
          <div class="password-hint">密码长度5-16位</div>
          <div v-if="errors.password" class="error-text">{{ errors.password }}</div>
        </div>
        <!-- 确认密码 -->
        <div class="form-group">
          <label for="confirmPassword">确认密码</label>
          <div class="password-input">
            <input
              :type="passwordVisible ? 'text' : 'password'"
              id="confirmPassword"
              v-model="form.confirmPassword"
              placeholder="请再次输入密码"
              class="input-field"
              required
            >
            <button
              type="button"
              @click="passwordVisible = !passwordVisible"
              class="password-toggle"
              title="切换密码可见性"
            >
              <svg v-if="passwordVisible" width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
              <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                <line x1="1" y1="1" x2="23" y2="23" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </button>
          </div>
          <div v-if="errors.confirmPassword" class="error-text">{{ errors.confirmPassword }}</div>
        </div>

        <!-- 验证码 -->
        <div class="form-group">
          <label for="code">验证码</label>
          <div class="code-input-group">
            <input
              type="text"
              id="code"
              v-model="form.code"
              placeholder="请输入验证码"
              class="input-field code-input"
              required
            >
            <button
              type="button"
              @click="sendCode"
              :disabled="countdown > 0"
              class="code-button"
              title="获取验证码"
            >
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </button>
          </div>
          <div v-if="errors.code" class="error-text">{{ errors.code }}</div>
        </div>

        <!-- 用户协议 -->
        <div class="agreement">
          <input
            type="checkbox"
            id="terms"
            v-model="termsAgreed"
            class="agreement-checkbox"
          >
          <label for="terms" class="agreement-label">
            我已阅读并同意
            <span class="link-text" @click="showUserAgreement">用户协议</span> 
            和
            <span class="link-text" @click="showPrivacyPolicy">隐私政策</span>
          </label>
        </div>
        <div v-if="!termsAgreed && formSubmitted" class="error-text">请同意用户协议和隐私政策</div>

        <!-- 注册按钮 -->
        <button
          type="submit"
          class="register-button"
          :disabled="isLoading || !termsAgreed"
        >
          {{ isLoading ? '注册中...' : '立即注册' }}
        </button>
      </form>

      <!-- 已有账号 -->
      <div class="login-link">
        <span>已有账号？</span>
        <router-link to="/login1" class="link-text">立即登录</router-link>
      </div>
    </div>

    <!-- 自定义弹窗 -->
    <div v-if="showModal" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3>{{ modalTitle }}</h3>
          <button class="modal-close" @click="closeModal">×</button>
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

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();

// 表单数据
const form = reactive({
  username: '',
  phone: '',
  password: '',
  code: '',
  confirmPassword: ''
});

// 表单错误
const errors = reactive({
  username: '',
  phone: '',
  password: '',
  code: '',
  confirmPassword: ''
});

// 其他状态
const termsAgreed = ref(false);
const formSubmitted = ref(false);
const isLoading = ref(false);
const passwordVisible = ref(false);
const countdown = ref(0);
let countdownTimer = null;

// 弹窗状态
const showModal = ref(false);
const modalTitle = ref('');
const modalMessage = ref('');

// 验证手机号格式
const validatePhone = (phone) => {
  return /^1[3-9]\d{9}$/.test(phone);
};

// 验证密码强度
const validatePassword = (password) => {
  // 修改为与后端一致的规则：5-16位
  return password.length >= 5 && password.length <= 16;
};

// 发送验证码
const sendCode = async () => {
  if (countdown.value > 0) return;
  
  // 验证手机号
  if (!form.phone) {
    errors.phone = '请输入手机号';
    return;
  }
  
  if (!validatePhone(form.phone)) {
    errors.phone = '请输入有效的手机号';
    return;
  }
  
  try {
    // 发送验证码请求
    isLoading.value = true;
    // 调用后端验证码接口
    await axios.post(`/auth/sendCode?phone=${form.phone}`);
    
    // 开始倒计时
    countdown.value = 60;
    countdownTimer = setInterval(() => {
      countdown.value--;
      if (countdown.value <= 0) {
        clearInterval(countdownTimer);
      }
    }, 1000);
    
    showCustomAlert('提示', '验证码已发送，请查看后端控制台获取验证码');
  } catch (error) {
    console.error('发送验证码失败', error);
    console.error('错误响应:', error.response);
    console.error('错误数据:', error.response?.data);
    
    // 根据不同的错误类型显示具体的提示信息
    let title = '发送失败';
    let message = '';
    
    if (error.response) {
      const status = error.response.status;
      const errorData = error.response.data;
      
      console.log('错误状态码:', status);
      console.log('错误数据:', errorData);
      
      // 检查后端返回的具体错误信息
      const errorMsg = errorData?.msg || errorData?.message || errorData?.error || '';
      console.log('提取的错误信息:', errorMsg);
      
      switch (status) {
        case 400:
          if (errorMsg.includes('手机号') || errorMsg.includes('电话') || errorMsg.includes('phone')) {
            title = '手机号错误';
            message = '手机号格式不正确，请检查后重新输入';
          } else if (errorMsg.includes('验证码') || errorMsg.includes('code')) {
            title = '验证码错误';
            message = '验证码格式不正确或已过期';
          } else {
            title = '输入错误';
            message = errorMsg || '请检查手机号格式';
          }
          break;
        case 429:
          title = '发送过于频繁';
          message = errorMsg || '验证码发送过于频繁，请稍后再试';
          break;
        case 500:
          title = '服务器错误';
          message = errorMsg || '服务器暂时无法发送验证码，请稍后重试';
          break;
        default:
          title = '发送失败';
          message = errorMsg || '验证码发送失败，请稍后重试';
      }
    } else if (error.request) {
      title = '网络连接错误';
      message = '无法连接到服务器，请检查网络连接后重试';
    } else {
      title = '发送失败';
      message = error.message || '验证码发送过程中发生未知错误';
    }
    
    console.log('最终显示的错误标题:', title);
    console.log('最终显示的错误信息:', message);
    
    showCustomAlert(title, message);
  } finally {
    isLoading.value = false;
  }
};

// 表单验证
const validateForm = () => {
  let isValid = true;
  
  // 重置错误
  Object.keys(errors).forEach(key => {
    errors[key] = '';
  });
  
  // 验证用户名
  if (!form.username) {
    errors.username = '请输入用户名';
    isValid = false;
  } else if (form.username.length < 5 || form.username.length > 16) {
    errors.username = '用户名长度需为5-16位';
    isValid = false;
  }
  
  // 验证手机号
  if (!form.phone) {
    errors.phone = '请输入手机号';
    isValid = false;
  } else if (!validatePhone(form.phone)) {
    errors.phone = '请输入有效的手机号';
    isValid = false;
  }
  
  // 验证密码
  if (!form.password) {
    errors.password = '请输入密码';
    isValid = false;
  } else if (!validatePassword(form.password)) {
    errors.password = '密码长度需为5-16位';
    isValid = false;
  }
  
  // 验证确认密码
  if (!form.confirmPassword) {
    errors.confirmPassword = '请再次输入密码';
    isValid = false;
  } else if (form.password !== form.confirmPassword) {
    errors.confirmPassword = '两次输入的密码不一致';
    isValid = false;
  }
  
  // 验证验证码
  if (!form.code) {
    errors.code = '请输入验证码';
    isValid = false;
  }
  
  // 验证用户协议
  if (!termsAgreed.value) {
    isValid = false;
  }
  
  return isValid;
};

// 处理注册
const handleRegister = async () => {
  formSubmitted.value = true;
  
  if (!validateForm()) {
    return;
  }
  
  if (!termsAgreed.value) {
    return;
  }
  
  try {
    isLoading.value = true;
    // 调用后端注册接口
    const response = await axios.post('/auth/register', {
      username: form.username,
      password: form.password,
      phone: form.phone,
      code: form.code // 添加验证码字段
    }, {
      headers: { 'Content-Type': 'application/json' }
    }); // 通过vite代理，自动转发到后端8080端口
    
    if (response.data && response.data.code === 0) {
      showCustomAlert('成功', '注册成功！即将跳转到登录页');
      // 带上用户名跳转到登录页，方便用户直接登录
      router.push({
        path: '/login1',
        query: { username: form.username }
      });
    } else {
      showCustomAlert('注册失败', response.data?.message || response.data?.msg || '未知错误');
    }
  } catch (error) {
    console.error('注册失败', error);
    console.error('错误响应:', error.response);
    console.error('错误数据:', error.response?.data);
    
    // 根据不同的错误类型显示具体的提示信息
    let title = '注册失败';
    let message = '';
    
    if (error.response) {
      // 服务器返回了错误响应
      const status = error.response.status;
      const errorData = error.response.data;
      
      console.log('错误状态码:', status);
      console.log('错误数据:', errorData);
      
      // 检查后端返回的具体错误信息
      const errorMsg = errorData?.msg || errorData?.message || errorData?.error || '';
      console.log('提取的错误信息:', errorMsg);
      
      switch (status) {
        case 400:
          // 根据后端返回的具体错误信息判断
          if (errorMsg === '用户已存在') {
            title = '账号错误';
            message = '账号已存在，请使用其他账号名';
          } else if (errorMsg.includes('手机号') || errorMsg.includes('电话') || errorMsg.includes('phone')) {
            title = '手机号错误';
            message = '手机号格式不正确或已被注册';
          } else if (errorMsg.includes('验证码') || errorMsg.includes('code')) {
            title = '验证码错误';
            message = '验证码不正确或已过期，请重新获取';
          } else if (errorMsg.includes('密码') || errorMsg.includes('password')) {
            title = '密码错误';
            message = '密码格式不正确，请重新输入';
          } else if (errorMsg.includes('用户名') || errorMsg.includes('username')) {
            title = '用户名错误';
            message = '用户名格式不正确，请重新输入';
          } else if (errorMsg.includes('长度') || errorMsg.includes('5-16')) {
            title = '格式错误';
            message = '用户名和密码长度需为5-16位';
          } else {
            title = '输入错误';
            message = errorMsg || '请检查输入信息格式';
          }
          break;
        case 409:
          title = '账号已存在';
          message = errorMsg || '该账号或手机号已被注册，请使用其他信息';
          break;
        case 429:
          title = '注册过于频繁';
          message = errorMsg || '注册尝试次数过多，请稍后再试';
          break;
        case 500:
          title = '服务器错误';
          message = errorMsg || '服务器暂时无法处理请求，请稍后重试';
          break;
        default:
          title = '注册失败';
          message = errorMsg || '注册失败，请稍后重试';
      }
    } else if (error.request) {
      // 网络错误
      title = '网络连接错误';
      message = '无法连接到服务器，请检查网络连接后重试';
    } else {
      // 其他错误
      title = '注册失败';
      message = error.message || '注册过程中发生未知错误';
    }
    
    console.log('最终显示的错误标题:', title);
    console.log('最终显示的错误信息:', message);
    
    showCustomAlert(title, message);
  } finally {
    isLoading.value = false;
  }
};

// 显示自定义弹窗
const showCustomAlert = (title, message) => {
  modalTitle.value = title;
  modalMessage.value = message;
  showModal.value = true;
};

// 关闭弹窗
const closeModal = () => {
  showModal.value = false;
  modalTitle.value = '';
  modalMessage.value = '';
};

// 显示用户协议
const showUserAgreement = () => {
  showCustomAlert('用户协议', '用户协议内容');
};

// 显示隐私政策
const showPrivacyPolicy = () => {
  showCustomAlert('隐私政策', '隐私政策内容');
};

// 组件销毁时清除定时器
onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer);
  }
});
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
  overflow-y: auto;
  position: relative;
  backdrop-filter: blur(15px);
  border: 1px solid rgba(255, 193, 7, 0.2);
  /* hidden scrollbar */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE 10+ */
  scroll-behavior: smooth;
}

.page-background::-webkit-scrollbar { /* Chrome/Safari */
  display: none;
}

.register-container {
  width: 393px;
  min-height: 852px;
  background: transparent;
  border-radius: 32px;
  text-align: center;
  padding: 20px 0 40px 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-start;
  position: relative;
  border: none;
  box-shadow: none;
}

.app-info {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 25px;
  width: 100%;
  margin-top: 20px;
}

.logo-wrapper {
  position: relative;
  display: inline-block;
}

.logo-img {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 20px;
  border: 4px solid rgba(255, 193, 7, 0.8);
  box-shadow: 0 0 32px 0 rgba(255, 193, 7, 0.4), 0 4px 24px rgba(255, 193, 7, 0.3);
  transition: all 0.3s ease;
}

.welcome-text {
  font-size: 15px;
  color: #666;
  margin-top: 0px;
  font-family: '华文新魏', 'STXinwei', 'Arial', sans-serif;
  font-weight: 500;
  line-height: 1.4;
}

.register-form {
  width: 88%;
  margin: 0 auto;
  position: relative;
  z-index: 2;
  text-align: left;
  padding: 0 20px;
}

.form-group {
  margin-bottom: 18px;
  text-align: left;
}

.form-group label {
  display: block;
  margin-bottom: 10px;
  font-weight: 600;
  font-size: 15px;
  color: #2E2E2E;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  letter-spacing: 0.5px;
}

.input-field {
  width: 100%;
  margin: 0;
  display: block;
  padding: 15px 16px;
  border: 2px solid rgba(255, 193, 7, 0.3);
  border-radius: 12px;
  font-size: 15px;
  background: rgba(255, 255, 255, 0.9);
  color: #2E2E2E;
  transition: all 0.3s ease;
  box-sizing: border-box;
  text-align: left;
  box-shadow: 0 2px 8px rgba(255, 193, 7, 0.1);
}

.input-field:focus {
  outline: none;
  border-color: #FFC107;
  box-shadow: 0 0 0 3px rgba(255, 193, 7, 0.15);
  background: rgba(255, 255, 255, 0.95);
  transform: translateY(-1px);
}

.password-input {
  position: relative;
}

.password-toggle {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  padding: 4px;
  border-radius: 4px;
  transition: color 0.3s ease;
}

.password-toggle:hover {
  color: #FFC107;
}

.password-hint {
  font-size: 12px;
  color: #888;
  margin-top: 6px;
  font-style: italic;
}

.code-input-group {
  display: flex;
  gap: 12px;
  align-items: center;
  width: 100%;
  margin: 0;
  justify-content: flex-start;
}

.code-input {
  flex: 1;
}

.code-button {
  padding: 10px 12px;
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  color: #fff;
  border: none;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  min-width: 70px;
  box-shadow: 0 4px 12px rgba(100, 181, 246, 0.25);
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  letter-spacing: 0.5px;
}

.code-button:hover:not(:disabled) {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(100, 181, 246, 0.35);
}

.code-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.agreement {
  display: flex;
  align-items: flex-start;
  font-size: 14px;
  color: #666;
  margin: 25px 0 20px 0;
  position: relative;
  z-index: 2;
  gap: 8px;
}

.agreement-checkbox {
  margin-right: 0;
  transform: scale(1.1);
  margin-top: 2px;
  accent-color: #FFC107;
  flex-shrink: 0;
}

.agreement-label {
  cursor: pointer;
  margin: 0;
  font-weight: 500;
  line-height: 1.5;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  flex: 1;
}

.link-text {
  color: #2E2E2E;
  font-weight: 600;
  cursor: pointer;
  transition: color 0.3s ease;
  font-size: 13px;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
}

.link-text:hover {
  text-decoration: underline;
  color: #FFC107;
}

.error-text {
  color: #e74c3c;
  font-size: 11px;
  margin-top: 2px;
}

.register-button {
  width: 100%;
  padding: 16px 0;
  background: linear-gradient(135deg, #64B5F6 0%, #2196F3 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  font-size: 16px;
  font-weight: 600;
  opacity: 0.95;
  transition: all 0.3s ease;
  margin-top: 25px;
  position: relative;
  z-index: 2;
  box-shadow: 0 4px 12px rgba(100, 181, 246, 0.25);
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  letter-spacing: 0.5px;
}

.register-button:enabled:hover {
  opacity: 1;
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(100, 181, 246, 0.35);
}

.register-button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.login-link {
  margin-top: 20px;
  text-align: center;
  position: relative;
  z-index: 2;
  font-size: 14px;
  color: #666;
  font-family: 'SimSun', '宋体', 'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  font-weight: 500;
  padding: 0 20px;
}

.login-link span {
  margin-right: 6px;
}

.login-link .link-text {
  color: #FFC107;
  font-weight: 600;
  text-decoration: underline;
  transition: all 0.3s ease;
}

.login-link .link-text:hover {
  color: #FF9800;
  text-decoration: none;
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


