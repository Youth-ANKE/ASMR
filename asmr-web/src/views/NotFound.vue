<script setup lang="ts">
// 404 页面
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="not-found">
    <div class="content">
      <h1 class="code">404</h1>
      <p class="desc">抱歉，您访问的页面不存在</p>
      <el-button type="primary" @click="router.push('/')">返回首页</el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.not-found {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: $bg-page;

  .content {
    text-align: center;

    .code {
      font-size: 120px;
      font-weight: 700;
      color: $color-primary;
      line-height: 1;
      margin-bottom: $spacing-md;
    }
    .desc {
      font-size: $font-size-lg;
      color: $text-regular;
      margin-bottom: $spacing-xl;
    }
    .el-button--primary {
      background: $color-primary;
      border-color: $color-primary;
    }
  }
}
</style>
