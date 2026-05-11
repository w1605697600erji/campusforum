<template>
  <div class="login-container">
    <!-- 左侧品牌面板 -->
    <div class="left-panel">
      <div class="left-header">
        <div class="brand-icon">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
            <rect width="24" height="24" rx="7" fill="rgba(255,255,255,0.15)"/>
            <path d="M7 8.5h10M7 12h10M7 15.5h6" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/>
          </svg>
        </div>
        <span class="brand-name">升达论坛</span>
      </div>

      <div class="characters-wrap">
        <AnimatedCharacters
          :isTyping="isTyping"
          :passwordLength="form.userPassword.length"
          :showPassword="showPassword"
        />
      </div>

      <div class="left-footer">
        <a href="#">隐私政策</a>
        <a href="#">服务条款</a>
        <a href="#">联系我们</a>
      </div>

      <!-- 装饰 -->
      <div class="left-grid"></div>
      <div class="left-glow left-glow-1"></div>
      <div class="left-glow left-glow-2"></div>
    </div>

    <!-- 右侧表单面板 -->
    <div class="right-panel">
      <button
        class="theme-toggle"
        @click="themeStore.toggle()"
        :title="themeStore.theme === 'dark' ? '切换浅色' : '切换深色'"
      >
        <svg v-if="themeStore.theme === 'dark'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <circle cx="12" cy="12" r="5"/><line x1="12" y1="1" x2="12" y2="3"/><line x1="12" y1="21" x2="12" y2="23"/><line x1="4.22" y1="4.22" x2="5.64" y2="5.64"/><line x1="18.36" y1="18.36" x2="19.78" y2="19.78"/><line x1="1" y1="12" x2="3" y2="12"/><line x1="21" y1="12" x2="23" y2="12"/><line x1="4.22" y1="19.78" x2="5.64" y2="18.36"/><line x1="18.36" y1="5.64" x2="19.78" y2="4.22"/>
        </svg>
        <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
        </svg>
      </button>

      <!-- Mobile logo -->
      <div class="mobile-logo">
        <div class="brand-icon-mobile">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
            <rect width="24" height="24" rx="7" fill="url(#mob-logo-grad)"/>
            <path d="M7 8.5h10M7 12h10M7 15.5h6" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/>
            <defs>
              <linearGradient id="mob-logo-grad" x1="0" y1="0" x2="24" y2="24">
                <stop stop-color="#2563eb"/>
                <stop offset="1" stop-color="#6366f1"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <span>升达论坛</span>
      </div>

      <div class="form-wrap">
        <div class="form-header">
          <h1>欢迎回来</h1>
          <p>请输入你的账号信息</p>
        </div>

        <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="userName">
            <label class="field-label">用户名</label>
            <el-input
              v-model="form.userName"
              placeholder="输入用户名"
              size="large"
              clearable
              @focus="isTyping = true"
              @blur="isTyping = false"
            />
          </el-form-item>

          <el-form-item prop="userPassword">
            <label class="field-label">密码</label>
            <div class="password-wrap">
              <el-input
                v-model="form.userPassword"
                :type="showPassword ? 'text' : 'password'"
                placeholder="输入密码"
                size="large"
                @keyup.enter="handleLogin"
                @focus="isTyping = true"
                @blur="isTyping = false"
              />
              <button
                type="button"
                class="btn-toggle-pw"
                @click="showPassword = !showPassword"
              >
                <svg v-if="!showPassword" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/>
                </svg>
                <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                  <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/>
                </svg>
              </button>
            </div>
          </el-form-item>

          <div class="form-options">
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>

          <!-- 滑动登录按钮 -->
          <SlideButton :on-success="handleLogin" ref="slideButtonRef" />
        </el-form>

        <div class="signup-link">
          <span>还没有账号？</span>
          <router-link to="/register">立即注册</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import { useThemeStore } from '@/stores/theme'
import AnimatedCharacters from '@/components/AnimatedCharacters.vue'
import SlideButton from '@/components/SlideButton.vue'

const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()
const formRef = ref(null)
const slideButtonRef = ref(null)
const showPassword = ref(false)
const isTyping = ref(false)

const form = reactive({ userName: '', userPassword: '' })
const rules = {
  userName: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  userPassword: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const handleLogin = async () => {
  if (!formRef.value) return

  // 表单验证
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    // 验证失败时重置滑块,让用户重新拖拽
    slideButtonRef.value?.reset()
    return
  }

  // 执行登录
  try {
    const res = await login(form)
    userStore.setUserInfo(res.data)
    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    // 登录失败,抛出错误让 SlideButton 显示 error 状态
    throw error
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 1fr 1fr;
}

/* ========= 左侧面板 ========= */
.left-panel {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  background: linear-gradient(135deg, var(--color-primary) 0%, #4f46e5 50%, #6366f1 100%);
  padding: 48px;
  overflow: hidden;
  color: #fff;
}

[data-theme="dark"] .left-panel {
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 50%, #3730a3 100%);
}

.left-header {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  z-index: 2;
}

.brand-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
}

.brand-name {
  font-size: 18px;
  font-weight: 600;
}

.characters-wrap {
  flex: 1;
  display: flex;
  align-items: flex-end;
  justify-content: center;
  position: relative;
  z-index: 2;
}

.left-footer {
  display: flex;
  gap: 32px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  position: relative;
  z-index: 2;
}

.left-footer a {
  color: rgba(255, 255, 255, 0.5);
  text-decoration: none;
  transition: color 0.15s;
}

.left-footer a:hover {
  color: #fff;
}

/* 装饰 */
.left-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.04) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
  background-size: 40px 40px;
  z-index: 0;
}

