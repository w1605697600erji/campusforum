<template>
  <div class="events-container">
    <!-- 导航栏 -->
    <TheNavbar activeLink="events" :showLogout="true" />

    <!-- 主内容 -->
    <section class="gallery-section">
      <div class="container">
        <!-- 页面头部 -->
        <div class="page-header">
          <div class="header-left">
            <h1 class="page-title">{{ title }}</h1>
            <p class="page-description">{{ description }}</p>
          </div>
          <div class="header-right">
            <button class="btn-create" @click="showCreateDialog = true">发布活动</button>
            <div class="nav-buttons">
              <button
                class="nav-btn"
                @click="scrollPrev"
                :disabled="!canScrollPrev"
                :class="{ disabled: !canScrollPrev }"
              >
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M15 18l-6-6 6-6"/>
                </svg>
              </button>
              <button
                class="nav-btn"
                @click="scrollNext"
                :disabled="!canScrollNext"
                :class="{ disabled: !canScrollNext }"
              >
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M9 18l6-6-6-6"/>
                </svg>
              </button>
            </div>
          </div>
        </div>

        <!-- 筛选标签 -->
        <div class="filter-tabs">
          <button
            type="button"
            class="tab"
            :class="{ active: currentStatus === '' }"
            @click="changeStatus('')"
          >全部</button>
          <button
            type="button"
            class="tab"
            :class="{ active: currentStatus === 'upcoming' }"
            @click="changeStatus('upcoming')"
          >即将开始</button>
          <button
            type="button"
            class="tab"
            :class="{ active: currentStatus === 'ongoing' }"
            @click="changeStatus('ongoing')"
          >进行中</button>
          <button
            type="button"
            class="tab"
            :class="{ active: currentStatus === 'ended' }"
            @click="changeStatus('ended')"
          >已结束</button>
        </div>

        <!-- 活动轮播 -->
        <div ref="carouselWrapperRef" class="carousel-wrapper" v-loading="loading">
          <div v-if="events.length === 0 && !loading" class="empty-state">
            <div class="empty-icon-wrap">
              <el-icon :size="48"><Calendar /></el-icon>
            </div>
            <p class="empty-text">暂无活动，快来发布第一个吧！</p>
          </div>

          <div
            v-else
            ref="carouselRef"
            class="carousel-track"
            :class="{ 'is-dragging': isDragging }"
            :style="{ transform: `translateX(${offsetX}px)` }"
            @mousedown="handleMouseDown"
            @mouseleave="handleMouseLeave"
            @mouseup="handleMouseUp"
            @mousemove="handleMouseMove"
            @touchstart.passive="handleTouchStart"
            @touchmove="handleTouchMove"
            @touchend="handleTouchEnd"
          >
            <div
              v-for="(event, idx) in events"
              :key="event.eventId"
              class="carousel-item"
              @click="handleCardClick(event)"
            >
              <a class="event-link">
                <div class="event-card-inner">
                  <div class="event-cover">
                    <img v-if="getEventCover(event)" :src="getEventCover(event)" :alt="event.title" />
                    <div v-else class="cover-placeholder" :style="{ background: getEventTheme(event).gradient }">
                      <span class="placeholder-icon">{{ getEventTheme(event).icon }}</span>
                    </div>
                    <div class="cover-overlay"></div>
                    <div class="event-title-overlay">
                      <h3 class="event-title">{{ event.title }}</h3>
                    </div>
                  </div>
                </div>
                <div class="event-info-below">
                  <div class="event-meta-compact">
                    <div class="meta-item">
                      <el-icon class="meta-icon"><Clock /></el-icon>
                      <span>{{ formatEventTime(event.eventTime) }}</span>
                    </div>
                    <div class="meta-item">
                      <el-icon class="meta-icon"><Location /></el-icon>
                      <span>{{ event.location || '待定' }}</span>
                    </div>
                  </div>
                  <div class="read-more">
                    查看详情
                    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M5 12h14M12 5l7 7-7 7"/>
                    </svg>
                  </div>
                </div>
              </a>
            </div>
          </div>
        </div>

        <!-- 分页指示器 -->
        <div class="pagination-dots" v-if="events.length > 0">
          <button
            v-for="(_, index) in events"
            :key="index"
            class="dot"
            :class="{ active: currentSlide === index }"
            @click="scrollTo(index)"
            :aria-label="`跳转到第 ${index + 1} 个活动`"
          ></button>
        </div>

        <!-- 分页 -->
        <PaginationBar
          :current-page="currentPage"
          :total-pages="totalPages"
          @change="changePage"
        />
      </div>
    </section>

    <!-- 发布活动对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="发布新活动"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form :model="eventForm" :rules="eventRules" ref="eventFormRef" label-width="100px">
        <el-form-item label="活动标题" prop="title">
          <el-input v-model="eventForm.title" placeholder="请输入活动标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="活动内容" prop="content">
          <el-input
            v-model="eventForm.content"
            type="textarea"
            :rows="6"
            placeholder="请输入活动详情"
            maxlength="2000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="eventForm.location" placeholder="请输入活动地点" maxlength="100" />
        </el-form-item>
        <el-form-item label="活动时间" prop="eventTime">
          <el-date-picker
            v-model="eventForm.eventTime"
            type="datetime"
            placeholder="选择活动时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="主办方" prop="organizer">
          <el-input v-model="eventForm.organizer" placeholder="请输入主办方名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="最大人数">
          <el-input-number
            v-model="eventForm.maxParticipants"
            :min="1"
            :max="9999"
            placeholder="不限则留空"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="封面图片">
          <ImageUploader v-model="eventForm.coverImage" :limit="1" placeholder="上传封面" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitEvent" :loading="submitting">
            发布
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Clock, Location, User, UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getEventList, createEvent } from '@/api/event'
import TheNavbar from '@/components/TheNavbar.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import ImageUploader from '@/components/ImageUploader.vue'

