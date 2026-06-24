// ==================== Token 管理工具 ====================
// 基于 localStorage 存储 Token，提供获取/设置/移除方法

const ACCESS_TOKEN_KEY = 'asmr_access_token'
const REFRESH_TOKEN_KEY = 'asmr_refresh_token'

// 获取访问 Token
export function getToken(): string | null {
  return localStorage.getItem(ACCESS_TOKEN_KEY)
}

// 设置访问 Token
export function setToken(token: string): void {
  localStorage.setItem(ACCESS_TOKEN_KEY, token)
}

// 移除访问 Token
export function removeToken(): void {
  localStorage.removeItem(ACCESS_TOKEN_KEY)
}

// 获取刷新 Token
export function getRefreshToken(): string | null {
  return localStorage.getItem(REFRESH_TOKEN_KEY)
}

// 设置刷新 Token
export function setRefreshToken(token: string): void {
  localStorage.setItem(REFRESH_TOKEN_KEY, token)
}

// 移除刷新 Token
export function removeRefreshToken(): void {
  localStorage.removeItem(REFRESH_TOKEN_KEY)
}

// 清除所有 Token
export function clearTokens(): void {
  removeToken()
  removeRefreshToken()
}
