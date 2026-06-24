<script setup lang="ts">
// 搜索页 - 搜索结果列表、筛选条件（分区/时长/时间）
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import VideoCard from '@/components/VideoCard.vue'
import { searchVideos } from '@/api/video'

const route = useRoute()
const router = useRouter()

// 搜索关键词
const keyword = computed(() => (route.query.keyword as string) || '')
// 搜索结果
const resultList = ref<VideoInfo[]>([])
// 加载状态
const loading = ref(false)
// 分页
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(12)

// 筛选条件
const filters = ref({
  categoryId: Number(route.query.category) || 0,
  duration: '',
  order: 'latest',
})

// 分区选项
const categories = ref([
  { id: 0, name: '全部分区' },
  { id: 1, name: '自然声' },
  { id: 2, name: '触发音' },
  { id: 3, name: '角色扮演' },
  { id: 4, name: '冥想' },
  { id: 5, name: '耳语' },
  { id: 6, name: '敲击声' },
])

// 时长选项
const durationOptions = [
  { value: '', label: '全部时长' },
  { value: 'short', label: '10分钟以下' },
  { value: 'medium', label: '10-30分钟' },
  { value: 'long', label: '30分钟以上' },
]

// 排序选项
const orderOptions = [
  { value: 'latest', label: '最新发布' },
  { value: 'hot', label: '最多播放' },
  { value: 'play', label: '最多弹幕' },
]

// 搜索视频
async function fetchSearchResults(): Promise<void> {
  if (!keyword.value && !filters.value.categoryId) {
    resultList.value = []
    total.value = 0
    return
  }
  loading.value = true
  try {
    const data = await searchVideos(keyword.value, {
      page: currentPage.value,
      pageSize: pageSize.value,
      categoryId: filters.value.categoryId || undefined,
      duration: filters.value.duration || undefined,
      order: filters.value.order,
    })
    resultList.value = data.list || []
    total.value = data.total || 0
  } catch (e) {
    console.error('搜索失败:', e)
  } finally {
    loading.value = false
  }
}

// 选择分区
function selectCategory(id: number): void {
  filters.value.categoryId = id
  currentPage.value = 1
  fetchSearchResults()
}

// 筛选条件变化
function handleFilterChange(): void {
  currentPage.value = 1
  fetchSearchResults()
}

// 分页变化
function handlePageChange(page: number): void {
  currentPage.value = page
  fetchSearchResults()
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 监听路由关键词变化
watch(
  () => route.query.keyword,
  () => {
    currentPage.value = 1
    fetchSearchResults()
  }
)

onMounted(() => {
  fetchSearchResults()
})
</script>

<template>
  <div class="search-page">
    <!-- 搜索标题 -->
    <div class="search-header">
      <h2 class="search-title">
        搜索 "<span class="keyword">{{ keyword || '全部' }}</span>" 的结果
      </h2>
      <span class="result-count">共 {{ total }} 条结果</span>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar card">
      <!-- 分区筛选 -->
      <div class="filter-row">
        <span class="filter-label">分区：</span>
        <div class="filter-options">
          <span
            v-for="cat in categories"
            :key="cat.id"
            class="filter-tag"
            :class="{ active: filters.categoryId === cat.id }"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
          </span>
        </div>
      </div>

      <!-- 时长筛选 -->
      <div class="filter-row">
        <span class="filter-label">时长：</span>
        <div class="filter-options">
          <span
            v-for="opt in durationOptions"
            :key="opt.value"
            class="filter-tag"
            :class="{ active: filters.duration === opt.value }"
            @click="filters.duration = opt.value; handleFilterChange()"
          >
            {{ opt.label }}
          </span>
        </div>
      </div>

      <!-- 排序 -->
      <div class="filter-row">
        <span class="filter-label">排序：</span>
        <div class="filter-options">
          <span
            v-for="opt in orderOptions"
            :key="opt.value"
            class="filter-tag"
            :class="{ active: filters.order === opt.value }"
            @click="filters.order = opt.value; handleFilterChange()"
          >
            {{ opt.label }}
          </span>
        </div>
      </div>
    </div>

    <!-- 搜索结果 -->
    <div v-loading="loading" class="result-section">
      <div v-if="resultList.length > 0" class="result-grid">
        <VideoCard
          v-for="video in resultList"
          :key="video.id"
          :video="video"
        />
      </div>
      <el-empty v-else-if="!loading" description="没有找到相关视频" />
    </div>

    <!-- 分页 -->
    <div v-if="total > pageSize" class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="prev, pager, next"
        background
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<style lang="scss" scoped>
.search-page {
  padding-bottom: $spacing-xl;
}

.search-header {
  display: flex;
  align-items: baseline;
  gap: $spacing-sm;
  margin-bottom: $spacing-md;

  .search-title {
    font-size: $font-size-xl;
    font-weight: 600;
    color: $text-primary;

    .keyword {
      color: $color-primary;
    }
  }
  .result-count {
    font-size: $font-size-sm;
    color: $text-secondary;
  }
}

.filter-bar {
  padding: $spacing-md;
  margin-bottom: $spacing-lg;
}

.filter-row {
  display: flex;
  align-items: flex-start;
  padding: $spacing-xs 0;

  &:not(:last-child) {
    border-bottom: 1px solid $border-light;
    padding-bottom: $spacing-sm;
    margin-bottom: $spacing-sm;
  }

  .filter-label {
    flex-shrink: 0;
    width: 50px;
    font-size: $font-size-sm;
    color: $text-secondary;
    line-height: 28px;
  }

  .filter-options {
    display: flex;
    flex-wrap: wrap;
    gap: $spacing-xs;
  }

  .filter-tag {
    padding: 2px $spacing-sm;
    font-size: $font-size-sm;
    color: $text-regular;
    border-radius: $radius-sm;
    cursor: pointer;
    line-height: 24px;
    transition: all $transition-fast;

    &:hover {
      color: $color-primary;
      background: rgba($color-primary, 0.05);
    }
    &.active {
      color: $text-white;
      background: $color-primary;
    }
  }
}

.result-section {
  min-height: 300px;
}

.result-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-md;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: $spacing-xl;
}
</style>
