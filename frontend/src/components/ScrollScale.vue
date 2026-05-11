<template>
  <div :style="{ transform: `scale(${scale})`, willChange: 'transform', ...style }" :class="className">
    <slot />
  </div>
</template>

<script setup>
import { inject, computed } from 'vue'
import { SCROLL_ANIMATION_KEY } from '@/utils/scrollAnimation'

const props = defineProps({
  scaleRange: { type: Array, default: () => [1.2, 1] },
  inputRange: { type: Array, default: () => [0, 1] },
  className: { type: String, default: '' },
  style: { type: Object, default: () => ({}) },
})

const progress = inject(SCROLL_ANIMATION_KEY)
if (!progress) throw new Error('ScrollScale must be used within ScrollAnimation')

const scale = computed(() => {
  const t = progress.value
  const [inMin, inMax] = props.inputRange
  const [outMin, outMax] = props.scaleRange
  if (t <= inMin) return outMin
  if (t >= inMax) return outMax
  const ratio = (t - inMin) / (inMax - inMin)
  return outMin + (outMax - outMin) * ratio
})
</script>
