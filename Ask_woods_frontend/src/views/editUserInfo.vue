<template>
  <div class="edit-container">
    <!-- 返回按钮 -->
    <button class="back-btn" @click="handleExit" title="返回">
      <i class="mdi mdi-arrow-left"></i>
    </button>
    
    <!-- 头部信息 -->
    <div class="edit-header">
      <div class="edit-title">编辑个人信息</div>
    </div>
    
    <!-- 表单内容 -->
    <div class="edit-content">
      <form class="edit-form" @submit.prevent="handleSave">
        <div class="form-section-card">
          <div class="section-icon">
            <i class="mdi mdi-account-circle"></i>
          </div>
          <div class="form-section-title">基本信息</div>
          
          <div class="avatar-edit-row">
            <label class="avatar-label">头像</label>
            <div class="avatar-upload">
              <img :src="avatarUrl" class="avatar-preview" alt="头像预览" @click="triggerFileInput" />
              <input type="file" ref="fileInput" accept="image/*" @change="onAvatarChange" style="display: none;" />
              <span class="upload-hint">点击头像更换</span>
            </div>
          </div>
          
          <div class="form-group">
            <label>用户名</label>
            <input type="text" v-model="username" placeholder="请输入用户名" />
          </div>
          
          <div class="form-group">
            <label>昵称</label>
            <input type="text" v-model="nickname" placeholder="请输入昵称" />
          </div>
          
          <div class="form-group">
            <label>手机号</label>
            <input type="text" v-model="phone" placeholder="请输入手机号" maxlength="11" />
          </div>
          
          <div class="form-group">
            <label>邮箱</label>
            <input type="email" v-model="email" placeholder="请输入邮箱" />
          </div>
          
          <div class="form-group">
            <label>性别</label>
            <div class="gender-row">
              <label class="radio-label"><input type="radio" value="男" v-model="gender" /> 男</label>
              <label class="radio-label"><input type="radio" value="女" v-model="gender" /> 女</label>
              <label class="radio-label"><input type="radio" value="保密" v-model="gender" /> 保密</label>
            </div>
          </div>
          
          <button type="submit" class="save-btn">保存</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'EditUserInfo',
  data() {
    return {
      avatarUrl: '/src/assets/logo.jpg', // 使用相对路径
      username: '张三',
      nickname: '小飞',
      phone: '',
      email: '',
      gender: '保密',
      createAt: '',
      isSuperAdmin: false,
      password: ''
    }
  },
  mounted() {
    // 组件挂载时读取存储的头像数据
    this.loadUserData();
  },
  methods: {
    loadUserData() {
      // 从localStorage读取用户数据
      const storedAvatar = localStorage.getItem('userAvatar');
      const storedUsername = localStorage.getItem('userUsername');
      const storedNickname = localStorage.getItem('userNickname');
      const storedPhone = localStorage.getItem('userPhone');
      const storedEmail = localStorage.getItem('userEmail');
      const storedGender = localStorage.getItem('userGender');
      const storedCreateAt = localStorage.getItem('userCreateAt');
      const storedIsSuperAdmin = localStorage.getItem('userIsSuperAdmin');
      const storedPassword = localStorage.getItem('userPassword');
      
      if (storedAvatar) {
        this.avatarUrl = storedAvatar;
      }
      if (storedUsername) {
        this.username = storedUsername;
      }
      if (storedNickname) {
        this.nickname = storedNickname;
      }
      if (storedPhone) {
        this.phone = storedPhone;
      }
      if (storedEmail) {
        this.email = storedEmail;
      }
      if (storedGender) {
        this.gender = storedGender;
      }
      if (storedCreateAt) {
        this.createAt = storedCreateAt;
      }
      if (storedIsSuperAdmin !== null) {
        this.isSuperAdmin = storedIsSuperAdmin === 'true' || storedIsSuperAdmin === '1';
      }
      if (storedPassword) {
        this.password = storedPassword;
      }
    },
    triggerFileInput() {
      this.$refs.fileInput.click();
    },
    onAvatarChange(e) {
      const file = e.target.files[0];
      if (file) {
        const reader = new FileReader();
        reader.onload = (ev) => {
          this.avatarUrl = ev.target.result;
          // 立即保存头像到localStorage
          localStorage.setItem('userAvatar', ev.target.result);
        };
        reader.readAsDataURL(file);
      }
    },
    async handleSave() {
      // 保存所有用户数据到localStorage
      const userId = localStorage.getItem('userId');
      const genderMap = { '男': 1, '女': 0, '保密': 2 };
      const createAt = localStorage.getItem('userCreateAt');
      const data = {
        userId,
        username: this.username,
        nickname: this.nickname,
        phone: this.phone,
        email: this.email,
        sex: genderMap[this.gender],
        avatar: this.avatarUrl,
        createAt,
        isSuperAdmin: this.isSuperAdmin,
        password: this.password
      };
      try {
        const token = localStorage.getItem('token');
        const res = await axios.post('/auth/user/update', data, {
          headers: { 'Authorization': 'Bearer ' + token }
        });
        if (res.data.code === 0) {
          // 同步localStorage
          localStorage.setItem('userUsername', this.username);
          localStorage.setItem('userNickname', this.nickname);
          localStorage.setItem('userPhone', this.phone);
          localStorage.setItem('userEmail', this.email);
          localStorage.setItem('userGender', this.gender);
          localStorage.setItem('userAvatar', this.avatarUrl);
          localStorage.setItem('userCreateAt', this.createAt);
          localStorage.setItem('userIsSuperAdmin', this.isSuperAdmin);
          localStorage.setItem('userPassword', this.password);
          alert('保存成功！');
          this.$router.push('/utils');
        } else {
          alert('保存失败：' + res.data.message);
        }
      } catch (e) {
        alert('请求失败，请检查网络或联系管理员');
      }
    },
    handleExit() {
      this.$router.push('/utils');
    }
  }
}
</script>

