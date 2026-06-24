<script setup lang="ts">
// 弹幕层组件 - 使用 Canvas 渲染弹幕
// 支持滚动 / 顶部 / 底部三种模式
import { ref, onMounted, onBeforeUnmount, watch, nextTick } from 'vue'

const props = withDefaults(
  defineProps<{
    // 弹幕列表
    danmuList: DanmuItem[]
    // 弹幕轨道高度
    trackHeight?: number
    // 滚动弹幕速度（像素/帧）
    speed?: number
    // 字体大小
    fontSize?: number
    // 弹幕透明度 0-1
    opacity?: number
  }>(),
  {
    trackHeight: 36,
    speed: 2,
    fontSize: 22,
    opacity: 1,
  }
)

const canvasRef = ref<HTMLCanvasElement | null>(null)
const containerRef = ref<HTMLDivElement | null>(null)
let ctx: CanvasRenderingContext2D | null = null
let animationId: number = 0

// 弹幕渲染对象
interface RenderDanmu {
  id: number
  content: string
  mode: 'scroll' | 'top' | 'bottom'
  color: string
  x: number
  y: number
  width: number
  speed: number
  // 顶部/底部弹幕的存活时间
  lifeTime: number
  createdAt: number
}

// 正在渲染的弹幕
const renderList: RenderDanmu[] = []
// 各轨道占用情况
const scrollTracks: boolean[] = []
const topTracks: boolean[] = []
const bottomTracks: boolean[] = []
// 已渲染的弹幕ID集合，避免重复添加
const renderedIds = new Set<number>()

// Canvas 尺寸
let canvasWidth = 0
let canvasHeight = 0

// 初始化 Canvas
function initCanvas(): void {
  const canvas = canvasRef.value
  const container = containerRef.value
  if (!canvas || !container) return

  ctx = canvas.getContext('2d')
  if (!ctx) return

  // 设置 Canvas 实际尺寸（考虑设备像素比）
  const dpr = window.devicePixelRatio || 1
  canvasWidth = container.clientWidth
  canvasHeight = container.clientHeight
  canvas.width = canvasWidth * dpr
  canvas.height = canvasHeight * dpr
  canvas.style.width = canvasWidth + 'px'
  canvas.style.height = canvasHeight + 'px'
  ctx.scale(dpr, dpr)

  // 计算轨道数量
  const trackCount = Math.floor(canvasHeight / props.trackHeight)
  scrollTracks.length = trackCount
  topTracks.length = trackCount
  bottomTracks.length = trackCount
  scrollTracks.fill(false)
  topTracks.fill(false)
  bottomTracks.fill(false)
}

// 测量文字宽度
function measureText(text: string): number {
  if (!ctx) return 0
  ctx.font = `${props.fontSize}px sans-serif`
  return ctx.measureText(text).width
}

// 添加弹幕到渲染列表
function addDanmu(danmu: DanmuItem): void {
  if (renderedIds.has(danmu.id)) return
  renderedIds.add(danmu.id)

  const textWidth = measureText(danmu.content)
  const trackCount = scrollTracks.length

  if (danmu.mode === 'scroll') {
    // 滚动弹幕：从右往左移动
    const track = findAvailableTrack(scrollTracks)
    if (track === -1) return // 没有可用轨道，丢弃
    renderList.push({
      id: danmu.id,
      content: danmu.content,
      mode: 'scroll',
      color: danmu.color || '#ffffff',
      x: canvasWidth,
      y: track * props.trackHeight + props.trackHeight / 2,
      width: textWidth,
      speed: props.speed,
      lifeTime: 0,
      createdAt: Date.now(),
    })
  } else if (danmu.mode === 'top') {
    // 顶部弹幕：固定在上方居中
    const track = findAvailableTrack(topTracks)
    if (track === -1) return
    topTracks[track] = true
    renderList.push({
      id: danmu.id,
      content: danmu.content,
      mode: 'top',
      color: danmu.color || '#ffffff',
      x: (canvasWidth - textWidth) / 2,
      y: track * props.trackHeight + props.trackHeight / 2,
      width: textWidth,
      speed: 0,
      lifeTime: 4000, // 显示4秒
      createdAt: Date.now(),
    })
  } else if (danmu.mode === 'bottom') {
    // 底部弹幕：固定在下方居中
    const track = findAvailableTrack(bottomTracks, true)
    if (track === -1) return
    bottomTracks[track] = true
    renderList.push({
      id: danmu.id,
      content: danmu.content,
      mode: 'bottom',
      color: danmu.color || '#ffffff',
      x: (canvasWidth - textWidth) / 2,
      y: canvasHeight - (track + 1) * props.trackHeight + props.trackHeight / 2,
      width: textWidth,
      speed: 0,
      lifeTime: 4000,
      createdAt: Date.now(),
    })
  }
}

