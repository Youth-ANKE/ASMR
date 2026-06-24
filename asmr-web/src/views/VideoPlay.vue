<script setup lang="ts">
// 视频播放页 - 播放器、弹幕、互动、评论、UP主信息、推荐列表
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Star,
  Coin,
  Share,
  ChatLineRound,
  VideoCamera,
  Promotion,
} from '@element-plus/icons-vue'
import DanmuLayer from '@/components/DanmuLayer.vue'
import VideoCard from '@/components/VideoCard.vue'
import { getVideoDetail, getRecommendVideos, likeVideo, coinVideo, favoriteVideo } from '@/api/video'
import { getDanmuList, sendDanmu, DanmuClient } from '@/api/danmu'
import { useUserStore } from '@/stores/user'
import { formatCount, formatTime, formatDate } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 视频ID
const videoId = computed(() => Number(route.params.id))

// 视频详情
const video = ref<VideoInfo | null>(null)
// 推荐视频列表
const recommendList = ref<VideoInfo[]>([])
// 弹幕列表
const danmuList = ref<DanmuItem[]>([])
// 加载状态
const loading = ref(false)

// 互动状态
const liked = ref(false)
const coined = ref(false)
const favorited = ref(false)

// 弹幕发送
const danmuInput = ref('')
const danmuMode = ref<'scroll' | 'top' | 'bottom'>('scroll')
const danmuColor = ref('#ffffff')

// 弹幕层组件引用
const danmuLayerRef = ref<InstanceType<typeof DanmuLayer> | null>(null)
// WebSocket 弹幕客户端
let danmuClient: DanmuClient | null = null

// 当前播放时间（模拟）
const currentTime = ref(0)
// 视频总时长
const duration = computed(() => video.value?.duration || 0)

// 格式化播放量
const playCount = computed(() => formatCount(video.value?.playCount || 0))
const danmuCount = computed(() => formatCount(video.value?.danmuCount || 0))

// 获取视频详情
async function fetchVideoDetail(): Promise<void> {
  loading.value = true
  try {
    const data = await getVideoDetail(videoId.value)
    video.value = data
  } catch (e) {
    console.error('获取视频详情失败:', e)
    ElMessage.error('视频加载失败')
  } finally {
    loading.value = false
  }
}

// 获取推荐视频
async function fetchRecommend(): Promise<void> {
  try {
    const data = await getRecommendVideos({ limit: 8 })
    recommendList.value = data || []
  } catch (e) {
    console.error('获取推荐视频失败:', e)
  }
}

// 获取弹幕列表
async function fetchDanmuList(): Promise<void> {
  try {
    const data = await getDanmuList(videoId.value)
    danmuList.value = data || []
  } catch (e) {
    console.error('获取弹幕列表失败:', e)
  }
}

// 初始化 WebSocket 弹幕连接
function initDanmuClient(): void {
  danmuClient = new DanmuClient(videoId.value)
  danmuClient.onDanmu((danmu) => {
    // 收到实时弹幕，添加到弹幕层
    danmuLayerRef.value?.addDanmu(danmu)
  })
  danmuClient.onStatus((status) => {
    if (status === 'failed') {
      ElMessage.warning('弹幕实时连接断开，显示历史弹幕')
    }
  })
  danmuClient.connect()
}

// 发送弹幕
async function handleSendDanmu(): Promise<void> {
  if (!danmuInput.value.trim()) return

  if (!userStore.isLogin) {
    ElMessage.warning('请先登录后再发送弹幕')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }

  const content = danmuInput.value.trim()
  try {
    const danmu = await sendDanmu({
      videoId: videoId.value,
      content,
      time: currentTime.value,
      mode: danmuMode.value,
      color: danmuColor.value,
    })
    // 添加到弹幕层
    danmuLayerRef.value?.addDanmu(danmu)
    danmuList.value.push(danmu)
    danmuInput.value = ''
  } catch (e) {
    console.error('发送弹幕失败:', e)
  }
}

// 点赞
async function handleLike(): Promise<void> {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const result = await likeVideo(videoId.value)
    liked.value = result.liked
    if (video.value) {
      video.value.likeCount += liked.value ? 1 : -1
    }
  } catch (e) {
    console.error('点赞失败:', e)
  }
}

// 投币
async function handleCoin(): Promise<void> {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    await coinVideo(videoId.value, 1)
    coined.value = true
    if (video.value) {
      video.value.coinCount += 1
    }
    ElMessage.success('投币成功')
  } catch (e) {
    console.error('投币失败:', e)
  }
}

// 收藏
async function handleFavorite(): Promise<void> {
  if (!userStore.isLogin) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const result = await favoriteVideo(videoId.value)
    favorited.value = result.favorited
    if (video.value) {
      video.value.favoriteCount += favorited.value ? 1 : -1
    }
  } catch (e) {
    console.error('收藏失败:', e)
  }
}

