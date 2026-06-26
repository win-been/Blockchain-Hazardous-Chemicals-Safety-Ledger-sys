<template>
  <div v-if="enabled" class="cursor-flair-layer" aria-hidden="true">
    <span
      v-for="item in flairPool"
      :key="item.id"
      ref="flairRefs"
      class="cursor-flair"
      :class="`variant-${item.variant}`"
    >
      <span>{{ item.label }}</span>
    </span>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, ref } from 'vue'
import gsap from 'gsap'

const labels = ['上链', '核验', '批次', '存证', '追溯']
const enabled = ref(false)
const flairRefs = ref([])
const flairPool = Array.from({ length: 18 }, (_, index) => ({
  id: index,
  variant: index % 5,
  label: labels[index % labels.length]
}))

let activeIndex = 0
let lastX = 0
let lastY = 0
let lastTime = 0

const getDistance = (x, y) => {
  const dx = x - lastX
  const dy = y - lastY
  return Math.sqrt(dx * dx + dy * dy)
}

const animateFlair = (target, x, y, direction) => {
  const xOffset = gsap.utils.random(-34, 34)
  const yOffset = gsap.utils.random(70, 132)
  const rotate = direction * gsap.utils.random(18, 46)
  const scale = gsap.utils.random(0.78, 1.04)

  gsap.killTweensOf(target)
  gsap.set(target, {
    x,
    y,
    xPercent: -50,
    yPercent: -50,
    rotation: rotate * 0.2,
    scale: 0.2,
    opacity: 0,
    clearProps: 'filter'
  })

  gsap.timeline()
    .to(target, {
      opacity: 0.95,
      scale,
      duration: 0.2,
      ease: 'back.out(2.8)'
    })
    .to(target, {
      x: x + xOffset,
      y: y + yOffset,
      rotation: rotate,
      opacity: 0,
      duration: 0.72,
      ease: 'power2.in',
      clearProps: 'transform,opacity'
    }, 0.08)
}

const handleMove = (event) => {
  const now = performance.now()
  const distance = getDistance(event.clientX, event.clientY)
  if (distance < 34 && now - lastTime < 70) return

  const direction = event.clientX >= lastX ? 1 : -1
  lastX = event.clientX
  lastY = event.clientY
  lastTime = now

  const target = flairRefs.value[activeIndex]
  activeIndex = (activeIndex + 1) % flairPool.length
  if (target) animateFlair(target, event.clientX, event.clientY, direction)
}

onMounted(async () => {
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches
  const coarsePointer = window.matchMedia('(pointer: coarse)').matches
  const compactViewport = window.matchMedia('(max-width: 768px)').matches
  enabled.value = !reduceMotion && !coarsePointer && !compactViewport
  if (!enabled.value) return

  await nextTick()
  gsap.set(flairRefs.value, { opacity: 0, scale: 0.2 })
  window.addEventListener('mousemove', handleMove, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('mousemove', handleMove)
  gsap.killTweensOf(flairRefs.value)
})
</script>

<style scoped>
.cursor-flair-layer {
  position: fixed;
  inset: 0;
  z-index: 180;
  pointer-events: none;
  overflow: hidden;
}

.cursor-flair {
  position: fixed;
  left: 0;
  top: 0;
  width: 58px;
  height: 28px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border-radius: 999px;
  border: 1px solid rgba(13, 40, 23, 0.2);
  background:
    radial-gradient(circle at 76% 24%, rgba(255, 255, 255, 0.84), transparent 28%),
    linear-gradient(96deg, #1fa45a 0%, #7be36d 62%, #d9f8a9 100%);
  color: #102018;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0;
  opacity: 0;
  box-shadow:
    inset 0 1px 0 rgba(255, 255, 255, 0.72),
    inset 0 -10px 18px rgba(25, 64, 34, 0.1),
    0 12px 26px rgba(54, 147, 75, 0.16);
  will-change: transform, opacity;
}

.cursor-flair::before {
  content: '';
  position: absolute;
  inset: -13px;
  border: 1px dashed rgba(42, 92, 56, 0.24);
  border-radius: 999px;
}

.cursor-flair span {
  position: relative;
  z-index: 1;
}

.cursor-flair.variant-1 {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background:
    radial-gradient(circle at 68% 24%, rgba(255, 255, 255, 0.84), transparent 28%),
    linear-gradient(135deg, #dcf7bb, #50c878);
}

.cursor-flair.variant-2 {
  width: 44px;
  background: linear-gradient(96deg, #264735, #8fd36d);
  color: #f8fff2;
}

.cursor-flair.variant-3 {
  width: 68px;
  background:
    radial-gradient(circle at 78% 24%, rgba(255, 255, 255, 0.82), transparent 28%),
    linear-gradient(96deg, #e7f8d6, #77d86d);
}

.cursor-flair.variant-4 {
  width: 28px;
  height: 38px;
  border-radius: 999px 999px 999px 4px;
}
</style>
