<template>
  <div>
    <div class="toolbar">
      <span class="title">工单管理</span>
      <el-select v-model="statusFilter" placeholder="全部状态" clearable style="width: 160px">
        <el-option v-for="(label, key) in STATUS" :key="key" :label="label.text" :value="key" />
      </el-select>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table :data="filtered" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="orderNo" label="工单号" width="200" />
      <el-table-column prop="faultDesc" label="故障描述" min-width="180" show-overflow-tooltip />
      <el-table-column prop="addressDetail" label="地址" min-width="160" show-overflow-tooltip />
      <el-table-column label="状态" width="110">
        <template #default="{ row }">
          <el-tag :type="STATUS[row.status]?.type">{{ STATUS[row.status]?.text }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="师傅" width="100">
        <template #default="{ row }">{{ workerName(row.workerId) }}</template>
      </el-table-column>
      <el-table-column label="总额" width="90">
        <template #default="{ row }">{{ row.totalFee ?? '-' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" :formatter="fmtTime" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openDetail(row)">详情</el-button>
          <el-button v-if="row.status === 'PENDING_ASSIGN'" size="small" type="primary" @click="openDispatch(row)">派单</el-button>
          <el-button v-if="canCancel(row)" size="small" type="danger" plain @click="onCancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dispatchVisible" :title="`派单 - 工单 #${current?.id}`" width="640px">
      <el-table :data="recs" border>
        <el-table-column label="排名" type="index" width="60" />
        <el-table-column label="师傅" width="110">
          <template #default="{ row }">{{ workerName(row.workerId) }}</template>
        </el-table-column>
        <el-table-column label="综合得分" width="100">
          <template #default="{ row }">{{ row.score.toFixed(4) }}</template>
        </el-table-column>
        <el-table-column label="因子快照（归一化）">
          <template #default="{ row }">
            负荷 {{ row.factors.load.toFixed(2) }} · 距离 {{ row.factors.distance.toFixed(2) }} ·
            评分 {{ row.factors.rating.toFixed(2) }} · 响应 {{ row.factors.response.toFixed(2) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="onAssign(row.workerId)">采纳</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="weight-tip">
        权重：负荷 0.25 / 距离 0.30 / 评分 0.25 / 响应 0.20（application.yml 可调，AHP 一致性校验）
      </div>
    </el-dialog>

    <el-dialog v-model="detailVisible" :title="`工单详情 #${current?.id}`" width="620px">
      <el-descriptions v-if="current" :column="2" border size="small">
        <el-descriptions-item label="工单号" :span="2">{{ current.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ STATUS[current.status]?.text }}</el-descriptions-item>
        <el-descriptions-item label="派单方式">{{ current.dispatchMode || '-' }}</el-descriptions-item>
        <el-descriptions-item label="师傅">{{ workerName(current.workerId) }}</el-descriptions-item>
        <el-descriptions-item label="返工次数">{{ current.reworkCount ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="故障描述" :span="2">{{ current.faultDesc }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ current.addressDetail }}</el-descriptions-item>
        <el-descriptions-item label="上门费">{{ current.visitFee ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="人工费">{{ current.laborFee ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="配件费">{{ current.partsFee ?? '-' }}</el-descriptions-item>
        <el-descriptions-item label="总额">{{ current.totalFee ?? '-' }}</el-descriptions-item>
      </el-descriptions>
      <el-divider>流转留痕</el-divider>
      <el-timeline>
        <el-timeline-item v-for="log in logs" :key="log.id" :timestamp="fmtTime(null, null, log.createTime)" placement="top">
          {{ log.fromStatus || '新建' }} → {{ log.toStatus }}（{{ log.operatorType }}：{{ log.action }}）
          <span v-if="log.remark" class="remark">{{ log.remark }}</span>
        </el-timeline-item>
      </el-timeline>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOrders, orderLogs, recommendOrders, assignOrder, listWorkers, cancelOrder } from '../../api/order'

const STATUS = {
  PENDING_ASSIGN: { text: '待指派', type: 'warning' },
  ASSIGNED: { text: '已指派', type: '' },
  ACCEPTED: { text: '已接单', type: '' },
  SERVING: { text: '服务中', type: 'primary' },
  PENDING_CONFIRM: { text: '待验收', type: 'warning' },
  PENDING_SETTLE: { text: '待结算', type: 'danger' },
  COMPLETED: { text: '已完成', type: 'success' },
  EVALUATED: { text: '已评价', type: 'success' },
  CANCELLED: { text: '已取消', type: 'info' }
}

const orders = ref([])
const workers = ref([])
const statusFilter = ref('')
const current = ref(null)
const recs = ref([])
const logs = ref([])
const dispatchVisible = ref(false)
const detailVisible = ref(false)

const filtered = computed(() =>
  statusFilter.value ? orders.value.filter((o) => o.status === statusFilter.value) : orders.value)

function workerName(id) {
  if (!id) return '-'
  return workers.value.find((w) => w.userId === id)?.name || `#${id}`
}

function fmtTime(_row, _col, val) {
  return val ? String(val).replace('T', ' ').slice(0, 19) : '-'
}

function canCancel(row) {
  return ['PENDING_ASSIGN', 'ASSIGNED', 'ACCEPTED', 'SERVING'].includes(row.status)
}

async function load() {
  orders.value = await listOrders()
}

async function openDispatch(row) {
  current.value = row
  recs.value = await recommendOrders(row.id)
  dispatchVisible.value = true
}

async function onAssign(workerId) {
  await assignOrder(current.value.id, workerId)
  ElMessage.success(`已指派给 ${workerName(workerId)}`)
  dispatchVisible.value = false
  await load()
}

async function openDetail(row) {
  current.value = row
  logs.value = await orderLogs(row.id)
  detailVisible.value = true
}

async function onCancel(row) {
  const { value } = await ElMessageBox.prompt('请输入取消原因', `取消工单 #${row.id}`, {
    inputPlaceholder: '例如：客户电话撤销'
  })
  await cancelOrder(row.id, value)
  ElMessage.success('已取消')
  await load()
}

onMounted(async () => {
  workers.value = await listWorkers()
  await load()
})
</script>

<style scoped>
.toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.title { font-size: 18px; font-weight: bold; margin-right: auto; }
.weight-tip { margin-top: 12px; color: #909399; font-size: 12px; }
.remark { color: #909399; margin-left: 8px; }
</style>
