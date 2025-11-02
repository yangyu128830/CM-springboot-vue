// 主题工具 - 用于管理和应用不同的主题样式
// 主题会影响指定容器内的组件和字体样式

// 主题定义 - 每个主题包含一组CSS变量
const themes = {
  default: {
    '--primary': '#ff9800',
    '--primary-light': '#ffb74d',
    '--primary-dark': '#f57c00',
    '--secondary': '#2196f3',
    '--card-bg': '#ffffff',
    '--text-primary': '#333333',
    '--text-secondary': '#666666',
    '--text-light': '#999999',
    '--bg-main': '#f5f5f5',
    '--btn-green': '#4caf50',
    '--btn-blue': '#2196f3',
    '--btn-yellow': '#ffc107',
    '--btn-orange': '#ff9800',
    '--accent-bg': '#FFE082',
    '--border-color': '#e0e0e0',
    '--shadow-color': 'rgba(0,0,0,0.1)',
    '--font-family': "'PingFang SC', 'Helvetica Neue', Helvetica, Arial, sans-serif",
    '--font-weight-normal': '400',
    '--font-weight-bold': '600',
    '--border-radius': '12px',
  },
  dark: {
    '--primary': '#ff9800',
    '--primary-light': '#ffb74d',
    '--primary-dark': '#f57c00',
    '--secondary': '#64b5f6',
    '--card-bg': '#333333',
    '--text-primary': '#f5f5f5',
    '--text-secondary': '#cccccc',
    '--text-light': '#999999',
    '--bg-main': '#222222',
    '--btn-green': '#388e3c',
    '--btn-blue': '#1976d2',
    '--btn-yellow': '#ffa000',
    '--btn-orange': '#f57c00',
    '--accent-bg': '#424242',
    '--border-color': '#444444',
    '--shadow-color': 'rgba(0,0,0,0.3)',
    '--font-family': "'PingFang SC', 'Helvetica Neue', Helvetica, Arial, sans-serif",
    '--font-weight-normal': '400',
    '--font-weight-bold': '600',
    '--border-radius': '12px',
  },
  pink: {
    '--primary': '#e91e63',
    '--primary-light': '#f48fb1',
    '--primary-dark': '#c2185b',
    '--secondary': '#9c27b0',
    '--card-bg': '#ffffff',
    '--text-primary': '#333333',
    '--text-secondary': '#666666',
    '--text-light': '#999999',
    '--bg-main': '#fce4ec',
    '--btn-green': '#4caf50',
    '--btn-blue': '#9c27b0',
    '--btn-yellow': '#ffc107',
    '--btn-orange': '#e91e63',
    '--accent-bg': '#FFD3E0',
    '--border-color': '#f8bbd0',
    '--shadow-color': 'rgba(233,30,99,0.1)',
    '--font-family': "'PingFang SC', 'Helvetica Neue', Helvetica, Arial, sans-serif",
    '--font-weight-normal': '400',
    '--font-weight-bold': '600',
    '--border-radius': '12px',
  }
};

// 主题名称映射
export const themeNames = {
  default: '默认',
  dark: '暗黑',
  pink: '粉色'
};

// 应用主题到指定容器（新方法）
export function applyThemeToContainer(themeName, container) {
  // 如果主题不存在，使用默认主题
  const theme = themes[themeName] || themes.default;
  
  if (!container) {
    console.error('容器元素未提供');
    return;
  }
  
  // 清除之前的主题类
  container.classList.remove('theme-default', 'theme-dark', 'theme-pink');
  // 清除旧 data-theme
  if (container.hasAttribute('data-theme')) {
    container.removeAttribute('data-theme');
  }
  // 添加新主题类
  container.classList.add(`theme-${themeName}`);
  container.setAttribute('data-theme', themeName);
  
  // 只应用背景相关的CSS变量到容器
  const backgroundVars = {
    '--bg-main': theme['--bg-main'],
    '--accent-bg': theme['--accent-bg']
  };
  
  Object.entries(backgroundVars).forEach(([key, value]) => {
    container.style.setProperty(key, value);
  });
  
  // 根据主题只调整背景颜色
  adjustBackgroundOnly(themeName, container);
  
  // 保存当前主题到localStorage
  localStorage.setItem('appTheme', themeName);
}

// 全局应用主题到所有页面（新方法）
export function applyThemeGlobally(themeName) {
  // 保存主题到localStorage
  localStorage.setItem('appTheme', themeName);
  
  // 查找所有符合393x852尺寸的容器并应用主题
  const containers = findMobileContainers();
  
  containers.forEach(container => {
    applyThemeToContainer(themeName, container);
  });
  
  // 触发自定义事件，通知其他组件主题已更改
  window.dispatchEvent(new CustomEvent('themeChanged', { 
    detail: { theme: themeName } 
  }));
}

