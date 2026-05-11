<template>
  <div ref="itemRef" class="scroll-item" :style="itemStyle">
    <div class="item-icon">
      <img :src="getImage(item)" :alt="item.title" />
    </div>
    <div class="item-body">
      <div class="item-top">
        <span class="type-tag" :class="item.type === 'lost' ? 'type-lost' : 'type-found'">
          {{ item.type === 'lost' ? '失物' : '招领' }}
        </span>
        <span v-if="item.status === 'closed'" class="status-tag">已解决</span>
      </div>
      <h4 class="item-title">{{ item.title }}</h4>
      <p class="item-desc">{{ item.description }}</p>
      <div class="item-meta">
        <span v-if="item.location" class="meta-chip">
          <el-icon><Location /></el-icon> {{ item.location }}
        </span>
        <span v-if="item.contactInfo" class="meta-chip">
          <el-icon><Phone /></el-icon> {{ item.contactInfo }}
        </span>
      </div>
      <div class="item-footer">
        <span class="item-time">{{ formatTime(item.createTime) }}</span>
        <span class="item-author">{{ item.userName }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { Location, Phone } from '@element-plus/icons-vue'
import { formatTime } from '@/utils/format'

const props = defineProps({
  item: { type: Object, required: true },
  index: { type: Number, default: 0 },
})

const itemRef = ref(null)
const visible = ref(false)
let observer = null

onMounted(() => {
  if (!itemRef.value) return
  observer = new IntersectionObserver(
    ([entry]) => {
      if (entry.isIntersecting) {
        visible.value = true
        observer?.unobserve(entry.target)
      }
    },
    { threshold: 0.15 }
  )
  observer.observe(itemRef.value)
})

onUnmounted(() => {
  observer?.disconnect()
})

const itemStyle = computed(() => ({
  opacity: visible.value ? 1 : 0,
  transform: visible.value
    ? 'translateY(0) scale(1)'
    : `translateY(${40 + props.index * 10}px) scale(0.97)`,
  transition: `all 0.5s cubic-bezier(0.4, 0, 0.2, 1) ${props.index * 0.06}s`,
}))

// 物品图片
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

function getImage(item) {
  const t = item.title || ''
  for (const [kw, url] of Object.entries(imageMap)) {
    if (t.includes(kw)) return url
  }
  return item.type === 'lost' ? defaultLost : defaultFound
}
</script>

<style scoped>
.scroll-item {
  display: flex;
  gap: var(--space-md);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow var(--transition-base), border-color var(--transition-fast);
  will-change: transform, opacity;
}

.scroll-item:hover {
  box-shadow: var(--shadow-md);
  border-color: var(--color-border-strong);
}

.item-icon {
  width: 140px;
  flex-shrink: 0;
  overflow: hidden;
}

.item-icon img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
  transition: transform 0.4s ease;
}

.scroll-item:hover .item-icon img { transform: scale(1.08); }

.item-body {
  flex: 1;
  padding: var(--space-md);
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.item-top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.type-tag {
  font-size: 11px;
  font-weight: var(--font-bold);
  padding: 2px 10px;
  border-radius: var(--radius-xs);
  white-space: nowrap;
}

.type-lost { color: var(--color-primary); background: var(--color-primary-light); }
.type-found { color: var(--color-jade); background: var(--tag-jade-bg); }

.status-tag {
  font-size: 11px;
  font-weight: var(--font-semibold);
  color: var(--color-text-muted);
  background: var(--color-surface-2);
  padding: 2px 10px;
  border-radius: var(--radius-xs);
}

.item-title {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
  line-height: 1.3;
}

.item-desc {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  line-height: 1.5;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.item-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-sm);
}

.meta-chip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.meta-chip .el-icon { font-size: 13px; }

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  padding-top: var(--space-xs);
  border-top: 1px solid var(--color-border-light);
}

.item-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.item-author {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  color: var(--color-text-secondary);
}

@media (max-width: 767px) {
  .item-icon { width: 100px; }
  .item-body { padding: var(--space-sm); }
}
</style>
