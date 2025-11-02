// HTTP Interceptor for handling JWT expiration globally
import authManager from './auth.js'

class HttpInterceptor {
  constructor() {
    this.setupInterceptors();
  }

  setupInterceptors() {
    // Store original fetch
    const originalFetch = window.fetch;

    // Override fetch with interceptor
    window.fetch = async (url, options = {}) => {
      // Skip interceptor for non-API calls
      if (!url.startsWith('/auth') && !url.startsWith('/api')) {
        return originalFetch(url, options);
      }

      try {
        // Use authManager for authenticated requests
        if (this.needsAuth(options)) {
          return await authManager.makeAuthenticatedRequest(url, options);
        } else {
          // Regular request
          return await originalFetch(url, options);
        }
      } catch (error) {
        console.error('HTTP Interceptor Error:', error);
        throw error;
      }
    };
  }

  needsAuth(options) {
    // Check if request has Authorization header
    return options && options.headers && (
      options.headers.Authorization ||
      options.headers.authorization ||
      options.headers['Authorization'] ||
      options.headers['authorization']
    );
  }
}

// Create and export interceptor instance
const httpInterceptor = new HttpInterceptor();
export default httpInterceptor;