// 查找所有符合393x852尺寸的移动容器
function findMobileContainers() {
  const containers = [];
  
  // 查找所有具有mobile-container类的元素
  const mobileContainers = document.querySelectorAll('.mobile-container');
  
  mobileContainers.forEach(container => {
    // 检查容器尺寸是否符合要求（允许一定的误差）
    const rect = container.getBoundingClientRect();
    const width = rect.width;
    const height = rect.height;
    
    // 检查是否是393x852尺寸的容器（允许±10px的误差）
    if (Math.abs(width - 393) <= 10 && Math.abs(height - 852) <= 10) {
      containers.push(container);
    }
  });
  
  return containers;
}

// 自动应用当前主题到新加载的页面（新方法）
export function autoApplyThemeToNewPage() {
  const currentTheme = localStorage.getItem('appTheme') || 'default';
  
  // 延迟执行，确保DOM已完全加载
  setTimeout(() => {
    const containers = findMobileContainers();
    
    containers.forEach(container => {
      // 检查容器是否已经应用了主题
      if (!container.hasAttribute('data-theme')) {
        applyThemeToContainer(currentTheme, container);
      }
    });
  }, 100);
}

// 只调整背景颜色，不影响其他元素
function adjustBackgroundOnly(themeName, container) {
  // 只改变容器的背景颜色
  if (themeName === 'dark') {
    container.style.backgroundColor = '#222222';
  } else if (themeName === 'pink') {
    container.style.backgroundColor = '#fce4ec';
  } else {
    // 默认主题保持原来的米黄色背景
    container.style.backgroundColor = '#FFFDE7';
  }
}

// 应用主题到全局（保留原有方法，但不再使用）
export function applyTheme(themeName) {
  // 如果主题不存在，使用默认主题
  const theme = themes[themeName] || themes.default;
  
  // 应用主题变量到根元素
  const root = document.documentElement;
  
  // 清除之前的主题类
  root.classList.remove('theme-default', 'theme-dark', 'theme-pink');
  // 清除旧 data-theme
  if (root.hasAttribute('data-theme')) {
    root.removeAttribute('data-theme');
  }
  // 添加新主题类
  root.classList.add(`theme-${themeName}`);
  
  // 应用CSS变量
  Object.entries(theme).forEach(([key, value]) => {
    root.style.setProperty(key, value);
  });
  
  // 保存当前主题到localStorage
  localStorage.setItem('appTheme', themeName);
  
  // 根据主题调整其他全局样式
  adjustGlobalStyles(themeName);
}

// 初始化主题
export function initTheme() {
  // 从localStorage获取保存的主题，如果没有则使用默认主题
  const savedTheme = localStorage.getItem('appTheme') || 'default';
  applyTheme(savedTheme);
}

// 调整全局样式（保留原有方法，但不再使用）
function adjustGlobalStyles(themeName) {
  // 根据主题调整body背景色
  const body = document.body;
  
  if (themeName === 'dark') {
    body.style.backgroundColor = '#222222';
    body.style.color = '#f5f5f5';
  } else if (themeName === 'pink') {
    body.style.backgroundColor = '#fce4ec';
    body.style.color = '#333333';
  } else {
    body.style.backgroundColor = '#f5f5f5';
    body.style.color = '#333333';
  }
  
  // 调整全局字体
  body.style.fontFamily = themes[themeName]['--font-family'];
  
  // 调整按钮样式
  const buttons = document.querySelectorAll('button');
  buttons.forEach(button => {
    if (!button.classList.contains('effect-btn') && 
        !button.classList.contains('theme-btn') && 
        !button.classList.contains('action-btn')) {
      button.style.borderRadius = themes[themeName]['--border-radius'];
    }
  });
  
  // 调整输入框样式
  const inputs = document.querySelectorAll('input');
  inputs.forEach(input => {
    input.style.borderRadius = themes[themeName]['--border-radius'];
    input.style.borderColor = themes[themeName]['--border-color'];
  });
  
  // 调整卡片样式
  const cards = document.querySelectorAll('.card, .profile-section, .settings-container');
  cards.forEach(card => {
    card.style.backgroundColor = themes[themeName]['--card-bg'];
    card.style.boxShadow = `0 2px 8px ${themes[themeName]['--shadow-color']}`;
  });
}

export default {
  applyTheme,
  applyThemeToContainer,
  applyThemeGlobally,
  autoApplyThemeToNewPage,
  initTheme,
  themeNames
}; 