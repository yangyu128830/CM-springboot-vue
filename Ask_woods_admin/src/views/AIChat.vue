<template>
  <div class="ai-chat-page">
    <div class="header">
      <div class="title-wrap">
        <div class="title-line"></div>
        <h2>智能助手</h2>
        <span class="sub">与内置 AI 助手对话，获取运营与数据建议</span>
      </div>
      <div class="header-actions">
        <button class="chip ghost" @click="clearAll" :disabled="isLoading">清空对话</button>
        <button class="chip ghost" @click="exportChat">导出记录</button>
        <div class="role-switch">
          <button class="chip" :class="{ active: selectedRole==='物业' }" @click="selectedRole='物业'">物业</button>
          <button class="chip" :class="{ active: selectedRole==='运营' }" @click="selectedRole='运营'">运营</button>
          <button class="chip" :class="{ active: selectedRole==='安保' }" @click="selectedRole='安保'">安保</button>
        </div>
      </div>
    </div>

    <div class="chat-panel">
      <div class="messages" ref="messagesRef">
        <div v-for="(msg, idx) in messages" :key="idx" :class="['row', msg.role]">
          <div class="avatar" v-if="msg.role==='assistant'">AI</div>
          <div class="avatar user" v-else>{{ userInitials }}</div>
          <div class="bubble" :class="{ markdown: msg.role==='assistant' }">
            <div v-if="msg.role==='assistant'" v-html="renderMarkdown(msg.content)"></div>
            <div v-else v-html="escapeHtml(msg.content)"></div>
            <div class="meta-time" :class="msg.role">{{ formatTime(msg.time) }}</div>
          </div>
          <div v-if="msg.role==='assistant'" class="msg-actions">
            <button class="icon-btn regen" title="重新生成" @click="regenerate(idx)" :disabled="isLoading">重新生成</button>
          </div>
        </div>
        <div v-if="isLoading" class="row assistant">
          <div class="avatar">AI</div>
          <div class="bubble loading">
            <span class="dot"></span><span class="dot"></span><span class="dot"></span>
            正在生成回复...
          </div>
        </div>
      </div>

      <div class="prompt-chips">
        <button v-for="(p,i) in activeChips" :key="i" class="chip" @click="usePrompt(p.text)" :title="p.hint || p.text">{{ p.label || p.text }}</button>
      </div>

      <div class="composer" @keydown.ctrl.enter.prevent="ask">
        <textarea
          class="input textarea"
          rows="1"
          placeholder="输入你的问题（Ctrl+Enter 发送）"
          v-model="question"
          :disabled="isLoading"
          @input="autoResize"
        ></textarea>
        <button class="send" :disabled="isLoading || !question.trim()" @click="ask" title="Ctrl+Enter 发送">
          {{ isLoading ? '发送中...' : '发送' }}
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { getToken } from '@/utils/auth'

