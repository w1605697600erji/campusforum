<template>
  <div class="characters-scene">
    <!-- Purple tall character (back) -->
    <div
      ref="purpleRef"
      class="char char-purple"
      :style="purpleStyle"
    >
      <div class="char-eyes" :style="purpleEyesStyle">
        <div
          v-for="i in 2"
          :key="'p-' + i"
          class="eyeball"
          :style="eyeballStyle(18, isPurpleBlinking)"
        >
          <div
            v-if="!isPurpleBlinking"
            class="pupil"
            :style="pupilStyle(7, purpleForceLook)"
          />
        </div>
      </div>
    </div>

    <!-- Black tall character (middle) -->
    <div
      ref="blackRef"
      class="char char-black"
      :style="blackStyle"
    >
      <div class="char-eyes" :style="blackEyesStyle">
        <div
          v-for="i in 2"
          :key="'b-' + i"
          class="eyeball"
          :style="eyeballStyle(16, isBlackBlinking)"
        >
          <div
            v-if="!isBlackBlinking"
            class="pupil"
            :style="pupilStyle(6, blackForceLook)"
          />
        </div>
      </div>
    </div>

    <!-- Orange semi-circle (front left) -->
    <div
      ref="orangeRef"
      class="char char-orange"
      :style="orangeStyle"
    >
      <div class="char-eyes" :style="orangeEyesStyle">
        <div
          v-for="i in 2"
          :key="'o-' + i"
          class="pupil pupil-standalone"
          :style="pupilStyle(12, orangeForceLook)"
        />
      </div>
    </div>

    <!-- Yellow tall rounded (front right) -->
    <div
      ref="yellowRef"
      class="char char-yellow"
      :style="yellowStyle"
    >
      <div class="char-eyes" :style="yellowEyesStyle">
        <div
          v-for="i in 2"
          :key="'y-' + i"
          class="pupil pupil-standalone"
          :style="pupilStyle(12, yellowForceLook)"
        />
      </div>
      <div class="char-mouth" :style="yellowMouthStyle" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  isTyping: { type: Boolean, default: false },
  passwordLength: { type: Number, default: 0 },
  showPassword: { type: Boolean, default: false }
})

// Refs
const purpleRef = ref(null)
const blackRef = ref(null)
const orangeRef = ref(null)
const yellowRef = ref(null)

// Mouse tracking
const mouse = reactive({ x: 0, y: 0 })
const onMouseMove = (e) => { mouse.x = e.clientX; mouse.y = e.clientY }

onMounted(() => window.addEventListener('mousemove', onMouseMove))
onUnmounted(() => window.removeEventListener('mousemove', onMouseMove))

// Blink state
const isPurpleBlinking = ref(false)
const isBlackBlinking = ref(false)

// Peeking state
const isPurplePeeking = ref(false)

// Look-at-each-other state
const isLookingAtEachOther = ref(false)

// Track all timeouts for cleanup
const timeouts = []
function addTimeout(fn, delay) {
  const t = setTimeout(fn, delay)
  timeouts.push(t)
  return t
}

function clearAllTimeouts() {
  timeouts.forEach(clearTimeout)
  timeouts.length = 0
}

// Blink scheduler
function startBlinking(setBlinking) {
  const schedule = () => {
    const delay = Math.random() * 4000 + 3000
    addTimeout(() => {
      setBlinking(true)
      addTimeout(() => {
        setBlinking(false)
        schedule()
      }, 150)
    }, delay)
  }
  schedule()
}

onMounted(() => {
  startBlinking((v) => { isPurpleBlinking.value = v })
  startBlinking((v) => { isBlackBlinking.value = v })
})

onUnmounted(() => clearAllTimeouts())

// Typing -> look at each other
let lookTimeout = null
watch(() => props.isTyping, (typing) => {
  if (typing) {
    isLookingAtEachOther.value = true
    lookTimeout = setTimeout(() => { isLookingAtEachOther.value = false }, 800)
  } else {
    isLookingAtEachOther.value = false
    if (lookTimeout) { clearTimeout(lookTimeout); lookTimeout = null }
  }
})

