/// <reference types="vite/client" />

// 声明 .vue 文件类型，使 TypeScript 能正确识别 Vue 单文件组件
declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<{}, {}, any>
  export default component
}

// 声明 SCSS 模块
declare module '*.scss'
declare module '*.css'

// 声明自动导入的类型声明文件（由 unplugin-auto-import 生成）
declare module 'src/auto-imports.d.ts'
declare module 'src/components.d.ts'

// 全局统一响应数据类型
interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

// 视频信息类型
interface VideoInfo {
  id: number
  title: string
  cover: string
  url: string
  duration: number
  playCount: number
  danmuCount: number
  likeCount: number
  coinCount: number
  favoriteCount: number
  shareCount: number
  replyCount: number
  description: string
  categoryId: number
  categoryName: string
  tags: string[]
  upId: number
  upName: string
  upAvatar: string
  createdAt: string
}

// 弹幕类型
interface DanmuItem {
  id: number
  videoId: number
  content: string
  time: number
  mode: 'scroll' | 'top' | 'bottom'
  color: string
  userId: number
  userName: string
}

// 用户信息类型
interface UserInfo {
  id: number
  username: string
  avatar: string
  email: string
  level: number
  signature: string
  fansCount: number
  followCount: number
  likeCount: number
}
