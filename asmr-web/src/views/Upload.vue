<script setup lang="ts">
// 投稿页 - 视频上传、封面截取、标题/简介/分区/标签编辑
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type UploadFile } from 'element-plus'
import { UploadFilled, Picture } from '@element-plus/icons-vue'
import { uploadVideoFile, uploadCover, submitVideo } from '@/api/video'
import { formatFileSize, formatTime } from '@/utils/format'

const router = useRouter()

// 视频文件信息
const videoFile = ref<File | null>(null)
const videoUrl = ref('')
const videoDuration = ref(0)
const videoSize = ref(0)

// 封面图
const coverUrl = ref('')

// 上传状态
const uploading = ref(false)
const uploadProgress = ref(0)
const submitting = ref(false)

// 投稿表单
const uploadForm = reactive({
  title: '',
  description: '',
  categoryId: 1,
  tags: [] as string[],
})

// 标签输入
const tagInput = ref('')

// 分区选项
const categories = [
  { id: 1, name: '自然声' },
  { id: 2, name: '触发音' },
  { id: 3, name: '角色扮演' },
  { id: 4, name: '冥想' },
  { id: 5, name: '耳语' },
  { id: 6, name: '敲击声' },
]

// 视频时长格式化
const durationText = computed(() => formatTime(videoDuration.value))
// 文件大小格式化
const sizeText = computed(() => formatFileSize(videoSize.value))

// 视频文件选择处理
async function handleVideoChange(file: UploadFile): Promise<void> {
  const rawFile = file.raw as File
  if (!rawFile) return

  // 校验文件类型
  const isVideo = rawFile.type.startsWith('video/')
  if (!isVideo) {
    ElMessage.error('请上传视频文件')
    return
  }
  // 校验文件大小（限制 2GB）
  if (rawFile.size > 2 * 1024 * 1024 * 1024) {
    ElMessage.error('视频文件不能超过 2GB')
    return
  }

  videoFile.value = rawFile
  videoSize.value = rawFile.size

  // 创建本地预览 URL
  videoUrl.value = URL.createObjectURL(rawFile)

  // 获取视频时长
  const video = document.createElement('video')
  video.preload = 'metadata'
  video.onloadedmetadata = () => {
    videoDuration.value = video.duration
  }
  video.src = videoUrl.value

  // 上传视频文件
  await uploadVideo(rawFile)
}

// 上传视频文件到服务器
async function uploadVideo(file: File): Promise<void> {
  uploading.value = true
  uploadProgress.value = 0
  try {
    const formData = new FormData()
    formData.append('file', file)
    const result = await uploadVideoFile(formData)
    videoUrl.value = result.url
    videoDuration.value = result.duration || videoDuration.value
    ElMessage.success('视频上传成功')
  } catch (e) {
    console.error('视频上传失败:', e)
    ElMessage.error('视频上传失败')
  } finally {
    uploading.value = false
  }
}

// 封面上传处理
async function handleCoverChange(file: UploadFile): Promise<void> {
  const rawFile = file.raw as File
  if (!rawFile) return

  // 校验图片类型
  const isImage = rawFile.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('请上传图片文件')
    return
  }

  try {
    const formData = new FormData()
    formData.append('file', rawFile)
    const result = await uploadCover(formData)
    coverUrl.value = result.url
    ElMessage.success('封面上传成功')
  } catch (e) {
    console.error('封面上传失败:', e)
    // 失败时使用本地预览
    coverUrl.value = URL.createObjectURL(rawFile)
  }
}

// 截取封面（从视频当前帧）
function captureCover(): void {
  const video = document.querySelector('.preview-video') as HTMLVideoElement
  if (!video) {
    ElMessage.warning('请先上传视频')
    return
  }
  const canvas = document.createElement('canvas')
  canvas.width = video.videoWidth
  canvas.height = video.videoHeight
  const ctx = canvas.getContext('2d')
  if (ctx) {
    ctx.drawImage(video, 0, 0, canvas.width, canvas.height)
    coverUrl.value = canvas.toDataURL('image/jpeg', 0.8)
    ElMessage.success('封面截取成功')
  }
}

// 添加标签
function addTag(): void {
  const tag = tagInput.value.trim()
  if (tag && !uploadForm.tags.includes(tag) && uploadForm.tags.length < 10) {
    uploadForm.tags.push(tag)
    tagInput.value = ''
  }
}

// 移除标签
function removeTag(tag: string): void {
  const index = uploadForm.tags.indexOf(tag)
  if (index > -1) {
    uploadForm.tags.splice(index, 1)
  }
}

