<template>
  <div class="treehole-page">
    <TheNavbar activeLink="treehole" />

    <div class="treehole-container">
      <!-- 顶部标题区 -->
      <div class="treehole-hero">
        <h1 class="hero-title">树洞</h1>
        <p class="hero-subtitle">在这里，你可以匿名说出心里话</p>
      </div>

      <!-- 发帖区 -->
      <div class="compose-card">
        <div class="compose-header">
          <div class="anon-avatar">匿</div>
          <span class="compose-label">匿名倾诉</span>
        </div>
        <textarea
          v-model="newPost.content"
          class="compose-input compose-textarea"
          placeholder="写下你想说的话，没有人会知道是你..."
          rows="4"
          maxlength="2000"
        ></textarea>
        <div class="compose-footer">
          <span class="char-count">{{ newPost.content.length }} / 2000</span>
          <button class="btn-publish" @click="handlePublish" :disabled="!newPost.content.trim() || publishing">
            {{ publishing ? '发布中...' : '匿名发布' }}
          </button>
        </div>
      </div>

      <!-- 帖子列表 - 3D堆叠卡片 -->
      <div class="posts-stack" v-loading="loading">
        <div v-if="posts.length === 0 && !loading" class="empty-state">
          <div class="empty-icon-wrap">
            <el-icon :size="48"><ChatLineSquare /></el-icon>
          </div>
          <p class="empty-text">树洞还是空的，来第一个倾诉吧</p>
        </div>

        <template v-else>
          <!-- 3D卡片堆叠容器 -->
          <div 
            class="card-stack-container"
            @touchstart="handleTouchStart" 
            @touchmove="handleTouchMove" 
            @touchend="handleTouchEnd"
            @mousedown="handleMouseDown"
            @mousemove="handleMouseMove"
            @mouseup="handleMouseUp"
            @mouseleave="handleMouseUp"
          >
            <div
              v-for="(post, idx) in posts.slice(0, 3)"
              :key="post.id"
              class="stack-card"
              :class="{
                'card-front': idx === 0,
                'card-middle': idx === 1,
                'card-back': idx === 2,
                'card-dragging': isDragging && idx === 0,
                'card-swiping-left': isSwiping && idx === 0 && swipeDirection === 'left',
                'card-swiping-right': isSwiping && idx === 0 && swipeDirection === 'right'
              }"
              :style="getCardStyle(idx)"
              @click="idx === 0 && !isDragging && !isSwiping && togglePost(post.id)"
            >
              <!-- 卡片内容 -->
              <div class="stack-card-inner">
                <div class="card-header">
                  <div class="anon-avatar-lg">匿</div>
                  <span class="card-time">{{ formatTime(post.createTime) }}</span>
                </div>
                
                <p class="card-content">{{ post.content }}</p>
                
                <div class="card-stats">
                  <span class="stat">
                    <el-icon><Star /></el-icon>
                    {{ post.likeCount || 0 }}
                  </span>
<span class="stat">
                    <el-icon><View /></el-icon>
                    {{ post.viewCount || 0 }}
                  </span>
                </div>
              </div>
            </div>
          </div>

          <!-- 加载更多按钮 -->
          <div v-if="posts.length > 3" class="load-more-hint">
            <button class="btn-load-more" @click="loadMorePosts">
              查看更多树洞心事 →
            </button>
          </div>
        </template>
      </div>

      <!-- 展开的帖子详情和回复区域 -->
      <div v-if="expandedPost" class="expanded-post-section">
        <div class="expanded-header">
          <h3>{{ getExpandedPostTitle() }}</h3>
          <button class="btn-close" @click="togglePost(expandedPost)">
            <el-icon><Close /></el-icon>
          </button>
        </div>
        
        <!-- 帖子内容 -->
        <div class="expanded-post-content">
          <p>{{ getExpandedPostContent() }}</p>
        </div>
        
        <div class="replies-list" v-loading="repliesLoading">
          <div v-if="replies.length === 0" class="empty-replies">
            <p>还没有回复，来说点什么吧</p>
          </div>
          
          <div v-for="reply in replies" :key="reply.replyId" class="reply-item">
            <div class="reply-avatar">匿</div>
            <div class="reply-body">
              <div class="reply-content">{{ reply.content }}</div>
              <div class="reply-time">{{ formatTime(reply.createTime) }}</div>
            </div>
          </div>
        </div>
        
        <div class="reply-input-area">
          <el-input
            v-model="replyContent"
            type="textarea"
            :rows="3"
            placeholder="写下你的匿名回复..."
            maxlength="500"
            show-word-limit
          />
          <el-button
            type="primary"
            @click="handleReply(expandedPost)"
            :loading="replying"
            :disabled="!replyContent.trim()"
            style="margin-top: 12px;"
          >
            发送回复
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Star, ChatDotRound, View, ChatLineSquare, Close } from '@element-plus/icons-vue'
import TheNavbar from '@/components/TheNavbar.vue'
import { getTreeHoleList, createTreeHolePost, getTreeHoleReplies, createTreeHoleReply } from '@/api/treehole'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const posts = ref([])
const replies = ref([])
const loading = ref(false)
const repliesLoading = ref(false)
const publishing = ref(false)
const replying = ref(false)
const currentPage = ref(1)
const totalPages = ref(1)
const expandedPost = ref(null)
const replyTarget = ref(null)
const replyContent = ref('')

