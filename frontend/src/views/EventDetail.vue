<template>
  <div class="event-detail-container">
    <!-- 导航栏 -->
    <TheNavbar activeLink="events" />

    <!-- 主内容 -->
    <div class="main-content" v-loading="loading">
      <div v-if="event" class="detail-grid">
        <!-- 左侧：活动详情 -->
        <div class="detail-main">
          <!-- 封面图 -->
          <div class="event-cover">
            <img v-if="event.coverImage" :src="event.coverImage" :alt="event.title" />
            <div v-else class="cover-placeholder">
              <span class="placeholder-icon">🎯</span>
            </div>
            <span class="status-badge" :class="getStatusClass(event.status)">
              {{ getStatusText(event.status) }}
            </span>
          </div>

          <!-- 活动信息卡片 -->
          <div class="detail-card">
            <div class="card-header-section">
              <h1 class="event-title">{{ event.title }}</h1>
              <div class="event-meta-row">
                <div class="meta-item">
                  <span class="meta-icon">🕐</span>
                  <span>{{ formatEventTime(event.eventTime) }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-icon">📍</span>
                  <span>{{ event.location || '待定' }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-icon">👤</span>
                  <span>{{ event.organizer || '未知' }}</span>
                </div>
              </div>
            </div>

            <div class="card-body">
              <h3 class="section-title">活动详情</h3>
              <div class="event-content">{{ event.content }}</div>
            </div>

            <div class="card-footer">
              <div class="participants-info">
                <span class="participants-icon">👥</span>
                <span class="participants-text">
                  {{ event.currentParticipants || 0 }}
                  <template v-if="event.maxParticipants">/ {{ event.maxParticipants }}</template>
                  人已报名
                </span>
              </div>
              <div class="action-buttons">
                <button
                  v-if="!isRegistered"
                  class="btn-register"
                  @click="handleRegister"
                  :disabled="registering || event.status === 'ended'"
                >
                  {{ registering ? '报名中...' : '立即报名' }}
                </button>
                <button
                  v-else
                  class="btn-cancel"
                  @click="handleCancelRegistration"
                  :disabled="registering"
                >
                  {{ registering ? '取消中...' : '取消报名' }}
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧：参与者列表 -->
        <aside class="detail-sidebar">
          <div class="sidebar-card">
            <div class="card-header">
              <span class="header-icon">📋</span>
              <span>活动信息</span>
            </div>
            <div class="info-list">
              <div class="info-item">
                <span class="info-label">发布时间</span>
                <span class="info-value">{{ formatFullTime(event.createTime) }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">活动状态</span>
                <span class="info-value" :class="getStatusClass(event.status)">
                  {{ getStatusText(event.status) }}
                </span>
              </div>
              <div class="info-item">
                <span class="info-label">报名人数</span>
                <span class="info-value">{{ event.currentParticipants || 0 }} 人</span>
              </div>
              <div v-if="event.maxParticipants" class="info-item">
                <span class="info-label">剩余名额</span>
                <span class="info-value">
                  {{ Math.max(0, event.maxParticipants - (event.currentParticipants || 0)) }} 人
                </span>
              </div>
            </div>
          </div>
        </aside>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && !event" class="empty-state">
        <div class="empty-icon">😕</div>
        <p class="empty-text">活动不存在或已被删除</p>
        <button class="btn-back" @click="router.push('/events')">返回活动列表</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getEventById, registerEvent, cancelEventRegistration, checkEventRegistration } from '@/api/event'
import TheNavbar from '@/components/TheNavbar.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const eventId = route.params.id

// 数据
const loading = ref(false)
const event = ref(null)
const isRegistered = ref(false)
const registering = ref(false)

// 格式化活动时间
const formatEventTime = (time) => {
  if (!time) return '待定'
  return new Date(time).toLocaleString('zh-CN')
}

// 格式化完整时间
const formatFullTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

// 获取状态样式
const getStatusClass = (status) => {
  const map = {
    'upcoming': 'status-upcoming',
    'ongoing': 'status-ongoing',
    'ended': 'status-ended'
  }
  return map[status] || 'status-upcoming'
}

// 获取状态文本
const getStatusText = (status) => {
  const map = {
    'upcoming': '即将开始',
    'ongoing': '进行中',
    'ended': '已结束'
  }
  return map[status] || '未知'
}

// 加载活动详情
const loadEventDetail = async () => {
  loading.value = true
  try {
    const res = await getEventById(eventId)
    if (res.code === 200) {
      event.value = res.data
      // 检查报名状态
      checkRegistrationStatus()
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载活动详情失败')
  } finally {
    loading.value = false
  }
}

// 检查报名状态
const checkRegistrationStatus = async () => {
  try {
    const res = await checkEventRegistration(eventId)
    if (res.code === 200) {
      isRegistered.value = res.data.registered || false
    }
  } catch (error) {
    // silent fail
  }
}

// 处理报名
const handleRegister = async () => {
  if (registering.value) return

  registering.value = true
  try {
    const res = await registerEvent(eventId)
    if (res.code === 200) {
      ElMessage.success('报名成功')
      isRegistered.value = true
      // 更新参与人数
      if (event.value) {
        event.value.currentParticipants = (event.value.currentParticipants || 0) + 1
      }
    } else {
      ElMessage.error(res.message || '报名失败')
    }
  } catch (error) {
    // 响应拦截器已处理错误提示
  } finally {
    registering.value = false
  }
}

// 处理取消报名
const handleCancelRegistration = async () => {
  if (registering.value) return

  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    registering.value = true
    try {
      const res = await cancelEventRegistration(eventId)
      if (res.code === 200) {
        ElMessage.success('已取消报名')
        isRegistered.value = false
        // 更新参与人数
        if (event.value) {
          event.value.currentParticipants = Math.max(0, (event.value.currentParticipants || 0) - 1)
        }
      } else {
        ElMessage.error(res.message || '取消失败')
      }
    } catch (error) {
      // 响应拦截器已处理错误提示
    } finally {
      registering.value = false
    }
  } catch {
    // 用户取消确认
  }
}

// 初始化
onMounted(() => {
  loadEventDetail()
})
</script>

<style scoped>
.event-detail-container {
  min-height: 100vh;
  background: var(--color-bg);
}

/* 主内容 */
.main-content {
  max-width: 1120px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl);
  animation: fadeIn var(--transition-slow) both;
}

.detail-grid {
  display: flex;
  gap: var(--space-xl);
}

/* 左侧主内容 */
.detail-main {
  flex: 1;
  min-width: 0;
}

/* 封面图 */
.event-cover {
  position: relative;
  width: 100%;
  height: 320px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  margin-bottom: var(--space-xl);
  box-shadow: var(--shadow-md);
  animation: slideUp var(--transition-slow) both;
}

.event-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, var(--color-bg-hover), var(--color-border));
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 72px;
  opacity: 0.6;
}

