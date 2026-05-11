<template>
  <div class="profile-container">
    <TheNavbar activeLink="home" :showLogout="true" />

    <div class="main-content">
      <!-- 顶部 Banner -->
      <div class="profile-banner">
        <div class="banner-bg">
          <!-- 浮动装饰圆 -->
          <div class="float-circle fc-1"></div>
          <div class="float-circle fc-2"></div>
          <div class="float-circle fc-3"></div>
          <div class="float-circle fc-4"></div>
        </div>
      </div>

      <!-- 资料卡 -->
      <div class="profile-card">
        <!-- 头像 + 基本信息 -->
        <div class="profile-header">
          <div class="avatar-wrapper">
            <div class="avatar-ring">
              <div class="avatar-inner">
                <img v-if="profile.avatar" :src="profile.avatar" class="avatar-img" />
                <span v-else class="avatar-letter">{{ profile.userName?.[0]?.toUpperCase() || 'U' }}</span>
              </div>
            </div>
            <!-- 等级角标 -->
            <div class="level-corner" :class="'lc-' + (profile.level || 'bronze')">
              {{ getLevelIcon(profile.level) }}
            </div>
          </div>

          <div class="profile-info">
            <div class="name-row">
              <h2 class="profile-name">{{ profile.userName }}</h2>
              <span class="role-tag" :class="'role-' + (profile.role || 'user')">
                {{ getRoleText(profile.role) }}
              </span>
              <span v-if="isOwnProfile" class="own-badge">
                <el-icon><Check /></el-icon> 我
              </span>
            </div>
            <p class="profile-bio" v-if="profile.userBio">
              <span class="bio-quote">"</span>{{ profile.userBio }}<span class="bio-quote">"</span>
            </p>
            <p class="profile-bio placeholder-bio" v-else-if="isOwnProfile">
              <el-icon><EditPen /></el-icon> 这个人很懒，什么都没写~
            </p>
            <div class="profile-meta">
              <span class="meta-item" v-if="profile.userEmail">
                <el-icon><Message /></el-icon>
                {{ profile.userEmail }}
              </span>
              <span class="meta-item" v-if="profile.userGender">
                <el-icon><User /></el-icon>
                {{ profile.userGender === 'male' ? '男' : profile.userGender === 'female' ? '女' : '保密' }}
              </span>
              <span class="meta-item">
                <el-icon><Calendar /></el-icon>
                {{ formatDate(profile.createTime) }} 加入
              </span>
            </div>
          </div>

          <div class="profile-actions" v-if="isOwnProfile">
            <button class="btn-edit" @click="openEditDialog">
              <el-icon><EditPen /></el-icon>
              编辑资料
            </button>
          </div>
        </div>

        <!-- 装饰分隔线 -->
        <div class="fancy-divider">
          <span class="divider-dot"></span>
          <span class="divider-line"></span>
          <svg class="divider-icon" width="20" height="20" viewBox="0 0 20 20">
            <path d="M10,2 L12,8 L18,8 L13,12 L15,18 L10,14 L5,18 L7,12 L2,8 L8,8 Z" fill="currentColor" />
          </svg>
          <span class="divider-line"></span>
          <span class="divider-dot"></span>
        </div>

        <!-- 数据统计 -->
        <div class="stats-row">
          <div class="stat-block">
            <div class="stat-icon-wrap si-primary">
              <el-icon><Document /></el-icon>
            </div>
            <span class="stat-num">{{ stats.postCount }}</span>
            <span class="stat-label">帖子</span>
          </div>
          <div class="stat-block">
            <div class="stat-icon-wrap si-blue">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <span class="stat-num">{{ stats.replyCount }}</span>
            <span class="stat-label">回复</span>
          </div>
          <div class="stat-block">
            <div class="stat-icon-wrap si-amber">
              <el-icon><Star /></el-icon>
            </div>
            <span class="stat-num">{{ stats.likeCount }}</span>
            <span class="stat-label">获赞</span>
          </div>
          <div class="stat-block">
            <div class="stat-icon-wrap si-jade">
              <el-icon><Present /></el-icon>
            </div>
            <span class="stat-num accent">{{ profile.points || 0 }}</span>
            <span class="stat-label">积分</span>
          </div>
          <div class="stat-block">
            <div class="stat-icon-wrap si-purple">
              <el-icon><Trophy /></el-icon>
            </div>
            <span class="level-badge" :class="'level-' + (profile.level || 'bronze')">
              {{ getLevelText(profile.level) }}
            </span>
            <span class="stat-label">等级</span>
          </div>
        </div>
      </div>

      <!-- 功能入口（仅自己可见） -->
      <div class="quick-actions" v-if="isOwnProfile">
        <div class="action-card" @click="router.push('/my-posts')">
          <div class="action-icon ai-red">
            <el-icon :size="20"><Document /></el-icon>
          </div>
          <div class="action-text">
            <span class="action-title">我的帖子</span>
            <span class="action-desc">管理发布的帖子</span>
          </div>
          <el-icon class="action-arrow"><ArrowRight /></el-icon>
        </div>
        <div class="action-card" @click="router.push('/my-favorites')">
          <div class="action-icon ai-amber">
            <el-icon :size="20"><Star /></el-icon>
          </div>
          <div class="action-text">
            <span class="action-title">我的收藏</span>
            <span class="action-desc">查看收藏的帖子</span>
          </div>
          <el-icon class="action-arrow"><ArrowRight /></el-icon>
        </div>
        <div class="action-card" @click="router.push('/my-activities')">
          <div class="action-icon ai-green">
            <el-icon :size="20"><Calendar /></el-icon>
          </div>
          <div class="action-text">
            <span class="action-title">我的活动</span>
            <span class="action-desc">已报名的活动和购买记录</span>
          </div>
          <el-icon class="action-arrow"><ArrowRight /></el-icon>
        </div>
        <div class="action-card" @click="showPasswordDialog = true">
          <div class="action-icon ai-blue">
            <el-icon :size="20"><Lock /></el-icon>
          </div>
          <div class="action-text">
            <span class="action-title">修改密码</span>
            <span class="action-desc">保障账号安全</span>
          </div>
          <el-icon class="action-arrow"><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 最近帖子 -->
      <div class="recent-posts-section">
        <div class="section-header">
          <h3 class="section-title">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
              <polyline points="14 2 14 8 20 8" />
              <line x1="16" y1="13" x2="8" y2="13" />
              <line x1="16" y1="17" x2="8" y2="17" />
              <polyline points="10 9 9 9 8 9" />
            </svg>
            最近帖子
          </h3>
          <span class="section-more" v-if="isOwnProfile" @click="router.push('/my-posts')">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </span>
        </div>

        <div class="post-list" v-loading="postsLoading">
          <!-- 空状态 -->
          <div v-if="recentPosts.length === 0 && !postsLoading" class="empty-posts">
            <img src="/images/empty-posts.svg" class="empty-illustration" alt="暂无帖子" />
            <p class="empty-title">还没有发过帖子</p>
            <p class="empty-desc">去论坛广场发布第一篇帖子吧</p>
          </div>

          <div
            v-for="post in recentPosts"
            :key="post.postId"
            class="post-item"
            @click="router.push(`/forum/post/${post.postId}`)"
          >
            <div class="post-left">
              <span class="post-tag" :class="getTagClass(post.category)">{{ post.category }}</span>
              <h4 class="post-title">{{ post.postTitle }}</h4>
              <p class="post-snippet">{{ post.postSummary || post.postContent?.substring(0, 80) }}</p>
            </div>
            <div class="post-right">
              <span class="post-time">{{ formatTime(post.createTime) }}</span>
              <div class="post-stats-mini">
                <span><el-icon><ChatDotRound /></el-icon> {{ post.replyCount || 0 }}</span>
                <span><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 编辑资料对话框 -->
    <el-dialog v-model="showEditDialog" title="编辑资料" width="480px" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="70px">
        <el-form-item label="邮箱" prop="userEmail">
          <el-input v-model="editForm.userEmail" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="editForm.userGender">
            <el-radio value="male">男</el-radio>
            <el-radio value="female">女</el-radio>
            <el-radio value="secret">保密</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="个人签名">
          <el-input v-model="editForm.userBio" type="textarea" :rows="3" placeholder="介绍一下自己" maxlength="100" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showEditDialog = false">取消</el-button>
        <el-button type="primary" @click="handleUpdateProfile" :loading="saving">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="450px" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword" :loading="changing">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Message, User, Calendar, EditPen, Document, Star, Lock, ArrowRight, ChatDotRound, Check, Present, Trophy } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getUserProfile, getUserStats, updateUserProfile, changePassword } from '@/api/user'