// 拖拽状态
const isDragging = ref(false)
const dragStartX = ref(0)
const dragOffsetX = ref(0)
const isSwiping = ref(false)
const swipeDirection = ref('')

const newPost = ref({
  content: ''
})

const loadPosts = async (page = 1, append = false) => {
  loading.value = true
  try {
    const res = await getTreeHoleList({ page, pageSize: 10 })
    if (res.code === 200) {
      const newPosts = res.data.posts || []
      if (append) {
        posts.value = [...posts.value, ...newPosts]
      } else {
        posts.value = newPosts
      }
      totalPages.value = res.data.totalPages || 1
      currentPage.value = page
    }
  } catch (e) {
    // 错误消息已由 Axios 拦截器处理
  } finally {
    loading.value = false
  }
}

const loadReplies = async (postId) => {
  repliesLoading.value = true
  try {
    const res = await getTreeHoleReplies(postId)
    if (res.code === 200) {
      replies.value = res.data || []
    }
  } catch (e) {
    // 错误消息已由 Axios 拦截器处理
  } finally {
    repliesLoading.value = false
  }
}

const togglePost = async (postId) => {
  if (expandedPost.value === postId) {
    expandedPost.value = null
    replies.value = []
    replyTarget.value = null
    replyContent.value = ''
  } else {
    expandedPost.value = postId
    replyTarget.value = null
    replyContent.value = ''
    await loadReplies(postId)
  }
}

// 获取展开帖子的标题
const getExpandedPostTitle = () => {
  return '树洞详情'
}

// 获取展开帖子的内容
const getExpandedPostContent = () => {
  const post = posts.value.find(p => p.id === expandedPost.value)
  return post ? post.content : ''
}

const handlePublish = async () => {
  const content = newPost.value.content.trim()
  if (!content) return
  publishing.value = true
  try {
    const res = await createTreeHolePost({
      content: content,
      userName: userStore.userInfo.userName
    })
    if (res.code === 200) {
      newPost.value = { content: '' }
      await loadPosts(1)
    }
  } catch (e) {
    // 错误消息已由 Axios 拦截器处理
  } finally {
    publishing.value = false
  }
}

const handleReply = async (postId) => {
  if (!replyContent.value.trim()) return
  replying.value = true
  try {
    const data = {
      content: replyContent.value.trim(),
      userName: userStore.userInfo.userName
    }
    if (replyTarget.value) {
      data.parentReplyId = replyTarget.value.replyId
    }
    const res = await createTreeHoleReply(postId, data)
    if (res.code === 200) {
      replyContent.value = ''
      replyTarget.value = null
      await loadReplies(postId)
    }
  } catch (e) {
    // 错误消息已由 Axios 拦截器处理
  } finally {
    replying.value = false
  }
}

const changePage = (page) => {
  loadPosts(page)
  expandedPost.value = null
  replies.value = []
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return `${date.getMonth() + 1}/${date.getDate()}`
}

