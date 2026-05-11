<template>
  <header class="navbar" :class="{ scrolled: isScrolled }">
    <div class="navbar-inner">
      <!-- Logo -->
      <div class="logo-section" @click="router.push('/')">
        <div class="logo-mark">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <rect width="24" height="24" rx="7" fill="url(#logo-grad)"/>
            <path d="M7 8.5h10M7 12h10M7 15.5h6" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/>
            <defs>
              <linearGradient id="logo-grad" x1="0" y1="0" x2="24" y2="24">
                <stop stop-color="#6366f1"/>
                <stop offset="1" stop-color="#f97316"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <span class="logo-text">升达<span class="logo-accent">论坛</span></span>
      </div>

      <!-- 导航链接 -->
      <nav class="nav-links">
        <router-link to="/" class="nav-link" :class="{ active: activeLink === 'home' }">
          <el-icon class="nav-icon"><HomeFilled /></el-icon>
          <span class="nav-label">广场</span>
        </router-link>
        <router-link to="/events" class="nav-link" :class="{ active: activeLink === 'events' }">
          <el-icon class="nav-icon"><Calendar /></el-icon>
          <span class="nav-label">活动</span>
        </router-link>
        <router-link to="/marketplace" class="nav-link" :class="{ active: activeLink === 'marketplace' }">
          <el-icon class="nav-icon"><ShoppingBag /></el-icon>
          <span class="nav-label">二手</span>
        </router-link>
        <router-link to="/lost-found" class="nav-link" :class="{ active: activeLink === 'lostFound' }">
          <el-icon class="nav-icon"><Search /></el-icon>
          <span class="nav-label">失物招领</span>
        </router-link>
        <router-link to="/news" class="nav-link" :class="{ active: activeLink === 'news' }">
          <el-icon class="nav-icon"><Document /></el-icon>
          <span class="nav-label">资讯</span>
        </router-link>
        <router-link to="/treehole" class="nav-link nav-link-treehole" :class="{ active: activeLink === 'treehole' }">
          <el-icon class="nav-icon"><ChatRound /></el-icon>
          <span class="nav-label">树洞</span>
        </router-link>
      </nav>

      <!-- 右侧操作区 -->
      <div class="right-section">
        <!-- 主题切换 -->
        <div class="icon-btn theme-toggle" @click="themeStore.toggle()" role="button" :aria-label="themeStore.theme === 'dark' ? '切换浅色模式' : '切换深色模式'">
          <transition name="theme-icon" mode="out-in">
            <el-icon v-if="themeStore.theme === 'dark'" :size="17" key="moon"><Moon /></el-icon>
            <el-icon v-else :size="17" key="sun"><Sunny /></el-icon>
          </transition>
        </div>
        <!-- 通知 -->
        <div class="icon-btn" @click="router.push('/notifications')" :class="{ active: activeLink === 'notifications' }" role="button" aria-label="通知">
          <el-icon :size="18"><Bell /></el-icon>
        </div>
        <!-- 消息 -->
        <div class="icon-btn" @click="router.push('/messages')" :class="{ active: activeLink === 'messages' }" role="button" aria-label="消息">
          <el-icon :size="18"><ChatDotRound /></el-icon>
          <span v-if="unreadMessageCount > 0" class="unread-dot"></span>
        </div>
        <!-- 管理 -->
        <div v-if="isAdmin" class="icon-btn" @click="router.push('/admin')" :class="{ active: activeLink === 'admin' }">
          <el-icon :size="18"><Setting /></el-icon>
        </div>
        <!-- 用户头像 -->
        <div class="user-avatar-btn" @click="router.push('/profile')">
          <div class="user-avatar-circle" :class="'role-ring-' + userStore.userInfo.role">
            {{ userStore.userInfo.userName?.[0]?.toUpperCase() || 'U' }}
          </div>
        </div>
        <!-- 退出 -->
        <button v-if="showLogout" class="btn-logout" @click="handleLogout">退出</button>
        <!-- 移动端菜单按钮 -->
        <button class="mobile-menu-btn" @click="toggleMobileMenu" :class="{ active: isMobileMenuOpen }">
          <span class="hamburger-line"></span>
          <span class="hamburger-line"></span>
          <span class="hamburger-line"></span>
        </button>
      </div>
    </div>

    <!-- 移动端菜单 -->
    <transition name="mobile-menu">
      <div class="mobile-menu" v-if="isMobileMenuOpen">
        <router-link to="/" class="mobile-menu-item" :class="{ active: activeLink === 'home' }" @click="closeMobileMenu">
          <el-icon><HomeFilled /></el-icon>论坛广场
        </router-link>
        <span class="mobile-menu-item" :class="{ active: activeLink === 'notifications' }" @click="router.push('/notifications'); closeMobileMenu()">
          <el-icon><Bell /></el-icon>通知
        </span>
        <router-link to="/messages" class="mobile-menu-item" :class="{ active: activeLink === 'messages' }" @click="closeMobileMenu">
          <el-icon><ChatDotRound /></el-icon>消息
          <span v-if="unreadMessageCount > 0" class="unread-badge">{{ unreadMessageCount }}</span>
        </router-link>
        <router-link to="/events" class="mobile-menu-item" :class="{ active: activeLink === 'events' }" @click="closeMobileMenu">
          <el-icon><Calendar /></el-icon>活动
        </router-link>
        <router-link to="/lost-found" class="mobile-menu-item" :class="{ active: activeLink === 'lostFound' }" @click="closeMobileMenu">
          <el-icon><Search /></el-icon>失物招领
        </router-link>
        <router-link to="/marketplace" class="mobile-menu-item" :class="{ active: activeLink === 'marketplace' }" @click="closeMobileMenu">
          <el-icon><ShoppingBag /></el-icon>二手
        </router-link>
        <router-link to="/news" class="mobile-menu-item" :class="{ active: activeLink === 'news' }" @click="closeMobileMenu">
          <el-icon><Document /></el-icon>资讯
        </router-link>
        <router-link to="/treehole" class="mobile-menu-item" :class="{ active: activeLink === 'treehole' }" @click="closeMobileMenu">
          <el-icon><ChatRound /></el-icon>树洞
        </router-link>
        <router-link v-if="isAdmin" to="/admin" class="mobile-menu-item" :class="{ active: activeLink === 'admin' }" @click="closeMobileMenu">
          <el-icon><Setting /></el-icon>管理后台
        </router-link>
      </div>
    </transition>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { logout } from '@/api/auth'
