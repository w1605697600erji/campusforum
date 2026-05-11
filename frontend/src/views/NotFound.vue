<template>
  <div class="not-found-container">
    <TheNavbar activeLink="" />
    <div class="content">
      <div class="error-card">
        <div class="error-code">404</div>
        <div class="error-icon">🔍</div>
        <h2 class="error-title">页面未找到</h2>
        <p class="error-desc">你访问的页面不存在或已被移除</p>
        <div class="error-actions">
          <button class="btn-primary" @click="router.push('/')">返回首页</button>
          <button class="btn-secondary" @click="router.back()">返回上页</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import TheNavbar from '@/components/TheNavbar.vue'

const router = useRouter()
</script>

<style scoped>
.not-found-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.content {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 56px);
  padding: var(--space-lg);
}

.error-card {
  text-align: center;
  max-width: 400px;
  animation: scaleIn var(--transition-slow) both;
}

.error-code {
  font-family: 'Inter', sans-serif;
  font-feature-settings: "calt", "kern", "liga", "ss03";
  font-size: 120px;
  font-weight: var(--font-extrabold);
  color: var(--color-border);
  letter-spacing: -8px;
  line-height: 1;
  margin-bottom: var(--space-md);
  animation: fadeIn var(--transition-slow) both 200ms;
}

.error-icon {
  font-size: 48px;
  margin-bottom: var(--space-xl);
  animation: fadeIn var(--transition-slow) both 400ms;
}

.error-title {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-sm);
  animation: fadeIn var(--transition-slow) both 600ms;
}

.error-desc {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  margin: 0 0 var(--space-xl);
  animation: fadeIn var(--transition-slow) both 800ms;
}

.error-actions {
  display: flex;
  gap: var(--space-md);
  justify-content: center;
  animation: fadeIn var(--transition-slow) both 1000ms;
}

.btn-primary {
  padding: 10px 24px;
}

.btn-secondary {
  padding: 10px 24px;
}
</style>
