// JWT Token Management Utility
class AuthManager {
  constructor() {
    this.refreshPromise = null;
    this.isRefreshing = false;
    this.cookieWarningShown = false;
    // Store reference to original fetch to avoid infinite recursion with interceptor
    // Bind fetch to window to maintain proper context
    this.originalFetch = window.fetch.bind(window);
    this.checkCookieSupport();
  }

  // 检查浏览器对localStorage的支持
  checkCookieSupport() {
    try {
      const testKey = '__test_localStorage__';
      localStorage.setItem(testKey, 'test');
      localStorage.removeItem(testKey);
      console.log('localStorage is available');
    } catch (e) {
      console.warn('localStorage is not available:', e);
      this.showStorageWarning();
    }
  }

  // 显示存储警告
  showStorageWarning() {
    if (typeof window !== 'undefined' && window.alert && !this.cookieWarningShown) {
      this.cookieWarningShown = true;
      alert('警告：浏览器可能阻止了本地存储功能。请检查浏览器的隐私设置，确保允许本地存储以正常使用应用。');
    }
  }

  // Check if token is expired
  isTokenExpired(token) {
    if (!token) return true;

    try {
      // Decode JWT payload (without verification on frontend)
      const payload = JSON.parse(atob(token.split('.')[1]));
      const currentTime = Math.floor(Date.now() / 1000);

      // Add 5-minute buffer before actual expiration
      return payload.exp < (currentTime + 300);
    } catch (error) {
      console.error('Token decode error:', error);
      return true;
    }
  }

  // Get stored token
  getToken() {
    try {
      return localStorage.getItem('token');
    } catch (error) {
      console.error('Failed to get token from localStorage:', error);
      this.showStorageWarning();
      return null;
    }
  }

  // Check if user is authenticated
  isAuthenticated() {
    const token = this.getToken();
    return token && !this.isTokenExpired(token);
  }

  // Clear all authentication data
  clearAuthData() {
    try {
      localStorage.removeItem('token');
      localStorage.removeItem('userId');
      localStorage.removeItem('userUsername');
      localStorage.removeItem('userNickname');
      localStorage.removeItem('userPhone');
      localStorage.removeItem('userEmail');
      localStorage.removeItem('userGender');
      localStorage.removeItem('userAvatar');
      localStorage.removeItem('userCreateAt');
      localStorage.removeItem('userIsSuperAdmin');
    } catch (error) {
      console.error('Failed to clear auth data from localStorage:', error);
      this.showStorageWarning();
    }
  }

  // Store user data safely
  storeUserData(userData) {
    try {
      if (userData.token) localStorage.setItem('token', userData.token);
      if (userData.id) localStorage.setItem('userId', userData.id);
      if (userData.username) localStorage.setItem('userUsername', userData.username);
      if (userData.nickname) localStorage.setItem('userNickname', userData.nickname);
      if (userData.phone) localStorage.setItem('userPhone', userData.phone);
      if (userData.email) localStorage.setItem('userEmail', userData.email);
      if (userData.gender !== undefined) localStorage.setItem('userGender', userData.gender);
      if (userData.avatar) localStorage.setItem('userAvatar', userData.avatar);
      if (userData.createAt) localStorage.setItem('userCreateAt', userData.createAt);
      if (userData.isSuperAdmin !== undefined) localStorage.setItem('userIsSuperAdmin', userData.isSuperAdmin);
    } catch (error) {
      console.error('Failed to store user data in localStorage:', error);
      this.showStorageWarning();
    }
  }

