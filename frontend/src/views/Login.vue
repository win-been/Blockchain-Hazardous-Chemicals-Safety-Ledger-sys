<template>
  <div class="login-container">
    <canvas ref="particleCanvas" class="particle-bg"></canvas>

    <div class="login-content">
      <div class="login-left">
        <div class="brand-section">
          <div class="logo-display">
            <span class="logo-mark">
              <img src="../assets/trace-mark.png" alt="农产品质量追溯系统" />
            </span>
            <span class="logo-wordmark">Farm Trace Chain</span>
          </div>
          <h1 class="brand-title">区块链农产品<br/><em>质量追溯</em>系统</h1>
          <p class="brand-subtitle">基于 FISCO BCOS + WeBase 的食品安全溯源平台</p>

          <div class="feature-list">
            <div class="feature-item" v-for="(feature, index) in features" :key="index" :style="{ animationDelay: `${index * 0.1}s` }">
              <div class="feature-icon">
                <el-icon :size="20" color="var(--accent-terracotta)">
                  <component :is="feature.icon" />
                </el-icon>
              </div>
              <div class="feature-text">
                <div class="feature-title">{{ feature.title }}</div>
                <div class="feature-desc">{{ feature.desc }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="login-right">
        <div class="login-card">
          <div class="login-header">
            <h2>欢迎登录</h2>
            <p>请选择您的角色账户登录系统</p>
          </div>

          <el-form ref="formRef" :model="form" :rules="rules" class="login-form" @submit.prevent="handleLogin">
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon color="var(--accent-terracotta)"><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                show-password
                @keyup.enter="handleLogin"
              >
                <template #prefix>
                  <el-icon color="var(--accent-terracotta)"><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>

            <el-button
              type="primary"
              size="large"
              :loading="loading"
              @click="handleLogin"
              class="login-btn"
              round
            >
              <el-icon v-if="!loading"><Right /></el-icon>
              {{ loading ? '登录中...' : '立即登录' }}
            </el-button>
          </el-form>

          <div class="divider">
            <span>测试账户（密码均为 123456）</span>
          </div>

          <div class="test-accounts">
            <div
              v-for="acc in testAccounts"
              :key="acc.username"
              class="account-card"
              :class="acc.className"
              @click="fillAccount(acc)"
            >
              <div class="account-icon">{{ acc.emoji }}</div>
              <div class="account-info">
                <div class="account-label">{{ acc.label }}</div>
                <div class="account-username">{{ acc.username }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { userLogin } from '../api'
import { ElMessage } from 'element-plus'
import { User, Lock, Right, CircleCheck, Connection, TrendCharts } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const loading = ref(false)
const particleCanvas = ref(null)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const features = [
  { icon: CircleCheck, title: '区块链存证', desc: '数据上链不可篡改' },
  { icon: Connection, title: '全链路追溯', desc: '从农田到餐桌可视化' },
  { icon: TrendCharts, title: '多方协同', desc: '6大角色协同监管' }
]

const testAccounts = [
  { username: 'farmer01', label: '农户', emoji: '🌾', className: 'farmer' },
  { username: 'processor01', label: '加工企业', emoji: '🏭', className: 'processor' },
  { username: 'logistics01', label: '物流企业', emoji: '🚚', className: 'logistics' },
  { username: 'seller01', label: '销售商', emoji: '🏪', className: 'seller' },
  { username: 'consumer01', label: '消费者', emoji: '👤', className: 'consumer' },
  { username: 'regulator01', label: '监管方', emoji: '🛡️', className: 'regulator' }
]

const fillAccount = (acc) => {
  form.username = acc.username
  form.password = '123456'
}

const handleLogin = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await userLogin(form)
    userStore.login(res.data)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) {
    ElMessage.error(e?.message || '登录失败')
  } finally {
    loading.value = false
  }
}

// 粒子背景动画
let animationId = null
let resizeHandler = null
onMounted(() => {
  const canvas = particleCanvas.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  let width = canvas.width = window.innerWidth
  let height = canvas.height = window.innerHeight

  const particles = []
  const particleCount = 120
  const colors = ['#0EA5E9', '#22D3EE', '#BAE6FD', '#38BDF8']

  class Particle {
    constructor() {
      this.x = Math.random() * width
      this.y = Math.random() * height
      this.radius = Math.random() * 2.5 + 0.5
      this.vx = (Math.random() - 0.5) * 0.6
      this.vy = (Math.random() - 0.5) * 0.6
      this.color = colors[Math.floor(Math.random() * colors.length)]
      this.alpha = Math.random() * 0.4 + 0.2
    }

    update() {
      this.x += this.vx
      this.y += this.vy
      if (this.x < 0 || this.x > width) this.vx *= -1
      if (this.y < 0 || this.y > height) this.vy *= -1
    }

    draw() {
      ctx.beginPath()
      ctx.arc(this.x, this.y, this.radius, 0, Math.PI * 2)
      ctx.fillStyle = this.color
      ctx.globalAlpha = this.alpha
      ctx.fill()
    }
  }

  for (let i = 0; i < particleCount; i++) {
    particles.push(new Particle())
  }

  const draw = () => {
    ctx.clearRect(0, 0, width, height)

    particles.forEach((p, i) => {
      p.update()
      p.draw()

      particles.forEach((p2, j) => {
        if (j <= i) return
        const dx = p.x - p2.x
        const dy = p.y - p2.y
        const dist = Math.sqrt(dx * dx + dy * dy)
        if (dist < 140) {
          ctx.beginPath()
          ctx.moveTo(p.x, p.y)
          ctx.lineTo(p2.x, p2.y)
          ctx.strokeStyle = '#0EA5E9'
          ctx.globalAlpha = (1 - dist / 140) * 0.12
          ctx.lineWidth = 0.8
          ctx.stroke()
        }
      })
    })

    ctx.globalAlpha = 1
    animationId = requestAnimationFrame(draw)
  }

  draw()

  resizeHandler = () => {
    width = canvas.width = window.innerWidth
    height = canvas.height = window.innerHeight
  }
  window.addEventListener('resize', resizeHandler)
})

