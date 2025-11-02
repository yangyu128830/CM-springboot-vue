<template>
  <div class="profile">
    <div class="profile-container">
      <!-- 顶部个人信息卡片 -->
      <div class="profile-header">
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <img v-if="user && user.avatar" :src="user.avatar" alt="avatar" class="avatar-img" />
            <div v-else class="avatar-placeholder">
              <span class="avatar-initials">{{ initials }}</span>
            </div>
            <div class="avatar-status"></div>
          </div>
        </div>
        <div class="user-info">
          <h1 class="user-name">{{ user?.username || '未知用户' }}</h1>
          <p class="user-id">ID: {{ user?.userId || '-' }}</p>
          <div class="user-badges">
            <span v-if="user?.isSuperAdmin" class="badge badge-admin">超级管理员</span>
            <span class="badge badge-status">在线</span>
          </div>
        </div>
        <div class="header-actions">
          <template v-if="!editMode">
            <button class="btn-secondary" @click="load" :disabled="loading">
              <svg class="btn-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd" />
              </svg>
              {{ loading ? '刷新中...' : '刷新' }}
            </button>
            <button class="btn-primary" @click="startEdit" :disabled="loading">
              <svg class="btn-icon" viewBox="0 0 20 20" fill="currentColor">
                <path d="M13.586 3.586a2 2 0 112.828 2.828l-.793.793-2.828-2.828.793-.793zM11.379 5.793L3 14.172V17h2.828l8.38-8.379-2.83-2.828z" />
              </svg>
              编辑资料
            </button>
          </template>
          <template v-else>
            <button class="btn-secondary" @click="cancelEdit" :disabled="saving">
              <svg class="btn-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4.293 4.293a1 1 0 011.414 0L10 8.586l4.293-4.293a1 1 0 111.414 1.414L11.414 10l4.293 4.293a1 1 0 01-1.414 1.414L10 11.414l-4.293 4.293a1 1 0 01-1.414-1.414L8.586 10 4.293 5.707a1 1 0 010-1.414z" clip-rule="evenodd" />
              </svg>
              取消
            </button>
            <button class="btn-success" @click="save" :disabled="saving">
              <svg class="btn-icon" viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clip-rule="evenodd" />
              </svg>
              {{ saving ? '保存中...' : '保存' }}
            </button>
          </template>
        </div>
      </div>

      <!-- 详细信息网格 -->
      <div class="profile-content">
        <div class="section-title">
          <h2>基本信息</h2>
          <p>管理您的个人资料和账户设置</p>
        </div>
        
        <div class="info-grid">
          <div class="info-card">
            <div class="info-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path d="M2 3a1 1 0 011-1h2.153a1 1 0 01.986.836l.74 4.435a1 1 0 01-.54 1.06l-1.548.773a11.037 11.037 0 006.105 6.105l.774-1.548a1 1 0 011.059-.54l4.435.74a1 1 0 01.836.986V17a1 1 0 01-1 1h-2C7.82 18 2 12.18 2 5V3z" />
              </svg>
            </div>
            <div class="info-content">
              <div class="info-label">手机号码</div>
              <div class="info-value" v-if="!editMode">{{ user?.phone || '未设置' }}</div>
              <div class="info-input" v-else>
                <input v-model.trim="form.phone" placeholder="请输入手机号码" class="form-input" />
              </div>
            </div>
          </div>

          <div class="info-card">
            <div class="info-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path d="M2.003 5.884L10 9.882l7.997-3.998A2 2 0 0016 4H4a2 2 0 00-1.997 1.884z" />
                <path d="M18 8.118l-8 4-8-4V14a2 2 0 002 2h12a2 2 0 002-2V8.118z" />
              </svg>
            </div>
            <div class="info-content">
              <div class="info-label">邮箱地址</div>
              <div class="info-value" v-if="!editMode">{{ user?.email || '未设置' }}</div>
              <div class="info-input" v-else>
                <input v-model.trim="form.email" placeholder="请输入邮箱地址" class="form-input" />
              </div>
            </div>
          </div>

          <div class="info-card">
            <div class="info-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M10 9a3 3 0 100-6 3 3 0 000 6zm-7 9a7 7 0 1114 0H3z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="info-content">
              <div class="info-label">昵称</div>
              <div class="info-value" v-if="!editMode">{{ user?.nickname || '未设置' }}</div>
              <div class="info-input" v-else>
                <input v-model.trim="form.nickname" placeholder="请输入昵称" class="form-input" />
              </div>
            </div>
          </div>

          <div class="info-card">
            <div class="info-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M6 6V5a4 4 0 118 0v1c0 .55.45 1 1 1v2a1 1 0 01-1 1H5a1 1 0 01-1-1V7c0-.55.45-1 1-1zM8 5a2 2 0 114 0v1H8V5z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="info-content">
              <div class="info-label">管理权限</div>
              <div class="info-value">
                <span :class="['permission-badge', user?.isSuperAdmin ? 'admin' : 'user']">
                  {{ user?.isSuperAdmin ? '超级管理员' : '普通用户' }}
                </span>
              </div>
            </div>
          </div>

          <div class="info-card">
            <div class="info-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M10 2a4 4 0 00-4 4v1H5a1 1 0 00-.994.89l-1 9A1 1 0 004 18h12a1 1 0 00.994-1.11l-1-9A1 1 0 0015 7h-1V6a4 4 0 00-4-4zM8 6V5a2 2 0 114 0v1H8zm2 6a1 1 0 100-2 1 1 0 000 2z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="info-content">
              <div class="info-label">性别</div>
              <div class="info-value" v-if="!editMode">{{ sexLabel }}</div>
              <div class="info-input" v-else>
                <select v-model="form.sex" class="form-select">
                  <option :value="0">女</option>
                  <option :value="1">男</option>
                  <option :value="2">保密</option>
                </select>
              </div>
            </div>
          </div>

          <div class="info-card avatar-card">
            <div class="info-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4 3a2 2 0 00-2 2v10a2 2 0 002 2h12a2 2 0 002-2V5a2 2 0 00-2-2H4zm12 12H4l4-8 3 6 2-4 3 6z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="info-content">
              <div class="info-label">头像设置</div>
              <div class="info-value" v-if="!editMode">
                <div class="avatar-preview-section">
                  <div class="avatar-mini">
                    <img v-if="user?.avatar" :src="user.avatar" alt="当前头像" class="avatar-mini-img" />
                    <div v-else class="avatar-mini-placeholder">
                      <span>{{ initials }}</span>
                    </div>
                  </div>
                  <span :class="['avatar-status-text', user?.avatar ? 'set' : 'unset']">
                    {{ user?.avatar ? '已设置' : '未设置' }}
                  </span>
                </div>
              </div>
              <div class="info-input" v-else>
                <div class="avatar-upload-section">
                  <div class="avatar-preview-large">
                    <img v-if="avatarPreview || form.avatar" :src="avatarPreview || form.avatar" alt="头像预览" class="avatar-preview-img" @error="handleImageError" />
                    <div v-else class="avatar-preview-placeholder">
                      <svg viewBox="0 0 24 24" fill="currentColor">
                        <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                      </svg>
                      <span>头像预览</span>
                    </div>
                  </div>
                  <div class="avatar-upload-controls">
                    <input 
                      type="file" 
                      ref="avatarInput" 
                      accept="image/*" 
                      @change="handleFileSelect" 
                      class="file-input-hidden"
                    />
                    <button type="button" @click="$refs.avatarInput.click()" class="upload-btn">
                      <svg viewBox="0 0 20 20" fill="currentColor">
                        <path fill-rule="evenodd" d="M3 17a1 1 0 011-1h12a1 1 0 110 2H4a1 1 0 01-1-1zM6.293 6.707a1 1 0 010-1.414l3-3a1 1 0 011.414 0l3 3a1 1 0 01-1.414 1.414L11 5.414V13a1 1 0 11-2 0V5.414L7.707 6.707a1 1 0 01-1.414 0z" clip-rule="evenodd" />
                      </svg>
                      选择文件
                    </button>
                    <div class="upload-divider">或</div>
                    <input 
                      v-model.trim="form.avatar" 
                      placeholder="输入图片URL链接" 
                      class="form-input url-input"
                      @input="handleUrlInput"
                    />
                  </div>
                  <div class="upload-tips">
                    <p>• 支持 JPG、PNG、GIF 格式</p>
                    <p>• 建议尺寸 200x200 像素</p>
                    <p>• 文件大小不超过 2MB</p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="section-divider"></div>

        <div class="section-title">
          <h2>时间信息</h2>
          <p>账户的重要时间节点</p>
        </div>

        <div class="time-grid">
          <div class="time-card">
            <div class="time-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M6 2a1 1 0 00-1 1v1H4a2 2 0 00-2 2v10a2 2 0 002 2h12a2 2 0 002-2V6a2 2 0 00-2-2h-1V3a1 1 0 10-2 0v1H7V3a1 1 0 00-1-1zm0 5a1 1 0 000 2h8a1 1 0 100-2H6z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="time-content">
              <div class="time-label">注册时间</div>
              <div class="time-value">{{ formatYMDHM(user?.createdAt || user?.createAt) }}</div>
            </div>
          </div>

          <div class="time-card">
            <div class="time-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M10 18a8 8 0 100-16 8 8 0 000 16zm1-12a1 1 0 10-2 0v4a1 1 0 00.293.707l2.828 2.829a1 1 0 101.415-1.415L11 9.586V6z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="time-content">
              <div class="time-label">最近登录</div>
              <div class="time-value">{{ formatYMDHM(user?.lastLoginTime) }}</div>
            </div>
          </div>

          <div class="time-card">
            <div class="time-icon">
              <svg viewBox="0 0 20 20" fill="currentColor">
                <path fill-rule="evenodd" d="M4 2a1 1 0 011 1v2.101a7.002 7.002 0 0111.601 2.566 1 1 0 11-1.885.666A5.002 5.002 0 005.999 7H9a1 1 0 010 2H4a1 1 0 01-1-1V3a1 1 0 011-1zm.008 9.057a1 1 0 011.276.61A5.002 5.002 0 0014.001 13H11a1 1 0 110-2h5a1 1 0 011 1v5a1 1 0 11-2 0v-2.101a7.002 7.002 0 01-11.601-2.566 1 1 0 01.61-1.276z" clip-rule="evenodd" />
              </svg>
            </div>
            <div class="time-content">
              <div class="time-label">更新时间</div>
              <div class="time-value">{{ formatYMDHM(user?.updatedAt) }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '@/utils/http'
import { getStoredUser, setUser } from '@/utils/auth'

export default {
  name: 'Profile',
  data() {
    return { 
      user: null, 
      loading: false, 
      editMode: false, 
      saving: false, 
      avatarPreview: null,
      form: { email: '', nickname: '', phone: '', sex: 2, avatar: '' } 
    }
  },
  computed: {
    initials() {
      const uname = this.user?.username || localStorage.getItem('username') || 'AD'
      return uname.slice(0,2).toUpperCase()
    },
    sexLabel() {
      const v = this.user?.sex
      if (v === 1 || v === '1' || v === '男') return '男'
      if (v === 0 || v === '0' || v === '女') return '女'
      return '保密'
    }
  },
  async mounted() {
    // 先用本地缓存渲染，提升首屏速度与容错
    const cached = getStoredUser()
    if (cached) this.user = cached
    await this.load()
  },
  methods: {
    async load() {
      this.loading = true
      try {
        // 复用登录页使用的用户信息接口
        const res = await http.get('/auth/user/info')
        const fresh = res?.data?.data || null
        if (fresh) {
          this.user = fresh
          // 写回本地，保持同步
          setUser(fresh)
        }
      } catch (e) {
        // 401错误会被http拦截器自动处理，跳转到登录页
        console.error('获取用户信息失败:', e?.response?.data?.msg || e?.message || '未知错误')
      } finally {
        this.loading = false
      }
    },
    startEdit() {
      if (!this.user) return
      this.form = {
        email: this.user.email || '',
        nickname: this.user.nickname || '',
        phone: this.user.phone || '',
        sex: this.user.sex ?? 2,
        avatar: this.user.avatar || ''
      }
      this.editMode = true
    },
    cancelEdit() {
      this.editMode = false
      this.avatarPreview = null
    },
    async save() {
      if (!this.user) return
      this.saving = true
      try {
        const payload = { ...this.user, ...this.form, sex: Number(this.form.sex) }
        await http.post('/auth/user/update', payload, { headers: { 'Content-Type': 'application/json' } })
        this.editMode = false
        this.avatarPreview = null
        await this.load()
      } catch (e) {
        // 401错误会被http拦截器自动处理，跳转到登录页
        console.error('保存用户信息失败:', e?.response?.data?.msg || e?.message || '未知错误')
      } finally {
        this.saving = false
      }
    },
    handleFileSelect(event) {
      const file = event.target.files[0]
      if (!file) return
      
      // 文件大小检查 (2MB)
      if (file.size > 2 * 1024 * 1024) {
        alert('文件大小不能超过 2MB')
        return
      }
      
      // 文件类型检查
      if (!file.type.startsWith('image/')) {
        alert('请选择图片文件')
        return
      }
      
      // 创建预览
      const reader = new FileReader()
      reader.onload = (e) => {
        this.avatarPreview = e.target.result
        this.form.avatar = e.target.result
      }
      reader.readAsDataURL(file)
    },
    handleUrlInput() {
      // 清除文件预览，使用URL预览
      this.avatarPreview = null
    },
    handleImageError() {
      // 图片加载失败时的处理
      this.avatarPreview = null
    },
    formatYMDHM(val) {
      if (!val) return '-'
      try {
        const d = new Date(val)
        if (isNaN(d.getTime())) return '-'
        const pad = (n) => String(n).padStart(2, '0')
        const y = d.getFullYear()
        const M = pad(d.getMonth() + 1)
        const D = pad(d.getDate())
        const h = pad(d.getHours())
        const m = pad(d.getMinutes())
        return `${y}-${M}-${D} ${h}:${m}`
      } catch {
        return '-'
      }
    }
  }
}
</script>

<style scoped>
/* 基础布局 */
.profile {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 2rem 1rem;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.profile-container {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 2rem;
}

/* 顶部个人信息卡片 */
.profile-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 2rem;
  display: flex;
  align-items: center;
  gap: 2rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.avatar-section {
  flex-shrink: 0;
}

.avatar-wrapper {
  position: relative;
  width: 120px;
  height: 120px;
}

.avatar-img {
  width: 100%;
  height: 100%;
  border-radius: 24px;
  object-fit: cover;
  border: 4px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  border-radius: 24px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 4px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.avatar-initials {
  color: white;
  font-size: 2rem;
  font-weight: 700;
  text-transform: uppercase;
}

.avatar-status {
  position: absolute;
  bottom: 8px;
  right: 8px;
  width: 20px;
  height: 20px;
  background: #10b981;
  border-radius: 50%;
  border: 3px solid white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.user-info {
  flex: 1;
  min-width: 0;
}

.user-name {
  font-size: 2.5rem;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 0.5rem 0;
  line-height: 1.2;
}

.user-id {
  color: #6b7280;
  font-size: 1rem;
  margin: 0 0 1rem 0;
  font-weight: 500;
}

.user-badges {
  display: flex;
  gap: 0.75rem;
  flex-wrap: wrap;
}

.badge {
  padding: 0.5rem 1rem;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.badge-admin {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.badge-status {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.header-actions {
  display: flex;
  gap: 1rem;
  flex-wrap: wrap;
}

/* 按钮样式 */
.btn-primary, .btn-secondary, .btn-success {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  border-radius: 12px;
  font-weight: 600;
  font-size: 0.875rem;
  border: none;
  cursor: pointer;
  transition: all 0.2s ease;
  text-decoration: none;
  white-space: nowrap;
}

.btn-primary {
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.4);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.9);
  color: #374151;
  border: 1px solid rgba(0, 0, 0, 0.1);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.btn-secondary:hover:not(:disabled) {
  background: white;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.btn-success {
  background: linear-gradient(135deg, #10b981, #059669);
  color: white;
  box-shadow: 0 4px 12px rgba(16, 185, 129, 0.3);
}

.btn-success:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(16, 185, 129, 0.4);
}

.btn-icon {
  width: 16px;
  height: 16px;
}

button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none !important;
}

/* 内容区域 */
.profile-content {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  padding: 2rem;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.section-title {
  margin-bottom: 2rem;
}

.section-title h2 {
  font-size: 1.875rem;
  font-weight: 700;
  color: #1f2937;
  margin: 0 0 0.5rem 0;
}

.section-title p {
  color: #6b7280;
  font-size: 1rem;
  margin: 0;
}

.section-divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, #e5e7eb, transparent);
  margin: 3rem 0;
}

/* 信息网格 */
.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(350px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

/* 头像卡片特殊样式 */
.avatar-card {
  grid-column: span 2;
}

.avatar-preview-section {
  display: flex;
  align-items: center;
  gap: 1rem;
}

.avatar-mini {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  overflow: hidden;
  flex-shrink: 0;
}

.avatar-mini-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-mini-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 0.875rem;
  font-weight: 600;
}

.avatar-upload-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.avatar-preview-large {
  width: 120px;
  height: 120px;
  border-radius: 16px;
  overflow: hidden;
  border: 2px dashed #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f9fafb;
  transition: all 0.2s ease;
  margin: 0 auto;
}

.avatar-preview-large:hover {
  border-color: #3b82f6;
  background: #f0f9ff;
}

.avatar-preview-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-preview-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.5rem;
  color: #9ca3af;
  text-align: center;
}

.avatar-preview-placeholder svg {
  width: 32px;
  height: 32px;
}

.avatar-preview-placeholder span {
  font-size: 0.75rem;
  font-weight: 500;
}

.avatar-upload-controls {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  align-items: center;
}

.file-input-hidden {
  display: none;
}

.upload-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.75rem 1.5rem;
  background: linear-gradient(135deg, #3b82f6, #1d4ed8);
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  font-size: 0.875rem;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.upload-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(59, 130, 246, 0.4);
}

.upload-btn svg {
  width: 16px;
  height: 16px;
}

.upload-divider {
  color: #6b7280;
  font-size: 0.875rem;
  font-weight: 500;
  position: relative;
  padding: 0 1rem;
}

.upload-divider::before,
.upload-divider::after {
  content: '';
  position: absolute;
  top: 50%;
  width: 40px;
  height: 1px;
  background: #e5e7eb;
}

.upload-divider::before {
  left: -50px;
}

.upload-divider::after {
  right: -50px;
}

.url-input {
  width: 100%;
  max-width: 300px;
}

.upload-tips {
  background: #f0f9ff;
  border: 1px solid #bfdbfe;
  border-radius: 8px;
  padding: 0.75rem;
  margin-top: 0.5rem;
}

.upload-tips p {
  margin: 0.25rem 0;
  font-size: 0.75rem;
  color: #1e40af;
  line-height: 1.4;
}

.info-card {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 16px;
  padding: 1.5rem;
  display: flex;
  align-items: flex-start;
  gap: 1rem;
  border: 1px solid rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.info-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  background: rgba(255, 255, 255, 0.9);
}

.info-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-icon svg {
  width: 20px;
  height: 20px;
  color: white;
}

.info-content {
  flex: 1;
  min-width: 0;
}

.info-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 0.5rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-value {
  font-size: 1rem;
  font-weight: 600;
  color: #1f2937;
  word-break: break-all;
}

.info-input {
  margin-top: 0.25rem;
}

.form-input, .form-select {
  width: 100%;
  padding: 0.75rem 1rem;
  border: 2px solid #e5e7eb;
  border-radius: 12px;
  font-size: 0.875rem;
  font-weight: 500;
  background: white;
  transition: all 0.2s ease;
}

.form-input:focus, .form-select:focus {
  outline: none;
  border-color: #3b82f6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.permission-badge {
  padding: 0.375rem 0.75rem;
  border-radius: 8px;
  font-size: 0.75rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.permission-badge.admin {
  background: linear-gradient(135deg, #f59e0b, #d97706);
  color: white;
}

.permission-badge.user {
  background: linear-gradient(135deg, #6b7280, #4b5563);
  color: white;
}

.avatar-status-text {
  padding: 0.25rem 0.5rem;
  border-radius: 6px;
  font-size: 0.75rem;
  font-weight: 600;
}

.avatar-status-text.set {
  background: #dcfce7;
  color: #166534;
}

.avatar-status-text.unset {
  background: #fef2f2;
  color: #991b1b;
}

/* 时间信息网格 */
.time-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
}

.time-card {
  background: rgba(255, 255, 255, 0.7);
  border-radius: 16px;
  padding: 1.5rem;
  display: flex;
  align-items: center;
  gap: 1rem;
  border: 1px solid rgba(0, 0, 0, 0.05);
  transition: all 0.2s ease;
}

.time-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
  background: rgba(255, 255, 255, 0.9);
}

.time-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #8b5cf6, #7c3aed);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.time-icon svg {
  width: 24px;
  height: 24px;
  color: white;
}

.time-content {
  flex: 1;
}

.time-label {
  font-size: 0.875rem;
  font-weight: 600;
  color: #6b7280;
  margin-bottom: 0.25rem;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.time-value {
  font-size: 1.125rem;
  font-weight: 700;
  color: #1f2937;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile {
    padding: 1rem 0.5rem;
  }
  
  .profile-header {
    flex-direction: column;
    text-align: center;
    gap: 1.5rem;
    padding: 1.5rem;
  }
  
  .avatar-wrapper {
    width: 100px;
    height: 100px;
  }
  
  .user-name {
    font-size: 2rem;
  }
  
  .header-actions {
    justify-content: center;
    width: 100%;
  }
  
  .info-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  
  .avatar-card {
    grid-column: span 1;
  }
  
  .time-grid {
    grid-template-columns: 1fr;
    gap: 1rem;
  }
  
  .profile-content {
    padding: 1.5rem;
  }
}

@media (max-width: 480px) {
  .profile-header {
    padding: 1rem;
  }
  
  .profile-content {
    padding: 1rem;
  }
  
  .info-card, .time-card {
    padding: 1rem;
  }
  
  .user-name {
    font-size: 1.75rem;
  }
  
  .btn-primary, .btn-secondary, .btn-success {
    padding: 0.625rem 1rem;
    font-size: 0.8rem;
  }
}
</style>


