<script setup lang="ts">
// 个人空间 - 用户信息卡、投稿/收藏/动态/关注 Tab 切换
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import VideoCard from '@/components/VideoCard.vue'
import { getUserVideos } from '@/api/video'
import { formatCount, formatDate } from '@/utils/format'

const route = useRoute()

// 用户ID
const userId = computed(() => Number(route.params.id))

// 用户信息（模拟）
const userInfo = ref<UserInfo>({
  id: userId.value,
  username: 'ASMR创作者',
  avatar: '',
  email: '',
  level: 5,
  signature: '专注于沉浸式助眠内容创作，带给你最好的放松体验~',
  fansCount: 12800,
  followCount: 56,
  likeCount: 89000,
})

// 当前 Tab
const activeTab = ref('videos')

// 视频列表
const videoList = ref<VideoInfo[]>([])
// 收藏列表
const favoriteList = ref<VideoInfo[]>([])
// 动态列表
const dynamics = ref<Array<{ id: number; content: string; time: string }>>([])
// 关注列表
const followList = ref<Array<{ id: number; name: string; avatar: string }>>([])

// 加载状态
const loading = ref(false)

// Tab 配置
const tabs = [
  { name: 'videos', label: '投稿' },
  { name: 'favorites', label: '收藏' },
  { name: 'dynamics', label: '动态' },
  { name: 'follows', label: '关注' },
]

// 获取用户投稿
async function fetchUserVideos(): Promise<void> {
  loading.value = true
  try {
    const data = await getUserVideos(userId.value, { page: 1, pageSize: 20 })
    videoList.value = data.list || []
  } catch (e) {
    console.error('获取投稿列表失败:', e)
  } finally {
    loading.value = false
  }
}

// 获取收藏列表（模拟）
function fetchFavorites(): void {
  favoriteList.value = []
}

// 获取动态（模拟）
function fetchDynamics(): void {
  dynamics.value = [
    { id: 1, content: '发布了新视频《雨夜助眠白噪音》', time: '2024-01-15' },
    { id: 2, content: '发布了新视频《温柔耳语哄睡》', time: '2024-01-10' },
  ]
}

// 获取关注列表（模拟）
function fetchFollows(): void {
  followList.value = []
}

// Tab 切换
function handleTabChange(tab: string | number): void {
  const tabName = String(tab)
  activeTab.value = tabName
  switch (tabName) {
    case 'videos':
      fetchUserVideos()
      break
    case 'favorites':
      fetchFavorites()
      break
    case 'dynamics':
      fetchDynamics()
      break
    case 'follows':
      fetchFollows()
      break
  }
}

// 关注用户（模拟）
function handleFollow(): void {
  // 占位
}

onMounted(() => {
  fetchUserVideos()
})

watch(userId, () => {
  fetchUserVideos()
})
</script>

