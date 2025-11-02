<template>
  <div class="login-wrapper">
    <div class="bg-decor">
      <div class="blob b1"></div>
      <div class="blob b2"></div>
      <div class="blob b3"></div>
    </div>

    <div class="card">
      <div class="brand">
        <div class="logo-circle">CE</div>
        <h1>CE Management 管理后台</h1>
        <p>高效、稳定、安全的社区运营中枢</p>
        <div class="tags" aria-label="keywords">
          <span class="tag" v-for="(k,i) in keywords" :key="k + '-' + i">{{ k }}</span>
        </div>
      </div>

      <div class="form-area">
        <h2>欢迎回来</h2>
        <p class="sub">请使用管理员账号登录</p>
        <form @submit.prevent="submit" novalidate>
          <div class="field">
            <label>用户名</label>
            <input v-model.trim="username" autocomplete="username" placeholder="输入用户名" />
          </div>
          <div class="field">
            <label>密码</label>
            <div class="password-row">
              <input :type="showPassword ? 'text' : 'password'" v-model.trim="password" autocomplete="current-password" placeholder="输入密码" />
              <button class="toggle" type="button" @click="showPassword = !showPassword" :aria-label="showPassword ? '隐藏密码' : '显示密码'">
                <svg v-if="!showPassword" width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                  <path d="M12 5C6.5 5 2 9.5 2 12s4.5 7 10 7 10-4.5 10-7-4.5-7-10-7Z" stroke="currentColor" stroke-width="1.5"/>
                  <circle cx="12" cy="12" r="3.5" stroke="currentColor" stroke-width="1.5"/>
                </svg>
                <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
                  <path d="M3 3l18 18" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M19.5 8.5C17.7 6.6 15 5 12 5 6.5 5 2 9.5 2 12c0 1 .6 2.3 1.6 3.5" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M9.7 9.7A3.5 3.5 0 0012 15.5c1 0 1.8-.4 2.4-1" stroke="currentColor" stroke-width="1.5"/>
                </svg>
              </button>
            </div>
          </div>

          <div class="options-row">
            <label class="remember">
              <input type="checkbox" v-model="remember" aria-label="记住账号和密码" />
              记住账号和密码
            </label>
          </div>

          <button type="submit" class="submit" :disabled="loading">
            <span v-if="!loading">登录</span>
            <span v-else class="loading">
              <span class="spinner"></span>
              正在登录...
            </span>
          </button>
        </form>
        <p v-if="error" class="error">{{ error }}</p>
      </div>
    </div>
    <div class="footer">© {{ new Date().getFullYear() }} Ask Woods</div>
  </div>
  </template>

<script>
import http from '@/utils/http'
import { setToken, setUser } from '@/utils/auth'

