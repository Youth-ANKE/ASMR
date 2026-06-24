// ==================== 用户状态管理 Store ====================
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi, getCurrentUser } from '@/api/auth'
import {
  getToken,
  setToken,
  removeToken,
  getRefreshToken,
  setRefreshToken,
  removeRefreshToken,
  clearTokens,
} from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // ==================== 状态 ====================
  // 访问 Token
  const token = ref<string>(getToken() || '')
  // 刷新 Token
  const refreshToken = ref<string>(getRefreshToken() || '')
  // 用户信息
  const userInfo = ref<UserInfo | null>(null)

  // ==================== 计算属性 ====================
  // 是否已登录
  const isLogin = computed(() => !!token.value)
  // 用户名
  const username = computed(() => userInfo.value?.username || '')
  // 用户头像
  const avatar = computed(() => userInfo.value?.avatar || '')
  // 用户ID
  const userId = computed(() => userInfo.value?.id || 0)

  // ==================== 方法 ====================
  /**
   * 登录
   * @param username 用户名
   * @param password 密码
   */
  async function login(username: string, password: string): Promise<void> {
    const result = await loginApi({ username, password })
    token.value = result.token
    refreshToken.value = result.refreshToken
    userInfo.value = result.userInfo
    setToken(result.token)
    setRefreshToken(result.refreshToken)
  }

  /**
   * 退出登录
   */
  async function logout(): Promise<void> {
    try {
      await logoutApi()
    } catch (e) {
      // 即使接口失败也清除本地状态
      console.error('退出登录接口异常:', e)
    }
    resetState()
  }

  /**
   * 刷新 Token
   */
  async function refreshUserToken(): Promise<void> {
    // Token 刷新逻辑已在 request.ts 拦截器中处理
    // 这里用于手动刷新用户信息
    const info = await getCurrentUser()
    userInfo.value = info
  }

  /**
   * 获取用户信息
   */
  async function fetchUserInfo(): Promise<void> {
    if (!token.value) return
    try {
      const info = await getCurrentUser()
      userInfo.value = info
    } catch (e) {
      console.error('获取用户信息失败:', e)
    }
  }

  /**
   * 设置用户信息
   */
  function setUserInfo(info: UserInfo): void {
    userInfo.value = info
  }

  /**
   * 重置状态
   */
  function resetState(): void {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    clearTokens()
  }

  return {
    // 状态
    token,
    refreshToken,
    userInfo,
    // 计算属性
    isLogin,
    username,
    avatar,
    userId,
    // 方法
    login,
    logout,
    refreshUserToken,
    fetchUserInfo,
    setUserInfo,
    resetState,
  }
})
