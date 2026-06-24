// ==================== 格式化工具函数 ====================

/**
 * 格式化时间 - 秒数转为 mm:ss 格式
 * @param seconds 秒数
 * @returns 格式化后的时间字符串，如 03:45
 */
export function formatTime(seconds: number): string {
  if (!seconds || isNaN(seconds)) return '00:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

/**
 * 格式化时长 - 秒数转为 hh:mm:ss 或 mm:ss 格式
 * @param seconds 秒数
 * @returns 格式化后的时长字符串
 */
export function formatDuration(seconds: number): string {
  if (!seconds || isNaN(seconds)) return '00:00'
  const hours = Math.floor(seconds / 3600)
  const mins = Math.floor((seconds % 3600) / 60)
  const secs = Math.floor(seconds % 60)
  if (hours > 0) {
    return `${String(hours).padStart(2, '0')}:${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
  }
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

/**
 * 格式化数字 - 大数字转为万/亿单位
 * @param count 数字
 * @returns 格式化后的字符串，如 1.2万、3.5亿
 */
export function formatCount(count: number): string {
  if (count === null || count === undefined || isNaN(count)) return '0'
  if (count < 10000) {
    return String(count)
  } else if (count < 100000000) {
    return (count / 10000).toFixed(1).replace(/\.0$/, '') + '万'
  } else {
    return (count / 100000000).toFixed(1).replace(/\.0$/, '') + '亿'
  }
}

/**
 * 格式化日期 - 时间戳或日期字符串转为友好显示
 * @param date 时间戳或日期字符串
 * @returns 格式化后的日期字符串
 */
export function formatDate(date: string | number | Date): string {
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''

  const now = Date.now()
  const diff = now - d.getTime()
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  // 刚刚 / x分钟前 / x小时前 / x天前
  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  }

  // 超过7天显示具体日期
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day2 = String(d.getDate()).padStart(2, '0')
  const currentYear = new Date().getFullYear()

  if (year === currentYear) {
    return `${month}-${day2}`
  }
  return `${year}-${month}-${day2}`
}

/**
 * 格式化完整日期时间
 * @param date 时间戳或日期字符串
 * @returns 格式化后的完整日期时间字符串 yyyy-MM-dd HH:mm:ss
 */
export function formatDateTime(date: string | number | Date): string {
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''

  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

/**
 * 格式化文件大小
 * @param bytes 字节数
 * @returns 格式化后的文件大小字符串
 */
export function formatFileSize(bytes: number): string {
  if (!bytes || isNaN(bytes)) return '0 B'
  const units = ['B', 'KB', 'MB', 'GB', 'TB']
  const index = Math.floor(Math.log(bytes) / Math.log(1024))
  return (bytes / Math.pow(1024, index)).toFixed(2) + ' ' + units[index]
}
