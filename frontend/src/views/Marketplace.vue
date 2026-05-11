<template>
  <div class="marketplace-page">
    <TheNavbar activeLink="marketplace" />

    <div class="main-container">
      <!-- 页面标题 -->
      <div class="page-title">
        <div class="page-title-tag">MARKETPLACE</div>
        <h1>二手市场</h1>
        <p>我们的校园宝贝，等待新主人</p>
      </div>

      <!-- 市集容器 -->
      <div class="market-container">
        <!-- 顶部操作栏 -->
        <div class="market-header">
          <h2>浏览商品</h2>
          <button class="create-btn" @click="showCreateDialog = true">+ 发布物品</button>
        </div>

        <!-- 商品展示区域 -->
        <div class="product-display">
          <!-- 左侧视觉展示 -->
          <div class="product-visual">
            <div class="visual-bg-dots"></div>
            <div class="character-illustration">
              <div class="figure">
                <!-- 帽子 -->
                <div class="figure-hat">
                  <div class="hat-brim"></div>
                  <div class="hat-crown"></div>
                </div>
                <!-- 头部 -->
                <div class="figure-head">
                  <div class="eye eye-left"><div class="pupil"></div></div>
                  <div class="eye eye-right"><div class="pupil"></div></div>
                  <div class="blush blush-left"></div>
                  <div class="blush blush-right"></div>
                  <div class="figure-mouth"></div>
                </div>
                <!-- 身体 -->
                <div class="figure-body">
                  <div class="shirt-collab"></div>
                  <div class="figure-arms">
                    <div class="figure-arm figure-arm-left"></div>
                    <div class="figure-arm figure-arm-right"></div>
                  </div>
                  <div class="shirt-stripe" v-for="n in 4" :key="n" :style="{ top: 30 + n * 16 + 'px' }"></div>
                </div>
                <!-- 腿 -->
                <div class="figure-legs">
                  <div class="figure-leg">
                    <div class="shoe"></div>
                  </div>
                  <div class="figure-leg">
                    <div class="shoe"></div>
                  </div>
                </div>
                <!-- 展示的物品 -->
                <div class="item-display">{{ currentItem?.emoji || '📦' }}</div>
              </div>
            </div>
          </div>

          <!-- 右侧信息展示 -->
          <div class="product-info">
            <div class="product-header">
              <div class="product-seller">
                <div class="seller-avatar">{{ currentItem?.sellerAvatar || '商' }}</div>
                <div class="seller-info">
                  <h4>{{ currentItem?.sellerName || '卖家' }}</h4>
                  <div class="seller-rating">{{ currentItem?.rating || '5.0' }} · {{ currentItem?.transactions || '0' }} 笔交易</div>
                </div>
              </div>
              <div class="product-name">{{ currentItem?.productName || '暂无商品' }}</div>
              <div class="product-desc">{{ currentItem?.productDescription || '暂无描述' }}</div>
              <div class="product-tags">
                <span class="tag" v-for="(tag, idx) in currentTags" :key="idx">{{ tag }}</span>
              </div>
            </div>
            <div class="product-footer">
              <div class="price-info">
                <span class="price-original" v-if="currentItem?.originalPrice">¥{{ currentItem.originalPrice }}</span>
                <span class="price-current">¥{{ currentItem?.price || '0' }}</span>
                <span class="discount-badge" v-if="currentItem?.discount">{{ currentItem.discount }}</span>
              </div>
            </div>
          </div>
        </div>

        <!-- 底部操作栏 -->
        <div class="market-footer">
          <div class="nav-buttons">
            <button class="nav-btn" @click="previousItem">‹</button>
            <span class="counter"><span>{{ currentIndex + 1 }}</span>/<span>{{ products.length }}</span></span>
            <button class="nav-btn" @click="nextItem">›</button>
          </div>
          <div class="action-buttons">
            <button class="action-btn like-btn" @click="handleFavorite">♡ 收藏</button>
            <button class="action-btn contact-btn" @click="handleContact">联系卖家</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 发布对话框 -->
    <el-dialog v-model="showCreateDialog" title="发布商品" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="productForm" :rules="productRules" ref="productFormRef" label-width="80px">
        <el-form-item label="名称" prop="productName">
          <el-input v-model="productForm.productName" placeholder="商品名称" maxlength="100" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="productForm.category" placeholder="选择分类" style="width: 100%">
            <el-option label="数码" value="数码" />
            <el-option label="书籍" value="书籍" />
            <el-option label="生活" value="生活" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input v-model="productForm.price" placeholder="售价" type="number" />
        </el-form-item>
        <el-form-item label="原价">
          <el-input v-model="productForm.originalPrice" placeholder="原价（可选）" type="number" />
        </el-form-item>
        <el-form-item label="成色" prop="productCondition">
          <el-select v-model="productForm.productCondition" placeholder="选择成色" style="width: 100%">
            <el-option label="全新" value="全新" />
            <el-option label="几乎全新" value="几乎全新" />
            <el-option label="轻微使用" value="轻微使用" />
            <el-option label="明显使用" value="明显使用" />
          </el-select>
        </el-form-item>
        <el-form-item label="图片">
          <ImageUploader v-model="productForm.productImages" :multiple="true" :limit="9" placeholder="上传图片" />
        </el-form-item>
        <el-form-item label="描述" prop="productDescription">
          <el-input v-model="productForm.productDescription" type="textarea" :rows="6" placeholder="详细描述商品信息" maxlength="2000" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitProduct" :loading="submitting">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getProductList, createProduct } from '@/api/product'
