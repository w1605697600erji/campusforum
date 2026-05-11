<template>
  <div class="news-page">
    <TheNavbar activeLink="news" :showLogout="true" />

    <!-- ===== 3D 滚动 Hero - 校园报 ===== -->
    <section class="hero" ref="heroRef">
      <div class="hero-glow hero-glow-1"></div>
      <div class="hero-glow hero-glow-2"></div>

      <div class="hero-stage">
        <div class="hero-perspective">
          <div class="hero-header" :style="{ transform: `translateY(${headerY}px)` }">
            <span class="hero-eyebrow">Discover</span>
            <h1 class="hero-title">校园资讯</h1>
            <p class="hero-sub">升达校园最新动态，一手掌握</p>
          </div>

          <div class="hero-card" :style="{ transform: `rotateX(${rotateX}deg) scale(${scale})` }">
            <div class="hero-card-bezel">
              <div class="hero-card-screen">
                <!-- 报纸头部 -->
                <div class="newspaper-header">
                  <div class="newspaper-date">{{ currentDate }}</div>
                  <h2 class="newspaper-name">升达校园报</h2>
                  <div class="newspaper-info">第 {{ currentPage }} 期 | 共 {{ totalPages }} 期</div>
                </div>

                <!-- 分类筛选栏 -->
                <div class="newspaper-categories">
                  <button
                    v-for="cat in [{ name: '', label: '全部' }, ...categories]"
                    :key="cat.name"
                    class="category-btn"
                    :class="{ active: currentCategory === cat.name }"
                    @click="changeCategory(cat.name)"
                  >{{ cat.label }}</button>
                </div>

                <!-- 头条新闻 (占据2列) -->
                <div 
                  v-if="featuredNews" 
                  class="headline-section"
                  @click="viewNewsDetail(featuredNews.newsId)"
                >
                  <div class="headline-image">
                    <img :src="getNewsCover(featuredNews)" :alt="featuredNews.title" />
                    <span class="headline-badge">头条</span>
                  </div>
                  <div class="headline-content">
                    <h3 class="headline-title">{{ featuredNews.title }}</h3>
                    <p class="headline-summary">{{ featuredNews.summary || featuredNews.content?.substring(0, 150) }}</p>
                    <div class="headline-meta">
                      <span>{{ formatTime(featuredNews.publishTime || featuredNews.createTime) }}</span>
                      <span><el-icon><View /></el-icon> {{ featuredNews.viewCount || 0 }}</span>
                    </div>
                  </div>
                </div>

                <!-- 次要新闻网格 -->
                <div class="sub-news-grid">
                  <div
                    v-for="(news, idx) in newsList.slice(1, 7)"
                    :key="news.newsId"
                    class="sub-news-item"
                    @click="viewNewsDetail(news.newsId)"
                  >
                    <div class="sub-news-cover">
                      <img :src="getNewsCover(news)" :alt="news.title" />
                      <span class="sub-news-tag" :class="getCategoryClass(news.category)">{{ news.category || '未分类' }}</span>
                    </div>
                    <div class="sub-news-body">
                      <h4 class="sub-news-title">{{ news.title }}</h4>
                      <p class="sub-news-summary">{{ news.summary || news.content?.substring(0, 80) }}</p>
                      <div class="sub-news-meta">
                        <span>{{ formatTime(news.publishTime || news.createTime) }}</span>
                      </div>
                    </div>
                  </div>
                </div>

                <!-- 分页指示器 -->
                <div class="newspaper-footer">
                  <button 
                    class="page-btn" 
                    :disabled="currentPage <= 1"
                    @click="changePage(currentPage - 1)"
                  >
                    <el-icon><ArrowLeft /></el-icon>
                    上一期
                  </button>
                  <span class="page-indicator">{{ currentPage }} / {{ totalPages }}</span>
                  <button 
                    class="page-btn" 
                    :disabled="currentPage >= totalPages"
                    @click="changePage(currentPage + 1)"
                  >
                    下一期
                    <el-icon><ArrowRight /></el-icon>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Document, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { getNewsList } from '@/api/news'
import TheNavbar from '@/components/TheNavbar.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const router = useRouter()

