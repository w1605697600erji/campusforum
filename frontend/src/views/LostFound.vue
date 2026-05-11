<template>
  <div class="lostfound-page">
    <TheNavbar activeLink="lostFound" />

    <!-- ===== 全屏滚动卡片区 ===== -->
    <div class="hero" ref="heroRef">
      <!-- 发光背景 -->
      <div class="hero-glow hero-glow-1"></div>
      <div class="hero-glow hero-glow-2"></div>

      <div class="hero-inner">
        <!-- 第一行：失物卡片向左滚动 -->
        <div class="marquee-row">
          <div class="marquee-track marquee-left">
            <div v-for="(item, idx) in doubledLost" :key="'l' + idx" class="marquee-card">
              <div class="marquee-card-img">
                <img :src="getItemImage(item)" :alt="item.title" />
              </div>
              <div class="marquee-card-body">
                <span class="card-badge badge-lost">失物</span>
                <h3 class="marquee-card-title">{{ item.title }}</h3>
                <p class="marquee-card-desc">{{ item.description }}</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 中间：标题 -->
        <div class="hero-header" :style="{ opacity: titleOpacity, transform: `scale(${titleScale})` }">
          <span class="hero-eyebrow">Lost &amp; Found</span>
          <h1 class="hero-title">
            让失物<span class="hero-accent">回家</span>
          </h1>
          <p class="hero-sub">每一件物品都值得被找回</p>
          <button class="btn-publish" @click="showCreateDialog = true">发布信息</button>
        </div>

        <!-- 第二行：招领卡片向右滚动 -->
        <div class="marquee-row">
          <div class="marquee-track marquee-right">
            <div v-for="(item, idx) in doubledFound" :key="'f' + idx" class="marquee-card">
              <div class="marquee-card-img">
                <img :src="getItemImage(item)" :alt="item.title" />
              </div>
              <div class="marquee-card-body">
                <span class="card-badge badge-found">招领</span>
                <h3 class="marquee-card-title">{{ item.title }}</h3>
                <p class="marquee-card-desc">{{ item.description }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 发布对话框 -->
    <el-dialog v-model="showCreateDialog" title="发布信息" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="itemForm" :rules="itemRules" ref="itemFormRef" label-width="80px">
        <el-form-item label="类型" prop="type">
          <el-radio-group v-model="itemForm.type">
            <el-radio label="lost">失物</el-radio>
            <el-radio label="found">招领</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="itemForm.title" placeholder="请输入标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="itemForm.description" type="textarea" :rows="4" placeholder="详细描述物品特征" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="地点" prop="location">
          <el-input v-model="itemForm.location" placeholder="丢失/发现地点" maxlength="100" />
        </el-form-item>
        <el-form-item label="联系方式" prop="contactInfo">
          <el-input v-model="itemForm.contactInfo" placeholder="手机号/微信号/QQ" maxlength="50" />
        </el-form-item>
        <el-form-item label="图片">
          <ImageUploader v-model="itemForm.image" :limit="1" placeholder="上传图片" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitItem" :loading="submitting">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getLostFoundList, createLostFound } from '@/api/lostFound'
import TheNavbar from '@/components/TheNavbar.vue'
import ImageUploader from '@/components/ImageUploader.vue'

const userStore = useUserStore()

// ===== 图片映射 =====
const imageMap = {
  '钱包': '/images/placeholders/lost-wallet.jpg',
  '雨伞': '/images/placeholders/lost-umbrella.jpg',
  '耳机': '/images/placeholders/lost-headphones.jpg',
  '钥匙': '/images/placeholders/lost-keys.jpg',
  '校园卡': '/images/placeholders/lost-card.jpg',
  '教材': '/images/placeholders/lost-textbook.jpg',
  '书': '/images/placeholders/lost-book.jpg',
}
const defaultLost = '/images/placeholders/lost-default.jpg'
const defaultFound = '/images/placeholders/found-default.jpg'

function getItemImage(item) {
  const t = item.title || ''
  for (const [kw, url] of Object.entries(imageMap)) {
    if (t.includes(kw)) return url
  }
  return item.type === 'lost' ? defaultLost : defaultFound
}

// ===== 标题动画 =====
const titleOpacity = ref(1)
const titleScale = ref(1)

function pulseTitle() {
  let forward = true
  function tick() {
    if (forward) {
      titleScale.value -= 0.002
      titleOpacity.value -= 0.003
      if (titleScale.value <= 0.94) forward = false
    } else {
      titleScale.value += 0.002
      titleOpacity.value += 0.003
      if (titleScale.value >= 1) forward = true
    }
    requestAnimationFrame(tick)
  }
  requestAnimationFrame(tick)
}

// ===== 数据 =====
const items = ref([])

async function loadItems() {
  try {
    const res = await getLostFoundList({ type: undefined, page: 1, pageSize: 20 })
    if (res.code === 200) {
      items.value = res.data.records || res.data.items || []
    }
  } catch { /* ignore */ }
}

const lostItems = computed(() => items.value.filter(i => i.type === 'lost').slice(0, 10))
const foundItems = computed(() => items.value.filter(i => i.type === 'found').slice(0, 10))

// 复制一份实现无缝循环
const doubledLost = computed(() => [...lostItems.value, ...lostItems.value])
const doubledFound = computed(() => [...foundItems.value, ...foundItems.value])

// ===== 发布 =====
const showCreateDialog = ref(false)
const submitting = ref(false)
const itemFormRef = ref(null)
const itemForm = ref({ type: 'lost', title: '', description: '', location: '', contactInfo: '', image: '' })
const itemRules = {
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }, { min: 2, max: 100, message: '2-100字符', trigger: 'blur' }],
  description: [{ required: true, message: '请输入描述', trigger: 'blur' }, { min: 5, max: 1000, message: '5-1000字符', trigger: 'blur' }],
  location: [{ required: true, message: '请输入地点', trigger: 'blur' }],
  contactInfo: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
}