const router = useRouter()
const userStore = useUserStore()

// ===== 页面配置 =====
const title = '校园活动'
const description = '发现身边精彩的校园活动，探索丰富多彩的校园生活。这些活动展示了真实的校园应用和成功案例。'

// ===== 数据 =====
const events = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)
const currentStatus = ref('')

// ===== 轮播控制 — 弹簧物理 =====
const carouselRef = ref(null)
const carouselWrapperRef = ref(null)
const currentSlide = ref(0)
const canScrollPrev = ref(false)
const canScrollNext = ref(false)
const isDragging = ref(false)

// 位置与尺寸
const offsetX = ref(0)
const containerWidth = ref(0)

// 拖拽物理状态
let dragState = {
  startX: 0,
  startOffset: 0,
  lastX: 0,
  lastTime: 0,
  moved: false
}
let velocityX = 0
let animFrameId = null

// 卡片步长（卡片宽度 + gap）
const cardStep = computed(() => {
  const cardW = window.innerWidth >= 768 ? 360 : 320
  return cardW + 20
})

// 边界
const maxOffset = computed(() => 0)
const minOffset = computed(() => {
  if (!containerWidth.value || events.value.length <= 1) return 0
  const totalWidth = events.value.length * cardStep.value - 20
  return Math.min(0, -(totalWidth - containerWidth.value))
})

// 更新边界状态
const updateBounds = () => {
  if (events.value.length === 0) {
    canScrollPrev.value = false
    canScrollNext.value = false
    currentSlide.value = 0
    return
  }
  canScrollPrev.value = offsetX.value < -0.5
  canScrollNext.value = offsetX.value > minOffset.value + 0.5
  currentSlide.value = Math.max(0, Math.min(
    events.value.length - 1,
    Math.round(-offsetX.value / cardStep.value)
  ))
}

// 弹簧动画到目标位置
const springTo = (target) => {
  if (animFrameId) cancelAnimationFrame(animFrameId)

  target = Math.max(minOffset.value, Math.min(maxOffset.value, target))

  const stiffness = 0.14
  const damping = 0.76
  let v = velocityX

  const step = () => {
    const displacement = target - offsetX.value
    const springForce = stiffness * displacement
    const dampForce = damping * v
    v = v + springForce - dampForce
    offsetX.value += v

    updateBounds()

    if (Math.abs(displacement) < 0.2 && Math.abs(v) < 0.2) {
      offsetX.value = target
      velocityX = 0
      updateBounds()
      return
    }

    animFrameId = requestAnimationFrame(step)
  }

  animFrameId = requestAnimationFrame(step)
}

