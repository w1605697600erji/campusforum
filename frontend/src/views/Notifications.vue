<template>
  <div class="notification-container">
    <TheNavbar activeLink="notifications" />

    <div class="main-content">
      <div class="notification-header">
        <h2 class="page-title">消息通知</h2>
        <el-button 
          type="primary" 
          size="small"
          @click="handleMarkAllRead"
          :disabled="unreadCount === 0"
        >
          全部标记为已读
        </el-button>
      </div>

      <div class="notification-list" v-loading="loading">
        <div v-if="notifications.length === 0 && !loading" class="empty-state">
          <div class="empty-icon-wrap">
            <el-icon :size="48"><Bell /></el-icon>
          </div>
          <p class="empty-text">暂无通知</p>
        </div>

        <div 
          v-for="notif in notifications" 
          :key="notif.notificationId" 
          class="notification-item"
          :class="{ unread: !notif.isRead }"
          @click="handleNotificationClick(notif)"
        >
          <div class="notification-icon">
            {{ getNotificationIcon(notif.type) }}
          </div>
          <div class="notification-content">
            <div class="notification-title">{{ notif.title }}</div>
            <div class="notification-text">{{ notif.content }}</div>
            <div class="notification-time">{{ formatTime(notif.createTime) }}</div>
          </div>
          <div v-if="!notif.isRead" class="unread-dot"></div>
        </div>
      </div>

      <!-- 分页 -->
      <PaginationBar
        :current-page="currentPage"
        :total-pages="totalPages"
        @change="changePage"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getNotifications, getUnreadCount, markAsRead, markAllAsRead } from '@/api/notification'
import TheNavbar from '@/components/TheNavbar.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const router = useRouter()
const userStore = useUserStore()

const notifications = ref([])
const loading = ref(false)
const unreadCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)

const getNotificationIcon = (type) => {
  const iconMap = {
    'reply': '💬',
    'like': '❤️',
    'system': '📢'
  }
  return iconMap[type] || '🔔'
}

const formatTime = (time) => {
  if (!time) return ''
  const now = new Date()
  const notifTime = new Date(time)
  const diff = now - notifTime
  
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  
  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return notifTime.toLocaleDateString('zh-CN')
  }
}

const loadNotifications = async () => {
  loading.value = true
  try {
    const res = await getNotifications({
      userName: userStore.userInfo.userName,
      page: currentPage.value,
      pageSize: pageSize.value
    })

    if (res.code === 200) {
      notifications.value = res.data.notifications || []
      totalPages.value = Math.ceil((res.data.total || 0) / pageSize.value)
    }
  } catch (error) {
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

const changePage = (page) => {
  currentPage.value = page
  loadNotifications()
}

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount(userStore.userInfo.userName)
    if (res.code === 200) {
      unreadCount.value = res.data
    }
  } catch (error) {
  }
}

const handleNotificationClick = async (notif) => {
  if (!notif.isRead) {
    try {
      await markAsRead(notif.notificationId)
      notif.isRead = true
      unreadCount.value--
    } catch (error) {
      }
  }

  // 根据类型跳转到相关页面
  if (notif.relatedId) {
    router.push(`/forum/post/${notif.relatedId}`)
  }
}

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead(userStore.userInfo.userName)
    ElMessage.success('已全部标记为已读')
    notifications.value.forEach(n => n.isRead = true)
    unreadCount.value = 0
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadNotifications()
  loadUnreadCount()
})
</script>

<style scoped>
.notification-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  max-width: var(--content-narrow-width);
  margin: var(--space-xl) auto;
  padding: 0 var(--space-2xl);
  animation: fadeIn var(--transition-slow) both;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
}

.page-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.page-title::before {
  content: '';
  width: 4px;
  height: 28px;
  background: var(--color-primary);
  border-radius: 2px;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.notification-item {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-lg) var(--space-xl);
  display: flex;
  gap: var(--space-lg);
  cursor: pointer;
  transition: box-shadow var(--transition-base), transform var(--transition-base), border-color var(--transition-fast);
  position: relative;
  animation: slideUp var(--transition-slow) both;
}

.notification-item:nth-child(2) { animation-delay: 40ms; }
.notification-item:nth-child(3) { animation-delay: 80ms; }
.notification-item:nth-child(4) { animation-delay: 120ms; }
.notification-item:nth-child(5) { animation-delay: 160ms; }

.notification-item:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
  border-color: var(--color-primary);
}

.notification-item.unread {
  border-left: 3px solid var(--color-primary);
  background: var(--color-primary-light);
}

.notification-icon {
  font-size: 24px;
  flex-shrink: 0;
}

.notification-content {
  flex: 1;
}

.notification-title {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.notification-text {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  margin-bottom: 6px;
}

.notification-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-primary);
  flex-shrink: 0;
  align-self: center;
}

@media (max-width: 767px) {
  .main-content {
    padding: 0 var(--space-md);
    margin: var(--space-lg) auto;
  }

  .notification-item {
    flex-direction: column;
    gap: var(--space-sm);
  }
}
</style>
