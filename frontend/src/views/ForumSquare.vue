<template>
  <div class="forum-square-container">
    <TheNavbar activeLink="home" :showLogout="true" />

    <!-- Hero 区域 -->
    <section class="hero-section">
      <div class="hero-glow hero-glow-1"></div>
      <div class="hero-glow hero-glow-2"></div>
      <div class="hero-content">
        <h1 class="hero-title">
          <span class="hero-welcome">欢迎回来，</span>
          <span class="hero-name">{{ userStore.userInfo.userName }}</span>
        </h1>
        <p class="hero-subtitle">升达学子的数字社区 — 分享生活、交流学习、发现精彩</p>
        <div class="hero-stats">
          <div class="hero-stat">
            <span class="hero-stat-num">{{ forumStats.totalPosts }}</span>
            <span class="hero-stat-label">帖子</span>
          </div>
          <div class="hero-stat-divider"></div>
          <div class="hero-stat">
            <span class="hero-stat-num">{{ forumStats.totalUsers }}</span>
            <span class="hero-stat-label">用户</span>
          </div>
          <div class="hero-stat-divider"></div>
          <div class="hero-stat">
            <span class="hero-stat-num hero-stat-accent">+{{ forumStats.todayPosts }}</span>
            <span class="hero-stat-label">今日新增</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 主内容 - Bento Grid 布局 -->
    <div class="main-content">
      <div class="bento-grid">
        <!-- Bento Item 1: 帖子流 (主内容区,占据2列3行) -->
        <div class="bento-item bento-post-feed">
          <!-- 发帖 + 搜索 + 分类 -->
          <div class="feed-header-compact">
            <div class="header-top-row">
              <button class="btn-post" @click="showCreateDialog = true">
                <el-icon><Edit /></el-icon>
                <span>发布新帖</span>
              </button>

              <div class="search-box">
                <el-icon class="search-icon"><Search /></el-icon>
                <input
                  v-model="searchKeyword"
                  type="text"
                  placeholder="搜索帖子..."
                  @keyup.enter="handleSearch"
                  @input="debouncedSearch"
                />
                <button v-if="isSearching" class="btn-clear-search" @click="clearSearch">
                  <el-icon><Close /></el-icon>
                </button>
              </div>
            </div>

            <div class="category-tabs">
              <button
                class="tab"
                :class="{ active: currentCategory === '' }"
                @click="changeCategory('')"
              >全部</button>
              <button
                v-for="cat in categories"
                :key="cat.name"
                class="tab"
                :class="[{ active: currentCategory === cat.name }, 'tab-' + cat.color]"
                @click="changeCategory(cat.name)"
              >
                <span class="tab-dot" :class="'dot-' + cat.color"></span>
                {{ cat.name }}
              </button>
            </div>
          </div>

          <div class="feed-header-mini">
            <h2 class="section-title">
              <el-icon><Document /></el-icon>
              <span>{{ isSearching ? '搜索结果' : '最新帖子' }}</span>
              <span v-if="totalPosts > 0" class="post-count">({{ totalPosts }})</span>
            </h2>
          </div>

          <!-- 帖子列表 -->
          <div class="post-list" v-loading="loading">
            <div v-if="posts.length === 0 && !loading" class="empty-state">
              <div class="empty-icon-wrap">
                <el-icon :size="48"><Document /></el-icon>
              </div>
              <p class="empty-text">暂无帖子，快来发布第一篇吧</p>
              <button class="btn-primary" @click="showCreateDialog = true">立即发帖</button>
            </div>

            <article
              v-for="(post, idx) in posts"
              :key="post.postId"
              class="post-card"
              :class="getCategoryClass(post.category)"
              :style="{ animationDelay: (idx * 50) + 'ms' }"
              tabindex="0"
              @click="viewPostDetail(post.postId)"
              @keydown.enter="viewPostDetail(post.postId)"
              @mouseenter="hoveredPostId = post.postId"
              @mouseleave="hoveredPostId = null"
            >
              <div class="post-left-bar"></div>
              <div class="post-body">
                <div class="post-meta">
                  <span class="post-tag" :class="getTagClass(post.category)">
                    {{ post.category }}
                  </span>
                  <span class="post-time">{{ formatTime(post.createTime) }}</span>
                </div>
                <h3 class="post-title">
                  <span v-if="post.isPinned === 1" class="badge badge-pin">置顶</span>
                  <span v-if="post.isFeatured === 1" class="badge badge-featured">精华</span>
                  {{ post.postTitle }}
                </h3>
                <p class="post-summary">{{ post.postSummary || post.postContent?.substring(0, 120) }}</p>
                <div class="post-footer">
                  <div class="post-author">
                    <template v-if="post.isAnonymous === 1">
                      <div class="avatar avatar-anon">匿</div>
                      <span>匿名用户</span>
                    </template>
                    <template v-else>
                      <div class="avatar" :class="getAvatarClass(post.category)">
                        {{ post.userName?.[0] || 'U' }}
                      </div>
                      <span>{{ post.userName }}</span>
                    </template>
                  </div>
                  <div class="post-stats">
                    <span class="stat-item"><el-icon><ChatDotRound /></el-icon> {{ post.replyCount || 0 }}</span>
                    <span class="stat-item"><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
                    <span class="stat-item"><el-icon><View /></el-icon> {{ post.viewCount || 0 }}</span>
                  </div>
                </div>

                <!-- 内联操作栏 (悬浮显示) -->
                <transition name="inline-actions">
                  <div v-if="hoveredPostId === post.postId" class="inline-actions" @click.stop>
                    <button class="action-btn" @click="handleLike(post)" :class="{ liked: isPostLiked(post.postId) }">
                      <el-icon><Star /></el-icon>
                      <span>{{ post.likeCount || 0 }}</span>
                    </button>
                    <button class="action-btn" @click="showQuickReply = post.postId">
                      <el-icon><ChatDotRound /></el-icon>
                      <span>{{ post.replyCount || 0 }}</span>
                    </button>
                    <button class="action-btn" @click="handleBookmark(post)">
                      <el-icon><Collection /></el-icon>
                    </button>
                    <button class="action-btn" @click="handleShare(post)">
                      <el-icon><Share /></el-icon>
                    </button>
                  </div>
                </transition>

                <!-- 快速回复框 -->
                <transition name="quick-reply">
                  <div v-if="showQuickReply === post.postId" class="quick-reply-box" @click.stop>
                    <el-input
                      v-model="quickReplyContent"
                      type="textarea"
                      :rows="2"
                      placeholder="写下你的回复..."
                      maxlength="500"
                    />
                    <div class="quick-reply-actions">
                      <el-button size="small" @click="showQuickReply = null">取消</el-button>
                      <el-button size="small" type="primary" @click="submitQuickReply(post.postId)" :loading="replying">
                        发送
                      </el-button>
                    </div>
                  </div>
                </transition>
              </div>
            </article>
          </div>

          <PaginationBar
            :current-page="currentPage"
            :total-pages="totalPages"
            @change="changePage"
          />
        </div>

        <!-- Bento Item 2: 用户信息卡 -->
        <div class="bento-item bento-user-card">
          <div class="user-card">
            <div class="user-avatar-ring">
              <div class="user-avatar">
                <span class="avatar-letter">{{ userStore.userInfo.userName?.[0]?.toUpperCase() || 'U' }}</span>
              </div>
            </div>
            <div class="user-name">{{ userStore.userInfo.userName }}</div>
            <div class="user-bio">{{ userBio || '这个人很懒，什么都没写~' }}</div>
            <div class="user-stats-row">
              <div class="user-stat">
                <span class="user-stat-num">{{ userStats.postCount }}</span>
                <span class="user-stat-label">帖子</span>
              </div>
              <div class="user-stat">
                <span class="user-stat-num">{{ userStats.replyCount }}</span>
                <span class="user-stat-label">回复</span>
              </div>
              <div class="user-stat">
                <span class="user-stat-num">{{ userStats.likeCount }}</span>
                <span class="user-stat-label">获赞</span>
              </div>
            </div>
          </div>
        </div>

        <!-- Bento Item 3: 热门话题 + 论坛统计（合并） -->
        <div class="bento-item bento-compact-row">
          <div class="compact-two-col">
            <div class="compact-col">
              <div class="card-header">
                <el-icon class="header-icon"><TrendCharts /></el-icon>
                <span>热门话题</span>
              </div>
              <div class="topic-list">
                <div class="topic-item" v-for="(topic, idx) in hotTopics" :key="idx" @click="viewPostDetail(topic.postId)">
                  <span class="topic-rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
                  <span class="topic-text">{{ topic.postTitle }}</span>
                </div>
                <div v-if="hotTopics.length === 0" class="empty-hint">暂无帖子</div>
              </div>
            </div>
            <div class="compact-divider"></div>
            <div class="compact-col">
              <div class="card-header">
                <el-icon class="header-icon"><DataAnalysis /></el-icon>
                <span>论坛统计</span>
              </div>
              <div class="stats-inline">
                <div class="stat-pill">
                  <span class="stat-pill-num">{{ forumStats.totalPosts }}</span>
                  <span class="stat-pill-label">总帖子</span>
                </div>
                <div class="stat-pill stat-pill-accent">
                  <span class="stat-pill-num">{{ forumStats.todayPosts }}</span>
                  <span class="stat-pill-label">今日新增</span>
                </div>
                <div class="stat-pill">
                  <span class="stat-pill-num">{{ forumStats.totalUsers }}</span>
                  <span class="stat-pill-label">注册用户</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- Bento Item 5: 活跃用户 -->
        <div class="bento-item bento-active-users">
          <div class="card-header">
            <el-icon class="header-icon"><User /></el-icon>
            <span>活跃用户</span>
          </div>
          <div class="active-user-list">
            <div class="active-user" v-for="user in activeUsers" :key="user.userName" @click="router.push('/profile/' + user.userName)">
              <div class="au-avatar" :style="{ background: user.color }">
                {{ user.userName?.[0] || 'U' }}
              </div>
              <div class="au-info">
                <span class="au-name">{{ user.userName }}</span>
                <span class="au-posts">{{ user.postCount }} 篇帖子</span>
              </div>
            </div>
            <div v-if="activeUsers.length === 0" class="empty-hint">暂无数据</div>
          </div>
        </div>
      </div>

      <!-- 平板端侧边栏 fallback -->
      <div class="tablet-sidebar">
        <div class="tablet-card" v-if="hotTopics.length > 0">
          <div class="card-header">
            <el-icon class="header-icon"><TrendCharts /></el-icon>
            <span>热门话题</span>
          </div>
          <div class="tablet-topic-list">
            <div class="topic-item" v-for="(topic, idx) in hotTopics.slice(0, 5)" :key="idx" @click="viewPostDetail(topic.postId)">
              <span class="topic-rank" :class="'rank-' + (idx + 1)">{{ idx + 1 }}</span>
              <span class="topic-text">{{ topic.postTitle }}</span>
            </div>
          </div>
        </div>
        <div class="tablet-card" v-if="forumStats.totalPosts > 0">
          <div class="card-header">
            <el-icon class="header-icon"><DataAnalysis /></el-icon>
            <span>论坛统计</span>
          </div>
          <div class="stats-inline">
            <div class="stat-pill">
              <span class="stat-pill-num">{{ forumStats.totalPosts }}</span>
              <span class="stat-pill-label">总帖子</span>
            </div>
            <div class="stat-pill stat-pill-accent">
              <span class="stat-pill-num">{{ forumStats.todayPosts }}</span>
              <span class="stat-pill-label">今日新增</span>
            </div>
            <div class="stat-pill">
              <span class="stat-pill-num">{{ forumStats.totalUsers }}</span>
              <span class="stat-pill-label">注册用户</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 发帖对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="发布新帖子"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form :model="postForm" :rules="postRules" ref="postFormRef" label-width="80px">
        <el-form-item label="标题" prop="postTitle">
          <el-input v-model="postForm.postTitle" placeholder="请输入帖子标题" maxlength="200" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="postForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="学习" value="学习" />
            <el-option label="生活" value="生活" />
            <el-option label="技术" value="技术" />
            <el-option label="二手" value="二手" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="postForm.isAnonymous">匿名发帖</el-checkbox>
        </el-form-item>
        <el-form-item label="内容" prop="postContent">
          <el-input
            v-model="postForm.postContent"
            type="textarea"
            :rows="8"
            placeholder="请输入帖子内容"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="图片">
          <ImageUploader v-model="postForm.tieImage" :multiple="true" :limit="9" placeholder="添加图片" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showCreateDialog = false">取消</el-button>
          <el-button type="primary" @click="handleSubmitPost" :loading="submitting">
            发布
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Close, Document, ChatDotRound, Star, View, TrendCharts, User, DataAnalysis, Edit, Collection, Share } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPostList, createPost, searchPosts, getHotPosts } from '@/api/post'
import { getUserStats, getUserProfile } from '@/api/user'
import TheNavbar from '@/components/TheNavbar.vue'
import PaginationBar from '@/components/PaginationBar.vue'
import ImageUploader from '@/components/ImageUploader.vue'
import { getActiveUsers, getStats } from '@/api/admin'
import { formatTime, getCategoryClass, getTagClass, getAvatarClass } from '@/utils/format'

