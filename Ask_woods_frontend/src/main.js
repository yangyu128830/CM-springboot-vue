import { createApp, nextTick } from 'vue'
import App from './App.vue'
import router from './router'
import './assets/main.css'
import 'element-plus/dist/index.css'
import themeUtil from './utils/themeUtil'
import vantaUtil from './utils/vantaUtil'
import axios from 'axios'
import authManager from './utils/auth.js'
import httpInterceptor from './utils/httpInterceptor.js'
import './utils/testJwt.js' // Import test utilities

// 配置axios全局拦截器
axios.interceptors.request.use(
  config => {
    // 从localStorage获取token
    const token = authManager.getToken();
    if (token && authManager.isAuthenticated()) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    return Promise.reject(error);
  }
);

// 响应拦截器，处理token过期的情况
axios.interceptors.response.use(
  response => {
    return response;
  },
  error => {
    if (error.response && error.response.status === 401) {
      // token过期或无效，使用authManager处理
      console.log('Token expired, redirecting to login');
      authManager.redirectToLogin('登录已过期，请重新登录');
    }
    return Promise.reject(error);
  }
);

// 创建Vue应用
const app = createApp(App)

// 使用路由
app.use(router)

// 性能优化：缓存背景效果状态
let currentEffect = null;
let currentTarget = null;
let isInitialized = false;

// 初始化主题和背景
document.addEventListener('DOMContentLoaded', () => {
  // 初始化主题
  themeUtil.initTheme();
  
  // 延迟初始化背景，等待Vanta脚本加载完成
  if (typeof VANTA !== 'undefined') {
    initBackground();
  } else {
    // 监听Vanta加载完成事件
    window.addEventListener('vantaLoaded', () => {
      initBackground();
    });
  }
  
  // 自动应用当前主题到所有页面
  setTimeout(() => {
    themeUtil.autoApplyThemeToNewPage();
  }, 200);
});

// 初始化背景效果
function initBackground() {
  if (isInitialized) return;
  
  const savedEffect = localStorage.getItem('vantaEffect') || 'none';
  currentEffect = savedEffect;
  
  // 找到合适的容器
  const target = findTargetContainer();
  if (target) {
    currentTarget = target;
    vantaUtil.setEffect(savedEffect, target);
  }
  
  isInitialized = true;
  
  // 通知应用加载完成
  window.dispatchEvent(new CustomEvent('appLoaded'));
}

// 查找目标容器
function findTargetContainer() {
  const selectors = [
    '.vanta-container',
    '.activity-mobile-container',
    '.utils-bg',
    '.edit-bg',
    '.change-bg',
    '.mobile-container',
  ];

  for (const sel of selectors) {
    const target = document.querySelector(sel);
    if (target) return target;
  }
  
  return document.body;
}

// 优化的路由切换处理
router.afterEach(() => {
  nextTick(() => {
    const effect = localStorage.getItem('vantaEffect') || 'none';
    const target = findTargetContainer();
    
    // 只有当效果或目标发生变化时才重新应用
    if (effect !== currentEffect || target !== currentTarget) {
      currentEffect = effect;
      currentTarget = target;
      
      // 使用防抖，避免频繁切换
      clearTimeout(window.vantaTimeout);
      window.vantaTimeout = setTimeout(() => {
        if (typeof VANTA !== 'undefined') {
          vantaUtil.setEffect(effect, target);
        }
      }, 100);
    }
    
    // 路由切换后自动应用当前主题
    setTimeout(() => {
      themeUtil.autoApplyThemeToNewPage();
    }, 150);
  });
});

// 挂载应用
app.mount('#app')