export default {
  name: 'Login',
  data() {
    return { username: '', password: '', loading: false, error: '', showPassword: false, remember: false, keywords: ['智能AI', '社区地图', '社区活动', '设备维护'] }
  },
  created() {
    try {
      const remembered = localStorage.getItem('rememberLogin') === 'true'
      if (remembered) {
        this.username = localStorage.getItem('rememberUsername') || ''
        this.password = localStorage.getItem('rememberPassword') || ''
        this.remember = true
      }
    } catch {}
  },
  methods: {
    async submit() {
      this.error = ''
      if (!this.username || !this.password) {
        this.error = '请输入用户名和密码'
        return
      }
      this.loading = true
      try {
        const res = await http.post('/auth/login', { username: this.username, password: this.password }, {
          headers: { 'Content-Type': 'application/json' }
        })
        const token = res?.data?.data
        if (!token) throw new Error(res?.data?.msg || '登录失败')
        setToken(token)
        const infoRes = await http.get('/auth/user/info')
        const user = infoRes?.data?.data
        if (!user || !user.isSuperAdmin) {
          throw new Error('非管理员账号，无法登录后台')
        }
        setUser(user)
        if (this.remember) {
          localStorage.setItem('rememberLogin', 'true')
          localStorage.setItem('rememberUsername', this.username)
          localStorage.setItem('rememberPassword', this.password)
        } else {
          localStorage.removeItem('rememberLogin')
          localStorage.removeItem('rememberUsername')
          localStorage.removeItem('rememberPassword')
        }
        const redirect = this.$route.query.redirect || '/admin/dashboard'
        this.$router.replace(redirect)
      } catch (e) {
        this.error = e?.message || '登录失败'
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-wrapper { position: relative; min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 32px; background: radial-gradient(1200px 600px at 10% -10%, rgba(22,119,255,.08), transparent 60%), radial-gradient(1000px 500px at 110% 10%, rgba(255,159,26,.12), transparent 60%), linear-gradient(180deg, #f8f9fb 0%, #ffffff 100%); }
.bg-decor { position: absolute; inset: 0; overflow: hidden; pointer-events: none; }
.blob { position: absolute; width: 360px; height: 360px; filter: blur(60px); opacity: .35; border-radius: 50%; transform: translateZ(0); }
.blob.b1 { background: #1677ff; top: -80px; left: -80px; animation: float1 12s ease-in-out infinite; }
.blob.b2 { background: #ff9f1a; bottom: -120px; right: -80px; animation: float2 14s ease-in-out infinite; }
.blob.b3 { background: #6ee7b7; top: 40%; right: 10%; width: 260px; height: 260px; animation: float3 16s ease-in-out infinite; }

.card { position: relative; width: 100%; max-width: 980px; display: grid; grid-template-columns: 1.15fr 1fr; gap: 0; background: rgba(255,255,255,.6); backdrop-filter: saturate(160%) blur(16px); border: 1px solid rgba(255,255,255,.7); border-radius: 20px; box-shadow: 0 24px 80px rgba(0,0,0,.08), 0 8px 24px rgba(0,0,0,.04); overflow: hidden; }

.brand { position: relative; padding: 48px; background: linear-gradient(135deg, rgba(22,119,255,.95) 0%, rgba(22,119,255,.85) 30%, rgba(21,103,221,.85) 100%); color: #fff; display: flex; flex-direction: column; justify-content: center; gap: 12px; }
.brand::after { content: ""; position: absolute; inset: 0; background: radial-gradient(240px 140px at 20% 20%, rgba(255,255,255,.22), transparent 60%), radial-gradient(240px 140px at 80% 80%, rgba(255,255,255,.18), transparent 60%); pointer-events: none; }
.logo-circle { width: 56px; height: 56px; border-radius: 14px; background: #fff; color: #1677ff; display: grid; place-items: center; font-weight: 800; letter-spacing: .5px; box-shadow: 0 8px 20px rgba(255,255,255,.3); }
.brand h1 { margin: 0; font-size: 26px; font-weight: 700; letter-spacing: .3px; }
.brand p { margin: 0; opacity: .95; }
.headline-accent { position: relative; display: inline-block; padding: 0 2px; margin-right: 6px; font-weight: 800; letter-spacing: .5px; color: transparent; background-image: linear-gradient(90deg, #fff7e6, #ffd48a, #ffb860); -webkit-background-clip: text; background-clip: text; text-shadow: 0 1px 0 rgba(255,255,255,.18); }
.headline-accent::after { content: ""; position: absolute; left: 0; right: 0; bottom: -4px; height: 2px; border-radius: 2px; background: linear-gradient(90deg, rgba(255,215,130,.95), rgba(255,175,85,.95)); box-shadow: 0 6px 18px rgba(255,183,77,.35); opacity: .92; }
.tags { display: flex; gap: 8px; margin-top: 6px; flex-wrap: wrap; }
.tag { position: relative; display: inline-flex; align-items: center; height: 26px; padding: 0 10px; border-radius: 999px; color: #ffffff; font-size: 12px; border: 1px solid rgba(255,255,255,.35); backdrop-filter: saturate(160%) blur(2px); background: linear-gradient(120deg, rgba(255,255,255,.16), rgba(255,255,255,.28), rgba(255,255,255,.16)); background-size: 200% 100%; transition: transform .18s ease, box-shadow .22s ease, background-position .8s ease; overflow: hidden; }
.tag:hover { transform: translateY(-2px) scale(1.04); box-shadow: 0 10px 28px rgba(0,0,0,.18); background-position: 100% 0; }
.tag:active { transform: translateY(0) scale(0.98); }
.tag::after { content: ""; position: absolute; inset: -40% -20%; background: radial-gradient(120px 60px at center, rgba(255,255,255,.75), rgba(255,255,255,0)); transform: translateX(-120%) rotate(8deg); opacity: .0; transition: transform .7s ease, opacity .7s ease; pointer-events: none; }
.tag:hover::after { transform: translateX(120%) rotate(8deg); opacity: .9; }

.form-area { padding: 40px 40px; display: flex; flex-direction: column; justify-content: center; }
.form-area h2 { margin: 0 0 6px; color: #1b1b1b; font-weight: 700; letter-spacing: .3px; }
.form-area .sub { margin: 0 0 20px; color: #6b7280; font-size: 13px; }

form { width: 100%; max-width: 420px; }
.field { margin-bottom: 14px; }
label { display: block; margin: 8px 0 6px; color: #475569; font-size: 13px; }
input { width: 100%; height: 44px; padding: 0 12px; border: 1px solid #e5e7eb; border-radius: 10px; outline: none; background: #fff; transition: border-color .2s ease, box-shadow .2s ease, background .2s ease; }
input:hover { border-color: #d1d5db; }
input:focus { border-color: #1677ff; box-shadow: 0 0 0 4px rgba(22,119,255,.12); }

.password-row { position: relative; display: flex; align-items: center; }
.password-row input { padding-right: 40px; }
.password-row .toggle { position: absolute; right: 8px; height: 28px; width: 28px; display: grid; place-items: center; border: none; background: transparent; color: #6b7280; border-radius: 6px; transition: background .15s ease, color .15s ease; }
.password-row .toggle:hover { background: #f3f4f6; color: #374151; }

.options-row { display: flex; align-items: center; justify-content: space-between; margin: 6px 0 4px; }
.options-row .remember { display: inline-flex; align-items: center; gap: 8px; color: #6b7280; font-size: 13px; user-select: none; }
.options-row input[type="checkbox"] { width: 16px; height: 16px; }

.submit { margin-top: 10px; width: 100%; height: 44px; display: inline-flex; align-items: center; justify-content: center; gap: 10px; border: none; border-radius: 12px; background: linear-gradient(90deg, #1677ff, #0e63dd); color: #fff; font-weight: 700; letter-spacing: .3px; box-shadow: 0 10px 24px rgba(22,119,255,.35); transition: transform .06s ease, box-shadow .18s ease, filter .18s ease; }
.submit:hover { box-shadow: 0 14px 30px rgba(22,119,255,.42); filter: brightness(1.03); }
.submit:active { transform: translateY(1px); }
.submit:disabled { opacity: .7; cursor: not-allowed; box-shadow: none; }

.loading { display: inline-flex; align-items: center; gap: 10px; }
.spinner { width: 16px; height: 16px; border-radius: 50%; border: 2px solid rgba(255,255,255,.5); border-top-color: #fff; animation: spin 1s linear infinite; }

.error { margin-top: 12px; padding: 10px 12px; color: #b91c1c; background: #fef2f2; border: 1px solid #fee2e2; border-radius: 10px; font-size: 13px; }

.footer { position: absolute; bottom: 16px; left: 0; right: 0; text-align: center; color: #9ca3af; font-size: 12px; }

@keyframes spin { to { transform: rotate(360deg); } }
@keyframes float1 { 0%, 100% { transform: translate(0,0); } 50% { transform: translate(8px, 6px); } }
@keyframes float2 { 0%, 100% { transform: translate(0,0); } 50% { transform: translate(-10px, -6px); } }
@keyframes float3 { 0%, 100% { transform: translate(0,0); } 50% { transform: translate(6px, -8px); } }

@media (max-width: 960px) {
  .card { grid-template-columns: 1fr; max-width: 560px; }
  .brand { padding: 32px 28px; }
  .form-area { padding: 28px; }
}

@media (max-width: 420px) {
  .login-wrapper { padding: 20px; }
  .logo-circle { width: 48px; height: 48px; border-radius: 12px; }
  .brand h1 { font-size: 22px; }
}
</style>


