<template>
  <div class="chatbox-container vanta-container mobile-container scrollable">
    <!-- 左上角更多按钮 -->
    <div class="more-btn" @click="goToUtils">
      <span class="dot"></span>
      <span class="dot"></span>
      <span class="dot"></span>
    </div>
    <!-- 顶部栏 -->
    <div class="chatbox-header">
      <span class="chat-title">对话</span>
      <!-- 历史按钮 -->
      <button class="history-btn" @click="goToHistory" title="对话历史">历史</button>
      <div class="title-line"></div>
      <!-- 橙色加长直线 -->
      <div class="chatbox-straight-line"></div>
    </div>

    <!-- 助手欢迎卡片 -->
    <div class="assistant-card">
      <img class="assistant-avatar" src="@/assets/logo.jpg" alt="avatar" />
      <div class="assistant-info">
        <div class="assistant-title">哈喽~</div>
        <div class="assistant-desc">我是社区导航小飞，你可以这样问我：物业处/保卫处在哪？或者是帮我交物业费</div>
      </div>
    </div>

    <!-- 聊天内容区 -->
    <div class="chat-content">
      <div v-for="(msg, idx) in messages" :key="idx" :class="['chat-row', msg.role]">
        <div :class="['chat-bubble', msg.role]">{{ msg.content }}</div>
      </div>
      <div v-if="isLoading" class="chat-row assistant">
        <div class="chat-bubble assistant loading-bubble">
          <div class="loading-dots">
            <span></span>
            <span></span>
            <span></span>
          </div>
          正在等待AI回复，请耐心等待...
        </div>
      </div>
    </div>

    <!-- 功能按钮区域 -->
    <div class="function-buttons-row">
      <div class="function-item-mini" @click="goToRouteSearch">
        <div class="function-icon-mini"><i class="mdi mdi-map"></i></div>
        <div class="function-title-mini">查路线</div>
      </div>
      <div class="function-item-mini" @click="goToCommunityActivity">
        <div class="function-icon-mini"><i class="mdi mdi-party-popper"></i></div>
        <div class="function-title-mini">查活动</div>
      </div>
      <div class="function-item-mini" @click="goToServiceRequest">
        <div class="function-icon-mini"><i class="mdi mdi-account-group"></i></div>
        <div class="function-title-mini">申请服务</div>
      </div>
    </div>

    <!-- 底部输入框 -->
    <div class="chatbox-footer">
      <button class="footer-btn tool" title="工具"></button>
      <input 
        class="footer-input" 
        type="text" 
        placeholder="开始探索未知的问题" 
        v-model="question" 
        :disabled="isLoading"
        @keyup.enter="ask"
      />
      <button 
        class="footer-btn send" 
        title="发送" 
        @click="ask"
        :disabled="isLoading || !question.trim()"
      >
        {{ isLoading ? '发送中...' : '发送' }}
      </button>
    </div>
  </div>
</template>