// 橡皮筋阻力（对数曲线，越拉越紧）
const clampWithRubber = (value) => {
  if (value > maxOffset.value) {
    const overshoot = value - maxOffset.value
    return maxOffset.value + Math.log(1 + overshoot * 0.6) * 2.2
  }
  if (value < minOffset.value) {
    const overshoot = minOffset.value - value
    return minOffset.value - Math.log(1 + overshoot * 0.6) * 2.2
  }
  return value
}

// 动量 + 吸附
const applyMomentumAndSnap = () => {
  if (offsetX.value > maxOffset.value || offsetX.value < minOffset.value) {
    const target = offsetX.value > maxOffset.value ? maxOffset.value : minOffset.value
    velocityX = 0
    springTo(target)
    return
  }

  // 投影动量
  const projection = offsetX.value + velocityX * 10
  const clamped = Math.max(minOffset.value, Math.min(maxOffset.value, projection))
  const cardIdx = Math.round(-clamped / cardStep.value)
  const snapTarget = Math.max(minOffset.value, Math.min(maxOffset.value, -(cardIdx * cardStep.value)))

  springTo(snapTarget)
}

// 拖拽结束
const endDrag = () => {
  isDragging.value = false
  applyMomentumAndSnap()
}

// --- 鼠标事件 ---
const handleMouseDown = (e) => {
  if (!carouselRef.value) return
  if (animFrameId) cancelAnimationFrame(animFrameId)

  isDragging.value = true
  dragState.startX = e.pageX
  dragState.startOffset = offsetX.value
  dragState.lastX = e.pageX
  dragState.lastTime = performance.now()
  dragState.moved = false
  velocityX = 0
}

const handleMouseLeave = () => {
  if (isDragging.value) endDrag()
}

const handleMouseUp = () => {
  if (isDragging.value) endDrag()
}

const handleMouseMove = (e) => {
  if (!isDragging.value || !carouselRef.value) return
  e.preventDefault()

  const now = performance.now()
  const dt = now - dragState.lastTime
  if (dt > 0) {
    velocityX = (e.pageX - dragState.lastX) / dt * 16
  }

  dragState.lastX = e.pageX
  dragState.lastTime = now

  const delta = e.pageX - dragState.startX
  if (Math.abs(delta) > 3) dragState.moved = true

  offsetX.value = clampWithRubber(dragState.startOffset + delta)
  updateBounds()
}

// --- 触摸事件 ---
const handleTouchStart = (e) => {
  if (!carouselRef.value || e.touches.length !== 1) return
  if (animFrameId) cancelAnimationFrame(animFrameId)

  isDragging.value = true
  dragState.startX = e.touches[0].pageX
  dragState.startOffset = offsetX.value
  dragState.lastX = e.touches[0].pageX
  dragState.lastTime = performance.now()
  dragState.moved = false
  velocityX = 0
}

const handleTouchMove = (e) => {
  if (!isDragging.value || !carouselRef.value || e.touches.length !== 1) return
  e.preventDefault()

  const now = performance.now()
  const dt = now - dragState.lastTime
  if (dt > 0) {
    velocityX = (e.touches[0].pageX - dragState.lastX) / dt * 16
  }

  dragState.lastX = e.touches[0].pageX
  dragState.lastTime = now

  const delta = e.touches[0].pageX - dragState.startX
  if (Math.abs(delta) > 3) dragState.moved = true

  offsetX.value = clampWithRubber(dragState.startOffset + delta)
  updateBounds()
}

const handleTouchEnd = () => {
  if (isDragging.value) endDrag()
}

// --- 按钮导航 ---
const scrollPrev = () => {
  const idx = Math.round(-offsetX.value / cardStep.value)
  const targetIdx = Math.max(0, idx - 1)
  velocityX = 0
  springTo(-targetIdx * cardStep.value)
}

const scrollNext = () => {
  const idx = Math.round(-offsetX.value / cardStep.value)
  const targetIdx = Math.min(events.value.length - 1, idx + 1)
  velocityX = 0
  springTo(-targetIdx * cardStep.value)
}

const scrollTo = (index) => {
  velocityX = 0
  springTo(-index * cardStep.value)
}