// 分享
function handleShare(): void {
  const url = window.location.href
  navigator.clipboard?.writeText(url).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.info('请手动复制链接：' + url)
  })
}

// 模拟播放器时间更新
let playTimer: ReturnType<typeof setInterval> | null = null
function startPlayTimer(): void {
  playTimer = setInterval(() => {
    if (currentTime.value < duration.value) {
      currentTime.value += 1
    }
  }, 1000)
}

onMounted(async () => {
  await fetchVideoDetail()
  fetchRecommend()
  fetchDanmuList()
  initDanmuClient()
  startPlayTimer()
})

onBeforeUnmount(() => {
  if (danmuClient) {
    danmuClient.disconnect()
    danmuClient = null
  }
  if (playTimer) {
    clearInterval(playTimer)
  }
})
</script>

<template>
  <div v-loading="loading" class="video-play-page">
    <template v-if="video">
      <!-- 主体区域 -->
      <div class="play-main">
        <!-- 播放器区域 -->
        <div class="player-wrapper">
          <div class="player-container">
            <!-- DPlayer 占位 -->
            <div class="player-placeholder">
              <video
                v-if="video.url"
                :src="video.url"
                class="video-element"
                controls
                @timeupdate="(e) => currentTime = (e.target as HTMLVideoElement).currentTime"
              />
              <div v-else class="placeholder-text">
                <el-icon size="48"><VideoCamera /></el-icon>
                <p>视频加载中...</p>
              </div>
            </div>
            <!-- 弹幕层 -->
            <DanmuLayer
              ref="danmuLayerRef"
              :danmu-list="danmuList"
              class="danmu-overlay"
            />
          </div>

          <!-- 视频标题与信息 -->
          <div class="video-info">
            <h1 class="video-title">{{ video.title }}</h1>
            <div class="video-meta">
              <span class="play-count">{{ playCount }} 播放</span>
              <span class="divider">·</span>
              <span class="danmu-count">{{ danmuCount }} 弹幕</span>
              <span class="divider">·</span>
              <span class="publish-time">{{ formatDate(video.createdAt) }}</span>
            </div>
          </div>

          <!-- 互动按钮栏 -->
          <div class="action-bar">
            <el-button
              :type="liked ? 'primary' : 'default'"
              :icon="Star"
              round
              @click="handleLike"
            >
              {{ formatCount(video.likeCount) }}
            </el-button>
            <el-button
              :type="coined ? 'primary' : 'default'"
              :icon="Coin"
              round
              @click="handleCoin"
            >
              {{ formatCount(video.coinCount) }}
            </el-button>
            <el-button
              :type="favorited ? 'primary' : 'default'"
              :icon="Star"
              round
              @click="handleFavorite"
            >
              {{ formatCount(video.favoriteCount) }}
            </el-button>
            <el-button :icon="Share" round @click="handleShare">
              {{ formatCount(video.shareCount) }}
            </el-button>
          </div>

          <!-- 弹幕发送框 -->
          <div class="danmu-send">
            <div class="danmu-controls">
              <el-radio-group v-model="danmuMode" size="small">
                <el-radio-button value="scroll">滚动</el-radio-button>
                <el-radio-button value="top">顶部</el-radio-button>
                <el-radio-button value="bottom">底部</el-radio-button>
              </el-radio-group>
              <el-color-picker v-model="danmuColor" size="small" />
            </div>
            <div class="danmu-input-row">
              <el-input
                v-model="danmuInput"
                placeholder="发个弹幕吧~"
                maxlength="50"
                show-word-limit
                @keyup.enter="handleSendDanmu"
              />
              <el-button type="primary" :icon="Promotion" @click="handleSendDanmu">
                发送
              </el-button>
            </div>
          </div>

          <!-- 视频简介 -->
          <div class="video-desc card">
            <h3 class="desc-title">简介</h3>
            <p class="desc-content">{{ video.description || '暂无简介' }}</p>
            <div v-if="video.tags?.length" class="desc-tags">
              <el-tag v-for="tag in video.tags" :key="tag" size="small" class="tag">
                {{ tag }}
              </el-tag>
            </div>
          </div>

          <!-- 评论区域 -->
          <div class="comment-section card">
            <h3 class="section-title">
              <el-icon><ChatLineRound /></el-icon>
              评论 ({{ formatCount(video.replyCount) }})
            </h3>
            <div class="comment-input">
              <el-input
                type="textarea"
                :rows="3"
                placeholder="说点什么吧..."
                maxlength="500"
                show-word-limit
              />
              <div class="comment-actions">
                <el-button type="primary" size="small">发表评论</el-button>
              </div>
            </div>
            <el-empty description="暂无评论，快来抢沙发" :image-size="80" />
          </div>
        </div>

        <!-- 右侧栏：UP主信息 + 推荐视频 -->
        <aside class="sidebar">
          <!-- UP主信息卡 -->
          <div class="up-card card">
            <div class="up-header">
              <el-avatar :size="48" :src="video.upAvatar" />
              <div class="up-info">
                <p class="up-name">{{ video.upName }}</p>
                <span class="up-desc">ASMR创作者</span>
              </div>
              <el-button type="primary" size="small" round>关注</el-button>
            </div>
          </div>

          <!-- 推荐视频列表 -->
          <div class="recommend-section">
            <h3 class="section-title">相关推荐</h3>
            <div class="recommend-list">
              <VideoCard
                v-for="rec in recommendList"
                :key="rec.id"
                :video="rec"
              />
            </div>
          </div>
        </aside>
      </div>
    </template>
  </div>
