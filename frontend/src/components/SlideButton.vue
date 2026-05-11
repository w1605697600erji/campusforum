<template>
  <div class="slide-button-container" :class="{ completed: isCompleted }">
    <!-- 背景轨道 -->
    <div class="slide-track">
      <!-- 进度填充 -->
      <div 
        v-if="!isCompleted"
        class="track-fill"
        :style="{ width: fillWidth + 'px' }"
      ></div>
      
      <!-- 拖拽手柄 -->
      <div
        v-if="!isCompleted"
        ref="dragHandle"
        class="drag-handle"
        :style="{ transform: `translateX(${dragX}px)` }"
        @mousedown="handleDragStart"
        @touchstart="handleDragStart"
      >
        <button class="drag-button" :disabled="status === 'loading'">
          <svg v-if="status === 'idle'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <line x1="5" y1="12" x2="19" y2="12"/>
            <polyline points="12 5 19 12 12 19"/>
          </svg>
          <el-icon v-else-if="status === 'loading'" class="loading-icon">
            <Loading />
          </el-icon>
          <el-icon v-else-if="status === 'success'" class="success-icon">
            <Check />
          </el-icon>
          <el-icon v-else-if="status === 'error'" class="error-icon">
            <Close />
          </el-icon>
        </button>
      </div>

      <!-- 完成状态 -->
      <div 
        v-if="isCompleted" 
        class="completed-state"
        @click="status === 'error' && resetSlide()"
        :class="{ 'clickable': status === 'error' }"
      >
        <transition name="icon-fade" mode="out-in">
          <el-icon v-if="status === 'loading'" key="loading" class="status-icon loading-icon">
            <Loading />
          </el-icon>
          <el-icon v-else-if="status === 'success'" key="success" class="status-icon success-icon">
            <Check />
          </el-icon>
          <el-icon v-else-if="status === 'error'" key="error" class="status-icon error-icon">
            <Close />
          </el-icon>
        </transition>
        <span class="completed-text">{{ statusText }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'
import { Loading, Check, Close } from '@element-plus/icons-vue'

const props = defineProps({
  onSuccess: {
    type: Function,
    required: true
  }
})

const dragX = ref(0)
const isDragging = ref(false)
const isCompleted = ref(false)
const status = ref('idle') // idle | loading | success | error
const dragHandle = ref(null)
const trackWidth = ref(0)

// 保存事件处理函数引用,以便清理
let currentHandleMove = null
let currentHandleEnd = null

const DRAG_THRESHOLD = 0.85 // 85% 触发
const MAX_DRAG = 160 // 最大拖动距离

// 计算填充宽度
const fillWidth = computed(() => {
  return Math.max(0, dragX.value - 20)
})

// 状态文本
const statusText = computed(() => {
  const texts = {
    idle: '',
    loading: '登录中...',
    success: '登录成功',
    error: '登录失败'
  }
  return texts[status.value]
})

// 开始拖拽
const handleDragStart = (e) => {
  if (isCompleted.value || status.value === 'loading') return
  
  // 阻止默认行为,防止页面滚动
  if (e.type.includes('touch')) {
    e.preventDefault()
  }
  
  isDragging.value = true
  const startX = e.type.includes('touch') ? e.touches[0].clientX : e.clientX
  
  currentHandleMove = (moveEvent) => {
    if (!isDragging.value) return
    
    // 阻止触摸时的页面滚动
    if (moveEvent.type.includes('touch')) {
      moveEvent.preventDefault()
    }
    
    const currentX = moveEvent.type.includes('touch') ? moveEvent.touches[0].clientX : moveEvent.clientX
    const diff = currentX - startX
    
    // 限制拖动范围
    dragX.value = Math.max(0, Math.min(diff, MAX_DRAG))
  }
  
  currentHandleEnd = () => {
    if (!isDragging.value) return
    
    isDragging.value = false
    
    // 检查是否达到阈值
    const progress = dragX.value / MAX_DRAG
    if (progress >= DRAG_THRESHOLD) {
      completeSlide()
    } else {
      // 回弹
      dragX.value = 0
    }
    
    cleanupEventListeners()
  }
  
  document.addEventListener('mousemove', currentHandleMove)
  document.addEventListener('mouseup', currentHandleEnd)
  document.addEventListener('touchmove', currentHandleMove, { passive: false })
  document.addEventListener('touchend', currentHandleEnd)
}

// 清理事件监听器
const cleanupEventListeners = () => {
  if (currentHandleMove) {
    document.removeEventListener('mousemove', currentHandleMove)
    document.removeEventListener('touchmove', currentHandleMove)
    currentHandleMove = null
  }
  if (currentHandleEnd) {
    document.removeEventListener('mouseup', currentHandleEnd)
    document.removeEventListener('touchend', currentHandleEnd)
    currentHandleEnd = null
  }
}

// 完成滑动
const completeSlide = async () => {
  isCompleted.value = true
  status.value = 'loading'
  
  try {
    await props.onSuccess()
    status.value = 'success'
  } catch (error) {
    status.value = 'error'
    // 不自动重置,让用户看到错误信息
    // 用户可以点击按钮重新尝试
  }
}

// 重置滑动
const resetSlide = () => {
  isCompleted.value = false
  status.value = 'idle'
  dragX.value = 0
}

// 暴露重置方法
defineExpose({
  reset: resetSlide
})

// 组件卸载时清理事件监听器
onUnmounted(() => {
  cleanupEventListeners()
})
</script>

<style scoped>
.slide-button-container {
  position: relative;
  width: 100%;
  max-width: 320px;
  margin: 0 auto;
}

.slide-button-container.completed .slide-track {
  background: var(--color-surface-2);
}

.slide-track {
  position: relative;
  height: 56px;
  background: var(--color-surface-2);
  border-radius: 28px;
  overflow: hidden;
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.06);
  transition: background 0.3s ease;
}

