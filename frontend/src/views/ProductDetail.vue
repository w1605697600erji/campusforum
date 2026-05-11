<template>
  <div class="product-detail-container">
    <!-- 导航栏 -->
    <TheNavbar activeLink="marketplace" />

    <!-- 主内容 -->
    <div class="main-content" v-loading="loading">
      <div class="detail-card" v-if="product">
        <!-- 图片区域 -->
        <div class="image-section">
          <div class="main-image">
            <img
              v-if="currentImage"
              :src="currentImage"
              :alt="product.productName"
            />
            <div v-else class="image-placeholder">📦</div>
          </div>
          <div class="image-thumbs" v-if="product.productImages && product.productImages.length > 1">
            <div
              v-for="(img, idx) in product.productImages"
              :key="idx"
              class="thumb-item"
              :class="{ active: currentImage === img }"
              @click="currentImage = img"
            >
              <img :src="img" :alt="'图片' + (idx + 1)" />
            </div>
          </div>
        </div>

        <!-- 信息区域 -->
        <div class="info-section">
          <div class="info-header">
            <span class="product-tag">{{ product.category }}</span>
            <span class="product-condition-badge">{{ product.productCondition || '未知' }}</span>
          </div>

          <h1 class="product-name">{{ product.productName }}</h1>

          <div class="price-block">
            <span class="price-current">¥{{ product.price }}</span>
            <span v-if="product.originalPrice" class="price-original">¥{{ product.originalPrice }}</span>
            <span v-if="product.originalPrice" class="price-discount">
              省 ¥{{ (product.originalPrice - product.price).toFixed(2) }}
            </span>
          </div>

          <div class="seller-info">
            <div class="seller-avatar">{{ product.userName?.[0] || 'U' }}</div>
            <div class="seller-detail">
              <span class="seller-name">{{ product.userName }}</span>
              <span class="seller-label">卖家</span>
            </div>
          </div>

          <div class="description-block">
            <h3 class="desc-title">商品描述</h3>
            <p class="desc-content">{{ product.productDescription }}</p>
          </div>

          <div class="action-block">
            <el-button
              type="primary"
              size="large"
              class="btn-buy"
              @click="handleBuy"
              :loading="buying"
            >
              我想要
            </el-button>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!loading && !product" class="empty-state">
        <div class="empty-icon-wrap">
          <el-icon :size="48"><Warning /></el-icon>
        </div>
        <p class="empty-text">商品不存在或已被删除</p>
        <el-button type="primary" @click="router.push('/marketplace')">返回市场</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Warning } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getProductById, buyProduct } from '@/api/product'
import TheNavbar from '@/components/TheNavbar.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const productId = route.params.id

const loading = ref(false)
const buying = ref(false)
const product = ref(null)
const currentImage = ref('')

// 加载商品详情
const loadProduct = async () => {
  loading.value = true
  try {
    const res = await getProductById(productId)
    if (res.code === 200) {
      product.value = res.data
      if (product.value.productImages && product.value.productImages.length > 0) {
        currentImage.value = product.value.productImages[0]
      }
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载商品详情失败')
  } finally {
    loading.value = false
  }
}

// 购买
const handleBuy = async () => {
  if (product.value.userName === userStore.userInfo.userName) {
    ElMessage.warning('不能购买自己的商品')
    return
  }

  await ElMessageBox.confirm(
    `确定要购买「${product.value.productName}」吗？价格：¥${product.value.price}`,
    '确认购买',
    {
      confirmButtonText: '确定购买',
      cancelButtonText: '再想想',
      type: 'info'
    }
  )

  buying.value = true
  try {
    const res = await buyProduct(productId)
    if (res.code === 200) {
      ElMessage.success('购买成功！')
      loadProduct()
    } else {
      ElMessage.error(res.message || '购买失败')
    }
  } catch (error) {
    ElMessage.error('购买失败')
  } finally {
    buying.value = false
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail-container {
  min-height: 100vh;
  background: var(--color-bg);
}

/* 主内容 */
.main-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl);
  min-height: 60vh;
  animation: fadeIn var(--transition-slow) both;
}

/* 详情卡片 */
.detail-card {
  display: flex;
  gap: var(--space-2xl);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-2xl);
  box-shadow: var(--shadow-xs);
  animation: slideUp var(--transition-slow) both;
}