import TheNavbar from '@/components/TheNavbar.vue'
import ImageUploader from '@/components/ImageUploader.vue'

const router = useRouter()
const userStore = useUserStore()

// ===== 图片映射（保留备用）=====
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
}

// ===== 数据 =====
const products = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const totalPages = ref(0)
const currentCategory = ref('')
const searchKeyword = ref('')
const sortBy = ref('newest')

// ===== 当前展示商品 =====
const currentIndex = ref(0)
const currentItem = computed(() => {
  if (products.value.length === 0) return null
  const product = products.value[currentIndex.value]
  return {
    ...product,
    sellerName: product.userName || '校园卖家',
    sellerAvatar: (product.userName || '商')[0],
    rating: '4.8',
    transactions: Math.floor(Math.random() * 50) + 10,
    emoji: getProductEmoji(product),
    discount: product.originalPrice ? `${Math.round((1 - product.price / product.originalPrice) * 100)}% OFF` : null,
  }
})

const currentTags = computed(() => {
  if (!currentItem.value) return []
  const tags = [currentItem.value.category || '商品']
  if (currentItem.value.productCondition) tags.push(currentItem.value.productCondition)
  if (currentItem.value.originalPrice) tags.push('超值')
  return tags.slice(0, 3)
})

function getProductEmoji(product) {
  const name = product?.productName || ''
  const category = product?.category || ''
  if (name.includes('书') || category === '书籍') return '📚'
  if (name.includes('耳机') || name.includes('AirPods')) return '🎧'
  if (name.includes('键盘')) return '⌨️'
  if (name.includes('鼠标')) return '🖱️'
  if (name.includes('手机')) return '📱'
  if (name.includes('平板') || name.includes('iPad')) return '💻'
  if (name.includes('相机')) return '📷'
  if (name.includes('包')) return '🎒'
  if (name.includes('鞋')) return '👟'
  if (name.includes('衣服')) return '👕'
  if (category === '数码') return '💻'
  if (category === '生活') return '☕'
  return '📦'
}

function nextItem() {
  if (products.value.length === 0) return
  currentIndex.value = (currentIndex.value + 1) % products.value.length
}

function previousItem() {
  if (products.value.length === 0) return
  currentIndex.value = (currentIndex.value - 1 + products.value.length) % products.value.length
}