.status-badge {
  position: absolute;
  top: var(--space-lg);
  right: var(--space-lg);
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  letter-spacing: 0.5px;
  padding: 6px 16px;
  border-radius: var(--radius-xs);
  backdrop-filter: blur(4px);
}

.status-upcoming {
  color: var(--color-blue);
  background: var(--tag-blue-bg);
}

.status-ongoing {
  color: var(--color-jade);
  background: var(--tag-jade-bg);
}

.status-ended {
  color: var(--color-text-muted);
  background: var(--color-surface-2);
}

/* 详情卡片 */
.detail-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-xs);
  animation: slideUp var(--transition-slow) both 100ms;
}

.card-header-section {
  padding: var(--space-2xl) var(--space-2xl);
  border-bottom: 1px solid var(--color-border);
}

.event-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 var(--space-xl);
  line-height: 1.3;
}

.event-meta-row {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-xl);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: var(--text-base);
  color: var(--color-text-secondary);
}

.meta-icon {
  font-size: 16px;
}

.card-body {
  padding: var(--space-2xl) var(--space-2xl);
}

.section-title {
  font-size: var(--text-md);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-lg);
}

.event-content {
  font-size: var(--text-base);
  font-weight: var(--font-normal);
  color: var(--color-text-primary);
  line-height: 1.8;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-xl) var(--space-2xl);
  border-top: 1px solid var(--color-border);
  background: var(--color-bg);
}

.participants-info {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: var(--text-base);
  color: var(--color-text-secondary);
}

.participants-icon {
  font-size: 18px;
}

.participants-text {
  font-weight: var(--font-semibold);
}

.action-buttons {
  display: flex;
  gap: var(--space-md);
}

.btn-register {
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 10px var(--space-2xl);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: background var(--transition-fast), transform var(--transition-fast), box-shadow var(--transition-fast);
}

.btn-register:hover:not(:disabled) {
  background: var(--color-primary-dark);
  box-shadow: var(--shadow-glow);
}

.btn-register:active {
  transform: scale(0.97);
}

.btn-register:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-cancel {
  background: transparent;
  color: var(--color-primary);
  border: 1px solid var(--color-primary);
  border-radius: var(--radius-full);
  padding: 10px var(--space-2xl);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-cancel:hover:not(:disabled) {
  background: var(--color-primary-light);
}

.btn-cancel:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 侧边栏 */
.detail-sidebar {
  width: var(--sidebar-width);
  flex-shrink: 0;
}

.sidebar-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-xs);
  border-top: 3px solid var(--color-primary);
}

.card-header {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  letter-spacing: -0.2px;
  margin-bottom: var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.header-icon {
  font-size: 16px;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-lg);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: var(--text-xs);
  font-weight: var(--font-light);
  color: var(--color-text-muted);
}

.info-value {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 80px var(--space-lg);
}

.empty-icon {
  font-size: 64px;
  margin-bottom: var(--space-md);
}

.empty-text {
  font-size: var(--text-base);
  color: var(--color-text-muted);
  margin-bottom: var(--space-xl);
}

.btn-back {
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 10px var(--space-xl);
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: background var(--transition-fast), transform var(--transition-fast), box-shadow var(--transition-fast);
}

.btn-back:hover {
  background: var(--color-primary-dark);
  box-shadow: var(--shadow-glow);
}

/* 响应式 */
@media (max-width: 1023px) {
  .detail-sidebar {
    display: none;
  }

  .main-content {
    padding: var(--space-xl);
  }
}

@media (max-width: 767px) {
  .main-content {
    padding: var(--space-md);
  }

  .event-cover {
    height: 200px;
    border-radius: var(--radius-md);
  }

  .card-header-section {
    padding: var(--space-xl);
  }

  .event-title {
    font-size: var(--text-2xl);
  }

  .event-meta-row {
    flex-direction: column;
    gap: var(--space-md);
  }

  .card-body {
    padding: var(--space-xl);
  }

  .card-footer {
    flex-direction: column;
    gap: var(--space-lg);
    padding: var(--space-lg) var(--space-xl);
  }

  .action-buttons {
    width: 100%;
  }

  .btn-register,
  .btn-cancel {
    flex: 1;
  }
}
</style>