// Password visible -> purple peeks
let peekTimeout = null
function schedulePeek() {
  if (peekTimeout) clearTimeout(peekTimeout)
  peekTimeout = setTimeout(() => {
    isPurplePeeking.value = true
    setTimeout(() => {
      isPurplePeeking.value = false
      // Re-schedule if still visible
      if (props.passwordLength > 0 && props.showPassword) {
        schedulePeek()
      }
    }, 800)
  }, Math.random() * 3000 + 2000)
}

watch([() => props.passwordLength, () => props.showPassword], ([len, show]) => {
  if (len > 0 && show) {
    schedulePeek()
  } else {
    isPurplePeeking.value = false
    if (peekTimeout) { clearTimeout(peekTimeout); peekTimeout = null }
  }
})

onUnmounted(() => {
  if (lookTimeout) clearTimeout(lookTimeout)
  if (peekTimeout) clearTimeout(peekTimeout)
})

// Position calculation
function calcFacePos(el) {
  if (!el) return { faceX: 0, faceY: 0, bodySkew: 0 }
  const rect = el.getBoundingClientRect()
  const cx = rect.left + rect.width / 2
  const cy = rect.top + rect.height / 3
  const dx = mouse.x - cx
  const dy = mouse.y - cy
  return {
    faceX: Math.max(-15, Math.min(15, dx / 20)),
    faceY: Math.max(-10, Math.min(10, dy / 30)),
    bodySkew: Math.max(-6, Math.min(6, -dx / 120))
  }
}

const purplePos = computed(() => calcFacePos(purpleRef.value))
const blackPos = computed(() => calcFacePos(blackRef.value))
const orangePos = computed(() => calcFacePos(orangeRef.value))
const yellowPos = computed(() => calcFacePos(yellowRef.value))

const hasPassword = computed(() => props.passwordLength > 0)
const passwordVisible = computed(() => hasPassword.value && props.showPassword)
const passwordHidden = computed(() => hasPassword.value && !props.showPassword)

// Styles
const purpleStyle = computed(() => {
  const typing = props.isTyping || passwordHidden.value
  const h = typing ? '440px' : '400px'
  let transform
  if (passwordVisible.value) {
    transform = 'skewX(0deg)'
  } else if (typing) {
    transform = `skewX(${(purplePos.value.bodySkew || 0) - 12}deg) translateX(40px)`
  } else {
    transform = `skewX(${purplePos.value.bodySkew || 0}deg)`
  }
  return { height: h, transform }
})

const purpleEyesStyle = computed(() => {
  const p = purplePos.value
  if (passwordVisible.value) return { left: '20px', top: '35px' }
  if (isLookingAtEachOther.value) return { left: '55px', top: '65px' }
  return { left: `${45 + p.faceX}px`, top: `${40 + p.faceY}px` }
})

const purpleForceLook = computed(() => {
  if (passwordVisible.value) return { x: isPurplePeeking.value ? 4 : -4, y: isPurplePeeking.value ? 5 : -4 }
  if (isLookingAtEachOther.value) return { x: 3, y: 4 }
  return null
})

const blackStyle = computed(() => {
  let transform
  if (passwordVisible.value) {
    transform = 'skewX(0deg)'
  } else if (isLookingAtEachOther.value) {
    transform = `skewX(${(blackPos.value.bodySkew || 0) * 1.5 + 10}deg) translateX(20px)`
  } else if (props.isTyping || passwordHidden.value) {
    transform = `skewX(${(blackPos.value.bodySkew || 0) * 1.5}deg)`
  } else {
    transform = `skewX(${blackPos.value.bodySkew || 0}deg)`
  }
  return { transform }
})

const blackEyesStyle = computed(() => {
  const p = blackPos.value
  if (passwordVisible.value) return { left: '10px', top: '28px' }
  if (isLookingAtEachOther.value) return { left: '32px', top: '12px' }
  return { left: `${26 + p.faceX}px`, top: `${32 + p.faceY}px` }
})

