<script setup lang="ts">
// 注册页 - 注册表单（用户名/邮箱/密码/确认密码）
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { User, Lock, Message } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()

// 注册表单
const registerForm = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  agree: false,
})
// 表单引用
const formRef = ref<FormInstance>()
// 加载状态
const loading = ref(false)

// 确认密码校验
const validateConfirmPassword = (
  _rule: any,
  value: string,
  callback: (error?: Error) => void
): void => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 表单验证规则
const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为 2-20 个字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6-20 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
  agree: [
    {
      validator: (_rule: any, value: boolean, callback: (error?: Error) => void) => {
        if (!value) {
          callback(new Error('请阅读并同意用户协议'))
        } else {
          callback()
        }
      },
      trigger: 'change',
    },
  ],
}

// 注册
async function handleRegister(): Promise<void> {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      await register({
        username: registerForm.username,
        email: registerForm.email,
        password: registerForm.password,
      })
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    } catch (e) {
      console.error('注册失败:', e)
      ElMessage.error('注册失败，请稍后重试')
    } finally {
      loading.value = false
    }
  })
}

// 跳转登录
function goLogin(): void {
  router.push('/login')
}
</script>

<template>
  <div class="register-page">
    <div class="register-container">
      <div class="register-card">
        <!-- Logo -->
        <div class="logo">
          <span class="logo-icon">🎧</span>
          <h1 class="logo-text">注册账号</h1>
          <p class="logo-desc">加入 ASMR 社区，开启沉浸式体验</p>
        </div>

        <!-- 注册表单 -->
        <el-form
          ref="formRef"
          :model="registerForm"
          :rules="rules"
          size="large"
          class="register-form"
        >
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱"
              :prefix-icon="Message"
              clearable
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请确认密码"
              :prefix-icon="Lock"
              show-password
              @keyup.enter="handleRegister"
            />
          </el-form-item>
          <el-form-item prop="agree">
            <el-checkbox v-model="registerForm.agree">
              我已阅读并同意
              <el-link type="primary" :underline="false">《用户协议》</el-link>
              和
              <el-link type="primary" :underline="false">《隐私政策》</el-link>
            </el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              class="register-btn"
              :loading="loading"
              @click="handleRegister"
            >
              注册
            </el-button>
          </el-form-item>
        </el-form>

        <!-- 登录链接 -->
        <div class="login-link">
          已有账号？
          <el-link type="primary" :underline="false" @click="goLogin">
            立即登录
          </el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.register-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, $color-secondary 0%, $color-primary 100%);
}

.register-container {
  width: 100%;
  max-width: 420px;
  padding: $spacing-lg;
}

.register-card {
  background: $bg-card;
  border-radius: $radius-xl;
  padding: $spacing-xl;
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

.register-form {
  .register-btn {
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

.login-link {
  text-align: center;
  margin-top: $spacing-lg;
  font-size: $font-size-sm;
  color: $text-secondary;

  .el-link {
    font-size: $font-size-sm;
  }
}
</style>