<script>
import logo from '@/assets/logo.jpg';
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'ChatBox',
  setup() {
    const question = ref('')
    // 用于存储所有对话内容
    const messages = ref([
      { role: 'assistant', content: '你好呀，请问有什么问题需要我解答的吗？' }
    ])
    const isPlaying = ref(false)
    const audioRef = ref(null)
    const voiceUrl = new URL('@/assets/voice-demo.mp3', import.meta.url).href
    const router = useRouter()
    const isLoading = ref(false)

    // 从 localStorage 读取历史消息
    onMounted(() => {
      const stored = localStorage.getItem('chatMessages');
      if (stored) {
        try {
          const arr = JSON.parse(stored);
          if (Array.isArray(arr) && arr.length) {
            messages.value = arr;
          }
        } catch {}
      }
    });

    // 每次消息更新自动保存
    watch(messages, (val) => {
      localStorage.setItem('chatMessages', JSON.stringify(val));
    }, { deep: true });

    async function ask() {
      if (!question.value.trim()) return
      const userInput = question.value
      messages.value.push({ role: 'user', content: userInput })
      question.value = ''
      isLoading.value = true
      
      const maxRetries = 2
      let retryCount = 0
      
      while (retryCount <= maxRetries) {
        try {
          // 创建 AbortController 用于超时控制
          const controller = new AbortController()
          const timeoutId = setTimeout(() => controller.abort(), 30000) // 30秒超时
          
          // 获取JWT token
          const token = localStorage.getItem('token');
          if (!token) {
            throw new Error('用户未登录，请先登录');
          }

          const res = await fetch('/api/ask', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
              'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({
              model: 'wenxin-agent', // Using Wenxin Agent now
              messages: [
                // The system prompt is configured on the cloud platform
                { role: 'user', content: userInput }
              ]
            }),
            signal: controller.signal
          })
          
          clearTimeout(timeoutId)
          
          // 检查响应状态
          if (!res.ok) {
            throw new Error(`HTTP ${res.status}: ${res.statusText}`)
          }
          
          const answerText = await res.text();
          if (!answerText || answerText.trim() === '') {
            throw new Error('服务器返回空响应')
          }
          
          messages.value.push({ role: 'assistant', content: answerText.trim() })
          isLoading.value = false // 成功时也要设置加载状态为false
          return // 成功则退出重试循环
          
        } catch (e) {
          console.error(`请求失败 (尝试 ${retryCount + 1}/${maxRetries + 1}):`, e)
          
          if (retryCount === maxRetries) {
            // 最后一次尝试失败，显示错误信息
            let errorMessage = '请求失败'
            
            if (e.name === 'AbortError') {
              errorMessage = '请求超时，请稍后重试'
            } else if (e.message.includes('Failed to fetch')) {
              errorMessage = '网络连接失败，请检查网络连接'
            } else if (e.message.includes('ERR_EMPTY_RESPONSE')) {
              errorMessage = '服务器无响应，请稍后重试'
            } else if (e.message.includes('用户未登录')) {
              errorMessage = '请先登录后再使用智能助手'
            } else if (e.message.includes('HTTP 401')) {
              errorMessage = '登录已过期，请重新登录'
            } else if (e.message.includes('HTTP 403')) {
              errorMessage = '权限不足，无法访问智能助手'
            } else {
              errorMessage = '请求失败：' + e.message
            }
            
            messages.value.push({ role: 'assistant', content: errorMessage })
          } else {
            // 还有重试机会，等待一段时间后重试
            await new Promise(resolve => setTimeout(resolve, 1000 * (retryCount + 1)))
          }
        }
        retryCount++
      }
      
      // 确保在所有重试完成后设置加载状态为false
      isLoading.value = false
     }

    function toggleVoice() {
      const audio = audioRef.value;
      if (!audio) return;
      if (isPlaying.value) {
        audio.pause();
        isPlaying.value = false;
      } else {
        audio.play();
        isPlaying.value = true;
      }
    }

    function goToCommunityActivity() {
      router.push('/community-activity');
    }

    function goToServiceRequest() {
      router.push('/servicerequest');
    }

    function goToRouteSearch() {
      router.push('/map-summary');
    }

    function goToUtils() {
      router.push('/utils');
    }

    function goToHistory() {
      router.push('/chat-history');
    }

    return {
      question,
      messages,
      isPlaying,
      audioRef,
      voiceUrl,
      ask,
      toggleVoice,
      goToCommunityActivity,
      goToServiceRequest,
      goToRouteSearch,
      goToUtils,
      goToHistory,
      isLoading
    }
  },
};
</script>