// ===== 卡片样式计算 =====
const getCardStyle = (idx) => {
  const styles = [
    // 前面卡片 - 左倾
    {
      transform: 'rotate(-8deg) translateX(-15px) scale(1)',
      zIndex: 3,
      opacity: 1
    },
    // 中间卡片 - 居中
    {
      transform: 'rotate(0deg) translateX(0px) scale(0.97)',
      zIndex: 2,
      opacity: 0.95
    },
    // 后面卡片 - 右倾
    {
      transform: 'rotate(8deg) translateX(15px) scale(0.94)',
      zIndex: 1,
      opacity: 0.9
    }
  ]
  
  // 如果正在拖拽且是第一张卡片,应用拖拽偏移
  if (isDragging.value && idx === 0 && dragOffsetX.value !== 0) {
    const rotate = -8 + (dragOffsetX.value / 15)
    const translateX = -15 + dragOffsetX.value
    return {
      transform: `rotate(${rotate}deg) translateX(${translateX}px) scale(1)`,
      zIndex: 3,
      opacity: Math.max(0.5, 1 - Math.abs(dragOffsetX.value) / 1000)
    }
  }
  
  return styles[idx] || {}
}

// ===== 鼠标拖拽处理 =====
const handleMouseDown = (e) => {
  isDragging.value = false
  dragStartX.value = e.clientX
}

const handleMouseMove = (e) => {
  if (dragStartX.value === 0) return
  
  const diff = e.clientX - dragStartX.value
  if (Math.abs(diff) > 5) {
    isDragging.value = true
    dragOffsetX.value = diff
  }
}

const handleMouseUp = () => {
  if (!isDragging.value) {
    dragStartX.value = 0
    dragOffsetX.value = 0
    return
  }
  
  // 判断是否超过阈值,切换卡片
  if (Math.abs(dragOffsetX.value) > 100) {
    swipeCard(dragOffsetX.value > 0 ? 'right' : 'left')
  } else {
    // 回弹
    dragOffsetX.value = 0
  }
  
  setTimeout(() => {
    isDragging.value = false
    dragStartX.value = 0
  }, 100)
}

// ===== 触摸滑动处理 =====
const handleTouchStart = (e) => {
  dragStartX.value = e.touches[0].clientX
}

const handleTouchMove = (e) => {
  const diff = e.touches[0].clientX - dragStartX.value
  if (Math.abs(diff) > 5) {
    isDragging.value = true
    dragOffsetX.value = diff
  }
}

const handleTouchEnd = () => {
  if (Math.abs(dragOffsetX.value) > 100) {
    swipeCard(dragOffsetX.value > 0 ? 'right' : 'left')
  } else {
    dragOffsetX.value = 0
  }
  
  setTimeout(() => {
    isDragging.value = false
    dragStartX.value = 0
    dragOffsetX.value = 0
  }, 100)
}

// ===== 滑动切换卡片 =====
const swipeCard = (direction) => {
  if (isSwiping.value) return
  if (posts.value.length <= 1) {
    ElMessage.info('没有更多树洞心事啦~')
    return
  }
  
  isSwiping.value = true
  swipeDirection.value = direction
  
  // 添加滑出动画类
  const frontCard = document.querySelector('.card-front')
  if (frontCard) {
    frontCard.style.transition = 'all 0.3s ease-out'
    frontCard.style.transform = `translateX(${direction === 'left' ? '-200%' : '200%'}) rotate(${direction === 'left' ? '-30deg' : '30deg'})`
    frontCard.style.opacity = '0'
  }
  
  // 延迟后将第一张卡片移到末尾（循环）
  setTimeout(() => {
    // 将第一张卡片移到数组末尾，实现循环效果
    const firstPost = posts.value.shift()
    if (firstPost) {
      posts.value.push(firstPost)
    }
    
    // 如果移除了当前展开的帖子，关闭展开区域
    if (expandedPost.value === firstPost?.id) {
      expandedPost.value = null
      replies.value = []
      replyTarget.value = null
      replyContent.value = ''
    }
    
    setTimeout(() => {
      isSwiping.value = false
      swipeDirection.value = ''
    }, 300)
  }, 50)
}