const blackForceLook = computed(() => {
  if (passwordVisible.value) return { x: -4, y: -4 }
  if (isLookingAtEachOther.value) return { x: 0, y: -4 }
  return null
})

const orangeStyle = computed(() => ({
  transform: passwordVisible.value ? 'skewX(0deg)' : `skewX(${orangePos.value.bodySkew || 0}deg)`
}))

const orangeEyesStyle = computed(() => {
  const p = orangePos.value
  if (passwordVisible.value) return { left: '50px', top: '85px' }
  return { left: `${82 + (p.faceX || 0)}px`, top: `${90 + (p.faceY || 0)}px` }
})

const orangeForceLook = computed(() => {
  if (passwordVisible.value) return { x: -5, y: -4 }
  return null
})

const yellowStyle = computed(() => ({
  transform: passwordVisible.value ? 'skewX(0deg)' : `skewX(${yellowPos.value.bodySkew || 0}deg)`
}))

const yellowEyesStyle = computed(() => {
  const p = yellowPos.value
  if (passwordVisible.value) return { left: '20px', top: '35px' }
  return { left: `${52 + (p.faceX || 0)}px`, top: `${40 + (p.faceY || 0)}px` }
})

const yellowForceLook = computed(() => {
  if (passwordVisible.value) return { x: -5, y: -4 }
  return null
})

const yellowMouthStyle = computed(() => {
  const p = yellowPos.value
  if (passwordVisible.value) return { left: '10px', top: '88px' }
  return { left: `${40 + (p.faceX || 0)}px`, top: `${88 + (p.faceY || 0)}px` }
})

// Eye rendering helpers
function eyeballStyle(size, blinking) {
  return {
    width: `${size}px`,
    height: blinking ? '2px' : `${size}px`,
    backgroundColor: 'white',
    borderRadius: '50%',
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center',
    overflow: 'hidden',
    transition: 'all 0.15s'
  }
}

function pupilStyle(size, forceLook) {
  const pos = forceLook || { x: 0, y: 0 }
  return {
    width: `${size}px`,
    height: `${size}px`,
    backgroundColor: '#2D2D2D',
    borderRadius: '50%',
    transform: `translate(${pos.x}px, ${pos.y}px)`,
    transition: 'transform 0.1s ease-out'
  }
}
</script>

<style scoped>
.characters-scene {
  position: relative;
  width: 550px;
  height: 400px;
}

.char {
  position: absolute;
  bottom: 0;
  transition: all 0.7s cubic-bezier(0.4, 0, 0.2, 1);
  transform-origin: bottom center;
}

.char-purple {
  left: 70px;
  width: 180px;
  height: 400px;
  background-color: #6C3FF5;
  border-radius: 10px 10px 0 0;
  z-index: 1;
}

.char-black {
  left: 240px;
  width: 120px;
  height: 310px;
  background-color: #2D2D2D;
  border-radius: 8px 8px 0 0;
  z-index: 2;
}

.char-orange {
  left: 0;
  width: 240px;
  height: 200px;
  background-color: #FF9B6B;
  border-radius: 120px 120px 0 0;
  z-index: 3;
}

.char-yellow {
  left: 310px;
  width: 140px;
  height: 230px;
  background-color: #E8D754;
  border-radius: 70px 70px 0 0;
  z-index: 4;
}

.char-eyes {
  position: absolute;
  display: flex;
  gap: 24px;
  transition: all 0.7s cubic-bezier(0.4, 0, 0.2, 1);
}

.char-black .char-eyes {
  gap: 18px;
}

.char-orange .char-eyes,
.char-yellow .char-eyes {
  gap: 24px;
}

.eyeball {
  flex-shrink: 0;
}

.pupil {
  flex-shrink: 0;
}

.pupil-standalone {
  flex-shrink: 0;
}

.char-mouth {
  position: absolute;
  width: 80px;
  height: 4px;
  background-color: #2D2D2D;
  border-radius: 9999px;
  transition: all 0.2s ease-out;
}

@media (max-width: 1023px) {
  .characters-scene {
    display: none;
  }
}
</style>
