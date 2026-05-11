<template>
  <div class="messages-container">
    <TheNavbar activeLink="messages" :unreadMessageCount="unreadCount" />

    <div class="main-content">
      <div class="chat-layout">
        <!-- 左侧：会话列表 -->
        <div class="conversation-panel">
          <div class="panel-header">
            <h2 class="panel-title">私信</h2>
          </div>

          <div class="conversation-list" v-loading="loadingConversations">
            <div v-if="conversations.length === 0 && !loadingConversations" class="empty-state">
              <div class="empty-icon-wrap">
                <el-icon :size="48"><ChatDotRound /></el-icon>
              </div>
              <p class="empty-text">暂无私信</p>
            </div>

            <div
              v-for="conv in conversations"
              :key="conv.partnerName"
              class="conversation-item"
              :class="{ active: activePartner === conv.partnerName }"
              @click="selectConversation(conv.partnerName)"
            >
              <div class="conv-avatar">
                {{ conv.partnerName?.[0] || 'U' }}
              </div>
              <div class="conv-info">
                <div class="conv-header-row">
                  <span class="conv-name">{{ conv.partnerName }}</span>
                  <span class="conv-time">{{ formatTime(conv.sendTime) }}</span>
                </div>
                <div class="conv-preview">{{ conv.messageContent }}</div>
              </div>
              <div v-if="conv.unreadCount > 0" class="unread-badge">{{ conv.unreadCount }}</div>
            </div>
          </div>
        </div>

        <!-- 右侧：聊天区域 -->
        <div class="chat-panel">
          <template v-if="activePartner">
            <div class="chat-header">
              <div class="chat-avatar">
                {{ activePartner?.[0] || 'U' }}
              </div>
              <span class="chat-partner-name">{{ activePartner }}</span>
            </div>

            <div class="chat-messages" ref="chatMessagesRef" v-loading="loadingMessages">
              <div v-if="messages.length === 0 && !loadingMessages" class="empty-chat">
                <p class="empty-text">暂无消息，发送第一条吧</p>
              </div>

              <div
                v-for="msg in messages"
                :key="msg.messageId"
                class="message-row"
                :class="{ 'message-mine': msg.senderName === currentUser }"
              >
                <div class="message-bubble">
                  <div class="message-content">{{ msg.messageContent }}</div>
                  <div class="message-time">{{ formatMessageTime(msg.sendTime) }}</div>
                </div>
              </div>
            </div>

            <div class="chat-input">
              <el-input
                v-model="inputMessage"
                type="textarea"
                :rows="2"
                placeholder="输入消息..."
                resize="none"
                @keydown.enter.exact.prevent="handleSend"
              />
              <el-button
                type="primary"
                class="btn-send"
                @click="handleSend"
                :loading="sending"
                :disabled="!inputMessage.trim()"
              >
                发送
              </el-button>
            </div>
          </template>

          <template v-else>
            <div class="no-conversation">
              <div class="no-conv-icon-wrap">
                <el-icon :size="64"><ChatDotRound /></el-icon>
              </div>
              <p class="no-conv-text">选择一个会话开始聊天</p>
            </div>
          </template>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getConversations, getConversation, sendMessage, markAsRead, getUnreadCount } from '@/api/message'
import TheNavbar from '@/components/TheNavbar.vue'

const route = useRoute()
const userStore = useUserStore()

const currentUser = ref(userStore.userInfo.userName || '')
const conversations = ref([])
const messages = ref([])
const activePartner = ref('')
const inputMessage = ref('')
const loadingConversations = ref(false)
const loadingMessages = ref(false)
const sending = ref(false)
const chatMessagesRef = ref(null)
const unreadCount = ref(0)

