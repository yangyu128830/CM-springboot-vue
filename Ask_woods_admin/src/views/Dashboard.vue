<template>
  <div class="dash">
    <div class="dash-header">
      <div class="dash-title">
        <span class="dot"></span>
        仪表盘总览
      </div>
      <div class="header-actions">
        <div class="today-summary" v-if="!loading" :class="{ 'has-data': hasTodayData }">
          <div class="today-icon" :class="{ 'has-data': hasTodayData }">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M3 4h18M8 2v4M16 2v4"/><rect x="3" y="7" width="18" height="14" rx="2"/><path d="M8 11h8"/></svg>
            <!-- 新增指示器 -->
            <div v-if="hasTodayData" class="new-indicator">
              <div class="pulse-dot"></div>
            </div>
          </div>
          <div class="today-content">
            <div class="today-num" :class="{ 'has-data': hasTodayData }">{{ todayCount ?? '-' }}</div>
            <div class="today-label">今日新增</div>
          </div>
          <!-- 火热标签 -->
          <div v-if="hasTodayData" class="hot-badge">
            <span class="hot-text">火热</span>
            <div class="flame-icon">🔥</div>
          </div>
        </div>
        <button class="btn-refresh" @click="load" :disabled="loading" aria-label="刷新数据">
          <svg class="icon" :class="{ rotating: loading }" viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M23 4v6h-6M1 20v-6h6M20.49 9A9 9 0 0 0 5.64 5.64L1 10m22 4l-4.64 4.36A9 9 0 0 1 3.51 15"/></svg>
          {{ loading ? '刷新中...' : '刷新' }}
        </button>
      </div>
    </div>

    <div class="cards" aria-live="polite" :aria-busy="loading">
      <template v-if="loading">
        <div class="skeleton" v-for="i in 5" :key="'sk-' + i" />
      </template>
      <template v-else>
        <div class="card card-total">
          <div class="card-head">
            <div class="icon-wrap total">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M3 3h18v18H3z"/><path d="m9 12 2 2 4-4"/></svg>
            </div>
            <div class="title">总工单（报修+问题）</div>
          </div>
          <div class="num">{{ combined?.totalCount ?? '-' }}</div>
          <div class="sub">累计统计</div>
        </div>
        <div class="card card-pending">
          <div class="card-head">
            <div class="icon-wrap pending">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><circle cx="12" cy="12" r="10"/><path d="M12 6v6l4 2"/></svg>
            </div>
            <div class="title">待处理</div>
          </div>
          <div class="num">{{ combined?.statusCounts?.pending ?? '-' }}</div>
          <div class="sub">等待受理的工单</div>
        </div>
        <div class="card card-processing">
          <div class="card-head">
            <div class="icon-wrap processing">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="M21 12a9 9 0 1 1-9-9"/><polyline points="21 3 21 12 12 12"/></svg>
            </div>
            <div class="title">处理中</div>
          </div>
          <div class="num">{{ combined?.statusCounts?.processing ?? '-' }}</div>
          <div class="sub">正在跟进与处理</div>
        </div>
        <div class="card card-resolved">
          <div class="card-head">
            <div class="icon-wrap resolved">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><path d="m20 6-11 11-5-5"/></svg>
            </div>
            <div class="title">已解决</div>
          </div>
          <div class="num">{{ combined?.statusCounts?.resolved ?? '-' }}</div>
          <div class="sub">确认解决并归档</div>
        </div>
        <div class="card card-closed">
          <div class="card-head">
            <div class="icon-wrap closed">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor"><rect x="3" y="7" width="18" height="13" rx="2"/><path d="M7 7V5a5 5 0 0 1 10 0v2"/></svg>
            </div>
            <div class="title">已关闭（仅报修）</div>
          </div>
          <div class="num">{{ combined?.statusCounts?.closed ?? 0 }}</div>
          <div class="sub">报修单已关闭</div>
        </div>
      </template>
    </div>

    <div class="grid-panels" v-if="!loading">
      <div class="panel">
        <div class="panel-head">
          <div class="panel-title">关键指标与分布</div>
        </div>
        <div class="kpis">
          <div class="kpi">
            <div class="kpi-label">超过48小时未处理</div>
            <div class="kpi-value">{{ pendingOver48h }}</div>
          </div>
          <div class="kpi">
            <div class="kpi-label">今日报修</div>
            <div class="kpi-value">{{ todayRepairs }}</div>
          </div>
          <div class="kpi">
            <div class="kpi-label">今日问题</div>
            <div class="kpi-value">{{ todayProblems }}</div>
          </div>
        </div>

        <div class="panel-subtitle with-toggle">
          <span>{{ topMode === 'problem' ? '问题类型TOP5' : '报修设备类型TOP5' }}</span>
          <div class="toggle">
            <button :class="['tgl', topMode==='problem' && 'on']" @click="topMode='problem'">问题</button>
            <button :class="['tgl', topMode==='repair' && 'on']" @click="topMode='repair'">报修</button>
          </div>
        </div>
        <div v-if="topBars.length" class="bars">
          <div class="bar-row" v-for="(it, idx) in topBars" :key="it.type">
            <div class="bar-rank">{{ idx + 1 }}</div>
            <div class="bar-label" :title="it.type">{{ it.type || '未分类' }}</div>
            <div class="bar-track">
              <div class="bar-fill" :style="{ width: it.percent + '%'}"></div>
            </div>
            <div class="bar-value">
              <div class="bar-count">{{ it.count }}</div>
              <div class="bar-perc">{{ it.percent }}%</div>
            </div>
          </div>
        </div>
        <div v-else class="empty-sub">暂无可视化数据</div>

        <div class="panel-subtitle with-toggle">
          <span>7日/30日趋势</span>
          <div class="toggle">
            <button :class="['tgl', trendDays===7 && 'on']" @click="setTrendDays(7)">7天</button>
            <button :class="['tgl', trendDays===30 && 'on']" @click="setTrendDays(30)">30天</button>
          </div>
        </div>
        <div class="trend-compact">
          <div class="trend-header">
            <div class="trend-dates">
              <span v-for="d in trendData" :key="d.label" class="date-label">{{ d.label }}</span>
            </div>
          </div>
          <div class="trend-charts">
            <div class="chart-group">
              <div class="chart-label">
                <span class="lg problems">问题</span>
              </div>
              <div class="chart-bars">
                <div class="trend-bar-compact problems" v-for="d in trendData" :key="'p-' + d.label"
                     :style="{ height: Math.max(d.problemsPct * 0.6, 2) + 'px' }"
                     :title="'问题: ' + d.problems"></div>
              </div>
            </div>
            <div class="chart-group">
              <div class="chart-label">
                <span class="lg repairs">报修</span>
              </div>
              <div class="chart-bars">
                <div class="trend-bar-compact repairs" v-for="d in trendData" :key="'r-' + d.label"
                     :style="{ height: Math.max(d.repairsPct * 0.6, 2) + 'px' }"
                     :title="'报修: ' + d.repairs"></div>
              </div>
            </div>
            <div class="chart-group">
              <div class="chart-label">
                <span class="lg resolved">已解决</span>
              </div>
              <div class="chart-bars">
                <div class="trend-bar-compact resolved" v-for="d in trendData" :key="'s-' + d.label"
                     :style="{ height: Math.max(d.resolvedPct * 0.6, 2) + 'px' }"
                     :title="'已解决: ' + d.resolved"></div>
              </div>
            </div>
          </div>
        </div>

        <div class="panel-subtitle">效率与预警</div>
        <div class="efficiency-kpis">
          <div class="kpi efficiency-kpi">
            <div class="kpi-label">平均解决时长</div>
            <div class="kpi-value">{{ avgResolveHours }}</div>
            <div class="kpi-desc">工单处理平均耗时</div>
          </div>
          <div class="kpi efficiency-kpi">
            <div class="kpi-label">当日解决率</div>
            <div class="kpi-value">{{ todayResolveRate }}</div>
            <div class="kpi-desc">今日工单解决比例</div>
          </div>
          <div class="kpi efficiency-kpi" :class="{ warn: anomalyWarning.on }">
            <div class="kpi-label">异常激增预警</div>
            <div class="kpi-value">{{ anomalyWarning.text }}</div>
            <div class="kpi-desc">异常情况监测</div>
          </div>
        </div>
      </div>

      <div class="panel">
        <div class="panel-head">
          <div class="panel-title">最近动态</div>
          <button class="link-btn" @click="$router.push('/admin/audit')">查看全部</button>
        </div>
        <div v-if="recentAudit.length" class="activities-compact">
          <div class="act-item" v-for="it in recentAudit.slice(0, 6)" :key="it.id">
            <div class="act-main">
              <span class="badge-operator">{{ getOperatorName(it.operatorId) }}</span>
              <span class="act-action">{{ it.action }}</span>
              <span class="act-target">{{ it.targetType }}#{{ it.targetId }}</span>
            </div>
            <div class="act-sub">{{ formatDateTime(it.createdAt) }}</div>
          </div>
          <div v-if="recentAudit.length > 6" class="show-more">
            <span class="more-text">还有 {{ recentAudit.length - 6 }} 条动态</span>
          </div>
        </div>
        <div v-else class="empty-sub">暂无动态</div>
      </div>
    </div>
  </div>
