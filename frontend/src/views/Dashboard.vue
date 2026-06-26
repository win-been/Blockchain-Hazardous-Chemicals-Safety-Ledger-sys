<template>
  <div class="page-container dashboard-page">
    <section class="overview-panel">
      <div class="overview-copy">
        <div class="section-line">
          <span>{{ roleMeta.kicker }}</span>
          <strong>{{ chainStatusText }}</strong>
        </div>

        <h1>{{ roleMeta.headline }}</h1>
        <p>{{ roleMeta.description }}</p>

        <div class="command-actions">
          <el-button v-if="userStore.role === 'farmer'" type="primary" class="chain-action-btn" round @click="$router.push('/product/create')">
            <el-icon><Plus /></el-icon>
            创建产品批次
          </el-button>
          <el-button v-if="userStore.role !== 'consumer'" class="chain-action-btn" round @click="$router.push('/trace/add')">
            <el-icon><Upload /></el-icon>
            录入下一环节
          </el-button>
          <el-button class="chain-action-btn" round @click="$router.push('/trace/query')">
            <el-icon><Search /></el-icon>
            查询批次
          </el-button>
        </div>

        <div class="demo-path">
          <div v-for="(item, index) in roleMeta.steps" :key="item.title">
            <span>{{ String(index + 1).padStart(2, '0') }}</span>
            <strong>{{ item.title }}</strong>
            <small>{{ item.desc }}</small>
          </div>
        </div>
      </div>

      <aside class="chain-summary">
        <div class="summary-head">
          <span>链上状态</span>
          <strong>{{ stats.loading ? '读取中' : '实时' }}</strong>
        </div>
        <div class="stats-grid">
          <div v-for="stat in statsData" :key="stat.label" class="stat-cell">
            <el-icon>
              <component :is="stat.icon" />
            </el-icon>
            <strong>{{ stat.value }}</strong>
            <span>{{ stat.label }}</span>
          </div>
        </div>
        <div class="summary-note">
          <span class="pulse-dot" :class="{ muted: !stats.chainConnected && !stats.loading }"></span>
          写链失败不会落库为成功记录
        </div>
      </aside>
    </section>

    <section class="workspace-grid">
      <article class="workspace-card workflow-card">
        <div class="card-title">
          <div>
            <span>业务流转</span>
            <h2>从创建批次到销售上架</h2>
          </div>
          <small>后端按状态顺序校验</small>
        </div>

        <div class="flow-track">
          <div v-for="(step, index) in flowSteps" :key="step.title" class="flow-step" :class="step.state">
            <span class="step-number">{{ String(index + 1).padStart(2, '0') }}</span>
            <span class="step-dot"></span>
            <div>
              <strong>{{ step.title }}</strong>
              <p>{{ step.desc }}</p>
            </div>
            <small>{{ step.owner }}</small>
          </div>
        </div>
      </article>

      <aside class="side-stack">
        <article class="workspace-card account-card">
          <div class="card-title compact">
            <div>
              <span>当前账户</span>
              <h2>操作权限</h2>
            </div>
          </div>
          <div class="operator-card">
            <div class="avatar-mark">{{ userInitial }}</div>
            <div>
              <strong>{{ userStore.realName || userStore.username }}</strong>
              <p>{{ userStore.company || '独立用户' }}</p>
            </div>
          </div>
          <div class="key-value">
            <div>
              <span>角色</span>
              <strong>{{ userStore.roleLabel }}</strong>
            </div>
            <div>
              <span>当前任务</span>
              <strong>{{ roleActionText }}</strong>
            </div>
            <div>
              <span>待处理批次</span>
              <strong>{{ pendingCountText }}</strong>
            </div>
          </div>
        </article>

        <article class="workspace-card acceptance-card">
          <div class="card-title compact">
            <div>
              <span>角色工作内容</span>
              <h2>{{ roleMeta.panelTitle }}</h2>
            </div>
          </div>
          <div class="acceptance-list">
            <div v-for="item in roleMeta.checklist" :key="item.title">
              <strong>{{ item.title }}</strong>
              <span>{{ item.desc }}</span>
            </div>
          </div>
        </article>
      </aside>

      <article class="workspace-card audit-card">
        <div class="card-title">
          <div>
            <span>数据核对</span>
            <h2>业务数据与链上凭证关联</h2>
          </div>
          <small>批次、状态、交易哈希</small>
        </div>
        <div class="audit-grid">
          <div v-for="item in auditItems" :key="item.title">
            <span class="audit-mark"><el-icon><Connection /></el-icon></span>
            <strong>{{ item.title }}</strong>
            <p>{{ item.desc }}</p>
            <small>{{ item.state }}</small>
          </div>
        </div>
      </article>

      <article class="workspace-card chain-card">
        <div class="card-title">
          <div>
            <span>链路配置</span>
            <h2>WeBASE 调用信息</h2>
          </div>
          <small>演示时可说明</small>
        </div>
        <div class="chain-list">
          <div v-for="item in chainItems" :key="item.label">
            <span>{{ item.label }}</span>
            <strong>{{ item.value }}</strong>
          </div>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { getProductList, getStats } from '../api'
