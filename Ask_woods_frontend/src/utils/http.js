import axios from 'axios';

// 创建axios实例
const instance = axios.create({
  baseURL: '', // 不设置基础路径，由Vite代理处理
  timeout: 30000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json',
  },
});

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    // 从localStorage获取token
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// 响应拦截器
instance.interceptors.response.use(
  (response) => {
    // 处理响应数据
    return response;
  },
  (error) => {
    // 处理响应错误
    if (error.response) {
      const { status, data } = error.response;

      // 处理不同状态码的错误
      switch (status) {
        case 401:
          // Token过期，清除本地token并跳转登录页
          localStorage.removeItem('token');
          localStorage.removeItem('user');
          window.location.href = '/login';
          break;
        case 403:
          console.error('权限不足');
          break;
        case 404:
          console.error('请求的资源不存在');
          break;
        case 500:
          console.error('服务器内部错误');
          break;
        default:
          console.error(`请求失败 (${status})`);
      }

      // 返回更友好的错误信息
      const errorMessage = data?.message || `请求失败 (${status})`;
      return Promise.reject(new Error(errorMessage));
    } else if (error.request) {
      // 网络错误
      console.error('网络连接失败');
      return Promise.reject(new Error('网络连接失败，请检查网络后重试'));
    } else {
      // 其他错误
      console.error('请求配置错误:', error.message);
      return Promise.reject(error);
    }
  }
);

// HTTP请求方法封装
const http = {
  // GET请求
  get(url, params = {}, config = {}) {
    return instance.get(url, { ...config, params });
  },

  // POST请求
  post(url, data = {}, config = {}) {
    return instance.post(url, data, config);
  },

  // PUT请求
  put(url, data = {}, config = {}) {
    return instance.put(url, data, config);
  },

  // DELETE请求
  delete(url, config = {}) {
    return instance.delete(url, config);
  },

  // PATCH请求
  patch(url, data = {}, config = {}) {
    return instance.patch(url, data, config);
  },

  // 上传文件
  upload(url, formData, config = {}) {
    return instance.post(url, formData, {
      ...config,
      headers: {
        'Content-Type': 'multipart/form-data',
        ...config.headers,
      },
    });
  },
};

export default http;