// 查找可用轨道
function findAvailableTrack(tracks: boolean[], fromBottom = false): number {
  if (fromBottom) {
    for (let i = 0; i < tracks.length; i++) {
      if (!tracks[i]) return i
    }
  } else {
    for (let i = 0; i < tracks.length; i++) {
      if (!tracks[i]) return i
    }
  }
  return -1
}

// 渲染循环
function render(): void {
  if (!ctx) return

  // 清空画布
  ctx.clearRect(0, 0, canvasWidth, canvasHeight)
  ctx.globalAlpha = props.opacity
  ctx.font = `${props.fontSize}px sans-serif`
  ctx.textBaseline = 'middle'

  const now = Date.now()

  for (let i = renderList.length - 1; i >= 0; i--) {
    const d = renderList[i]

    if (d.mode === 'scroll') {
      // 滚动弹幕：向左移动
      d.x -= d.speed

      // 绘制描边
      ctx.strokeStyle = 'rgba(0, 0, 0, 0.5)'
      ctx.lineWidth = 3
      ctx.strokeText(d.content, d.x, d.y)
      // 绘制文字
      ctx.fillStyle = d.color
      ctx.fillText(d.content, d.x, d.y)

      // 超出左侧移除
      if (d.x + d.width < 0) {
        renderList.splice(i, 1)
      }
    } else {
      // 顶部/底部弹幕：固定位置
      const elapsed = now - d.createdAt
      if (elapsed >= d.lifeTime) {
        // 到时间移除，释放轨道
        renderList.splice(i, 1)
        if (d.mode === 'top') {
          const track = Math.floor(d.y / props.trackHeight)
          if (topTracks[track] !== undefined) topTracks[track] = false
        } else {
          const track = Math.floor((canvasHeight - d.y) / props.trackHeight)
          if (bottomTracks[track] !== undefined) bottomTracks[track] = false
        }
        continue
      }

      ctx.strokeStyle = 'rgba(0, 0, 0, 0.5)'
      ctx.lineWidth = 3
      ctx.strokeText(d.content, d.x, d.y)
      ctx.fillStyle = d.color
      ctx.fillText(d.content, d.x, d.y)
    }
  }

  animationId = requestAnimationFrame(render)
}

// 清空所有弹幕
function clearAll(): void {
  renderList.length = 0
  renderedIds.clear()
  scrollTracks.fill(false)
  topTracks.fill(false)
  bottomTracks.fill(false)
}

// 监听弹幕列表变化
watch(
  () => props.danmuList,
  (newList) => {
    newList.forEach((danmu) => addDanmu(danmu))
  },
  { deep: true }
)

// 监听窗口大小变化
function handleResize(): void {
  initCanvas()
}

onMounted(async () => {
  await nextTick()
  initCanvas()
  // 添加初始弹幕
  props.danmuList.forEach((danmu) => addDanmu(danmu))
  // 启动渲染循环
  render()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  cancelAnimationFrame(animationId)
  window.removeEventListener('resize', handleResize)
})

// 暴露方法供父组件调用
defineExpose({
  clearAll,
  addDanmu,
})
</script>

<template>
  <div ref="containerRef" class="danmu-layer">
    <canvas ref="canvasRef" class="danmu-canvas"></canvas>
  </div>
</template>

<style lang="scss" scoped>
.danmu-layer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.danmu-canvas {
  display: block;
  width: 100%;
  height: 100%;
}
</style>