  // Refresh token
  async refreshToken() {
    if (this.isRefreshing) {
      return this.refreshPromise;
    }

    this.isRefreshing = true;

    this.refreshPromise = new Promise(async (resolve, reject) => {
      try {
        const token = this.getToken();
        if (!token) {
          throw new Error('No token available');
        }

        // Attempt to refresh token by making a request to a refresh endpoint
        // Since the backend doesn't have a dedicated refresh endpoint,
        // we'll use the user info endpoint as a way to validate the token
        const response = await this.originalFetch('/auth/user/info', {
          method: 'GET',
          headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/json'
          }
        });

        if (response.ok) {
          // Token is still valid, return current token
          resolve(token);
        } else if (response.status === 401) {
          // Token is expired, redirect to login
          this.clearAuthData();
          reject(new Error('Token expired'));
        } else {
          reject(new Error('Token refresh failed'));
        }
      } catch (error) {
        this.clearAuthData();
        reject(error);
      } finally {
        this.isRefreshing = false;
        this.refreshPromise = null;
      }
    });

    return this.refreshPromise;
  }

  // Make authenticated request with automatic token refresh
  async makeAuthenticatedRequest(url, options = {}) {
    const token = this.getToken();

    if (!token) {
      throw new Error('No authentication token available');
    }

    // Check if token needs refresh
    if (this.isTokenExpired(token)) {
      try {
        await this.refreshToken();
      } catch (error) {
        // Token refresh failed, redirect to login
        this.redirectToLogin('登录已过期，请重新登录');
        throw error;
      }
    }

    try {
      // Make the actual request using original fetch to avoid recursion
      const response = await this.originalFetch(url, {
        ...options,
        headers: {
          ...options.headers,
          'Authorization': `Bearer ${this.getToken()}`,
          'Content-Type': 'application/json'
        }
      });

      // Handle 401 responses (token expired during request)
      if (response.status === 401) {
        this.clearAuthData();
        this.redirectToLogin('登录已过期，请重新登录');
        throw new Error('Authentication failed');
      }

      return response;
    } catch (error) {
      // Handle network errors or CORS issues
      if (error.name === 'TypeError' && error.message.includes('fetch')) {
        console.error('Network or CORS error:', error);
        throw new Error('网络连接失败，请检查网络连接或浏览器设置');
      }
      throw error;
    }
  }

  // Redirect to login with message
  redirectToLogin(message = '请重新登录') {
    this.clearAuthData();

    // Show alert and redirect
    if (typeof window !== 'undefined' && window.alert) {
      alert(message);
    }

    // Redirect to login page
    if (typeof window !== 'undefined' && window.location) {
      window.location.href = '/login1';
    }
  }

  // Logout user
  logout() {
    this.clearAuthData();
    this.redirectToLogin('已退出登录');
  }

  // Token expiration warning system
  startTokenExpirationWarning() {
    // Check token expiration every 5 minutes
    setInterval(() => {
      if (this.isAuthenticated()) {
        const token = this.getToken();
        if (this.isTokenExpired(token)) {
          this.redirectToLogin('登录已过期，请重新登录');
        } else {
          // Check if token will expire in the next 30 minutes
          const payload = JSON.parse(atob(token.split('.')[1]));
          const currentTime = Math.floor(Date.now() / 1000);
          const timeUntilExpiry = payload.exp - currentTime;
          const thirtyMinutes = 30 * 60; // 30 minutes in seconds

          if (timeUntilExpiry <= thirtyMinutes && timeUntilExpiry > 0) {
            this.showExpirationWarning(Math.floor(timeUntilExpiry / 60));
          }
        }
      }
    }, 5 * 60 * 1000); // Check every 5 minutes
  }

  // Show expiration warning
  showExpirationWarning(minutesLeft) {
    if (typeof window !== 'undefined' && window.alert) {
      const extend = confirm(`您的登录将在 ${minutesLeft} 分钟后过期。要继续使用，请点击"确定"重新登录，或点击"取消"稍后处理。`);

      if (extend) {
        this.redirectToLogin('请重新登录以继续使用');
      }
    }
  }

  // Initialize warning system when user logs in
  initializeWarningSystem() {
    if (this.isAuthenticated()) {
      this.startTokenExpirationWarning();
    }
  }
}

// Create singleton instance
const authManager = new AuthManager();

// Initialize warning system
authManager.initializeWarningSystem();

export default authManager;
