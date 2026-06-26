<template>
  <div class="page-container">
    <div class="page-card">
      <div class="page-header">
        <div>
          <span class="eyebrow-badge">农户专属</span>
          <h2 class="page-title">
            <el-icon><Plus /></el-icon>
            创建产品<em>批次</em>
          </h2>
          <p class="page-desc">创建新的农产品批次并录入基本信息，数据将上链存证，永久可追溯</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="create-form">
        <div class="form-section">
          <div class="section-title">基本信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="产品批次ID" prop="productId">
                <el-input v-model="form.productId" placeholder="如：FARM-2025-001" size="large">
                  <template #prefix>
                    <el-icon color="var(--accent-terracotta)"><Tickets /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="产品名称" prop="productName">
                <el-input v-model="form.productName" placeholder="如：有机红富士苹果" size="large" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="产品类别" prop="category">
                <el-select v-model="form.category" placeholder="请选择类别" size="large" style="width:100%">
                  <el-option v-for="cat in categories" :key="cat.value" :label="cat.label" :value="cat.value">
                    <span style="float: left">{{ cat.emoji }} {{ cat.label }}</span>
                  </el-option>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="产地" prop="origin">
                <el-input v-model="form.origin" placeholder="如：重庆市北碚区天府镇" size="large" />
              </el-form-item>
            </el-col>
          </el-row>
        </div>

        <div class="form-section">
          <div class="section-title">生产信息</div>
          <el-row :gutter="24">
            <el-col :span="12">
              <el-form-item label="种植面积" prop="area">
                <el-input v-model="form.area" placeholder="如：50亩" size="large" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="预计产量" prop="yield">
                <el-input v-model="form.yield" placeholder="如：10000kg" size="large" />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="备注信息" prop="remark">
            <el-input v-model="form.remark" type="textarea" :rows="4" placeholder="其他补充信息" />
          </el-form-item>
        </div>

        <div class="form-actions">
          <el-button @click="resetForm" size="large" round>
            <el-icon><RefreshLeft /></el-icon>
            重置表单
          </el-button>
          <el-button type="primary" class="chain-action-btn" @click="submitForm" :loading="submitting" size="large" round>
            <el-icon v-if="!submitting"><Upload /></el-icon>
            {{ submitting ? '上链中...' : '创建并上链' }}
          </el-button>
        </div>
      </el-form>

      <div class="recent-section">
        <div class="recent-heading">
          <div>
            <strong>最近创建批次</strong>
            <span>创建并上链成功后，新批次会自动出现在这里</span>
          </div>
          <el-button @click="loadRecentProducts()" :loading="recentLoading" round>
            <el-icon><RefreshLeft /></el-icon>
            刷新
          </el-button>
        </div>
        <el-table :data="recentProducts" v-loading="recentLoading" size="large" class="recent-table" empty-text="暂无创建批次">
          <el-table-column prop="productId" label="批次ID" min-width="150" />
          <el-table-column prop="productName" label="产品名称" min-width="150" />
          <el-table-column prop="category" label="类别" width="100" />
          <el-table-column prop="origin" label="产地" min-width="170" />
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)" size="small" round effect="plain">
                {{ getStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="交易哈希" min-width="180">
            <template #default="{ row }">
              <span class="hash-text">{{ shortHash(row.txHash) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" min-width="170" />
          <el-table-column label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="goToTrace(row.productId)">
                <el-icon><View /></el-icon>
                查看溯源
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog v-model="showResult" width="520px" :show-close="false" center>
      <div class="result-content">
        <el-result :icon="resultData.success ? 'success' : 'error'" :title="resultData.success ? '产品创建成功！' : '创建失败'" :sub-title="resultData.message">
          <template #icon v-if="resultData.success">
            <div class="success-icon-wrapper">
              <el-icon :size="64" color="#22c55e"><CircleCheck /></el-icon>
            </div>
          </template>
          <template #extra v-if="resultData.success">
            <div class="tx-info">
              <div class="tx-label">交易哈希</div>
              <el-input v-model="resultData.txHash" readonly size="small">
                <template #append>
                  <el-button @click="copyHash">复制</el-button>
                </template>
              </el-input>
              <div class="tx-tip">
                <el-icon color="var(--accent-terracotta)"><Lock /></el-icon>
                数据已写入 FISCO BCOS 区块链，永久存证不可篡改
              </div>
            </div>
            <div class="action-btns">
              <el-button @click="showResult = false" round>关闭</el-button>
              <el-button type="primary" class="chain-action-btn" @click="goToTrace()" round>查看溯源</el-button>
            </div>
          </template>
        </el-result>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { createProduct, getProductList } from '../api'
import { ElMessage } from 'element-plus'
import { Plus, Tickets, Upload, RefreshLeft, CircleCheck, Lock, View } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)
const showResult = ref(false)
const recentLoading = ref(false)
const recentProducts = ref([])
const resultData = reactive({ success: false, message: '', txHash: '', productId: '' })

const form = reactive({
  productId: '', productName: '', category: '', origin: '',
  area: '', yield: '', remark: ''
})

const categories = [
  { value: '水果', label: '水果', emoji: '🍎' },
  { value: '蔬菜', label: '蔬菜', emoji: '🥬' },
  { value: '粮食', label: '粮食', emoji: '🌾' },
  { value: '畜禽', label: '畜禽', emoji: '🐔' },
  { value: '水产', label: '水产', emoji: '🐟' },
  { value: '茶叶', label: '茶叶', emoji: '🍵' }
]

const rules = {
  productId: [{ required: true, whitespace: true, message: '请输入产品批次ID', trigger: 'blur' }],
  productName: [{ required: true, whitespace: true, message: '请输入产品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }],
  origin: [{ required: true, whitespace: true, message: '请输入产地', trigger: 'blur' }],
  area: [{ required: true, whitespace: true, message: '请输入种植面积', trigger: 'blur' }],
  yield: [{ required: true, whitespace: true, message: '请输入预计产量', trigger: 'blur' }],
  remark: [{ required: true, whitespace: true, message: '请输入备注信息', trigger: 'blur' }]
}

const resetForm = () => {
  Object.keys(form).forEach(key => { form[key] = '' })
  formRef.value?.clearValidate()
}

const loadRecentProducts = async ({ silent = false } = {}) => {
  recentLoading.value = true
  try {
    const res = await getProductList()
    recentProducts.value = (res.data?.list || []).slice(0, 6)
  } catch (e) {
    if (!silent && !e?.silent) ElMessage.error(e?.message || '获取最近批次失败')
  } finally {
    recentLoading.value = false
  }
}

const submitForm = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    const payload = {
      productId: form.productId,
      productName: form.productName,
      category: form.category,
      origin: form.origin,
      action: '创建产品批次',
      data: JSON.stringify({ area: form.area, yield: form.yield, remark: form.remark })
    }
    const res = await createProduct(payload)
    resultData.success = true
    resultData.message = res.message
    resultData.txHash = res.data?.txHash || ''
    resultData.productId = form.productId
    showResult.value = true
    resetForm()
    await loadRecentProducts({ silent: true })
  } catch (e) {
    if (e?.silent) return
    resultData.success = false
    resultData.message = e?.message || '创建失败'
    showResult.value = true
  } finally {
    submitting.value = false
  }
}

const copyHash = () => {
  navigator.clipboard.writeText(resultData.txHash)
  ElMessage.success('已复制到剪贴板')
}

const getStatusLabel = (s) => ({ 0: '已创建', 1: '种植中', 2: '已采摘', 3: '已加工', 4: '已质检', 5: '运输中', 6: '已销售' }[s] || '未知')
const getStatusType = (s) => ({ 0: 'info', 1: 'success', 2: 'success', 3: 'warning', 4: 'primary', 5: '', 6: 'danger' }[s] || '')
const shortHash = (hash) => hash ? `${hash.slice(0, 10)}...${hash.slice(-8)}` : '-'

const goToTrace = (productId) => {
  const targetId = typeof productId === 'string' && productId.trim() ? productId.trim() : resultData.productId
  if (!targetId) {
    ElMessage.warning('暂无可查看产品批次')
    return
  }
  showResult.value = false
  router.push({ path: '/trace/query', query: { id: targetId } })
}

onMounted(() => { loadRecentProducts() })
</script>

<style scoped>
.page-header {
  margin-bottom: 40px;
}

.eyebrow-badge {
  display: inline-block;
  padding: 6px 16px;
  background: var(--accent-terracotta-light);
  color: var(--accent-terracotta);
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.05em;
  text-transform: uppercase;
  margin-bottom: 16px;
}

.page-title {
  font-family: 'Fraunces', 'DM Serif Display', Georgia, serif;
  font-size: 36px;
  font-weight: 400;
  color: var(--ink-dark);
  margin: 0 0 12px 0;
  display: flex;
  align-items: center;
  gap: 16px;
  letter-spacing: -0.02em;
}

.page-title em {
  font-style: italic;
  color: var(--accent-terracotta);
}

.page-desc {
  color: var(--text-muted);
  font-size: 15px;
  line-height: 1.6;
  margin: 0;
}

.create-form {
  max-width: 900px;
  margin: 0 auto;
}

.recent-section {
  margin-top: 34px;
  padding: 20px;
  background: #fbfcf6;
  border: 1px solid var(--border-warm);
  border-radius: 8px;
  box-shadow: var(--shadow-sm);
}

.recent-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.recent-heading strong {
  display: block;
  color: var(--ink-dark);
  font-size: 16px;
  margin-bottom: 4px;
}

.recent-heading span {
  color: var(--text-muted);
  font-size: 13px;
}

.recent-table {
  border: 1px solid var(--border-warm);
}

.hash-text {
  font-family: 'Courier New', monospace;
  color: var(--chain-green-deep);
  font-weight: 600;
}

.form-section {
  margin-bottom: 40px;
  padding-bottom: 32px;
  border-bottom: 1px solid var(--border-warm);
}

.form-section:last-of-type {
  border-bottom: none;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--ink-dark);
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-title::before {
  content: '';
  width: 4px;
  height: 20px;
  background: var(--gradient-warm);
  border-radius: 999px;
}

.result-content {
  padding: 20px;
}

.success-icon-wrapper {
  animation: scaleIn 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes scaleIn {
  from {
    transform: scale(0);
  }
  to {
    transform: scale(1);
  }
}

.tx-info {
  background: var(--surface-light);
  border-radius: 8px;
  padding: 24px;
  margin-bottom: 24px;
  border: 1px solid var(--border-warm);
}

.tx-label {
  font-size: 13px;
  color: var(--text-muted);
  font-weight: 600;
  margin-bottom: 8px;
  text-transform: uppercase;
  letter-spacing: 0.05em;
}

.tx-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  font-size: 13px;
  color: var(--text-muted);
  padding: 12px;
  background: rgba(14, 165, 233, 0.06);
  border-radius: 8px;
}

.action-btns {
  display: flex;
  gap: 12px;
  justify-content: center;
}

@media (max-width: 768px) {
  .recent-section {
    padding: 14px;
    overflow-x: auto;
  }

  .recent-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .recent-table {
    min-width: 900px;
  }
}
</style>
