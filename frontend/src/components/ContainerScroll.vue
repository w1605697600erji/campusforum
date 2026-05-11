<template>
  <div class="scroll-container" ref="containerRef">
    <div class="scroll-inner">
      <div class="scroll-header" :style="{ transform: `translateY(${headerTranslate}px)` }">
        <slot name="header" />
      </div>
      <div
        class="scroll-card"
        :style="{
          transform: `rotateX(${rotateX}deg) scale(${scale})`,
          boxShadow: boxShadow
        }"
      >
        <div class="scroll-card-inner">
          <slot />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'

const containerRef = ref(null)
const progress = ref(0)
const isMobile = ref(false)

function updateProgress() {
  if (!containerRef.value) return
  const rect = containerRef.value.getBoundingClientRect()
  const vh = window.innerHeight
  // framer-motion useScroll({ target }) behavior:
  // 0 = element top at viewport bottom, 1 = element bottom at viewport top
  const p = (vh - rect.top) / (vh + rect.height)
  progress.value = Math.max(0, Math.min(1, p))
}

let rafId = null
function onScroll() {
  if (rafId) return
  rafId = requestAnimationFrame(() => {
    updateProgress()
    rafId = null
  })
}

function checkMobile() { isMobile.value = window.innerWidth <= 768 }

onMounted(() => {
  window.addEventListener('scroll', onScroll, { passive: true })
  checkMobile()
  window.addEventListener('resize', checkMobile)
  updateProgress()
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
  window.removeEventListener('resize', checkMobile)
  if (rafId) cancelAnimationFrame(rafId)
})

// rotate: [20, 0], scale: desktop [1.05, 1] / mobile [0.7, 0.9], translate: [0, -100]
const rotateX = computed(() => 20 - progress.value * 20)
const scale = computed(() => {
  const [from, to] = isMobile.value ? [0.7, 0.9] : [1.05, 1]
  return from + progress.value * (to - from)
})
const headerTranslate = computed(() => progress.value * -100)

const boxShadow = computed(() => {
  const p = progress.value
  return `0 0 #0000004d, 0 ${9 + 10 * (1 - p)}px ${20 + 10 * (1 - p)}px #0000004a, 0 ${37 * p}px ${37 * p}px #00000042, 0 ${84 * p}px ${50 * p}px #00000026, 0 ${149 * p}px ${60 * p}px #0000000a, 0 ${233 * p}px ${65 * p}px #00000003`
})
</script>

<style scoped>
.scroll-container {
  height: 80rem;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  padding: 8px;
}

@media (min-width: 768px) {
  .scroll-container {
    height: 60rem;
    padding: 80px;
  }
}

.scroll-inner {
  padding: 40px 0;
  width: 100%;
  position: relative;
  perspective: 1000px;
}

@media (min-width: 768px) {
  .scroll-inner {
    padding: 160px 0;
  }
}

.scroll-header {
  max-width: 1024px;
  margin: 0 auto;
  text-align: center;
  will-change: transform;
}

.scroll-card {
  max-width: 1024px;
  margin: -48px auto 0;
  height: 30rem;
  width: 100%;
  border: 4px solid #6C6C6C;
  padding: 8px;
  background: #222;
  border-radius: 30px;
  will-change: transform;
}

@media (min-width: 768px) {
  .scroll-card {
    height: 40rem;
    padding: 24px;
  }
}

.scroll-card-inner {
  height: 100%;
  width: 100%;
  overflow: hidden;
  border-radius: 16px;
  background: var(--color-surface-2);
}

@media (min-width: 768px) {
  .scroll-card-inner {
    padding: 16px;
  }
}
</style>