// 窗口尺寸变化
const handleResize = () => {
  if (carouselWrapperRef.value) {
    containerWidth.value = carouselWrapperRef.value.clientWidth
  }
  // 确保位置不越界
  const clamped = Math.max(minOffset.value, Math.min(maxOffset.value, offsetX.value))
  if (clamped !== offsetX.value) {
    offsetX.value = clamped
    velocityX = 0
  }
  updateBounds()
}

// 发布活动表单
const showCreateDialog = ref(false)
const submitting = ref(false)
const eventFormRef = ref(null)
const eventForm = ref({
  title: '',
  content: '',
  location: '',
  eventTime: '',
  organizer: '',
  maxParticipants: null,
  coverImage: ''
})

const eventRules = {
  title: [
    { required: true, message: '请输入活动标题', trigger: 'blur' },
    { min: 2, max: 100, message: '长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入活动内容', trigger: 'blur' },
    { min: 10, max: 2000, message: '长度在 10 到 2000 个字符', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入活动地点', trigger: 'blur' }
  ],
  eventTime: [
    { required: true, message: '请选择活动时间', trigger: 'change' }
  ],
  organizer: [
    { required: true, message: '请输入主办方', trigger: 'blur' }
  ]
}

// 活动封面主题映射：关键词 → {渐变背景, emoji图标, 封面图}
const eventThemeMap = [
  { keywords: ['招聘', '求职', '就业'], gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', icon: '💼', cover: '/images/placeholders/2026年春季校园招聘会.jpg' },
  { keywords: ['编程', '代码', '黑客', 'Python', 'Java'], gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', icon: '💻', cover: '/images/placeholders/event-coding.png' },
  { keywords: ['读书', '书', '阅读', '分享会'], gradient: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', icon: '📖', cover: '/images/placeholders/校园读书分享会.jpg' },
  { keywords: ['歌手', '好声音', '音乐', '歌唱'], gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', icon: '🎤', cover: '/images/placeholders/zhu.jpg' },
  { keywords: ['座谈', '讲座', '校友', '分享'], gradient: 'linear-gradient(135deg, #fccb90 0%, #d57eeb 100%)', icon: '🎓', cover: '/images/placeholders/毕业生座谈.jpg' },
  { keywords: ['骑行', '运动', '跑步', '健身'], gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)', icon: '🚴', cover: '/images/placeholders/event-sports.jpeg' },
  { keywords: ['饺子', '美食', '冬至', '食堂'], gradient: 'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)', icon: '🥟', cover: '/images/placeholders/包饺子.jpg' },
  { keywords: ['比赛', '球赛', '竞赛', '锦标赛'], gradient: 'linear-gradient(135deg, #ff9a9e 0%, #fad0c4 100%)', icon: '🏆', cover: '/images/placeholders/event-competition.jpg' },
  { keywords: ['摄影', '照片', '拍照'], gradient: 'linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%)', icon: '📷', cover: '/images/placeholders/event-photography.jpg' },
  { keywords: ['志愿', '公益', '社区'], gradient: 'linear-gradient(135deg, #d4fc79 0%, #96e6a1 100%)', icon: '🤝', cover: '/images/placeholders/event-volunteer.jpg' },
  { keywords: ['电影', '放映', '影院'], gradient: 'linear-gradient(135deg, #667eea 0%, #f093fb 100%)', icon: '🎬', cover: '/images/placeholders/event-cinema.jpg' },
]
const defaultTheme = { gradient: 'linear-gradient(135deg, #e0c3fc 0%, #8ec5fc 100%)', icon: '🎯', cover: '/images/placeholders/event-default.jpg' }

const getEventTheme = (event) => {
  const title = event.title || ''
  for (const theme of eventThemeMap) {
    if (theme.keywords.some(kw => title.includes(kw))) return theme
  }
  return defaultTheme
}

const getEventCover = (event) => {
  return event.coverImage || getEventTheme(event).cover || null
}

// 格式化活动时间
const formatEventTime = (time) => {
  if (!time) return '待定'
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

// 加载活动列表
const loadEvents = async () => {
  loading.value = true
  try {
    const res = await getEventList({
      status: currentStatus.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value
    })

    if (res.code === 200) {
      let eventsList = res.data.events || res.data.records || []
      
      // 将"升达好声音"活动排到第一个
      const voiceIndex = eventsList.findIndex(event => 
        event.title && event.title.includes('升达好声音')
      )
      if (voiceIndex > 0) {
        const voiceEvent = eventsList.splice(voiceIndex, 1)[0]
        eventsList.unshift(voiceEvent)
      }
      
      events.value = eventsList
      totalPages.value = res.data.totalPages || 0
      // 重置轮播位置
      offsetX.value = 0
      velocityX = 0
      nextTick(() => {
        if (carouselWrapperRef.value) {
          containerWidth.value = carouselWrapperRef.value.clientWidth
        }
        updateBounds()
      })
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载活动列表失败')
  } finally {
    loading.value = false
  }
}

// 切换状态筛选
const changeStatus = (status) => {
  currentStatus.value = status
  currentPage.value = 1
  loadEvents()
}

// 切换页码
const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadEvents()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

// 查看活动详情
const viewEventDetail = (eventId) => {
  router.push(`/events/${eventId}`)
}

// 处理卡片点击(避免拖拽时误触)
const handleCardClick = (event) => {
  if (dragState.moved) {
    dragState.moved = false
    return
  }
  viewEventDetail(event.eventId)
}

// 提交发布活动
const handleSubmitEvent = async () => {
  if (!eventFormRef.value) return

  await eventFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      const eventData = {
        ...eventForm.value,
        userName: userStore.userInfo.userName
      }

      const res = await createEvent(eventData)

      if (res.code === 200) {
        ElMessage.success('发布成功')
        showCreateDialog.value = false
        // 重置表单
        eventForm.value = {
          title: '',
          content: '',
          location: '',
          eventTime: '',
          organizer: '',
          maxParticipants: null
        }
        // 重新加载列表
        loadEvents()
      } else {
        ElMessage.error(res.message || '发布失败')
      }
    } catch (error) {
      ElMessage.error('发布失败')
    } finally {
      submitting.value = false
    }
  })
}

// 初始化
onMounted(async () => {
  await loadEvents()
  await nextTick()
  if (carouselWrapperRef.value) {
    containerWidth.value = carouselWrapperRef.value.clientWidth
  }
  updateBounds()
  window.addEventListener('resize', handleResize)
  // 手动添加非 passive 的 touchmove 以支持 preventDefault
  if (carouselRef.value) {
    carouselRef.value.addEventListener('touchmove', handleTouchMove, { passive: false })
  }
})

onUnmounted(() => {
  if (animFrameId) cancelAnimationFrame(animFrameId)
  window.removeEventListener('resize', handleResize)
  if (carouselRef.value) {
    carouselRef.value.removeEventListener('touchmove', handleTouchMove)
  }
})
</script>

<style scoped>
.events-container {
  min-height: 100vh;
  background: var(--color-bg);
}

/* ===== Gallery Section ===== */
.gallery-section {
  padding: 80px 0;
}

.container {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 0 var(--space-2xl);
  animation: fadeIn var(--transition-slow) both;
}

/* ===== Page Header ===== */
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 32px;
  gap: var(--space-lg);
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.page-title {
  font-size: 48px;
  font-weight: 500;
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0;
  line-height: 1.1;
}

@media (min-width: 768px) {
  .page-title {
    font-size: 56px;
  }
}

.page-description {
  max-width: 600px;
  font-size: var(--text-base);
  color: var(--color-text-muted);
  margin: 0;
  line-height: 1.6;
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.btn-create {
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 10px 28px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  letter-spacing: 0.3px;
  cursor: pointer;
  transition: background var(--transition-fast), transform var(--transition-fast), box-shadow var(--transition-fast);
}

.btn-create:hover {
  background: var(--color-primary-dark);
  box-shadow: var(--shadow-glow);
}

.btn-create:active {
  transform: scale(0.97);
}

.nav-buttons {
  display: flex;
  gap: var(--space-sm);
}

.nav-btn {
  width: 40px;
  height: 40px;
  border: 1px solid var(--color-border);
  background: transparent;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all var(--transition-fast);
  color: var(--color-text-secondary);
}

.nav-btn:hover:not(.disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary);
  background: var(--color-surface-2);
}

.nav-btn.disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

/* ===== Filter Tabs ===== */
.filter-tabs {
  display: flex;
  gap: var(--gap-tab);
  margin-bottom: var(--space-xl);
}

.tab {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--color-text-muted);
  min-height: var(--tab-height);
  padding: 8px 16px;
  border-radius: var(--radius-full);
  border: 1px solid transparent;
  background: transparent;
  cursor: pointer;
  transition: all var(--transition-fast);
  white-space: nowrap;
}

.tab:hover {
  color: var(--color-text-secondary);
  background: var(--color-surface-2);
}

.tab.active {
  color: var(--color-text-primary);
  background: var(--color-surface-3);
  border-color: var(--color-border-strong);
}

/* ===== Carousel ===== */
.carousel-wrapper {
  position: relative;
  width: 100%;
  overflow: hidden;
  margin-bottom: var(--space-xl);
}

.carousel-track {
  display: flex;
  gap: 20px;
  will-change: transform;
  cursor: grab;
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
  padding: 0 calc((100vw - var(--content-max-width)) / 2 + var(--space-2xl));
}

.carousel-track.is-dragging {
  cursor: grabbing;
}

@media (min-width: 1400px) {
  .carousel-track {
    padding: 0 max(8rem, calc(50vw - 700px));
  }
}

.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px var(--space-lg);
  gap: var(--space-md);
  color: var(--color-text-muted);
}

.empty-icon-wrap {
  opacity: 0.5;
}

.empty-text {
  font-size: var(--text-base);
  margin: 0;
}

.carousel-item {
  flex: 0 0 auto;
  width: 320px;
}

@media (min-width: 768px) {
  .carousel-item {
    width: 360px;
  }
}

.event-link {
  display: block;
  text-decoration: none;
  color: inherit;
}

.event-card-inner {
  position: relative;
  height: 100%;
  min-height: 432px;
  border-radius: var(--radius-xl);
  overflow: hidden;
  cursor: pointer;
  transition: transform var(--transition-base);
}

.event-card-inner:hover {
  transform: translateY(-4px);
}

.event-cover {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
}

.event-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  object-position: center;
  transition: transform 0.3s ease;
}

.event-card-inner:hover .event-cover img {
  transform: scale(1.05);
}

.cover-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.placeholder-icon {
  font-size: 64px;
  opacity: 0.6;
}

.cover-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    to bottom,
    hsl(var(--primary) / 0) 0%,
    hsl(var(--primary) / 0.2) 40%,
    hsl(var(--primary) / 0.7) 100%
  );
  mix-blend-mode: multiply;
}

