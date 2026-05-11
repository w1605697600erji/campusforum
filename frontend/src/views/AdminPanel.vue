<template>
  <div class="admin-container">
    <TheNavbar activeLink="home" />

    <div class="main-content">
      <h2 class="page-title">管理后台</h2>

      <!-- 统计卡片 -->
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">📝</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalPosts }}</div>
            <div class="stat-label">总帖子数</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon">💬</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalReplies }}</div>
            <div class="stat-label">总回复数</div>
          </div>
        </div>
        <div class="stat-card highlight">
          <div class="stat-icon">🔥</div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayPosts }}</div>
            <div class="stat-label">今日新增</div>
          </div>
        </div>
      </div>

      <!-- 用户管理 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">用户管理</h3>
          <el-button size="small" @click="loadUsers" :loading="loadingUsers">刷新</el-button>
        </div>
        <el-table :data="users" style="width: 100%" v-loading="loadingUsers" stripe>
          <el-table-column prop="userName" label="用户名" width="150" />
          <el-table-column prop="userEmail" label="邮箱" width="200" />
          <el-table-column prop="role" label="角色" width="100">
            <template #default="{ row }">
              <el-tag :type="row.role === 'admin' ? 'danger' : row.role === 'boss' ? 'warning' : 'success'" size="small">
                {{ getRoleText(row.role) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'active' || !row.status ? 'success' : 'danger'" size="small">
                {{ row.status === 'active' || !row.status ? '正常' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="userRegisterTime" label="注册时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.userRegisterTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button
                v-if="row.role !== 'boss'"
                size="small"
                :type="row.status === 'disabled' ? 'success' : 'warning'"
                @click="handleToggleStatus(row)"
              >
                {{ row.status === 'disabled' ? '启用' : '禁用' }}
              </el-button>
              <el-button
                v-if="row.role !== 'boss' && row.role !== 'admin'"
                size="small"
                type="danger"
                @click="handleDeleteUser(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 帖子管理 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">帖子管理</h3>
          <el-button size="small" @click="loadPosts" :loading="loadingPosts">刷新</el-button>
        </div>
        <el-table :data="posts" style="width: 100%" v-loading="loadingPosts" stripe>
          <el-table-column prop="postId" label="ID" width="70" />
          <el-table-column prop="postTitle" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="userName" label="作者" width="120" />
          <el-table-column prop="category" label="分类" width="80">
            <template #default="{ row }">
              <el-tag size="small">{{ row.category || '其他' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="发布时间" width="120">
            <template #default="{ row }">
              {{ formatDateShort(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button size="small" type="danger" @click="handleDeletePost(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        <div class="pagination-wrapper" v-if="postTotalPages > 1">
          <el-pagination
            background
            layout="prev, pager, next"
            :total="postTotalPages * postPageSize"
            :page-size="postPageSize"
            :current-page="postCurrentPage"
            @current-change="changePostPage"
          />
        </div>
      </div>

      <!-- 资讯管理 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">资讯管理</h3>
          <div>
            <el-button size="small" type="primary" @click="showNewsDialog = true">发布资讯</el-button>
            <el-button size="small" @click="loadNews" :loading="loadingNews">刷新</el-button>
          </div>
        </div>
        <el-table :data="newsList" style="width: 100%" v-loading="loadingNews" stripe>
          <el-table-column prop="newsId" label="ID" width="70" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="category" label="分类" width="80">
            <template #default="{ row }">
              <el-tag size="small">{{ getNewsCategoryText(row.category) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="isPublished" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.isPublished ? 'success' : 'info'" size="small">
                {{ row.isPublished ? '已发布' : '草稿' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="120">
            <template #default="{ row }">
              {{ formatDateShort(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button size="small" :type="row.isPublished ? 'warning' : 'success'" @click="handleTogglePublish(row)">
                {{ row.isPublished ? '下架' : '发布' }}
              </el-button>
              <el-button size="small" type="danger" @click="handleDeleteNews(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 活动管理 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">活动管理</h3>
          <el-button size="small" @click="loadEvents" :loading="loadingEvents">刷新</el-button>
        </div>
        <el-table :data="eventsList" style="width: 100%" v-loading="loadingEvents" stripe>
          <el-table-column prop="eventId" label="ID" width="70" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 'upcoming' ? 'primary' : row.status === 'ongoing' ? 'success' : 'info'" size="small">
                {{ row.status === 'upcoming' ? '未开始' : row.status === 'ongoing' ? '进行中' : row.status === 'ended' ? '已结束' : '已取消' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="currentParticipants" label="参与人数" width="100" />
          <el-table-column prop="eventTime" label="活动时间" width="120">
            <template #default="{ row }">
              {{ formatDateShort(row.eventTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="openEditEvent(row)">
                编辑
              </el-button>
              <el-button size="small" type="danger" @click="handleDeleteEvent(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 编辑活动对话框 -->
    <el-dialog v-model="showEventDialog" title="编辑活动" width="600px" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="eventForm" label-width="100px">
        <el-form-item label="活动标题">
          <el-input v-model="eventForm.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-form-item label="活动内容">
          <el-input v-model="eventForm.content" type="textarea" :rows="5" placeholder="请输入活动详情" />
        </el-form-item>
        <el-form-item label="活动地点">
          <el-input v-model="eventForm.location" placeholder="请输入活动地点" />
        </el-form-item>
        <el-form-item label="活动时间">
          <el-date-picker
            v-model="eventForm.eventTime"
            type="datetime"
            placeholder="选择活动时间"
            style="width: 100%"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="主办方">
          <el-input v-model="eventForm.organizer" placeholder="请输入主办方名称" />
        </el-form-item>
        <el-form-item label="最大人数">
          <el-input-number v-model="eventForm.maxParticipants" :min="0" :max="9999" style="width: 100%" />
        </el-form-item>
        <el-form-item label="活动状态">
          <el-select v-model="eventForm.status" style="width: 100%">
            <el-option label="即将开始" value="upcoming" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="ended" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEventDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEvent" :loading="savingEvent">保存</el-button>
      </template>
    </el-dialog>

    <!-- 发布资讯对话框 -->
    <el-dialog v-model="showNewsDialog" title="发布资讯" width="600px">
      <el-form :model="newsForm" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="newsForm.title" placeholder="请输入资讯标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="newsForm.category" placeholder="选择分类">
            <el-option label="综合" value="general" />
            <el-option label="学术" value="academic" />
            <el-option label="活动" value="activity" />
            <el-option label="通知" value="notice" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input v-model="newsForm.summary" type="textarea" :rows="2" placeholder="请输入摘要" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="newsForm.content" type="textarea" :rows="8" placeholder="请输入资讯内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewsDialog = false">取消</el-button>
        <el-button type="primary" @click="handleCreateNews" :loading="creatingNews">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getStats, getAllUsers, updateUserStatus, deleteUser, getAllPosts, adminDeletePost } from '@/api/admin'
import { getAllNews, createNews, updateNews, deleteNews } from '@/api/news'
import { getEventList, updateEvent, deleteEvent } from '@/api/event'
import TheNavbar from '@/components/TheNavbar.vue'

const userStore = useUserStore()

const stats = ref({
  totalUsers: 0,
  totalPosts: 0,
  totalReplies: 0,
  todayPosts: 0
})

const users = ref([])
const loadingUsers = ref(false)

const posts = ref([])
const loadingPosts = ref(false)
const postCurrentPage = ref(1)
const postPageSize = ref(20)
const postTotalPages = ref(0)

const newsList = ref([])
const loadingNews = ref(false)
const showNewsDialog = ref(false)
const creatingNews = ref(false)
const newsForm = ref({ title: '', category: 'general', summary: '', content: '' })

const eventsList = ref([])
const loadingEvents = ref(false)
const showEventDialog = ref(false)
const savingEvent = ref(false)
const editingEvent = ref(null)
const eventForm = ref({ title: '', content: '', location: '', eventTime: '', organizer: '', maxParticipants: 0, status: 'upcoming' })

const getRoleText = (role) => {
  const map = { 'admin': '管理员', 'boss': '超级管理员', 'user': '普通用户' }
  return map[role] || '未知'
}

const getNewsCategoryText = (category) => ({
  general: '综合',
  academic: '学术',
  activity: '活动',
  notice: '通知'
})[category] || '综合'

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString('zh-CN')
}

const loadStats = async () => {
  try {
    const res = await getStats()
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (error) {
  }
}

const loadUsers = async () => {
  loadingUsers.value = true
  try {
    const res = await getAllUsers()
    if (res.code === 200) {
      users.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loadingUsers.value = false
  }
}

const handleToggleStatus = async (user) => {
  const newStatus = user.status === 'disabled' ? 'active' : 'disabled'
  const action = newStatus === 'disabled' ? '禁用' : '启用'

  try {
    await ElMessageBox.confirm(`确定要${action}用户 ${user.userName} 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await updateUserStatus(user.userName, newStatus)
    if (res.code === 200) {
      ElMessage.success(`${action}成功`)
      user.status = newStatus
    } else {
      ElMessage.error(res.message || `${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${action}失败`)
    }
  }
}

const handleDeleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户 ${user.userName} 吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await deleteUser(user.userName)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      users.value = users.value.filter(u => u.userName !== user.userName)
      stats.value.totalUsers--
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const loadPosts = async () => {
  loadingPosts.value = true
  try {
    const res = await getAllPosts({ page: postCurrentPage.value, pageSize: postPageSize.value })
    if (res.code === 200) {
      posts.value = res.data.posts || []
      postTotalPages.value = res.data.totalPages || 0
    }
  } catch (error) {
    ElMessage.error('加载帖子列表失败')
  } finally {
    loadingPosts.value = false
  }
}

const changePostPage = (page) => {
  postCurrentPage.value = page
  loadPosts()
}

const handleDeletePost = async (post) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子「${post.postTitle}」吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })

    const res = await adminDeletePost(post.postId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      posts.value = posts.value.filter(p => p.postId !== post.postId)
      stats.value.totalPosts--
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const formatDateShort = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

const loadNews = async () => {
  loadingNews.value = true
  try {
    const res = await getAllNews({ page: 1, pageSize: 50 })
    if (res.code === 200) {
      newsList.value = res.data.news || []
    }
  } catch (error) {
    ElMessage.error('加载资讯列表失败')
  } finally {
    loadingNews.value = false
  }
}

const handleCreateNews = async () => {
  if (!newsForm.value.title || !newsForm.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  creatingNews.value = true
  try {
    const res = await createNews({ ...newsForm.value, isPublished: 1 })
    if (res.code === 200) {
      ElMessage.success('发布成功')
      showNewsDialog.value = false
      newsForm.value = { title: '', category: 'general', summary: '', content: '' }
      loadNews()
    } else {
      ElMessage.error(res.message || '发布失败')
    }
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    creatingNews.value = false
  }
}

const handleTogglePublish = async (news) => {
  try {
    const res = await updateNews(news.newsId, { isPublished: news.isPublished ? 0 : 1 })
    if (res.code === 200) {
      ElMessage.success('操作成功')
      news.isPublished = news.isPublished ? 0 : 1
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDeleteNews = async (news) => {
  try {
    await ElMessageBox.confirm(`确定要删除资讯「${news.title}」吗？`, '警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const res = await deleteNews(news.newsId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      newsList.value = newsList.value.filter(n => n.newsId !== news.newsId)
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const loadEvents = async () => {
  loadingEvents.value = true
  try {
    const res = await getEventList({ page: 1, pageSize: 50 })
    if (res.code === 200) {
      eventsList.value = res.data.events || []
    }
  } catch (error) {
    ElMessage.error('加载活动列表失败')
  } finally {
    loadingEvents.value = false
  }
}

const handleDeleteEvent = async (event) => {
  try {
    await ElMessageBox.confirm(`确定要删除活动「${event.title}」吗？`, '警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })
    const res = await deleteEvent(event.eventId)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      eventsList.value = eventsList.value.filter(e => e.eventId !== event.eventId)
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除失败')
  }
}

const openEditEvent = (event) => {
  editingEvent.value = event
  eventForm.value = {
    title: event.title || '',
    content: event.content || '',
    location: event.location || '',
    eventTime: event.eventTime || '',
    organizer: event.organizer || '',
    maxParticipants: event.maxParticipants || 0,
    status: event.status || 'upcoming'
  }
  showEventDialog.value = true
}

const handleSaveEvent = async () => {
  if (!eventForm.value.title) {
    ElMessage.warning('请填写活动标题')
    return
  }
  savingEvent.value = true
  try {
    const res = await updateEvent(editingEvent.value.eventId, { ...eventForm.value })
    if (res.code === 200) {
      ElMessage.success('保存成功')
      showEventDialog.value = false
      loadEvents()
    } else {
      ElMessage.error(res.message || '保存失败')
    }
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    savingEvent.value = false
  }
}

onMounted(() => {
  loadStats()
  loadUsers()
  loadPosts()
  loadNews()
  loadEvents()
})
</script>

<style scoped>
.admin-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  max-width: 1120px;
  margin: var(--space-2xl) auto;
  padding: 0 var(--space-xl);
  animation: fadeIn var(--transition-slow) both;
}

.page-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin-bottom: var(--space-2xl);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.page-title::before {
  content: '';
  width: 4px;
  height: 28px;
  background: var(--color-primary);
  border-radius: 2px;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-xl);
  margin-bottom: var(--space-2xl);
}

.stat-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  transition: box-shadow var(--transition-base), transform var(--transition-base), border-color var(--transition-fast);
  animation: slideUp var(--transition-slow) both;
}

.stat-card:nth-child(2) { animation-delay: 60ms; }
.stat-card:nth-child(3) { animation-delay: 120ms; }
.stat-card:nth-child(4) { animation-delay: 180ms; }

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
  border-color: var(--color-primary);
}

.stat-card.highlight {
  border-left: 4px solid var(--color-primary);
}

.stat-icon {
  font-size: 32px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.stat-label {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
}

.section-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  margin-bottom: var(--space-xl);
  animation: slideUp var(--transition-slow) both;
}

.section-card:nth-child(2) { animation-delay: 60ms; }
.section-card:nth-child(3) { animation-delay: 120ms; }
.section-card:nth-child(4) { animation-delay: 180ms; }
.section-card:nth-child(5) { animation-delay: 240ms; }

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-lg);
}

.section-title {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
}

:deep(.el-table) {
  border-radius: var(--radius-md);
  overflow: hidden;
}

:deep(.el-table th) {
  background: var(--color-bg);
  color: var(--color-text-primary);
  font-weight: var(--font-semibold);
}

:deep(.el-table--striped .el-table__body tr.el-table__row--striped td.el-table__cell) {
  background: var(--color-bg);
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: var(--space-xl) 0 4px;
}

:deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
  background: var(--color-primary);
}

@media (max-width: 767px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .main-content {
    padding: 0 var(--space-md);
    margin: var(--space-xl) auto;
  }
}
</style>
