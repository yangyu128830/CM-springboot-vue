// JWT Token Testing Utility
import authManager from './auth.js'

export function testJwtExpiration() {
  console.log('=== JWT Token Expiration Test ===');

  const token = authManager.getToken();
  if (!token) {
    console.log('❌ No token found in localStorage');
    return;
  }

  console.log('✅ Token found in localStorage');

  const isExpired = authManager.isTokenExpired(token);
  console.log('Token expired:', isExpired ? '❌ YES' : '✅ NO');

  const isAuthenticated = authManager.isAuthenticated();
  console.log('User authenticated:', isAuthenticated ? '✅ YES' : '❌ NO');

  if (!isExpired) {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      const currentTime = Math.floor(Date.now() / 1000);
      const timeUntilExpiry = payload.exp - currentTime;
      const hoursLeft = Math.floor(timeUntilExpiry / 3600);
      const minutesLeft = Math.floor((timeUntilExpiry % 3600) / 60);

      console.log(`⏰ Token expires in: ${hoursLeft} hours and ${minutesLeft} minutes`);
      console.log('📅 Expiration timestamp:', new Date(payload.exp * 1000).toLocaleString());
    } catch (error) {
      console.error('❌ Error parsing token:', error);
    }
  }

  console.log('=== Test Complete ===');
}

// Test authenticated request
export async function testAuthenticatedRequest() {
  console.log('=== Testing Authenticated Request ===');

  try {
    const response = await authManager.makeAuthenticatedRequest('/auth/user/info', {
      method: 'GET'
    });

    if (response.ok) {
      const data = await response.json();
      console.log('✅ Authenticated request successful');
      console.log('User info:', data.data);
    } else {
      console.log('❌ Authenticated request failed:', response.status);
    }
  } catch (error) {
    console.log('❌ Authenticated request error:', error.message);
  }

  console.log('=== Authenticated Request Test Complete ===');
}

// Make functions available globally for testing
if (typeof window !== 'undefined') {
  window.testJwtExpiration = testJwtExpiration;
  window.testAuthenticatedRequest = testAuthenticatedRequest;
  window.authManager = authManager;
}