</template>

<script>
import http from '@/utils/http'

export default {
  name: 'Dashboard',
  data() {
    return { repairs: null, problems: null, combined: null, loading: false, todayCount: null, todayRepairs: 0, todayProblems: 0, pendingOver48h: 0, recentAudit: [], userMap: {}, topProblemTypes: [], topRepairDevices: [], topMode: 'problem', trendDays: 7, trendData: [], avgResolveHours: '-', todayResolveRate: '-', anomalyWarning: { on: false, text: '正常' } }
  },
  computed: {
    topBars() {
      return this.topMode === 'repair' ? this.topRepairDevices : this.topProblemTypes
    },
    hasTodayData() {
      return this.todayCount > 0 && this.todayCount !== null && this.todayCount !== undefined
    }
  },
  async mounted() {
    await this.load()
  },
  methods: {
    isToday(ts) {
      if (!ts) return false
      const d = new Date(ts)
      if (isNaN(d.getTime())) return false
      const today = new Date()
      today.setHours(0,0,0,0)
      d.setHours(0,0,0,0)
      return d.getTime() === today.getTime()
    },
    async load() {
      try {
        this.loading = true
        const [repRes, probRes, repListRes, auditRes, usersRes] = await Promise.all([
          http.get('/api/admin/repair/statistics'),
          http.get('/api/admin/problem/feedbacks'),
          http.get('/api/admin/repair/feedbacks', { params: { page: 0, size: 1000 }}),
          http.get('/api/admin/audit'),
          http.get('/api/admin/users')
        ])
        this.repairs = repRes?.data?.data || null

        const problems = Array.isArray(probRes?.data?.data) ? probRes.data.data : []
        const problemsTotal = problems.length
        const problemsStatus = {
          pending: problems.filter(x => x.status === 1).length,
          processing: problems.filter(x => x.status === 2).length,
          resolved: problems.filter(x => x.status === 3).length
        }
        this.problems = { totalCount: problemsTotal, statusCounts: problemsStatus }

        // 组合汇总（报修 + 问题）
        const repairsTotal = this.repairs?.totalCount || 0
        const r = this.repairs?.statusCounts || {}
        this.combined = {
          totalCount: repairsTotal + problemsTotal,
          statusCounts: {
            pending: (r.pending || 0) + (problemsStatus.pending || 0),
            processing: (r.processing || 0) + (problemsStatus.processing || 0),
            resolved: (r.resolved || 0) + (problemsStatus.resolved || 0),
            closed: (r.closed || 0)
          }
        }

        // 今日新增（报修+问题）
        const repairList = repListRes?.data?.data?.content || []
        const todayProblems = problems.filter(x => this.isToday(x.createdAt)).length
        const todayRepairs = repairList.filter(x => this.isToday(x.createdAt)).length
        this.todayProblems = todayProblems
        this.todayRepairs = todayRepairs
        this.todayCount = todayProblems + todayRepairs

        // 超过48小时未处理（状态=1）
        const now = Date.now()
        const olderThan48h = (ts) => {
          if (!ts) return false
          const t = new Date(ts).getTime()
          return !isNaN(t) && (now - t) > 48 * 3600 * 1000
        }
        const pendingProblems = problems.filter(x => x.status === 1 && olderThan48h(x.createdAt)).length
        const pendingRepairs = repairList.filter(x => x.status === 1 && olderThan48h(x.createdAt)).length
        this.pendingOver48h = pendingProblems + pendingRepairs

        // 最近动态（审计日志）
        const logs = Array.isArray(auditRes?.data?.data) ? auditRes.data.data : []
        this.recentAudit = logs.sort((a,b) => new Date(b.createdAt||0) - new Date(a.createdAt||0)).slice(0, 10)
        const users = Array.isArray(usersRes?.data?.data) ? usersRes.data.data : []
        const map = {}
        users.forEach(u => { const name = u?.nickname || u?.username || u?.userId; if (u?.userId && name) map[u.userId] = name })
        this.userMap = map

        // 问题类型分布TOP5
        const typeToCount = {}
        problems.forEach(p => { const t = p?.problemType || '未分类'; typeToCount[t] = (typeToCount[t]||0) + 1 })
        const entries = Object.entries(typeToCount).map(([type, count]) => ({ type, count }))
        const sorted = entries.sort((a,b) => b.count - a.count)
        const top = sorted.slice(0,5)
        const maxCount = Math.max(1, ...top.map(x => x.count))
        this.topProblemTypes = top.map(x => ({ ...x, percent: Math.round(x.count / maxCount * 100) }))

        // 报修设备类型TOP5
        const devToCount = {}
        repairList.forEach(r => { const t = r?.deviceType || '未分类'; devToCount[t] = (devToCount[t]||0) + 1 })
        const dEntries = Object.entries(devToCount).map(([type, count]) => ({ type, count }))
        const dSorted = dEntries.sort((a,b) => b.count - a.count)
        const dTop = dSorted.slice(0,5)
        const dMax = Math.max(1, ...dTop.map(x => x.count))
        this.topRepairDevices = dTop.map(x => ({ ...x, percent: Math.round(x.count / dMax * 100) }))

        // 趋势数据
        this.trendData = this.buildTrend(problems, repairList, this.trendDays)

        // 平均解决时长（小时）
        const solP = problems.filter(x => x.status === 3 && x.updatedAt && x.createdAt)
        const solR = repairList.filter(x => x.status === 3 && x.updatedAt && x.createdAt)
        const diffs = [...solP, ...solR].map(x => (new Date(x.updatedAt) - new Date(x.createdAt)) / 3600000).filter(v => v >= 0)
        this.avgResolveHours = diffs.length ? (Math.round((diffs.reduce((a,b)=>a+b,0) / diffs.length) * 10) / 10) + 'h' : '-'

        // 当日解决率
        const solvedToday = [...problems, ...repairList].filter(x => x.status === 3 && this.isToday(x.updatedAt)).length
        this.todayResolveRate = this.todayCount ? Math.round((solvedToday / this.todayCount) * 100) + '%' : '-'

        // 异常激增预警
        const trend7 = this.buildTrend(problems, repairList, 7)
        const past6 = trend7.slice(0, 6)
        const avgPast = past6.length ? past6.reduce((s,d)=>s + d.total, 0) / past6.length : 0
        const warn = avgPast > 0 && this.todayCount > avgPast * 1.5
        this.anomalyWarning = { on: warn, text: warn ? '疑似激增' : '正常' }
      } catch (e) {
        console.error(e)
      } finally {
        this.loading = false
      }
    },
    setTrendDays(n) {
      this.trendDays = n
      this.load()
    },
    buildTrend(problems, repairs, days) {
      const end = new Date(); end.setHours(0,0,0,0)
      const buckets = []
      for (let i = days - 1; i >= 0; i--) {
        const d = new Date(end); d.setDate(end.getDate() - i)
        const key = d.toISOString().slice(0,10)
        buckets.push({ key, label: key.slice(5), problems: 0, repairs: 0, resolved: 0 })
      }
      const map = Object.fromEntries(buckets.map(b => [b.key, b]))
      const add = (arr, type) => {
        arr.forEach(x => {
          const dt = new Date(x.createdAt); if (isNaN(dt.getTime())) return
          const key = dt.toISOString().slice(0,10)
          const b = map[key]; if (!b) return
          if (type === 'p') b.problems++
          else b.repairs++
          if (x.status === 3) b.resolved++
        })
      }
      add(problems || [], 'p')
      add(repairs || [], 'r')
      const max = Math.max(1, ...buckets.map(b => Math.max(b.problems, b.repairs, b.resolved)))
      return buckets.map(b => ({
        ...b,
        total: b.problems + b.repairs,
        problemsPct: Math.round(b.problems / max * 100),
        repairsPct: Math.round(b.repairs / max * 100),
        resolvedPct: Math.round(b.resolved / max * 100)
      }))
    },
    isWithinDays(timestamp, days) {
      if (!timestamp) return false
      const date = new Date(timestamp)
      const now = new Date()
      now.setHours(0, 0, 0, 0)
      date.setHours(0, 0, 0, 0)
      return date >= now && date < new Date(now.getTime() + days * 24 * 60 * 60 * 1000)
    },
    formatDateTime(v) {
      if (!v) return '-'
      const d = new Date(v); if (isNaN(d.getTime())) return '-'
      return d.toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-')
    },
    getOperatorName(userId) { return this.userMap?.[userId] || userId || '-' },
    goPending() { this.$router.push('/admin/repairs') },
    exportTodayCsv() {
      const rows = [ ['类型','ID','状态','描述/类型','创建时间'] ]
      const addRow = (type, item) => rows.push([
        type,
        item.feedbackId ?? '',
        item.status ?? '',
        type === '问题' ? (item.problemType || '-') : (item.deviceType || '-'),
        this.formatDateTime(item.createdAt)
      ])
      Promise.all([
        http.get('/api/admin/problem/feedbacks'),
        http.get('/api/admin/repair/feedbacks', { params: { page: 0, size: 1000 }})
      ]).then(([pRes, rRes]) => {
        const pList = Array.isArray(pRes?.data?.data) ? pRes.data.data : []
        const rList = rRes?.data?.data?.content || []
        pList.filter(x => this.isToday(x.createdAt)).forEach(x => addRow('问题', x))
        rList.filter(x => this.isToday(x.createdAt)).forEach(x => addRow('报修', x))
        const csv = rows.map(r => r.map(v => '"' + String(v).replace(/"/g,'""') + '"').join(',')).join('\n')
        const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = '今日报表.csv'
        a.click()
        URL.revokeObjectURL(url)
      })
    }
  }
}
</script>

<style scoped>
.dash {
  min-height: 100vh;
  background:
    radial-gradient(900px 700px at 25% 15%, rgba(139, 92, 246, 0.06), transparent 70%),
    radial-gradient(700px 500px at 75% 85%, rgba(236, 72, 153, 0.05), transparent 70%),
    radial-gradient(500px 400px at 50% -5%, rgba(34, 197, 94, 0.04), transparent 80%),
    radial-gradient(300px 300px at 90% 10%, rgba(6, 182, 212, 0.03), transparent 80%),
    linear-gradient(135deg, #fafbfc 0%, #ffffff 40%, #f8fafc 80%, #f1f5f9 100%);
  color: #1e293b;
  position: relative;
  overflow-x: hidden;
  padding-bottom: 2rem;
}

.dash::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    radial-gradient(circle at 25% 25%, rgba(255, 255, 255, 0.1) 0%, transparent 50%),
    radial-gradient(circle at 75% 75%, rgba(255, 255, 255, 0.08) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.dash-header {
  max-width: 1280px;
  margin: 0 auto;
  padding: 40px 28px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  position: relative;
  z-index: 1;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.today-summary {
  display: flex;
  align-items: center;
  gap: 12px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.9));
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 16px;
  padding: 12px 16px;
  backdrop-filter: blur(20px) saturate(180%);
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.04),
    0 1px 4px rgba(0, 0, 0, 0.02),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1), box-shadow 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  /* GPU加速 */
  transform: translateZ(0);
  will-change: transform, box-shadow;
}

.today-summary:hover {
  transform: translateY(-2px);
  box-shadow:
    0 8px 24px rgba(0, 0, 0, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  border-color: rgba(139, 92, 246, 0.2);
}

.today-icon {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  background: linear-gradient(135deg, #ede9fe, #d8b4fe);
  color: #6b21a8;
  display: grid;
  place-items: center;
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  transition: all 0.3s ease;
}

.today-summary:hover .today-icon {
  transform: scale(1.05);
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.today-icon svg {
  width: 18px;
  height: 18px;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
}

.today-content {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 2px;
}

.today-num {
  font-size: 18px;
  font-weight: 900;
  color: #0f172a;
  line-height: 1;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.today-summary:hover .today-num {
  color: #1e293b;
  transform: scale(1.05);
}

/* 有数据时的显眼样式 */
.today-summary.has-data {
  background: linear-gradient(135deg, rgba(34, 197, 94, 0.1), rgba(22, 163, 74, 0.08));
  border-color: rgba(34, 197, 94, 0.3);
  box-shadow:
    0 8px 32px rgba(34, 197, 94, 0.15),
    0 4px 16px rgba(34, 197, 94, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  animation: dataPulse 3s ease-in-out infinite;
  position: relative;
}

.today-summary.has-data::before {
  content: '';
  position: absolute;
  inset: -2px;
  border-radius: 18px;
  background: linear-gradient(135deg,
    rgba(34, 197, 94, 0.4),
    rgba(22, 163, 74, 0.3),
    rgba(34, 197, 94, 0.2)
  );
  opacity: 0.6;
  z-index: -1;
  animation: borderGlow 2s ease-in-out infinite alternate;
}

@keyframes dataPulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.01);
  }
}

@keyframes borderGlow {
  0% { opacity: 0.3; }
  100% { opacity: 0.8; }
}

.today-icon.has-data {
  background: linear-gradient(135deg, #22c55e, #16a34a);
  color: #ffffff;
  animation: iconBounce 0.6s ease-out;
}

@keyframes iconBounce {
  0% { transform: scale(1); }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); }
}

.today-num.has-data {
  color: #16a34a;
  font-weight: 900;
  text-shadow: 0 2px 4px rgba(34, 197, 94, 0.3);
  animation: numGlow 1s ease-out;
  /* 性能优化 */
  will-change: transform;
}

@keyframes numGlow {
  0% {
    transform: scale(1);
  }
  100% {
    transform: scale(1.05);
  }
}

.today-label {
  font-size: 11px;
  font-weight: 700;
  color: #64748b;
  letter-spacing: 0.025em;
  text-transform: uppercase;
  opacity: 0.9;
}

/* 新增指示器样式 */
.new-indicator {
  position: absolute;
  top: -4px;
  right: -4px;
  width: 12px;
  height: 12px;
  background: linear-gradient(135deg, #ef4444, #dc2626);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
  animation: indicatorPulse 1.5s ease-in-out infinite;
}

.pulse-dot {
  width: 6px;
  height: 6px;
  background: #ffffff;
  border-radius: 50%;
  animation: dotPulse 1.5s ease-in-out infinite;
}

@keyframes indicatorPulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 2px 8px rgba(239, 68, 68, 0.4);
  }
  50% {
    transform: scale(1.2);
    box-shadow: 0 4px 16px rgba(239, 68, 68, 0.6);
  }
}

@keyframes dotPulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 火热标签样式 */
.hot-badge {
  position: absolute;
  top: -8px;
  right: -8px;
  background: linear-gradient(135deg, #f97316, #ea580c);
  color: #ffffff;
  padding: 2px 6px;
  border-radius: 8px;
  font-size: 9px;
  font-weight: 800;
  letter-spacing: 0.025em;
  text-transform: uppercase;
  display: flex;
  align-items: center;
  gap: 2px;
  box-shadow: 0 2px 8px rgba(249, 115, 22, 0.4);
  animation: badgeSlideIn 0.5s ease-out;
  z-index: 10;
}

.flame-icon {
  font-size: 8px;
  animation: flameFlicker 1.2s ease-in-out infinite alternate;
}

@keyframes badgeSlideIn {
  0% {
    transform: translateX(20px) scale(0);
    opacity: 0;
  }
  100% {
    transform: translateX(0) scale(1);
    opacity: 1;
  }
}

@keyframes flameFlicker {
  0% { opacity: 1; }
  100% { opacity: 0.7; }
}

.dash-title {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  font-size: 24px;
  font-weight: 900;
  color: #0f172a;
  letter-spacing: .5px;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  background: linear-gradient(135deg, #8b5cf6, #ec4899, #06b6d4);
  box-shadow:
    0 0 0 4px rgba(139, 92, 246, 0.15),
    0 0 20px rgba(139, 92, 246, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  animation: pulse 3s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); opacity: 1; }
  50% { transform: scale(1.1); opacity: 0.8; }
}

.btn-refresh {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  padding: 12px 20px;
  border-radius: 16px;
  border: 1px solid rgba(226, 232, 240, 0.8);
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.9));
  backdrop-filter: blur(20px) saturate(180%);
  color: #475569;
  cursor: pointer;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.08),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-weight: 600;
  letter-spacing: 0.025em;
  position: relative;
  overflow: hidden;
}