.left-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
  z-index: 1;
}

.left-glow-1 {
  width: 300px;
  height: 300px;
  background: rgba(255, 255, 255, 0.08);
  top: -100px;
  right: -80px;
}

.left-glow-2 {
  width: 400px;
  height: 400px;
  background: rgba(255, 255, 255, 0.05);
  bottom: -150px;
  left: -100px;
}

/* ========= 右侧面板 ========= */
.right-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px;
  position: relative;
  background: var(--color-canvas);
}

[data-theme="dark"] .right-panel {
  background: #0c0c14;
}

.theme-toggle {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: 1px solid var(--color-border);
  background: var(--color-surface-1);
  color: var(--color-text-muted);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.12s;
  z-index: 2;
}

.theme-toggle:hover {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

[data-theme="dark"] .theme-toggle {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.4);
}

[data-theme="dark"] .theme-toggle:hover {
  border-color: rgba(96, 165, 250, 0.4);
  color: #60a5fa;
}

.mobile-logo {
  display: none;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 40px;
}

.brand-icon-mobile {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.form-wrap {
  width: 100%;
  max-width: 400px;
}

.form-header {
  margin-bottom: 36px;
}

.form-header h1 {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 8px;
}

.form-header p {
  font-size: 15px;
  color: var(--color-text-muted);
  margin: 0;
}

[data-theme="dark"] .form-header h1 { color: #f0f4fa; }
[data-theme="dark"] .form-header p { color: rgba(255, 255, 255, 0.4); }

/* 表单 */
:deep(.el-form-item) { margin-bottom: 20px; }

.field-label {
  display: block;
  font-size: 12px;
  font-weight: 700;
  color: var(--color-text-secondary);
  letter-spacing: 1.5px;
  text-transform: uppercase;
  margin-bottom: 6px;
}

:deep(.el-input__wrapper) {
  background: var(--color-surface-2) !important;
  border-radius: 10px;
  border: 1px solid var(--color-border) !important;
  box-shadow: none !important;
  padding: 12px 16px;
  transition: border-color 0.12s, box-shadow 0.12s;
}

:deep(.el-input__wrapper:hover) { border-color: var(--color-border-strong) !important; }

:deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-primary) !important;
  box-shadow: 0 0 0 3px var(--color-primary-light) !important;
}

:deep(.el-input__inner) { color: var(--color-text-primary) !important; font-size: 15px; }
:deep(.el-input__inner::placeholder) { color: var(--color-text-placeholder) !important; }

[data-theme="dark"] .field-label { color: rgba(255, 255, 255, 0.45); }
[data-theme="dark"] :deep(.el-input__wrapper) { background: rgba(255, 255, 255, 0.04) !important; border-color: rgba(255, 255, 255, 0.08) !important; }
[data-theme="dark"] :deep(.el-input__wrapper:hover) { border-color: rgba(255, 255, 255, 0.15) !important; }
[data-theme="dark"] :deep(.el-input__wrapper.is-focus) { border-color: rgba(96, 165, 250, 0.5) !important; box-shadow: 0 0 0 3px rgba(96, 165, 250, 0.1) !important; }
[data-theme="dark"] :deep(.el-input__inner) { color: #e2e8f0 !important; }
[data-theme="dark"] :deep(.el-input__inner::placeholder) { color: rgba(255, 255, 255, 0.2) !important; }

/* 密码框 */
.password-wrap {
  position: relative;
  width: 100%;
}

.password-wrap :deep(.el-input__wrapper) {
  padding-right: 44px;
}

.btn-toggle-pw {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: var(--color-text-muted);
  cursor: pointer;
  padding: 4px;
  display: flex;
  transition: color 0.12s;
  z-index: 2;
}

.btn-toggle-pw:hover {
  color: var(--color-text-secondary);
}

[data-theme="dark"] .btn-toggle-pw { color: rgba(255, 255, 255, 0.25); }
[data-theme="dark"] .btn-toggle-pw:hover { color: rgba(255, 255, 255, 0.5); }

/* 表单选项 */
.form-options {
  text-align: right;
  margin: 16px 0 24px;
  font-size: 13px;
}

.forgot-link {
  color: var(--color-primary);
  text-decoration: none;
  font-size: 13px;
  font-weight: 600;
  transition: color 0.12s;
}

.forgot-link:hover { color: var(--color-primary-hover); }

[data-theme="dark"] .forgot-link { color: #60a5fa; }
[data-theme="dark"] .forgot-link:hover { color: #93c5fd; }

/* 注册链接 */
.signup-link {
  text-align: center;
  margin-top: 32px;
  font-size: 15px;
  color: var(--color-text-muted);
}

.signup-link a {
  color: var(--color-primary);
  text-decoration: none;
  font-weight: 600;
  margin-left: 4px;
  transition: color 0.12s;
}

.signup-link a:hover { color: var(--color-primary-hover); }

[data-theme="dark"] .signup-link { color: rgba(255, 255, 255, 0.35); }
[data-theme="dark"] .signup-link a { color: #60a5fa; }
[data-theme="dark"] .signup-link a:hover { color: #93c5fd; }

/* ========= 响应式 ========= */
@media (max-width: 1023px) {
  .login-container {
    grid-template-columns: 1fr;
  }

  .left-panel {
    display: none;
  }

  .right-panel {
    padding: 32px 24px;
  }

  .mobile-logo {
    display: flex;
  }

  .form-header {
    margin-bottom: 28px;
  }

  .form-header h1 {
    font-size: 24px;
  }
}
</style>
