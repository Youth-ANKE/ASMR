<script setup lang="ts">
// 视频卡片组件 - B站风格
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { VideoPlay as PlayIcon, ChatDotRound } from '@element-plus/icons-vue'
import { formatCount, formatTime, formatDate } from '@/utils/format'

const props = defineProps<{
  video: VideoInfo
}>()

const router = useRouter()

// 格式化播放量
const playCount = computed(() => formatCount(props.video.playCount))
// 格式化弹幕数
const danmuCount = computed(() => formatCount(props.video.danmuCount))
// 格式化时长
const duration = computed(() => formatTime(props.video.duration))
// 格式化发布时间
const publishTime = computed(() => formatDate(props.video.createdAt))

// 点击跳转播放页
function goPlay(): void {
  router.push(`/video/${props.video.id}`)
}

// 点击 UP 主
function goSpace(e: MouseEvent): void {
  e.stopPropagation()
  router.push(`/space/${props.video.upId}`)
}
</script>

<template>
  <div class="video-card" @click="goPlay">
    <!-- 封面区域 -->
    <div class="cover-wrapper">
      <img
        class="cover"
        :src="video.cover"
        :alt="video.title"
        loading="lazy"
      />
      <!-- 时长标签 -->
      <span class="duration">{{ duration }}</span>
      <!-- 播放量与弹幕数 -->
      <div class="cover-stats">
        <span class="stat">
          <el-icon><PlayIcon /></el-icon>
          {{ playCount }}
        </span>
        <span class="stat">
          <el-icon><ChatDotRound /></el-icon>
          {{ danmuCount }}
        </span>
      </div>
    </div>

    <!-- 信息区域 -->
    <div class="info">
      <h3 class="title text-ellipsis-2" :title="video.title">{{ video.title }}</h3>
      <div class="up">
        <span class="up-name" @click="goSpace">UP: {{ video.upName }}</span>
        <span class="time">{{ publishTime }}</span>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.video-card {
  cursor: pointer;
  transition: transform $transition-base;

  &:hover {
    transform: translateY(-2px);

    .cover {
      transform: scale(1.05);
    }
    .title {
      color: $color-primary;
    }
  }
}

.cover-wrapper {
  position: relative;
  width: 100%;
  aspect-ratio: 16 / 9;
  border-radius: $radius-md;
  overflow: hidden;
  background: $bg-dark;
}

.cover {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform $transition-base;
}

.duration {
  position: absolute;
  bottom: $spacing-xs;
  right: $spacing-xs;
  padding: 1px $spacing-xs;
  background: rgba(0, 0, 0, 0.6);
  color: $text-white;
  font-size: $font-size-xs;
  border-radius: $radius-sm;
  line-height: 1.6;
}

.cover-stats {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: $spacing-lg $spacing-xs $spacing-xs;
  display: flex;
  justify-content: space-between;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.5));
  opacity: 0;
  transition: opacity $transition-base;

  .stat {
    display: flex;
    align-items: center;
    gap: 2px;
    color: $text-white;
    font-size: $font-size-xs;

    .el-icon {
      font-size: $font-size-xs;
    }
  }
}

.video-card:hover .cover-stats {
  opacity: 1;
}

.info {
  padding: $spacing-sm $spacing-xs 0;

  .title {
    font-size: $font-size-base;
    font-weight: 500;
    line-height: 1.5;
    color: $text-primary;
    margin-bottom: $spacing-xs;
    transition: color $transition-fast;
    min-height: 42px;
  }

  .up {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-size: $font-size-xs;
    color: $text-secondary;

    .up-name {
      cursor: pointer;
      max-width: 60%;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;

      &:hover {
        color: $color-primary;
      }
    }
  }
}
</style>