import { useThemeStore } from '@/stores/theme'
import {
  HomeFilled, Bell, ChatDotRound, Calendar, Search,
  ShoppingBag, Document, ChatRound, Setting, Moon, Sunny
} from '@element-plus/icons-vue'

const isMobileMenuOpen = ref(false)
const isScrolled = ref(false)

const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

const closeMobileMenu = () => {
  isMobileMenuOpen.value = false
}

const handleScroll = () => {
  isScrolled.value = window.scrollY > 8
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})

const props = defineProps({
  activeLink: { type: String, default: 'home' },
  showLogout: { type: Boolean, default: false },
  unreadMessageCount: { type: Number, default: 0 }
})

const router = useRouter()
const userStore = useUserStore()
const themeStore = useThemeStore()
const isAdmin = computed(() => ['admin', 'boss'].includes(userStore.userInfo.role))

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await logout()
    } catch (error) {
    } finally {
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    }
  })
}
</script>

<style scoped>
.navbar {
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(20px) saturate(1.5);
  -webkit-backdrop-filter: blur(20px) saturate(1.5);
  position: sticky;
  top: 0;
  z-index: var(--z-sticky);
  border-bottom: 1px solid transparent;
  transition: all var(--transition-base);
}

[data-theme="dark"] .navbar {
  background: rgba(9, 9, 11, 0.8);
}

.navbar.scrolled {
  background: rgba(255, 255, 255, 0.95);
  border-bottom-color: var(--color-border);
}

[data-theme="dark"] .navbar.scrolled {
  background: rgba(9, 9, 11, 0.95);
}

.navbar-inner {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 0 var(--space-lg);
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-lg);
}

/* Logo */
.logo-section {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
  transition: opacity var(--transition-fast);
}

.logo-section:hover {
  opacity: 0.85;
}

.logo-mark {
  display: flex;
  align-items: center;
}

.logo-text {
  font-size: var(--text-lg);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
}

.logo-accent {
  color: var(--color-primary);
}

/* 导航链接 */
.nav-links {
  display: flex;
  align-items: center;
  gap: 2px;
}

.nav-link {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--color-text-muted);
  padding: 7px 12px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
  text-decoration: none;
  white-space: nowrap;
}

.nav-link:hover {
  color: var(--color-text-primary);
  background: var(--color-surface-2);
}

.nav-link.active {
  color: var(--color-text-primary);
  background: var(--color-surface-3);
}