async function handleSubmitItem() {
  if (!itemFormRef.value) return
  await itemFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const res = await createLostFound({ ...itemForm.value, userName: userStore.userInfo.userName })
      if (res.code === 200) {
        ElMessage.success('发布成功')
        showCreateDialog.value = false
        itemForm.value = { type: 'lost', title: '', description: '', location: '', contactInfo: '', image: '' }
        loadItems()
      }
    } catch { ElMessage.error('发布失败') }
    finally { submitting.value = false }
  })
}

onMounted(() => {
  loadItems()
  pulseTitle()
})
</script>

<style scoped>
/* ============================================================
   失物招领 — 全屏滚动循环卡片
   ============================================================ */
.lostfound-page {
  min-height: 100vh;
  background: var(--color-canvas);
}

/* ===== Hero ===== */
.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.hero-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(100px);
  pointer-events: none;
}

.hero-glow-1 { width: 500px; height: 500px; background: var(--color-primary); opacity: 0.06; top: -200px; right: -100px; }
.hero-glow-2 { width: 400px; height: 400px; background: var(--color-amber); opacity: 0.05; bottom: -100px; left: -150px; }
[data-theme="dark"] .hero-glow-1 { opacity: 0.1; }
[data-theme="dark"] .hero-glow-2 { opacity: 0.08; }

.hero-inner {
  position: relative;
  z-index: 1;
  width: 100%;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: var(--space-md);
  padding: 64px 0;
}

/* ===== 标题 ===== */
.hero-header {
  text-align: center;
  padding: 0 var(--space-lg);
}

.hero-eyebrow {
  display: block;
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-amber);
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
  line-height: 1.2;
}

@media (min-width: 768px) { .hero-title { font-size: 4.5rem; } }

.hero-accent { color: var(--color-primary); }

.hero-sub {
  font-size: var(--text-base);
  color: var(--color-text-muted);
  margin: 0 0 var(--space-md);
}

.btn-publish {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 12px 32px;
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: background var(--transition-fast), box-shadow var(--transition-fast), transform var(--transition-fast);
}

.btn-publish:hover { background: var(--color-primary-dark); box-shadow: var(--shadow-glow); transform: scale(1.03); }

/* ===== 滚动行 ===== */
.marquee-row {
  width: 100%;
  overflow: hidden;
}

.marquee-track {
  display: flex;
  gap: var(--space-md);
  width: max-content;
  padding: 0 var(--space-md);
}

.marquee-left {
  animation: marqueeLeft 30s linear infinite;
}

.marquee-right {
  animation: marqueeRight 30s linear infinite;
}

@keyframes marqueeLeft {
  0% { transform: translateX(0); }
  100% { transform: translateX(-50%); }
}

@keyframes marqueeRight {
  0% { transform: translateX(-50%); }
  100% { transform: translateX(0); }
}

/* 鼠标悬停暂停 */
.marquee-track:hover {
  animation-play-state: paused;
}

/* ===== 卡片 ===== */
.marquee-card {
  min-width: 240px;
  width: 240px;
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  overflow: hidden;
  flex-shrink: 0;
  box-shadow: var(--shadow-md);
  transition: box-shadow var(--transition-base), transform var(--transition-base), border-color var(--transition-fast);
  cursor: pointer;
}

@media (min-width: 768px) {
  .marquee-card { min-width: 280px; width: 280px; }
}

.marquee-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-4px);
  border-color: var(--color-border-strong);
}

.marquee-card-img {
  height: 160px;
  overflow: hidden;
}

.marquee-card-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s ease;
}

.marquee-card:hover .marquee-card-img img { transform: scale(1.08); }

.marquee-card-body {
  padding: var(--space-md);
}

.card-badge {
  display: inline-block;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  padding: 3px 10px;
  border-radius: var(--radius-xs);
  margin-bottom: var(--space-sm);
}

.badge-lost { color: var(--color-primary); background: var(--color-primary-light); }
.badge-found { color: var(--color-jade); background: var(--tag-jade-bg); }

.marquee-card-title {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.marquee-card-desc {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

/* ===== 响应式 ===== */
@media (max-width: 767px) {
  .hero-inner { gap: var(--space-md); }
  .hero-title { font-size: var(--text-3xl); }
  .marquee-card { min-width: 180px; width: 180px; }
  .marquee-card-img { height: 120px; }
  .marquee-left { animation-duration: 20s; }
  .marquee-right { animation-duration: 20s; }
}
</style>