.btn-refresh::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.4), transparent);
  transition: left 0.5s;
}

.btn-refresh:hover {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.98), rgba(241, 245, 249, 0.95));
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.12),
    0 6px 16px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transform: translateY(-2px);
  border-color: rgba(148, 163, 184, 0.3);
}

.btn-refresh:hover::before {
  left: 100%;
}

.btn-refresh:focus-visible {
  outline: none;
  box-shadow:
    0 0 0 3px rgba(139, 92, 246, 0.2),
    0 8px 32px rgba(0, 0, 0, 0.08);
}

.btn-refresh:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

.icon {
  width: 18px;
  height: 18px;
  stroke-width: 2.5;
  filter: drop-shadow(0 1px 1px rgba(0, 0, 0, 0.1));
}

.rotating {
  animation: rotate 1.5s linear infinite;
  filter: drop-shadow(0 0 8px rgba(139, 92, 246, 0.3));
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.cards {
  max-width: 1280px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 28px;
  padding: 36px 28px;
  position: relative;
  z-index: 1;
  align-items: start;
}

.card {
  position: relative;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.9));
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 20px;
  padding: 24px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.06),
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
  animation: fadeUp 0.6s ease both;
  backdrop-filter: blur(20px) saturate(180%);
  cursor: pointer;
}