onUnmounted(() => {
  if (animationId) cancelAnimationFrame(animationId)
  if (resizeHandler) window.removeEventListener('resize', resizeHandler)
})
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: var(--gradient-dark);
  position: relative;
  overflow: hidden;
  padding: 40px 20px;
}

.particle-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.login-content {
  display: flex;
  max-width: 1200px;
  width: 100%;
  gap: 60px;
  position: relative;
  z-index: 1;
  align-items: center;
}

.login-left {
  flex: 1;
  color: white;
}

.brand-section {
  max-width: 560px;
  animation: fadeInLeft 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.logo-display {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 12px;
  height: 52px;
  margin-bottom: 36px;
  padding: 6px 14px 6px 6px;
  background: rgba(7, 29, 20, 0.72);
  border: 1px solid rgba(143, 231, 116, 0.22);
  border-radius: 999px;
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.08), 0 16px 34px rgba(0, 0, 0, 0.18);
}

.logo-mark {
  width: 40px;
  height: 40px;
  border-radius: 999px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, rgba(255, 255, 255, 0.92), rgba(203, 246, 174, 0.7));
  border: 1px solid rgba(255, 255, 255, 0.68);
}

.logo-mark img {
  width: 28px;
  height: 28px;
  object-fit: contain;
  display: block;
}

.logo-wordmark {
  color: rgba(234, 255, 225, 0.86);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.brand-title {
  font-family: 'Fraunces', 'DM Serif Display', Georgia, serif;
  font-size: 46px;
  font-weight: 400;
  margin: 0 0 18px 0;
  letter-spacing: 0;
  line-height: 1.16;
}

.brand-title em {
  font-style: italic;
  color: #22D3EE;
}

.brand-subtitle {
  max-width: 430px;
  font-size: 15px;
  color: rgba(232, 244, 226, 0.72);
  margin-bottom: 42px;
  line-height: 1.7;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.feature-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  animation: fadeInUp 0.6s cubic-bezier(0.16, 1, 0.3, 1) backwards;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.feature-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  background: rgba(20, 94, 63, 0.72);
  backdrop-filter: blur(10px);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  border: 1px solid rgba(75, 220, 138, 0.42);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.12), 0 10px 26px rgba(0, 0, 0, 0.16);
}

.feature-icon .el-icon {
  color: #bdf777 !important;
}

.feature-text {
  flex: 1;
}

.feature-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 4px;
}

.feature-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.login-right {
  width: 480px;
  flex-shrink: 0;
}

.login-card {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(20px);
  border-radius: 8px;
  padding: 48px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
  border: 1px solid rgba(255, 255, 255, 0.3);
  animation: fadeInRight 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes fadeInRight {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.login-header {
  margin-bottom: 32px;
}

.login-header h2 {
  font-family: 'Fraunces', Georgia, serif;
  font-size: 32px;
  font-weight: 400;
  color: var(--ink-dark);
  margin: 0 0 8px 0;
  letter-spacing: -0.01em;
}

.login-header p {
  color: var(--text-muted);
  font-size: 14px;
  margin: 0;
}

.login-form {
  margin-bottom: 32px;
}

.login-form .el-form-item {
  margin-bottom: 20px;
}

.login-btn {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  background: var(--gradient-warm);
  border: none;
  margin-top: 8px;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 40px rgba(14, 165, 233, 0.32);
}

.divider {
  display: flex;
  align-items: center;
  margin: 32px 0 24px;
  color: var(--text-muted);
  font-size: 13px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-warm);
}

.divider span {
  padding: 0 16px;
}

.test-accounts {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.account-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px;
  background: var(--surface-light);
  border: 1.5px solid var(--border-warm);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.account-card:hover {
  transform: translateY(-2px);
  border-color: var(--accent-terracotta);
  box-shadow: var(--shadow-sm);
  background: white;
}

.account-icon {
  font-size: 24px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  background: white;
  border: 1px solid var(--border-warm);
}

.account-info {
  flex: 1;
}

.account-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--ink-dark);
  margin-bottom: 2px;
}

.account-username {
  font-size: 11px;
  color: var(--text-muted);
  font-family: 'Courier New', monospace;
}

@media (max-width: 1024px) {
  .login-left {
    display: none;
  }

  .login-content {
    justify-content: center;
  }
}
</style>