import { getUserPosts } from '@/api/post'
import TheNavbar from '@/components/TheNavbar.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const targetUserName = computed(() => route.params.userName || userStore.userInfo.userName)
const isOwnProfile = computed(() => targetUserName.value === userStore.userInfo.userName)

const profile = ref({})
const stats = ref({ postCount: 0, replyCount: 0, likeCount: 0 })
const recentPosts = ref([])
const postsLoading = ref(false)

const showEditDialog = ref(false)
const saving = ref(false)
const editFormRef = ref(null)
const editForm = ref({ userEmail: '', userGender: 'secret', userBio: '' })
const editRules = {
  userEmail: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }]
}

const showPasswordDialog = ref(false)
const changing = ref(false)
const passwordFormRef = ref(null)
const passwordForm = ref({ oldPassword: '', newPassword: '', confirmPassword: '' })

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.value.newPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const getRoleText = (role) => ({ admin: '管理员', boss: '超级管理员', user: '普通用户' })[role] || '用户'

const getLevelText = (level) => ({ bronze: '青铜', silver: '白银', gold: '黄金', diamond: '钻石' })[level] || '青铜'

const getLevelIcon = (level) => ({ bronze: '青', silver: '银', gold: '金', diamond: '钻' })[level] || '青'

const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : ''