.card::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 20px;
  padding: 1px;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.3),
    rgba(236, 72, 153, 0.2),
    rgba(34, 197, 94, 0.2),
    rgba(6, 182, 212, 0.3)
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.card::after {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(120px 80px at 20% 20%, rgba(139, 92, 246, 0.06), transparent 70%),
    radial-gradient(100px 60px at 80% 80%, rgba(236, 72, 153, 0.04), transparent 70%);
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.card:hover {
  transform: translateY(-8px) scale(1.02);
  box-shadow:
    0 20px 64px rgba(0, 0, 0, 0.12),
    0 8px 24px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  border-color: rgba(139, 92, 246, 0.2);
}

.card:hover::before {
  opacity: 1;
}

.card:hover::after {
  opacity: 1;
}
.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.icon-wrap {
  width: 48px;
  height: 48px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.6),
    inset 0 -1px 0 rgba(0, 0, 0, 0.05);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
  overflow: hidden;
}

.icon-wrap::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.2), rgba(255, 255, 255, 0.1));
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.icon-wrap svg {
  width: 22px;
  height: 22px;
  filter: drop-shadow(0 1px 2px rgba(0, 0, 0, 0.1));
  transition: transform 0.3s ease;
}

.icon-wrap:hover svg {
  transform: scale(1.1);
}

