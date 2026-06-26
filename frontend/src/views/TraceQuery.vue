<template>
  <div class="page-container">
    <div class="page-card">
      <div class="page-header">
        <div>
          <span class="eyebrow-badge">全链路追溯</span>
          <h2 class="page-title">
            <el-icon><Search /></el-icon>
            溯源<em>查询</em>
          </h2>
          <p class="page-desc">输入产品批次ID，查看从农田到餐桌的完整溯源链路</p>
        </div>
      </div>

      <div class="search-section">
        <el-input
          v-model="searchId"
          placeholder="请输入产品批次ID进行溯源查询"
          size="large"
          clearable
          class="search-input"
          @keyup.enter="handleQuery()"
        >
          <template #prefix>
            <el-icon color="var(--accent-terracotta)" :size="20"><Search /></el-icon>
          </template>
          <template #append>
            <el-button type="primary" class="chain-action-btn compact" @click="handleQuery()" :loading="loading" :icon="Search">
              查询溯源
            </el-button>
          </template>
        </el-input>
      </div>

      <div v-if="traceData" class="trace-result">
        <div class="result-header">
          <div class="product-summary">
            <div class="product-icon">
              {{ getCategoryEmoji(traceData.product.category) }}
            </div>
            <div class="product-basic">
              <h3>{{ traceData.product.productName }}</h3>
              <div class="product-meta">
                <el-tag size="small" round>{{ traceData.product.productId }}</el-tag>
                <el-tag :type="getStatusType(traceData.product.status)" size="small" round>
                  {{ getStatusLabel(traceData.product.status) }}
                </el-tag>
              </div>
            </div>
          </div>
          <div class="product-actions">
            <el-button @click="showQRCode = true" round>
              <el-icon><Picture /></el-icon>
              生成二维码
            </el-button>
            <el-button type="primary" class="chain-action-btn" @click="exportPDF" round>
              <el-icon><Download /></el-icon>
              导出报告
            </el-button>
          </div>
        </div>

        <el-descriptions :column="3" border class="product-details">
          <el-descriptions-item label="批次ID">{{ traceData.product.productId }}</el-descriptions-item>
          <el-descriptions-item label="产品名称">{{ traceData.product.productName }}</el-descriptions-item>
          <el-descriptions-item label="类别">{{ traceData.product.category }}</el-descriptions-item>
          <el-descriptions-item label="产地">{{ traceData.product.origin }}</el-descriptions-item>
          <el-descriptions-item label="农户">{{ traceData.product.farmerId }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ traceData.product.createTime }}</el-descriptions-item>
        </el-descriptions>

        <div class="trace-timeline-section">
          <div class="section-header">
            <h3>
              <el-icon color="var(--accent-terracotta)"><Connection /></el-icon>
              溯源链路
            </h3>
            <el-tag size="large" round effect="plain">共 {{ traceData.records.length }} 条记录</el-tag>
          </div>

          <div class="timeline-container">
            <div v-for="(record, index) in traceData.records" :key="index" class="timeline-item" :style="{ animationDelay: `${index * 0.1}s` }">
              <div class="timeline-dot" :style="{ background: getRoleColor(record.role) }"></div>
              <div class="timeline-connector" v-if="index < traceData.records.length - 1"></div>

              <div class="timeline-card">
                <div class="card-header">
                  <div class="card-title-group">
                    <el-tag :type="getRoleTagType(record.role)" size="large" round effect="plain">
                      {{ getRoleLabel(record.role) }}
                    </el-tag>
                    <span class="action-name">{{ record.action }}</span>
                  </div>
                  <span class="card-time">{{ record.createTime }}</span>
                </div>

                <div class="card-body">
                  <div class="info-row">
                    <span class="info-label">操作人</span>
                    <span class="info-value">{{ record.operator }}</span>
                  </div>
                  <div v-if="record.data" class="detail-data">
                    <span class="info-label">详细数据</span>
                    <div class="data-content">{{ formatData(record.data) }}</div>
                  </div>
                  <div v-if="record.txHash" class="tx-hash-row">
                    <span class="info-label">交易哈希</span>
                    <el-input :model-value="record.txHash" readonly size="small">
                      <template #append>
                        <el-button @click="copyHash(record.txHash)" size="small">复制</el-button>
                      </template>
                    </el-input>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-else-if="searched && !traceData" description="未找到该产品的溯源信息">
        <el-button type="primary" class="chain-action-btn" @click="$router.push('/product/list')" round>
          查看产品列表
        </el-button>
      </el-empty>
    </div>

    <!-- 二维码弹窗 -->
    <el-dialog v-model="showQRCode" title="产品溯源二维码" width="400px" center>
      <div class="qrcode-content">
        <div ref="qrcodeEl" class="qrcode-wrapper"></div>
        <div class="qrcode-info">
          <p>扫描二维码查看溯源信息</p>
          <p class="product-id">{{ traceData?.product.productId }}</p>
        </div>
        <el-button type="primary" class="chain-action-btn" @click="downloadQRCode" round block>
          <el-icon><Download /></el-icon>
          下载二维码
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, nextTick } from 'vue'
import { useRoute } from 'vue-router'
import { queryTrace } from '../api'
import { ElMessage } from 'element-plus'
import { Search, Connection, Picture, Download } from '@element-plus/icons-vue'
import QRCode from 'qrcode'