function handleFavorite() { ElMessage.success('已添加到收藏') }
function handleContact() { ElMessage.info('请联系卖家: ' + (currentItem.value?.sellerName || '未知')) }
function handleSearch() { currentPage.value = 1; loadProducts() }
function handleSort() { currentPage.value = 1; loadProducts() }

async function loadProducts() {
  loading.value = true
  try {
    const res = await getProductList({
      category: currentCategory.value || undefined,
      keyword: searchKeyword.value || undefined,
      sortBy: sortBy.value || undefined,
      page: currentPage.value,
      pageSize: pageSize.value,
    })
    if (res.code === 200) {
      products.value = res.data.products || res.data.records || []
      totalPages.value = res.data.totalPages || 0
    }
  } catch { ElMessage.error('加载失败') }
  finally { loading.value = false }
}

function changeCategory(cat) { currentCategory.value = cat; currentPage.value = 1; loadProducts() }
function changePage(p) { if (p < 1 || p > totalPages.value) return; currentPage.value = p; loadProducts(); window.scrollTo({ top: 0, behavior: 'smooth' }) }

// ===== 发布 =====
const showCreateDialog = ref(false)
const submitting = ref(false)
const productFormRef = ref(null)
const productForm = ref({ productName: '', category: '', price: '', originalPrice: '', productCondition: '', productDescription: '', productImages: [] })
const productRules = {
  productName: [{ required: true, message: '请输入名称', trigger: 'blur' }, { min: 2, max: 100, message: '2-100字符', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入售价', trigger: 'blur' }],
  productCondition: [{ required: true, message: '请选择成色', trigger: 'change' }],
  productDescription: [{ required: true, message: '请输入描述', trigger: 'blur' }, { min: 10, max: 2000, message: '10-2000字符', trigger: 'blur' }],
}

async function handleSubmitProduct() {
  if (!productFormRef.value) return
  await productFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      const data = {
        productName: productForm.value.productName,
        category: productForm.value.category,
        price: parseFloat(productForm.value.price),
        originalPrice: productForm.value.originalPrice ? parseFloat(productForm.value.originalPrice) : null,
        productCondition: productForm.value.productCondition,
        productDescription: productForm.value.productDescription,
        productImages: productForm.value.productImages || [],
        userName: userStore.userInfo.userName,
      }
      const res = await createProduct(data)
      if (res.code === 200) {
        ElMessage.success('发布成功')
        showCreateDialog.value = false
        productForm.value = { productName: '', category: '', price: '', originalPrice: '', productCondition: '', productDescription: '', productImages: [] }
        loadProducts()
      }
    } catch { ElMessage.error('发布失败') }
    finally { submitting.value = false }
  })
}

onMounted(() => { loadProducts() })
</script>

<style scoped>
/* ============================================================
   二手市场 — 卡通展示风格
   ============================================================ */
.marketplace-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #f8f9fe 0%, #eef1f9 100%);
}

.main-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  animation: fadeIn 0.6s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* ===== 页面标题 ===== */
.page-title {
  text-align: center;
  margin-bottom: 50px;
}

.page-title-tag {
  font-size: 11px;
  color: #729dee;
  letter-spacing: 4px;
  text-transform: uppercase;
  margin-bottom: 12px;
  font-weight: 600;
}