import { Grape, Link, User, Finished, Plus, Upload, Search, Connection } from '@element-plus/icons-vue'

const userStore = useUserStore()
const products = ref([])

const stats = reactive({
  productCount: null,
  traceCount: null,
  chainProductCount: null,
  blockCount: null,
  chainConnected: false,
  loading: true
})

const statsData = computed(() => [
  { icon: Grape, value: stats.loading ? '...' : (stats.productCount ?? 0), label: '数据库批次' },
  { icon: Link, value: stats.loading ? '...' : (stats.traceCount ?? 0), label: '数据库记录' },
  { icon: User, value: stats.loading ? '...' : (stats.chainProductCount ?? '-'), label: '链上批次' },
  { icon: Finished, value: stats.loading ? '...' : (stats.blockCount ?? '-'), label: stats.loading ? '读取中' : (stats.chainConnected ? '区块高度' : '链未连接') }
])

const chainStatusText = computed(() => {
  if (stats.loading) return '正在读取 WeBASE'
  return stats.chainConnected ? '链路已连接' : '链路未连接'
})

const roleMetaMap = {
  farmer: {
    kicker: '农户工作台',
    headline: '建立产品批次，完成种植与采摘记录',
    description: '农户负责溯源链路的起点：创建批次、登记产地、补充种植和采摘信息。只有批次创建成功并拿到交易哈希后，后续企业才能继续接力。',
    panelTitle: '农户要完成什么',
    waitStatuses: [0, 1],
    steps: [
      { title: '创建批次', desc: '产品名称、类别、产地上链' },
      { title: '种植记录', desc: '品种、肥料、农药信息' },
      { title: '采摘记录', desc: '采摘日期、数量、人员' },
      { title: '交给加工', desc: '状态推进到已采摘' }
    ],
    checklist: [
      { title: '创建产品批次', desc: '只有农户账号可以创建新的产品批次并写入链上' },
      { title: '录入种植信息', desc: '产品状态为“已创建”时，农户录入种植阶段数据' },
      { title: '录入采摘信息', desc: '产品状态为“种植中”时，农户继续补充采摘信息' },
      { title: '交接给加工企业', desc: '采摘完成后，加工企业才能录入加工信息' }
    ]
  },
  processor: {
    kicker: '加工企业工作台',
    headline: '接收已采摘批次，登记加工处理过程',
    description: '加工企业不创建产品，也不做销售；它只处理已经完成采摘的批次，记录加工方式、加工地点和处理时间，并把状态推进到已加工。',
    panelTitle: '加工企业要完成什么',
    waitStatuses: [2],
    steps: [
      { title: '接收批次', desc: '只处理已采摘产品' },
      { title: '加工处理', desc: '清洗、分拣、包装等' },
      { title: '加工地点', desc: '记录加工厂和时间' },
      { title: '交给质检', desc: '等待监管方检测' }
    ],
    checklist: [
      { title: '查看待加工批次', desc: '重点关注状态为“已采摘”的产品' },
      { title: '录入加工方式', desc: '说明清洗、分拣、包装或深加工过程' },
      { title: '保存加工凭证', desc: '提交后写入链上交易哈希' },
      { title: '不能跨环节操作', desc: '未采摘或已加工的批次不能重复加工上链' }
    ]
  },
  regulator: {
    kicker: '监管方工作台',
    headline: '对已加工产品进行质检放行',
    description: '监管方负责质量检测节点，录入检测项目、检测机构和合格结果。质检信息是物流运输和销售上架前的重要放行依据。',
    panelTitle: '监管方要完成什么',
    waitStatuses: [3],
    steps: [
      { title: '抽检批次', desc: '只检测已加工产品' },
      { title: '录入项目', desc: '农残、重金属等项目' },
      { title: '检测结论', desc: '合格或不合格' },
      { title: '放行物流', desc: '合格后进入运输阶段' }
    ],
    checklist: [
      { title: '查看待质检批次', desc: '重点关注状态为“已加工”的产品' },
      { title: '登记检测机构', desc: '记录检测单位、检测日期和项目' },
      { title: '写入检测结果', desc: '质检结果上链后不可随意修改' },
      { title: '形成监管凭证', desc: '消费者查询时能看到质检环节' }
    ]
  },
  logistics: {
    kicker: '物流企业工作台',
    headline: '承运已质检批次，记录运输过程',
    description: '物流企业负责运输节点，主要补充发货日期、运输方式、温控信息和目的地。它不能替代销售商完成门店上架。',
    panelTitle: '物流企业要完成什么',
    waitStatuses: [4],
    steps: [
      { title: '接收合格批次', desc: '只运输已质检产品' },
      { title: '运输方式', desc: '冷链、常温或航空' },
      { title: '温控记录', desc: '运输温度和目的地' },
      { title: '交给销售', desc: '到店后销售商上架' }
    ],
    checklist: [
      { title: '查看待运输批次', desc: '重点关注状态为“已质检”的产品' },
      { title: '记录运输信息', desc: '运输方式、温度、目的地必须清楚' },
      { title: '提交物流上链', desc: '物流信息写链后形成运输凭证' },
      { title: '不处理销售价格', desc: '价格和门店信息由销售商录入' }
    ]
  },
  seller: {
    kicker: '销售商工作台',
    headline: '把已运输商品上架销售并生成终端凭证',
    description: '销售商负责最后一环：确认到店批次、登记门店、上架日期和销售价格。销售上链后，消费者扫码能看到完整溯源链。',
    panelTitle: '销售商要完成什么',
    waitStatuses: [5],
    steps: [
      { title: '接收到店商品', desc: '只处理运输中批次' },
      { title: '门店上架', desc: '登记销售门店' },
      { title: '销售价格', desc: '录入价格和上架日期' },
      { title: '消费者查询', desc: '生成终端可查凭证' }
    ],
    checklist: [
      { title: '查看待上架批次', desc: '重点关注状态为“运输中”的产品' },
      { title: '录入销售门店', desc: '说明商品实际销售地点' },
      { title: '录入上架价格', desc: '补充价格、上架日期等终端信息' },
      { title: '完成溯源闭环', desc: '销售上链后产品状态变为“已销售”' }
    ]
  },
  consumer: {
    kicker: '消费者查询台',
    headline: '输入批次或扫码查看完整溯源记录',
    description: '消费者不参与写链，只负责查询。系统会按产品批次聚合创建、种植、加工、质检、物流和销售记录，便于核验商品来源。',
    panelTitle: '消费者能做什么',
    waitStatuses: [],
    steps: [
      { title: '输入批次', desc: '通过批次 ID 查询' },
      { title: '查看流程', desc: '按时间展示记录' },
      { title: '核验凭证', desc: '复制交易哈希' },
      { title: '导出报告', desc: '打印或另存 PDF' }
    ],
    checklist: [
      { title: '查询溯源记录', desc: '输入产品批次 ID 查看完整链路' },
      { title: '查看销售终端', desc: '确认销售门店、价格和上架日期' },
      { title: '核验交易哈希', desc: '对关键记录做外部校验' },
      { title: '不具备写链权限', desc: '消费者账号不会看到上链录入入口' }
    ]
  }
}

