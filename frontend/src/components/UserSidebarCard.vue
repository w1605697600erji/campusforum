<template>
  <div class="sidebar-card user-sidebar-card">
    <div class="user-card">
      <div class="user-avatar-ring">
        <div class="user-avatar">
          <span class="avatar-letter">{{ userName?.[0] || 'U' }}</span>
        </div>
      </div>
      <div class="user-name">{{ userName }}</div>
      <div class="user-bio">{{ bio || '这个人很懒，什么都没写' }}</div>
      <div class="user-stats" v-if="showStats">
        <div class="stat-block">
          <span class="stat-num">{{ stats.postCount }}</span>
          <span class="stat-label">帖子</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-block">
          <span class="stat-num">{{ stats.replyCount }}</span>
          <span class="stat-label">回复</span>
        </div>
        <div class="stat-divider"></div>
        <div class="stat-block">
          <span class="stat-num">{{ stats.likeCount }}</span>
          <span class="stat-label">获赞</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  userName: { type: String, required: true },
  bio: { type: String, default: '' },
  showStats: { type: Boolean, default: false },
  stats: {
    type: Object,
    default: () => ({ postCount: 0, replyCount: 0, likeCount: 0 })
  }
})
</script>

<style scoped>
.user-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: var(--space-md);
}

.stat-block {
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 20px;
  font-weight: 800;
  color: var(--color-text-primary);
  letter-spacing: -0.5px;
}

.stat-label {
  font-size: 11px;
  font-weight: 300;
  color: var(--color-text-secondary);
  letter-spacing: 0.5px;
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: var(--color-border);
}
</style>
