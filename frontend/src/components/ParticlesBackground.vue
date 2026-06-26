<template>
  <canvas ref="canvas" class="particles-canvas"></canvas>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const canvas = ref(null)
let animationId = null
let particles = []

onMounted(() => {
  const ctx = canvas.value.getContext('2d')
  let width = canvas.value.width = window.innerWidth
  let height = canvas.value.height = window.innerHeight
  const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches

  const colors = ['#6EDB6A', '#A8D96E', '#7CA074', '#F8FFF0']
  const particleCount = Math.min(46, Math.max(24, Math.floor(width / 38)))

  class Particle {
    constructor() {
      this.reset()
      this.y = Math.random() * height
    }

    reset() {
      this.x = Math.random() * width
      this.y = -10
      this.radius = Math.random() * 1.8 + 0.6
      this.color = colors[Math.floor(Math.random() * colors.length)]
      this.speed = Math.random() * 0.18 + 0.08
      this.opacity = Math.random() * 0.12 + 0.04
      this.drift = (Math.random() - 0.5) * 0.18
    }

    update() {
      this.y += this.speed
      this.x += this.drift

      if (this.y > height + 10) {
        this.reset()
      }

      if (this.x < -10 || this.x > width + 10) {
        this.x = Math.random() * width
      }
    }

    draw() {
      ctx.beginPath()
      ctx.arc(this.x, this.y, this.radius, 0, Math.PI * 2)
      ctx.fillStyle = this.color
      ctx.globalAlpha = this.opacity
      ctx.fill()
    }
  }

  // 初始化粒子
  for (let i = 0; i < particleCount; i++) {
    particles.push(new Particle())
  }

  // 绘制连接线
  const drawConnections = () => {
    for (let i = 0; i < particles.length; i++) {
      for (let j = i + 1; j < particles.length; j++) {
        const dx = particles[i].x - particles[j].x
        const dy = particles[i].y - particles[j].y
        const distance = Math.sqrt(dx * dx + dy * dy)

        if (distance < 132) {
          ctx.beginPath()
          ctx.moveTo(particles[i].x, particles[i].y)
          ctx.lineTo(particles[j].x, particles[j].y)
          ctx.strokeStyle = '#6EDB6A'
          ctx.globalAlpha = (1 - distance / 132) * 0.035
          ctx.lineWidth = 0.5
          ctx.stroke()
        }
      }
    }
  }

  // 动画循环
  const animate = () => {
    ctx.clearRect(0, 0, width, height)
    ctx.globalAlpha = 1

    particles.forEach(particle => {
      particle.update()
      particle.draw()
    })

    drawConnections()

    if (!reduceMotion) {
      animationId = requestAnimationFrame(animate)
    }
  }

  animate()

  // 响应窗口大小变化
  const handleResize = () => {
    width = canvas.value.width = window.innerWidth
    height = canvas.value.height = window.innerHeight
  }

  window.addEventListener('resize', handleResize)

  onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
  })
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  particles = []
})
</script>

<style scoped>
.particles-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  pointer-events: none;
  opacity: 0.3;
  mix-blend-mode: multiply;
}
</style>
