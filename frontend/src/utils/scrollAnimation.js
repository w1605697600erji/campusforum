import { ref, computed, onMounted, onUnmounted, provide, inject } from 'vue'

export const SCROLL_ANIMATION_KEY = Symbol('scrollAnimation')

/**
 * 弹簧平滑算法 (模拟 motion 的 useSpring)
 */
function createSpring({ damping = 30, stiffness = 400, restDelta = 0.001 } = {}) {
  let current = 0
  let velocity = 0
  let target = 0
  let rafId = null
  const listeners = new Set()

  function update() {
    const diff = target - current
    velocity += diff * stiffness * 0.016
    velocity *= Math.pow(1 / (1 + damping * 0.016), 1)
    current += velocity

    const isRest = Math.abs(diff) < restDelta && Math.abs(velocity) < restDelta
    if (isRest) {
      current = target
      velocity = 0
      rafId = null
      listeners.forEach(fn => fn(current))
      return
    }
    listeners.forEach(fn => fn(current))
    rafId = requestAnimationFrame(update)
  }

  return {
    get current() { return current },
    setTarget(v) {
      target = v
      if (!rafId) rafId = requestAnimationFrame(update)
    },
    onChange(fn) {
      listeners.add(fn)
      return () => listeners.delete(fn)
    },
    destroy() {
      if (rafId) cancelAnimationFrame(rafId)
      listeners.clear()
    }
  }
}

/**
 * 映射值: inputRange → outputRange (同 useTransform)
 */
function mapTransform(t, inputRange, outputRange) {
  if (t <= inputRange[0]) return outputRange[0]
  if (t >= inputRange[1]) return outputRange[1]
  const ratio = (t - inputRange[0]) / (inputRange[1] - inputRange[0])
  return outputRange[0] + (outputRange[1] - outputRange[0]) * ratio
}

/**
 * ===== ScrollAnimation =====
 * 容器组件: 追踪滚动进度 + 弹簧平滑
 */
export function createScrollAnimation() {
  const elRef = ref(null)
  const rawProgress = ref(0)
  const smoothProgress = ref(0)
  let spring = null
  let rafId = null

  function update() {
    if (!elRef.value) return
    const rect = elRef.value.getBoundingClientRect()
    const vh = window.innerHeight
    rawProgress.value = Math.max(0, Math.min(1, (vh - rect.top) / (vh + rect.height)))
    if (spring) spring.setTarget(rawProgress.value)
  }

  function onScroll() {
    if (rafId) return
    rafId = requestAnimationFrame(() => { update(); rafId = null })
  }

  function start() {
    spring = createSpring({ damping: 30, stiffness: 400, restDelta: 0.001 })
    spring.onChange(v => { smoothProgress.value = v })
    window.addEventListener('scroll', onScroll, { passive: true })
    update()
  }

  function stop() {
    window.removeEventListener('scroll', onScroll)
    if (rafId) cancelAnimationFrame(rafId)
    if (spring) spring.destroy()
  }

  function provider() {
    provide(SCROLL_ANIMATION_KEY, smoothProgress)
    return { elRef, start, stop }
  }

  return { elRef, smoothProgress, rawProgress, start, stop, provider }
}

/**
 * 获取滚动进度上下文
 */
export function useScrollProgress() {
  const progress = inject(SCROLL_ANIMATION_KEY)
  if (!progress) throw new Error('useScrollProgress must be used within ScrollAnimation')
  return progress
}

/**
 * ===== useTransform =====
 * 基于滚动进度的值映射
 */
export function useTransform(inputRange, outputRange) {
  const progress = useScrollProgress()
  return computed(() => mapTransform(progress.value, inputRange, outputRange))
}