const roleMeta = computed(() => roleMetaMap[userStore.role] || roleMetaMap.consumer)

const pendingProducts = computed(() => {
  const statuses = roleMeta.value.waitStatuses
  if (!statuses.length) return []
  return products.value.filter(item => statuses.includes(Number(item.status)))
})

const pendingCountText = computed(() => {
  if (userStore.role === 'consumer') return '只查询'
  return `${pendingProducts.value.length} 个`
})

const flowSteps = [
  { title: '创建批次', owner: '农户', state: 'done', desc: '登记产品名称、类别、产地和批次号' },
  { title: '种植 / 采摘', owner: '农户', state: 'active', desc: '补充种植日期、采摘数量和人员信息' },
  { title: '加工处理', owner: '加工企业', state: 'idle', desc: '记录加工方式、地点和处理时间' },
  { title: '质量检测', owner: '监管方', state: 'idle', desc: '登记检测项目、机构和检测结果' },
  { title: '物流运输', owner: '物流企业', state: 'idle', desc: '记录运输方式、温度和目的地' },
  { title: '销售上架', owner: '销售商', state: 'idle', desc: '登记门店、价格和上架日期' }
]

const auditItems = [
  { title: '批次ID关联', desc: '产品表和溯源记录表共用产品批次ID，查询时按同一批次聚合。', state: '已接入' },
  { title: '状态顺序校验', desc: '只允许从当前状态推进到下一步，避免跨环节补录或乱序上链。', state: '已限制' },
  { title: '交易哈希留存', desc: '每次写入保存链上交易凭证，查询页可复制哈希做外部核验。', state: '需核验' }
]

