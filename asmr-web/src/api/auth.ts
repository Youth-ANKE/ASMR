// ==================== 认证相关 API ====================
import { get, post } from './request'

// 登录请求参数
interface LoginParams {
  username: string
  password: string
}

// 注册请求参数
interface RegisterParams {
  username: string
  email: string
  password: string
}

// 登录响应数据
interface LoginResult {
  token: string
  refreshToken: string
  userInfo: UserInfo
}

// 用户注册
export function register(data: RegisterParams): Promise<UserInfo> {
  return post<UserInfo>('/auth/register', data)
}

// 用户登录
export function login(data: LoginParams): Promise<LoginResult> {
  return post<LoginResult>('/auth/login', data)
}

// 刷新 Token
export function refresh(refreshToken: string): Promise<{ token: string }> {
  return post<{ token: string }>('/auth/refresh', { refreshToken })
}

// 退出登录
export function logout(): Promise<void> {
  return post<void>('/auth/logout')
}

// 获取当前用户信息
export function getCurrentUser(): Promise<UserInfo> {
  return get<UserInfo>('/auth/me')
}