<style scoped>
.edit-container {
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

.edit-container::-webkit-scrollbar { /* Chrome/Safari */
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

.edit-header {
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

.edit-title {
  font-size: 24px;
  font-weight: 700;
  color: #2E2E2E;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
  letter-spacing: 0.5px;
  position: relative;
}

.edit-title::after {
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

.edit-content {
  flex: 1;
  width: 100%;
  padding: 20px 20px 28px 20px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  scrollbar-width: none;
  -ms-overflow-style: none;
}

.edit-content::-webkit-scrollbar {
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
  font-size: 26px;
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

.avatar-edit-row {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  background: linear-gradient(135deg, rgba(255, 248, 225, 0.6) 0%, rgba(255, 243, 224, 0.4) 100%);
  padding: 16px 18px;
  border-radius: 14px;
  border: 1px solid rgba(255, 193, 7, 0.2);
}

.avatar-label {
  font-size: 15px;
  color: #1976d2;
  font-weight: 600;
  margin-right: 18px;
  min-width: 56px;
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 14px;
}

.avatar-preview {
  width: 68px;
  height: 68px;
  border-radius: 14px;
  object-fit: cover;
  border: 3px solid rgba(255, 193, 7, 0.4);
  background: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 6px 16px rgba(255, 193, 7, 0.2);
}

.avatar-preview:hover {
  transform: scale(1.08);
  box-shadow: 0 8px 24px rgba(255, 193, 7, 0.3);
  border-color: rgba(255, 193, 7, 0.6);
}

.upload-hint {
  font-size: 13px;
  color: #888;
  margin-left: 8px;
  font-weight: 500;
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

.form-group input[type="text"], 
.form-group input[type="email"] {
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

.gender-row {
  display: flex;
  gap: 20px;
  margin-top: 6px;
  justify-content: center;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #222;
  font-weight: 500;
  cursor: pointer;
  padding: 6px 14px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 193, 7, 0.2);
  transition: all 0.3s ease;
}

.radio-label:hover {
  background: rgba(255, 255, 255, 0.9);
  border-color: rgba(255, 193, 7, 0.4);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(255, 193, 7, 0.15);
}

.radio-label input[type="radio"] {
  width: 16px;
  height: 16px;
  accent-color: #FFC107;
}

.save-btn {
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

.save-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.save-btn:hover::before {
  left: 100%;
}

.save-btn:hover {
  background: linear-gradient(135deg, #2196F3 0%, #1976D2 100%);
  transform: translateY(-3px);
  box-shadow: 0 16px 40px rgba(100, 181, 246, 0.4);
}

.save-btn:active {
  transform: translateY(-1px);
}
</style>