const chainItems = [
  { label: '中间件', value: 'WeBASE-Front' },
  { label: '群组', value: 'group0' },
  { label: '合约', value: 'FarmTrace' },
  { label: '写链策略', value: '失败不落库' }
]

const roleActionText = computed(() => {
  const map = {
    farmer: '创建批次、种植/采摘',
    processor: '录入加工信息',
    logistics: '录入物流信息',
    seller: '录入销售信息',
    consumer: '查询溯源信息',
    regulator: '录入质检信息'
  }
  return map[userStore.role] || '查看数据'
})

const userInitial = computed(() => {
  const name = userStore.realName || userStore.username || '用'
  return name.slice(0, 1)
})

const loadStats = async () => {
  stats.loading = true
  try {
    const res = await getStats()
    stats.productCount = res.data.productCount || 0
    stats.traceCount = res.data.traceCount || 0
    stats.chainProductCount = res.data.chainProductCount ?? null
    stats.blockCount = res.data.blockCount ?? null
    stats.chainConnected = !!res.data.chainConnected
  } catch (e) {
    console.warn('获取统计数据失败', e)
    stats.chainConnected = false
  } finally {
    stats.loading = false
  }
}

const loadProducts = async () => {
  try {
    const res = await getProductList()
    products.value = res.data?.list || []
  } catch (e) {
    products.value = []
  }
}

onMounted(() => {
  loadStats()
  loadProducts()
})
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-width: 1360px;
}

.overview-panel {
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(390px, 0.75fr);
  gap: 16px;
}

.overview-copy,
.chain-summary,
.workspace-card {
  border: 1px solid rgba(207, 221, 199, 0.86);
  border-radius: 14px;
  background: rgba(255, 255, 250, 0.74);
  box-shadow: 0 18px 48px rgba(31, 61, 39, 0.08);
}

.overview-copy {
  min-height: 388px;
  padding: 36px;
  background:
    linear-gradient(90deg, rgba(45, 72, 48, 0.05) 1px, transparent 1px),
    linear-gradient(rgba(45, 72, 48, 0.05) 1px, transparent 1px),
    linear-gradient(135deg, rgba(252, 255, 244, 0.9), rgba(230, 241, 220, 0.88));
  background-size: 36px 36px, 36px 36px, auto;
}

.section-line,
.summary-head,
.card-title,
.summary-note {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}

.section-line span,
.summary-head span,
.card-title span {
  color: #697568;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.04em;
}

.section-line strong,
.summary-head strong {
  padding: 7px 11px;
  border-radius: 999px;
  background: #edf8df;
  color: #24643a;
  font-size: 12px;
}

