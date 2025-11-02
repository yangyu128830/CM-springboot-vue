export function getToken() {
  return localStorage.getItem('token') || ''
}

export function setToken(token) {
  localStorage.setItem('token', token)
}

export function clearToken() {
  localStorage.removeItem('token')
}

export function setUser(user) {
  localStorage.setItem('userId', user?.userId || '')
  localStorage.setItem('username', user?.username || '')
  localStorage.setItem('userIsSuperAdmin', String(Boolean(user?.isSuperAdmin)))
  try {
    localStorage.setItem('userInfo', JSON.stringify(user || {}))
  } catch {}
}

export function isLoggedIn() {
  return !!getToken()
}

export function isAdmin() {
  const v = localStorage.getItem('userIsSuperAdmin')
  return v === 'true'
}

export function logout() {
  clearToken()
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('userIsSuperAdmin')
  localStorage.removeItem('userInfo')
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem('userInfo')
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}