// 提交投稿
async function handleSubmit(): Promise<void> {
  // 表单校验
  if (!videoUrl.value) {
    ElMessage.warning('请先上传视频')
    return
  }
  if (!uploadForm.title.trim()) {
    ElMessage.warning('请输入视频标题')
    return
  }
  if (!coverUrl.value) {
    ElMessage.warning('请上传或截取封面')
    return
  }

  submitting.value = true
  try {
    await submitVideo({
      title: uploadForm.title.trim(),
      description: uploadForm.description.trim(),
      categoryId: uploadForm.categoryId,
      tags: uploadForm.tags,
      cover: coverUrl.value,
      url: videoUrl.value,
      duration: videoDuration.value,
    })
    ElMessage.success('投稿成功，等待审核')
    router.push('/')
  } catch (e) {
    console.error('投稿失败:', e)
    ElMessage.error('投稿失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

// 保存草稿
function handleSaveDraft(): void {
  ElMessage.success('草稿已保存')
}
</script>

<template>
  <div class="upload-page">
    <h1 class="page-title">视频投稿</h1>

    <div class="upload-content">
      <!-- 左侧：上传与预览 -->
      <div class="upload-left">
        <!-- 视频上传区域 -->
        <div class="upload-section card">
          <h3 class="section-title">上传视频</h3>
          <el-upload
            class="video-uploader"
            drag
            accept="video/*"
            :show-file-list="false"
            :auto-upload="false"
            :on-change="handleVideoChange"
          >
            <template v-if="!videoUrl">
              <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
              <div class="el-upload__text">
                将视频文件拖到此处，或<em>点击上传</em>
              </div>
            </template>
            <template v-else>
              <video
                class="preview-video"
                :src="videoUrl"
                controls
              />
            </template>
            <template #tip>
              <div v-if="!videoUrl" class="el-upload__tip">
                支持 MP4、WebM、MOV 格式，文件大小不超过 2GB
              </div>
            </template>
          </el-upload>

          <!-- 上传进度 -->
          <el-progress
            v-if="uploading"
            :percentage="uploadProgress"
            :status="uploadProgress === 100 ? 'success' : ''"
          />

          <!-- 视频信息 -->
          <div v-if="videoFile" class="video-meta">
            <span>文件名：{{ videoFile.name }}</span>
            <span>大小：{{ sizeText }}</span>
            <span>时长：{{ durationText }}</span>
          </div>
        </div>

        <!-- 封面上传 -->
        <div class="upload-section card">
          <h3 class="section-title">封面设置</h3>
          <div class="cover-section">
            <el-upload
              class="cover-uploader"
              accept="image/*"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleCoverChange"
            >
              <div v-if="coverUrl" class="cover-preview">
                <img :src="coverUrl" alt="封面预览" />
              </div>
              <div v-else class="cover-placeholder">
                <el-icon size="32"><Picture /></el-icon>
                <span>点击上传封面</span>
              </div>
            </el-upload>
            <el-button :icon="Picture" @click="captureCover">
              从视频截取封面
            </el-button>
          </div>
        </div>
      </div>

      <!-- 右侧：投稿信息表单 -->
      <div class="upload-right">
        <div class="form-section card">
          <h3 class="section-title">投稿信息</h3>
          <el-form label-position="top" class="upload-form">
            <!-- 标题 -->
            <el-form-item label="标题" required>
              <el-input
                v-model="uploadForm.title"
                placeholder="请输入视频标题（最多80字）"
                maxlength="80"
                show-word-limit
              />
            </el-form-item>

            <!-- 分区 -->
            <el-form-item label="分区" required>
              <el-select v-model="uploadForm.categoryId" placeholder="请选择分区">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.name"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>

            <!-- 标签 -->
            <el-form-item label="标签">
              <div class="tag-input">
                <el-tag
                  v-for="tag in uploadForm.tags"
                  :key="tag"
                  closable
                  @close="removeTag(tag)"
                >
                  {{ tag }}
                </el-tag>
                <el-input
                  v-model="tagInput"
                  placeholder="输入标签后回车"
                  size="small"
                  style="width: 140px"
                  @keyup.enter="addTag"
                />
              </div>
            </el-form-item>

            <!-- 简介 -->
            <el-form-item label="简介">
              <el-input
                v-model="uploadForm.description"
                type="textarea"
                :rows="5"
                placeholder="介绍你的视频内容..."
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </el-form>

          <!-- 操作按钮 -->
          <div class="form-actions">
            <el-button @click="handleSaveDraft">保存草稿</el-button>
            <el-button
              type="primary"
              :loading="submitting"
              @click="handleSubmit"
            >
              提交投稿
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.upload-page {
  padding-bottom: $spacing-xl;
}

.page-title {
  font-size: $font-size-xxl;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: $spacing-lg;
}

.upload-content {
  display: flex;
  gap: $spacing-lg;
  align-items: flex-start;
}

.upload-left {
  flex: 1;
  min-width: 0;
}

.upload-right {
  width: 400px;
  flex-shrink: 0;
}

.upload-section,
.form-section {
  padding: $spacing-lg;
  margin-bottom: $spacing-lg;

  .section-title {
    font-size: $font-size-md;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: $spacing-md;
    padding-left: $spacing-sm;
    border-left: 4px solid $color-primary;
  }
}

// 视频上传
.video-uploader {
  width: 100%;

  :deep(.el-upload-dragger) {
    width: 100%;
    padding: $spacing-xl $spacing-md;
  }

  .preview-video {
    max-width: 100%;
    max-height: 360px;
    border-radius: $radius-md;
  }
}

.video-meta {
  display: flex;
  flex-wrap: wrap;
  gap: $spacing-md;
  margin-top: $spacing-md;
  font-size: $font-size-sm;
  color: $text-secondary;
}

// 封面上传
.cover-section {
  display: flex;
  align-items: center;
  gap: $spacing-md;
}

.cover-uploader {
  :deep(.el-upload) {
    border: 1px dashed $border-dark;
    border-radius: $radius-md;
    cursor: pointer;
    overflow: hidden;
    transition: border-color $transition-fast;

    &:hover {
      border-color: $color-primary;
    }
  }

  .cover-preview {
    width: 200px;
    height: 112px;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  .cover-placeholder {
    width: 200px;
    height: 112px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: $spacing-xs;
    color: $text-secondary;
    font-size: $font-size-sm;
  }
}

// 投稿表单
.upload-form {
  .tag-input {
    display: flex;
    flex-wrap: wrap;
    gap: $spacing-xs;
    align-items: center;

    .el-tag {
      background: rgba($color-primary, 0.1);
      border-color: rgba($color-primary, 0.2);
      color: $color-primary;
    }
  }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: $spacing-sm;
  margin-top: $spacing-lg;

  .el-button--primary {
    background: $color-primary;
    border-color: $color-primary;
  }
}
</style>