.icon-wrap.today {
  background: linear-gradient(135deg, #ede9fe, #d8b4fe);
  color: #6b21a8;
}

.icon-wrap.total {
  background: linear-gradient(135deg, #dbeafe, #bfdbfe);
  color: #1e40af;
}

.icon-wrap.pending {
  background: linear-gradient(135deg, #fef2f2, #fecaca);
  color: #dc2626;
}

.icon-wrap.processing {
  background: linear-gradient(135deg, #fffbeb, #fde68a);
  color: #d97706;
}

.icon-wrap.resolved {
  background: linear-gradient(135deg, #f0fdf4, #bbf7d0);
  color: #16a34a;
}

.icon-wrap.closed {
  background: linear-gradient(135deg, #f8fafc, #e2e8f0);
  color: #64748b;
}

.icon-wrap:hover {
  transform: translateY(-2px) scale(1.05);
}

.icon-wrap:hover::before {
  opacity: 1;
}

.title {
  color: #475569;
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.025em;
  text-transform: uppercase;
  opacity: 0.9;
}

.num {
  margin-top: 8px;
  font-size: 32px;
  font-weight: 900;
  letter-spacing: 0.025em;
  color: #0f172a;
  line-height: 1;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.card:hover .num {
  color: #1e293b;
  transform: scale(1.05);
}

.sub {
  margin-top: 6px;
  color: #64748b;
  font-size: 13px;
  font-weight: 500;
  letter-spacing: 0.025em;
}
.skeleton {
  height: 120px;
  border-radius: 20px;
  background:
    linear-gradient(135deg, rgba(248, 250, 252, 0.8), rgba(241, 245, 249, 0.6)),
    linear-gradient(90deg, rgba(226, 232, 240, 0.3) 25%, rgba(203, 213, 225, 0.4) 37%, rgba(226, 232, 240, 0.3) 63%);
  background-size: 400% 100%;
  animation: shimmer 2s ease-in-out infinite;
  border: 1px solid rgba(226, 232, 240, 0.5);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.04);
  backdrop-filter: blur(10px);
}

@keyframes shimmer {
  0% { background-position: 100% 0; }
  100% { background-position: -100% 0; }
}

@keyframes fadeUp {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.cards .card:nth-child(1) { animation-delay: 0.1s; }
.cards .card:nth-child(2) { animation-delay: 0.2s; }
.cards .card:nth-child(3) { animation-delay: 0.3s; }
.cards .card:nth-child(4) { animation-delay: 0.4s; }
.cards .card:nth-child(5) { animation-delay: 0.5s; }
.cards .card:nth-child(6) { animation-delay: 0.6s; }

.grid-panels {
  max-width: 1280px;
  margin: 0 auto 40px;
  padding: 0 28px 40px;
  display: grid;
  grid-template-columns: 1.4fr 0.9fr;
  gap: 36px;
  position: relative;
  z-index: 1;
  align-items: start;
}

.panel {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.95), rgba(248, 250, 252, 0.9));
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 24px;
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.06),
    0 4px 16px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  padding: 32px;
  animation: fadeUp 0.8s ease both;
  backdrop-filter: blur(20px) saturate(180%);
  position: relative;
  overflow: hidden;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}

.panel::before {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: 24px;
  padding: 1px;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.15),
    rgba(236, 72, 153, 0.1),
    rgba(34, 197, 94, 0.1),
    rgba(6, 182, 212, 0.15)
  );
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.panel::after {
  content: '';
  position: absolute;
  inset: 0;
  background:
    radial-gradient(200px 150px at 20% 30%, rgba(139, 92, 246, 0.03), transparent 70%),
    radial-gradient(150px 100px at 80% 70%, rgba(236, 72, 153, 0.02), transparent 70%);
  pointer-events: none;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.panel:hover {
  transform: translateY(-4px);
  box-shadow:
    0 20px 64px rgba(0, 0, 0, 0.1),
    0 8px 24px rgba(0, 0, 0, 0.06),
    inset 0 1px 0 rgba(255, 255, 255, 0.9);
  border-color: rgba(139, 92, 246, 0.2);
}

.panel:hover::before,
.panel:hover::after {
  opacity: 1;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}
.panel-title {
  font-weight: 900;
  color: #0f172a;
  letter-spacing: 0.025em;
  position: relative;
  font-size: 18px;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}

.panel-title::after {
  content: '';
  position: absolute;
  left: 0;
  right: -12px;
  bottom: -8px;
  height: 3px;
  border-radius: 2px;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.6),
    rgba(236, 72, 153, 0.4),
    rgba(34, 197, 94, 0.4),
    rgba(6, 182, 212, 0.6)
  );
  box-shadow: 0 1px 4px rgba(139, 92, 246, 0.2);
}

.panel-subtitle {
  margin: 24px 0 16px;
  color: #475569;
  font-weight: 700;
  font-size: 14px;
  letter-spacing: 0.025em;
  text-transform: uppercase;
  opacity: 0.9;
}

.panel-subtitle.with-toggle {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin: 24px 0 16px;
}

.link-btn {
  border: none;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.1), rgba(59, 130, 246, 0.05));
  color: #2563eb;
  font-weight: 700;
  cursor: pointer;
  padding: 10px 16px;
  border-radius: 12px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 14px;
  letter-spacing: 0.025em;
  border: 1px solid rgba(37, 99, 235, 0.2);
  position: relative;
  overflow: hidden;
}

.link-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.2), rgba(59, 130, 246, 0.1));
  transition: left 0.3s ease;
}

.link-btn:hover {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.15), rgba(59, 130, 246, 0.08));
  color: #1d4ed8;
  transform: translateY(-1px);
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.2);
  border-color: rgba(37, 99, 235, 0.3);
}

.link-btn:hover::before {
  left: 0;
}
.kpis {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.kpi {
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.9), rgba(241, 245, 249, 0.8));
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 16px;
  padding: 20px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(10px) saturate(180%);
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.kpi::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.05),
    rgba(236, 72, 153, 0.03),
    rgba(34, 197, 94, 0.03),
    rgba(6, 182, 212, 0.05)
  );
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.kpi:hover {
  transform: translateY(-4px) scale(1.02);
  box-shadow:
    0 12px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  border-color: rgba(139, 92, 246, 0.2);
}

.kpi:hover::before {
  opacity: 1;
}