/* 进度填充 */
.track-fill {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: linear-gradient(90deg, var(--color-primary) 0%, var(--color-primary-hover) 100%);
  border-radius: 28px;
  transition: width 0.1s ease-out;
  opacity: 0.3;
}

/* 拖拽手柄 */
.drag-handle {
  position: absolute;
  left: 4px;
  top: 4px;
  width: 48px;
  height: 48px;
  cursor: grab;
  z-index: 10;
  transition: transform 0.1s ease-out;
}

.drag-handle:active {
  cursor: grabbing;
}

.drag-button {
  width: 100%;
  height: 100%;
  border: none;
  border-radius: 50%;
  background: var(--color-primary);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3);
  transition: all 0.2s ease;
  cursor: inherit;
}

.drag-button:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 6px 16px rgba(37, 99, 235, 0.4);
}

.drag-button:disabled {
  cursor: not-allowed;
  opacity: 0.8;
}

.loading-icon {
  animation: spin 1s linear infinite;
  font-size: 20px;
}

.success-icon {
  color: white;
  font-size: 20px;
}

.error-icon {
  color: white;
  font-size: 20px;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 完成状态 */
.completed-state {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--color-text-primary);
  font-weight: 600;
  font-size: 14px;
}

.status-icon {
  font-size: 20px;
}

.completed-text {
  animation: fadeIn 0.3s ease;
}

/* 错误状态可点击 */
.completed-state.clickable {
  cursor: pointer;
  user-select: none;
}

.completed-state.clickable:hover {
  opacity: 0.8;
}

.completed-state.clickable:active {
  transform: scale(0.98);
}

/* 图标过渡动画 */
.icon-fade-enter-active,
.icon-fade-leave-active {
  transition: all 0.3s ease;
}

.icon-fade-enter-from {
  opacity: 0;
  transform: scale(0.5);
}

.icon-fade-leave-to {
  opacity: 0;
  transform: scale(0.5);
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 深色模式适配 */
[data-theme="dark"] .slide-track {
  background: rgba(255, 255, 255, 0.05);
  box-shadow: inset 0 2px 4px rgba(0, 0, 0, 0.2);
}

[data-theme="dark"] .track-fill {
  opacity: 0.4;
}

[data-theme="dark"] .drag-button {
  box-shadow: 0 4px 12px rgba(96, 165, 250, 0.3);
}

[data-theme="dark"] .drag-button:hover:not(:disabled) {
  box-shadow: 0 6px 16px rgba(96, 165, 250, 0.4);
}
</style>
