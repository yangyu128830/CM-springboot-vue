<template>
  <!-- 保持与导航页一致的布局结构 -->
  <div class="activity-page activity-mobile-container">
    <div class="activity-top-bg">
      <!-- 顶部栏 -->
      <header class="activity-header">
        <button class="exit-btn" @click="goBack" title="退出">退出</button>
        <span class="header-title">小飞社区导航</span>
        <!-- "我的服务"按钮 -->
        <button class="my-join-btn" @click="goToMyServices" title="我的服务">我的服务</button>
      </header>
      
      <!-- 艺术字标题和logo -->
      <div class="activity-art-title-row">
        <h1 class="activity-art-title">解决社区问题</h1>
        <img src="@/assets/logo.jpg" alt="社区logo" class="activity-logo-title" />
      </div>
    </div>

    <!-- 问题反馈表单 -->
    <section class="activity-list">
      <div class="problem-form-container">
        <!-- 问题类型选择 -->
        <div class="form-group">
          <label class="form-label">问题类型</label>
          <select class="form-select" v-model="formData.type">
            <option value="">请选择问题类型</option>
            <option value="environment">环境卫生</option>
            <option value="facility">公共设施</option>
            <option value="noise">噪音干扰</option>
            <option value="security">安全问题</option>
          </select>
        </div>

        <!-- 问题描述 -->
        <div class="form-group">
          <label class="form-label">问题描述</label>
          <textarea 
            class="form-textarea" 
            placeholder="请详细描述您遇到的问题..."
            rows="4"
            v-model="formData.description"
          ></textarea>
        </div>

        <!-- 上传图片区域 -->
        <div class="form-group">
          <label class="form-label">上传图片（可选）</label>
          <div class="upload-area" @click="triggerFileInput" @drop="handleDrop" @dragover.prevent @dragenter.prevent>
            <input 
              type="file" 
              ref="fileInput" 
              accept="image/*" 
              multiple 
              @change="handleFileSelect" 
              style="display: none;"
            />
            <div v-if="selectedFiles.length === 0" class="upload-placeholder">
              <div class="upload-icon">+</div>
              <div class="upload-text">点击上传图片或拖拽图片到此处</div>
            </div>
            <div v-else class="image-preview-container">
              <div 
                v-for="(file, index) in selectedFiles" 
                :key="index" 
                class="image-preview-item"
              >
                <img :src="file.preview" :alt="file.name" class="preview-image" />
                <button 
                  type="button" 
                  class="remove-image-btn" 
                  @click.stop="removeImage(index)"
                  title="删除图片"
                >
                  ×
                </button>
              </div>
              <div v-if="selectedFiles.length < 5" class="add-more-images" @click="triggerFileInput">
                <div class="upload-icon">+</div>
                <div class="upload-text">添加更多</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 联系人 -->
        <div class="form-group">
          <label class="form-label">联系人</label>
          <input 
            type="text" 
            class="form-input" 
            placeholder="请输入联系人姓名"
            v-model="formData.contactPerson"
          >
        </div>

        <!-- 联系方式 -->
        <div class="form-group">
          <label class="form-label">联系方式</label>
          <input 
            type="text" 
            class="form-input" 
            placeholder="手机号或微信"
            v-model="formData.contact"
          >
        </div>
      </div>
    </section>

    <!-- 底部提交按钮 -->
    <button class="activity-bottom-btn" @click="submitFeedback" title="提交">提交问题反馈</button>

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

<script setup>
import { useRouter } from 'vue-router';
import { ref } from 'vue';

const router = useRouter();
const fileInput = ref(null);

const formData = ref({
  type: '',
  description: '',
  contactPerson: '',
  contact: ''
});

const selectedFiles = ref([]);

// 弹窗状态
const showModal = ref(false);
const modalTitle = ref('');
const modalMessage = ref('');

const goBack = () => {
  router.push('/ServiceRequest');
};

const goToMyServices = () => {
  router.push('/myservice');
};

const triggerFileInput = () => {
  fileInput.value.click();
};

const handleFileSelect = (event) => {
  const files = Array.from(event.target.files);
  addFiles(files);
};

