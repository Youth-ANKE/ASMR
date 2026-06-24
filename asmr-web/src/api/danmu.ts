// ==================== 弹幕相关 API ====================
import { get, post } from './request'
import { getToken } from '@/utils/auth'

// 获取弹幕列表
export function getDanmuList(
  videoId: number,
  params?: { startTime?: number; endTime?: number }
): Promise<DanmuItem[]> {
  return get<DanmuItem[]>(`/danmu/${videoId}`, params)
}

// 发送弹幕
export function sendDanmu(data: {
  videoId: number
  content: string
  time: number
  mode: 'scroll' | 'top' | 'bottom'
  color: string
}): Promise<DanmuItem> {
  return post<DanmuItem>('/danmu', data)
}

// ==================== WebSocket 弹幕实时连接类 ====================
type DanmuHandler = (danmu: DanmuItem) => void
type StatusHandler = (status: string) => void

export class DanmuClient {
  private ws: WebSocket | null = null
  private url: string
  private videoId: number
  private reconnectCount = 0
  private maxReconnectCount = 5
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null
  private danmuHandlers: DanmuHandler[] = []
  private statusHandlers: StatusHandler[] = []
  private heartbeatTimer: ReturnType<typeof setInterval> | null = null

  constructor(videoId: number) {
    this.videoId = videoId
    // 构建 WebSocket 连接地址
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    this.url = `${protocol}//${window.location.host}/ws/danmu/${videoId}`
  }

  // 连接 WebSocket
  connect(): void {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) return

    // 携带 Token 连接
    const token = getToken()
    const url = token ? `${this.url}?token=${token}` : this.url

    this.ws = new WebSocket(url)
    this.notifyStatus('connecting')

    this.ws.onopen = () => {
      this.reconnectCount = 0
      this.notifyStatus('connected')
      this.startHeartbeat()
    }

    this.ws.onmessage = (event: MessageEvent) => {
      try {
        const data = JSON.parse(event.data)
        if (data.type === 'danmu') {
          // 收到新弹幕
          this.danmuHandlers.forEach((handler) => handler(data.data))
        } else if (data.type === 'pong') {
          // 心跳响应，忽略
        }
      } catch (e) {
        console.error('弹幕消息解析失败:', e)
      }
    }

    this.ws.onerror = () => {
      this.notifyStatus('error')
    }

    this.ws.onclose = () => {
      this.stopHeartbeat()
      this.notifyStatus('disconnected')
      // 自动重连
      this.tryReconnect()
    }
  }

  // 发送弹幕消息
  send(danmu: Partial<DanmuItem>): boolean {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(
        JSON.stringify({
          type: 'danmu',
          data: danmu,
        })
      )
      return true
    }
    return false
  }

  // 尝试重连
  private tryReconnect(): void {
    if (this.reconnectCount >= this.maxReconnectCount) {
      this.notifyStatus('failed')
      return
    }
    this.reconnectCount++
    this.notifyStatus('reconnecting')
    this.reconnectTimer = setTimeout(() => {
      this.connect()
    }, 3000 * this.reconnectCount)
  }

  // 启动心跳
  private startHeartbeat(): void {
    this.heartbeatTimer = setInterval(() => {
      if (this.ws && this.ws.readyState === WebSocket.OPEN) {
        this.ws.send(JSON.stringify({ type: 'ping' }))
      }
    }, 30000)
  }

  // 停止心跳
  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  // 监听弹幕消息
  onDanmu(handler: DanmuHandler): void {
    this.danmuHandlers.push(handler)
  }

  // 监听连接状态变化
  onStatus(handler: StatusHandler): void {
    this.statusHandlers.push(handler)
  }

  // 通知状态变化
  private notifyStatus(status: string): void {
    this.statusHandlers.forEach((handler) => handler(status))
  }

  // 关闭连接
  disconnect(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    this.stopHeartbeat()
    if (this.ws) {
      this.ws.onclose = null
      this.ws.close()
      this.ws = null
    }
    this.danmuHandlers = []
    this.statusHandlers = []
  }
}