const route = useRoute()
const searchId = ref('')
const loading = ref(false)
const searched = ref(false)
const traceData = ref(null)
const showQRCode = ref(false)
const qrcodeEl = ref(null)

const normalizeProductId = (value) => {
  const text = Array.isArray(value) ? String(value[0] ?? '') : String(value ?? '')
  const trimmed = text.trim()
  if (!trimmed || /^\[object .+\]$/.test(trimmed)) return ''
  return trimmed
}

onMounted(() => {
  const initialId = normalizeProductId(route.query.id)
  if (initialId) {
    searchId.value = initialId
    handleQuery()
  }
})

const handleQuery = async () => {
  const productId = normalizeProductId(searchId.value)
  if (!productId) {
    searchId.value = ''
    ElMessage.warning('请输入产品批次ID')
    return
  }
  searchId.value = productId
  loading.value = true
  searched.value = true
  try {
    const res = await queryTrace(productId)
    traceData.value = res.data
    ElMessage.success('查询成功')
  } catch (e) {
    traceData.value = null
    if (!e?.silent) ElMessage.error(e?.message || '查询失败')
  } finally {
    loading.value = false
  }
}

watch(showQRCode, async (val) => {
  if (val && traceData.value) {
    await nextTick()
    const url = `${window.location.origin}/trace/query?id=${traceData.value.product.productId}`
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

const downloadQRCode = () => {
  const canvas = qrcodeEl.value?.querySelector('canvas')
  if (canvas) {
    const url = canvas.toDataURL('image/png')
    const a = document.createElement('a')
    a.href = url
    a.download = `溯源码-${traceData.value.product.productId}.png`
    a.click()
    ElMessage.success('二维码已下载')
  }
}

const exportPDF = () => {
  window.print()
  ElMessage.success('已打开打印窗口，可选择“另存为 PDF”')
}

const copyHash = (hash) => {
  navigator.clipboard.writeText(hash)
  ElMessage.success('已复制到剪贴板')
}

const getCategoryEmoji = (category) => {
  const map = { '水果': '🍎', '蔬菜': '🥬', '粮食': '🌾', '畜禽': '🐔', '水产': '🐟', '茶叶': '🍵' }
  return map[category] || '🌱'
}

const getStatusLabel = (s) => {
  return { 0: '已创建', 1: '种植中', 2: '已采摘', 3: '已加工', 4: '已质检', 5: '运输中', 6: '已销售' }[s] || '未知'
}

const getStatusType = (s) => {
  return { 0: 'info', 1: 'success', 2: 'success', 3: 'warning', 4: 'primary', 5: '', 6: 'danger' }[s] || ''
}

const getRoleLabel = (r) => {
  return { farmer: '农户', processor: '加工企业', logistics: '物流企业', seller: '销售商', regulator: '监管方' }[r] || r
}

const getRoleTagType = (r) => {
  return { farmer: 'success', processor: 'warning', logistics: '', seller: 'info', regulator: 'primary' }[r] || ''
}

const getRoleColor = (r) => {
  return {
    farmer: 'linear-gradient(135deg, #22c55e, #4ade80)',
    processor: 'linear-gradient(135deg, #f59e0b, #fbbf24)',
    logistics: 'linear-gradient(135deg, #6b7280, #9ca3af)',
    seller: 'linear-gradient(135deg, #3b82f6, #60a5fa)',
    regulator: 'linear-gradient(135deg, #8b5cf6, #a78bfa)'
  }[r] || 'linear-gradient(135deg, #0EA5E9, #22D3EE)'
}

const dataLabelMap = {
  area: '种植面积',
  yield: '预计产量',
  plantDate: '种植日期',
  variety: '种植品种',
  fertilizer: '肥料使用',
  pesticide: '农药使用',
  harvestDate: '采摘日期',
  quantity: '采摘数量',
  harvester: '采摘人员',
  processDate: '加工日期',
  processMethod: '加工方式',
  processPlace: '加工地点',
  inspectDate: '检测日期',
  inspectResult: '检测结果',
  inspectItems: '检测项目',
  inspectOrg: '检测机构',
  shipDate: '发货日期',
  transMethod: '运输方式',
  temperature: '运输温度',
  destination: '目的地',
  saleDate: '上架日期',
  price: '销售价格',
  store: '销售门店',
  remark: '备注'
}

const formatData = (data) => {
  try {
    const obj = JSON.parse(data)
    return Object.entries(obj)
      .filter(([, v]) => v)
      .map(([k, v]) => `${dataLabelMap[k] || k}: ${v}`)
      .join(' · ')
  } catch {
    return data
  }
}
</script>

<style scoped>
.search-section {
  margin-bottom: 40px;
}

.search-input {
  max-width: 800px;
  margin: 0 auto;
}

.trace-result {
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 24px;
  background: var(--surface-light);
  border-radius: 8px;
  border: 1px solid var(--border-warm);
}

.product-summary {
  display: flex;
  align-items: center;
  gap: 20px;
}

.product-icon {
  width: 72px;
  height: 72px;
  border-radius: 8px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 36px;
  border: 1px solid var(--border-warm);
}

.product-basic h3 {
  font-size: 22px;
  font-weight: 600;
  color: var(--ink-dark);
  margin: 0 0 8px 0;
}

.product-meta {
  display: flex;
  gap: 8px;
}

.product-actions {
  display: flex;
  gap: 12px;
}

.product-details {
  margin-bottom: 40px;
  border-radius: 8px;
  overflow: hidden;
}

.trace-timeline-section {
  margin-top: 40px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: var(--ink-dark);
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0;
}

.timeline-container {
  position: relative;
  padding-left: 40px;
}

.timeline-item {
  position: relative;
  margin-bottom: 24px;
  animation: slideInLeft 0.5s cubic-bezier(0.16, 1, 0.3, 1) backwards;
}

@keyframes slideInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.timeline-dot {
  position: absolute;
  left: -40px;
  top: 24px;
  width: 16px;
  height: 16px;
  border-radius: 50%;
  box-shadow: 0 0 0 4px rgba(14, 165, 233, 0.12);
  z-index: 2;
}

.timeline-connector {
  position: absolute;
  left: -32px;
  top: 40px;
  width: 2px;
  height: calc(100% + 24px);
  background: var(--border-warm);
  z-index: 1;
}

.timeline-card {
  background: var(--surface-white);
  border: 1px solid var(--border-warm);
  border-radius: 8px;
  padding: 24px;
  transition: all 0.3s;
}

.timeline-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateX(4px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-warm);
}

.card-title-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.action-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink-dark);
}

.card-time {
  font-size: 13px;
  color: var(--text-muted);
}

.card-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  gap: 12px;
}

.info-label {
  font-size: 13px;
  color: var(--text-muted);
  font-weight: 600;
  min-width: 60px;
}

.info-value {
  font-size: 14px;
  color: var(--ink-dark);
  font-weight: 500;
}

.detail-data {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.data-content {
  padding: 12px;
  background: var(--surface-light);
  border-radius: 8px;
  font-size: 13px;
  color: var(--ink-dark);
  line-height: 1.6;
}

.tx-hash-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.qrcode-content {
  text-align: center;
  padding: 20px;
}

.qrcode-wrapper {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
  padding: 20px;
  background: white;
  border-radius: 8px;
  border: 1px solid var(--border-warm);
}

.qrcode-info {
  margin-bottom: 20px;
}

.qrcode-info p {
  margin: 4px 0;
  color: var(--text-muted);
  font-size: 14px;
}

.product-id {
  font-family: 'Courier New', monospace;
  font-weight: 600;
  color: var(--ink-dark);
}
</style>