export default {
  name: 'AIChat',
  data() {
    return {
      question: '',
      messages: [
        { role: 'assistant', content: '你好，我是后台智能助手。可以向我咨询活动、用户、报修等管理建议。', time: Date.now() }
      ],
      isLoading: false,
      selectedRole: '运营',
      promptSets: {
        '物业': [
          { label: '今日报修汇总', text: '请汇总今日报修的关键问题，按紧急程度排序并给出处理建议。' },
          { label: '维修进度跟踪', text: '根据当前报修单状态，列出逾期或风险单并给出催办建议。' },
          { label: '设施巡检要点', text: '生成本周公共设施巡检清单与注意事项，按优先级排序。' },
          { label: '月度报表模板', text: '生成物业服务月报模板，包含关键指标与可视化建议。' }
        ],
        '运营': [
          { label: '活动报名建议', text: '根据最近活动报名数据，分析转化漏斗并给出提升建议。' },
          { label: '反馈关键词', text: '分析最近7天用户反馈的高频关键词，归纳问题主题并建议改进方向。' },
          { label: '周报模板', text: '作为运营助手，生成一份社区运营周报模板（含核心指标/亮点/问题/下周计划）。' },
          { label: '内容发布计划', text: '制定下周活动内容发布计划，包含渠道/频次/文案要点。' }
        ],
        '安保': [
          { label: '巡逻优化', text: '根据常发警情时段与区域，优化本周巡逻路线与排班建议。' },
          { label: '风险排查', text: '列出近期潜在安全隐患清单，并给出处理优先级和整改建议。' },
          { label: '事件复盘模板', text: '生成安保事件复盘模板（事件经过/问题分析/经验教训/改进措施）。' },
          { label: '宣导要点', text: '制定居民安全宣导要点（防盗/防火/电梯安全）与传播方式建议。' }
        ]
      }
    }
  },
  mounted() {
    try {
      const saved = localStorage.getItem('admin_ai_messages')
      if (saved) {
        const arr = JSON.parse(saved)
        if (Array.isArray(arr) && arr.length) this.messages = arr
      }
    } catch {}
    this.scrollToBottom()
  },
  watch: {
    messages: {
      handler(val) {
        localStorage.setItem('admin_ai_messages', JSON.stringify(val))
        this.$nextTick(this.scrollToBottom)
      },
      deep: true
    }
  },
  computed: {
    userInitials() {
      const name = localStorage.getItem('username') || 'Me'
      return name.slice(0, 2).toUpperCase()
    },
    activeChips() {
      return this.promptSets[this.selectedRole] || []
    }
  },
  methods: {
    scrollToBottom() {
      const el = this.$refs.messagesRef
      if (el) el.scrollTop = el.scrollHeight
    },
    formatTime(t) {
      if (!t) return ''
      const d = new Date(t)
      const h = String(d.getHours()).padStart(2, '0')
      const m = String(d.getMinutes()).padStart(2, '0')
      return `${h}:${m}`
    },
    escapeHtml(text) {
      return String(text)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;')
        .replace(/\n/g, '<br>')
    },
    renderMarkdown(src) {
      if (!src) return ''
      // Escape first
      let text = this.escapeHtml(src)
      // Code fences ```lang\n...```
      text = text.replace(/```([a-zA-Z0-9_-]*)\n([\s\S]*?)```/g, (m, lang, code) => {
        const c = code.replace(/<br>/g, '\n')
        return `<pre class="md-code"><code class="language-${lang||'text'}">${c}</code></pre>`
      })
      // Inline code `code`
      text = text.replace(/`([^`]+)`/g, '<code class="md-inline">$1</code>')
      // Headings ###, ##, #
      text = text.replace(/^###\s+(.+)$/gm, '<h3>$1</h3>')
                 .replace(/^##\s+(.+)$/gm, '<h2>$1</h2>')
                 .replace(/^#\s+(.+)$/gm, '<h1>$1</h1>')
      // Bold and italic
      text = text.replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
                 .replace(/\*([^*]+)\*/g, '<em>$1</em>')
      // Links [text](url)
      text = text.replace(/\[([^\]]+)\]\(([^)]+)\)/g, '<a href="$2" target="_blank" rel="noreferrer noopener">$1</a>')
      // Lists - item
      text = text.replace(/(^|<br>)\s*-\s+(.+?)(?=(<br>|$))/g, '$1<li>$2</li>')
      // Wrap list items with <ul>
      text = text.replace(/(?:<li>[^<]+<\/li>\s*)+/g, (m) => `<ul>${m}</ul>`)
      return `<div class="md">${text}</div>`
    },
    autoResize(e) {
      const el = e?.target
      if (!el) return
      el.style.height = 'auto'
      el.style.height = Math.min(el.scrollHeight, 200) + 'px'
    },
    usePrompt(text) {
      this.question = text
      this.$nextTick(() => {
        const el = this.$el.querySelector('.textarea')
        if (el) {
          el.focus()
          this.autoResize({ target: el })
        }
      })
    },
    clearAll() {
      if (this.isLoading) return
      this.messages = [ { role: 'assistant', content: '新的对话已开始，我可以如何帮助你？' } ]
    },
    exportChat() {
      const lines = this.messages.map(m => `${m.role === 'user' ? '我' : 'AI'}: ${m.content}`)
      const blob = new Blob([lines.join('\n')], { type: 'text/plain;charset=utf-8' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = 'admin-ai-chat.txt'
      a.click()
      URL.revokeObjectURL(url)
    },
    regenerate(idx) {
      if (this.isLoading) return
      // find the nearest previous user message
      let i = idx - 1
      while (i >= 0 && this.messages[i].role !== 'user') i--
      if (i >= 0) {
        const input = this.messages[i].content
        this.askWithInput(input)
      }
    },
    async askWithInput(userInput) {
      if (!String(userInput).trim()) return
      this.messages.push({ role: 'user', content: userInput, time: Date.now() })
      this.isLoading = true
      const maxRetries = 2
      let attempt = 0
      while (attempt <= maxRetries) {
        try {
          const controller = new AbortController()
          const timeoutId = setTimeout(() => controller.abort(), 30000)

          const token = getToken()
          const headers = { 'Content-Type': 'application/json' }
          if (token) {
            headers.Authorization = 'Bearer ' + token
          }

          const res = await fetch('/api/ask', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({
              model: 'wenxin-agent',
              messages: [ { role: 'user', content: userInput } ]
            }),
            signal: controller.signal
          })
          clearTimeout(timeoutId)
          if (!res.ok) throw new Error(`HTTP ${res.status}`)
          const text = (await res.text() || '').trim()
          if (!text) throw new Error('空响应')
          this.messages.push({ role: 'assistant', content: text, time: Date.now() })
          this.isLoading = false
          return
        } catch (e) {
          if (attempt === maxRetries) {
            let msg = '请求失败'
            if (e.name === 'AbortError') msg = '请求超时，请稍后重试'
            else if (String(e.message).includes('Failed to fetch')) msg = '网络异常，请检查连接'
            else msg = '请求失败：' + e.message
            this.messages.push({ role: 'assistant', content: msg, time: Date.now() })
          } else {
            await new Promise(r => setTimeout(r, 800 * (attempt + 1)))
          }
        }
        attempt++
      }
      this.isLoading = false
    },
    async ask() {
      if (!this.question.trim() || this.isLoading) return
      const userInput = this.question
      this.messages.push({ role: 'user', content: userInput, time: Date.now() })
      this.question = ''
      this.isLoading = true

      const maxRetries = 2
      let attempt = 0

      while (attempt <= maxRetries) {
        try {
          const controller = new AbortController()
          const timeoutId = setTimeout(() => controller.abort(), 30000)

          const token = getToken()
          const headers = { 'Content-Type': 'application/json' }
          if (token) {
            headers.Authorization = 'Bearer ' + token
          }

          const res = await fetch('/api/ask', {
            method: 'POST',
            headers: headers,
            body: JSON.stringify({
              model: 'wenxin-agent',
              messages: [ { role: 'user', content: userInput } ]
            }),
            signal: controller.signal
          })

          clearTimeout(timeoutId)
          if (!res.ok) throw new Error(`HTTP ${res.status}`)

          const text = (await res.text() || '').trim()
          if (!text) throw new Error('空响应')

          this.messages.push({ role: 'assistant', content: text, time: Date.now() })
          this.isLoading = false
          return
        } catch (e) {
          if (attempt === maxRetries) {
            let msg = '请求失败'
            if (e.name === 'AbortError') msg = '请求超时，请稍后重试'
            else if (String(e.message).includes('Failed to fetch')) msg = '网络异常，请检查连接'
            else msg = '请求失败：' + e.message
            this.messages.push({ role: 'assistant', content: msg, time: Date.now() })
          } else {
            await new Promise(r => setTimeout(r, 800 * (attempt + 1)))
          }
        }
        attempt++
      }
      this.isLoading = false
    }
  }
}
</script>

<style scoped>
.ai-chat-page { display: grid; gap: 16px; padding-bottom: 4px; background:
  radial-gradient(800px 240px at 10% -10%, rgba(99,102,241,.08), transparent 60%),
  radial-gradient(900px 260px at 110% -20%, rgba(22,119,255,.08), transparent 60%);
}
.header { display: flex; align-items: center; justify-content: space-between; }
.title-wrap { display: flex; align-items: baseline; gap: 10px; position: relative; }
.title-line { width: 6px; height: 24px; border-radius: 999px; background: linear-gradient(180deg, #60a5fa, #1677ff); box-shadow: 0 6px 18px rgba(22,119,255,.35); }
.header h2 { margin: 0; font-size: 22px; letter-spacing: .2px; }
.header .sub { color: #6b7280; font-size: 13px; }
.header-actions { display: flex; gap: 8px; backdrop-filter: blur(6px); }
.chip { height: 30px; padding: 0 12px; border-radius: 999px; border: 1px solid #e6e8ef; background: #fff; color: #111827; cursor: pointer; box-shadow: 0 4px 14px rgba(0,0,0,.05); transition: transform .08s ease, background .15s ease, box-shadow .15s ease; }
.chip:hover { background: linear-gradient(180deg, #ffffff, #f8fafc); box-shadow: 0 6px 18px rgba(22,119,255,.10); }
.chip:active { transform: translateY(1px); }
.chip.ghost { background: #ffffffcc; backdrop-filter: blur(6px); }
.role-switch .chip.active { background: #1677ff; color: #fff; border-color: #1677ff; box-shadow: 0 8px 22px rgba(22,119,255,.25); }

.chat-panel { display: grid; grid-template-rows: 1fr auto auto; height: calc(100vh - 180px); border: 1px solid #e6e8ef; border-radius: 16px; overflow: hidden; background:
  radial-gradient(1200px 300px at 10% -20%, rgba(99,102,241,.12), transparent 60%),
  radial-gradient(1000px 260px at 120% -10%, rgba(59,130,246,.14), transparent 60%),
  var(--surface, #fff);
  width: min(100%, 980px);
  margin: 0 auto;
  box-shadow: 0 20px 50px rgba(17,24,39,.06);
}
.messages { padding: 16px; overflow: auto; display: flex; flex-direction: column; gap: 12px; scroll-behavior: smooth; }
.row { display: grid; grid-template-columns: auto 1fr; align-items: flex-start; gap: 10px; }
.msg-actions { display: flex; gap: 6px; align-items: center; margin-top: 6px; opacity: .0; transform: translateY(-2px); transition: opacity .15s ease, transform .15s ease; }
.row:hover .msg-actions { opacity: 1; transform: translateY(0); }
.row.user .msg-actions { justify-content: flex-end; }
.icon-btn { height: 28px; padding: 0 10px; border-radius: 999px; border: 1px solid #e5e7eb; background: #ffffff; color: #374151; cursor: pointer; font-size: 12px; transition: transform .08s ease, box-shadow .15s ease, background .15s ease; }
.icon-btn:hover { background: linear-gradient(180deg, #ffffff, #f8fafc); box-shadow: 0 6px 16px rgba(22,119,255,.12); }
.icon-btn:active { transform: translateY(1px); }
.icon-btn.regen { border-color: #c7d2fe; background: linear-gradient(180deg, #eef2ff, #ffffff); color: #1d4ed8; }
.icon-btn.regen:hover { background: linear-gradient(180deg, #e0e7ff, #ffffff); box-shadow: 0 8px 20px rgba(59,130,246,.18); }
.row.user { grid-template-columns: 1fr auto; }
.row.user .bubble { justify-self: end; animation-delay: .02s; }
.row.user .avatar { order: 2; justify-self: end; }
.avatar { width: 28px; height: 28px; border-radius: 8px; background: #111827; color: #fff; display: grid; place-items: center; font-size: 12px; font-weight: 800; box-shadow: 0 6px 14px rgba(0,0,0,.08); }
.avatar.user { background: #1d4ed8; }
.bubble { position: relative; max-width: 70%; padding: 10px 12px 18px; border-radius: 12px; line-height: 1.6; white-space: pre-wrap; word-break: break-word; box-shadow: 0 6px 18px rgba(0,0,0,.05); border: 1px solid #eef0f4; animation: bubbleIn .18s ease both; }
.row.user .bubble { background: #1677ff; color: #fff; border-bottom-right-radius: 4px; border: none; box-shadow: 0 6px 22px rgba(22,119,255,.22); }
.row.assistant .bubble { background: #ffffffcf; color: #111827; border-bottom-left-radius: 4px; backdrop-filter: blur(6px); }
.row.assistant .bubble:after { content: ''; position: absolute; left: -6px; bottom: 6px; width: 10px; height: 10px; background: inherit; border-left: 1px solid #eef0f4; border-bottom: 1px solid #eef0f4; transform: rotate(45deg); filter: blur(.2px); }
.row.user .bubble:after { content: ''; position: absolute; right: -5px; bottom: 6px; width: 10px; height: 10px; background: #1677ff; transform: rotate(45deg); box-shadow: 0 4px 16px rgba(22,119,255,.24); }
.bubble.loading { display: inline-flex; align-items: center; gap: 6px; }
.meta-time { position: absolute; right: 10px; bottom: 6px; font-size: 11px; opacity: .6; pointer-events: none; }
.meta-time.user { color: #e5edff; }
.meta-time.assistant { color: #475569; }
.dot { width: 6px; height: 6px; border-radius: 999px; background: #9aa7b3; display: inline-block; animation: blink 1.2s infinite ease-in-out; }
.dot:nth-child(2) { animation-delay: .15s; }
.dot:nth-child(3) { animation-delay: .3s; }
@keyframes blink { 0%, 80%, 100% { opacity: .2 } 40% { opacity: 1 } }
@keyframes bubbleIn { from { transform: translateY(3px) scale(.98); opacity: .0 } to { transform: translateY(0) scale(1); opacity: 1 } }

.prompt-chips { display: flex; flex-wrap: wrap; gap: 8px; padding: 10px 12px; border-top: 1px solid #eef0f4; background: #f9fafb; }

.composer { display: flex; gap: 8px; padding: 10px; border-top: 1px solid #eef0f4; background: var(--bg, #fafafa); box-shadow: inset 0 1px 0 rgba(0,0,0,.02); }
.input { flex: 1; min-height: 40px; padding: 8px 12px; border-radius: 12px; border: 1px solid #e6e8ef; outline: none; resize: none; }
.input:focus { border-color: #1677ff; box-shadow: 0 0 0 4px rgba(22,119,255,.12); }
.send { height: 40px; padding: 0 14px; border-radius: 10px; border: 1px solid #1677ff; background: #1677ff; color: #fff; cursor: pointer; box-shadow: 0 8px 22px rgba(22,119,255,.20); transition: transform .08s ease, box-shadow .15s ease; }
.send:hover { box-shadow: 0 10px 26px rgba(22,119,255,.26); }
.send:disabled { opacity: .6; cursor: not-allowed; }
:root[data-theme='dark'] :where(.ai-chat-page) .chat-panel { background:
  radial-gradient(1200px 300px at 10% -20%, rgba(99,102,241,.16), transparent 60%),
  radial-gradient(1000px 260px at 120% -10%, rgba(59,130,246,.18), transparent 60%),
  #0f172a; border-color: #1f2937; }
:root[data-theme='dark'] :where(.ai-chat-page) .bubble { background: #0b1220; color: #e5e7eb; border-color: #1f2937; }
:root[data-theme='dark'] :where(.ai-chat-page) .row.user .bubble { background: #335dff; }
:root[data-theme='dark'] :where(.ai-chat-page) .avatar { background: #111827; }
:root[data-theme='dark'] :where(.ai-chat-page) .chip { background: #0b1220; color: #e5e7eb; border-color: #1f2937; }
:root[data-theme='dark'] :where(.ai-chat-page) .chip.ghost { background: #0b1220cc; }
:root[data-theme='dark'] :where(.ai-chat-page) .input { background: #0b1220; color: #e5e7eb; border-color: #1f2937; }
:root[data-theme='dark'] :where(.ai-chat-page) .send { border-color: #466dff; background: #466dff; }

/* markdown styles */
.md { line-height: 1.7; }
.md h1, .md h2, .md h3 { margin: 8px 0 6px; }
.md h1 { font-size: 18px; }
.md h2 { font-size: 16px; }
.md h3 { font-size: 14px; }
.md p { margin: 6px 0; }
.md a { color: #1677ff; text-decoration: underline; }
.md ul { margin: 6px 0; padding-left: 18px; }
.md code.md-inline { background: #1118270f; padding: 2px 6px; border-radius: 6px; border: 1px solid #eef0f4; }
.md pre.md-code { background: #0b1220; color: #e5e7eb; padding: 10px 12px; border-radius: 10px; overflow: auto; border: 1px solid #1f2937; }
.md pre.md-code code { font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace; font-size: 12px; }

/* custom scrollbar */
:deep(.messages)::-webkit-scrollbar { width: 10px; }
:deep(.messages)::-webkit-scrollbar-thumb { background: linear-gradient(180deg, #c7d2fe, #93c5fd); border-radius: 999px; border: 2px solid #eef0f4; }
:deep(.messages)::-webkit-scrollbar-track { background: transparent; }
</style>