<template>
  <div class="user-space-page">
    <!-- 用户信息卡 -->
    <div class="user-banner card">
      <div class="banner-bg"></div>
      <div class="user-info">
        <el-avatar :size="80" :src="userInfo.avatar" class="user-avatar">
          {{ userInfo.username.charAt(0) }}
        </el-avatar>
        <div class="user-detail">
          <div class="user-name-row">
            <h2 class="user-name">{{ userInfo.username }}</h2>
            <el-tag size="small" type="warning">LV.{{ userInfo.level }}</el-tag>
          </div>
          <p class="user-signature">{{ userInfo.signature }}</p>
          <div class="user-stats">
            <span class="stat">
              <strong>{{ formatCount(userInfo.fansCount) }}</strong> 粉丝
            </span>
            <span class="stat">
              <strong>{{ formatCount(userInfo.followCount) }}</strong> 关注
            </span>
            <span class="stat">
              <strong>{{ formatCount(userInfo.likeCount) }}</strong> 获赞
            </span>
          </div>
        </div>
        <el-button type="primary" round @click="handleFollow">+ 关注</el-button>
      </div>
    </div>

    <!-- Tab 切换 -->
    <el-tabs v-model="activeTab" class="space-tabs" @tab-change="handleTabChange">
      <!-- 投稿 -->
      <el-tab-pane label="投稿" name="videos">
        <div v-loading="loading" class="tab-content">
          <div v-if="videoList.length > 0" class="video-grid">
            <VideoCard
              v-for="video in videoList"
              :key="video.id"
              :video="video"
            />
          </div>
          <el-empty v-else description="暂无投稿" />
        </div>
      </el-tab-pane>

      <!-- 收藏 -->
      <el-tab-pane label="收藏" name="favorites">
        <div class="tab-content">
          <div v-if="favoriteList.length > 0" class="video-grid">
            <VideoCard
              v-for="video in favoriteList"
              :key="video.id"
              :video="video"
            />
          </div>
          <el-empty v-else description="暂无收藏" />
        </div>
      </el-tab-pane>

      <!-- 动态 -->
      <el-tab-pane label="动态" name="dynamics">
        <div class="tab-content">
          <div v-if="dynamics.length > 0" class="dynamic-list">
            <div v-for="item in dynamics" :key="item.id" class="dynamic-item card">
              <p class="dynamic-content">{{ item.content }}</p>
              <span class="dynamic-time">{{ formatDate(item.time) }}</span>
            </div>
          </div>
          <el-empty v-else description="暂无动态" />
        </div>
      </el-tab-pane>

      <!-- 关注 -->
      <el-tab-pane label="关注" name="follows">
        <div class="tab-content">
          <div v-if="followList.length > 0" class="follow-list">
            <div v-for="item in followList" :key="item.id" class="follow-item card">
              <el-avatar :size="40" :src="item.avatar" />
              <span class="follow-name">{{ item.name }}</span>
              <el-button size="small" round>已关注</el-button>
            </div>
          </div>
          <el-empty v-else description="暂无关注" />
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<style lang="scss" scoped>
.user-space-page {
  padding-bottom: $spacing-xl;
}

// 用户信息卡
.user-banner {
  overflow: hidden;
  margin-bottom: $spacing-lg;

  .banner-bg {
    height: 120px;
    background: linear-gradient(135deg, $color-primary, $color-secondary);
  }

  .user-info {
    display: flex;
    align-items: flex-end;
    gap: $spacing-md;
    padding: 0 $spacing-xl $spacing-lg;
    margin-top: -40px;
    position: relative;

    .user-avatar {
      border: 4px solid $bg-card;
      flex-shrink: 0;
      background: $color-primary;
      color: $text-white;
      font-size: $font-size-xl;
      font-weight: 700;
    }

    .user-detail {
      flex: 1;
      padding-bottom: $spacing-xs;

      .user-name-row {
        display: flex;
        align-items: center;
        gap: $spacing-sm;
        margin-bottom: $spacing-xs;

        .user-name {
          font-size: $font-size-xxl;
          font-weight: 700;
          color: $text-primary;
        }
      }

      .user-signature {
        font-size: $font-size-sm;
        color: $text-regular;
        margin-bottom: $spacing-sm;
      }

      .user-stats {
        display: flex;
        gap: $spacing-lg;

        .stat {
          font-size: $font-size-sm;
          color: $text-secondary;

          strong {
            font-size: $font-size-md;
            color: $text-primary;
            font-weight: 600;
            margin-right: 2px;
          }
        }
      }
    }

    .el-button--primary {
      background: $color-primary;
      border-color: $color-primary;
      margin-bottom: $spacing-xs;
    }
  }
}

// Tab 区域
.space-tabs {
  :deep(.el-tabs__item) {
    font-size: $font-size-md;
    font-weight: 500;
  }
  :deep(.el-tabs__active-bar) {
    background-color: $color-primary;
  }
}

.tab-content {
  min-height: 200px;
  padding-top: $spacing-sm;
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-md;
}

// 动态列表
.dynamic-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-sm;

  .dynamic-item {
    padding: $spacing-md;

    .dynamic-content {
      font-size: $font-size-base;
      color: $text-primary;
      margin-bottom: $spacing-xs;
    }
    .dynamic-time {
      font-size: $font-size-xs;
      color: $text-secondary;
    }
  }
}

// 关注列表
.follow-list {
  display: flex;
  flex-direction: column;
  gap: $spacing-sm;

  .follow-item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-md;

    .follow-name {
      flex: 1;
      font-size: $font-size-base;
      color: $text-primary;
    }
  }
}
</style>
