<template>
  <div class="my-activities-container">
    <TheNavbar activeLink="home" />

    <div class="main-content">
      <h2 class="page-title">我的活动</h2>

      <!-- Tab 切换 -->
      <div class="tab-bar">
        <button
          class="tab"
          :class="{ active: activeTab === 'events' }"
          @click="switchTab('events')"
        >
          <el-icon><Calendar /></el-icon>
          已报名活动
        </button>
        <button
          class="tab"
          :class="{ active: activeTab === 'orders' }"
          @click="switchTab('orders')"
        >
          <el-icon><ShoppingBag /></el-icon>
          购买记录
        </button>
      </div>

      <!-- 活动列表 -->
      <div v-if="activeTab === 'events'" class="list-area" v-loading="eventsLoading">
        <div v-if="events.length === 0 && !eventsLoading" class="empty-state">
          <div class="empty-icon-wrap">
            <el-icon :size="48"><Calendar /></el-icon>
          </div>
          <p class="empty-text">还没有报名任何活动</p>
          <button class="btn-action" @click="router.push('/events')">去看看</button>
        </div>

        <div
          v-for="(event, idx) in events"
          :key="event.eventId"
          class="event-card"
          :style="{ animationDelay: (idx * 40) + 'ms' }"
          @click="router.push(`/events/${event.eventId}`)"
        >
          <div class="event-status">
            <span class="status-dot" :class="'sd-' + (event.status || 'upcoming')"></span>
            {{ getStatusText(event.status) }}
          </div>
          <h3 class="event-title">{{ event.title }}</h3>
          <div class="event-meta">
            <span class="meta-item">
              <el-icon><Clock /></el-icon>
              {{ formatTime(event.eventTime) }}
            </span>
            <span class="meta-item">
              <el-icon><Location /></el-icon>
              {{ event.location || '待定' }}
            </span>
          </div>
        </div>

        <PaginationBar
          v-if="eventsTotalPages > 1"
          :current-page="eventsPage"
          :total-pages="eventsTotalPages"
          @change="changeEventsPage"
        />
      </div>

      <!-- 订单列表 -->
      <div v-if="activeTab === 'orders'" class="list-area" v-loading="ordersLoading">
        <div v-if="orders.length === 0 && !ordersLoading" class="empty-state">
          <div class="empty-icon-wrap">
            <el-icon :size="48"><ShoppingBag /></el-icon>
          </div>
          <p class="empty-text">还没有购买过商品</p>
          <button class="btn-action" @click="router.push('/marketplace')">去逛逛</button>
        </div>

        <div
          v-for="(order, idx) in orders"
          :key="order.orderId"
          class="order-card"
          :style="{ animationDelay: (idx * 40) + 'ms' }"
          @click="router.push(`/marketplace/${order.productId}`)"
        >
          <div class="order-left">
            <img
              v-if="order.productImage"
              :src="order.productImage"
              class="order-img"
              :alt="order.productName"
            />
            <div v-else class="order-img-placeholder">📦</div>
          </div>
          <div class="order-center">
            <h4 class="order-name">{{ order.productName }}</h4>
            <span class="order-no">订单号: {{ order.orderNo }}</span>
          </div>
          <div class="order-right">
            <span class="order-price">¥{{ order.price }}</span>
            <span class="order-status" :class="'os-' + (order.status || 'pending_payment')">
              {{ getOrderStatusText(order.status) }}
            </span>
          </div>
        </div>

        <PaginationBar
          v-if="ordersTotalPages > 1"
          :current-page="ordersPage"
          :total-pages="ordersTotalPages"
          @change="changeOrdersPage"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, ShoppingBag, Clock, Location } from '@element-plus/icons-vue'
import { getMyRegistrations } from '@/api/event'
import { getMyOrders } from '@/api/product'
import TheNavbar from '@/components/TheNavbar.vue'
import PaginationBar from '@/components/PaginationBar.vue'

const router = useRouter()

// Tab
const activeTab = ref('events')

// 活动数据
const events = ref([])
const eventsLoading = ref(false)
const eventsPage = ref(1)
const eventsTotalPages = ref(0)

// 订单数据
const orders = ref([])
const ordersLoading = ref(false)
const ordersPage = ref(1)
const ordersTotalPages = ref(0)

const switchTab = (tab) => {
  activeTab.value = tab
  if (tab === 'orders' && orders.value.length === 0) {
    loadOrders()
  }
}

// 加载活动
const loadEvents = async () => {
  eventsLoading.value = true
  try {
    const res = await getMyRegistrations({ page: eventsPage.value, pageSize: 10 })
    if (res.code === 200) {
      events.value = res.data.events || []
      eventsTotalPages.value = res.data.totalPages || 0
    }
  } catch (e) {
    ElMessage.error('加载活动失败')
  } finally {
    eventsLoading.value = false
  }
}

