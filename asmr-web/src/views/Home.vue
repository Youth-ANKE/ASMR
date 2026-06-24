<script setup lang="ts">
// 首页 - 轮播图、分区导航、瀑布流视频卡片、排行榜侧栏
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import VideoCard from '@/components/VideoCard.vue'
import { getRecommendVideos, getRankVideos } from '@/api/video'
import { formatCount } from '@/utils/format'

const router = useRouter()

// 轮播图数据
const banners = ref([
  { id: 1, image: '', title: '沉浸式自然白噪音 - 雨夜助眠', link: '/video/1' },
  { id: 2, image: '', title: '温柔耳语哄睡 - 深度放松', link: '/video/2' },
  { id: 3, image: '', title: 'ASMR 触发音合集 - 助眠解压', link: '/video/3' },
])

// 分区导航
const categories = ref([
  { id: 1, name: '自然声', icon: '🌊', desc: '雨声海浪' },
  { id: 2, name: '触发音', icon: '✨', desc: '敲击摩擦' },
  { id: 3, name: '角色扮演', icon: '🎭', desc: '情景演绎' },
  { id: 4, name: '冥想', icon: '🧘', desc: '引导冥想' },
  { id: 5, name: '耳语', icon: '💬', desc: '温柔耳语' },
  { id: 6, name: '敲击声', icon: '🎵', desc: '节奏敲击' },
])

// 推荐视频列表
const videoList = ref<VideoInfo[]>([])
// 排行榜视频
const rankList = ref<VideoInfo[]>([])
// 加载状态
const loading = ref(false)

// 获取推荐视频
async function fetchRecommendVideos(): Promise<void> {
  loading.value = true
  try {
    const data = await getRecommendVideos({ limit: 12 })
    videoList.value = data || []
  } catch (e) {
    console.error('获取推荐视频失败:', e)
  } finally {
    loading.value = false
  }
}

// 获取排行榜
async function fetchRankVideos(): Promise<void> {
  try {
    const data = await getRankVideos()
    rankList.value = data || []
  } catch (e) {
    console.error('获取排行榜失败:', e)
  }
}

// 点击轮播图
function goBanner(link: string): void {
  router.push(link)
}

// 点击分区
function goCategory(id: number): void {
  router.push({ path: '/search', query: { category: id } })
}

// 点击排行榜视频
function goVideo(id: number): void {
  router.push(`/video/${id}`)
}

onMounted(() => {
  fetchRecommendVideos()
  fetchRankVideos()
})
</script>

<template>
  <div class="home-page">
    <!-- 轮播图 -->
    <el-carousel height="280px" class="banner" :interval="5000" arrow="hover">
      <el-carousel-item v-for="banner in banners" :key="banner.id">
        <div class="banner-item" @click="goBanner(banner.link)">
          <div class="banner-bg" :style="{ background: `linear-gradient(135deg, ${banner.id === 1 ? '#FB7299, #fc8bab' : banner.id === 2 ? '#00AEEC, #2bc4f0' : '#9b59b6, #b370d4'})` }">
            <div class="banner-content">
              <h2 class="banner-title">{{ banner.title }}</h2>
              <el-button type="primary" round>立即收听</el-button>
            </div>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <!-- 分区导航 -->
    <div class="category-section">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="category-card"
        @click="goCategory(cat.id)"
      >
        <span class="cat-icon">{{ cat.icon }}</span>
        <span class="cat-name">{{ cat.name }}</span>
        <span class="cat-desc">{{ cat.desc }}</span>
      </div>
    </div>

    <!-- 主体内容：视频列表 + 排行榜 -->
    <div class="main-content">
      <!-- 视频瀑布流 -->
      <div class="video-section">
        <div class="section-header">
          <h2 class="section-title">推荐视频</h2>
        </div>
        <div v-loading="loading" class="video-grid">
          <VideoCard
            v-for="video in videoList"
            :key="video.id"
            :video="video"
          />
          <el-empty v-if="!loading && videoList.length === 0" description="暂无视频" />
        </div>
      </div>

      <!-- 排行榜侧栏 -->
      <aside class="rank-sidebar">
        <div class="section-header">
          <h2 class="section-title">排行榜</h2>
        </div>
        <div class="rank-list">
          <div
            v-for="(video, index) in rankList"
            :key="video.id"
            class="rank-item"
            @click="goVideo(video.id)"
          >
            <span class="rank-num" :class="{ top: index < 3 }">{{ index + 1 }}</span>
            <div class="rank-info">
              <p class="rank-title text-ellipsis">{{ video.title }}</p>
              <span class="rank-play">{{ formatCount(video.playCount) }}播放</span>
            </div>
          </div>
          <el-empty v-if="rankList.length === 0" description="暂无排行" :image-size="60" />
        </div>
      </aside>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.home-page {
  padding-bottom: $spacing-xl;
}