.kpi.warn {
  border-color: rgba(245, 158, 11, 0.3);
  background: linear-gradient(135deg, rgba(255, 251, 235, 0.9), rgba(254, 249, 195, 0.8));
  box-shadow:
    0 8px 32px rgba(245, 158, 11, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
}

.kpi-label {
  color: #64748b;
  font-size: 13px;
  font-weight: 700;
  letter-spacing: 0.025em;
  text-transform: uppercase;
  opacity: 0.9;
  margin-bottom: 8px;
}

.kpi-value {
  margin-top: 8px;
  font-size: 24px;
  font-weight: 900;
  color: #0f172a;
  letter-spacing: 0.025em;
  line-height: 1;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

.kpi:hover .kpi-value {
  transform: scale(1.05);
  color: #1e293b;
}

.efficiency-kpis {
  display: grid;
  grid-template-columns: 1fr;
  gap: 20px;
}

.efficiency-kpi {
  padding: 24px 20px;
  text-align: center;
}

.efficiency-kpi .kpi-label {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 12px;
}

.efficiency-kpi .kpi-value {
  font-size: 28px;
  font-weight: 900;
  margin-bottom: 8px;
}

.efficiency-kpi .kpi-desc {
  font-size: 12px;
  color: #64748b;
  opacity: 0.8;
  font-weight: 500;
}
.bars {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.bar-row {
  display: grid;
  grid-template-columns: 32px 1fr 8fr auto;
  gap: 16px;
  align-items: center;
  padding: 8px 12px;
  border-radius: 12px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.bar-row:hover {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.02), rgba(236, 72, 153, 0.01));
  transform: translateX(4px);
}

.bar-rank {
  width: 32px;
  height: 32px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  font-weight: 900;
  color: #0f172a;
  background: linear-gradient(135deg, #eef2ff, #e0e7ff);
  border: 1px solid rgba(226, 232, 240, 0.6);
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  font-size: 14px;
  transition: all 0.3s ease;
}

.bar-row:hover .bar-rank {
  transform: scale(1.1);
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.08),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.bar-label {
  color: #334155;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-weight: 700;
  font-size: 14px;
  letter-spacing: 0.025em;
}

.bar-track {
  height: 16px;
  background: linear-gradient(135deg, rgba(241, 245, 249, 0.8), rgba(226, 232, 240, 0.6));
  border-radius: 999px;
  overflow: hidden;
  border: 1px solid rgba(226, 232, 240, 0.4);
  box-shadow: inset 0 1px 2px rgba(0, 0, 0, 0.05);
}

.bar-fill {
  height: 100%;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.8),
    rgba(236, 72, 153, 0.6),
    rgba(34, 197, 94, 0.6),
    rgba(6, 182, 212, 0.8)
  );
  border-radius: 999px;
  transition: width 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  will-change: width;
  box-shadow:
    0 2px 8px rgba(139, 92, 246, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  position: relative;
}

.bar-fill::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg,
    rgba(255, 255, 255, 0.3),
    rgba(255, 255, 255, 0.1)
  );
  border-radius: inherit;
}

.bar-value {
  display: grid;
  gap: 4px;
  justify-items: end;
  min-width: 60px;
}

.bar-count {
  color: #0f172a;
  font-weight: 900;
  font-size: 16px;
  line-height: 1;
}

.bar-perc {
  color: #64748b;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.025em;
}

.toggle {
  display: inline-flex;
  gap: 8px;
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.8), rgba(241, 245, 249, 0.6));
  border-radius: 12px;
  padding: 4px;
  border: 1px solid rgba(226, 232, 240, 0.6);
  backdrop-filter: blur(10px);
}

.tgl {
  padding: 8px 16px;
  border-radius: 8px;
  border: 1px solid transparent;
  background: transparent;
  color: #64748b;
  cursor: pointer;
  font-weight: 700;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  font-size: 13px;
  letter-spacing: 0.025em;
  position: relative;
  overflow: hidden;
}

.tgl::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.9), rgba(248, 250, 252, 0.8));
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.tgl.on {
  background: linear-gradient(135deg, rgba(37, 99, 235, 0.9), rgba(59, 130, 246, 0.8));
  color: #ffffff;
  border-color: rgba(37, 99, 235, 0.3);
  box-shadow:
    0 4px 16px rgba(37, 99, 235, 0.3),
    inset 0 1px 0 rgba(255, 255, 255, 0.2);
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.tgl.on::before {
  opacity: 1;
}

.tgl:hover:not(.on) {
  background: rgba(255, 255, 255, 0.8);
  color: #374151;
  transform: translateY(-1px);
}

.tgl:hover:not(.on)::before {
  opacity: 0.5;
}
.trend-compact {
  margin-top: 16px;
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.95), rgba(241, 245, 249, 0.9));
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 16px;
  padding: 20px;
  backdrop-filter: blur(20px) saturate(180%);
  position: relative;
  overflow: hidden;
}

.trend-compact::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.02),
    rgba(236, 72, 153, 0.01),
    rgba(34, 197, 94, 0.01),
    rgba(6, 182, 212, 0.02)
  );
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.trend-compact:hover::before {
  opacity: 1;
}

.trend-header {
  margin-bottom: 16px;
}

.trend-dates {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  padding: 0 40px;
}

.date-label {
  color: #64748b;
  font-size: 11px;
  font-weight: 600;
  letter-spacing: 0.025em;
  text-align: center;
  min-width: 24px;
}

.trend-charts {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chart-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chart-label {
  min-width: 60px;
  text-align: right;
}

.chart-bars {
  flex: 1;
  display: flex;
  align-items: end;
  gap: 4px;
  height: 32px;
  position: relative;
}

.chart-bars::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(226, 232, 240, 0.6), transparent);
}

.trend-bar-compact {
  flex: 1;
  border-radius: 2px 2px 0 0;
  box-shadow:
    0 1px 4px rgba(0, 0, 0, 0.12),
    inset 0 1px 0 rgba(255, 255, 255, 0.4);
  animation: growBarCompact 0.8s cubic-bezier(0.4, 0, 0.2, 1) both;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  min-height: 2px;
  max-height: 32px;
}

.trend-bar-compact::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg,
    rgba(255, 255, 255, 0.4),
    rgba(255, 255, 255, 0.1)
  );
  border-radius: inherit;
}

