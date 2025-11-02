import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    host: 'localhost',
    port: 5180,
    proxy: {
      '/auth': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 15000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/',
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('Admin Auth proxy error:', err);
          });
          proxy.on('proxyReq', (proxyReq, req, res) => {
            proxyReq.removeHeader('cookie');
          });
        }
      },
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 30000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/',
        configure: (proxy, options) => {
          proxy.on('error', (err, req, res) => {
            console.log('Admin API proxy error:', err);
          });
          proxy.on('proxyReq', (proxyReq, req, res) => {
            proxyReq.removeHeader('cookie');
          });
        }
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        timeout: 30000,
        secure: false,
        cookieDomainRewrite: '',
        cookiePathRewrite: '/'
      }
    }
  },
  build: {
    sourcemap: false
  }
})


