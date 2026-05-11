<template>
  <div class="reply-item" :class="{ 'reply-root': depth === 0 }">
    <div class="reply-header">
      <div class="reply-author">
        <div class="avatar-reply" :class="{ 'avatar-reply-small': depth > 0 }">
          {{ anonymous ? '匿' : (reply.userName?.[0] || 'U') }}
        </div>
        <span class="reply-author-name">{{ anonymous ? '匿名用户' : reply.userName }}</span>
      </div>
      <span class="reply-time">{{ formatTime(reply.replyCreateTime) }}</span>
    </div>
    <div class="reply-content">
      {{ reply.replyContent }}
    </div>
    <div class="reply-footer">
      <span class="reply-action" @click="$emit('reply', reply)">
        回复
      </span>
      <span
        v-if="isAdmin || reply.userName === currentUser"
        class="reply-action reply-action-delete"
        @click="$emit('delete', reply)"
      >
        删除
      </span>
    </div>

    <div v-if="reply.children && reply.children.length > 0" class="reply-children">
      <ReplyItem
        v-for="child in reply.children"
        :key="child.replyId"
        :reply="child"
        :depth="depth + 1"
        :current-user="currentUser"
        :is-admin="isAdmin"
        :anonymous="anonymous"
        @reply="$emit('reply', $event)"
        @delete="$emit('delete', $event)"
      />
    </div>
  </div>
</template>

<script setup>
defineProps({
  reply: { type: Object, required: true },
  depth: { type: Number, default: 0 },
  currentUser: { type: String, default: '' },
  isAdmin: { type: Boolean, default: false },
  anonymous: { type: Boolean, default: false }
})

defineEmits(['reply', 'delete'])

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.reply-item {
  padding: var(--space-lg) 0;
  border-bottom: 1px solid var(--color-border-light);
}

.reply-item:last-child {
  border-bottom: none;
}

.reply-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.reply-author {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.avatar-reply {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: var(--font-bold);
  color: var(--color-on-primary);
  background: var(--color-text-muted);
  flex-shrink: 0;
}

.avatar-reply-small {
  width: 28px;
  height: 28px;
  font-size: var(--text-xs);
}

.reply-author-name {
  font-size: var(--text-base);
  font-weight: var(--font-semibold);
  color: var(--color-text-primary);
}

.reply-time {
  font-size: var(--text-xs);
  font-weight: var(--font-light);
  color: var(--color-text-muted);
}

.reply-content {
  font-size: var(--text-base);
  font-weight: var(--font-normal);
  color: var(--color-text-primary);
  line-height: 1.6;
  margin-bottom: var(--space-sm);
  white-space: pre-wrap;
  word-wrap: break-word;
}

.reply-footer {
  display: flex;
  gap: var(--space-md);
}

.reply-action {
  font-size: var(--text-xs);
  color: var(--color-text-muted);
  cursor: pointer;
  transition: color var(--transition-fast);
}

.reply-action:hover {
  color: var(--color-primary);
}

.reply-action-delete:hover {
  color: var(--color-primary);
}

.reply-children {
  margin-left: 40px;
  border-left: 2px solid var(--color-border);
  padding-left: var(--space-lg);
  margin-top: var(--space-md);
}
</style>