<style scoped>
.chatbox-container {
  width: 393px;
  height: 852px;
  margin: 0 auto;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFF3E0 30%, #FFECB3 70%, #FFE082 100%);
  display: flex;
  flex-direction: column;
  border-radius: 32px;
  box-shadow: 0 25px 80px rgba(255, 167, 38, 0.12), 0 12px 40px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.3);
  overflow: hidden;
  border: 1px solid rgba(255, 193, 7, 0.15);
  align-items: center;
  justify-content: center;
  position: relative;
  backdrop-filter: blur(15px);
}
.chatbox-header {
  width: 100%;
  height: 52px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: flex-end;
  background: linear-gradient(180deg, rgba(255, 248, 225, 0.98) 0%, rgba(255, 243, 224, 0.95) 100%);
  border-bottom: 1px solid rgba(255, 193, 7, 0.2);
  box-shadow: 0 2px 20px rgba(255, 193, 7, 0.08);
  position: relative;
  padding: 0;
  backdrop-filter: blur(12px);
}
.chat-title {
  font-size: 19px;
  font-weight: 700;
  color: #2E2E2E;
  text-align: center;
  width: 100%;
  letter-spacing: 1.2px;
  margin-bottom: 0;
  margin-top: 6px;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}
.title-line, .chatbox-straight-line { display: none; }
.assistant-card {
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #FFE082 0%, #FFD54F 50%, #FFCA28 100%);
  border-radius: 16px;
  margin: 20px 18px 14px 18px;
  padding: 16px 20px;
  box-shadow: 0 12px 32px rgba(255, 193, 7, 0.2), 0 6px 20px rgba(0, 0, 0, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.4);
  border: 1px solid rgba(255, 193, 7, 0.25);
  position: relative;
  overflow: hidden;
}
.assistant-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.3), transparent);
  animation: shimmer 3s infinite;
}
.assistant-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  margin-right: 16px;
  background: #fff;
  border: 3px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 10px 25px rgba(25, 118, 210, 0.15), 0 6px 16px rgba(0, 0, 0, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.8);
  position: relative;
  z-index: 1;
}
.assistant-info {
  flex: 1;
  position: relative;
  z-index: 1;
}
.assistant-title {
  font-size: 19px;
  font-weight: 700;
  color: #1565C0;
  margin-bottom: 6px;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.08);
}
.assistant-desc {
  font-size: 14px;
  color: #424242;
  line-height: 1.5;
  font-weight: 500;
}
.chat-content {
  flex: 1;
  padding: 12px 16px 0 16px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  scroll-behavior: smooth;
  gap: 12px;
}
/* 隐藏滚动条（保持可滚动） */
.chat-content {
  scrollbar-width: none; /* Firefox */
  -ms-overflow-style: none; /* IE/Edge */
}
.chat-content::-webkit-scrollbar { /* Chrome/Safari */
  display: none;
}
.chat-row {
  display: flex;
  margin-bottom: 0;
}
.chat-row.user {
  justify-content: flex-end;
}
.chat-row.assistant {
  justify-content: flex-start;
}
.chat-bubble {
  max-width: 72%;
  padding: 16px 20px;
  border-radius: 24px;
  font-size: 15px;
  line-height: 1.6;
  word-break: break-all;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.06), 0 6px 18px rgba(0, 0, 0, 0.03), inset 0 1px 0 rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  position: relative;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: bubbleIn 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255, 255, 255, 0.1);
}
.chat-bubble:hover {
  transform: translateY(-2px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.1), 0 8px 24px rgba(0, 0, 0, 0.05);
}
.chat-bubble.user {
  background: linear-gradient(135deg, #64B5F6 0%, #42A5F5 50%, #2196F3 100%);
  color: #fff;
  border-bottom-right-radius: 8px;
  border: none;
  margin-left: auto;
  box-shadow: 0 12px 32px rgba(100, 181, 246, 0.25), 0 6px 20px rgba(0, 0, 0, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.3);
}
.chat-bubble.assistant {
  background: linear-gradient(135deg, #FFF8E1 0%, #FFE082 50%, #FFD54F 100%);
  color: #2E2E2E;
  border-bottom-left-radius: 8px;
  border: none;
  margin-right: auto;
  box-shadow: 0 12px 32px rgba(255, 193, 7, 0.2), 0 6px 20px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.4);
}
.chat-bubble.voice {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #FFF8E1 0%, #FFE082 50%, #FFD54F 100%);
  color: #2E2E2E;
  font-size: 15px;
  padding: 16px 20px;
  border-bottom-left-radius: 8px;
  min-width: 180px;
  box-shadow: 0 12px 32px rgba(255, 193, 7, 0.2), 0 6px 20px rgba(0, 0, 0, 0.06);
}
.assistant-avatar-mini {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  margin-right: 12px;
  background: #fff;
  border: 2px solid rgba(255, 255, 255, 0.9);
  box-shadow: 0 6px 16px rgba(25, 118, 210, 0.15);
}
.voice-content {
  display: flex;
  align-items: baseline;
  flex: 1;
  min-width: 0;
}
.voice-icon {
  font-size: 18px;
  margin-right: 10px;
  background: none;
  border: none;
  cursor: pointer;
}
.voice-bar {
  font-size: 18px;
  letter-spacing: 2px;
  margin-right: 10px;
  color: var(--primary);
  min-width: 60px;
  max-width: 80px;
  display: inline-block;
  line-height: 1;
}
.voice-time {
  font-size: 13px;
  color: #888;
  margin-left: auto;
  min-width: 36px;
  text-align: right;
}
.chatbox-footer {
  position: relative;
  z-index: 1;
  height: 64px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.98) 0%, rgba(255, 255, 255, 0.92) 100%);
  display: flex;
  align-items: center;
  border-top: 1px solid rgba(255, 193, 7, 0.15);
  padding: 0 14px;
  border-radius: 20px 20px 28px 28px;
  box-shadow: 0 12px 40px rgba(255, 193, 7, 0.12), 0 6px 24px rgba(0, 0, 0, 0.06), inset 0 1px 0 rgba(255, 255, 255, 0.4);
  margin: 0 12px 14px 12px;
  backdrop-filter: blur(15px);
}
.footer-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  margin: 0 6px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-radius: 10px;
  position: relative;
}
.footer-btn:hover {
  transform: scale(1.1);
  background: rgba(255, 193, 7, 0.1);
}
.footer-btn.tool::before {
  content: '\270E';
  font-size: 18px;
  color: #666;
}
.footer-btn.voice::before {
  content: '\1F3A4';
  font-size: 18px;
  color: #666;
}
.footer-btn.send {
  background: linear-gradient(135deg, #64B5F6 0%, #42A5F5 50%, #2196F3 100%);
  color: #fff;
  border: 2px solid rgba(100, 181, 246, 0.3);
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  padding: 0 20px;
  margin-left: 8px;
  line-height: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 40px;
  min-width: 60px;
  white-space: nowrap;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 8px 24px rgba(100, 181, 246, 0.25), 0 4px 16px rgba(0, 0, 0, 0.08), inset 0 1px 0 rgba(255, 255, 255, 0.3);
}

.footer-btn.send:hover:not(:disabled) {
  background: linear-gradient(135deg, #42A5F5 0%, #2196F3 50%, #1976D2 100%);
  border-color: rgba(66, 165, 245, 0.5);
  transform: translateY(-3px);
  box-shadow: 0 12px 32px rgba(100, 181, 246, 0.35), 0 6px 20px rgba(0, 0, 0, 0.1);
}

.footer-btn.send:disabled {
  background: #E0E0E0;
  border-color: #E0E0E0;
  color: #BDBDBD;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}
.footer-input {
  flex: 1;
  height: 42px;
  border-radius: 21px;
  border: 2px solid rgba(255, 193, 7, 0.25);
  padding: 0 18px;
  font-size: 15px;
  margin: 0 8px;
  outline: none;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(8px);
  font-weight: 500;
}

.footer-input:disabled {
  background-color: #F5F5F5;
  color: #BDBDBD;
  cursor: not-allowed;
  border-color: #E0E0E0;
}

.footer-input:focus {
  border-color: #64B5F6;
  box-shadow: 0 0 0 4px rgba(100, 181, 246, 0.15);
  background: rgba(255, 255, 255, 0.98);
  transform: scale(1.02);
}
.function-buttons-row {
  display: flex;
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin: 16px 12px 14px 12px;
  background: none;
  border-radius: 0;
  box-shadow: none;
  padding: 0;
  z-index: 2;
}
.function-item-mini {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.85) 100%);
  border-radius: 14px;
  box-shadow: 0 8px 24px rgba(255, 193, 7, 0.12), 0 4px 16px rgba(0, 0, 0, 0.04), inset 0 1px 0 rgba(255, 255, 255, 0.6);
  padding: 10px 12px;
  border: 1px solid rgba(255, 193, 7, 0.15);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  max-width: 120px;
  backdrop-filter: blur(8px);
  position: relative;
  overflow: hidden;
}
.function-item-mini::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 193, 7, 0.1), transparent);
  transition: left 0.5s ease;
}
.function-item-mini:hover::before {
  left: 100%;
}
.function-item-mini:active {
  box-shadow: 0 10px 28px rgba(255, 193, 7, 0.2), 0 6px 20px rgba(0, 0, 0, 0.08);
  transform: translateY(2px);
}
.function-icon-mini {
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #E8F5E8 0%, #C8E6C9 100%);
  border-radius: 8px;
  font-size: 18px;
  color: #2E7D32;
  margin-right: 8px;
  box-shadow: 0 4px 12px rgba(46, 125, 50, 0.15), inset 0 1px 0 rgba(255, 255, 255, 0.6);
}
.function-icon-mini i {
  font-size: 18px;
  color: #2E7D32;
}
.function-title-mini {
  font-size: 14px;
  color: #2E2E2E;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.03);
}
.chatbox-straight-line {
  width: 5666%;
  height: 2%;
  background:  #f0c686;
  margin-bottom: 0;
  margin-left:10%;
  margin-right: 10%;
}
.chatbox-bottom-bg {
  display: none;
}
.more-btn {
  position: absolute;
  top: 10px;
  left: 20px;
  width: 36px;
  height: 36px;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 10;
  background: rgba(255, 250, 205, 0.9);
  border-radius: 10px;
  backdrop-filter: blur(8px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid rgba(255, 193, 7, 0.2);
  box-shadow: 0 4px 16px rgba(255, 193, 7, 0.15);
}
.more-btn:hover {
  background: rgba(255, 250, 205, 0.98);
  transform: scale(1.08);
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.25);
}
.dot {
  width: 7px;
  height: 7px;
  background: #FFC107;
  border-radius: 50%;
  margin: 0 2px;
  box-shadow: 0 2px 6px rgba(255, 193, 7, 0.4);
  animation: dotPulse 2s infinite ease-in-out;
}
.dot:nth-child(2) {
  animation-delay: 0.3s;
}
.dot:nth-child(3) {
  animation-delay: 0.6s;
}
.history-btn {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  color: #1976D2;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  padding: 8px 12px;
  border-radius: 8px;
}
.history-btn:hover {
  color: #1565C0;
  background: rgba(25, 118, 210, 0.12);
  transform: scale(1.05);
}

/* 加载动画样式 */
.loading-bubble {
  display: flex;
  align-items: center;
  gap: 10px;
}

.loading-dots {
  display: flex;
  gap: 6px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: #FFA726;
  border-radius: 50%;
  animation: loading-dots 1.6s infinite ease-in-out;
}

.loading-dots span:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-dots span:nth-child(2) {
  animation-delay: -0.16s;
}

.loading-dots span:nth-child(3) {
  animation-delay: 0s;
}

@keyframes bubbleIn {
  from {
    opacity: 0;
    transform: translateY(15px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@keyframes shimmer {
  0% { left: -100%; }
  100% { left: 100%; }
}

@keyframes dotPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.7;
  }
}

@keyframes loading-dots {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}
</style> 