.page-title h1 {
  font-size: 44px;
  font-weight: 800;
  margin: 0 0 10px;
  background: linear-gradient(135deg, #1e3a5f 0%, #4a90d9 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-title p {
  font-size: 14px;
  color: #8899bb;
  margin: 0;
  letter-spacing: 0.5px;
}

/* ===== 市集容器 ===== */
.market-container {
  background: white;
  border-radius: 20px;
  border: 1px solid #e8edf5;
  overflow: hidden;
  box-shadow: 0 8px 40px rgba(74, 144, 226, 0.08);
}

.market-header {
  padding: 24px 30px;
  border-bottom: 1px solid #e8edf5;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.market-header h2 {
  font-size: 18px;
  font-weight: 700;
  color: #1e3a5f;
  margin: 0;
}

.create-btn {
  background: linear-gradient(135deg, #4a90d9 0%, #357abd 100%);
  color: white;
  border: none;
  padding: 10px 24px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.25s ease;
  box-shadow: 0 4px 14px rgba(74, 144, 226, 0.25);
}

.create-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(74, 144, 226, 0.35);
}

/* ===== 商品展示区域 ===== */
.product-display {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0;
}

.product-visual {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: linear-gradient(135deg, #e8f0fe 0%, #dce8f8 100%);
  border-right: 1px solid #e8edf5;
  min-height: 420px;
  position: relative;
  overflow: hidden;
}

.visual-bg-dots {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(#c5d8f0 1px, transparent 1px);
  background-size: 24px 24px;
  opacity: 0.4;
}

.character-illustration {
  position: relative;
  width: 240px;
  height: 360px;
  z-index: 1;
}

.figure {
  position: absolute;
  left: 50%;
  top: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  height: 100%;
}

/* ===== 帽子 ===== */
.figure-hat {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  top: -8px;
  z-index: 5;
}

.hat-crown {
  width: 44px;
  height: 30px;
  background: linear-gradient(180deg, #5c6bc0 0%, #3f51b5 100%);
  border-radius: 8px 8px 0 0;
  margin: 0 auto;
}

.hat-brim {
  width: 72px;
  height: 8px;
  background: #3f51b5;
  border-radius: 4px;
  margin: -2px auto 0;
}

/* ===== 头部 ===== */
.figure-head {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #ffd54f 0%, #ffb300 100%);
  border-radius: 50%;
  margin: 20px auto 12px;
  position: relative;
  box-shadow: 0 6px 20px rgba(255, 193, 7, 0.2);
}

.eye {
  position: absolute;
  width: 12px;
  height: 14px;
  background: white;
  border-radius: 50%;
  top: 28px;
}

.eye-left { left: 18px; }
.eye-right { right: 18px; }

.pupil {
  width: 7px;
  height: 7px;
  background: #333;
  border-radius: 50%;
  position: absolute;
  top: 3px;
  left: 3px;
  animation: lookAround 4s ease-in-out infinite;
}

@keyframes lookAround {
  0%, 70% { transform: translateX(0); }
  75% { transform: translateX(3px); }
  85% { transform: translateX(0); }
  90% { transform: translateX(-3px); }
  100% { transform: translateX(0); }
}

.blush {
  position: absolute;
  width: 16px;
  height: 10px;
  background: rgba(255, 150, 150, 0.4);
  border-radius: 50%;
  top: 42px;
}

.blush-left { left: 6px; }
.blush-right { right: 6px; }

.figure-mouth {
  position: absolute;
  width: 14px;
  height: 7px;
  border: 2px solid #e67e22;
  border-top: none;
  border-radius: 0 0 14px 14px;
  left: 50%;
  transform: translateX(-50%);
  bottom: 16px;
}

/* ===== 身体 ===== */
.figure-body {
  width: 100px;
  height: 130px;
  background: linear-gradient(135deg, #4a90d9 0%, #357abd 100%);
  border-radius: 18px;
  margin: 0 auto 10px;
  position: relative;
  box-shadow: 0 8px 24px rgba(74, 144, 226, 0.2);
}

.shirt-collab {
  position: absolute;
  width: 30px;
  height: 14px;
  background: white;
  border-radius: 4px;
  top: 12px;
  left: 50%;
  transform: translateX(-50%);
  opacity: 0.2;
}

.shirt-stripe {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 2px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 1px;
}

.figure-arms {
  position: absolute;
  width: 170px;
  height: 24px;
  left: 50%;
  transform: translateX(-50%);
  top: 22px;
}

.figure-arm {
  position: absolute;
  width: 60px;
  height: 20px;
  background: #ffc107;
  border-radius: 20px;
  top: 0;
}

.figure-arm-left {
  left: -66px;
  transform-origin: right center;
  animation: armSwingLeft 2.5s ease-in-out infinite;
}

.figure-arm-right {
  right: -66px;
  transform-origin: left center;
  animation: armSwingRight 2.5s ease-in-out infinite;
}

@keyframes armSwingLeft {
  0%, 100% { transform: rotate(-20deg); }
  50% { transform: rotate(15deg); }
}

@keyframes armSwingRight {
  0%, 100% { transform: rotate(20deg); }
  50% { transform: rotate(-15deg); }
}

/* ===== 腿 ===== */
.figure-legs {
  display: flex;
  gap: 14px;
  justify-content: center;
}

.figure-leg {
  width: 18px;
  height: 45px;
  background: #555;
  border-radius: 0 0 8px 8px;
  position: relative;
}

.shoe {
  position: absolute;
  bottom: -4px;
  left: -4px;
  width: 26px;
  height: 12px;
  background: #333;
  border-radius: 6px 10px 4px 4px;
}

/* ===== 展示物品 ===== */
.item-display {
  position: absolute;
  right: -30px;
  top: 160px;
  width: 110px;
  height: 110px;
  background: white;
  border: 3px solid #ffc107;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 60px;
  box-shadow: 0 10px 30px rgba(255, 193, 7, 0.2);
  animation: itemSway 3s ease-in-out infinite;
  z-index: 2;
}

@keyframes itemSway {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  25% { transform: translateY(6px) rotate(3deg); }
  50% { transform: translateY(0) rotate(0deg); }
  75% { transform: translateY(3px) rotate(-2deg); }
}

.item-display::after {
  content: '';
  position: absolute;
  top: -18px;
  left: 50%;
  transform: translateX(-50%);
  width: 20px;
  height: 18px;
  background: white;
  border: 2px solid #ffc107;
  border-bottom: none;
  border-radius: 10px 10px 0 0;
}

/* ===== 右侧信息 ===== */
.product-info {
  padding: 40px 36px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.product-seller {
  display: flex;
  gap: 14px;
  margin-bottom: 24px;
  align-items: center;
}

.seller-avatar {
  width: 46px;
  height: 46px;
  background: linear-gradient(135deg, #4a90d9, #357abd);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 700;
  font-size: 17px;
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.2);
}

.seller-info h4 {
  font-size: 14px;
  font-weight: 700;
  margin: 0 0 4px;
  color: #1e3a5f;
}

.seller-rating {
  font-size: 12px;
  color: #8899bb;
}

.product-name {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 12px;
  color: #1e3a5f;
  line-height: 1.3;
}

.product-desc {
  font-size: 13px;
  color: #8899bb;
  line-height: 1.7;
  margin-bottom: 16px;
}

.product-tags {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.tag {
  background: #f0f5ff;
  color: #4a90d9;
  padding: 5px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  border: 1px solid #dce8f8;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 24px;
  border-top: 1px solid #e8edf5;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.price-current {
  font-size: 28px;
  font-weight: 800;
  color: #357abd;
  letter-spacing: -0.5px;
}

.price-original {
  font-size: 13px;
  color: #aabbcc;
  text-decoration: line-through;
}

.discount-badge {
  background: #ff6b6b;
  color: white;
  padding: 3px 10px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 700;
}

/* ===== 底部操作栏 ===== */
.market-footer {
  padding: 20px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-top: 1px solid #e8edf5;
  background: #fafbff;
}

.nav-buttons {
  display: flex;
  gap: 10px;
  align-items: center;
}

.nav-btn {
  width: 42px;
  height: 42px;
  border: 1px solid #e8edf5;
  background: white;
  border-radius: 12px;
  cursor: pointer;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  font-weight: 600;
  color: #8899bb;
}

.nav-btn:hover {
  border-color: #4a90d9;
  color: #4a90d9;
  background: #f5f9ff;
  box-shadow: 0 4px 12px rgba(74, 144, 226, 0.1);
}

.nav-btn:active { transform: scale(0.92); }

.counter {
  font-size: 13px;
  color: #8899bb;
  min-width: 60px;
  text-align: center;
  font-weight: 500;
}

.counter span:first-child {
  color: #1e3a5f;
  font-weight: 700;
}

.action-buttons {
  display: flex;
  gap: 12px;
}

.action-btn {
  padding: 10px 24px;
  border: 1px solid #e8edf5;
  background: white;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  color: #555;
}

.action-btn:hover {
  border-color: #4a90d9;
  color: #4a90d9;
}

.like-btn:hover {
  color: #ff6b6b;
  border-color: #ff6b6b;
  background: #fff5f5;
}

.contact-btn {
  background: linear-gradient(135deg, #4a90d9 0%, #357abd 100%);
  color: white;
  border-color: transparent;
  box-shadow: 0 4px 14px rgba(74, 144, 226, 0.2);
}

.contact-btn:hover {
  background: linear-gradient(135deg, #357abd 0%, #2a6cb0 100%);
  border-color: transparent;
  color: white;
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(74, 144, 226, 0.3);
}

/* ===== 响应式 ===== */
@media (max-width: 768px) {
  .product-display { grid-template-columns: 1fr; }

  .product-visual {
    border-right: none;
    border-bottom: 1px solid #e8edf5;
    padding: 30px 20px;
    min-height: 340px;
  }

  .character-illustration { width: 200px; height: 300px; }
  .item-display { width: 80px; height: 80px; font-size: 44px; top: 130px; right: -10px; }
  .item-display::after { width: 16px; height: 14px; top: -14px; }

  .product-info { padding: 24px; }

  .page-title h1 { font-size: 32px; }
  .market-header { flex-direction: column; gap: 16px; align-items: flex-start; }
  .market-footer { flex-direction: column; gap: 16px; }
  .action-buttons { width: 100%; }
  .action-btn { flex: 1; text-align: center; }
}

/* ===== 深色模式 ===== */
[data-theme="dark"] .marketplace-page {
  background: linear-gradient(135deg, #0f1219 0%, #151e2e 100%);
}

[data-theme="dark"] .market-container {
  background: #1a1e2a;
  border-color: #2a3040;
}

[data-theme="dark"] .market-header h2,
[data-theme="dark"] .product-name,
[data-theme="dark"] .seller-info h4 {
  color: #e0e8f0;
}

[data-theme="dark"] .market-header,
[data-theme="dark"] .product-footer,
[data-theme="dark"] .market-footer {
  border-color: #2a3040;
}

[data-theme="dark"] .market-footer {
  background: #181c28;
}

[data-theme="dark"] .product-desc,
[data-theme="dark"] .seller-rating,
[data-theme="dark"] .counter {
  color: #7a8aa0;
}

[data-theme="dark"] .tag {
  background: #1f2840;
  border-color: #2a3550;
  color: #7aaae0;
}

[data-theme="dark"] .nav-btn,
[data-theme="dark"] .action-btn {
  background: #1f2840;
  border-color: #2a3550;
  color: #8a9abd;
}

[data-theme="dark"] .nav-btn:hover {
  border-color: #4a90d9;
  background: #1a2335;
}

[data-theme="dark"] .product-visual {
  background: linear-gradient(135deg, #0f1a2a 0%, #1a2540 100%);
  border-color: #2a3040;
}

[data-theme="dark"] .visual-bg-dots {
  background-image: radial-gradient(#2a3550 1px, transparent 1px);
}

[data-theme="dark"] .page-title h1 {
  background: linear-gradient(135deg, #7aaae0 0%, #4a90d9 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

[data-theme="dark"] .page-title-tag { color: #5a7aaa; }
[data-theme="dark"] .page-title p { color: #5a6a88; }
</style>
