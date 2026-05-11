<template>
  <div class="post-detail-container">
    <!-- 导航栏 -->
    <TheNavbar activeLink="home" />

    <!-- 主内容 -->
    <div class="main-content" v-loading="loading">
      <div class="content-grid">
        <!-- 左侧：帖子详情 + 回复 -->
        <div class="post-main">
          <!-- 帖子内容 -->
          <div class="post-card" v-if="post">
            <div class="post-header">
              <div class="post-meta-top">
                <span class="post-tag" :class="getTagClass(post.category)">
                  {{ post.category }}
                </span>
                <span class="post-time">{{ formatTime(post.createTime) }}</span>
              </div>
              <h1 class="post-title">{{ post.postTitle }}</h1>
              <div class="post-author-info">
                <template v-if="post.isAnonymous === 1">
                  <div class="avatar avatar-anon">匿</div>
                  <div class="author-details">
                    <span class="author-name">匿名用户</span>
                    <span class="publish-time">发布于 {{ formatFullTime(post.createTime) }}</span>
                  </div>
                </template>
                <template v-else>
                  <div class="avatar" :class="getAvatarClass(post.category)">
                    {{ post.userName?.[0] || 'U' }}
                  </div>
                  <div class="author-details">
                    <span class="author-name">{{ post.userName }}</span>
                    <span class="publish-time">发布于 {{ formatFullTime(post.createTime) }}</span>
                  </div>
                </template>
              </div>
            </div>

            <div class="post-body">
              <p class="post-content">{{ post.postContent }}</p>
            </div>

            <div class="post-footer">
              <div class="post-stats">
                <span class="stat-item" @click="handleLike">
                  <el-icon class="stat-icon" :class="{ liked: isLiked }"><Star /></el-icon>
                  <span class="stat-text">{{ likeCount }}</span>
                </span>
                <span class="stat-item" @click="handleFavorite">
                  <el-icon class="stat-icon" :class="{ favorited: isFavorited }"><Collection /></el-icon>
                  <span class="stat-text">{{ favoriteCount }}</span>
                </span>
                <span class="stat-item">
                  <el-icon class="stat-icon"><ChatDotRound /></el-icon>
                  <span class="stat-text">{{ countReplies(replies) }}</span>
                </span>
                <span class="stat-item">
                  <el-icon class="stat-icon"><View /></el-icon>
                  <span class="stat-text">{{ post.viewCount || 0 }}</span>
                </span>
              </div>
              
              <div class="post-actions" v-if="canManagePost">
                <el-button size="small" @click="openEditDialog">
                  编辑
                </el-button>
                <el-button type="danger" size="small" @click="handleDeletePost">
                  删除帖子
                </el-button>
              </div>
            </div>
          </div>

          <!-- 回复区域 -->
          <div class="replies-section">
            <div class="section-header">
              <h2 class="section-title">回复 ({{ countReplies(replies) }})</h2>
            </div>

            <!-- 回复列表 -->
            <div class="replies-list">
              <div v-if="replies.length === 0" class="empty-replies">
                <el-icon class="empty-icon"><ChatLineSquare /></el-icon>
                <p class="empty-text">暂无回复，快来抢沙发吧！</p>
              </div>

              <!-- 递归渲染回复 -->
              <ReplyItem
                v-for="reply in replies"
                :key="reply.replyId"
                :reply="reply"
                :depth="0"
                :current-user="userStore.userInfo.userName"
                :is-admin="isAdmin"
                @reply="replyTo"
                @delete="handleDeleteReply"
              />
            </div>

            <!-- 回复框 -->
            <div class="reply-form">
              <div v-if="replyingTo" class="reply-to-hint">
                回复 @{{ replyingTo.userName }}：
                <span class="reply-to-content">{{ replyingTo.replyContent?.substring(0, 50) }}{{ replyingTo.replyContent?.length > 50 ? '...' : '' }}</span>
                <span class="reply-to-cancel" @click="cancelReply">取消</span>
              </div>
              <el-input
                v-model="replyContent"
                type="textarea"
                :rows="4"
                :placeholder="replyingTo ? `回复 @${replyingTo.userName}...` : '写下你的回复...'"
                maxlength="1000"
                show-word-limit
              />
              <div class="reply-form-footer">
                <span class="reply-tip">文明交流，理性发言</span>
                <el-button
                  type="primary"
                  @click="handleSubmitReply"
                  :loading="submitting"
                  :disabled="!replyContent.trim()"
                >
                  发布回复
                </el-button>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧：侧边栏 -->
        <aside class="sidebar">
          <!-- 用户信息卡 -->
          <div class="sidebar-card user-sidebar-card">
            <div class="user-card">
              <div class="user-avatar-ring">
                <div class="user-avatar">
                  <span class="avatar-letter">{{ userStore.userInfo.userName?.[0] || 'U' }}</span>
                </div>
              </div>
              <div class="user-name">{{ userStore.userInfo.userName }}</div>
              <div class="user-bio">{{ userBio || '这个人很懒，什么都没写' }}</div>
            </div>
          </div>

          <!-- 相关推荐 -->
          <div class="sidebar-card related-posts-card">
            <div class="card-header">
              <el-icon class="header-icon"><Collection /></el-icon>
              <span>相关推荐</span>
            </div>
            <div class="related-list">
              <div v-if="relatedPosts.length === 0" class="empty-hint">暂无相关帖子</div>
              <div
                class="related-item"
                v-for="rp in relatedPosts"
                :key="rp.postId"
                @click="viewRelatedPost(rp.postId)"
              >
                <div class="related-title">{{ rp.postTitle }}</div>
                <span class="related-category">{{ rp.category }}</span>
              </div>
            </div>
          </div>
        </aside>
      </div>
    </div>

    <!-- 编辑帖子对话框 -->
    <el-dialog
      v-model="showEditDialog"
      title="编辑帖子"
      width="600px"
      :close-on-click-modal="false"
      destroy-on-close
    >
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="80px">
        <el-form-item label="标题" prop="postTitle">
          <el-input v-model="editForm.postTitle" placeholder="请输入帖子标题" maxlength="200" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="editForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="学习" value="学习" />
            <el-option label="生活" value="生活" />
            <el-option label="技术" value="技术" />
            <el-option label="二手" value="二手" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="postContent">
          <el-input
            v-model="editForm.postContent"
            type="textarea"
            :rows="8"
            placeholder="请输入帖子内容"
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showEditDialog = false">取消</el-button>
          <el-button type="primary" @click="handleUpdatePost" :loading="updating">
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ChatDotRound, Star, View, ChatLineSquare, Collection } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPostById, getPostList, deletePost, updatePost } from '@/api/post'
import { getUserProfile } from '@/api/user'
import { getReplyTree, createReply, deleteReply } from '@/api/reply'
import { adminDeleteReply } from '@/api/admin'
import { toggleLike, checkLikeStatus } from '@/api/like'
import { toggleFavorite, checkFavoriteStatus } from '@/api/favorite'
import TheNavbar from '@/components/TheNavbar.vue'
import ReplyItem from '@/components/ReplyItem.vue'
import { formatTime, getTagClass, getAvatarClass } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const isAdmin = computed(() => ['admin', 'boss'].includes(userStore.userInfo.role))

