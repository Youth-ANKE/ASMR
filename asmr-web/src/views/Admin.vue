<script setup lang="ts">
// 后台管理 - 视频审核队列、数据统计概览
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  VideoCamera,
  User,
  View,
  Warning,
  Check,
  Close,
} from '@element-plus/icons-vue'
import {
  getAuditVideos,
  auditVideo,
  getStatistics,
} from '@/api/video'
import { formatCount, formatDateTime } from '@/utils/format'

// 统计数据
const statistics = ref({
  totalVideos: 0,
  totalUsers: 0,
  totalPlays: 0,
  pendingAudit: 0,
})

// 审核队列
const auditList = ref<VideoInfo[]>([])
// 加载状态
const loading = ref(false)
// 当前筛选状态
const auditStatus = ref('pending')
// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 统计卡片配置
const statCards = ref([
  { key: 'totalVideos', label: '视频总数', icon: VideoCamera, color: '#FB7299' },
  { key: 'totalUsers', label: '用户总数', icon: User, color: '#00AEEC' },
  { key: 'totalPlays', label: '总播放量', icon: View, color: '#67c23a' },
  { key: 'pendingAudit', label: '待审核', icon: Warning, color: '#e6a23c' },
])

// 状态选项
const statusOptions = [
  { value: 'pending', label: '待审核' },
  { value: 'approved', label: '已通过' },
  { value: 'rejected', label: '已拒绝' },
]

// 获取统计数据
async function fetchStatistics(): Promise<void> {
  try {
    const data = await getStatistics()
    statistics.value = data
  } catch (e) {
    console.error('获取统计数据失败:', e)
  }
}

// 获取审核列表
async function fetchAuditList(): Promise<void> {
  loading.value = true
  try {
    const data = await getAuditVideos({
      page: currentPage.value,
      pageSize: pageSize.value,
      status: auditStatus.value,
    })
    auditList.value = data.list || []
    total.value = data.total || 0
  } catch (e) {
    console.error('获取审核列表失败:', e)
  } finally {
    loading.value = false
  }
}

// 通过审核
async function handleApprove(id: number): Promise<void> {
  try {
    await ElMessageBox.confirm('确认通过该视频审核？', '提示', {
      type: 'warning',
    })
    await auditVideo(id, 'approved')
    ElMessage.success('已通过审核')
    fetchAuditList()
    fetchStatistics()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('审核操作失败:', e)
    }
  }
}

// 拒绝审核
async function handleReject(id: number): Promise<void> {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputType: 'textarea',
      inputPlaceholder: '请输入拒绝原因...',
    })
    await auditVideo(id, 'rejected', value)
    ElMessage.success('已拒绝审核')
    fetchAuditList()
    fetchStatistics()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('审核操作失败:', e)
    }
  }
}

// 状态变化
function handleStatusChange(): void {
  currentPage.value = 1
  fetchAuditList()
}

// 分页变化
function handlePageChange(page: number): void {
  currentPage.value = page
  fetchAuditList()
}

// 状态标签类型
function getStatusType(status: string): 'primary' | 'success' | 'warning' | 'info' | 'danger' {
  switch (status) {
    case 'pending':
      return 'warning'
    case 'approved':
      return 'success'
    case 'rejected':
      return 'danger'
    default:
      return 'info'
  }
}

// 状态标签文字
function getStatusText(status: string): string {
  switch (status) {
    case 'pending':
      return '待审核'
    case 'approved':
      return '已通过'
    case 'rejected':
      return '已拒绝'
    default:
      return '未知'
  }
}

onMounted(() => {
  fetchStatistics()
  fetchAuditList()
})
</script>

<template>
  <div class="admin-page">
    <h1 class="page-title">后台管理</h1>

    <!-- 数据统计概览 -->
    <div class="stats-overview">
      <div
        v-for="card in statCards"
        :key="card.key"
        class="stat-card card"
      >
        <div class="stat-icon" :style="{ background: card.color }">
          <el-icon size="24"><component :is="card.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ formatCount(statistics[card.key as keyof typeof statistics]) }}</span>
          <span class="stat-label">{{ card.label }}</span>
        </div>
      </div>
    </div>

    <!-- 视频审核队列 -->
    <div class="audit-section card">
      <div class="section-header">
        <h2 class="section-title">视频审核队列</h2>
        <el-radio-group v-model="auditStatus" @change="handleStatusChange">
          <el-radio-button
            v-for="opt in statusOptions"
            :key="opt.value"
            :value="opt.value"
          >
            {{ opt.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <!-- 审核列表表格 -->
      <el-table
        v-loading="loading"
        :data="auditList"
        style="width: 100%"
        class="audit-table"
      >
        <el-table-column label="视频" min-width="280">
          <template #default="{ row }">
            <div class="video-cell">
              <img
                v-if="row.cover"
                :src="row.cover"
                class="video-thumb"
                alt="封面"
              />
              <div class="video-info">
                <p class="video-title text-ellipsis">{{ row.title }}</p>
                <span class="video-up">UP: {{ row.upName }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="分区" width="100">
          <template #default="{ row }">
            {{ row.categoryName || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="时长" width="80">
          <template #default="{ row }">
            {{ formatCount(row.duration) }}s
          </template>
        </el-table-column>

        <el-table-column label="投稿时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status || auditStatus)" size="small">
              {{ getStatusText(row.status || auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <template v-if="auditStatus === 'pending'">
              <el-button
                type="success"
                size="small"
                :icon="Check"
                @click="handleApprove(row.id)"
              >
                通过
              </el-button>
              <el-button
                type="danger"
                size="small"
                :icon="Close"
                @click="handleReject(row.id)"
              >
                拒绝
              </el-button>
            </template>
            <span v-else class="text-secondary">已处理</span>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div v-if="total > pageSize" class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          layout="prev, pager, next, total"
          background
          @current-change="handlePageChange"
        />
      </div>

      <el-empty
        v-if="!loading && auditList.length === 0"
        description="暂无待审核视频"
      />
    </div>
  </div>
</template>

<style lang="scss" scoped>
.admin-page {
  padding-bottom: $spacing-xl;
}

.page-title {
  font-size: $font-size-xxl;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: $spacing-lg;
}

// 统计概览
.stats-overview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-md;
  margin-bottom: $spacing-lg;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  padding: $spacing-lg;

  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: $radius-md;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $text-white;
    flex-shrink: 0;
  }

  .stat-info {
    display: flex;
    flex-direction: column;

    .stat-value {
      font-size: $font-size-xxl;
      font-weight: 700;
      color: $text-primary;
      line-height: 1.2;
    }
    .stat-label {
      font-size: $font-size-sm;
      color: $text-secondary;
      margin-top: 2px;
    }
  }
}

// 审核区域
.audit-section {
  padding: $spacing-lg;

  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: $spacing-md;

    .section-title {
      font-size: $font-size-lg;
      font-weight: 600;
      color: $text-primary;
    }
  }
}

// 表格视频单元格
.video-cell {
  display: flex;
  align-items: center;
  gap: $spacing-sm;

  .video-thumb {
    width: 80px;
    height: 45px;
    object-fit: cover;
    border-radius: $radius-sm;
    flex-shrink: 0;
    background: $bg-dark;
  }

  .video-info {
    min-width: 0;

    .video-title {
      font-size: $font-size-sm;
      color: $text-primary;
      margin-bottom: 2px;
    }
    .video-up {
      font-size: $font-size-xs;
      color: $text-secondary;
    }
  }
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: $spacing-lg;
}
</style>