const formatTime = (t) => {
  if (!t) return ''
  const diff = Date.now() - new Date(t).getTime()
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + ' 分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + ' 小时前'
  if (diff < 604800000) return Math.floor(diff / 86400000) + ' 天前'
  return new Date(t).toLocaleDateString('zh-CN')
}

const getTagClass = (category) => {
  const m = { '学习': 'tag-rose', '生活': 'tag-amber', '技术': 'tag-blue', '二手': 'tag-jade', '树洞': 'tag-purple' }
  return m[category] || 'tag-rose'
}

const loadProfile = async () => {
  try {
    const res = await getUserProfile(targetUserName.value)
    if (res.code === 200) profile.value = res.data
  } catch (e) { ElMessage.error('加载用户资料失败') }
}

const loadStats = async () => {
  try {
    const res = await getUserStats(targetUserName.value)
    if (res.code === 200) stats.value = res.data
  } catch (e) {}
}

const loadRecentPosts = async () => {
  postsLoading.value = true
  try {
    const res = await getUserPosts(targetUserName.value, { page: 1, pageSize: 5 })
    if (res.code === 200) recentPosts.value = res.data.posts || []
  } catch (e) {} finally { postsLoading.value = false }
}

const openEditDialog = () => {
  editForm.value = {
    userEmail: profile.value.userEmail || '',
    userGender: profile.value.userGender || 'secret',
    userBio: profile.value.userBio || ''
  }
  showEditDialog.value = true
}

const handleUpdateProfile = async () => {
  if (editFormRef.value) {
    const valid = await editFormRef.value.validate().catch(() => false)
    if (!valid) return
  }
  saving.value = true
  try {
    const res = await updateUserProfile({
      userName: userStore.userInfo.userName,
      userEmail: editForm.value.userEmail,
      userGender: editForm.value.userGender,
      userBio: editForm.value.userBio
    })
    if (res.code === 200) {
      ElMessage.success('资料更新成功')
      showEditDialog.value = false
      loadProfile()
    } else ElMessage.error(res.message || '更新失败')
  } catch (e) { ElMessage.error('更新失败') } finally { saving.value = false }
}

const handleChangePassword = async () => {
  if (!passwordFormRef.value) return
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    changing.value = true
    try {
      const res = await changePassword({
        userName: userStore.userInfo.userName,
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      })
      if (res.code === 200) {
        ElMessage.success('密码修改成功')
        showPasswordDialog.value = false
        passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
      } else ElMessage.error(res.message || '修改失败')
    } catch (e) { ElMessage.error('修改失败') } finally { changing.value = false }
  })
}

onMounted(() => {
  loadProfile()
  loadStats()
  loadRecentPosts()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  max-width: var(--content-narrow-width);
  margin: 0 auto;
  padding: 0 var(--space-2xl) var(--space-3xl);
  animation: fadeIn var(--transition-slow) both;
}

/* ========= Banner ========= */
.profile-banner {
  position: relative;
  height: 200px;
  margin: 0 calc(-1 * var(--space-2xl));
  overflow: hidden;
}

.banner-bg {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse 80% 60% at 20% 50%, rgba(96, 165, 250, 0.25), transparent),
    radial-gradient(ellipse 60% 50% at 75% 40%, rgba(167, 139, 250, 0.2), transparent),
    radial-gradient(ellipse 50% 40% at 50% 80%, rgba(249, 115, 22, 0.12), transparent),
    linear-gradient(135deg, var(--color-primary) 0%, #818cf8 40%, #a78bfa 70%, var(--color-accent) 100%);
  overflow: hidden;
}

.float-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  animation: float 8s ease-in-out infinite;
}

