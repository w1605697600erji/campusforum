<template>
  <div ref="elRef" class="scroll-animation" :class="className">
    <slot />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, provide } from 'vue'
import { SCROLL_ANIMATION_KEY } from '@/utils/scrollAnimation'

const props = defineProps({
  className: { type: String, default: '' },
})

const elRef = ref(null)
const rawProgress = ref(0)
const smoothProgress = ref(0)
let spring = null
let rafId = null

function createSpring() {
  let current = 0, velocity = 0, target = 0, rid = null
  const listeners = new Set()
  function update() {
    const diff = target - current
    velocity += diff * 400 * 0.016
    velocity *= Math.pow(1 / (1 + 30 * 0.016), 1)
    current += velocity
    const rest = Math.abs(diff) < 0.001 && Math.abs(velocity) < 0.001
    if (rest) { current = target; velocity = 0; rid = null; listeners.forEach(fn => fn(current)); return }
    listeners.forEach(fn => fn(current))
    rid = requestAnimationFrame(update)
  }
  return {
    get current() { return current },
    setTarget(v) { target = v; if (!rid) rid = requestAnimationFrame(update) },
    onChange(fn) { listeners.add(fn); return () => listeners.delete(fn) },
    destroy() { if (rid) cancelAnimationFrame(rid); listeners.clear() }
  }
}

function update() {
  if (!elRef.value) return
  const rect = elRef.value.getBoundingClientRect()
  const vh = window.innerHeight
  rawProgress.value = Math.max(0, Math.min(1, (vh - rect.top) / (vh + rect.height)))
  spring?.setTarget(rawProgress.value)
}

function onScroll() {
  if (rafId) return
  rafId = requestAnimationFrame(() => { update(); rafId = null })
}

onMounted(() => {
  spring = createSpring()
  spring.onChange(v => { smoothProgress.value = v })
  window.addEventListener('scroll', onScroll, { passive: true })
  update()
})

onUnmounted(() => {
  window.removeEventListener('scroll', onScroll)
  if (rafId) cancelAnimationFrame(rafId)
  spring?.destroy()
})

provide(SCROLL_ANIMATION_KEY, smoothProgress)
</script>