const debounce = (fn, delay) => {
  let timer = null
  return function (...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => fn.apply(this, args), delay)
  }
}

const router = useRouter()
const userStore = useUserStore()

const categories = [
  { name: '学习', color: 'blue' },
  { name: '生活', color: 'jade' },
  { name: '技术', color: 'rose' },
  { name: '二手', color: 'amber' }
]

const posts = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)
const totalPosts = ref(0)
const currentCategory = ref('')

const userStats = ref({ postCount: 0, replyCount: 0, likeCount: 0 })
const forumStats = ref({ totalUsers: 0, totalPosts: 0, totalReplies: 0, todayPosts: 0 })
const userBio = ref('')

const searchKeyword = ref('')
const isSearching = ref(false)

const debouncedSearch = debounce(() => {
  handleSearch()
}, 300)

const showCreateDialog = ref(false)
const submitting = ref(false)
const postFormRef = ref(null)
const postForm = ref({
  postTitle: '',
  category: '',
  postContent: '',
  isAnonymous: false,
  tieImage: ''
})

const postRules = {
  postTitle: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 5, max: 200, message: '长度在 5 到 200 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  postContent: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, max: 5000, message: '长度在 10 到 5000 个字符', trigger: 'blur' }
  ]
}

const hotTopics = ref([])
const activeUsers = ref([])

