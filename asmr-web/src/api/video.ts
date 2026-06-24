// ==================== 视频相关 API ====================
import { get, post, upload } from './request'

// 视频列表查询参数
interface VideoListParams {
  page?: number
  pageSize?: number
  categoryId?: number
  keyword?: string
  duration?: string // 时长筛选: short/medium/long
  order?: string // 排序: latest/hot/play
}

// 视频列表分页结果
interface PageResult<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

// 投稿参数
interface UploadVideoParams {
  title: string
  description: string
  categoryId: number
  tags: string[]
  cover: string
  url: string
  duration: number
}

// 获取视频详情
export function getVideoDetail(id: number): Promise<VideoInfo> {
  return get<VideoInfo>(`/video/${id}`)
}

// 获取推荐视频列表
export function getRecommendVideos(
  params?: { limit?: number }
): Promise<VideoInfo[]> {
  return get<VideoInfo[]>('/video/recommend', params)
}

// 获取视频列表（分页）
export function getVideoList(
  params?: VideoListParams
): Promise<PageResult<VideoInfo>> {
  return get<PageResult<VideoInfo>>('/video/list', params)
}

// 上传视频文件
export function uploadVideoFile(
  formData: FormData
): Promise<{ url: string; duration: number }> {
  return upload<{ url: string; duration: number }>('/video/upload', formData)
}

// 上传封面图
export function uploadCover(
  formData: FormData
): Promise<{ url: string }> {
  return upload<{ url: string }>('/video/upload/cover', formData)
}

// 提交投稿信息
export function submitVideo(
  data: UploadVideoParams
): Promise<{ id: number }> {
  return post<{ id: number }>('/video/submit', data)
}

// 点赞视频
export function likeVideo(id: number): Promise<{ liked: boolean }> {
  return post<{ liked: boolean }>(`/video/${id}/like`)
}

// 投币
export function coinVideo(
  id: number,
  amount: number
): Promise<{ success: boolean }> {
  return post<{ success: boolean }>(`/video/${id}/coin`, { amount })
}

// 收藏视频
export function favoriteVideo(id: number): Promise<{ favorited: boolean }> {
  return post<{ favorited: boolean }>(`/video/${id}/favorite`)
}

// 获取排行榜视频
export function getRankVideos(
  categoryId?: number
): Promise<VideoInfo[]> {
  return get<VideoInfo[]>('/video/rank', { categoryId })
}

// 获取用户投稿列表
export function getUserVideos(
  userId: number,
  params?: { page?: number; pageSize?: number }
): Promise<PageResult<VideoInfo>> {
  return get<PageResult<VideoInfo>>(`/video/user/${userId}`, params)
}

// 搜索视频
export function searchVideos(
  keyword: string,
  params?: VideoListParams
): Promise<PageResult<VideoInfo>> {
  return get<PageResult<VideoInfo>>('/video/search', { keyword, ...params })
}

// 后台 - 获取待审核视频列表
export function getAuditVideos(
  params?: { page?: number; pageSize?: number; status?: string }
): Promise<PageResult<VideoInfo>> {
  return get<PageResult<VideoInfo>>('/admin/video/audit', params)
}

// 后台 - 审核视频
export function auditVideo(
  id: number,
  status: string,
  reason?: string
): Promise<void> {
  return post<void>(`/admin/video/${id}/audit`, { status, reason })
}

// 后台 - 获取统计数据
export function getStatistics(): Promise<{
  totalVideos: number
  totalUsers: number
  totalPlays: number
  pendingAudit: number
}> {
  return get('/admin/statistics')
}
