<template>
  <div class="page-container">
    <div class="page-card">
      <div class="page-header">
        <div>
          <span class="eyebrow-badge">{{ userStore.roleLabel }}</span>
          <h2 class="page-title">
            <el-icon><Upload /></el-icon>
            溯源信息<em>上链</em>
          </h2>
          <p class="page-desc">{{ roleAlertTitle }}</p>
        </div>
      </div>

      <div class="trace-workspace">
        <div class="trace-primary">
          <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" class="trace-form">
            <div class="form-section">
              <div class="section-title">产品查询</div>
              <el-form-item label="产品批次ID" prop="productId">
                <el-input v-model="form.productId" placeholder="请输入要追溯的产品批次ID" size="large">
                  <template #prefix>
                    <el-icon color="var(--accent-terracotta)"><Tickets /></el-icon>
                  </template>
                  <template #append>
                    <el-button class="chain-action-btn compact" @click="searchProduct()" :loading="searching" :icon="Search">查询</el-button>
                  </template>
                </el-input>
              </el-form-item>

              <div v-if="productInfo" class="product-info-card">
                <div class="info-header">
                  <div class="product-icon">{{ getCategoryEmoji(productInfo.category) }}</div>
                  <div class="product-details">
                    <h4>{{ productInfo.productName }}</h4>
                    <div class="product-tags">
                      <el-tag size="small" round>{{ productInfo.category }}</el-tag>
                      <el-tag size="small" round>{{ productInfo.origin }}</el-tag>
                      <el-tag :type="statusType" size="small" round>{{ statusLabel }}</el-tag>
                    </div>
                    <div class="next-step-hint" :class="{ blocked: !canSubmitCurrentStep }">
                      <el-icon><Connection /></el-icon>
                      {{ nextStepText }}
                    </div>
                  </div>
                </div>
              </div>

              <div v-if="productInfo" class="trace-history-card">
                <div class="history-heading">
                  <div>
                    <strong>本批次已上链记录</strong>
                    <span>新增溯源信息上链成功后会自动出现在这里</span>
                  </div>
                  <el-tag round effect="plain">{{ traceRecords.length }} 条记录</el-tag>
                </div>
                <el-table :data="traceRecords" size="large" class="history-table" empty-text="暂无溯源记录">
                  <el-table-column prop="action" label="环节" min-width="120" />
                  <el-table-column label="操作方" min-width="150">
                    <template #default="{ row }">
                      {{ roleName(row.role) }} / {{ row.operator || '-' }}
                    </template>
                  </el-table-column>
                  <el-table-column label="业务摘要" min-width="220">
                    <template #default="{ row }">
                      <span class="data-summary">{{ dataSummary(row.data) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="交易哈希" min-width="180">
                    <template #default="{ row }">
                      <span class="hash-text">{{ shortHash(row.txHash) }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column label="上链时间" min-width="170">
                    <template #default="{ row }">
                      {{ formatTime(row.createTime) }}
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>

            <div v-if="productInfo" class="form-section">
              <div class="section-title">操作信息</div>
              <el-form-item label="操作类型" prop="action">
                <el-select
                  v-model="form.action"
                  :placeholder="canSubmitCurrentStep ? '请选择操作类型' : '当前角色暂不能录入下一步'"
                  :disabled="!canSubmitCurrentStep"
                  size="large"
                  style="width:100%"
                >
                  <el-option v-for="opt in availableActionOptions" :key="opt.value" :label="opt.label" :value="opt.value">
                    <span>{{ opt.emoji }} {{ opt.label }}</span>
                  </el-option>
                </el-select>
              </el-form-item>

          <!-- 种植信息 -->
          <template v-if="form.action === '种植信息'">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="种植日期">
                  <el-date-picker v-model="extra.plantDate" type="date" value-format="YYYY-MM-DD" style="width:100%" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="种植品种">
                  <el-input v-model="extra.variety" placeholder="如：红富士" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="肥料使用">
                  <el-input v-model="extra.fertilizer" placeholder="如：有机肥" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="农药使用">
                  <el-input v-model="extra.pesticide" placeholder="如：无农药" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- 采摘信息 -->
          <template v-if="form.action === '采摘信息'">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="采摘日期">
                  <el-date-picker v-model="extra.harvestDate" type="date" value-format="YYYY-MM-DD" style="width:100%" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="采摘数量">
                  <el-input v-model="extra.quantity" placeholder="如：5000kg" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="采摘人员">
              <el-input v-model="extra.harvester" size="large" />
            </el-form-item>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="产品等级">
                  <el-input v-model="extra.harvestGrade" placeholder="如：一级果" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="暂存条件">
                  <el-input v-model="extra.storageCondition" placeholder="如：阴凉通风 / 2-8℃" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- 加工信息 -->
          <template v-if="form.action === '加工信息'">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="加工日期">
                  <el-date-picker v-model="extra.processDate" type="date" value-format="YYYY-MM-DD" style="width:100%" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="加工方式">
                  <el-input v-model="extra.processMethod" placeholder="如：清洗分拣包装" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="加工地点">
              <el-input v-model="extra.processPlace" size="large" />
            </el-form-item>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="包装规格">
                  <el-input v-model="extra.packageSpec" placeholder="如：5kg/箱" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="加工批号">
                  <el-input v-model="extra.processBatchNo" placeholder="如：PKG-2026-001" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- 质检信息 -->
          <template v-if="form.action === '质检信息'">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="检测日期">
                  <el-date-picker v-model="extra.inspectDate" type="date" value-format="YYYY-MM-DD" style="width:100%" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="检测结果">
                  <el-radio-group v-model="extra.inspectResult" size="large">
                    <el-radio label="合格">✅ 合格</el-radio>
                    <el-radio label="不合格">❌ 不合格</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="检测项目">
                  <el-input v-model="extra.inspectItems" placeholder="如：农残检测、重金属检测" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="检测机构">
                  <el-input v-model="extra.inspectOrg" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="报告编号">
              <el-input v-model="extra.reportNo" placeholder="如：QC-2026-001" size="large" />
            </el-form-item>
          </template>

          <!-- 物流信息 -->
          <template v-if="form.action === '物流信息'">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="发货日期">
                  <el-date-picker v-model="extra.shipDate" type="date" value-format="YYYY-MM-DD" style="width:100%" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="运输方式">
                  <el-select v-model="extra.transMethod" style="width:100%" size="large">
                    <el-option label="🚚 冷链运输" value="冷链运输" />
                    <el-option label="🚛 常温运输" value="常温运输" />
                    <el-option label="✈️ 航空运输" value="航空运输" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="运输温度">
                  <el-input v-model="extra.temperature" placeholder="如：2-8℃" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="目的地">
                  <el-input v-model="extra.destination" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="车牌/车次">
                  <el-input v-model="extra.vehicleNo" placeholder="如：渝A12345" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="物流单号">
                  <el-input v-model="extra.trackingNo" placeholder="如：WL-2026-001" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- 销售信息 -->
          <template v-if="form.action === '销售信息'">
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="上架日期">
                  <el-date-picker v-model="extra.saleDate" type="date" value-format="YYYY-MM-DD" style="width:100%" size="large" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="销售价格">
                  <el-input v-model="extra.price" placeholder="如：12.8元/kg" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="销售门店">
              <el-input v-model="extra.store" size="large" />
            </el-form-item>
            <el-row :gutter="24">
              <el-col :span="12">
                <el-form-item label="销售渠道">
                  <el-select v-model="extra.saleChannel" style="width:100%" size="large">
                    <el-option label="线下门店" value="线下门店" />
                    <el-option label="社区团购" value="社区团购" />
                    <el-option label="电商平台" value="电商平台" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="货架/库存">
                  <el-input v-model="extra.shelfInfo" placeholder="如：A03货架 / 120kg" size="large" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="其他补充说明" />
          </el-form-item>
        </div>

        <div class="form-actions" v-if="productInfo">
          <el-button @click="resetForm" size="large" round>
            <el-icon><RefreshLeft /></el-icon>
            重置表单
          </el-button>
          <el-button type="primary" class="chain-action-btn" @click="submitForm" :loading="submitting" :disabled="!canSubmitCurrentStep" size="large" round>
            <el-icon v-if="!submitting"><Upload /></el-icon>
            {{ submitting ? '上链中...' : '提交上链' }}
          </el-button>
        </div>
          </el-form>
        </div>

        <aside class="chain-items-panel">
          <div class="chain-items-header">
            <div>
              <span class="chain-items-kicker">链上物品库</span>
              <h3>已上链物品</h3>
              <p>已创建上链的批次会进入这里，点击可直接查看并继续录入下一环节。</p>
            </div>
            <el-tag round effect="plain">{{ filteredChainProducts.length }} 件</el-tag>
          </div>

          <div class="chain-items-tools">
            <el-input v-model="chainKeyword" placeholder="搜索批次或名称" clearable>
              <template #prefix>
                <el-icon color="var(--accent-terracotta)"><Search /></el-icon>
              </template>
            </el-input>
            <el-button @click="loadChainProducts()" :loading="chainLoading" round>
              <el-icon><RefreshLeft /></el-icon>
            </el-button>
          </div>

          <div v-loading="chainLoading" class="chain-items-list">
            <button
              v-for="item in filteredChainProducts"
              :key="item.productId"
              type="button"
              class="chain-item"
              :class="{ active: item.productId === form.productId }"
              @click="selectChainProduct(item)"
            >
              <div class="chain-item-icon">{{ getCategoryEmoji(item.category) }}</div>
              <div class="chain-item-body">
                <div class="chain-item-title">
                  <strong>{{ item.productName }}</strong>
                  <el-tag :type="getStatusType(item.status)" size="small" round effect="plain">
                    {{ getStatusLabel(item.status) }}
                  </el-tag>
                </div>
                <div class="chain-item-meta">
                  <span>{{ item.productId }}</span>
                  <span>{{ item.origin || '未填写产地' }}</span>
                </div>
                <div class="chain-item-hash">{{ shortHash(item.txHash) }}</div>
              </div>
            </button>

            <el-empty v-if="!chainLoading && filteredChainProducts.length === 0" description="暂无已上链物品" />
          </div>
        </aside>
      </div>
    </div>

    <el-dialog v-model="showResult" width="520px" :show-close="false" center>
      <div class="result-content">
        <el-result :icon="resultData.success ? 'success' : 'error'" :title="resultData.success ? '信息上链成功！' : '上链失败'" :sub-title="resultData.message">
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
                数据已写入区块链，永久存证不可篡改
              </div>
            </div>
            <div class="action-btns">
              <el-button @click="showResult = false" round>继续录入</el-button>
              <el-button type="primary" class="chain-action-btn" @click="goToTrace()" round>查看溯源</el-button>
            </div>
          </template>
        </el-result>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { addTraceInfo, getProductList, queryTrace } from '../api'
import { ElMessage } from 'element-plus'
import { Upload, Search, Tickets, RefreshLeft, CircleCheck, Lock, Connection } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const submitting = ref(false)
const searching = ref(false)
const showResult = ref(false)
const productInfo = ref(null)
const traceRecords = ref([])
const chainProducts = ref([])
const chainLoading = ref(false)
const chainKeyword = ref('')

const resultData = reactive({ success: false, message: '', txHash: '', productId: '' })
const form = reactive({ productId: '', action: '', remark: '' })
const extra = reactive({
  plantDate: '', variety: '', fertilizer: '', pesticide: '',
  harvestDate: '', quantity: '', harvester: '',
  harvestGrade: '', storageCondition: '',
  processDate: '', processMethod: '', processPlace: '', packageSpec: '', processBatchNo: '',
  inspectDate: '', inspectResult: '合格', inspectItems: '', inspectOrg: '', reportNo: '',
  shipDate: '', transMethod: '', temperature: '', destination: '', vehicleNo: '', trackingNo: '',
  saleDate: '', price: '', store: '', saleChannel: '', shelfInfo: ''
})

const rules = {
  productId: [{ required: true, whitespace: true, message: '请输入产品批次ID', trigger: 'blur' }],
  action: [{ required: true, message: '请选择操作类型', trigger: 'change' }]
}

const requiredFieldMap = {
  种植信息: [
    ['plantDate', '种植日期'],
    ['variety', '种植品种'],
    ['fertilizer', '肥料使用'],
    ['pesticide', '农药使用']
  ],
  采摘信息: [
    ['harvestDate', '采摘日期'],
    ['quantity', '采摘数量'],
    ['harvester', '采摘人员'],
    ['harvestGrade', '产品等级'],
    ['storageCondition', '暂存条件']
  ],
  加工信息: [
    ['processDate', '加工日期'],
    ['processMethod', '加工方式'],
    ['processPlace', '加工地点'],
    ['packageSpec', '包装规格'],
    ['processBatchNo', '加工批号']
  ],
  质检信息: [
    ['inspectDate', '检测日期'],
    ['inspectResult', '检测结果'],
    ['inspectItems', '检测项目'],
    ['inspectOrg', '检测机构'],
    ['reportNo', '报告编号']
  ],
  物流信息: [
    ['shipDate', '发货日期'],
    ['transMethod', '运输方式'],
    ['temperature', '运输温度'],
    ['destination', '目的地'],
    ['vehicleNo', '车牌/车次'],
    ['trackingNo', '物流单号']
  ],
  销售信息: [
    ['saleDate', '上架日期'],
    ['price', '销售价格'],
    ['store', '销售门店'],
    ['saleChannel', '销售渠道'],
    ['shelfInfo', '货架/库存']
  ]
}

const roleAlertTitle = computed(() => {
  const map = {
    farmer: '可录入种植信息和采摘信息',
    processor: '可录入加工信息',
    logistics: '可录入物流运输信息',
    seller: '可录入销售信息',
    regulator: '可录入质检信息'
  }
  return map[userStore.role] || ''
})

const actionOptions = computed(() => {
  const map = {
    farmer: [
      { label: '种植信息', value: '种植信息', emoji: '🌱' },
      { label: '采摘信息', value: '采摘信息', emoji: '🍎' }
    ],
    processor: [{ label: '加工信息', value: '加工信息', emoji: '🏭' }],
    logistics: [{ label: '物流信息', value: '物流信息', emoji: '🚚' }],
    seller: [{ label: '销售信息', value: '销售信息', emoji: '🏪' }],
    regulator: [{ label: '质检信息', value: '质检信息', emoji: '🔬' }]
  }
  return map[userStore.role] || []
})

const statusLabel = computed(() => {
  const map = { 0: '已创建', 1: '种植中', 2: '已采摘', 3: '已加工', 4: '已质检', 5: '运输中', 6: '已销售' }
  return map[productInfo.value?.status] || '未知'
})

const statusType = computed(() => {
  const map = { 0: 'info', 1: 'success', 2: 'success', 3: 'warning', 4: 'primary', 5: '', 6: 'danger' }
  return map[productInfo.value?.status] || ''
})

const filteredChainProducts = computed(() => {
  const keyword = chainKeyword.value.trim().toLowerCase()
  if (!keyword) return chainProducts.value
  return chainProducts.value.filter(item => {
    return [item.productId, item.productName, item.category, item.origin]
      .some(value => String(value || '').toLowerCase().includes(keyword))
  })
})

const roleLabelMap = {
  farmer: '农户',
  processor: '加工企业',
  regulator: '监管方',
  logistics: '物流企业',
  seller: '销售商'
}

const flowSteps = [
  { status: 1, role: 'farmer', action: '种植信息' },
  { status: 2, role: 'farmer', action: '采摘信息' },
  { status: 3, role: 'processor', action: '加工信息' },
  { status: 4, role: 'regulator', action: '质检信息' },
  { status: 5, role: 'logistics', action: '物流信息' },
  { status: 6, role: 'seller', action: '销售信息' }
]

const nextStep = computed(() => {
  if (!productInfo.value) return null
  return flowSteps.find(step => step.status === Number(productInfo.value.status) + 1) || null
})

const availableActionOptions = computed(() => {
  if (!nextStep.value || nextStep.value.role !== userStore.role) return []
  return actionOptions.value.filter(opt => opt.value === nextStep.value.action)
})

const canSubmitCurrentStep = computed(() => availableActionOptions.value.length > 0)

const nextStepText = computed(() => {
  if (!productInfo.value) return ''
  if (!nextStep.value) return '该产品已完成全部溯源流程'
  const owner = roleLabelMap[nextStep.value.role]
  if (nextStep.value.role === userStore.role) {
    return `下一步：${nextStep.value.action}`
  }
  return `下一步需由${owner}录入${nextStep.value.action}`
})

const getCategoryEmoji = (category) => {
  const map = { '水果': '🍎', '蔬菜': '🥬', '粮食': '🌾', '畜禽': '🐔', '水产': '🐟', '茶叶': '🍵' }
  return map[category] || '🌱'
}

const getStatusLabel = (s) => ({ 0: '已创建', 1: '种植中', 2: '已采摘', 3: '已加工', 4: '已质检', 5: '运输中', 6: '已销售' }[s] || '未知')
const getStatusType = (s) => ({ 0: 'info', 1: 'success', 2: 'success', 3: 'warning', 4: 'primary', 5: '', 6: 'danger' }[s] || '')

const roleName = (role) => ({
  farmer: '农户',
  processor: '加工企业',
  regulator: '监管方',
  logistics: '物流企业',
  seller: '销售商',
  consumer: '消费者'
}[role] || role || '-')

const shortHash = (hash) => hash ? `${hash.slice(0, 10)}...${hash.slice(-8)}` : '-'

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN', { hour12: false })
}

const fieldName = (key) => ({
  remark: '备注',
  plantDate: '种植日期',
  variety: '品种',
  fertilizer: '肥料',
  pesticide: '农药',
  harvestDate: '采摘日期',
  quantity: '数量',
  harvester: '采摘人员',
  harvestGrade: '等级',
  storageCondition: '暂存条件',
  processDate: '加工日期',
  processMethod: '加工方式',
  processPlace: '加工地点',
  packageSpec: '包装规格',
  processBatchNo: '加工批号',
  inspectDate: '检测日期',
  inspectResult: '检测结果',
  inspectItems: '检测项目',
  inspectOrg: '检测机构',
  reportNo: '报告编号',
  shipDate: '发货日期',
  transMethod: '运输方式',
  temperature: '运输温度',
  destination: '目的地',
  vehicleNo: '车牌/车次',
  trackingNo: '物流单号',
  saleDate: '上架日期',
  price: '销售价格',
  store: '销售门店',
  saleChannel: '销售渠道',
  shelfInfo: '货架/库存'
}[key] || key)

const dataSummary = (data) => {
  if (!data) return '-'
  try {
    const parsed = JSON.parse(data)
    const values = Object.entries(parsed)
      .filter(([, value]) => value !== '' && value !== null && value !== undefined)
      .slice(0, 3)
      .map(([key, value]) => `${fieldName(key)}：${value}`)
    return values.length ? values.join('；') : '-'
  } catch (e) {
    return data
  }
}

const loadChainProducts = async ({ silent = false } = {}) => {
  chainLoading.value = true
  try {
    const res = await getProductList()
    chainProducts.value = (res.data?.list || []).filter(item => item.txHash)
  } catch (e) {
    if (!silent && !e?.silent) ElMessage.error(e?.message || '获取已上链物品失败')
  } finally {
    chainLoading.value = false
  }
}

const selectChainProduct = async (item) => {
  form.productId = item.productId
  await searchProduct({ silent: true })
}

const searchProduct = async ({ silent = false } = {}) => {
  if (!form.productId) {
    if (!silent) ElMessage.warning('请输入产品批次ID')
    return
  }
  searching.value = true
  try {
    const res = await queryTrace(form.productId)
    productInfo.value = res.data.product
    traceRecords.value = res.data.records || []
    form.action = availableActionOptions.value[0]?.value || ''
    if (!silent) ElMessage.success('查询成功')
  } catch (e) {
    productInfo.value = null
    traceRecords.value = []
    form.action = ''
    if (!silent && !e?.silent) ElMessage.error(e?.message || '产品不存在')
  } finally {
    searching.value = false
  }
}

const resetForm = () => {
  form.action = availableActionOptions.value[0]?.value || ''
  form.remark = ''
  Object.keys(extra).forEach(k => { extra[k] = '' })
  extra.inspectResult = '合格'
}

const validateRequiredFields = () => {
  const fields = requiredFieldMap[form.action] || []
  for (const [key, label] of fields) {
    if (!String(extra[key] ?? '').trim()) {
      ElMessage.warning(`请输入${label}`)
      return false
    }
  }
  if (!String(form.remark ?? '').trim()) {
    ElMessage.warning('请输入备注')
    return false
  }
  return true
}

const submitForm = async () => {
  if (!canSubmitCurrentStep.value) {
    ElMessage.warning(nextStepText.value || '当前角色暂不能录入下一步')
    return
  }
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  if (!validateRequiredFields()) return
  submitting.value = true
  try {
    const payload = {
      productId: form.productId,
      action: form.action,
      data: JSON.stringify({ ...extra, remark: form.remark })
    }
    const res = await addTraceInfo(payload)
    resultData.success = true
    resultData.message = res.message
    resultData.txHash = res.data?.txHash || ''
    resultData.productId = form.productId
    showResult.value = true
    resetForm()
    // 重新查询产品信息
    await searchProduct({ silent: true })
    await loadChainProducts({ silent: true })
  } catch (e) {
    if (e?.silent) return
    resultData.success = false
    resultData.message = e?.message || '上链失败'
    showResult.value = true
  } finally {
    submitting.value = false
  }
}

const copyHash = () => {
  navigator.clipboard.writeText(resultData.txHash)
  ElMessage.success('已复制到剪贴板')
}

const goToTrace = () => {
  showResult.value = false
  router.push({ path: '/trace/query', query: { id: resultData.productId } })
}

onMounted(() => {
  loadChainProducts({ silent: true })
})
</script>

<style scoped>
.trace-form {
  max-width: none;
  margin: 0;
}

.trace-workspace {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 360px;
  gap: 20px;
  align-items: flex-start;
}

.trace-primary {
  min-width: 0;
}

.chain-items-panel {
  position: sticky;
  top: 96px;
  padding: 18px;
  background:
    linear-gradient(180deg, rgba(255, 255, 250, 0.96), rgba(244, 247, 239, 0.92));
  border: 1px solid var(--border-warm);
  border-radius: 8px;
  box-shadow: var(--shadow-sm);
}

.chain-items-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.chain-items-kicker {
  color: var(--chain-green-deep);
  font-size: 12px;
  font-weight: 700;
}

.chain-items-header h3 {
  color: var(--ink-dark);
  font-size: 20px;
  line-height: 1.25;
  margin: 4px 0 6px;
}

.chain-items-header p {
  color: var(--text-muted);
  font-size: 13px;
  line-height: 1.5;
  margin: 0;
}

.chain-items-tools {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 8px;
  margin-bottom: 12px;
}

.chain-items-tools .el-button {
  width: 42px;
  padding: 0;
}

.chain-items-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 180px;
  max-height: calc(100vh - 260px);
  overflow-y: auto;
  padding-right: 4px;
}

.chain-item {
  width: 100%;
  display: grid;
  grid-template-columns: 44px minmax(0, 1fr);
  gap: 12px;
  padding: 12px;
  text-align: left;
  background: rgba(255, 255, 250, 0.82);
  border: 1px solid var(--border-warm);
  border-radius: 8px;
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease, background 0.2s ease;
}

.chain-item:hover,
.chain-item.active {
  border-color: rgba(36, 153, 86, 0.45);
  background: #ffffff;
  box-shadow: 0 10px 26px rgba(30, 58, 36, 0.1);
  transform: translateY(-1px);
}

.chain-item.active {
  outline: 2px solid rgba(110, 219, 106, 0.32);
}

.chain-item-icon {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--surface-light);
  border: 1px solid var(--border-warm);
  border-radius: 8px;
  font-size: 22px;
}

