<template>
  <div class="register-container">
    <!-- 背景装饰 -->
    <div class="bg-grid"></div>
    <div class="bg-glow bg-glow-1"></div>
    <div class="bg-glow bg-glow-2"></div>

    <!-- 居中表单卡片 -->
    <div class="form-card">
      <!-- 品牌头部 -->
      <div class="form-header">
        <div class="form-logo">
          <svg width="32" height="32" viewBox="0 0 24 24" fill="none">
            <rect width="24" height="24" rx="7" fill="url(#reg-logo-grad)"/>
            <path d="M7 8.5h10M7 12h10M7 15.5h6" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/>
            <defs>
              <linearGradient id="reg-logo-grad" x1="0" y1="0" x2="24" y2="24">
                <stop stop-color="#6366f1"/>
                <stop offset="1" stop-color="#f97316"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h2>升达论坛</h2>
        <p class="form-desc">加入我们</p>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" class="register-form">
        <el-form-item prop="userName">
          <label class="field-label">用户名</label>
          <el-input v-model="form.userName" placeholder="3-20个字符" size="large" clearable />
        </el-form-item>

        <el-form-item prop="userPassword">
          <label class="field-label">密码</label>
          <el-input v-model="form.userPassword" type="password" placeholder="至少6位" size="large" show-password />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <label class="field-label">确认密码</label>
          <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" size="large" show-password />
        </el-form-item>

        <el-form-item prop="userEmail">
          <label class="field-label">邮箱（选填）</label>
          <el-input v-model="form.userEmail" placeholder="your@email.com" size="large" clearable />
        </el-form-item>

        <el-form-item prop="userGender">
          <label class="field-label">性别（选填）</label>
          <el-select v-model="form.userGender" placeholder="选择性别" size="large" style="width: 100%">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>

        <button
          type="button"
          class="btn-register"
          :class="{ 'is-loading': loading }"
          :disabled="loading"
          @click="handleRegister"
        >
          <span v-if="!loading">注 册</span>
          <span v-else>注册中...</span>
        </button>
      </el-form>

      <div class="divider">
        <span>或</span>
      </div>

      <div class="footer">
        <span class="footer-text">已有账号？</span>
        <router-link to="/login" class="link-accent">立即登录</router-link>
      </div>
    </div>

    <!-- 底部品牌装饰 -->
    <div class="brand-bg">
      <span class="brand-char">升</span>
      <span class="brand-char">达</span>
      <span class="brand-char">论</span>
      <span class="brand-char">坛</span>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { register, checkUsername } from '@/api/auth'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  userName: '',
  userPassword: '',
  confirmPassword: '',
  userEmail: '',
  userGender: ''
})

const validatePass = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.userPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  userName: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  userPassword: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ],
  userEmail: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res = await checkUsername(form.userName)
        if (res.data) {
          ElMessage.warning('用户名已存在')
          return
        }
      } catch (error) {
        ElMessage.error('用户名检查失败，请重试')
        return
      }
      loading.value = true
      try {
        const { confirmPassword, ...registerData } = form
        await register(registerData)
        ElMessage.success('注册成功')
        router.push('/login')
      } catch (error) {
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  background: var(--color-canvas);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-lg);
  position: relative;
  overflow: hidden;
}

.bg-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(var(--color-border-light) 1px, transparent 1px),
    linear-gradient(90deg, var(--color-border-light) 1px, transparent 1px);
  background-size: 60px 60px;
  z-index: 0;
  opacity: 0.5;
}

.bg-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  pointer-events: none;
  z-index: 0;
}

.bg-glow-1 {
  width: 500px;
  height: 500px;
  background: var(--color-primary);
  opacity: 0.07;
  top: -200px;
  left: -150px;
}

.bg-glow-2 {
  width: 400px;
  height: 400px;
  background: var(--color-accent);
  opacity: 0.05;
  bottom: -150px;
  right: -100px;
}

.form-card {
  width: 100%;
  max-width: 420px;
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: 40px 36px;
  position: relative;
  z-index: 1;
  animation: fadeIn var(--transition-slow) both;
}

.form-header {
  text-align: center;
  margin-bottom: var(--space-xl);
}

.form-logo {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto var(--space-md);
}

.form-header h2 {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -1px;
  margin: 0 0 var(--space-sm);
}

.form-desc {
  font-size: var(--text-base);
  color: var(--color-text-muted);
  margin: 0;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

.field-label {
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-text-secondary);
  letter-spacing: 1.5px;
  text-transform: uppercase;
  display: block;
  margin-bottom: 6px;
}

:deep(.el-input__wrapper) {
  background: var(--color-surface-2) !important;
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border) !important;
  box-shadow: none !important;
  padding: 10px 16px;
  transition: border-color var(--transition-fast), box-shadow var(--transition-fast);
}

:deep(.el-input__wrapper:hover) {
  border-color: var(--color-border-strong) !important;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: var(--color-primary) !important;
  box-shadow: 0 0 0 3px var(--color-primary-light) !important;
}

:deep(.el-input__inner) {
  color: var(--color-text-primary) !important;
  font-size: var(--text-md);
}

:deep(.el-input__inner::placeholder) {
  color: var(--color-text-placeholder) !important;
}

:deep(.el-input__suffix) {
  color: var(--color-text-muted);
}

:deep(.el-select .el-input__wrapper) {
  background: var(--color-surface-2) !important;
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border) !important;
  box-shadow: none !important;
}

:deep(.el-select .el-input__wrapper:hover) {
  border-color: var(--color-border-strong) !important;
}

:deep(.el-select .el-input__wrapper.is-focus) {
  border-color: var(--color-primary) !important;
  box-shadow: 0 0 0 3px var(--color-primary-light) !important;
}

.btn-register {
  width: 100%;
  height: 46px;
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  letter-spacing: 0.5px;
  cursor: pointer;
  transition: all var(--transition-fast);
  margin-top: var(--space-sm);
}

.btn-register:hover:not(:disabled) {
  background: var(--color-primary-hover);
  box-shadow: var(--shadow-glow);
}

.btn-register:active:not(:disabled) {
  transform: scale(0.97);
}

.btn-register:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-register.is-loading {
  color: transparent;
}

.divider {
  text-align: center;
  margin: var(--space-lg) 0;
  position: relative;
}

.divider::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  height: 1px;
  background: var(--color-border);
}

.divider span {
  background: var(--color-surface-1);
  padding: 0 var(--space-md);
  color: var(--color-text-muted);
  font-size: var(--text-xs);
  letter-spacing: 1px;
  position: relative;
}

.footer {
  text-align: center;
  font-size: var(--text-base);
}

.footer-text {
  color: var(--color-text-muted);
}

.link-accent {
  color: var(--color-primary);
  text-decoration: none;
  margin-left: var(--space-xs);
  font-weight: var(--font-semibold);
  transition: color var(--transition-fast);
}

.link-accent:hover {
  color: var(--color-primary-hover);
}

.brand-bg {
  position: fixed;
  bottom: var(--space-lg);
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  z-index: 0;
  pointer-events: none;
}

.brand-char {
  font-size: 48px;
  font-weight: var(--font-light);
  line-height: 1;
  color: var(--color-surface-3);
  letter-spacing: -2px;
}

@media (max-width: 767px) {
  .form-card {
    padding: 32px 24px;
  }

  .form-header h2 {
    font-size: var(--text-2xl);
  }

  .brand-char {
    font-size: 36px;
  }
}
</style>