</template>

<style lang="scss" scoped>
.video-play-page {
  min-height: 100vh;
}

.play-main {
  display: flex;
  gap: $spacing-lg;
}

// 播放器区域
.player-wrapper {
  flex: 1;
  min-width: 0;
}

.player-container {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  background: #000;
  border-radius: $radius-lg;
  overflow: hidden;
}

.player-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;

  .video-element {
    width: 100%;
    height: 100%;
    object-fit: contain;
  }

  .placeholder-text {
    text-align: center;
    color: $text-white;

    p {
      margin-top: $spacing-sm;
      font-size: $font-size-base;
    }
  }
}

.danmu-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

// 视频信息
.video-info {
  margin-top: $spacing-md;

  .video-title {
    font-size: $font-size-xl;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: $spacing-xs;
  }
  .video-meta {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    font-size: $font-size-sm;
    color: $text-secondary;

    .divider {
      color: $border-dark;
    }
  }
}

// 互动按钮栏
.action-bar {
  display: flex;
  gap: $spacing-sm;
  margin: $spacing-md 0;
  padding: $spacing-md 0;
  border-bottom: 1px solid $border-light;

  .el-button {
    background: $bg-card;
    border-color: $border-base;

    &.el-button--primary {
      background: $color-primary;
      border-color: $color-primary;
      color: $text-white;
    }
  }
}

// 弹幕发送
.danmu-send {
  background: $bg-card;
  border-radius: $radius-lg;
  padding: $spacing-md;
  margin-bottom: $spacing-md;
  box-shadow: $shadow-sm;

  .danmu-controls {
    display: flex;
    align-items: center;
    gap: $spacing-md;
    margin-bottom: $spacing-sm;
  }

  .danmu-input-row {
    display: flex;
    gap: $spacing-sm;
  }
}

// 视频简介
.video-desc {
  padding: $spacing-md;
  margin-bottom: $spacing-md;

  .desc-title {
    font-size: $font-size-md;
    font-weight: 600;
    margin-bottom: $spacing-sm;
  }
  .desc-content {
    font-size: $font-size-base;
    color: $text-regular;
    line-height: 1.7;
    margin-bottom: $spacing-sm;
  }
  .desc-tags {
    display: flex;
    flex-wrap: wrap;
    gap: $spacing-xs;

    .tag {
      background: rgba($color-primary, 0.1);
      border-color: rgba($color-primary, 0.2);
      color: $color-primary;
    }
  }
}

// 评论区域
.comment-section {
  padding: $spacing-md;

  .section-title {
    display: flex;
    align-items: center;
    gap: $spacing-xs;
    font-size: $font-size-md;
    font-weight: 600;
    margin-bottom: $spacing-md;
  }

  .comment-input {
    margin-bottom: $spacing-lg;

    .comment-actions {
      display: flex;
      justify-content: flex-end;
      margin-top: $spacing-sm;
    }
  }
}

// 右侧栏
.sidebar {
  width: 320px;
  flex-shrink: 0;
}

.up-card {
  padding: $spacing-md;
  margin-bottom: $spacing-lg;

  .up-header {
    display: flex;
    align-items: center;
    gap: $spacing-sm;

    .up-info {
      flex: 1;

      .up-name {
        font-size: $font-size-md;
        font-weight: 600;
        color: $text-primary;
      }
      .up-desc {
        font-size: $font-size-xs;
        color: $text-secondary;
      }
    }
    .el-button--primary {
      background: $color-primary;
      border-color: $color-primary;
    }
  }
}

.recommend-section {
  .section-title {
    font-size: $font-size-md;
    font-weight: 600;
    margin-bottom: $spacing-md;
    color: $text-primary;
  }

  .recommend-list {
    display: flex;
    flex-direction: column;
    gap: $spacing-md;
  }
}
</style>