.trend-bar-compact:hover {
  transform: scaleY(1.1);
  box-shadow:
    0 2px 8px rgba(0, 0, 0, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
}

.trend-bar-compact.problems {
  background: linear-gradient(180deg,
    rgba(147, 197, 253, 0.9),
    rgba(96, 165, 250, 0.8)
  );
}

.trend-bar-compact.repairs {
  background: linear-gradient(180deg,
    rgba(134, 239, 172, 0.9),
    rgba(52, 211, 153, 0.8)
  );
}

.trend-bar-compact.resolved {
  background: linear-gradient(180deg,
    rgba(253, 230, 138, 0.9),
    rgba(250, 204, 21, 0.8)
  );
}

@keyframes growBarCompact {
  from {
    transform: scaleY(0.1);
    opacity: 0.3;
  }
  to {
    transform: scaleY(1);
    opacity: 1;
  }
}

.lg {
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.3s ease;
  cursor: pointer;
  font-size: 12px;
  font-weight: 600;
  color: #475569;
}

.lg:hover {
  transform: translateY(-1px);
  color: #334155;
}

.lg::before {
  content: '';
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 3px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
}

.lg.problems::before {
  background: linear-gradient(135deg, #60a5fa, #3b82f6);
}

.lg.repairs::before {
  background: linear-gradient(135deg, #34d399, #22c55e);
}

.lg.resolved::before {
  background: linear-gradient(135deg, #facc15, #f59e0b);
}
.activities {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.act-item {
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.95), rgba(241, 245, 249, 0.9));
  border: 1px solid rgba(226, 232, 240, 0.6);
  border-radius: 16px;
  padding: 20px;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  backdrop-filter: blur(20px) saturate(180%);
  position: relative;
  overflow: hidden;
  cursor: pointer;
}

.act-item::before {
  content: '';
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg,
    rgba(139, 92, 246, 0.02),
    rgba(236, 72, 153, 0.01),
    rgba(34, 197, 94, 0.01),
    rgba(6, 182, 212, 0.02)
  );
  border-radius: inherit;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.act-item:hover {
  transform: translateY(-4px) scale(1.01);
  box-shadow:
    0 12px 32px rgba(0, 0, 0, 0.08),
    0 4px 16px rgba(0, 0, 0, 0.04),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  border-color: rgba(139, 92, 246, 0.2);
}

.act-item:hover::before {
  opacity: 1;
}

.act-main {
  display: flex;
  align-items: center;
  gap: 16px;
  color: #0f172a;
  font-weight: 700;
  letter-spacing: 0.025em;
  flex-wrap: wrap;
}

.badge-operator {
  display: inline-flex;
  align-items: center;
  height: 28px;
  padding: 0 12px;
  border-radius: 14px;
  font-size: 13px;
  font-weight: 700;
  background: linear-gradient(135deg, rgba(238, 242, 255, 0.9), rgba(224, 231, 255, 0.8));
  color: #3730a3;
  border: 1px solid rgba(224, 231, 255, 0.6);
  box-shadow:
    0 2px 8px rgba(55, 48, 163, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.6);
  letter-spacing: 0.025em;
  transition: all 0.3s ease;
}

.badge-operator:hover {
  transform: translateY(-1px);
  box-shadow:
    0 4px 16px rgba(55, 48, 163, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
}

.act-action {
  color: #64748b;
  font-weight: 600;
  font-size: 14px;
  padding: 6px 12px;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.8), rgba(248, 250, 252, 0.6));
  border-radius: 8px;
  border: 1px solid rgba(226, 232, 240, 0.4);
  transition: all 0.3s ease;
}

.act-item:hover .act-action {
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.9), rgba(248, 250, 252, 0.8));
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.act-target {
  color: #475569;
  font-weight: 600;
  font-size: 13px;
  background: linear-gradient(135deg, rgba(241, 245, 249, 0.8), rgba(226, 232, 240, 0.6));
  padding: 4px 8px;
  border-radius: 6px;
  border: 1px solid rgba(203, 213, 225, 0.4);
  letter-spacing: 0.025em;
}

.act-sub {
  color: #94a3b8;
  font-size: 13px;
  margin-top: 8px;
  font-weight: 500;
  letter-spacing: 0.025em;
  opacity: 0.8;
}

.activities-compact {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.activities-compact .act-item {
  padding: 16px;
  border-radius: 12px;
}

.show-more {
  text-align: center;
  padding: 12px;
  margin-top: 8px;
}

.more-text {
  color: #64748b;
  font-size: 12px;
  font-weight: 500;
  opacity: 0.7;
}
.panel-actions { display: inline-flex; gap: 12px; }

/* 空状态样式 */
.empty-sub {
  color: #94a3b8;
  font-size: 14px;
  font-weight: 500;
  text-align: center;
  padding: 32px;
  background: linear-gradient(135deg, rgba(248, 250, 252, 0.6), rgba(241, 245, 249, 0.4));
  border-radius: 12px;
  border: 1px dashed rgba(226, 232, 240, 0.6);
  margin: 16px 0;
}

.panel-actions {
  display: inline-flex;
  gap: 16px;
  align-items: center;
}

/* 性能优化 */
* {
  /* 强制GPU加速 */
  transform: translateZ(0);
  backface-visibility: hidden;
  perspective: 1000px;
}

/* 优化滚动性能 */
.grid-panels,
.cards,
.activities,
.panel {
  /* 硬件加速 */
  transform: translateZ(0);
  will-change: transform;
  /* 优化滚动 */
  -webkit-overflow-scrolling: touch;
  scroll-behavior: smooth;
}

/* 优化加载状态 */
.skeleton {
  /* 避免重排 */
  contain: layout style paint;
}

/* 优化按钮交互 */
.btn-refresh,
.link-btn,
.quick-stat-item,
.card,
.panel,
.bar-row,
.trend-row,
.act-item {
  /* 预先告知浏览器可能的变化 */
  will-change: transform, opacity, box-shadow;
  /* 优化点击响应 */
  touch-action: manipulation;
}

/* 优化动画元素 */
.today-summary,
.new-indicator,
.hot-badge,
.trend-bar-compact {
  /* 单独的合成层 */
  transform: translateZ(0);
  /* 优化动画 */
  contain: layout style paint;
}

/* 无障碍支持 */
@media (prefers-reduced-motion: reduce) {
  .rotating,
  .card,
  .panel,
  .bar-fill,
  .trend-bar,
  .btn-refresh,
  .link-btn,
  .act-item,
  .kpi,
  .icon-wrap,
  .badge-operator,
  .act-action,
  .bar-row,
  .trend-row {
    animation: none !important;
    transition: none !important;
  }

  .dot {
    animation: none !important;
  }
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .dash-header {
    padding: 32px 24px 20px;
  }

  .cards {
    padding: 28px 24px;
    gap: 24px;
    grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  }

  .grid-panels {
    padding: 0 24px 28px;
    gap: 28px;
    grid-template-columns: 1.2fr 0.8fr;
  }

  .panel {
    padding: 28px;
  }

  .efficiency-kpis {
    gap: 16px;
  }

  .efficiency-kpi {
    padding: 20px 16px;
  }
}

@media (max-width: 768px) {
  .dash {
    background:
      radial-gradient(500px 350px at 25% 25%, rgba(139, 92, 246, 0.05), transparent 60%),
      radial-gradient(350px 250px at 75% 75%, rgba(236, 72, 153, 0.04), transparent 60%),
      linear-gradient(135deg, #fafbfc 0%, #ffffff 100%);
    padding-bottom: 1.5rem;
  }

  .dash-header {
    padding: 28px 20px 16px;
    flex-direction: column;
    gap: 16px;
    align-items: flex-start;
  }

  .dash-title {
    font-size: 22px;
    gap: 12px;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .today-summary {
    padding: 10px 14px;
  }

  .today-icon {
    width: 28px;
    height: 28px;
  }

  .today-icon svg {
    width: 16px;
    height: 16px;
  }

  .today-num {
    font-size: 16px;
  }

  .today-label {
    font-size: 10px;
  }

  .new-indicator {
    width: 10px;
    height: 10px;
  }

  .pulse-dot {
    width: 5px;
    height: 5px;
  }

  .hot-badge {
    padding: 1px 4px;
    font-size: 8px;
  }

  .flame-icon {
    font-size: 7px;
  }

  .cards {
    grid-template-columns: repeat(auto-fit, minmax(170px, 1fr));
    padding: 24px 20px;
    gap: 20px;
  }

  .card {
    padding: 20px;
  }

  .grid-panels {
    grid-template-columns: 1fr;
    padding: 0 20px 24px;
    gap: 24px;
  }

  .panel {
    padding: 24px;
  }

  .panel-head {
    margin-bottom: 20px;
  }

  .panel-title {
    font-size: 16px;
  }

  .efficiency-kpis {
    gap: 16px;
  }

  .efficiency-kpi {
    padding: 20px 16px;
  }

  .bars {
    gap: 12px;
  }

  .bar-row {
    padding: 8px 12px;
    gap: 12px;
  }

  .trend-compact {
    padding: 20px;
  }

  .trend-dates {
    padding: 0 24px;
  }

  .chart-group {
    gap: 10px;
  }

  .chart-label {
    min-width: 55px;
  }

  .activities-compact {
    gap: 10px;
  }

  .activities-compact .act-item {
    padding: 14px;
  }

  .act-main {
    gap: 10px;
    flex-direction: column;
    align-items: flex-start;
  }
}

@media (max-width: 480px) {
  .dash {
    padding-bottom: 1rem;
  }

  .dash-title {
    font-size: 20px;
    gap: 10px;
  }

  .dot {
    width: 10px;
    height: 10px;
  }

  .header-actions {
    gap: 12px;
  }

  .today-summary {
    padding: 8px 12px;
    gap: 8px;
  }

  .today-icon {
    width: 24px;
    height: 24px;
  }

  .today-icon svg {
    width: 14px;
    height: 14px;
  }

  .today-num {
    font-size: 14px;
  }

  .today-label {
    font-size: 9px;
  }

  .new-indicator {
    width: 8px;
    height: 8px;
    top: -3px;
    right: -3px;
  }

  .pulse-dot {
    width: 4px;
    height: 4px;
  }

  .hot-badge {
    top: -6px;
    right: -6px;
    padding: 1px 3px;
    font-size: 7px;
  }

  .flame-icon {
    font-size: 6px;
  }

  .cards {
    grid-template-columns: 1fr;
    padding: 20px 16px;
    gap: 16px;
  }

  .card {
    padding: 18px;
  }

  .icon-wrap {
    width: 44px;
    height: 44px;
  }

  .icon-wrap svg {
    width: 22px;
    height: 22px;
  }

  .title {
    font-size: 14px;
  }

  .num {
    font-size: 30px;
  }

  .sub {
    font-size: 13px;
  }

  .grid-panels {
    padding: 0 16px 20px;
    gap: 20px;
  }

  .panel {
    padding: 20px;
    border-radius: 20px;
  }

  .panel-title {
    font-size: 15px;
  }

  .efficiency-kpis {
    gap: 14px;
  }

  .efficiency-kpi {
    padding: 18px 14px;
  }

  .efficiency-kpi .kpi-value {
    font-size: 26px;
  }

  .bars {
    gap: 10px;
  }

  .bar-row {
    padding: 6px 8px;
    gap: 8px;
  }

  .trend-compact {
    padding: 16px;
  }

  .trend-dates {
    padding: 0 16px;
    margin-bottom: 8px;
  }

  .date-label {
    font-size: 10px;
    min-width: 18px;
  }

  .chart-group {
    gap: 8px;
  }

  .chart-label {
    min-width: 50px;
    font-size: 12px;
  }

  .chart-bars {
    gap: 1px;
    height: 24px;
  }

  .activities-compact {
    gap: 8px;
  }

  .activities-compact .act-item {
    padding: 12px;
  }

  .act-main {
    gap: 8px;
  }

  .badge-operator {
    height: 24px;
    font-size: 11px;
    padding: 0 10px;
  }

  .act-action {
    font-size: 13px;
  }

  .act-target {
    font-size: 12px;
  }

  .act-sub {
    font-size: 12px;
  }

  .show-more {
    padding: 8px;
  }

  .more-text {
    font-size: 11px;
  }
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .dash {
    background:
      radial-gradient(800px 600px at 20% 20%, rgba(139, 92, 246, 0.12), transparent 70%),
      radial-gradient(600px 400px at 80% 80%, rgba(236, 72, 153, 0.08), transparent 70%),
      linear-gradient(135deg, #0f172a 0%, #1e293b 50%, #334155 100%);
    color: #f8fafc;
  }

  .dash-title {
    color: #f8fafc;
  }

  .card {
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.95), rgba(51, 65, 85, 0.9));
    border-color: rgba(71, 85, 105, 0.6);
  }

  .panel {
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.95), rgba(51, 65, 85, 0.9));
    border-color: rgba(71, 85, 105, 0.6);
  }

  .trend {
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.95), rgba(51, 65, 85, 0.9));
    border-color: rgba(71, 85, 105, 0.6);
  }

  .act-item {
    background: linear-gradient(135deg, rgba(30, 41, 59, 0.95), rgba(51, 65, 85, 0.9));
    border-color: rgba(71, 85, 105, 0.6);
  }

  .kpi {
    background: linear-gradient(135deg, rgba(51, 65, 85, 0.9), rgba(71, 85, 105, 0.8));
    border-color: rgba(100, 116, 139, 0.6);
  }

  .badge-operator {
    background: linear-gradient(135deg, rgba(238, 242, 255, 0.1), rgba(224, 231, 255, 0.05));
    color: #a78bfa;
    border-color: rgba(196, 181, 253, 0.3);
  }

  .empty-sub {
    background: linear-gradient(135deg, rgba(51, 65, 85, 0.6), rgba(71, 85, 105, 0.4));
    border-color: rgba(100, 116, 139, 0.6);
    color: #94a3b8;
  }
}

/* 高对比度模式支持 */
@media (prefers-contrast: high) {
  .card,
  .panel,
  .trend,
  .act-item,
  .kpi {
    border-width: 2px;
    border-color: currentColor;
  }

  .btn-refresh,
  .link-btn,
  .tgl {
    border-width: 2px;
  }
}

/* 打印样式 */
@media print {
  .dash {
    background: white !important;
    color: black !important;
  }

  .btn-refresh,
  .link-btn {
    display: none !important;
  }

  .card,
  .panel,
  .trend,
  .act-item,
  .kpi {
    box-shadow: none !important;
    border: 1px solid #ccc !important;
    break-inside: avoid;
  }
}
</style>


