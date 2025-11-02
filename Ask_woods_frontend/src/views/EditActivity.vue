<template>
    <div class="edit-activity-page activity-mobile-container">
      <div class="edit-activity-top-bg">
        <header class="edit-activity-header">
          <button class="back-btn" @click="goBack">返回</button>
          <span class="header-title">修改活动</span>
          <button class="save-btn" @click="saveActivity">保存</button>
        </header>
      </div>
      
      <div class="edit-activity-content">
        <form @submit.prevent="saveActivity" class="edit-form">
          <!-- 活动标题 -->
          <div class="form-group">
            <label class="form-label">活动标题 *</label>
            <input 
              v-model="form.title" 
              type="text" 
              class="form-input" 
              placeholder="请输入活动标题"
              required
            />
          </div>

          <!-- 活动开始时间 -->
          <div class="form-group">
            <label class="form-label">活动开始时间 *</label>
            <input 
              v-model="form.start_time" 
              type="datetime-local" 
              class="form-input" 
              required
            />
          </div>

          <!-- 活动结束时间 -->
          <div class="form-group">
            <label class="form-label">活动结束时间</label>
            <input 
              v-model="form.end_time" 
              type="datetime-local" 
              class="form-input" 
            />
          </div>

          <!-- 活动地点 -->
          <div class="form-group">
            <label class="form-label">活动地点 *</label>
            <input 
              v-model="form.location" 
              type="text" 
              class="form-input" 
              placeholder="请输入活动地点"
              required
            />
          </div>

          <!-- 最大参与人数 -->
          <div class="form-group">
            <label class="form-label">最大参与人数 *</label>
            <input 
              v-model="form.max_participants" 
              type="number" 
              class="form-input" 
              placeholder="请输入最大参与人数"
              min="1"
              required
            />
          </div>

          <!-- 活动状态 -->
          <div class="form-group">
            <label class="form-label">活动状态</label>
            <div class="radio-group">
              <label class="radio-label">
                <input 
                  type="radio" 
                  v-model="form.status" 
                  :value="1" 
                  class="radio-input"
                />
                <span>正常</span>
              </label>
              <label class="radio-label">
                <input 
                  type="radio" 
                  v-model="form.status" 
                  :value="0" 
                  class="radio-input"
                />
                <span>已取消</span>
              </label>
            </div>
          </div>

          <!-- 活动简介 -->
          <div class="form-group">
            <label class="form-label">活动简介 *</label>
            <textarea 
              v-model="form.description" 
              class="form-textarea" 
              placeholder="请输入活动简介"
              rows="4"
              required
            ></textarea>
          </div>
  
          <!-- 操作按钮 -->
          <div class="form-actions">
            <button type="button" class="cancel-btn" @click="goBack">取消</button>
            <button type="submit" class="submit-btn" :disabled="loading">
              {{ loading ? '保存中...' : '保存活动' }}
            </button>
          </div>
        </form>
      </div>
      
      <!-- 成功提示框 -->
      <div v-if="showSuccessMessage" class="message success-message">
        {{ messageText }}
      </div>
      
      <!-- 错误提示框 -->
      <div v-if="showErrorMessage" class="message error-message">
        {{ messageText }}
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import { useRoute, useRouter } from 'vue-router'
  import axios from 'axios'
  import { ElMessage } from 'element-plus'
  
  const route = useRoute()
  const router = useRouter()
  const loading = ref(false)