const loadMorePosts = () => {
  if (currentPage.value < totalPages.value) {
    loadPosts(currentPage.value + 1, true)
  } else {
    ElMessage.info('没有更多树洞心事啦~')
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.treehole-page {
  min-height: 100vh;
  background: var(--color-bg);
}

.treehole-container {
  max-width: 680px;
  margin: 0 auto;
  padding: 0 var(--space-md) var(--space-3xl);
  animation: fadeIn var(--transition-slow) both;
}

/* Hero 区域 */
.treehole-hero {
  text-align: center;
  padding: var(--space-3xl) 0 var(--space-xl);
}

.hero-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-sm);
  position: relative;
  display: inline-block;
}

.hero-title::after {
  content: '';
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  width: 40px;
  height: 3px;
  background: var(--color-primary);
  border-radius: 2px;
}

.hero-subtitle {
  font-size: var(--text-sm);
  color: var(--color-text-muted);
  margin: 0;
  letter-spacing: 0.5px;
}

/* 卡片 */
.compose-card,
.post-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  margin-bottom: var(--space-md);
  transition: box-shadow var(--transition-base), border-color var(--transition-fast);
}

.compose-card:hover,
.post-card:hover {
  box-shadow: var(--shadow-md);
}

/* 发帖卡片 */
.compose-card {
  padding: var(--space-xl);
  margin-bottom: var(--space-lg);
}

.compose-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.anon-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-on-primary);
  font-size: var(--text-sm);
  font-weight: var(--font-bold);
}

.compose-label {
  color: var(--color-text-secondary);
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
}

.compose-input {
  width: 100%;
  background: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  padding: var(--space-md) var(--space-lg);
  color: var(--color-text-primary);
  font-size: var(--text-base);
  outline: none;
  transition: all var(--transition-fast);
  resize: none;
  font-family: inherit;
  box-sizing: border-box;
}

.compose-input::placeholder {
  color: var(--color-text-muted);
}

.compose-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-light);
}

.compose-title {
  margin-bottom: var(--space-md);
}

.compose-textarea {
  line-height: 1.6;
}

.compose-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: var(--space-md);
}

