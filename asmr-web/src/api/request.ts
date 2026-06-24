// ==================== Axios 请求实例封装 ====================
import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig,
} from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, getRefreshToken, setToken, clearTokens } from '@/utils/auth'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 标记是否正在刷新 Token，避免重复刷新
let isRefreshing = false
// 等待 Token 刷新的请求队列
let requestsQueue: Array<(token: string) => void> = []

// ==================== 请求拦截器 ====================
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 添加 Authorization 请求头
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// ==================== 响应拦截器 ====================
service.interceptors.response.use(
  (response) => {
    const res = response.data as ApiResponse

    // 统一响应格式: { code, message, data }
    if (res.code === 0 || res.code === 200) {
      // 请求成功
      return res.data
    }

    // Token 过期，需要刷新
    if (res.code === 401) {
      return handleTokenRefresh(response.config)
    }

    // 其他错误，显示错误信息
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    // HTTP 状态码错误处理
    if (error.response) {
      const status = error.response.status

      if (status === 401) {
        // Token 过期，尝试刷新
        return handleTokenRefresh(error.config)
      } else if (status === 403) {
        ElMessage.error('没有权限访问')
      } else if (status === 404) {
        ElMessage.error('请求资源不存在')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误')
      } else {
        ElMessage.error(error.response.data?.message || '请求失败')
      }
    } else if (error.message?.includes('timeout')) {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error('网络异常，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

// ==================== Token 刷新处理 ====================
async function handleTokenRefresh(config: AxiosRequestConfig): Promise<any> {
  const refreshToken = getRefreshToken()

  // 没有 refreshToken，直接跳转登录
  if (!refreshToken) {
    clearTokens()
    redirectToLogin()
    return Promise.reject(new Error('Token 已过期，请重新登录'))
  }

  // 如果正在刷新，将请求加入队列等待
  if (isRefreshing) {
    return new Promise((resolve) => {
      requestsQueue.push((newToken: string) => {
        if (config.headers) {
          config.headers.Authorization = `Bearer ${newToken}`
        }
        resolve(service(config))
      })
    })
  }

  // 开始刷新 Token
  isRefreshing = true
  try {
    const { data } = await axios.post<ApiResponse<{ token: string }>>(
      '/api/v1/auth/refresh',
      { refreshToken }
    )
    const newToken = data.data.token
    setToken(newToken)

    // 执行队列中的等待请求
    requestsQueue.forEach((cb) => cb(newToken))
    requestsQueue = []

    // 重新发起原请求
    if (config.headers) {
      config.headers.Authorization = `Bearer ${newToken}`
    }
    return service(config)
  } catch (refreshError) {
    // 刷新失败，清除 Token 并跳转登录
    clearTokens()
    redirectToLogin()
    ElMessage.error('登录已过期，请重新登录')
    return Promise.reject(refreshError)
  } finally {
    isRefreshing = false
  }
}

// 跳转登录页
function redirectToLogin(): void {
  const currentPath = window.location.pathname + window.location.search
  window.location.href = `/login?redirect=${encodeURIComponent(currentPath)}`
}

// ==================== 封装请求方法 ====================
export function request<T = any>(config: AxiosRequestConfig): Promise<T> {
  return service(config) as Promise<T>
}

export function get<T = any>(
  url: string,
  params?: Record<string, any>,
  config?: AxiosRequestConfig
): Promise<T> {
  return service.get(url, { params, ...config }) as Promise<T>
}

export function post<T = any>(
  url: string,
  data?: Record<string, any>,
  config?: AxiosRequestConfig
): Promise<T> {
  return service.post(url, data, config) as Promise<T>
}

export function put<T = any>(
  url: string,
  data?: Record<string, any>,
  config?: AxiosRequestConfig
): Promise<T> {
  return service.put(url, data, config) as Promise<T>
}

export function del<T = any>(
  url: string,
  config?: AxiosRequestConfig
): Promise<T> {
  return service.delete(url, config) as Promise<T>
}

// 文件上传
export function upload<T = any>(
  url: string,
  formData: FormData,
  config?: AxiosRequestConfig
): Promise<T> {
  return service.post(url, formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    ...config,
  }) as Promise<T>
}

export default service
