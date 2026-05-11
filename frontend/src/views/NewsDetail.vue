<template>
  <div class="news-detail-container">
    <!-- 导航栏 -->
    <TheNavbar activeLink="news" />

    <!-- 主内容 -->
    <div class="main-content" v-loading="loading">
      <div class="detail-card" v-if="news">
        <div class="detail-header">
          <span class="news-tag" :class="getCategoryClass(news.category)">
            {{ news.category || '未分类' }}
          </span>
          <h1 class="news-title">{{ news.title }}</h1>
          <div class="news-meta">
            <span class="meta-author" v-if="news.author">{{ news.author }}</span>
            <span class="meta-time">{{ formatFullTime(news.publishTime || news.createTime) }}</span>
            <span class="meta-views">👁 {{ news.viewCount || 0 }} 次浏览</span>
          </div>
        </div>

        <div class="detail-body">
          <div class="news-content" v-html="news.content"></div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && !news" class="empty-state">
        <div class="empty-icon">🔍</div>
        <p class="empty-text">资讯不存在或已被删除</p>
        <el-button type="primary" @click="router.push('/news')">返回资讯</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getNewsById } from '@/api/news'
import TheNavbar from '@/components/TheNavbar.vue'

const route = useRoute()
const router = useRouter()
const newsId = route.params.id

const loading = ref(false)
const news = ref(null)

const formatFullTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const getCategoryClass = (category) => {
  const classMap = {
    '学术': 'tag-rose',
    '活动': 'tag-amber',
    '通知': 'tag-blue'
  }
  return classMap[category] || 'tag-jade'
}

// 加载资讯详情
const loadNews = async () => {
  loading.value = true
  try {
    const res = await getNewsById(newsId)
    if (res.code === 200) {
      news.value = res.data
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载资讯详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadNews()
})
</script>

<style scoped>
.news-detail-container {
  min-height: 100vh;
  background: var(--color-bg);
}

/* 主内容 */
.main-content {
  max-width: var(--content-narrow-width);
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl);
  min-height: 60vh;
  animation: fadeIn var(--transition-slow) both;
}

/* 详情卡片 */
.detail-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-2xl);
  box-shadow: var(--shadow-xs);
  animation: slideUp var(--transition-slow) both;
}

/* 头部 */
.detail-header {
  margin-bottom: var(--space-2xl);
  padding-bottom: var(--space-xl);
  border-bottom: 1px solid var(--color-border);
}

.news-tag {
  display: inline-block;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  letter-spacing: 1.5px;
  text-transform: uppercase;
  padding: 3px 10px;
  border-radius: var(--radius-xs);
  margin-bottom: var(--space-md);
}

.news-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 var(--space-lg);
  line-height: 1.3;
}

.news-meta {
  display: flex;
  align-items: center;
  gap: var(--space-xl);
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
}

.meta-author {
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.meta-time {
  font-weight: var(--font-light);
}

.meta-views {
  font-weight: var(--font-light);
  color: var(--color-text-muted);
}

/* 内容区 */
.detail-body {
  line-height: 1.8;
}

.news-content {
  font-size: var(--text-base);
  font-weight: var(--font-normal);
  color: var(--color-text-primary);
  line-height: 1.8;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.news-content :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-md);
  margin: var(--space-lg) 0;
}

.news-content :deep(h2) {
  font-size: var(--text-2xl);
  font-weight: var(--font-bold);
  margin: var(--space-2xl) 0 var(--space-lg);
  color: var(--color-text-primary);
}

.news-content :deep(h3) {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  margin: var(--space-xl) 0 var(--space-md);
  color: var(--color-text-primary);
}

.news-content :deep(p) {
  margin: 0 0 var(--space-lg);
}

.news-content :deep(a) {
  color: var(--color-primary);
  text-decoration: none;
}

.news-content :deep(a:hover) {
  text-decoration: underline;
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

/* 响应式 */
@media (max-width: 767px) {
  .main-content {
    padding: var(--space-md);
  }

  .detail-card {
    padding: var(--space-xl);
  }

  .news-title {
    font-size: var(--text-2xl);
  }

  .news-meta {
    flex-wrap: wrap;
    gap: var(--space-md);
  }
}
</style>