.char-count {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.btn-publish {
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 10px 24px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: background var(--transition-fast), transform var(--transition-fast), box-shadow var(--transition-fast);
}

.btn-publish:hover:not(:disabled) {
  background: var(--color-primary-dark);
  box-shadow: var(--shadow-glow);
}

.btn-publish:active:not(:disabled) {
  transform: scale(0.97);
}

.btn-publish:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 帖子列表 - 3D堆叠 */
.posts-stack {
  position: relative;
  min-height: 500px;
  margin-top: var(--space-xl);
}

/* ===== 3D卡片堆叠容器 ===== */
.card-stack-container {
  position: relative;
  height: 450px;
  perspective: 1000px;
}

.stack-card {
  position: absolute;
  left: 50%;
  top: 0;
  width: 350px;
  height: 450px;
  margin-left: -175px;
  border-radius: var(--radius-2xl);
  border: 2px solid var(--color-border-strong);
  background: var(--color-bg-card);
  backdrop-filter: blur(10px);
  box-shadow: var(--shadow-xl);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  user-select: none;
  transform-origin: center bottom;
}

.stack-card.card-dragging {
  cursor: grabbing;
  transition: none;
}

/* 滑出动画 */
.stack-card.card-swiping-left {
  animation: swipeLeft 0.3s ease-out forwards;
}

.stack-card.card-swiping-right {
  animation: swipeRight 0.3s ease-out forwards;
}

@keyframes swipeLeft {
  to {
    transform: translateX(-200%) rotate(-30deg);
    opacity: 0;
  }
}

@keyframes swipeRight {
  to {
    transform: translateX(200%) rotate(30deg);
    opacity: 0;
  }
}

[data-theme="dark"] .stack-card {
  background: rgba(17, 17, 19, 0.8);
  border-color: rgba(255, 255, 255, 0.1);
}

.stack-card-inner {
  padding: var(--space-xl);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.stack-card-inner {
  padding: var(--space-xl);
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.card-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.anon-avatar-lg {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-on-primary);
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  border: 2px solid var(--color-border-strong);
}

.card-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.card-title {
  font-size: var(--text-xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-md);
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

[data-theme="dark"] .card-title {
  color: #f0f4fa;
}

.card-content {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  line-height: 1.7;
  margin: 0 0 var(--space-lg);
  flex: 1;
  display: -webkit-box;
  -webkit-line-clamp: 6;
  -webkit-box-orient: vertical;
  overflow: hidden;
  white-space: pre-wrap;
  word-break: break-word;
}

.card-stats {
  display: flex;
  gap: var(--space-xl);
  padding-top: var(--space-md);
  border-top: 1px solid var(--color-border-light);
}

.stat {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--text-sm);
  color: var(--color-text-muted);
}

.stat .el-icon {
  font-size: 16px;
}

/* 加载更多按钮 */
.load-more-hint {
  text-align: center;
  margin-top: var(--space-xl);
}

.btn-load-more {
  background: transparent;
  border: 2px solid var(--color-primary);
  color: var(--color-primary);
  border-radius: var(--radius-full);
  padding: 12px 32px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-load-more:hover {
  background: var(--color-primary);
  color: var(--color-on-primary);
  box-shadow: var(--shadow-glow);
}

/* ===== 展开的帖子区域 ===== */
.expanded-post-section {
  margin-top: var(--space-xl);
  background: var(--color-bg-card);
  border: 2px solid var(--color-border-strong);
  border-radius: var(--radius-2xl);
  padding: var(--space-xl);
  animation: slideDown 0.3s ease;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.expanded-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-lg);
  padding-bottom: var(--space-md);
  border-bottom: 2px solid var(--color-border);
}

.expanded-header h3 {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
}

.expanded-post-content {
  padding: var(--space-lg) 0;
  margin-bottom: var(--space-lg);
  border-bottom: 2px solid var(--color-border);
}

.expanded-post-content p {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
  margin: 0;
}

.btn-close {
  background: none;
  border: none;
  color: var(--color-text-muted);
  cursor: pointer;
  padding: 8px;
  border-radius: var(--radius-md);
  transition: all var(--transition-fast);
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-close:hover {
  background: var(--color-surface-2);
  color: var(--color-text-primary);
}

.replies-list {
  max-height: 400px;
  overflow-y: auto;
  margin-bottom: var(--space-lg);
}

.reply-item {
  display: flex;
  gap: var(--space-md);
  padding: var(--space-md) 0;
  border-bottom: 1px solid var(--color-border-light);
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-on-primary);
  font-size: var(--text-sm);
  font-weight: var(--font-bold);
  flex-shrink: 0;
}

.reply-body {
  flex: 1;
}

.reply-content {
  font-size: var(--text-base);
  color: var(--color-text-primary);
  line-height: 1.6;
  margin-bottom: 6px;
  white-space: pre-wrap;
  word-break: break-word;
}

.reply-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.reply-input-area {
  border-top: 2px solid var(--color-border);
  padding-top: var(--space-lg);
}

/* ===== 详情对话框样式 ===== */
.detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

.detail-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.detail-body {
  margin-bottom: var(--space-lg);
}

.detail-text {
  font-size: var(--text-base);
  color: var(--color-text-primary);
  line-height: 1.8;
  white-space: pre-wrap;
  word-break: break-word;
}

.detail-stats {
  display: flex;
  gap: var(--space-xl);
  padding: var(--space-md) 0;
  border-top: 1px solid var(--color-border-light);
  border-bottom: 1px solid var(--color-border-light);
  margin-bottom: var(--space-lg);
}

.detail-replies {
  margin-bottom: var(--space-lg);
}

.replies-title {
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
  margin-bottom: var(--space-md);
}

.reply-item-simple {
  padding: var(--space-md) 0;
  border-bottom: 1px solid var(--color-border-light);
}

.reply-item-simple:last-child {
  border-bottom: none;
}

.reply-avatar-sm {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-on-primary);
  font-size: 10px;
  font-weight: var(--font-bold);
  flex-shrink: 0;
}

.reply-content-simple {
  font-size: var(--text-sm);
  color: var(--color-text-primary);
  line-height: 1.6;
  margin-top: 6px;
  padding-left: 34px;
  white-space: pre-wrap;
  word-break: break-word;
}

.post-header {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
  cursor: pointer;
}

.post-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-on-primary);
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  flex-shrink: 0;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.post-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.post-body {
  cursor: pointer;
  margin-bottom: var(--space-md);
}