.fc-1 { width: 200px; height: 200px; top: -60px; right: -30px; animation-delay: 0s; }
.fc-2 { width: 120px; height: 120px; bottom: -20px; left: 8%; animation-delay: -2s; }
.fc-3 { width: 80px; height: 80px; top: 30%; left: 25%; animation-delay: -4s; background: rgba(255,255,255,0.06); }
.fc-4 { width: 60px; height: 60px; top: 20%; right: 20%; animation-delay: -6s; background: rgba(255,255,255,0.07); }

@keyframes float {
  0%, 100% { transform: translateY(0) scale(1); }
  50% { transform: translateY(-12px) scale(1.03); }
}

/* ========= 资料卡 ========= */
.profile-card {
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  padding: var(--space-xl) var(--space-xl) var(--space-lg);
  margin-top: -60px;
  position: relative;
  z-index: 1;
  box-shadow: var(--shadow-lg);
}

.profile-header {
  display: flex;
  align-items: flex-start;
  gap: var(--space-lg);
  margin-bottom: var(--space-lg);
}

/* 头像 */
.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
  margin-top: -52px;
}

.avatar-ring {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-primary-hover), var(--color-accent));
  padding: 3px;
  box-shadow: 0 6px 20px var(--color-primary-glow);
}

.avatar-inner {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  background: var(--color-bg-card);
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-letter {
  font-size: 40px;
  font-weight: var(--font-extrabold);
  color: var(--color-primary);
  line-height: 1;
}

.level-corner {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: var(--font-bold);
  border: 2px solid var(--color-bg-card);
  box-shadow: var(--shadow-sm);
}

.lc-bronze { background: linear-gradient(135deg, #cd7f32, #e8a860); }
.lc-silver { background: linear-gradient(135deg, #808080, #b0b0b0); }
.lc-gold { background: linear-gradient(135deg, #daa520, #f0d060); }
.lc-diamond { background: linear-gradient(135deg, #4fc3f7, #80deea); }

/* 信息区 */
.profile-info {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-bottom: var(--space-xs);
  flex-wrap: wrap;
}

.profile-name {
  font-size: var(--text-2xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
  margin: 0;
}

.role-tag {
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  letter-spacing: 0.3px;
  padding: 2px 10px;
  border-radius: var(--radius-xs);
}

.role-admin { color: var(--color-rose); background: var(--tag-rose-bg); }
.role-boss { color: var(--color-amber); background: var(--tag-amber-bg); }
.role-user { color: var(--color-jade); background: var(--tag-jade-bg); }

.own-badge {
  display: inline-flex;
  align-items: center;
  gap: 2px;
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  color: var(--color-primary);
  background: var(--color-primary-light);
  padding: 1px 8px;
  border-radius: var(--radius-xs);
}

.profile-bio {
  font-size: var(--text-base);
  color: var(--color-text-secondary);
  margin: 0 0 var(--space-sm);
  line-height: 1.6;
}

.bio-quote {
  color: var(--color-primary);
  font-size: var(--text-xl);
  font-weight: var(--font-extrabold);
  opacity: 0.4;
  vertical-align: -2px;
  margin: 0 2px;
}

.placeholder-bio {
  color: var(--color-text-placeholder);
  font-style: italic;
  display: flex;
  align-items: center;
  gap: var(--space-xs);
}

.profile-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-md);
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: var(--text-sm);
  color: var(--color-text-muted);
}

.meta-item .el-icon { font-size: 14px; }

.profile-actions { flex-shrink: 0; padding-top: var(--space-xs); }

.btn-edit {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  background: var(--color-bg-card);
  color: var(--color-text-secondary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-full);
  padding: 8px 20px;
  font-size: var(--text-sm);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.btn-edit:hover {
  color: var(--color-primary);
  border-color: var(--color-primary);
  background: var(--color-primary-light);
  transform: translateY(-1px);
  box-shadow: var(--shadow-sm);
}

/* ========= 装饰分隔线 ========= */
.fancy-divider {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-sm);
  margin: var(--space-md) 0;
}

.divider-dot {
  width: 4px;
  height: 4px;
  border-radius: 50%;
  background: var(--color-border);
}

.divider-line {
  width: 60px;
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--color-border), transparent);
}

.divider-icon {
  color: var(--color-amber);
  opacity: 0.6;
}

/* ========= 统计行 ========= */
.stats-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-md);
  padding: var(--space-md) 0 0;
}

.stat-block {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.stat-icon-wrap {
  width: 36px;
  height: 36px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.si-primary { background: var(--color-primary-light); color: var(--color-primary); }
.si-blue { background: var(--tag-blue-bg); color: var(--color-blue); }
.si-amber { background: var(--tag-amber-bg); color: var(--color-amber); }
.si-jade { background: var(--tag-jade-bg); color: var(--color-jade); }
.si-purple { background: var(--tag-purple-bg); color: var(--color-purple); }

.stat-num {
  font-size: var(--text-xl);
  font-weight: var(--font-extrabold);
  color: var(--color-text-primary);
  letter-spacing: -0.3px;
}

.stat-num.accent { color: var(--color-primary); }

.stat-label {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  font-weight: var(--font-medium);
}

.level-badge {
  font-size: var(--text-sm);
  font-weight: var(--font-bold);
  padding: 2px 14px;
  border-radius: var(--radius-full);
}

.level-bronze { color: #cd7f32; background: rgba(205, 127, 50, 0.1); }
.level-silver { color: #808080; background: rgba(128, 128, 128, 0.1); }
.level-gold { color: #daa520; background: rgba(218, 165, 32, 0.1); }
.level-diamond { color: #4fc3f7; background: rgba(79, 195, 247, 0.1); }

/* ========= 快捷入口 ========= */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}

.action-card {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-md) var(--space-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.action-card:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-sm);
  transform: translateX(3px);
}

.action-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.ai-red { background: var(--color-primary-light); color: var(--color-primary); }
.ai-amber { background: var(--tag-amber-bg); color: var(--color-amber); }
.ai-blue { background: var(--tag-blue-bg); color: var(--color-blue); }
.ai-green { background: var(--tag-jade-bg); color: var(--color-jade); }

.action-text { flex: 1; display: flex; flex-direction: column; }

.action-title {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.action-desc {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  margin-top: 2px;
}

.action-arrow {
  color: var(--color-text-placeholder);
  font-size: 16px;
  transition: all var(--transition-fast);
}

.action-card:hover .action-arrow {
  transform: translateX(4px);
  color: var(--color-primary);
}

/* ========= 最近帖子 ========= */
.recent-posts-section {
  margin-top: var(--space-lg);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--space-md);
}

.section-title {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
  letter-spacing: -0.3px;
}

.section-title svg { color: var(--color-primary); }

.section-more {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: var(--text-sm);
  color: var(--color-primary);
  font-weight: var(--font-semibold);
  cursor: pointer;
  transition: opacity var(--transition-fast);
}

.section-more:hover { opacity: 0.7; }

.post-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  min-height: 120px;
}

/* 空状态 */
.empty-posts {
  text-align: center;
  padding: var(--space-xl) var(--space-lg);
}

.empty-illustration {
  width: 160px;
  height: auto;
  margin-bottom: var(--space-md);
  opacity: 0.7;
}

.empty-title {
  font-size: var(--text-md);
  font-weight: var(--font-semibold);
  color: var(--color-text-secondary);
  margin: 0 0 var(--space-xs);
}

.empty-desc {
  font-size: var(--text-sm);
  color: var(--color-text-muted);
  margin: 0;
}

/* 帖子条目 */
.post-item {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: var(--space-md);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-md) var(--space-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
}

.post-item:hover {
  border-color: var(--color-primary);
  box-shadow: var(--shadow-sm);
  transform: translateX(2px);
}

.post-left { flex: 1; min-width: 0; }

.post-title {
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0 0 var(--space-xs);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-snippet {
  font-size: var(--text-sm);
  color: var(--color-text-muted);
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-right {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: var(--space-xs);
  flex-shrink: 0;
}

.post-time {
  font-size: var(--text-xs);
  color: var(--color-text-placeholder);
  white-space: nowrap;
}

.post-stats-mini {
  display: flex;
  gap: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-text-muted);
}

.post-stats-mini span {
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

/* ========= 响应式 ========= */
@media (max-width: 767px) {
  .main-content {
    padding: 0 var(--space-md) var(--space-xl);
  }

  .profile-banner {
    margin: 0 calc(-1 * var(--space-md));
    height: 150px;
  }

  .profile-card {
    padding: var(--space-lg) var(--space-md);
  }

  .profile-header {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .avatar-wrapper { margin-top: -52px; }

  .name-row { justify-content: center; }

  .profile-meta { justify-content: center; }

  .profile-actions { width: 100%; }

  .btn-edit { width: 100%; justify-content: center; }

  .stats-row { gap: var(--space-sm); flex-wrap: wrap; }

  .stat-icon-wrap { width: 32px; height: 32px; }

  .stat-num { font-size: var(--text-lg); }

  .post-item { flex-direction: column; }

  .post-right {
    flex-direction: row;
    align-items: center;
    gap: var(--space-md);
  }
}
</style>
