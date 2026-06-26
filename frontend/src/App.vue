<template>
  <div id="app">
    <el-container v-if="userStore.isLoggedIn" class="main-container">
      <ParticlesBackground />
      <CursorFlairTrail />
      <el-header class="app-header">
        <div class="header-left">
          <div class="logo-wrapper">
            <img src="./assets/trace-mark.png" alt="农产品质量追溯平台" />
          </div>
          <div class="header-title">
            <h1>农产品质量追溯平台</h1>
            <span class="subtitle">FISCO BCOS + WeBase</span>
          </div>
        </div>
        <div class="header-right">
          <div class="user-badge">
            <el-tag :type="roleTagType" effect="plain" class="role-tag" round>{{ userStore.roleLabel }}</el-tag>
            <div class="user-info">
              <span class="user-name">{{ userStore.realName || userStore.username }}</span>
              <span class="user-company">{{ userStore.company || '独立用户' }}</span>
            </div>
          </div>
          <el-button class="logout-btn" @click="handleLogout" round>
            <el-icon><SwitchButton /></el-icon>
            退出
          </el-button>
        </div>
      </el-header>
      <el-container>
        <el-aside width="260px" class="app-aside">
          <div class="aside-content">
            <el-menu :default-active="$route.path" router class="aside-menu" :collapse="false">
              <el-menu-item index="/dashboard">
                <el-icon><HomeFilled /></el-icon>
                <span>系统首页</span>
              </el-menu-item>
              <el-menu-item index="/product/create" v-if="userStore.role === 'farmer'">
                <el-icon><Plus /></el-icon>
                <span>创建产品批次</span>
              </el-menu-item>
              <el-menu-item index="/trace/add" v-if="userStore.role !== 'consumer'">
                <el-icon><Upload /></el-icon>
                <span>溯源信息上链</span>
              </el-menu-item>
              <el-menu-item index="/trace/query">
                <el-icon><Search /></el-icon>
                <span>溯源查询</span>
              </el-menu-item>
              <el-menu-item index="/product/list">
                <el-icon><List /></el-icon>
                <span>产品列表</span>
              </el-menu-item>
            </el-menu>
            <div class="aside-footer">
              <div class="chain-status">
                <div class="status-indicator">
                  <span class="status-dot"></span>
                  <span class="status-text">区块链网络</span>
                </div>
                <div class="status-label">FISCO BCOS</div>
              </div>
            </div>
          </div>
        </el-aside>
        <el-main class="app-main">
          <router-view v-slot="{ Component }">
            <transition name="fade-slide" mode="out-in">
              <component :is="Component" :key="$route.fullPath" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
    <router-view v-else />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from './stores/user'
import { ElMessageBox } from 'element-plus'
import ParticlesBackground from './components/ParticlesBackground.vue'
import CursorFlairTrail from './components/CursorFlairTrail.vue'

const router = useRouter()
const userStore = useUserStore()

const roleTagType = computed(() => {
  const map = { farmer: 'success', processor: 'warning', logistics: '', seller: 'info', consumer: 'danger', regulator: 'primary' }
  return map[userStore.role] || ''
})

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  }).catch(() => {})
}
</script>

