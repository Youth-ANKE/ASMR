<script setup lang="ts">
// 登录页 - 登录表单、第三方登录、注册链接
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 登录表单
const loginForm = reactive({
  username: '',
  password: '',
})
// 表单引用
const formRef = ref<FormInstance>()
// 加载状态
const loading = ref(false)

// 表单验证规则
const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为 2-20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 个字符', trigger: 'blur' },
  ],
}

// 登录
async function handleLogin(): Promise<void> {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await userStore.login(loginForm.username, loginForm.password)
      ElMessage.success('登录成功')
      // 跳转到重定向地址或首页
      const redirect = (route.query.redirect as string) || '/'
      router.push(redirect)
    } catch (e) {
      console.error('登录失败:', e)
      ElMessage.error('登录失败，请检查用户名和密码')
    } finally {
      loading.value = false
    }
  })
}

// 跳转注册
function goRegister(): void {
  router.push('/register')
}

// 第三方登录（占位）
function handleThirdLogin(type: string): void {
  ElMessage.info(`${type}登录功能开发中`)
}
</script>

<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-card">
        <!-- Logo -->
        <div class="logo">
          <span class="logo-icon">🎧</span>
          <h1 class="logo-text">ASMR 平台</h1>
          <p class="logo-desc">沉浸式助眠音频视频社区</p>
        </div>

        <!-- 登录表单 -->
        <el-form
          ref="formRef"
          :model="loginForm"
          :rules="rules"
          size="large"
          class="login-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 第三方登录 -->
        <div class="third-party">
          <el-divider>其他登录方式</el-divider>
          <div class="third-icons">
            <div class="third-icon wechat" @click="handleThirdLogin('微信')">微</div>
            <div class="third-icon qq" @click="handleThirdLogin('QQ')">Q</div>
            <div class="third-icon weibo" @click="handleThirdLogin('微博')">博</div>
          </div>
        </div>

        <!-- 注册链接 -->
        <div class="register-link">
          还没有账号？
          <el-link type="primary" :underline="false" @click="goRegister">
            立即注册
          </el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $color-primary 0%, $color-secondary 100%);
}

.login-container {
  width: 100%;
  max-width: 420px;
  padding: $spacing-lg;
}

.login-card {
  background: $bg-card;
  border-radius: $radius-xl;
  padding: $spacing-xl $spacing-xl $spacing-lg;
  box-shadow: $shadow-lg;
}

.logo {
  text-align: center;
  margin-bottom: $spacing-xl;

  .logo-icon {
    font-size: 48px;
  }
  .logo-text {
    font-size: $font-size-title;
    font-weight: 700;
    color: $color-primary;
    margin-top: $spacing-sm;
  }
  .logo-desc {
    font-size: $font-size-sm;
    color: $text-secondary;
    margin-top: $spacing-xs;
  }
}

.login-form {
  .login-btn {
    width: 100%;
    background: $color-primary;
    border-color: $color-primary;
    font-size: $font-size-md;
    font-weight: 600;

    &:hover {
      background: $color-primary-dark;
      border-color: $color-primary-dark;
    }
  }
}

.third-party {
  margin-top: $spacing-lg;

  .third-icons {
    display: flex;
    justify-content: center;
    gap: $spacing-md;
  }

  .third-icon {
    width: 40px;
    height: 40px;
    line-height: 40px;
    text-align: center;
    border-radius: $radius-round;
    color: $text-white;
    font-size: $font-size-md;
    font-weight: 600;
    cursor: pointer;
    transition: transform $transition-fast;

    &:hover {
      transform: scale(1.1);
    }

    &.wechat {
      background: #07c160;
    }
    &.qq {
      background: #12b7f5;
    }
    &.weibo {
      background: #e6162d;
    }
  }
}

.register-link {
  text-align: center;
  margin-top: $spacing-lg;
  font-size: $font-size-sm;
  color: $text-secondary;

  .el-link {
    font-size: $font-size-sm;
  }
}
</style>