[data-theme="dark"] .cover-overlay {
  background: linear-gradient(
    to bottom,
    rgba(0, 0, 0, 0) 0%,
    rgba(0, 0, 0, 0.3) 40%,
    rgba(0, 0, 0, 0.8) 100%
  );
}

.event-title-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 24px;
  z-index: 1;
}

@media (min-width: 768px) {
  .event-title-overlay {
    padding: 32px;
  }
}

.event-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0;
  line-height: 1.3;
  color: #fff;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

/* 卡片下方信息 */
.event-info-below {
  padding: 16px 20px;
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-top: none;
  border-radius: 0 0 var(--radius-xl) var(--radius-xl);
}

@media (min-width: 768px) {
  .event-info-below {
    padding: 20px 24px;
  }
}

.event-meta-compact {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
}

.meta-icon {
  font-size: var(--text-base);
  flex-shrink: 0;
  color: var(--color-text-placeholder);
}

.read-more {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-primary);
  transition: gap var(--transition-fast);
}

.event-card-inner:hover .read-more {
  gap: 12px;
}

/* ===== Pagination Dots ===== */
.pagination-dots {
  display: flex;
  justify-content: center;
  gap: 8px;
  margin-top: 32px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: none;
  background: var(--color-primary);
  opacity: 0.2;
  cursor: pointer;
  transition: all var(--transition-fast);
  padding: 0;
}

.dot.active {
  opacity: 1;
  transform: scale(1.2);
}

.dot:hover {
  opacity: 0.5;
}

/* ===== Responsive ===== */
@media (max-width: 767px) {
  .gallery-section {
    padding: 40px 0;
  }

  .container {
    padding: 0 var(--space-md);
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-md);
  }

  .header-left {
    width: 100%;
  }

  .page-title {
    font-size: 32px;
  }

  .header-right {
    width: 100%;
    justify-content: space-between;
  }

  .filter-tabs {
    flex-wrap: wrap;
  }

  .carousel-item {
    width: 280px;
  }

  .event-card-inner {
    min-height: 380px;
  }
}
</style>