.overview-copy h1 {
  max-width: 640px;
  margin: 52px 0 16px;
  color: #132018;
  font-size: 46px;
  font-weight: 820;
  line-height: 1.02;
  letter-spacing: 0;
}

.overview-copy p {
  max-width: 690px;
  margin: 0;
  color: #59665a;
  font-size: 15px;
  line-height: 1.75;
}

.command-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 14px 18px;
  margin-top: 26px;
}

.demo-path {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 0;
  margin-top: 36px;
  border: 1px solid rgba(203, 219, 193, 0.88);
  border-radius: 12px;
  overflow: hidden;
  background: rgba(255, 255, 250, 0.42);
}

.demo-path div {
  min-height: 102px;
  padding: 18px;
  border-right: 1px solid rgba(203, 219, 193, 0.72);
}

.demo-path div:last-child {
  border-right: none;
}

.demo-path span,
.flow-step .step-number {
  color: #8a9786;
  font-size: 12px;
  font-weight: 900;
}

.demo-path strong,
.flow-step strong,
.audit-grid strong,
.acceptance-list strong,
.operator-card strong,
.chain-list strong {
  display: block;
  color: #132018;
  font-size: 15px;
  font-weight: 800;
}

.demo-path strong {
  margin-top: 12px;
}

.demo-path small,
.flow-step p,
.audit-grid p,
.acceptance-list span,
.operator-card p,
.chain-list span {
  display: block;
  margin-top: 6px;
  color: #697568;
  font-size: 13px;
  line-height: 1.5;
}

.chain-summary {
  padding: 26px;
  background:
    linear-gradient(180deg, rgba(255, 255, 250, 0.86), rgba(239, 246, 231, 0.78));
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  margin-top: 22px;
  border: 1px solid rgba(203, 219, 193, 0.88);
  border-radius: 12px;
  overflow: hidden;
}

.stat-cell {
  min-height: 122px;
  padding: 20px;
  display: grid;
  grid-template-columns: 28px 1fr;
  align-items: center;
  column-gap: 14px;
  border-right: 1px solid rgba(203, 219, 193, 0.7);
  border-bottom: 1px solid rgba(203, 219, 193, 0.7);
  background: rgba(255, 255, 250, 0.45);
}

.stat-cell:nth-child(2n) {
  border-right: none;
}

.stat-cell:nth-last-child(-n + 2) {
  border-bottom: none;
}

.stat-cell .el-icon {
  color: #183522;
  font-size: 22px;
}

.stat-cell strong {
  color: #132018;
  font-size: 34px;
  line-height: 1;
}

.stat-cell span {
  grid-column: 2;
  color: #697568;
  font-size: 13px;
}

.summary-note {
  justify-content: flex-start;
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid rgba(203, 219, 193, 0.78);
  color: #59665a;
  font-size: 13px;
}

.pulse-dot {
  width: 9px;
  height: 9px;
  border-radius: 50%;
  background: #249956;
  box-shadow: 0 0 0 0 rgba(36, 153, 86, 0.32);
  animation: pulse 1.6s ease-out infinite;
}

.pulse-dot.muted {
  background: #9ca79a;
  animation: none;
  box-shadow: none;
}

.workspace-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.12fr) minmax(320px, 0.88fr);
  gap: 16px;
}

.workspace-card {
  padding: 26px;
}

.workflow-card,
.audit-card {
  grid-column: 1;
}

.side-stack,
.chain-card {
  grid-column: 2;
}

.side-stack {
  display: grid;
  gap: 16px;
}

.card-title {
  align-items: flex-start;
  margin-bottom: 20px;
}

.card-title.compact {
  margin-bottom: 18px;
}

.card-title h2 {
  margin: 4px 0 0;
  color: #132018;
  font-size: 22px;
  font-weight: 800;
  line-height: 1.2;
}

.card-title small {
  color: #697568;
  font-size: 12px;
  font-weight: 700;
}

.flow-track {
  position: relative;
  display: grid;
  gap: 0;
}

.flow-track::before {
  content: '';
  position: absolute;
  left: 58px;
  top: 22px;
  bottom: 22px;
  width: 1px;
  background: #d5dfcf;
}