// ===== 3D 滚动动画 =====
const heroRef = ref(null)
const scrollProgress = ref(0)
const isMobile = ref(false)

function updateProgress() {
  if (!heroRef.value) return
  const rect = heroRef.value.getBoundingClientRect()
  const vh = window.innerHeight
  scrollProgress.value = Math.max(0, Math.min(1, (vh - rect.top) / (vh + rect.height)))
}

let rafId = null
function onScroll() {
  if (rafId) return
  rafId = requestAnimationFrame(() => { updateProgress(); rafId = null })
}

function checkMobile() { isMobile.value = window.innerWidth <= 768 }

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  window.addEventListener('resize', checkMobile)
  checkMobile()
  updateProgress()
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
  window.removeEventListener('resize', checkMobile)
  if (rafId) cancelAnimationFrame(rafId)
})

const rotateX = computed(() => 20 - scrollProgress.value * 20)
const scale = computed(() => {
  const [a, b] = isMobile.value ? [0.7, 0.9] : [1.05, 1]
  return a + scrollProgress.value * (b - a)
})
const headerY = computed(() => Math.min(0, scrollProgress.value * -60))

// ===== 数据 =====
const newsList = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const totalPages = ref(0)
const currentCategory = ref('')

const categories = [
  { name: '学术', label: '学术' },
  { name: '活动', label: '活动' },
  { name: '通知', label: '通知' }
]

const featuredNews = computed(() => newsList.value[0] || null)

// ===== 当前日期 =====
const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
})

const newsCoverMap = {
  '校历': '/images/placeholders/news-calendar.jpg',
  '图书馆': '/images/placeholders/news-library.jpg',
  '歌手': '/images/placeholders/news-singer.jpg',
  '计算机': '/images/placeholders/news-exam.jpg',
  '运动会': '/images/placeholders/news-sports.jpg',
  '社会实践': '/images/placeholders/news-volunteer.jpg',
  '食堂': '/images/placeholders/news-cafeteria.jpg',
  '学术': '/images/placeholders/news-academic.jpg',
  '夜宵': '/images/placeholders/news-cafeteria.jpg',
  '考试': '/images/placeholders/news-exam.jpg',
}
const defaultCover = '/images/placeholders/news-default.jpg'

const getNewsCover = (news) => {
  if (!news) return defaultCover
  for (const [kw, url] of Object.entries(newsCoverMap)) {
    if ((news.title || '').includes(kw)) return url
  }
  return defaultCover
}

const formatTime = (t) => t ? new Date(t).toLocaleDateString('zh-CN') : ''

const getCategoryClass = (cat) => {
  return { '学术': 'tag-rose', '活动': 'tag-amber', '通知': 'tag-blue' }[cat] || 'tag-jade'
}

