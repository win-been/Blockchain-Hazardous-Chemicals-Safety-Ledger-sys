<template>
  <div class="page-container">
    <div class="page-card">
      <div class="page-header">
        <div>
          <span class="eyebrow-badge">{{ listMeta.kicker }}</span>
          <h2 class="page-title">
            <el-icon><List /></el-icon>
            {{ listMeta.title }}<em>{{ listMeta.emphasis }}</em>
          </h2>
          <p class="page-desc">{{ listMeta.desc }}</p>
        </div>
        <el-button v-if="userStore.role === 'farmer'" type="primary" class="chain-action-btn" size="large" round @click="$router.push('/product/create')">
          <el-icon><Plus /></el-icon>
          创建产品批次
        </el-button>
      </div>

      <div class="role-focus-strip">
        <div>
          <span>当前角色</span>
          <strong>{{ userStore.roleLabel }}</strong>
        </div>
        <div>
          <span>重点批次</span>
          <strong>{{ listMeta.focus }}</strong>
        </div>
        <div>
          <span>可执行操作</span>
          <strong>{{ listMeta.action }}</strong>
        </div>
        <el-button v-if="listMeta.status !== null" @click="applyRoleFilter" round>查看我的待办</el-button>
      </div>

      <div class="filter-section">
        <el-input
          v-model="keyword"
          placeholder="搜索产品ID或名称"
          clearable
          class="filter-input"
          @keyup.enter="fetchList"
        >
          <template #prefix>
            <el-icon color="var(--accent-terracotta)"><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="statusFilter" placeholder="筛选状态" clearable class="filter-select">
          <el-option label="已创建" :value="0" />
          <el-option label="种植中" :value="1" />
          <el-option label="已采摘" :value="2" />
          <el-option label="已加工" :value="3" />
          <el-option label="已质检" :value="4" />
          <el-option label="运输中" :value="5" />
          <el-option label="已销售" :value="6" />
        </el-select>
        <el-button type="primary" @click="fetchList" :icon="Search" round>搜索</el-button>
        <el-button @click="resetFilter" :icon="RefreshLeft" round>重置</el-button>
      </div>

      <div class="table-wrapper">
        <el-table
          :data="productList"
          stripe
          v-loading="loading"
          class="product-table"
          :header-cell-style="{ background: '#F1F7FB', color: '#07111F', fontWeight: 600 }"
        >
          <el-table-column type="index" label="#" width="60" />
          <el-table-column prop="productId" label="批次ID" width="160" />
          <el-table-column prop="productName" label="产品名称" min-width="150">
            <template #default="{ row }">
              <div class="product-name-cell">
                <span class="category-emoji">{{ getCategoryEmoji(row.category) }}</span>
                <span>{{ row.productName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="类别" width="100" />
          <el-table-column prop="origin" label="产地" min-width="180" />
          <el-table-column prop="farmerId" label="农户" width="120" />
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small" round effect="plain">
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="170" />
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="viewTrace(row.productId)">
                <el-icon><View /></el-icon>
                查看溯源
              </el-button>
              <el-button link size="small" @click="showQR(row)">
                <el-icon><Picture /></el-icon>
                二维码
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!loading && productList.length === 0" description="暂无产品数据">
          <el-button type="primary" class="chain-action-btn" @click="$router.push('/product/create')" v-if="userStore.role === 'farmer'" round>
            创建第一个产品批次
          </el-button>
        </el-empty>
      </div>
    </div>

    <!-- 二维码弹窗 -->
    <el-dialog v-model="qrVisible" :title="`${currentProduct?.productName} - 溯源二维码`" width="400px" center>
      <div class="qrcode-dialog-content">
        <div ref="qrcodeEl" class="qrcode-display"></div>
        <div class="qr-info">
          <div class="qr-product-id">{{ currentProduct?.productId }}</div>
          <div class="qr-desc">扫描二维码查看完整溯源信息</div>
        </div>
        <el-button type="primary" class="chain-action-btn" @click="downloadQR" block round>
          <el-icon><Download /></el-icon>
          下载二维码
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { getProductList } from '../api'
import { ElMessage } from 'element-plus'
import { List, Plus, Search, RefreshLeft, View, Picture, Download } from '@element-plus/icons-vue'
import QRCode from 'qrcode'

const router = useRouter()
const userStore = useUserStore()
const productList = ref([])
const loading = ref(false)
const keyword = ref('')
const statusFilter = ref(null)
const qrVisible = ref(false)
const currentProduct = ref(null)
const qrcodeEl = ref(null)

const listMetaMap = {
  farmer: {
    kicker: '农户批次管理',
    title: '生产',
    emphasis: '批次',
    desc: '查看已创建的产品批次，重点处理已创建和种植中的产品。',
    focus: '已创建 / 种植中',
    action: '创建批次、种植/采摘上链',
    status: 0
  },
  processor: {
    kicker: '加工企业待办',
    title: '待加工',
    emphasis: '批次',
    desc: '查看已采摘批次，完成加工方式、加工地点和处理时间上链。',
    focus: '已采摘',
    action: '加工信息上链',
    status: 2
  },
  regulator: {
    kicker: '监管质检待办',
    title: '待质检',
    emphasis: '批次',
    desc: '查看已加工批次，录入检测项目、检测机构和检测结果。',
    focus: '已加工',
    action: '质检信息上链',
    status: 3
  },
  logistics: {
    kicker: '物流运输待办',
    title: '待运输',
    emphasis: '批次',
    desc: '查看已质检批次，记录运输方式、温度和目的地。',
    focus: '已质检',
    action: '物流信息上链',
    status: 4
  },
  seller: {
    kicker: '销售上架待办',
    title: '待上架',
    emphasis: '商品',
    desc: '查看运输中的批次，登记销售门店、上架日期和价格，完成终端销售上链。',
    focus: '运输中',
    action: '销售信息上链',
    status: 5
  },
  consumer: {
    kicker: '消费者查询',
    title: '可查询',
    emphasis: '商品',
    desc: '查看可追溯产品，进入溯源详情核验批次来源和交易凭证。',
    focus: '已销售 / 全部批次',
    action: '查看溯源、下载二维码',
    status: null
  }
}

const listMeta = computed(() => listMetaMap[userStore.role] || listMetaMap.consumer)

const fetchList = async () => {
  loading.value = true
  try {
    const params = {}
    if (keyword.value) params.keyword = keyword.value
    if (statusFilter.value !== null && statusFilter.value !== '') params.status = statusFilter.value
    const res = await getProductList(params)
    productList.value = res.data?.list || []
  } catch (e) {
    if (!e?.silent) ElMessage.error(e?.message || '获取列表失败')
  } finally {
    loading.value = false
  }
}

const resetFilter = () => {
  keyword.value = ''
  statusFilter.value = null
  fetchList()
}

const applyRoleFilter = () => {
  statusFilter.value = listMeta.value.status
  fetchList()
}

const getCategoryEmoji = (category) => {
  const map = { '水果': '🍎', '蔬菜': '🥬', '粮食': '🌾', '畜禽': '🐔', '水产': '🐟', '茶叶': '🍵' }
  return map[category] || '🌱'
}

const getStatusLabel = (s) => ({ 0: '已创建', 1: '种植中', 2: '已采摘', 3: '已加工', 4: '已质检', 5: '运输中', 6: '已销售' }[s] || '未知')
const getStatusType = (s) => ({ 0: 'info', 1: 'success', 2: 'success', 3: 'warning', 4: 'primary', 5: '', 6: 'danger' }[s] || '')

const viewTrace = (productId) => {
  router.push({ path: '/trace/query', query: { id: productId } })
}

const showQR = (product) => {
  currentProduct.value = product
  qrVisible.value = true
}

watch(qrVisible, async (val) => {
  if (val && currentProduct.value) {
    await nextTick()
    const url = `${window.location.origin}/trace/query?id=${currentProduct.value.productId}`
    if (qrcodeEl.value) {
      qrcodeEl.value.innerHTML = ''
      QRCode.toCanvas(url, { width: 280, margin: 2, color: { dark: '#07111F', light: '#FFFFFF' } }, (err, canvas) => {
        if (!err && qrcodeEl.value) {
          qrcodeEl.value.appendChild(canvas)
        }
      })
    }
  }
})

const downloadQR = () => {
  const canvas = qrcodeEl.value?.querySelector('canvas')
  if (canvas) {
    const url = canvas.toDataURL('image/png')
    const a = document.createElement('a')
    a.href = url
    a.download = `溯源码-${currentProduct.value.productId}.png`
    a.click()
    ElMessage.success('二维码已下载')
  }
}

onMounted(() => { fetchList() })
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 32px;
}

.filter-section {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 24px;
  padding: 20px;
  background: var(--surface-light);
  border-radius: 8px;
  border: 1px solid var(--border-warm);
}

.role-focus-strip {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr)) auto;
  gap: 12px;
  align-items: center;
  margin-bottom: 18px;
  padding: 16px;
  background: rgba(246, 250, 239, 0.76);
  border: 1px solid var(--border-warm);
  border-radius: 8px;
}

.role-focus-strip span {
  display: block;
  color: var(--text-muted);
  font-size: 12px;
  margin-bottom: 6px;
}

.role-focus-strip strong {
  color: var(--ink-dark);
  font-size: 14px;
}

.filter-input {
  flex: 1;
  max-width: 350px;
}

.filter-select {
  width: 150px;
}

.table-wrapper {
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid var(--border-warm);
}

.product-table {
  width: 100%;
}

.product-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.category-emoji {
  font-size: 18px;
}

.qrcode-dialog-content {
  text-align: center;
  padding: 20px;
}

.qrcode-display {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  border: 1px solid var(--border-warm);
}

.qr-info {
  margin-bottom: 24px;
}

.qr-product-id {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink-dark);
  font-family: 'Courier New', monospace;
  margin-bottom: 8px;
}

.qr-desc {
  font-size: 13px;
  color: var(--text-muted);
}

@media (max-width: 900px) {
  .page-header,
  .filter-section,
  .role-focus-strip {
    display: grid;
    grid-template-columns: 1fr;
  }

  .filter-input,
  .filter-select {
    max-width: none;
    width: 100%;
  }
}
</style>
