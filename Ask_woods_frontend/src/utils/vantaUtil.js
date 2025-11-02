// Vanta.js背景效果工具
// 用于管理和应用不同的背景效果

let effect = null; // 当前活跃的背景效果实例
let targetElement = null; // 目标DOM元素
let colorCache = new Map(); // 颜色缓存

// 效果名称映射表
export const effectNames = {
  globe: '星球',
  waves: '波浪',
  net: '网络',
  cells: '细胞',
  halo: '光环',
  dots: '点阵',
  none: '默认'
};

// 各效果的默认配置
const effectConfigs = {
  globe: {
    backgroundColor: 0x000000,
    color: 0xff9800,
    color2: 0x2196f3,
    size: 0.8,
    minHeight: 200,
    minWidth: 200,
    scale: 1.0,
    scaleMobile: 1.0,
    mouseControls: true,
    touchControls: true,
  },
  waves: {
    minHeight: 200,
    minWidth: 200,
    scale: 1.0,
    scaleMobile: 1.0,
    color: 0x1976d2,
    shininess: 30,
    waveHeight: 15,
    waveSpeed: 0.75,
    zoom: 0.9
  },
  net: {
    backgroundColor: 0x222222,
    color: 0xff9800,
    points: 10,
    maxDistance: 20,
    spacing: 15,
    minHeight: 200,
    minWidth: 200,
    scale: 1.0,
    scaleMobile: 1.0,
  },
  cells: {
    minHeight: 200,
    minWidth: 200,
    scale: 1.0,
    scaleMobile: 1.0,
    color1: 0xff9800,
    color2: 0x2196f3,
    size: 2.0,
    speed: 1.0
  },
  halo: {
    minHeight: 200,
    minWidth: 200,
    scale: 1.0,
    scaleMobile: 1.0,
    backgroundColor: 0x0d47a1,
    amplitudeFactor: 2.0,
    xOffset: 0.25,
    yOffset: 0.25,
    size: 1.5
  },
  dots: {
    minHeight: 200,
    minWidth: 200,
    scale: 1.0,
    scaleMobile: 1.0,
    color: 0xff9800,
    color2: 0x2196f3,
    backgroundColor: 0x222222,
    size: 3,
    spacing: 35,
    showLines: true
  }
};

/**
 * 初始化背景效果
 * @param {string} effectName - 效果名称
 * @param {HTMLElement} element - 目标DOM元素
 */
export function initEffect(effectName = 'none', element = document.body) {
  // 如果已有效果，先销毁
  if (effect) {
    effect.destroy();
    effect = null;
  }

  // 如果选择了"none"（默认），则不应用效果
  if (effectName === 'none') {
    // 清除可能存在的背景样式
    if (element) {
      element.style.background = '';
    }
    localStorage.setItem('vantaEffect', 'none');
    return;
  }

  // 保存目标元素引用
  targetElement = element;

  // 检查是否已加载VANTA和THREE
  if (typeof window.VANTA === 'undefined') {
    console.warn('VANTA 未加载，跳过背景效果');
    return;
  }
  
  if (typeof window.THREE === 'undefined') {
    console.warn('THREE.js 未加载，跳过背景效果');
    return;
  }

  // 获取效果配置
  const config = { ...effectConfigs[effectName] };
  if (!config) {
    console.warn(`未知效果: ${effectName}`);
    return;
  }
  
  // 应用主题颜色（使用缓存）
  applyThemeColor(config);

  // 根据效果名称创建对应的效果
  try {
    switch (effectName) {
      case 'globe':
        effect = window.VANTA.GLOBE({
          el: element,
          ...config
        });
        break;
      case 'waves':
        effect = window.VANTA.WAVES({
          el: element,
          ...config
        });
        break;
      case 'net':
        effect = window.VANTA.NET({
          el: element,
          ...config
        });
        break;
      case 'cells':
        effect = window.VANTA.CELLS({
          el: element,
          ...config
        });
        break;
      case 'halo':
        effect = window.VANTA.HALO({
          el: element,
          ...config
        });
        break;
      case 'dots':
        effect = window.VANTA.DOTS({
          el: element,
          ...config
        });
        break;
      default:
        console.warn(`未知效果: ${effectName}`);
        return;
    }
    
    // 保存当前效果名称到localStorage
    localStorage.setItem('vantaEffect', effectName);
    
    console.log(`已应用背景效果: ${effectNames[effectName] || effectName}`);
  } catch (error) {
    console.error(`应用背景效果失败: ${error.message}`);
    // 应用失败时设置一个备用背景
    if (element) {
      element.style.background = 'linear-gradient(135deg, #222, #333)';
    }
  }
}