const loadNews = async () => {
  loading.value = true
  try {
    const res = await getNewsList({
      category: currentCategory.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value
    })
    if (res.code === 200) {
      newsList.value = res.data.news || res.data.records || res.data || []
      totalPages.value = res.data.totalPages || 0
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch { ElMessage.error('加载资讯列表失败') }
  finally { loading.value = false }
}

const changeCategory = (cat) => { currentCategory.value = cat; currentPage.value = 1; loadNews() }
const changePage = (p) => { if (p < 1 || p > totalPages.value) return; currentPage.value = p; loadNews(); window.scrollTo({ top: 0, behavior: 'smooth' }) }
const viewNewsDetail = (id) => router.push(`/news/${id}`)

onMounted(() => { loadNews() })
</script>

<style scoped>
/* ==========================================================
   校园资讯 - 3D 滚动沉浸式页面
   ========================================================== */
.news-page {
  min-height: 100vh;
  background: var(--color-canvas);
}

/* ===== Hero ===== */
.hero {
  position: relative;
  overflow: hidden;
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  pointer-events: none;
  z-index: 0;
}

.hero-glow-1 { width: 500px; height: 500px; background: var(--color-primary); opacity: 0.06; top: -200px; right: -100px; }
.hero-glow-2 { width: 400px; height: 400px; background: var(--color-blue); opacity: 0.05; bottom: -100px; left: -150px; }
[data-theme="dark"] .hero-glow-1 { opacity: 0.1; }
[data-theme="dark"] .hero-glow-2 { opacity: 0.08; }

.hero-stage {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 56px 16px 16px;
  position: relative;
  z-index: 1;
}

@media (min-width: 768px) {
  .hero-stage { min-height: 100vh; padding: 80px 60px 60px; }
}

.hero-perspective {
  padding: 0 0 120px;
  width: 100%;
  perspective: 1000px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

@media (min-width: 768px) { .hero-perspective { padding: 0 0 200px; } }

.hero-header {
  max-width: 900px;
  margin: 0 auto 40px;
  text-align: center;
  will-change: transform;
  position: relative;
  z-index: 2;
}

@media (min-width: 768px) { .hero-header { margin-bottom: 80px; } }

.hero-eyebrow {
  display: block;
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-primary);
  letter-spacing: 4px;
  text-transform: uppercase;
  margin-bottom: var(--space-sm);
}

.hero-title {
  font-size: var(--text-4xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -1.5px;
  margin: 0 0 var(--space-sm);
  line-height: 1.1;
}

[data-theme="dark"] .hero-title { color: #f0f4fa; }

@media (min-width: 768px) { .hero-title { font-size: 5rem; } }

.hero-sub {
  font-size: var(--text-md);
  color: var(--color-text-muted);
  margin: 0;
}

/* 3D 卡片 */
.hero-card {
  max-width: 960px;
  margin: 0 auto;
  width: 100%;
  will-change: transform;
  position: relative;
  z-index: 1;
}

.hero-card-bezel {
  border: 6px solid #5a5a5a;
  padding: 8px;
  background: #1a1a1a;
  border-radius: 32px;
  box-shadow:
    0 0 #0000004d, 0 9px 20px #0000004a, 0 37px 37px #00000042,
    0 84px 50px #00000026, 0 149px 60px #0000000a, 0 233px 65px #00000003;
  height: 75vh;
  min-height: 650px;
}

@media (min-width: 768px) {
  .hero-card-bezel { padding: 16px; height: 82vh; min-height: 780px; border-radius: 36px; }
}

[data-theme="dark"] .hero-card-bezel { border-color: #444; background: #111; }

.hero-card-screen {
  height: 100%;
  width: 100%;
  overflow-y: auto;
  overflow-x: hidden;
  border-radius: 20px;
  background: var(--color-surface-1);
  display: flex;
  flex-direction: column;
  scrollbar-width: thin;
  scrollbar-color: var(--color-border) transparent;
}

.hero-card-screen::-webkit-scrollbar {
  width: 6px;
}

.hero-card-screen::-webkit-scrollbar-thumb {
  background: var(--color-border);
  border-radius: 3px;
}

@media (min-width: 768px) { .hero-card-screen { padding: 20px; border-radius: 22px; } }

/* ===== 报纸头部 ===== */
.newspaper-header {
  text-align: center;
  padding: var(--space-md) var(--space-lg);
  border-bottom: 2px solid var(--color-text-primary);
  margin-bottom: var(--space-md);
  position: relative;
}

.newspaper-date {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  letter-spacing: 2px;
  text-transform: uppercase;
  margin-bottom: var(--space-xs);
}

.newspaper-name {
  font-size: var(--text-2xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0;
  line-height: 1.2;
}

[data-theme="dark"] .newspaper-name { color: #f0f4fa; }

.newspaper-info {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  margin-top: var(--space-xs);
}

/* ===== 分类筛选 ===== */
.newspaper-categories {
  display: flex;
  gap: var(--gap-tab);
  padding: var(--space-sm) 0;
  margin-bottom: var(--space-md);
  border-bottom: 1px solid var(--color-border-light);
  overflow-x: auto;
  scrollbar-width: none;
}

.newspaper-categories::-webkit-scrollbar { display: none; }

.category-btn {
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--color-text-muted);
  padding: 6px 16px;
  border-radius: var(--radius-full);
  border: 1px solid transparent;
  background: transparent;
  cursor: pointer;
  transition: all var(--transition-fast);
  white-space: nowrap;
}

.category-btn:hover { color: var(--color-text-secondary); background: var(--color-surface-2); }

.category-btn.active {
  color: var(--color-on-primary);
  background: var(--color-primary);
  border-color: var(--color-primary);
}

/* ===== 头条新闻 ===== */
.headline-section {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--space-md);
  padding: var(--space-md);
  background: var(--color-surface-2);
  border-radius: var(--radius-lg);
  margin-bottom: var(--space-lg);
  cursor: pointer;
  transition: all var(--transition-base);
}

.headline-section:hover {
  background: var(--color-surface-3);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

@media (min-width: 768px) {
  .headline-section {
    grid-template-columns: 1.2fr 1fr;
  }
}

.headline-image {
  position: relative;
  height: 200px;
  border-radius: var(--radius-md);
  overflow: hidden;
}

.headline-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s ease;
}

.headline-section:hover .headline-image img { transform: scale(1.05); }

.headline-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  font-size: 11px;
  font-weight: 700;
  color: #fff;
  background: var(--color-danger);
  padding: 4px 12px;
  border-radius: var(--radius-full);
  box-shadow: var(--shadow-sm);
}

.headline-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.headline-title {
  font-size: var(--text-xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-sm);
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

[data-theme="dark"] .headline-title { color: #f0f4fa; }

@media (min-width: 768px) { .headline-title { font-size: var(--text-2xl); } }

.headline-summary {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 0 0 var(--space-md);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.headline-meta {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

/* ===== 次要新闻网格 ===== */
.sub-news-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: var(--space-md);
  margin-bottom: var(--space-lg);
}

@media (min-width: 768px) {
  .sub-news-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

.sub-news-item {
  background: var(--color-surface-1);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: all var(--transition-base);
}

.sub-news-item:hover {
  border-color: var(--color-border-strong);
  box-shadow: var(--shadow-md);
  transform: translateY(-3px);
}

.sub-news-cover {
  position: relative;
  height: 120px;
  overflow: hidden;
}

.sub-news-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s ease;
}

.sub-news-item:hover .sub-news-cover img { transform: scale(1.08); }

.sub-news-tag {
  position: absolute;
  top: 8px;
  left: 8px;
  font-size: 10px;
  font-weight: 700;
  padding: 2px 8px;
  border-radius: var(--radius-full);
  color: #fff;
}

.tag-rose { background: var(--color-rose); }
.tag-amber { background: var(--color-amber); }
.tag-blue { background: var(--color-blue); }
.tag-jade { background: var(--color-jade); }

.sub-news-body { padding: var(--space-sm) var(--space-md); }

.sub-news-title {
  font-size: var(--text-sm);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 6px;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

[data-theme="dark"] .sub-news-title { color: var(--color-text-secondary); }

.sub-news-summary {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  line-height: 1.5;
  margin: 0 0 var(--space-xs);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.sub-news-meta {
  font-size: var(--text-xs);
  color: var(--color-text-placeholder);
}

/* ===== 报纸底部 ===== */
.newspaper-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-md) var(--space-lg);
  border-top: 1px solid var(--color-border);
  margin-top: auto;
}

.page-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--text-sm);
  font-weight: var(--font-medium);
  color: var(--color-text-secondary);
  padding: 8px 16px;
  border-radius: var(--radius-md);
  border: 1px solid var(--color-border);
  background: var(--color-surface-1);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.page-btn:hover:not(:disabled) {
  background: var(--color-surface-2);
  border-color: var(--color-border-strong);
  color: var(--color-text-primary);
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-indicator {
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
  padding: 6px 16px;
  background: var(--color-surface-2);
  border-radius: var(--radius-full);
}

/* ===== 深色模式 ===== */
[data-theme="dark"] .category-btn.active {
  background: #60a5fa;
  border-color: #60a5fa;
  color: #09090b;
}

/* ===== 响应式 ===== */
@media (max-width: 767px) {
  .hero-stage { height: 85vh; min-height: 650px; padding: 12px; }
  .hero-title { font-size: var(--text-3xl); }
  .hero-card-bezel { height: 65vh; min-height: 520px; }
  
  .headline-section { grid-template-columns: 1fr; }
  .headline-image { height: 160px; }
  
  .sub-news-grid { grid-template-columns: 1fr; }
}

</style>