.chain-item-body {
  min-width: 0;
}

.chain-item-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  margin-bottom: 8px;
}

.chain-item-title strong {
  color: var(--ink-dark);
  font-size: 14px;
  line-height: 1.35;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chain-item-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 10px;
  color: var(--text-muted);
  font-size: 12px;
  line-height: 1.4;
}

.chain-item-hash {
  margin-top: 8px;
  color: var(--chain-green-deep);
  font-family: 'Courier New', monospace;
  font-size: 12px;
  font-weight: 700;
  overflow-wrap: anywhere;
}

.product-info-card {
  margin: 20px 0;
  padding: 24px;
  background: var(--surface-light);
  border-radius: 8px;
  border: 1px solid var(--border-warm);
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.info-header {
  display: flex;
  align-items: center;
  gap: 16px;
}

.product-icon {
  width: 56px;
  height: 56px;
  border-radius: 8px;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  border: 1px solid var(--border-warm);
}

.product-details h4 {
  margin: 0 0 8px 0;
  font-size: 18px;
  font-weight: 600;
  color: var(--ink-dark);
}

.product-tags {
  display: flex;
  gap: 8px;
}

.next-step-hint {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  padding: 8px 12px;
  background: rgba(14, 165, 233, 0.08);
  color: var(--accent-terracotta);
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
}

.next-step-hint.blocked {
  background: var(--surface-white);
  color: var(--text-muted);
  border: 1px solid var(--border-warm);
}

.trace-history-card {
  margin: 18px 0 6px;
  padding: 18px;
  background: #fbfcf6;
  border: 1px solid var(--border-warm);
  border-radius: 8px;
  box-shadow: var(--shadow-sm);
}

.history-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 14px;
}

.history-heading strong {
  display: block;
  color: var(--ink-dark);
  font-size: 16px;
  margin-bottom: 4px;
}

.history-heading span {
  color: var(--text-muted);
  font-size: 13px;
}

.history-table {
  border: 1px solid var(--border-warm);
}

.data-summary {
  color: var(--ink-dark);
  line-height: 1.5;
}

.hash-text {
  font-family: 'Courier New', monospace;
  color: var(--chain-green-deep);
  font-weight: 600;
}

.success-icon-wrapper {
  animation: scaleIn 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes scaleIn {
  from { transform: scale(0); }
  to { transform: scale(1); }
}

.result-content {
  padding: 20px;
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
  .trace-workspace {
    grid-template-columns: 1fr;
  }

  .chain-items-panel {
    position: static;
    order: -1;
  }

  .chain-items-list {
    max-height: none;
  }

  .trace-history-card {
    padding: 14px;
    overflow-x: auto;
  }

  .history-heading {
    align-items: flex-start;
    flex-direction: column;
  }

  .history-table {
    min-width: 760px;
  }
}
</style>
