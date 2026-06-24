<script setup lang="ts">
// 主布局组件 - B站风格
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Search,
  VideoCamera,
  User,
  ArrowDown,
  HomeFilled,
  Setting,
  SwitchButton,
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 搜索关键词
const searchKeyword = ref('')

// 侧边分区导航列表
const categories = ref([
  { id: 1, name: '自然声', icon: '🌊' },
  { id: 2, name: '触发音', icon: '✨' },
  { id: 3, name: '角色扮演', icon: '🎭' },
  { id: 4, name: '冥想', icon: '🧘' },
  { id: 5, name: '耳语', icon: '💬' },
  { id: 6, name: '敲击声', icon: '🎵' },
])

// 当前激活的分区
const activeCategoryId = ref<number | null>(null)

// 是否已登录
const isLogin = computed(() => userStore.isLogin)

// 搜索
function handleSearch(): void {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/search', query: { keyword: searchKeyword.value.trim() } })
  }
}

// 选择分区
function selectCategory(id: number): void {
  activeCategoryId.value = id
  router.push({ path: '/', query: { category: id } })
}

// 跳转投稿
function goUpload(): void {
  router.push('/upload')
}

// 跳转个人空间
function goSpace(): void {
  if (userStore.userId) {
    router.push(`/space/${userStore.userId}`)
  }
}

// 跳转后台
function goAdmin(): void {
  router.push('/admin')
}

// 退出登录
async function handleLogout(): Promise<void> {
  await userStore.logout()
  router.push('/')
}
</script>

<template>
  <div class="main-layout">
    <!-- 顶部导航栏 -->
    <header class="header">
      <div class="header-inner">
        <!-- Logo -->
        <div class="logo" @click="router.push('/')">
          <span class="logo-icon">🎧</span>
          <span class="logo-text">ASMR</span>
        </div>

        <!-- 搜索框 -->
        <div class="search-box">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索 ASMR 视频"
            :prefix-icon="Search"
            clearable
            @keyup.enter="handleSearch"
          />
          <el-button type="primary" :icon="Search" @click="handleSearch" />
        </div>

        <!-- 右侧操作区 -->
        <div class="header-actions">
          <!-- 投稿按钮 -->
          <el-button type="primary" :icon="VideoCamera" round @click="goUpload">
            投稿
          </el-button>

          <!-- 未登录：显示登录按钮 -->
          <template v-if="!isLogin">
            <el-button text @click="router.push('/login')">登录</el-button>
          </template>

          <!-- 已登录：显示用户头像下拉菜单 -->
          <template v-else>
            <el-dropdown trigger="click" @command="(cmd: string) => {
              if (cmd === 'space') goSpace()
              else if (cmd === 'admin') goAdmin()
              else if (cmd === 'logout') handleLogout()
            }">
              <div class="user-info">
                <el-avatar :size="32" :src="userStore.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="username">{{ userStore.username }}</span>
                <el-icon class="arrow"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="space" :icon="HomeFilled">
                    个人空间
                  </el-dropdown-item>
                  <el-dropdown-item command="admin" :icon="Setting">
                    后台管理
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" :icon="SwitchButton" divided>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </header>

    <!-- 主体内容区 -->
    <div class="body">
      <!-- 侧边分区导航 -->
      <aside class="sidebar">
        <nav class="category-nav">
          <div
            v-for="cat in categories"
            :key="cat.id"
            class="category-item"
            :class="{ active: activeCategoryId === cat.id }"
            @click="selectCategory(cat.id)"
          >
            <span class="cat-icon">{{ cat.icon }}</span>
            <span class="cat-name">{{ cat.name }}</span>
          </div>
        </nav>
      </aside>

      <!-- 主内容区域 -->
      <main class="content">
        <router-view />
      </main>
    </div>

    <!-- 底部信息 -->
    <footer class="footer">
      <div class="footer-inner">
        <p>ASMR 平台 - 沉浸式助眠音频视频社区</p>
        <p class="copyright">© 2024 ASMR Platform. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<style lang="scss" scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

// 顶部导航栏
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: $header-height;
  background: $bg-card;
  box-shadow: $shadow-sm;

  .header-inner {
    max-width: $content-max-width;
    height: 100%;
    margin: 0 auto;
    padding: 0 $spacing-lg;
    display: flex;
    align-items: center;
    gap: $spacing-lg;
  }
}

.logo {
  display: flex;
  align-items: center;
  gap: $spacing-xs;
  cursor: pointer;
  flex-shrink: 0;

  .logo-icon {
    font-size: $font-size-xl;
  }
  .logo-text {
    font-size: $font-size-lg;
    font-weight: 700;
    color: $color-primary;
    letter-spacing: 1px;
  }
}

.search-box {
  flex: 1;
  max-width: 480px;
  display: flex;
  gap: 0;

  :deep(.el-input__wrapper) {
    border-radius: $radius-md 0 0 $radius-md;
    box-shadow: 0 0 0 1px $border-base inset;
  }
  .el-button {
    border-radius: 0 $radius-md $radius-md 0;
    background: $color-primary;
    border-color: $color-primary;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: $spacing-md;
  flex-shrink: 0;

  .el-button--primary {
    background: $color-primary;
    border-color: $color-primary;

    &:hover {
      background: $color-primary-dark;
      border-color: $color-primary-dark;
    }
  }
}

.user-info {
  display: flex;
  align-items: center;
  gap: $spacing-xs;
  cursor: pointer;
  padding: $spacing-xs $spacing-sm;
  border-radius: $radius-md;
  transition: background $transition-fast;

  &:hover {
    background: $bg-hover;
  }

  .username {
    font-size: $font-size-base;
    color: $text-primary;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  .arrow {
    font-size: $font-size-xs;
    color: $text-secondary;
  }
}

// 主体区域
.body {
  flex: 1;
  display: flex;
  max-width: $content-max-width;
  width: 100%;
  margin: 0 auto;
}

.sidebar {
  width: $sidebar-width;
  flex-shrink: 0;
  padding: $spacing-md 0;
  position: sticky;
  top: $header-height;
  height: fit-content;
}

.category-nav {
  .category-item {
    display: flex;
    align-items: center;
    gap: $spacing-sm;
    padding: $spacing-sm $spacing-md;
    cursor: pointer;
    border-radius: $radius-md;
    transition: all $transition-fast;
    color: $text-regular;
    font-size: $font-size-base;

    &:hover {
      background: $bg-hover;
      color: $color-primary;
    }
    &.active {
      background: rgba($color-primary, 0.1);
      color: $color-primary;
      font-weight: 600;
    }

    .cat-icon {
      font-size: $font-size-md;
    }
  }
}

.content {
  flex: 1;
  min-width: 0;
  padding: $spacing-md;
}

// 底部
.footer {
  background: $bg-card;
  border-top: 1px solid $border-light;
  margin-top: $spacing-xl;

  .footer-inner {
    max-width: $content-max-width;
    margin: 0 auto;
    padding: $spacing-lg;
    text-align: center;
    color: $text-secondary;
    font-size: $font-size-sm;

    p {
      margin-bottom: $spacing-xs;
    }
    .copyright {
      font-size: $font-size-xs;
    }
  }
}
</style>