<style scoped>
.main-container {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  background:
    radial-gradient(circle at 12% 8%, rgba(126, 219, 116, 0.2), transparent 26%),
    radial-gradient(circle at 86% 12%, rgba(210, 238, 166, 0.28), transparent 30%),
    linear-gradient(135deg, #eef4e8 0%, #f8f8f0 42%, #e5eee0 100%);
  padding: 14px;
  gap: 14px;
}

.app-header {
  background: rgba(255, 255, 250, 0.88);
  backdrop-filter: blur(18px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 68px;
  border: 1px solid rgba(220, 229, 213, 0.92);
  border-radius: 12px;
  position: sticky;
  top: 14px;
  z-index: 100;
  box-shadow: 0 10px 34px rgba(31, 61, 39, 0.08);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-wrapper {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  background: linear-gradient(145deg, #f8fff2, #dbf5bd);
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid rgba(110, 170, 86, 0.32);
  overflow: hidden;
}

.logo-wrapper img {
  width: 30px;
  height: 30px;
  object-fit: contain;
  display: block;
}

.header-title h1 {
  font-family: inherit;
  color: var(--ink-dark);
  font-size: 18px;
  font-weight: 700;
  margin: 0;
  letter-spacing: 0;
  line-height: 1.3;
}

.header-title h1 em {
  font-style: normal;
  color: inherit;
  font-weight: inherit;
}

.subtitle {
  display: block;
  font-size: 11px;
  color: var(--text-muted);
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  margin-top: 2px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-badge {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  background: rgba(244, 247, 239, 0.82);
  border-radius: 999px;
  border: 1px solid #dce5d5;
}

.role-tag {
  font-weight: 600;
  font-size: 12px;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  color: var(--ink-dark);
  font-size: 14px;
  font-weight: 600;
}

.user-company {
  color: var(--text-muted);
  font-size: 11px;
}

.logout-btn {
  background: #183522;
  color: #f6fff1;
  border: none;
  padding: 10px 20px;
  transition: background 0.2s ease, transform 0.2s ease;
}

.logout-btn:hover {
  background: #234b31;
  transform: translateY(-1px);
}

.app-aside {
  background:
    linear-gradient(180deg, rgba(28, 55, 37, 0.98), rgba(17, 33, 24, 0.98));
  border: 1px solid rgba(24, 53, 34, 0.2);
  border-radius: 12px;
  min-height: calc(100vh - 104px);
  display: flex;
  flex-direction: column;
  box-shadow: 0 18px 42px rgba(31, 61, 39, 0.14);
}

.app-header + .el-container {
  gap: 14px;
}

.aside-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.aside-menu {
  border-right: none;
  flex: 1;
  padding: 12px;
  background: transparent;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: rgba(246, 255, 241, 0.78);
  --el-menu-hover-bg-color: rgba(255, 255, 250, 0.08);
  --el-menu-active-color: #132018;
}

.aside-menu .el-menu-item {
  margin: 4px 0;
  border-radius: 8px;
  height: 48px;
  line-height: 48px;
  font-weight: 500;
  color: rgba(246, 255, 241, 0.78);
  transition: background 0.2s ease, color 0.2s ease;
}

.aside-menu .el-menu-item:hover {
  background: rgba(255, 255, 250, 0.08);
  color: #ffffff;
}

.aside-menu .el-menu-item.is-active {
  background: linear-gradient(95deg, #eef9df, #bde96d);
  color: #132018;
  font-weight: 600;
}

.aside-menu .el-menu-item.is-active .el-icon {
  color: #132018;
}

.aside-footer {
  padding: 20px;
  border-top: 1px solid rgba(255, 255, 250, 0.12);
  background: rgba(0, 0, 0, 0.08);
}

.chain-status {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #16a34a;
}

.status-text {
  font-size: 13px;
  color: #f6fff1;
  font-weight: 600;
}

.status-label {
  font-size: 11px;
  color: rgba(246, 255, 241, 0.62);
  padding-left: 18px;
  font-weight: 500;
}

.app-main {
  background: rgba(248, 250, 243, 0.58);
  border: 1px solid rgba(220, 229, 213, 0.52);
  border-radius: 12px;
  min-height: calc(100vh - 104px);
  padding: 14px;
  position: relative;
  z-index: 1;
}

.app-aside {
  position: relative;
  z-index: 1;
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

@media (max-width: 900px) {
  .app-header {
    height: auto;
    min-height: 72px;
    padding: 12px;
    flex-wrap: wrap;
    gap: 12px;
    top: 8px;
  }

  .header-title h1 {
    font-size: 15px;
  }

  .header-right {
    width: 100%;
    justify-content: space-between;
    gap: 12px;
  }

  .user-badge {
    min-width: 0;
    flex: 1;
  }

  .user-info {
    min-width: 0;
  }

  .user-name,
  .user-company {
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .app-header + .el-container {
    flex-direction: column;
  }

  .app-aside {
    width: 100% !important;
    min-height: auto;
  }

  .aside-menu {
    display: flex;
    gap: 8px;
    overflow-x: auto;
    padding: 10px 12px;
  }

  .aside-menu .el-menu-item {
    flex: 0 0 auto;
    padding: 0 14px;
  }

  .aside-footer {
    display: none;
  }
}
</style>
