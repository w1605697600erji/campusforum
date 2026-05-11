<template>
  <teleport to="body">
    <div v-if="isOpen" class="bento-modal-overlay" @click.self="onClose">
      <div class="bento-modal">
        <div class="bento-modal-body">
          <div class="bento-modal-image-wrap">
            <div class="bento-modal-image">
              <img :src="getImageUrl(selectedItem)" :alt="selectedItem.productName" />
              <div class="bento-modal-caption">
                <h3>{{ selectedItem.productName }}</h3>
                <p>{{ selectedItem.productDescription }}</p>
                <span class="modal-price">¥{{ selectedItem.price }}</span>
              </div>
            </div>
          </div>
        </div>

        <button class="bento-modal-close" @click="onClose">
          <el-icon><Close /></el-icon>
        </button>

        <!-- Dock -->
        <div class="bento-dock">
          <div class="bento-dock-inner">
            <div
              v-for="item in items"
              :key="item.productId"
              class="bento-dock-item"
              :class="{ active: selectedItem.productId === item.productId }"
              @click="$emit('select', item)"
            >
              <img :src="getImageUrl(item)" :alt="item.productName" />
            </div>
          </div>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script setup>
import { Close } from '@element-plus/icons-vue'

const props = defineProps({
  isOpen: Boolean,
  selectedItem: Object,
  items: { type: Array, default: () => [] },
})

const emit = defineEmits(['close', 'select'])

const onClose = () => emit('close')

// 商品图片（复用 Marketplace 的逻辑）
const productImageMap = {
  '鼠标': '/images/placeholders/product-mouse.jpg',
  '键盘': '/images/placeholders/product-keyboard.jpg',
  '耳机': '/images/placeholders/product-headphones.jpg',
  '相机': '/images/placeholders/product-camera.jpg',
  '教材': '/images/placeholders/product-textbook.jpg',
  '书': '/images/placeholders/product-book.jpg',
  '台灯': '/images/placeholders/product-lamp.jpg',
  '瑜伽': '/images/placeholders/product-yoga.jpg',
  '考研': '/images/placeholders/product-textbook.jpg',
  '四级': '/images/placeholders/product-book.jpg',
  '数据结构': '/images/placeholders/product-textbook.jpg',
  '手机': '/images/placeholders/product-phone.jpg',
  '平板': '/images/placeholders/product-tablet.jpg',
  '包': '/images/placeholders/product-bag.jpg',
  '书包': '/images/placeholders/product-bag.jpg',
  '鞋': '/images/placeholders/product-shoes.jpg',
  '衣服': '/images/placeholders/product-clothes.jpg',
  '鼠标垫': '/images/placeholders/product-mouse.jpg',
  '存储卡': '/images/placeholders/product-digital.jpg',
}

const categoryImageMap = {
  '数码': '/images/placeholders/product-digital.jpg',
  '书籍': '/images/placeholders/product-books.jpg',
  '生活': '/images/placeholders/product-daily.jpg',
  '运动': '/images/placeholders/product-sports.jpg',
}
const defaultImage = '/images/placeholders/product-default.jpg'

function getImageUrl(item) {
  if (!item) return defaultImage
  const urls = item.productImages
  if (urls && urls.length > 0) return urls[0]
  const name = item.productName || ''
  for (const [kw, url] of Object.entries(productImageMap)) {
    if (name.includes(kw)) return url
  }
  if (item.category && categoryImageMap[item.category]) return categoryImageMap[item.category]
  return defaultImage
}
</script>

<style scoped>
.bento-modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(16px);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-md);
}

.bento-modal {
  width: 100%;
  max-width: 900px;
  background: var(--color-surface-1);
  border-radius: var(--radius-xl);
  overflow: hidden;
  position: relative;
  box-shadow: var(--shadow-xl);
  animation: modalIn 0.3s cubic-bezier(0.34, 1.56, 0.64, 1) both;
}

@keyframes modalIn {
  from { opacity: 0; transform: scale(0.95) translateY(10px); }
  to { opacity: 1; transform: scale(1) translateY(0); }
}

.bento-modal-body {
  padding: var(--space-md);
}

.bento-modal-image-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
}

.bento-modal-image {
  position: relative;
  width: 100%;
  max-width: 700px;
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-md);
}

.bento-modal-image img {
  width: 100%;
  display: block;
}

.bento-modal-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: var(--space-lg);
  background: linear-gradient(to top, rgba(0,0,0,0.7), transparent);
  color: #fff;
}

.bento-modal-caption h3 {
  font-size: var(--text-xl);
  font-weight: var(--font-bold);
  margin: 0 0 4px;
}

.bento-modal-caption p {
  font-size: var(--text-sm);
  opacity: 0.8;
  margin: 0 0 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.modal-price {
  font-size: var(--text-lg);
  font-weight: var(--font-extrabold);
  color: #fff;
}

.bento-modal-close {
  position: absolute;
  top: var(--space-md);
  right: var(--space-md);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(255,255,255,0.8);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #333;
  transition: all var(--transition-fast);
}

.bento-modal-close:hover {
  background: #fff;
  transform: scale(1.1);
}

/* Dock */
.bento-dock {
  padding: var(--space-md);
  border-top: 1px solid var(--color-border);
}

.bento-dock-inner {
  display: flex;
  justify-content: center;
  gap: var(--space-sm);
  overflow-x: auto;
  padding: var(--space-xs) 0;
}

.bento-dock-item {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  flex-shrink: 0;
  border: 2px solid transparent;
  transition: all var(--transition-fast);
  opacity: 0.6;
}

.bento-dock-item:hover {
  opacity: 1;
  transform: translateY(-4px);
}

.bento-dock-item.active {
  opacity: 1;
  border-color: var(--color-primary);
  box-shadow: 0 0 0 2px var(--color-primary-light);
  transform: translateY(-4px) scale(1.05);
}

.bento-dock-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
</style>