.nav-icon {
  font-size: 16px;
}

.nav-link-treehole {
  color: var(--color-purple);
}

.nav-link-treehole:hover {
  color: var(--color-purple);
  background: var(--tag-purple-bg);
}

.nav-link-treehole.active {
  color: var(--color-purple);
  background: var(--tag-purple-bg);
  font-weight: var(--font-semibold);
}

/* 右侧操作区 */
.right-section {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
}

.icon-btn {
  width: 34px;
  height: 34px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  color: var(--color-text-muted);
  cursor: pointer;
  transition: all var(--transition-fast);
  position: relative;
}

/* 扩大点击区到 44px */
.icon-btn::after {
  content: '';
  position: absolute;
  inset: -5px;
  border-radius: var(--radius-sm);
}

.icon-btn:hover {
  color: var(--color-text-primary);
  background: var(--color-surface-2);
}

/* 主题切换按钮 */
.theme-toggle {
  color: var(--color-text-secondary);
}

.theme-toggle:hover {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

/* 主题图标切换动画 */
.theme-icon-enter-active,
.theme-icon-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.theme-icon-enter-from {
  opacity: 0;
  transform: rotate(-90deg) scale(0.6);
}

.theme-icon-leave-to {
  opacity: 0;
  transform: rotate(90deg) scale(0.6);
}

.icon-btn.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.unread-dot {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 7px;
  height: 7px;
  background: var(--color-danger);
  border-radius: 50%;
  border: 2px solid var(--color-canvas);
}

.user-avatar-btn {
  cursor: pointer;
  padding: 7px;
  border-radius: 50%;
  transition: opacity var(--transition-fast);
  margin-left: 4px;
}

.user-avatar-btn:hover {
  opacity: 0.85;
}

.user-avatar-circle {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: var(--color-surface-3);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  border: 2px solid transparent;
  transition: border-color var(--transition-fast);
}

.role-ring-admin {
  border-color: var(--color-primary);
}

.role-ring-boss {
  border-color: var(--color-amber);
}

.role-ring-user {
  border-color: var(--color-border-strong);
}

.btn-logout {
  background: transparent;
  color: var(--color-text-muted);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  padding: 5px 12px;
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
  margin-left: 4px;
}

.btn-logout:hover {
  color: var(--color-danger);
  border-color: var(--color-danger);
  background: var(--color-danger-light);
}

/* 汉堡按钮 */
.mobile-menu-btn {
  display: none;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 4px;
  width: 44px;
  height: 44px;
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 4px;
  border-radius: var(--radius-sm);
  transition: background var(--transition-fast);
}

.mobile-menu-btn:hover {
  background: var(--color-surface-2);
}

.hamburger-line {
  display: block;
  width: 18px;
  height: 2px;
  background: var(--color-text-primary);
  border-radius: 1px;
  transition: all var(--transition-base);
}

.mobile-menu-btn.active .hamburger-line:nth-child(1) {
  transform: rotate(45deg) translate(4px, 4px);
}

.mobile-menu-btn.active .hamburger-line:nth-child(2) {
  opacity: 0;
}

.mobile-menu-btn.active .hamburger-line:nth-child(3) {
  transform: rotate(-45deg) translate(4px, -4px);
}

/* 移动端菜单 */
.mobile-menu {
  background: var(--color-surface-1);
  border-bottom: 1px solid var(--color-border);
  padding: var(--space-sm);
}

.mobile-menu-enter-active {
  animation: menuSlideDown 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.mobile-menu-leave-active {
  animation: menuSlideDown 0.2s cubic-bezier(0.4, 0, 0.2, 1) reverse;
}

@keyframes menuSlideDown {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.mobile-menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px var(--space-md);
  font-size: var(--text-base);
  font-weight: var(--font-medium);
  color: var(--color-text-secondary);
  text-decoration: none;
  border-radius: var(--radius-sm);
  transition: all var(--transition-fast);
  cursor: pointer;
}

.mobile-menu-item:hover {
  background: var(--color-surface-2);
  color: var(--color-text-primary);
}

.mobile-menu-item.active {
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.unread-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  background: var(--color-danger);
  border-radius: var(--radius-full);
  padding: 0 5px;
  margin-left: auto;
}

@media (max-width: 767px) {
  .navbar-inner {
    padding: 0 var(--space-md);
  }

  .nav-links {
    display: none;
  }

  .mobile-menu-btn {
    display: flex;
  }

  .btn-logout {
    display: none;
  }
}
</style>
