// 性能优化工具

/**
 * 防抖函数
 * @param {Function} func - 要防抖的函数
 * @param {number} wait - 等待时间（毫秒）
 * @param {boolean} immediate - 是否立即执行
 * @returns {Function} 防抖后的函数
 */
export function debounce(func, wait, immediate = false) {
  let timeout;
  return function executedFunction(...args) {
    const later = () => {
      timeout = null;
      if (!immediate) func(...args);
    };
    const callNow = immediate && !timeout;
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
    if (callNow) func(...args);
  };
}

/**
 * 节流函数
 * @param {Function} func - 要节流的函数
 * @param {number} limit - 限制时间（毫秒）
 * @returns {Function} 节流后的函数
 */
export function throttle(func, limit) {
  let inThrottle;
  return function(...args) {
    if (!inThrottle) {
      func.apply(this, args);
      inThrottle = true;
      setTimeout(() => inThrottle = false, limit);
    }
  };
}

/**
 * 图片懒加载
 * @param {string} selector - 图片选择器
 */
export function lazyLoadImages(selector = 'img[data-src]') {
  const images = document.querySelectorAll(selector);
  
  const imageObserver = new IntersectionObserver((entries, observer) => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        const img = entry.target;
        img.src = img.dataset.src;
        img.removeAttribute('data-src');
        observer.unobserve(img);
      }
    });
  });

  images.forEach(img => imageObserver.observe(img));
}

/**
 * 预加载关键资源
 * @param {Array} urls - 要预加载的URL数组
 */
export function preloadResources(urls) {
  urls.forEach(url => {
    const link = document.createElement('link');
    link.rel = 'preload';
    link.href = url;
    link.as = url.endsWith('.js') ? 'script' : 'style';
    document.head.appendChild(link);
  });
}

/**
 * 缓存管理
 */
export class CacheManager {
  constructor(maxSize = 100) {
    this.cache = new Map();
    this.maxSize = maxSize;
  }

  set(key, value) {
    if (this.cache.size >= this.maxSize) {
      const firstKey = this.cache.keys().next().value;
      this.cache.delete(firstKey);
    }
    this.cache.set(key, value);
  }

  get(key) {
    return this.cache.get(key);
  }

  has(key) {
    return this.cache.has(key);
  }

  clear() {
    this.cache.clear();
  }
}

/**
 * 性能监控
 */
export class PerformanceMonitor {
  constructor() {
    this.metrics = {};
  }

  startTimer(name) {
    this.metrics[name] = performance.now();
  }

  endTimer(name) {
    if (this.metrics[name]) {
      const duration = performance.now() - this.metrics[name];
      console.log(`${name} took ${duration.toFixed(2)}ms`);
      delete this.metrics[name];
      return duration;
    }
  }

  measurePageLoad() {
    window.addEventListener('load', () => {
      const navigation = performance.getEntriesByType('navigation')[0];
      console.log('Page load time:', navigation.loadEventEnd - navigation.loadEventStart);
    });
  }
}

/**
 * 优化DOM操作
 * @param {Function} callback - 要执行的回调函数
 */
export function batchDOMUpdates(callback) {
  // 使用requestAnimationFrame来批量DOM更新
  requestAnimationFrame(() => {
    callback();
  });
}

/**
 * 内存清理
 */
export function cleanupMemory() {
  // 清理事件监听器
  const elements = document.querySelectorAll('*');
  elements.forEach(element => {
    const clone = element.cloneNode(true);
    element.parentNode.replaceChild(clone, element);
  });
}

// 导出默认实例
export const cacheManager = new CacheManager();
export const performanceMonitor = new PerformanceMonitor();

export default {
  debounce,
  throttle,
  lazyLoadImages,
  preloadResources,
  cacheManager,
  performanceMonitor,
  batchDOMUpdates,
  cleanupMemory
};