const handleDrop = (event) => {
  event.preventDefault();
  const files = Array.from(event.dataTransfer.files);
  addFiles(files);
};

const addFiles = (files) => {
  files.forEach(file => {
    if (file.type.startsWith('image/') && selectedFiles.value.length < 5) {
      const reader = new FileReader();
      reader.onload = (e) => {
        selectedFiles.value.push({
          file: file,
          name: file.name,
          preview: e.target.result,
          size: file.size
        });
      };
      reader.readAsDataURL(file);
    }
  });
};

const removeImage = (index) => {
  selectedFiles.value.splice(index, 1);
};

const submitFeedback = async () => {
  // 验证表单
  if (!formData.value.type) {
    showCustomAlert('提示', '请选择问题类型');
    return;
  }
  if (!formData.value.description.trim()) {
    showCustomAlert('提示', '请填写问题描述');
    return;
  }
  if (!formData.value.contactPerson.trim()) {
    showCustomAlert('提示', '请填写联系人');
    return;
  }
  if (!formData.value.contact.trim()) {
    showCustomAlert('提示', '请填写联系方式');
    return;
  }

  try {
    // 创建FormData对象
    const formDataToSend = new FormData();
    formDataToSend.append('type', formData.value.type);
    formDataToSend.append('description', formData.value.description);
    formDataToSend.append('contactPerson', formData.value.contactPerson);
    formDataToSend.append('contact', formData.value.contact);
    
    // 添加图片文件
    selectedFiles.value.forEach((fileObj, index) => {
      formDataToSend.append(`images`, fileObj.file);
    });

    // 发送请求
    const token = localStorage.getItem('token');
    const response = await fetch('/api/problem/feedback', {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${token}`
      },
      body: formDataToSend
    });

    const result = await response.json();
    console.log('反馈接口响应:', result); // <--- 新增这一行
    
    if (result.code === 0) {
      showCustomAlert('成功', '问题反馈提交成功！');
      router.push('/feedback-success');
    } else {
      showCustomAlert('提交失败', result.msg || '未知错误');
    }
  } catch (error) {
    console.error('提交失败:', error);
    showCustomAlert('错误', '提交失败，请检查网络连接');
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
</script>

<style scoped>
/* 基础样式保持不变 */
.activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  padding-bottom: 32px;
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow-y: auto;
  scrollbar-width: thin;
  scrollbar-color: transparent transparent;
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
  padding-bottom: 16px;
  position: sticky;
  top: 0;
  z-index: 100;
  position: relative; 
}

.activity-header {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 52px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 248, 225, 0.9) 100%);
  backdrop-filter: blur(10px);
  border-bottom: 2px solid rgba(255, 224, 163, 0.5);
  padding: 0 16px;
  position: relative;
  box-shadow: 0 2px 12px rgba(255, 167, 38, 0.1);
  gap: 12px;
}

.header-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--primary);
  letter-spacing: 1.5px;
  flex: 2;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
  text-shadow: 0 1px 2px rgba(255, 167, 38, 0.2);
  position: relative;
  z-index: 10;
  min-width: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.back-btn, .my-join-btn {
  background: none;
  border: none;
  color: var(--primary);
  font-size: 16px;
  cursor: pointer;
  padding: 6px 12px;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 10;
  white-space: nowrap;
  width: auto;
  min-width: 64px;
  font-weight: 600;
  letter-spacing: 0.5px;
  position: relative;
  overflow: hidden;
}

.back-btn::before, .my-join-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 167, 38, 0.1), transparent);
  transition: left 0.5s ease;
}

.back-btn:hover::before, .my-join-btn:hover::before {
  left: 100%;
}

.exit-btn {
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
  flex-shrink: 0;
  flex: 0 0 auto;
}

.my-join-btn {
  text-align: right;
  padding-left: 14px;
  flex: 0 0 auto;
  flex-shrink: 0;
}

.exit-btn:hover {
  background: var(--primary-light);
  transform: scale(1.08);
}

.exit-btn:active {
  transform: scale(0.95);
}

.back-btn:hover, .my-join-btn:hover {
  background: rgba(255, 167, 38, 0.1);
  color: #ff8f00;
  transform: translateY(-1px);
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.2);
}

.back-btn:active, .my-join-btn:active {
  transform: translateY(0);
}

.activity-list {
  flex: 1;
  overflow-y: auto;
}

.activity-art-title-row {
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 24px 0 20px;
  padding: 20px 16px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.8) 0%, rgba(255, 248, 225, 0.9) 100%);
  backdrop-filter: blur(15px);
  border-radius: 20px;
  box-shadow: 0 6px 24px rgba(255, 167, 38, 0.15);
  border: 1px solid rgba(255, 224, 163, 0.3);
  position: relative;
  overflow: hidden;
}

.activity-art-title-row::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.03) 0%, rgba(255, 193, 7, 0.08) 100%);
  z-index: 1;
}

.activity-art-title {
  text-align: center;
  font-family: 'STXingkai', '华文行楷', cursive;
  font-size: 32px;
  font-weight: bold;
  color: var(--primary);
  text-shadow: 0 3px 12px rgba(255, 167, 38, 0.4);
  letter-spacing: 3px;
  margin-right: 12px;
  line-height: 1.2;
  position: relative;
  z-index: 2;
  filter: drop-shadow(0 2px 4px rgba(255, 167, 38, 0.2));
}

.activity-logo-title {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 4px 16px rgba(255, 167, 38, 0.3);
  margin-left: 4px;
  border: 3px solid rgba(255, 255, 255, 0.8);
  position: relative;
  z-index: 2;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.activity-logo-title:hover {
  transform: scale(1.05);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.4);
}



.problem-form-container {
  padding: 0 20px;
  margin-top: 0px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 为表单组添加交错动画 */
.form-group:nth-child(1) { animation: slideInLeft 0.5s ease-out 0.1s both; }
.form-group:nth-child(2) { animation: slideInLeft 0.5s ease-out 0.2s both; }
.form-group:nth-child(3) { animation: slideInLeft 0.5s ease-out 0.3s both; }
.form-group:nth-child(4) { animation: slideInRight 0.5s ease-out 0.4s both; }
.form-group:nth-child(5) { animation: slideInRight 0.5s ease-out 0.5s both; }

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes slideInRight {
  from {
    opacity: 0;
    transform: translateX(50px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 2px;
}

.form-label {
  font-size: 15px;
  color: #2c3e50;
  font-weight: 600;
  letter-spacing: 0.5px;
  margin-bottom: 4px;
  transition: color 0.3s ease;
}

.form-select, .form-input, .form-textarea {
  width: 100%;
  padding: 14px 18px;
  border: 2px solid #FFE0A3;
  border-radius: 16px;
  font-size: 15px;
  font-family: inherit;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.08);
}

.form-textarea {
  resize: none;
  min-height: 120px;
  line-height: 1.5;
}

.form-select:focus, .form-input:focus, .form-textarea:focus {
  outline: none;
  border-color: var(--primary);
  box-shadow: 0 4px 16px rgba(255, 167, 38, 0.15);
  background: rgba(255, 255, 255, 0.95);
  transform: translateY(-1px);
}

.form-select:hover, .form-input:hover, .form-textarea:hover {
  border-color: var(--primary);
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.12);
}

.form-select {
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M6 8l4 4 4-4'/%3e%3c/svg%3e");
  background-position: right 12px center;
  background-repeat: no-repeat;
  background-size: 20px;
  padding-right: 44px;
  cursor: pointer;
  appearance: none;
}

.form-select:focus {
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%23ff6f00' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M6 8l4 4 4-4'/%3e%3c/svg%3e");
}

.upload-area {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  min-height: 140px;
  width: 100%;
  border: 2px dashed #FFE0A3;
  border-radius: 20px;
  cursor: pointer;
  background: linear-gradient(135deg, rgba(255, 248, 225, 0.8) 0%, rgba(255, 243, 224, 0.6) 100%);
  backdrop-filter: blur(10px);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  animation: pulseGlow 2s ease-in-out infinite alternate;
}

@keyframes pulseGlow {
  0% {
    box-shadow: 0 4px 16px rgba(255, 167, 38, 0.1);
  }
  100% {
    box-shadow: 0 8px 24px rgba(255, 167, 38, 0.2);
  }
}

.upload-area::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02) 0%, rgba(255, 193, 7, 0.05) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 1;
}

.upload-area:hover::before {
  opacity: 1;
}
.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  position: relative;
  z-index: 2;
}

.upload-icon {
  font-size: 36px;
  color: var(--primary);
  margin-bottom: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  filter: drop-shadow(0 2px 4px rgba(255, 167, 38, 0.2));
}

.upload-text {
  color: #666;
  font-size: 14px;
  text-align: center;
  font-weight: 500;
  letter-spacing: 0.5px;
  transition: color 0.3s ease;
}

.upload-area:hover .upload-icon {
  transform: scale(1.1) translateY(-2px);
  color: #ff8f00;
}

.upload-area:hover .upload-text {
  color: #333;
}

.upload-area:hover {
  border-color: var(--primary);
  box-shadow: 0 8px 24px rgba(255, 167, 38, 0.15);
  transform: translateY(-1px);
}

/* 图片预览容器样式 */
.image-preview-container {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  width: 100%;
  padding: 12px;
  box-sizing: border-box;
  position: relative;
  z-index: 2;
}

.image-preview-item {
  position: relative;
  width: calc(50% - 6px);
  aspect-ratio: 1;
  border-radius: 16px;
  overflow: hidden;
  border: 2px solid #FFE0A3;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.1);
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.3s ease;
}

.image-preview-item:hover .preview-image {
  transform: scale(1.05);
}

.image-preview-item:hover {
  border-color: var(--primary);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.15);
  transform: translateY(-2px);
}

.remove-image-btn {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 24px;
  height: 24px;
  background: rgba(255, 0, 0, 0.9);
  color: white;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: bold;
  z-index: 10;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 2px 8px rgba(255, 0, 0, 0.3);
}

.remove-image-btn:hover {
  background: rgba(255, 0, 0, 1);
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(255, 0, 0, 0.4);
}

.add-more-images {
  width: calc(50% - 6px);
  aspect-ratio: 1;
  border: 2px dashed #FFE0A3;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  background: linear-gradient(135deg, rgba(255, 248, 225, 0.8) 0%, rgba(255, 243, 224, 0.6) 100%);
  backdrop-filter: blur(10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.08);
  position: relative;
  overflow: hidden;
}

.add-more-images::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.02) 0%, rgba(255, 193, 7, 0.05) 100%);
  opacity: 0;
  transition: opacity 0.3s ease;
}

.add-more-images:hover::before {
  opacity: 1;
}

.add-more-images:hover {
  border-color: var(--primary);
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.05) 0%, rgba(255, 193, 7, 0.1) 100%);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.15);
  transform: translateY(-2px);
}

.add-more-images .upload-icon {
  font-size: 28px;
  margin-bottom: 6px;
  color: var(--primary);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  filter: drop-shadow(0 2px 4px rgba(255, 167, 38, 0.2));
  position: relative;
  z-index: 1;
}

.add-more-images .upload-text {
  font-size: 12px;
  margin: 0;
  color: #666;
  font-weight: 500;
  letter-spacing: 0.5px;
  transition: color 0.3s ease;
  position: relative;
  z-index: 1;
}

.add-more-images:hover .upload-icon {
  transform: scale(1.1) translateY(-1px);
  color: #ff8f00;
}

.add-more-images:hover .upload-text {
  color: #333;
}

/* 核心修复：确保按钮居中 */
.activity-bottom-btn {
  display: block; /* 关键：块级元素才能通过margin: auto居中 */
  width: 90%;
  max-width: 350px;
  margin: 30px auto 0; /* auto实现水平居中 */
  background: linear-gradient(135deg, var(--primary) 0%, #ff8f00 50%, var(--primary) 100%);
  color: white;
  border: none;
  padding: 16px 0;
  border-radius: 28px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.4);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
  letter-spacing: 1px;
}

.activity-bottom-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.6s ease;
}

.activity-bottom-btn:hover::before {
  left: 100%;
}

.activity-bottom-btn:hover {
  background: linear-gradient(135deg, #ff8f00 0%, var(--primary) 50%, #ff8f00 100%);
  box-shadow: 0 8px 28px rgba(255, 167, 38, 0.5);
  transform: translateY(-2px);
}

.activity-bottom-btn:active {
  transform: translateY(0);
  box-shadow: 0 4px 16px rgba(255, 167, 38, 0.3);
}



/* 自定义弹窗样式 */
.modal-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.4) 0%, rgba(255, 167, 38, 0.1) 100%);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  border-radius: 32px;
  max-width: 393px;
  max-height: 852px;
  margin: 0 auto;
  box-sizing: border-box;
  overflow: hidden;
  animation: modalFadeIn 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    backdrop-filter: blur(0px);
  }
  to {
    opacity: 1;
    backdrop-filter: blur(8px);
  }
}

.modal-content {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98) 0%, rgba(255, 248, 225, 0.95) 100%);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  width: 85%;
  max-width: 340px;
  max-height: 250px;
  overflow-y: auto;
  box-shadow: 0 20px 60px rgba(255, 167, 38, 0.2), 0 8px 24px rgba(0, 0, 0, 0.1);
  animation: modalSlideIn 0.5s cubic-bezier(0.34, 1.56, 0.64, 1);
  margin: 0 auto;
  border: 1px solid rgba(255, 224, 163, 0.3);
  position: relative;
  overflow: hidden;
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
  padding: 16px 24px;
  border-bottom: 2px solid rgba(255, 224, 163, 0.3);
  background: linear-gradient(135deg, rgba(255, 248, 225, 0.9) 0%, rgba(255, 238, 199, 0.8) 100%);
  position: relative;
}

.modal-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.05) 0%, rgba(255, 193, 7, 0.08) 100%);
  z-index: 1;
}

.modal-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary);
  margin: 0;
  flex: 1;
  letter-spacing: 1px;
  position: relative;
  z-index: 2;
  text-shadow: 0 1px 2px rgba(255, 167, 38, 0.2);
}

.modal-close {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.8) 0%, rgba(255, 248, 225, 0.6) 100%);
  border: 2px solid rgba(255, 224, 163, 0.5);
  font-size: 20px;
  color: var(--primary);
  cursor: pointer;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 2;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.1);
}

.modal-close:hover {
  background: linear-gradient(135deg, var(--primary) 0%, #ff8f00 100%);
  color: white;
  transform: scale(1.1) rotate(90deg);
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.3);
}

.modal-body {
  padding: 20px 24px;
  max-height: 120px;
  overflow-y: auto;
  position: relative;
  z-index: 2;
}

.modal-message {
  font-size: 15px;
  line-height: 1.6;
  color: #2c3e50;
  white-space: pre-line;
  word-wrap: break-word;
  text-align: center;
  font-weight: 500;
  letter-spacing: 0.5px;
}

.modal-footer {
  padding: 16px 24px;
  border-top: 2px solid rgba(255, 224, 163, 0.3);
  display: flex;
  justify-content: flex-end;
  background: linear-gradient(135deg, rgba(255, 248, 225, 0.9) 0%, rgba(255, 238, 199, 0.8) 100%);
  position: relative;
}

.modal-footer::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 167, 38, 0.03) 0%, rgba(255, 193, 7, 0.06) 100%);
  z-index: 1;
}

.modal-btn {
  background: linear-gradient(135deg, var(--primary) 0%, #ff8f00 100%);
  color: #fff;
  border: none;
  border-radius: 16px;
  padding: 10px 24px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  z-index: 2;
  box-shadow: 0 4px 12px rgba(255, 167, 38, 0.3);
  letter-spacing: 1px;
  overflow: hidden;
}

.modal-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.modal-btn:hover::before {
  left: 100%;
}

.modal-btn:hover {
  background: linear-gradient(135deg, #ff8f00 0%, var(--primary) 100%);
  box-shadow: 0 6px 16px rgba(255, 167, 38, 0.4);
  transform: translateY(-1px);
}

.modal-btn:active {
  transform: translateY(0);
}
</style>