const showSuccessMessage = ref(false)
const showErrorMessage = ref(false)
const messageText = ref('')
  
  const form = ref({
    title: '',
    description: '',
    location: '',
    start_time: '',
    end_time: '',
    max_participants: 20,
    current_participants: 0,
    status: 1
  })
  
  onMounted(async () => {
    const id = route.params.id
    try {
      const res = await axios.get(`/api/activities/${id}`)
      if (res.data && res.data.data) {
        const data = res.data.data
        form.value = {
          title: data.title || '',
          description: data.description || '',
          location: data.location || '',
          start_time: formatDateTimeForInput(data.start_time || data.startTime || ''),
          end_time: formatDateTimeForInput(data.end_time || data.endTime || ''),
          max_participants: data.max_participants || data.maxParticipants || 20,
          current_participants: data.current_participants || data.currentParticipants || 0,
          status: data.status || 1
        }
      }
    } catch (error) {
      console.error('获取活动详情失败:', error)
      ElMessage.error('获取活动详情失败')
    }
  })
  
  function formatDateTimeForInput(dateTimeStr) {
    if (!dateTimeStr) return ''
    const date = new Date(dateTimeStr)
    return date.toISOString().slice(0, 16)
  }
  
  async function saveActivity() {
    if (loading.value) return
    
    loading.value = true
    try {
      const id = route.params.id
      // 处理日期格式
      let startTime;
      let endTime;
      try {
        startTime = new Date(form.value.start_time);
        if (isNaN(startTime.getTime())) {
          throw new Error('Invalid start time');
        }
      } catch (error) {
        console.error('日期格式错误:', form.value.start_time);
        messageText.value = '开始时间格式错误，请检查'
        showErrorMessage.value = true
        setTimeout(() => {
          showErrorMessage.value = false
        }, 2000)
        return
      }

      if (form.value.end_time) {
        try {
          endTime = new Date(form.value.end_time);
          if (isNaN(endTime.getTime())) {
            throw new Error('Invalid end time');
          }
        } catch (error) {
          console.error('日期格式错误:', form.value.end_time);
          messageText.value = '结束时间格式错误，请检查'
          showErrorMessage.value = true
          setTimeout(() => {
            showErrorMessage.value = false
          }, 2000)
          return
        }
      }
      
      const updateData = {
        title: form.value.title,
        description: form.value.description,
        startTime: startTime,
        endTime: endTime || null,
        location: form.value.location,
        maxParticipants: parseInt(form.value.max_participants),
        status: parseInt(form.value.status)
      }
      
      console.log('发送的更新数据:', updateData)
      const response = await axios.put(`/api/activities/${id}`, updateData)
      console.log('服务器响应:', response.data)
      messageText.value = '活动修改成功'
      showSuccessMessage.value = true
      setTimeout(() => {
        showSuccessMessage.value = false
        router.push(`/activity-detail/${id}`)
      }, 1500)
    } catch (error) {
      console.error('修改活动失败:', error)
      messageText.value = '修改活动失败，请重试'
      showErrorMessage.value = true
      setTimeout(() => {
        showErrorMessage.value = false
      }, 2000)
    } finally {
      loading.value = false
    }
  }
  
  function goBack() {
    router.push(`/activity-detail/${route.params.id}`)
  }
  </script>
  
  <style scoped>
.edit-activity-page.activity-mobile-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  font-family: 'PingFang SC', 'Microsoft YaHei', Arial, sans-serif;
  overflow: hidden;
  position: relative;
  display: flex;
  flex-direction: column;
  border: 1px solid rgba(255, 193, 7, 0.15);
  backdrop-filter: blur(15px);
}

.edit-activity-top-bg {
  flex-shrink: 0;
  background: linear-gradient(135deg, #fff 0%, #fff8e1 100%);
  border-bottom: 2px solid #FFE0A3;
  box-shadow: 0 2px 8px rgba(255, 167, 38, 0.1);
  padding-bottom: 16px;
}

.edit-activity-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 64px;
  padding: 0 24px;
  position: relative;
}

.back-btn {
  position: relative;
  background: rgba(255, 248, 225, 0.9);
  color: #333;
  border: 1px solid rgba(255, 193, 7, 0.2);
  border-radius: 12px;
  padding: 10px 18px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(20px);
  box-shadow: 0 3px 12px rgba(255, 193, 7, 0.15);
  min-width: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.back-btn:hover {
  background: rgba(255, 248, 225, 1);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.25);
}

.back-btn:active {
  transform: translateY(0);
  box-shadow: 0 3px 12px rgba(255, 193, 7, 0.15);
}