// 数据
const loading = ref(false)
const submitting = ref(false)
const updating = ref(false)
const post = ref(null)
const replies = ref([]) // 树形回复
const replyContent = ref('')
const replyingTo = ref(null) // 回复目标
const isLiked = ref(false)
const likeCount = ref(0)
const isFavorited = ref(false)
const favoriteCount = ref(0)
const liking = ref(false)
const favoriting = ref(false)

// 相关推荐
const relatedPosts = ref([])
const userBio = ref('')

// 编辑相关
const showEditDialog = ref(false)
const editFormRef = ref(null)
const editForm = ref({
  postTitle: '',
  category: '',
  postContent: ''
})
const editRules = {
  postTitle: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 5, max: 200, message: '长度在 5 到 200 个字符', trigger: 'blur' }
  ],
  category: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ],
  postContent: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, max: 5000, message: '长度在 10 到 5000 个字符', trigger: 'blur' }
  ]
}

//  postId
const postId = computed(() => parseInt(route.params.id))

// 是否可以管理帖子（作者或管理员）
const canManagePost = computed(() => {
  if (!post.value) return false
  const userName = userStore.userInfo.userName
  const userRole = userStore.userInfo.role
  return post.value.userName === userName || 
         userRole === 'admin' || 
         userRole === 'boss'
})

const formatFullTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

// 计算总回复数（包括子回复）
const countReplies = (replyList) => {
  let count = 0
  for (const reply of replyList) {
    count++
    if (reply.children && reply.children.length > 0) {
      count += countReplies(reply.children)
    }
  }
  return count
}


// 加载帖子详情
const loadPostDetail = async () => {
  loading.value = true
  try {
    const res = await getPostById(postId.value)
    if (res.code === 200) {
      post.value = res.data
      // 检查点赞状态
      checkUserLikeStatus()
      // 加载相关推荐
      loadRelatedPosts()
    } else {
      ElMessage.error(res.message || '加载失败')
    }
  } catch (error) {
    ElMessage.error('加载帖子详情失败')
  } finally {
    loading.value = false
  }
}

// 加载相关推荐
const loadRelatedPosts = async () => {
  if (!post.value?.category) return
  try {
    const res = await getPostList({ category: post.value.category, page: 1, pageSize: 4 })
    if (res.code === 200) {
      relatedPosts.value = (res.data.posts || [])
        .filter(p => p.postId !== postId.value)
        .slice(0, 3)
    }
  } catch (error) {
  }
}

// 跳转到相关帖子
const viewRelatedPost = (id) => {
  router.push(`/forum/post/${id}`)
}

// 加载回复列表（树形结构）
const loadReplies = async () => {
  try {
    const res = await getReplyTree(postId.value)
    if (res.code === 200) {
      replies.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载回复失败')
  }
}

// 检查用户是否已点赞
const checkUserLikeStatus = async () => {
  try {
    const res = await checkLikeStatus(postId.value, userStore.userInfo.userName)
    if (res.code === 200) {
      isLiked.value = res.data.isLiked
      likeCount.value = res.data.likeCount
    }
  } catch (error) {
  }
}

// 处理点赞
const handleLike = async () => {
  if (liking.value) return
  liking.value = true
  try {
    const res = await toggleLike(postId.value, userStore.userInfo.userName)
    if (res.code === 200) {
      isLiked.value = res.data.isLiked
      likeCount.value = res.data.likeCount
      ElMessage.success(isLiked.value ? '点赞成功' : '已取消点赞')
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    liking.value = false
  }
}

// 检查用户是否已收藏
const checkUserFavoriteStatus = async () => {
  try {
    const res = await checkFavoriteStatus(postId.value, userStore.userInfo.userName)
    if (res.code === 200) {
      isFavorited.value = res.data.isFavorited
      favoriteCount.value = res.data.favoriteCount
    }
  } catch (error) {
    // silent
  }
}

// 处理收藏
const handleFavorite = async () => {
  if (favoriting.value) return
  favoriting.value = true
  try {
    const res = await toggleFavorite(postId.value, userStore.userInfo.userName)
    if (res.code === 200) {
      isFavorited.value = res.data.isFavorited
      favoriteCount.value = res.data.favoriteCount
      ElMessage.success(isFavorited.value ? '收藏成功' : '已取消收藏')
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    favoriting.value = false
  }
}

// 回复某人
const replyTo = (reply) => {
  replyingTo.value = reply
  replyContent.value = ''
}

// 取消回复
const cancelReply = () => {
  replyingTo.value = null
}

// 提交回复
const handleSubmitReply = async () => {
  if (!replyContent.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  submitting.value = true
  try {
    const replyData = {
      tieId: postId.value,
      userName: userStore.userInfo.userName,
      replyContent: replyContent.value.trim(),
      parentReplyId: replyingTo.value?.replyId || null
    }

    const res = await createReply(replyData)

    if (res.code === 200) {
      ElMessage.success('回复成功')
      replyContent.value = ''
      replyingTo.value = null
      // 重新加载回复列表
      await loadReplies()
    } else {
      ElMessage.error(res.message || '回复失败')
    }
  } catch (error) {
    ElMessage.error('回复失败')
  } finally {
    submitting.value = false
  }
}

// 删除回复
const handleDeleteReply = (reply) => {
  const isOwnReply = reply.userName === userStore.userInfo.userName
  const msg = (!isOwnReply && isAdmin.value)
    ? '确定要以管理员身份删除这条回复吗？'
    : '确定要删除这条回复吗？'

  ElMessageBox.confirm(msg, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const useAdminApi = isAdmin.value && !isOwnReply
      const res = useAdminApi
        ? await adminDeleteReply(reply.replyId)
        : await deleteReply(reply.replyId, userStore.userInfo.userName)
      if (res.code === 200) {
        ElMessage.success('删除成功')
        await loadReplies()
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 删除帖子
const handleDeletePost = () => {
  ElMessageBox.confirm('确定要删除这个帖子吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定删除',
    cancelButtonText: '取消',
    type: 'error'
  }).then(async () => {
    try {
      const res = await deletePost(
        postId.value,
        userStore.userInfo.userName,
        userStore.userInfo.role
      )

      if (res.code === 200) {
        ElMessage.success('删除成功')
        router.push('/')
      } else {
        ElMessage.error(res.message || '删除失败')
      }
    } catch (error) {
      ElMessage.error('删除失败')
    }
  })
}

// 打开编辑对话框
const openEditDialog = () => {
  if (!post.value) return
  editForm.value = {
    postTitle: post.value.postTitle,
    category: post.value.category,
    postContent: post.value.postContent
  }
  showEditDialog.value = true
}

// 更新帖子
const handleUpdatePost = async () => {
  if (!editFormRef.value) return

  await editFormRef.value.validate(async (valid) => {
    if (!valid) return

    updating.value = true
    try {
      const res = await updatePost(postId.value, editForm.value)
      if (res.code === 200) {
        ElMessage.success('更新成功')
        showEditDialog.value = false
        await loadPostDetail()
      } else {
        ElMessage.error(res.message || '更新失败')
      }
    } catch (error) {
      ElMessage.error('更新失败')
    } finally {
      updating.value = false
    }
  })
}

// 加载用户bio
const loadUserBio = async () => {
  try {
    const res = await getUserProfile(userStore.userInfo.userName)
    if (res.code === 200) {
      userBio.value = res.data.userBio || ''
    }
  } catch (error) {
    // silent fail
  }
}

// 初始化
onMounted(() => {
  loadPostDetail()
  loadReplies()
  loadUserBio()
  checkUserFavoriteStatus()
})
</script>

<style scoped>
.post-detail-container {
  min-height: 100vh;
  background: var(--color-bg);
}

/* 主内容 */
.main-content {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl);
  animation: fadeIn var(--transition-slow) both;
}

.content-grid {
  display: flex;
  gap: var(--space-xl);
}

/* 左侧主内容区 */
.post-main {
  flex: 1;
  min-width: 0;
}

/* 帖子卡片 */
.post-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-2xl);
  margin-bottom: var(--space-xl);
  box-shadow: var(--shadow-xs);
  animation: slideUp var(--transition-slow) both;
}

.post-header {
  margin-bottom: var(--space-xl);
  padding-bottom: var(--space-xl);
  border-bottom: 1px solid var(--color-border);
}

.post-meta-top {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
}

.post-time {
  font-size: var(--text-sm);
  font-weight: var(--font-light);
  color: var(--color-text-secondary);
}

.post-title {
  font-size: var(--text-3xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0 0 var(--space-lg);
  line-height: 1.3;
}

.post-author-info {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  flex-shrink: 0;
}

.avatar-rose { background: var(--color-rose); }
.avatar-amber { background: var(--color-amber); }
.avatar-blue { background: var(--color-blue); }
.avatar-jade { background: var(--color-jade); }
.avatar-anon { background: var(--color-text-muted); }

.author-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.author-name {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.publish-time {
  font-size: var(--text-xs);
  font-weight: var(--font-light);
  color: var(--color-text-muted);
}

.post-body {
  margin-bottom: var(--space-xl);
}

.post-content {
  font-size: var(--text-md);
  font-weight: var(--font-normal);
  color: var(--color-text-primary);
  line-height: 1.8;
  white-space: pre-wrap;
  word-wrap: break-word;
}

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-top: var(--space-xl);
  border-top: 1px solid var(--color-border);
}

.post-stats {
  display: flex;
  gap: var(--space-xl);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  user-select: none;
}

.stat-item:hover {
  color: var(--color-primary);
}

.stat-icon {
  font-size: 18px;
  transition: transform var(--transition-fast);
}

.stat-item:hover .stat-icon {
  transform: scale(1.2);
}

.stat-icon.liked {
  color: var(--color-primary);
  animation: heartBeat 0.5s ease-in-out;
}

.stat-icon.favorited {
  color: var(--color-amber);
  animation: starTwinkle 0.6s ease-in-out;
}

@keyframes heartBeat {
  0%, 100% { transform: scale(1); }
  25% { transform: scale(1.3); }
  50% { transform: scale(1); }
  75% { transform: scale(1.3); }
}

@keyframes starTwinkle {
  0%, 100% { transform: scale(1) rotate(0deg); }
  25% { transform: scale(1.4) rotate(-15deg); }
  50% { transform: scale(1) rotate(0deg); }
  75% { transform: scale(1.4) rotate(15deg); }
}

.stat-text {
  font-weight: var(--font-semibold);
}

.post-actions {
  display: flex;
  gap: var(--space-sm);
}

/* 回复区域 */
.replies-section {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-xs);
  animation: slideUp var(--transition-slow) both 100ms;
}

.section-header {
  margin-bottom: var(--space-xl);
  padding-bottom: var(--space-lg);
  border-bottom: 2px solid var(--color-border);
}

.section-title {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
}

.replies-list {
  margin-bottom: var(--space-xl);
}

.empty-replies {
  text-align: center;
  padding: var(--space-2xl) var(--space-lg);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: var(--space-md);
}

.empty-text {
  font-size: var(--text-base);
  color: var(--color-text-muted);
}

/* 回复提示 */
.reply-to-hint {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  margin-bottom: var(--space-sm);
  padding: var(--space-sm) var(--space-md);
  background: var(--color-bg-hover);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.reply-to-content {
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.reply-to-cancel {
  color: var(--color-primary);
  cursor: pointer;
  font-weight: var(--font-semibold);
}

.reply-to-cancel:hover {
  text-decoration: underline;
}

/* 回复框 */
.reply-form {
  margin-top: var(--space-xl);
  padding-top: var(--space-xl);
  border-top: 2px solid var(--color-border);
}

.reply-form-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: var(--space-md);
}

.reply-tip {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

/* 侧边栏 */
.sidebar {
  width: var(--sidebar-width);
  flex-shrink: 0;
}

.card-header {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  letter-spacing: -0.2px;
  margin-bottom: var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.header-icon {
  font-size: 16px;
}

/* 用户卡片 */
.user-sidebar-card {
  border-top: none;
}

.user-card {
  text-align: center;
}

.user-avatar-ring {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-amber));
  padding: 3px;
  margin: 0 auto var(--space-md);
}

.user-avatar {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: var(--color-bg-card);
  display: flex;
  align-items: center;
  justify-content: center;
}

.avatar-letter {
  font-size: var(--text-2xl);
  font-weight: var(--font-extrabold);
  color: var(--color-primary);
}

.user-name {
  font-size: var(--text-md);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin-bottom: 4px;
}

.user-bio {
  font-size: var(--text-xs);
  font-weight: var(--font-light);
  color: var(--color-text-muted);
}

/* 相关推荐 */
.related-posts-card {
}

.related-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.related-item {
  padding: var(--space-md);
  background: var(--color-bg);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.related-item:hover {
  background: var(--color-bg-hover);
}

.related-title {
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.related-category {
  font-size: var(--text-xs);
  font-weight: var(--font-semibold);
  color: var(--color-blue);
}

.empty-hint {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  text-align: center;
  padding: var(--space-sm) 0;
}

/* 响应式 */
@media (max-width: 1023px) {
  .sidebar {
    display: none;
  }

  .main-content {
    padding: var(--space-xl);
  }
}

@media (max-width: 767px) {
  .main-content {
    padding: var(--space-md);
  }

  .post-card {
    padding: var(--space-xl);
  }

  .post-title {
    font-size: var(--text-2xl);
  }

  .post-content {
    font-size: var(--text-base);
  }
}
</style>