/**
 * 应用主题颜色（优化版本，使用缓存）
 * @param {Object} config - 效果配置对象
 */
function applyThemeColor(config) {
  try {
    const root = document.documentElement;
    const primaryColor = getComputedStyle(root).getPropertyValue('--primary').trim();
    const secondaryColor = getComputedStyle(root).getPropertyValue('--secondary').trim();
    
    // 使用缓存的颜色转换
    if (primaryColor && config.color !== undefined) {
      config.color = getCachedColor(primaryColor);
    }
    if (secondaryColor && config.color2 !== undefined) {
      config.color2 = getCachedColor(secondaryColor);
    }
  } catch (error) {
    console.warn('应用主题颜色失败:', error);
  }
}

/**
 * 获取缓存的颜色值
 * @param {string} color - CSS颜色字符串
 * @returns {number} 十六进制数值
 */
function getCachedColor(color) {
  if (colorCache.has(color)) {
    return colorCache.get(color);
  }
  
  const hexValue = hexToNumber(color);
  colorCache.set(color, hexValue);
  return hexValue;
}

/**
 * 设置背景效果
 * @param {string} effectName - 效果名称
 * @param {HTMLElement} element - 目标元素
 */
export function setEffect(effectName, element = document.body) {
  // 如果没有指定效果名称，则使用保存的效果或默认效果
  if (!effectName) {
    effectName = localStorage.getItem('vantaEffect') || 'none';
  }

  /* 透明模式：当选择的背景效果不是 "none" 时，
     给 <html> 元素添加 transparent-mode 类，
     以便通过全局 CSS 将页面容器背景设为透明，最大化展示动画。*/
  const root = document.documentElement;
  if (effectName === 'none') {
    root.classList.remove('transparent-mode');
  } else {
    root.classList.add('transparent-mode');
  }

  // 初始化效果
  initEffect(effectName, element);
}

/**
 * 销毁当前背景效果
 */
export function destroy() {
  if (effect) {
    effect.destroy();
    effect = null;
  }
  
  // 如果有目标元素，清除其背景
  if (targetElement) {
    targetElement.style.background = '';
  }
  
  // 清除透明模式
  document.documentElement.classList.remove('transparent-mode');
}

/**
 * 将CSS颜色转换为十六进制数值
 * @param {string} color - CSS颜色字符串 (如 "#ff9800" 或 "rgb(255, 152, 0)")
 * @returns {number} 十六进制数值
 */
function hexToNumber(color) {
  // 处理rgb或rgba格式
  if (color.startsWith('rgb')) {
    const rgbMatch = color.match(/\d+/g);
    if (rgbMatch && rgbMatch.length >= 3) {
      const r = parseInt(rgbMatch[0]);
      const g = parseInt(rgbMatch[1]);
      const b = parseInt(rgbMatch[2]);
      return (r << 16) + (g << 8) + b;
    }
  }
  
  // 处理十六进制格式
  if (color.startsWith('#')) {
    return parseInt(color.substring(1), 16);
  }
  
  // 如果无法解析，返回默认颜色
  return 0xff9800; // 默认橙色
}

/**
 * 初始化背景
 */
export function init() {
  // 从localStorage获取保存的效果，如果没有则使用默认效果
  const savedEffect = localStorage.getItem('vantaEffect') || 'none';
  setEffect(savedEffect);
}

/**
 * 为特定Vue页面重新挂载背景效果
 * @param {String} selector  - 该页面用作背景的容器选择器。例如 '.page-background'
 */
export function reattachEffectFor(selector) {
  const el = document.querySelector(selector) || document.body;
  const effectName = localStorage.getItem('vantaEffect') || 'none';
  setEffect(effectName, el);
}

export default {
  setEffect,
  destroy,
  init,
  effectNames
}; 