// 加载会话列表
const loadConversations = async () => {
  loadingConversations.value = true
  try {
    const res = await getConversations()
    if (res.code === 200) {
      conversations.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载会话列表失败')
  } finally {
    loadingConversations.value = false
  }
}

// 选择会话
const selectConversation = async (partnerName) => {
  activePartner.value = partnerName
  await loadMessages(partnerName)

  // 标记为已读
  try {
    await markAsRead(partnerName)
    // 更新会话列表中的未读数
    const conv = conversations.value.find(c => c.partnerName === partnerName)
    if (conv) {
      conv.unreadCount = 0
    }
  } catch (error) {
    // silent
  }
}

// 加载聊天记录
const loadMessages = async (partnerName) => {
  loadingMessages.value = true
  try {
    const res = await getConversation(partnerName, { page: 1, pageSize: 50 })
    if (res.code === 200) {
      messages.value = res.data.messages || []
      await nextTick()
      scrollToBottom()
    }
  } catch (error) {
    ElMessage.error('加载聊天记录失败')
  } finally {
    loadingMessages.value = false
  }
}

// 发送消息
const handleSend = async () => {
  if (!inputMessage.value.trim() || sending.value) return

  sending.value = true
  try {
    const res = await sendMessage({
      receiverName: activePartner.value,
      messageContent: inputMessage.value.trim(),
      messageType: 'text'
    })

    if (res.code === 200) {
      messages.value.push(res.data)
      inputMessage.value = ''
      await nextTick()
      scrollToBottom()

      // 更新会话列表
      const conv = conversations.value.find(c => c.partnerName === activePartner.value)
      if (conv) {
        conv.messageContent = res.data.messageContent
        conv.sendTime = res.data.sendTime
      }
    }
  } catch (error) {
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

// 滚动到底部
const scrollToBottom = () => {
  if (chatMessagesRef.value) {
    chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
  }
}

// 格式化时间（会话列表用）
const formatTime = (time) => {
  if (!time) return ''
  const now = new Date()
  const msgTime = new Date(time)
  const diff = now - msgTime

  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return Math.floor(diff / minute) + '分钟前'
  } else if (diff < day) {
    return Math.floor(diff / hour) + '小时前'
  } else if (diff < 7 * day) {
    return Math.floor(diff / day) + '天前'
  } else {
    return msgTime.toLocaleDateString('zh-CN')
  }
}

// 格式化时间（消息气泡用）
const formatMessageTime = (time) => {
  if (!time) return ''
  const msgTime = new Date(time)
  const now = new Date()
  const isToday = msgTime.toDateString() === now.toDateString()

  const hours = String(msgTime.getHours()).padStart(2, '0')
  const minutes = String(msgTime.getMinutes()).padStart(2, '0')

  if (isToday) {
    return `${hours}:${minutes}`
  }
  const month = msgTime.getMonth() + 1
  const day = msgTime.getDate()
  return `${month}/${day} ${hours}:${minutes}`
}

// 加载未读数
const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (error) {
    // silent
  }
}

// 静默刷新会话列表（不显示 loading）
const refreshConversations = async () => {
  try {
    const res = await getConversations()
    if (res.code === 200) {
      conversations.value = res.data || []
    }
  } catch { /* silent */ }
}

// 静默刷新当前聊天记录
const refreshMessages = async () => {
  if (!activePartner.value) return
  try {
    const res = await getConversation(activePartner.value, { page: 1, pageSize: 50 })
    if (res.code === 200) {
      const newMessages = res.data.messages || []
      // 只在有新消息时更新并滚动
      if (newMessages.length !== messages.value.length) {
        messages.value = newMessages
        await nextTick()
        scrollToBottom()
      }
    }
  } catch { /* silent */ }
}

// 轮询定时器
let pollTimer = null

const startPolling = () => {
  pollTimer = setInterval(() => {
    refreshConversations()
    refreshMessages()
    loadUnreadCount()
  }, 10000) // 每 10 秒刷新
}

const stopPolling = () => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

// URL 带参数跳转（如从用户主页跳转来）
onMounted(() => {
  loadConversations()
  loadUnreadCount()
  startPolling()

  const toUser = route.query.user
  if (toUser) {
    selectConversation(toUser)
  }
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped>
.messages-container {
  min-height: 100vh;
  background: var(--color-bg);
}

.main-content {
  max-width: var(--content-max-width);
  margin: 0 auto;
  padding: var(--space-xl) var(--space-2xl);
  animation: fadeIn var(--transition-slow) both;
}

.chat-layout {
  display: flex;
  height: calc(100vh - 160px);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-xs);
}

/* 左侧会话面板 */
.conversation-panel {
  width: 320px;
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.panel-header {
  padding: var(--space-xl) var(--space-xl);
  border-bottom: 1px solid var(--color-border);
}

.panel-title {
  font-size: var(--text-lg);
  font-weight: var(--font-bold);
  color: var(--color-text-primary);
  margin: 0;
}

.conversation-list {
  flex: 1;
  overflow-y: auto;
}

.conversation-item {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-lg) var(--space-xl);
  cursor: pointer;
  transition: background var(--transition-fast);
  position: relative;
  border-bottom: 1px solid var(--color-border-light);
}

.conversation-item:hover {
  background: var(--color-bg);
}

.conversation-item.active {
  background: var(--color-bg-hover);
  border-right: 3px solid var(--color-primary);
}

.conv-avatar {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-amber));
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  flex-shrink: 0;
}

