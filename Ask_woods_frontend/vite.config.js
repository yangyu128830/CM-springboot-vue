import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
// import vuetify from 'vite-plugin-vuetify'
// import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    // vuetify({ autoImport: true }),
    //vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  // 构建优化
  build: {
    // 启用代码分割
    rollupOptions: {
      output: {
        manualChunks: {
          // 将Vue相关库分离
          'vue-vendor': ['vue', 'vue-router'],
          // 将工具库分离
          'utils': ['axios'],
          // 将UI库分离
          'ui': ['@mdi/font', 'vuetify', 'element-plus']
        }
      }
    },
    // 启用压缩
    minify: 'terser',
    terserOptions: {
      compress: {
        drop_console: true, // 移除console.log
        drop_debugger: true // 移除debugger
      }
    },
    // 启用源码映射（开发时）
    sourcemap: false,
    // 设置块大小警告限制
    chunkSizeWarningLimit: 1000
  },
  // 开发服务器优化
  server: {
    // 启用HMR
    hmr: true,
    // SPA fallback - 所有路由都返回index.html
    historyApiFallback: true,
    // 端口配置
    port: 5173,
    // 主机配置
    host: 'localhost',
    // 优化代理配置 - 处理第三方cookie问题
    proxy: {
      '/auth': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        ws: false,
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('Auth proxy error:', err);
          });
        }
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 30000,
        secure: false,
        ws: false,
        // 确保不转发cookie，避免第三方cookie问题
        cookieDomainRewrite: '',
        cookiePathRewrite: '/',
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('API proxy error', err);
          });
          proxy.on('proxyReq', (proxyReq, req, res) => {
            // 移除可能导致问题的cookie头
            proxyReq.removeHeader('cookie');
            console.log('Sending API Request:', req.method, req.url);
          });
          proxy.on('proxyRes', (proxyRes, req, res) => {
            console.log('Received API Response:', proxyRes.statusCode, req.url);
          });
        }
      },
      '/route': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/building': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/api/v1/query': {
        target: 'http://localhost:3001',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/api/chat': {
        target: 'http://127.0.0.1:11434',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/user': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/upload': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
      '/debug': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 5000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      },
    }
  },
  // 优化依赖预构建
  optimizeDeps: {
    include: ['vue', 'vue-router', 'axios', 'element-plus']
  }
})