// 加载订单
const loadOrders = async () => {
  ordersLoading.value = true
  try {
    const res = await getMyOrders({ page: ordersPage.value, pageSize: 10 })
    if (res.code === 200) {
      orders.value = res.data.orders || []
      ordersTotalPages.value = res.data.totalPages || 0
    }
  } catch (e) {
    ElMessage.error('加载订单失败')
  } finally {
    ordersLoading.value = false
  }
}

const changeEventsPage = (page) => {
  eventsPage.value = page
  loadEvents()
}

const changeOrdersPage = (page) => {
  ordersPage.value = page
  loadOrders()
}

// 辅助函数
const formatTime = (time) => {
  if (!time) return '待定'
  return new Date(time).toLocaleString('zh-CN')
}

const getStatusText = (status) => ({
  upcoming: '即将开始',
  ongoing: '进行中',
  ended: '已结束',
  cancelled: '已取消'
})[status] || '未知'

const getOrderStatusText = (status) => ({
  pending_payment: '待付款',
  paid: '已付款',
  completed: '已完成',
  cancelled: '已取消'
})[status] || '未知'

onMounted(() => {
  loadEvents()
})
</script>

<style scoped>
.my-activities-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  max-width: var(--content-narrow-width);
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl) var(--space-3xl);
  animation: fadeIn var(--transition-slow) both;
}

.page-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 var(--space-xl);
  padding-left: 14px;
  position: relative;
}

.page-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 4px;
  width: 4px;
  height: 28px;
  background: var(--color-primary);
  border-radius: 2px;
}

/* Tab 栏 */
.tab-bar {
  display: flex;
  gap: var(--gap-tab);
  margin-bottom: var(--space-xl);
}

.tab {
  display: flex;
  align-items: center;
  gap: 6px;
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

/* 列表区域 */
.list-area {
  min-height: 300px;
}

/* 空状态 */
.btn-action {
  background: var(--color-primary);
  color: var(--color-on-primary);
  border: none;
  border-radius: var(--radius-full);
  padding: 10px 28px;
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: background var(--transition-fast), transform var(--transition-fast);
}

.btn-action:hover {
  background: var(--color-primary-dark);
  box-shadow: var(--shadow-glow);
}

.btn-action:active {
  transform: scale(0.97);
}

/* 活动卡片 */
.event-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  margin-bottom: var(--space-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
  animation: slideUp var(--transition-slow) both;
}

.event-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-sm);
  transform: translateX(2px);
}

.event-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  color: var(--color-text-muted);
  margin-bottom: var(--space-sm);
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}

.sd-upcoming { background: var(--color-blue); }
.sd-ongoing { background: var(--color-jade); }
.sd-ended { background: var(--color-text-placeholder); }
.sd-cancelled { background: var(--color-danger); }

.event-title {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-sm);
  line-height: 1.4;
}

.event-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-lg);
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: var(--text-sm);
  color: var(--color-text-muted);
}

.meta-item .el-icon {
  font-size: 14px;
}

/* 订单卡片 */
.order-card {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-md) var(--space-lg);
  margin-bottom: var(--space-sm);
  cursor: pointer;
  transition: all var(--transition-fast);
  animation: slideUp var(--transition-slow) both;
}

.order-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-sm);
  transform: translateX(2px);
}

.order-left {
  flex-shrink: 0;
}

.order-img {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  object-fit: cover;
}

.order-img-placeholder {
  width: 56px;
  height: 56px;
  border-radius: var(--radius-md);
  background: var(--color-surface-2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.order-center {
  flex: 1;
  min-width: 0;
}

.order-name {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
  margin: 0 0 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-no {
  font-size: var(--text-xs);
  color: var(--color-text-placeholder);
}

.order-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;
}

.order-price {
  font-size: var(--text-lg);
  font-weight: var(--font-extrabold);
  color: var(--color-primary);
}

.order-status {
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  padding: 2px 10px;
  border-radius: var(--radius-xs);
}

.os-pending_payment { color: var(--color-amber); background: var(--tag-amber-bg); }
.os-paid { color: var(--color-blue); background: var(--tag-blue-bg); }
.os-completed { color: var(--color-jade); background: var(--tag-jade-bg); }
.os-cancelled { color: var(--color-text-muted); background: var(--color-surface-2); }

/* 响应式 */
@media (max-width: 767px) {
  .main-content {
    padding: var(--space-lg) var(--space-md) var(--space-xl);
  }

  .page-title {
    font-size: var(--text-2xl);
  }

  .tab-bar {
    flex-wrap: wrap;
  }

  .event-meta {
    flex-direction: column;
    gap: var(--space-sm);
  }

  .order-card {
    flex-wrap: wrap;
  }

  .order-right {
    flex-direction: row;
    align-items: center;
    gap: var(--space-md);
    width: 100%;
    justify-content: space-between;
    padding-top: var(--space-sm);
    border-top: 1px solid var(--color-border-light);
  }
}
</style>
