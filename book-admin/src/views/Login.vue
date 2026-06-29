<template>
  <div class="login-page">
    <!-- 全屏渐变背景 -->
    <div class="bg-gradient"></div>

    <!-- 浮动书籍 Emoji -->
    <div class="floating-icons">
      <span class="float-icon i1">📖</span>
      <span class="float-icon i2">📕</span>
      <span class="float-icon i3">📗</span>
      <span class="float-icon i4">📘</span>
      <span class="float-icon i5">📙</span>
      <span class="float-icon i6">📚</span>
      <span class="float-icon i7">💡</span>
      <span class="float-icon i8">📝</span>
    </div>

    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="brand-logo">
        <span class="logo-icon">📚</span>
        <span class="logo-text">BookLend</span>
      </div>

      <h1 class="brand-title">图书借阅管理系统</h1>
      <p class="brand-desc">智能化校园图书借阅 · 高效管理 · 便捷服务</p>

      <div class="divider"></div>

      <h2 class="login-title">管理员登录</h2>

      <el-form
        ref="formRef"
        :model="loginForm"
        :rules="rules"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="用户名"
            :prefix-icon="UserFilled"
            size="large"
            class="custom-input"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            class="custom-input"
          />
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            size="large"
            class="login-btn"
            @click="handleLogin"
          >
            {{ loading ? '验证中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>

      <div class="login-tips">测试账号：admin / admin123</div>
      <div class="copyright">© 2026 BookLend</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { UserFilled, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { userApi } from '../api/index'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const loginForm = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await userApi.login({ username: loginForm.username, password: loginForm.password })
    if (res.code === 200 && res.data) {
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('adminId', res.data.adminId)
      localStorage.setItem('username', res.data.username)
      ElMessage.success('登录成功')
      await router.replace('/')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch {
    ElMessage.error('用户名或密码错误')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  position: relative;
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 30%, #0f3460 60%, #533483 100%);
}

/* 背景光晕 */
.bg-gradient {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 30% 20%, rgba(120,119,198,0.3) 0%, transparent 50%),
    radial-gradient(circle at 70% 50%, rgba(99,102,241,0.2) 0%, transparent 50%),
    radial-gradient(circle at 40% 80%, rgba(139,92,246,0.25) 0%, transparent 50%);
  animation: bgPulse 10s ease-in-out infinite;
}

@keyframes bgPulse {
  0%, 100% { opacity: 0.7; }
  50% { opacity: 1; }
}

/* 浮动图标 */
.floating-icons { position: absolute; inset: 0; pointer-events: none; z-index: 1; }

.float-icon {
  position: absolute;
  opacity: 0.12;
  animation: float 7s ease-in-out infinite;
}

.i1 { top: 8%;  left: 8%;  font-size: 52px; animation-delay: 0s; }
.i2 { top: 15%; right: 12%; font-size: 40px; animation-delay: 0.8s; }
.i3 { top: 35%; left: 5%;  font-size: 36px; animation-delay: 1.6s; }
.i4 { top: 55%; right: 8%;  font-size: 48px; animation-delay: 2.4s; }
.i5 { top: 75%; left: 15%; font-size: 42px; animation-delay: 3.2s; }
.i6 { top: 85%; right: 20%; font-size: 34px; animation-delay: 4s; }
.i7 { top: 20%; left: 85%; font-size: 32px; animation-delay: 5s; }
.i8 { top: 65%; left: 80%; font-size: 38px; animation-delay: 5.8s; }

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg) scale(1); }
  25% { transform: translateY(-25px) rotate(8deg) scale(1.1); }
  50% { transform: translateY(-10px) rotate(-5deg) scale(0.95); }
  75% { transform: translateY(-30px) rotate(3deg) scale(1.05); }
}

/* 登录卡片 */
.login-card {
  position: relative;
  z-index: 2;
  width: 440px;
  padding: 48px 44px;
  background: rgba(255,255,255,0.04);
  backdrop-filter: blur(24px);
  border-radius: 24px;
  border: 1px solid rgba(255,255,255,0.1);
  box-shadow: 0 25px 60px rgba(0,0,0,0.3);
  text-align: center;
}

.brand-logo {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  background: rgba(255,255,255,0.08);
  padding: 8px 20px;
  border-radius: 50px;
  border: 1px solid rgba(255,255,255,0.12);
  margin-bottom: 20px;
}

.logo-icon { font-size: 24px; }

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
}

.brand-title {
  color: #fff;
  font-size: 26px;
  font-weight: 700;
  margin: 0 0 8px 0;
  letter-spacing: 2px;
}

.brand-desc {
  color: rgba(255,255,255,0.45);
  font-size: 14px;
  margin: 0;
}

.divider {
  width: 60px;
  height: 2px;
  background: linear-gradient(90deg, rgba(99,102,241,0), rgba(99,102,241,0.6), rgba(99,102,241,0));
  margin: 24px auto;
}

.login-title {
  color: rgba(255,255,255,0.8);
  font-size: 18px;
  font-weight: 500;
  margin: 0 0 24px 0;
  letter-spacing: 1px;
}

/* 表单 */
.login-form {
  text-align: left;
}

.login-form :deep(.el-form-item) {
  margin-bottom: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  background: rgba(255,255,255,0.06) !important;
  border: 1px solid rgba(255,255,255,0.12) !important;
  border-radius: 12px !important;
  box-shadow: none !important;
  transition: all 0.3s;
  padding: 6px 14px;
}

.custom-input :deep(.el-input__wrapper:hover) {
  border-color: rgba(99,102,241,0.5) !important;
  background: rgba(255,255,255,0.1) !important;
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #6366f1 !important;
  box-shadow: 0 0 0 3px rgba(99,102,241,0.15) !important;
}

.custom-input :deep(.el-input__inner) {
  color: #fff !important;
}

.custom-input :deep(.el-input__inner::placeholder) {
  color: rgba(255,255,255,0.3) !important;
}

.custom-input :deep(.el-input__prefix) {
  color: rgba(255,255,255,0.4) !important;
}

.custom-input :deep(.el-input__suffix .el-icon) {
  color: rgba(255,255,255,0.4) !important;
}

.login-btn {
  width: 100%;
  height: 48px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 3px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6) !important;
  border: none !important;
  transition: all 0.3s;
  margin-top: 4px;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 30px rgba(99,102,241,0.4);
}

.login-tips {
  margin-top: 20px;
  color: rgba(255,255,255,0.25);
  font-size: 13px;
}

.copyright {
  margin-top: 8px;
  color: rgba(255,255,255,0.15);
  font-size: 12px;
}
</style>