.save-btn {
  background: linear-gradient(90deg, #FFA726 0%, #FFB74D 100%);
  color: #fff;
  border: none;
  border-radius: 12px;
  padding: 10px 18px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.25);
  min-width: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.save-btn:hover {
  background: linear-gradient(90deg, #FF9800 0%, #FFA726 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.35);
}

.save-btn:active {
  transform: translateY(0);
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.25);
}

.header-title {
  font-size: 22px;
  font-weight: bold;
  color: #FFA726;
  letter-spacing: 2px;
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  text-shadow: 0 1px 2px rgba(255, 167, 38, 0.2);
}

.edit-activity-content {
  flex: 1;
  padding: 0 20px;
  overflow-y: auto;
  background: transparent;
  /* 隐藏滚动条 */
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE and Edge */
}

/* Webkit浏览器隐藏滚动条 */
.edit-activity-content::-webkit-scrollbar {
  display: none;
}

.edit-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px 0 32px 0;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  border: 1px solid rgba(255, 224, 163, 0.3);
  box-shadow: 0 4px 16px rgba(255, 167, 38, 0.08);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.form-group:hover {
  border-color: rgba(255, 167, 38, 0.4);
  box-shadow: 0 6px 24px rgba(255, 167, 38, 0.12);
  transform: translateY(-2px);
  background: rgba(255, 255, 255, 0.95);
}

.form-group:focus-within {
  border-color: #FFA726;
  box-shadow: 0 0 0 3px rgba(255, 167, 38, 0.15);
  background: rgba(255, 255, 255, 1);
}

.form-input, .form-select, .form-textarea {
  padding: 16px;
  border: 2px solid rgba(224, 224, 224, 0.6);
  border-radius: 12px;
  font-size: 16px;
  background: rgba(255, 255, 255, 0.8);
  transition: all 0.3s ease;
  box-sizing: border-box;
  width: 100%;
  color: #333;
  font-family: inherit;
}

.form-input:focus, .form-select:focus, .form-textarea:focus {
  outline: none;
  border-color: #FFA726;
  box-shadow: 0 0 0 3px rgba(255, 167, 38, 0.15);
  transform: translateY(-1px);
  background: rgba(255, 255, 255, 1);
}

.form-input:hover, .form-select:hover, .form-textarea:hover {
  border-color: rgba(255, 183, 77, 0.6);
  background: rgba(255, 255, 255, 0.9);
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
  font-family: inherit;
  line-height: 1.6;
}

.form-label {
  font-size: 17px;
  font-weight: 600;
  color: #333;
  margin-bottom: 4px;
  display: flex;
  align-items: center;
  gap: 8px;
  padding-left: 4px;
}

.form-label::before {
  content: '';
  width: 6px;
  height: 6px;
  background: linear-gradient(135deg, #FFA726, #FFB74D);
  border-radius: 50%;
  opacity: 0.8;
  flex-shrink: 0;
}

.cover-upload {
  display: flex;
  flex-direction: column;
  gap: 16px;
  align-items: center;
  padding: 24px;
  border: 2px dashed rgba(255, 167, 38, 0.3);
  border-radius: 16px;
  background: rgba(255, 248, 225, 0.5);
  transition: all 0.3s ease;
  position: relative;
}

.cover-upload:hover {
  border-color: rgba(255, 167, 38, 0.6);
  background: rgba(255, 248, 225, 0.8);
  transform: translateY(-2px);
}

.cover-preview {
  width: 240px;
  height: 140px;
  object-fit: cover;
  border-radius: 12px;
  border: 3px solid rgba(255, 167, 38, 0.2);
  box-shadow: 0 4px 16px rgba(255, 167, 38, 0.15);
  transition: all 0.3s ease;
}

.cover-preview:hover {
  transform: scale(1.03);
  box-shadow: 0 6px 24px rgba(255, 167, 38, 0.25);
  border-color: rgba(255, 167, 38, 0.4);
}

.cover-placeholder {
  width: 240px;
  height: 140px;
  border: 2px dashed rgba(255, 167, 38, 0.4);
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #FFA726;
  font-size: 15px;
  background: rgba(255, 248, 225, 0.6);
  transition: all 0.3s ease;
  gap: 12px;
  font-weight: 500;
}

.cover-placeholder::before {
  content: '📷';
  font-size: 32px;
  opacity: 0.7;
}

.cover-placeholder:hover {
  border-color: rgba(255, 167, 38, 0.7);
  background: rgba(255, 248, 225, 0.9);
  color: #FF9800;
  transform: translateY(-2px);
}

.cover-input {
  display: none;
}

.upload-btn {
  background: linear-gradient(135deg, #FFA726 0%, #FFB74D 100%);
  color: white;
  border: none;
  border-radius: 10px;
  padding: 12px 24px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.25);
  min-width: 120px;
}

.upload-btn:hover {
  background: linear-gradient(135deg, #FF9800 0%, #FFA726 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.35);
}

.upload-btn:active {
  transform: translateY(0);
}

.radio-group {
  display: flex;
  gap: 20px;
  align-items: center;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 8px 16px;
  border-radius: 10px;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.6);
  border: 2px solid transparent;
}

.radio-label:hover {
  background: rgba(255, 248, 225, 0.8);
  border-color: rgba(255, 167, 38, 0.3);
}

.radio-input {
  width: 18px;
  height: 18px;
  accent-color: #FFA726;
  cursor: pointer;
}

.radio-label span {
  font-size: 15px;
  font-weight: 500;
  color: #333;
}

/* 底部操作按钮样式 */
.form-actions {
  display: flex;
  gap: 16px;
  margin-top: 32px;
  padding: 24px 20px 32px 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 16px;
  border: 1px solid rgba(255, 224, 163, 0.3);
  box-shadow: 0 4px 16px rgba(255, 167, 38, 0.08);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.form-actions:hover {
  border-color: rgba(255, 167, 38, 0.4);
  box-shadow: 0 6px 24px rgba(255, 167, 38, 0.12);
  background: rgba(255, 255, 255, 0.95);
}

.cancel-btn, .submit-btn {
  flex: 1;
  height: 52px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 3px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.cancel-btn {
  background: rgba(245, 245, 245, 0.8);
  color: #666;
  border: 2px solid rgba(224, 224, 224, 0.6);
}

.cancel-btn:hover {
  background: rgba(224, 224, 224, 0.9);
  color: #333;
  border-color: rgba(255, 167, 38, 0.4);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.15);
}

.cancel-btn:active {
  transform: translateY(0);
}

.submit-btn {
  background: linear-gradient(135deg, #FFA726 0%, #FFB74D 100%);
  color: white;
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.25);
}

.submit-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #FF9800 0%, #FFA726 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 167, 38, 0.35);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
  box-shadow: 0 3px 12px rgba(255, 167, 38, 0.25);
}

.submit-btn:disabled {
  background: linear-gradient(135deg, #ccc 0%, #ddd 100%);
  cursor: not-allowed;
  transform: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  opacity: 0.6;
}

/* 按钮图标 */
.cancel-btn::before {
  content: '✕';
  font-size: 18px;
  font-weight: bold;
}

.submit-btn::before {
  content: '✓';
  font-size: 18px;
  font-weight: bold;
}

/* 成功和错误消息样式 */
.message {
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  padding: 16px 24px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  z-index: 1000;
  animation: messageSlideIn 0.4s ease-out;
  box-shadow: 0 6px 24px rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
  max-width: 320px;
  width: 90%;
  text-align: center;
}

.success-message {
  background: linear-gradient(135deg, #4CAF50 0%, #66BB6A 100%);
  color: white;
  border: 2px solid rgba(76, 175, 80, 0.3);
}

.error-message {
  background: linear-gradient(135deg, #F44336 0%, #EF5350 100%);
  color: white;
  border: 2px solid rgba(244, 67, 54, 0.3);
}

@keyframes messageSlideIn {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

/* 加载状态 */
.loading {
  opacity: 0.7;
  pointer-events: none;
}

.loading .form-input,
.loading .form-select,
.loading .form-textarea {
  background: rgba(245, 245, 245, 0.8);
}

/* 响应式设计 */
@media (max-width: 400px) {
  .edit-activity-page.activity-mobile-container {
    width: 100%;
    border-radius: 0;
  }
  
  .edit-activity-content {
    padding: 0 16px;
  }
  
  .form-group {
    padding: 16px;
  }
  
  .cover-preview,
  .cover-placeholder {
    width: 200px;
    height: 120px;
  }
  
  .header-title {
    font-size: 20px;
  }
}
</style>