.flow-step {
  position: relative;
  display: grid;
  grid-template-columns: 36px 24px minmax(0, 1fr) 90px;
  gap: 14px;
  align-items: center;
  min-height: 78px;
  padding: 12px 0;
  border-bottom: 1px solid rgba(213, 223, 207, 0.7);
}

.flow-step:last-child {
  border-bottom: none;
}

.step-dot {
  position: relative;
  z-index: 1;
  width: 13px;
  height: 13px;
  border-radius: 50%;
  border: 2px solid #c1cdbc;
  background: #fbfff7;
}

.flow-step.done .step-dot {
  border-color: #249956;
  background: #249956;
}

.flow-step.active .step-dot {
  border-color: #6edb6a;
  background: #6edb6a;
  box-shadow: 0 0 0 8px rgba(110, 219, 106, 0.16);
}

.flow-step small {
  color: #59665a;
  font-size: 12px;
  font-weight: 800;
  text-align: right;
}

.operator-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(213, 223, 207, 0.78);
}

.avatar-mark {
  width: 58px;
  height: 58px;
  border-radius: 14px;
  background: linear-gradient(135deg, #183522, #2e6341);
  color: #f8fff0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 900;
}

.key-value {
  display: grid;
  gap: 0;
  margin-top: 12px;
}

.key-value div,
.chain-list div {
  display: flex;
  justify-content: space-between;
  gap: 18px;
  padding: 14px 0;
  border-bottom: 1px solid rgba(213, 223, 207, 0.72);
}

.key-value div:last-child,
.chain-list div:last-child {
  border-bottom: none;
}

.key-value span {
  color: #697568;
  font-size: 13px;
}

.key-value strong {
  color: #132018;
  font-size: 14px;
  text-align: right;
}

.acceptance-list,
.audit-grid {
  display: grid;
  gap: 12px;
}

.acceptance-list div {
  padding: 14px;
  border: 1px solid rgba(213, 223, 207, 0.74);
  border-radius: 12px;
  background: rgba(246, 250, 239, 0.72);
}

.audit-grid {
  grid-template-columns: repeat(3, 1fr);
}

.audit-grid div {
  min-height: 168px;
  padding: 18px;
  border: 1px solid rgba(213, 223, 207, 0.74);
  border-radius: 12px;
  background: rgba(246, 250, 239, 0.68);
}

.audit-mark {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e8f8dc;
  color: #249956;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 14px;
}

.audit-grid small {
  display: inline-block;
  margin-top: 14px;
  color: #24643a;
  font-size: 12px;
  font-weight: 800;
}

.chain-list {
  border: 1px solid rgba(203, 219, 193, 0.78);
  border-radius: 12px;
  padding: 4px 18px;
  background: rgba(246, 250, 239, 0.62);
}

.chain-list strong {
  margin-top: 0;
  text-align: right;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(36, 153, 86, 0.32);
  }
  100% {
    box-shadow: 0 0 0 12px rgba(36, 153, 86, 0);
  }
}

@media (max-width: 1120px) {
  .overview-panel,
  .workspace-grid {
    grid-template-columns: 1fr;
  }

  .workflow-card,
  .audit-card,
  .side-stack,
  .chain-card {
    grid-column: auto;
  }
}

@media (max-width: 720px) {
  .overview-copy,
  .chain-summary,
  .workspace-card {
    padding: 22px;
    border-radius: 12px;
  }

  .overview-copy h1 {
    margin-top: 34px;
    font-size: 34px;
  }

  .demo-path,
  .stats-grid,
  .audit-grid {
    grid-template-columns: 1fr;
  }

  .demo-path div,
  .stat-cell {
    border-right: none;
    border-bottom: 1px solid rgba(203, 219, 193, 0.7);
  }

  .demo-path div:last-child,
  .stat-cell:last-child {
    border-bottom: none;
  }

  .stat-cell:nth-last-child(-n + 2) {
    border-bottom: 1px solid rgba(203, 219, 193, 0.7);
  }

  .flow-track::before {
    left: 52px;
  }

  .flow-step {
    grid-template-columns: 32px 20px minmax(0, 1fr);
  }

  .flow-step small {
    grid-column: 3;
    text-align: left;
  }

  .section-line,
  .card-title {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