/* 图片区域 */
.image-section {
  flex: 1;
  min-width: 0;
}

.main-image {
  width: 100%;
  aspect-ratio: 1;
  border-radius: var(--radius-md);
  overflow: hidden;
  background: var(--color-bg-hover);
  margin-bottom: var(--space-md);
}

.main-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 80px;
  background: var(--color-bg-hover);
}

.image-thumbs {
  display: flex;
  gap: var(--space-sm);
  overflow-x: auto;
}

.thumb-item {
  width: 64px;
  height: 64px;
  border-radius: var(--radius-xs);
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: border-color var(--transition-fast);
  flex-shrink: 0;
}

.thumb-item.active {
  border-color: var(--color-primary);
}

.thumb-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* 信息区域 */
.info-section {
  flex: 1;
  min-width: 0;
}

.info-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: var(--space-lg);
}

.product-tag {
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  letter-spacing: 1.5px;
  text-transform: uppercase;
  padding: 3px 10px;
  border-radius: var(--radius-xs);
  color: var(--color-primary);
  background: var(--color-primary-light);
}

.product-condition-badge {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  color: var(--color-jade);
  background: var(--tag-jade-bg);
  padding: 3px 10px;
  border-radius: var(--radius-xs);
}

.product-name {
  font-size: var(--text-2xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 var(--space-xl);
  line-height: 1.3;
}

.price-block {
  display: flex;
  align-items: baseline;
  gap: var(--space-md);
  margin-bottom: var(--space-xl);
  padding-bottom: var(--space-xl);
  border-bottom: 1px solid var(--color-border);
}

.price-current {
  font-size: var(--text-4xl);
  font-weight: var(--font-extrabold);
  color: var(--color-primary);
  letter-spacing: -1px;
}

.price-original {
  font-size: var(--text-md);
  font-weight: var(--font-normal);
  color: var(--color-text-muted);
  text-decoration: line-through;
}

.price-discount {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  color: var(--color-jade);
  background: var(--tag-jade-bg);
  padding: 2px 8px;
  border-radius: var(--radius-xs);
}

/* 卖家信息 */
.seller-info {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-xl);
}

.seller-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-amber));
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  flex-shrink: 0;
}

.seller-detail {
  display: flex;
  flex-direction: column;
}

.seller-name {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.seller-label {
  font-size: var(--text-xs);
  font-weight: var(--font-light);
  color: var(--color-text-muted);
}

/* 描述 */
.description-block {
  margin-bottom: var(--space-2xl);
}

.desc-title {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 10px;
}

.desc-content {
  font-size: var(--text-base);
  font-weight: var(--font-normal);
  color: var(--color-text-secondary);
  line-height: 1.8;
  white-space: pre-wrap;
  word-wrap: break-word;
}

/* 操作 */
.action-block {
  display: flex;
  gap: var(--space-md);
}

.btn-buy {
  flex: 1;
  height: 48px;
  font-size: var(--text-md);
  font-weight: var(--font-bold);
  letter-spacing: 1px;
  border-radius: var(--radius-md);
  background: var(--color-primary);
  border-color: var(--color-primary);
}

.btn-buy:hover {
  background: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

/* 空状态 */
/* 响应式 */
@media (max-width: 767px) {
  .main-content {
    padding: var(--space-md);
  }

  .detail-card {
    flex-direction: column;
    gap: var(--space-xl);
    padding: var(--space-xl);
  }

  .product-name {
    font-size: var(--text-xl);
  }

  .price-current {
    font-size: var(--text-3xl);
  }
}
</style>