// 轮播图
.banner {
  border-radius: $radius-lg;
  overflow: hidden;
  margin-bottom: $spacing-lg;

  .banner-item {
    width: 100%;
    height: 100%;
    cursor: pointer;
  }

  .banner-bg {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .banner-content {
    text-align: center;
    color: $text-white;

    .banner-title {
      font-size: $font-size-title;
      font-weight: 700;
      margin-bottom: $spacing-md;
      text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
    }
    .el-button--primary {
      background: rgba(255, 255, 255, 0.9);
      border-color: transparent;
      color: $color-primary;
      font-weight: 600;

      &:hover {
        background: $text-white;
      }
    }
  }
}

// 分区导航
.category-section {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: $spacing-md;
  margin-bottom: $spacing-lg;

  .category-card {
    background: $bg-card;
    border-radius: $radius-lg;
    padding: $spacing-md;
    text-align: center;
    cursor: pointer;
    transition: all $transition-base;
    box-shadow: $shadow-sm;

    &:hover {
      transform: translateY(-3px);
      box-shadow: $shadow-md;

      .cat-icon {
        transform: scale(1.2);
      }
    }

    .cat-icon {
      display: block;
      font-size: 32px;
      margin-bottom: $spacing-xs;
      transition: transform $transition-base;
    }
    .cat-name {
      display: block;
      font-size: $font-size-md;
      font-weight: 600;
      color: $text-primary;
    }
    .cat-desc {
      display: block;
      font-size: $font-size-xs;
      color: $text-secondary;
      margin-top: 2px;
    }
  }
}

// 主体内容
.main-content {
  display: flex;
  gap: $spacing-lg;
}

.video-section {
  flex: 1;
  min-width: 0;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: $spacing-md;

  .section-title {
    font-size: $font-size-lg;
    font-weight: 600;
    color: $text-primary;
    position: relative;
    padding-left: $spacing-sm;

    &::before {
      content: '';
      position: absolute;
      left: 0;
      top: 50%;
      transform: translateY(-50%);
      width: 4px;
      height: 16px;
      background: $color-primary;
      border-radius: $radius-sm;
    }
  }
}

.video-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-md;
  min-height: 200px;
}

// 排行榜侧栏
.rank-sidebar {
  width: 280px;
  flex-shrink: 0;
}

.rank-list {
  background: $bg-card;
  border-radius: $radius-lg;
  padding: $spacing-sm $spacing-md;
  box-shadow: $shadow-sm;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: $spacing-sm;
  padding: $spacing-sm 0;
  cursor: pointer;
  border-bottom: 1px solid $border-light;

  &:last-child {
    border-bottom: none;
  }
  &:hover {
    .rank-title {
      color: $color-primary;
    }
  }

  .rank-num {
    flex-shrink: 0;
    width: 24px;
    height: 24px;
    line-height: 24px;
    text-align: center;
    font-size: $font-size-sm;
    font-weight: 700;
    color: $text-secondary;
    border-radius: $radius-sm;

    &.top {
      color: $text-white;
      background: $color-primary;
    }
  }

  .rank-info {
    flex: 1;
    min-width: 0;

    .rank-title {
      font-size: $font-size-sm;
      color: $text-primary;
      margin-bottom: 2px;
      transition: color $transition-fast;
    }
    .rank-play {
      font-size: $font-size-xs;
      color: $text-secondary;
    }
  }
}
</style>
