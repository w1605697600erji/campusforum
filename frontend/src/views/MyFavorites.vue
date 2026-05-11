<template>
  <div class="my-favorites-container">
    <TheNavbar activeLink="home" />

    <div class="main-content">
      <h2 class="page-title">我的收藏</h2>

      <div class="post-list" v-loading="loading">
        <div v-if="posts.length === 0 && !loading" class="empty-state">
          <div class="empty-icon-wrap">
            <el-icon :size="48"><Star /></el-icon>
          </div>
          <p class="empty-text">你还没有收藏过帖子</p>
          <el-button type="primary" @click="router.push('/')">去浏览</el-button>
        </div>

        <div
          v-for="post in posts"
          :key="post.postId"
          class="post-card"
          @click="router.push('/forum/post/' + post.postId)"
        >
          <div class="post-left-bar" :class="getBarClass(post.category)"></div>
          <div class="post-content">
            <div class="post-meta">
              <span class="post-tag" :class="getTagClass(post.category)">
                {{ post.category }}
              </span>
              <span class="post-time">{{ formatTime(post.createTime) }}</span>
            </div>
            <h3 class="post-title">{{ post.postTitle }}</h3>
            <p class="post-summary">{{ post.postContent?.substring(0, 100) }}</p>
            <div class="post-footer">
              <span class="post-author">{{ post.userName }}</span>
            </div>
          </div>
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
import { Star } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getMyFavorites } from '@/api/favorite'
import TheNavbar from '@/components/TheNavbar.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const router = useRouter()
const userStore = useUserStore()

const posts = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}

const getTagClass = (category) => {
  const map = { '学习': 'tag-rose', '生活': 'tag-amber', '技术': 'tag-blue', '二手': 'tag-jade' }
  return map[category] || 'tag-rose'
}

const getBarClass = (category) => {
  const map = { '学习': 'bar-rose', '生活': 'bar-amber', '技术': 'bar-blue', '二手': 'bar-jade' }
  return map[category] || 'bar-rose'
}

const loadFavorites = async () => {
  loading.value = true
  try {
    const res = await getMyFavorites({
      userName: userStore.userInfo.userName,
      page: currentPage.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      posts.value = res.data.posts || []
      totalPages.value = res.data.totalPages || 0
    }
  } catch (error) {
    ElMessage.error('加载收藏失败')
  } finally {
    loading.value = false
  }
}

const changePage = (page) => {
  currentPage.value = page
  loadFavorites()
}

onMounted(() => {
  loadFavorites()
})
</script>

<style scoped>
.my-favorites-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  max-width: var(--content-narrow-width);
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl);
  animation: fadeIn var(--transition-slow) both;
}

.page-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 var(--space-xl);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.page-title::before {
  content: '';
  width: 4px;
  height: 28px;
  background: var(--color-amber);
  border-radius: 2px;
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.post-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: box-shadow var(--transition-base), transform var(--transition-base), border-color var(--transition-fast);
  display: flex;
  overflow: hidden;
  animation: slideUp var(--transition-slow) both;
}

.post-card:nth-child(2) { animation-delay: 40ms; }
.post-card:nth-child(3) { animation-delay: 80ms; }
.post-card:nth-child(4) { animation-delay: 120ms; }
.post-card:nth-child(5) { animation-delay: 160ms; }

.post-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
  border-color: var(--color-amber);
}

.post-left-bar {
  width: 4px;
  flex-shrink: 0;
}

.bar-rose { background: var(--color-rose); }
.bar-amber { background: var(--color-amber); }
.bar-blue { background: var(--color-blue); }
.bar-jade { background: var(--color-jade); }

.post-content {
  flex: 1;
  padding: var(--space-lg) var(--space-xl);
}

.post-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-sm);
}

.post-time {
  font-size: var(--text-sm);
  font-weight: var(--font-light);
  color: var(--color-text-secondary);
}

.post-title {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  letter-spacing: -0.3px;
  margin: 0 0 var(--space-sm);
  line-height: 1.4;
}

.post-summary {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  margin: 0 0 var(--space-md);
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-border-light);
}

.post-author {
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-text-secondary);
}

@media (max-width: 767px) {
  .main-content {
    padding: var(--space-lg) var(--space-md);
  }

  .post-card {
    flex-direction: column;
  }

  .post-left-bar {
    width: 100%;
    height: 4px;
  }

  .post-content {
    padding: var(--space-md);
  }

  .page-title {
    font-size: var(--text-2xl);
  }
}
</style>