// 内联交互状态
const hoveredPostId = ref(null)
const showQuickReply = ref(null)
const quickReplyContent = ref('')
const replying = ref(false)
const likedPosts = ref(new Set())

const loadPosts = async () => {
  loading.value = true
  try {
    const res = await getPostList({
      category: currentCategory.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      posts.value = res.data.posts || []
      totalPages.value = res.data.totalPages || 0
      totalPosts.value = res.data.total || 0
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载帖子列表失败')
  } finally {
    loading.value = false
  }
}

const changeCategory = (category) => {
  currentCategory.value = category
  currentPage.value = 1
  if (isSearching.value) {
    clearSearch()
  } else {
    loadPosts()
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  loading.value = true
  isSearching.value = true
  try {
    const res = await searchPosts({
      keyword: searchKeyword.value.trim(),
      category: currentCategory.value || undefined,
      page: 1,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      posts.value = res.data.posts || []
      totalPages.value = res.data.totalPages || 0
      totalPosts.value = res.data.total || 0
      currentPage.value = 1
      if (posts.value.length === 0) {
        ElMessage.info('未找到相关帖子')
      } else {
        ElMessage.success(`找到 ${totalPosts.value} 条结果`)
      }
    } else {
      ElMessage.error(res.message || '搜索失败')
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const clearSearch = () => {
  searchKeyword.value = ''
  isSearching.value = false
  currentPage.value = 1
  loadPosts()
}

const changePage = (page) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadPosts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const viewPostDetail = (postId) => {
  router.push(`/forum/post/${postId}`)
}

const handleSubmitPost = async () => {
  if (!postFormRef.value) return
  await postFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const postData = { ...postForm.value, userName: userStore.userInfo.userName }
      const res = await createPost(postData)
      if (res.code === 200) {
        ElMessage.success('发帖成功')
        showCreateDialog.value = false
        postForm.value = { postTitle: '', category: '', postContent: '', isAnonymous: false }
        loadPosts()
      } else {
        ElMessage.error(res.message || '发帖失败')
      }
    } catch (error) {
      ElMessage.error('发帖失败')
    } finally {
      submitting.value = false
    }
  })
}

const loadUserBio = async () => {
  try {
    const res = await getUserProfile(userStore.userInfo.userName)
    if (res.code === 200) userBio.value = res.data.userBio || ''
  } catch (error) {}
}

const loadUserStats = async () => {
  try {
    const res = await getUserStats(userStore.userInfo.userName)
    if (res.code === 200) userStats.value = res.data
  } catch (error) {}
}

const loadForumStats = async () => {
  try {
    const res = await getStats()
    if (res.code === 200) forumStats.value = res.data
  } catch (error) {}
}

const loadActiveUsers = async () => {
  try {
    const res = await getActiveUsers()
    if (res.code === 200) activeUsers.value = res.data || []
  } catch (error) {}
}

const loadHotTopics = async () => {
  try {
    const res = await getHotPosts(5)
    if (res.code === 200) {
      hotTopics.value = (res.data || []).map(p => ({ postId: p.postId, postTitle: p.postTitle }))
    }
  } catch (error) {}
}

// ========== 内联交互方法 ==========

// 点赞
const handleLike = async (post) => {
  // TODO: 调用点赞 API
  if (likedPosts.value.has(post.postId)) {
    likedPosts.value.delete(post.postId)
    post.likeCount = Math.max(0, (post.likeCount || 0) - 1)
    ElMessage.info('已取消点赞')
  } else {
    likedPosts.value.add(post.postId)
    post.likeCount = (post.likeCount || 0) + 1
    ElMessage.success('点赞成功 ❤️')
  }
}

const isPostLiked = (postId) => {
  return likedPosts.value.has(postId)
}

// 收藏
const handleBookmark = async (post) => {
  // TODO: 调用收藏 API
  ElMessage.success('已添加到收藏')
}

// 分享
const handleShare = async (post) => {
  const url = `${window.location.origin}/forum/post/${post.postId}`
  try {
    await navigator.clipboard.writeText(url)
    ElMessage.success('链接已复制到剪贴板')
  } catch (error) {
    ElMessage.error('复制失败，请手动复制')
  }
}

// 快速回复
const submitQuickReply = async (postId) => {
  if (!quickReplyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  replying.value = true
  try {
    // TODO: 调用回复 API
    // await createReply({ postId, content: quickReplyContent.value })
    
    // 模拟成功
    await new Promise(resolve => setTimeout(resolve, 500))
    
    ElMessage.success('回复成功')
    showQuickReply.value = null
    quickReplyContent.value = ''
    
    // 更新帖子回复数
    const post = posts.value.find(p => p.postId === postId)
    if (post) {
      post.replyCount = (post.replyCount || 0) + 1
    }
  } catch (error) {
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

onMounted(() => {
  loadPosts()
  Promise.allSettled([
    loadUserBio(),
    loadUserStats(),
    loadForumStats(),
    loadActiveUsers(),
    loadHotTopics()
  ])
})
</script>

<style scoped>
.forum-square-container {
  min-height: 100vh;
  background: var(--color-canvas);
}

/* ========= Hero 区域 ========= */
.hero-section {
  position: relative;
  padding: var(--space-3xl) var(--space-2xl) var(--space-2xl);
  max-width: var(--content-max-width);
  margin: 0 auto;
  overflow: hidden;
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  pointer-events: none;
}

.hero-glow-1 {
  width: 400px;
  height: 400px;
  background: var(--color-primary);
  opacity: 0.08;
  top: -200px;
  right: -100px;
}

.hero-glow-2 {
  width: 300px;
  height: 300px;
  background: var(--color-blue);
  opacity: 0.06;
  bottom: -150px;
  left: -50px;
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-title {
  font-size: var(--text-4xl);
  font-weight: var(--font-extrabold);
  letter-spacing: -1.5px;
  line-height: 1.15;
  margin-bottom: var(--space-sm);
}

.hero-welcome {
  color: var(--color-text-secondary);
  font-weight: var(--font-medium);
}

.hero-name {
  color: var(--color-text-primary);
}

.hero-subtitle {
  font-size: var(--text-md);
  color: var(--color-text-muted);
  margin-bottom: var(--space-lg);
}

.hero-stats {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
}

.hero-stat {
  display: flex;
  flex-direction: column;
}

.hero-stat-num {
  font-size: var(--text-2xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
}

.hero-stat-accent {
  color: var(--color-jade);
}

.hero-stat-label {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  font-weight: var(--font-medium);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.hero-stat-divider {
  width: 1px;
  height: 32px;
  background: var(--color-border);
}

/* ========= Bento Grid 布局 ========= */
.main-content {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: 0 var(--space-2xl) var(--space-3xl);
}

.bento-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  grid-template-rows: auto auto auto;
  gap: var(--space-lg);
  margin-top: var(--space-xl);
}

/* Bento Item 基础样式 */
.bento-item {
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: var(--space-lg);
  overflow: hidden;
  transition: all var(--transition-base);
  box-shadow: var(--shadow-xs);
}

.bento-item:hover {
  border-color: var(--color-border-strong);
  box-shadow: var(--shadow-md);
}

/* 各卡片独立悬浮效果 */
.bento-post-feed:hover {
  box-shadow: var(--shadow-lg);
}

.bento-user-card:hover {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 1px var(--color-primary-light), var(--shadow-md);
}

.bento-compact-row:hover {
  border-color: var(--color-amber);
  box-shadow: 0 0 0 1px var(--tag-amber-bg), var(--shadow-md);
}

.bento-active-users:hover {
  border-color: var(--color-purple);
  box-shadow: 0 0 0 1px var(--tag-purple-bg), var(--shadow-md);
}

/* Bento Item 1: 帖子流 (占据左侧全部) */
.bento-post-feed {
  grid-column: span 1;
  grid-row: span 3; /* 占据3行高度 */
  display: flex;
  flex-direction: column;
}

.feed-header-compact {
  margin-bottom: var(--space-lg);
  padding-bottom: var(--space-md);
  border-bottom: 1px solid var(--color-border-light);
}

.header-top-row {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
}

.feed-header-mini {
  margin-bottom: var(--space-md);
}

.section-title {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  letter-spacing: -0.3px;
}

.section-title .el-icon {
  font-size: 20px;
  color: var(--color-primary);
}

.post-count {
  font-size: var(--text-sm);
  font-weight: var(--font-normal);
  color: var(--color-text-muted);
}

/* Bento Item 2: 用户卡片 */
.bento-user-card {
  grid-column: span 1;
  grid-row: span 1;
  border-left: 3px solid var(--color-primary);
}

/* Bento Item 3: 热门话题 + 统计（合并行） */
.bento-compact-row {
  grid-column: span 1;
  grid-row: span 1;
  border-left: 3px solid var(--color-amber);
  padding: var(--space-md) var(--space-lg);
}

.compact-two-col {
  display: grid;
  grid-template-columns: 1fr auto 1fr;
  gap: 0;
  align-items: start;
}

.compact-divider {
  width: 1px;
  align-self: stretch;
  background: var(--color-border);
  margin: 0 var(--space-lg);
}

.compact-col {
  min-width: 0;
}

.compact-col .card-header {
  margin-bottom: var(--space-sm);
}

/* 统计内联样式 */
.stats-inline {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.stat-pill {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 8px 12px;
  background: var(--color-surface-2);
  border-radius: var(--radius-md);
  transition: background var(--transition-fast);
}

.stat-pill:hover {
  background: var(--color-surface-3);
}

.stat-pill-accent {
  background: var(--color-primary-light);
}

.stat-pill-num {
  font-size: var(--text-lg);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.3px;
}

.stat-pill-accent .stat-pill-num {
  color: var(--color-primary);
}

.stat-pill-label {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

/* Bento Item 4: 活跃用户 */
.bento-active-users {
  grid-column: span 1;
  grid-row: span 1;
  border-left: 3px solid var(--color-purple);
}

/* 增强视觉层次 - 主内容区突出 */
.bento-post-feed {
  background: var(--color-surface-1);
  border: 1px solid var(--color-border-strong);
  box-shadow: var(--shadow-md);
}

/* ========= Feed Header ========= */
.btn-post {
  display: flex;
  align-items: center;
  gap: 6px;
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 9px 20px;
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
  flex-shrink: 0;
  white-space: nowrap;
}

.btn-post:hover {
  background: var(--color-primary-hover);
  box-shadow: var(--shadow-glow);
}

.search-box {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-full);
  padding: 0 14px;
  transition: border-color var(--transition-fast);
}

.search-box:focus-within {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-light);
}

.search-icon {
  color: var(--color-text-muted);
  font-size: 16px;
  flex-shrink: 0;
}

.search-box input {
  flex: 1;
  padding: 9px 0;
  border: none;
  font-size: var(--text-sm);
  color: var(--color-text-primary);
  background: transparent;
  outline: none;
}

.search-box input::placeholder {
  color: var(--color-text-placeholder);
}

.btn-clear-search {
  background: transparent;
  border: none;
  color: var(--color-text-muted);
  cursor: pointer;
  font-size: 16px;
  padding: 2px;
  display: flex;
  transition: color var(--transition-fast);
}

.btn-clear-search:hover {
  color: var(--color-text-secondary);
}

.category-tabs {
  display: flex;
  gap: var(--gap-tab);
  flex-wrap: wrap;
}

.tab {
  display: flex;
  align-items: center;
  gap: 5px;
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

.tab-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-blue { background: var(--color-blue); }
.dot-jade { background: var(--color-jade); }
.dot-rose { background: var(--color-rose); }
.dot-amber { background: var(--color-amber); }

/* ========= 帖子列表 ========= */
.post-list {
  display: flex;
  flex-direction: column;
  gap: var(--gap-card);
  min-height: 400px;
}

.empty-text {
  margin-bottom: var(--space-lg);
}

/* ========= 帖子卡片 ========= */
.post-card {
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  display: flex;
  cursor: pointer;
  animation: slideUp var(--transition-slow) both;
  transition: border-color var(--transition-base), box-shadow var(--transition-base), transform var(--transition-base);
  position: relative;
}

.post-card:hover {
  border-color: var(--color-border-strong);
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.post-card:focus-visible {
  outline: none;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-light);
}

.post-left-bar {
  width: 3px;
  flex-shrink: 0;
}

.post-body {
  flex: 1;
  padding: var(--space-md) var(--space-lg);
}

.post-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.post-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.post-title {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  letter-spacing: -0.3px;
  margin: 0 0 var(--space-sm);
  line-height: 1.35;
}

.post-summary {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  line-height: 1.55;
  margin: 0 0 var(--space-sm);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.post-author {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
}

.avatar {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  flex-shrink: 0;
}

.badge-pin {
  display: inline-block;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-primary);
  background: var(--color-primary-light);
  padding: 1px 7px;
  border-radius: var(--radius-xs);
  margin-right: 6px;
}

.badge-featured {
  display: inline-block;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-amber);
  background: var(--tag-amber-bg);
  padding: 1px 7px;
  border-radius: var(--radius-xs);
  margin-right: 6px;
}

.post-stats {
  display: flex;
  gap: var(--space-md);
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 3px;
  transition: color var(--transition-fast);
}

.stat-item:hover {
  color: var(--color-text-secondary);
}

/* ========= 内联操作栏 ========= */
.inline-actions {
  display: flex;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-border-light);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: transparent;
  border: none;
  border-radius: var(--radius-full);
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.action-btn:hover {
  background: var(--color-surface-2);
  color: var(--color-primary);
  transform: scale(1.05);
}

.action-btn.liked {
  color: var(--color-amber);
}

.action-btn.liked:hover {
  background: var(--tag-amber-bg);
}

.action-btn .el-icon {
  font-size: 14px;
}

/* 内联操作栏动画 */
.inline-actions-enter-active,
.inline-actions-leave-active {
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}

.inline-actions-enter-from {
  opacity: 0;
  transform: translateY(10px) scale(0.95);
}

.inline-actions-leave-to {
  opacity: 0;
  transform: translateY(10px) scale(0.95);
}

/* ========= 快速回复框 ========= */
.quick-reply-box {
  margin-top: var(--space-md);
  padding: var(--space-md);
  background: var(--color-surface-2);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  animation: slideDown 0.2s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.quick-reply-actions {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.quick-reply-actions .el-button {
  border-radius: var(--radius-md);
}

/* ========= 侧边栏卡片 ========= */
.card-header {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  letter-spacing: -0.2px;
  margin-bottom: var(--space-md);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.header-icon {
  font-size: 18px;
  color: var(--color-primary);
}

/* 用户卡片 */
.user-card {
  text-align: center;
}

.user-avatar-ring {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-accent));
  padding: 3px;
  margin: 0 auto var(--space-md);
}

.user-avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: var(--color-surface-2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-letter {
  font-size: var(--text-2xl);
  font-weight: var(--font-extrabold);
  color: var(--color-primary);
}

.user-name {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin-bottom: var(--space-xs);
}

.user-bio {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  margin-bottom: var(--space-md);
}

.user-stats-row {
  display: flex;
  justify-content: center;
  gap: var(--space-xl);
  padding-top: var(--space-md);
  border-top: 1px solid var(--color-border);
}

.user-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.user-stat-num {
  font-size: var(--text-lg);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
}

.user-stat-label {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

/* 热门话题 */
.topic-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.topic-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: color var(--transition-fast);
  padding: 4px 0;
}

.topic-item:hover {
  color: var(--color-text-primary);
}

.topic-rank {
  width: 20px;
  height: 20px;
  border-radius: var(--radius-xs);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  flex-shrink: 0;
}

.rank-1 { background: var(--color-primary); }
.rank-2 { background: var(--color-accent); }
.rank-3 { background: var(--color-blue); }
.rank-4 { background: var(--color-jade); }
.rank-5 { background: var(--color-surface-4); }

.topic-text {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 活跃用户 */
.active-user-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.active-user {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: opacity var(--transition-fast);
  padding: 2px 0;
}

.active-user:hover {
  opacity: 0.8;
}

.au-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  flex-shrink: 0;
}

.au-info {
  display: flex;
  flex-direction: column;
}

.au-name {
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.au-posts {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

/* ========= 平板端侧边栏 fallback ========= */
.tablet-sidebar {
  display: none;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-md);
  margin-top: var(--space-lg);
}

.tablet-card {
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  position: relative;
  overflow: hidden;
}

.tablet-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, var(--color-primary), var(--color-accent));
  opacity: 0.5;
}

.tablet-topic-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

/* ========= 响应式 ========= */
@media (max-width: 1023px) {
  .tablet-sidebar {
    display: grid;
  }

  .hero-section {
    padding: var(--space-xl) var(--space-lg) var(--space-lg);
  }

  .hero-title {
    font-size: var(--text-3xl);
  }

  .main-content {
    padding: 0 var(--space-lg) var(--space-2xl);
  }

  /* 平板端调整为单列 */
  .bento-grid {
    grid-template-columns: 1fr;
    gap: var(--space-lg);
  }

  .bento-post-feed {
    grid-column: span 1;
    grid-row: span 1;
  }
}

@media (max-width: 767px) {
  .tablet-sidebar {
    display: none;
  }

  .hero-section {
    padding: var(--space-lg) var(--space-md);
  }

  .hero-title {
    font-size: var(--text-2xl);
  }

  .hero-stats {
    gap: var(--space-md);
  }

  .hero-stat-num {
    font-size: var(--text-xl);
  }

  .main-content {
    padding: 0 var(--space-md) var(--space-xl);
  }

  /* 移动端 Bento Grid 调整为单列 */
  .bento-grid {
    grid-template-columns: 1fr;
    gap: var(--space-md);
  }

  .bento-post-feed,
  .bento-user-card,
  .bento-compact-row,
  .bento-active-users {
    grid-column: span 1;
    grid-row: span 1;
  }

  .header-top-row {
    flex-direction: column;
    align-items: stretch;
  }

  .btn-post {
    width: 100%;
    justify-content: center;
  }

  .search-box {
    max-width: none;
  }

  .category-tabs {
    overflow-x: auto;
    flex-wrap: nowrap;
    -webkit-overflow-scrolling: touch;
    scrollbar-width: none;
  }

  .category-tabs::-webkit-scrollbar {
    display: none;
  }

  .post-body {
    padding: var(--space-md);
  }

  .post-title {
    font-size: var(--text-base);
  }

  .compact-two-col {
    grid-template-columns: 1fr;
    gap: var(--space-md);
  }

  .compact-divider {
    width: 100%;
    height: 1px;
    margin: 0;
  }
}

/* ========= 深色模式覆盖 ========= */
[data-theme="dark"] .hero-glow-1 { opacity: 0.12; }
[data-theme="dark"] .hero-glow-2 { opacity: 0.1; }

[data-theme="dark"] .bento-post-feed {
  background: rgba(17, 17, 19, 0.9);
  border-color: rgba(255, 255, 255, 0.08);
}

[data-theme="dark"] .bento-user-card,
[data-theme="dark"] .bento-compact-row,
[data-theme="dark"] .bento-active-users {
  background: rgba(17, 17, 19, 0.6);
  border-color: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .post-card {
  background: rgba(24, 24, 27, 0.8);
  border-color: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .post-card:hover {
  border-color: rgba(255, 255, 255, 0.12);
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.06), 0 4px 16px rgba(0, 0, 0, 0.4);
}

[data-theme="dark"] .inline-actions {
  border-top-color: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .action-btn:hover {
  background: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .search-box {
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.08);
}

[data-theme="dark"] .search-box:focus-within {
  border-color: rgba(96, 165, 250, 0.5);
  box-shadow: 0 0 0 3px rgba(96, 165, 250, 0.1);
}

[data-theme="dark"] .tab:hover {
  background: rgba(255, 255, 255, 0.05);
}

[data-theme="dark"] .tab.active {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.12);
  color: #f4f4f5;
}

[data-theme="dark"] .stat-pill {
  background: rgba(255, 255, 255, 0.04);
}

[data-theme="dark"] .stat-pill:hover {
  background: rgba(255, 255, 255, 0.07);
}

[data-theme="dark"] .stat-pill-accent {
  background: linear-gradient(135deg, rgba(96, 165, 250, 0.12), rgba(96, 165, 250, 0.04));
}

[data-theme="dark"] .compact-divider {
  background: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .quick-reply-box {
  background: rgba(255, 255, 255, 0.04);
  border-color: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .user-avatar-ring {
  background: linear-gradient(135deg, #60a5fa, #f97316);
}

[data-theme="dark"] .user-avatar {
  background: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .tablet-card {
  background: rgba(17, 17, 19, 0.7);
  border-color: rgba(255, 255, 255, 0.06);
}

[data-theme="dark"] .tablet-card::before {
  opacity: 0.3;
}

[data-theme="dark"] .empty-state .el-icon {
  color: rgba(255, 255, 255, 0.15);
}
</style>