.conv-info {
  flex: 1;
  min-width: 0;
}

.conv-header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.conv-name {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.conv-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  flex-shrink: 0;
}

.conv-preview {
  font-size: var(--text-sm);
  color: var(--color-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  background: var(--color-primary);
  color: var(--color-on-primary);
  font-size: var(--text-xs);
  font-weight: var(--font-bold);
  min-width: 20px;
  height: 20px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 6px;
  flex-shrink: 0;
}

/* 右侧聊天面板 */
.chat-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-header {
  padding: var(--space-lg) var(--space-xl);
  border-bottom: 1px solid var(--color-border);
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.chat-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: linear-gradient(135deg, var(--color-primary), var(--color-amber));
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-base);
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
}

.chat-partner-name {
  font-size: var(--text-md);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: var(--space-xl);
  display: flex;
  flex-direction: column;
  gap: var(--space-lg);
  background: var(--color-bg);
}

.empty-chat {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.message-row {
  display: flex;
  justify-content: flex-start;
}

.message-row.message-mine {
  justify-content: flex-end;
}

.message-bubble {
  max-width: 60%;
  padding: 10px 16px;
  border-radius: var(--radius-lg);
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  box-shadow: var(--shadow-xs);
}

.message-mine .message-bubble {
  background: var(--color-primary);
  border-color: var(--color-primary);
}

.message-content {
  font-size: var(--text-base);
  line-height: 1.5;
  color: var(--color-text-primary);
  word-break: break-word;
}

.message-mine .message-content {
  color: var(--color-on-primary);
}

.message-time {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  margin-top: 4px;
  text-align: right;
}

.message-mine .message-time {
  color: rgba(255,255,255,0.7);
}

.chat-input {
  padding: var(--space-lg) var(--space-xl);
  border-top: 1px solid var(--color-border);
  display: flex;
  gap: var(--space-md);
  align-items: flex-end;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: var(--radius-md);
  border-color: var(--color-border);
  font-size: var(--text-base);
  font-family: 'Inter', sans-serif;
}

.chat-input :deep(.el-textarea__inner:focus) {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 3px var(--color-primary-light);
}

.btn-send {
  background: var(--color-primary);
  border-color: var(--color-primary);
  border-radius: var(--radius-full);
  padding: 10px var(--space-xl);
  font-weight: var(--font-semibold);
  flex-shrink: 0;
  height: 54px;
}

.btn-send:hover {
  background: var(--color-primary-dark);
  border-color: var(--color-primary-dark);
}

.no-conversation {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.no-conv-icon-wrap {
  width: 100px;
  height: 100px;
  margin: 0 auto var(--space-md);
  border-radius: 50%;
  background: var(--color-surface-2);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-muted);
}

.no-conv-text,
.empty-text {
  font-size: var(--text-base);
  color: var(--color-text-muted);
}

/* 响应式 */
@media (max-width: 767px) {
  .main-content {
    padding: var(--space-md);
  }

  .chat-layout {
    flex-direction: column;
    height: calc(100vh - 120px);
  }

  .conversation-panel {
    width: 100%;
    max-height: 40vh;
    border-right: none;
    border-bottom: 1px solid var(--color-border);
  }

  .panel-header {
    padding: var(--space-md) var(--space-lg);
  }

  .panel-title {
    font-size: var(--text-base);
  }

  .conv-info {
    display: flex;
  }

  .conversation-item {
    padding: var(--space-md) var(--space-lg);
  }

  .chat-panel {
    min-height: 0;
    flex: 1;
  }

  .unread-badge {
    position: static;
    min-width: 16px;
    height: 16px;
    font-size: 10px;
    padding: 0 4px;
  }
}
</style>