.post-title {
  font-size: var(--text-md);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-sm);
  line-height: 1.4;
}

.post-content {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  line-height: 1.7;
  margin: 0;
  white-space: pre-wrap;
  word-break: break-word;
}

.content-clamp {
  display: -webkit-box;
  -webkit-line-clamp: 4;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-stats {
  display: flex;
  gap: var(--space-xl);
  padding-top: var(--space-md);
  border-top: 1px solid var(--color-border-light);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--text-sm);
  color: var(--color-text-muted);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.stat-item:hover {
  color: var(--color-text-primary);
}

.stat-item .el-icon {
  font-size: 16px;
}

.stat-liked {
  color: var(--color-amber) !important;
}

/* 回复区域 */
.reply-section {
  margin-top: var(--space-lg);
}

.reply-divider {
  height: 1px;
  background: var(--color-border-light);
  margin-bottom: var(--space-lg);
}

.replies-list {
  min-height: 60px;
}

.empty-replies {
  text-align: center;
  padding: var(--space-xl) 0;
  color: var(--color-text-muted);
  font-size: var(--text-sm);
}

.reply-item {
  padding: var(--space-md) 0;
  border-bottom: 1px solid var(--color-border-light);
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 6px;
}

.reply-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--color-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-on-primary);
  font-size: 11px;
  font-weight: var(--font-bold);
  flex-shrink: 0;
}

.reply-avatar-sm {
  width: 24px;
  height: 24px;
  font-size: 10px;
}

.reply-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.reply-content {
  font-size: var(--text-base);
  color: var(--color-text-primary);
  line-height: 1.6;
  padding-left: 38px;
  white-space: pre-wrap;
  word-break: break-word;
}

.reply-actions {
  padding-left: 38px;
  margin-top: 4px;
}

.reply-action {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.reply-action:hover {
  color: var(--color-primary);
}

.reply-children {
  padding-left: var(--space-xl);
  margin-top: 4px;
  border-left: 2px solid var(--color-border);
}

.reply-child .reply-content,
.reply-grandchild .reply-content {
  padding-left: 34px;
}

.reply-child .reply-actions,
.reply-grandchild .reply-actions {
  padding-left: 34px;
}

/* 回复输入 */
.reply-compose {
  margin-top: var(--space-lg);
  padding-top: var(--space-md);
  border-top: 1px solid var(--color-border-light);
}

.reply-target-hint {
  font-size: var(--text-xs);
  color: var(--color-primary);
  margin-bottom: var(--space-sm);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.cancel-reply {
  color: var(--color-text-muted);
  cursor: pointer;
  font-size: var(--text-xs);
}

.cancel-reply:hover {
  color: var(--color-text-primary);
}

.reply-input-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.reply-input {
  flex: 1;
  background: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-full);
  padding: 8px var(--space-lg);
  color: var(--color-text-primary);
  font-size: var(--text-sm);
  outline: none;
  transition: all var(--transition-fast);
}

.reply-input::placeholder {
  color: var(--color-text-muted);
}

.reply-input:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-light);
}

.btn-reply {
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  min-height: 40px;
  padding: 8px 20px;
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: background var(--transition-fast), box-shadow var(--transition-fast);
  white-space: nowrap;
}

.btn-reply:hover:not(:disabled) {
  background: var(--color-primary-dark);
  box-shadow: var(--shadow-glow);
}

.btn-reply:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 响应式 */
@media (max-width: 767px) {
  .treehole-container {
    padding: 0 var(--space-md) var(--space-xl);
  }

  .treehole-hero {
    padding: var(--space-xl) 0 var(--space-lg);
  }

  .hero-title {
    font-size: var(--text-2xl);
  }

  .compose-card {
    padding: var(--space-lg);
  }

  /* 3D卡片堆叠 - 移动端缩小 */
  .card-stack-container {
    height: 400px;
  }

  .stack-card {
    width: 300px;
    height: 400px;
    margin-left: -150px;
  }

  .anon-avatar-lg {
    width: 40px;
    height: 40px;
    font-size: var(--text-base);
  }

  .card-title {
    font-size: var(--text-lg);
  }

  .card-content {
    -webkit-line-clamp: 5;
  }
}
</style>
