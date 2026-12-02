<template>
  <div>
    <h3>配件库存与领用审批</h3>
    <el-tabs v-model="tab">
      <el-tab-pane label="配件库存" name="stock">
        <el-alert v-if="lowCount > 0" type="warning" :closable="false" show-icon
          :title="`有 ${lowCount} 种配件低于预警阈值，请及时入库`" style="margin-bottom: 12px" />
        <el-table :data="parts" border stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="配件名称" />
          <el-table-column prop="spec" label="规格" />
          <el-table-column prop="unit" label="单位" width="70" />
          <el-table-column label="库存" width="120">
            <template #default="{ row }">
              <el-tag :type="row.stock < row.warnThreshold ? 'danger' : 'success'">
                {{ row.stock }}
              </el-tag>
              <span class="threshold"> / 阈值{{ row.warnThreshold }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="salePrice" label="销售价(元)" width="110" />
          <el-table-column label="操作" width="250">
            <template #default="{ row }">
              <el-button size="small" type="primary" @click="openStockIn(row)">入库</el-button>
              <el-button size="small" type="warning" @click="openAdjust(row)">调整</el-button>
              <el-button size="small" @click="openRecords(row)">流水</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="领用审批" name="requests">
        <el-radio-group v-model="reqStatus" style="margin-bottom: 12px" @change="loadRequests">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="PENDING">待审批</el-radio-button>
          <el-radio-button label="APPROVED">已批准</el-radio-button>
          <el-radio-button label="REJECTED">已驳回</el-radio-button>
        </el-radio-group>
        <el-table :data="requests" border stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="orderNo" label="工单号" width="200" />
          <el-table-column prop="workerName" label="申请师傅" width="110" />
          <el-table-column label="配件">
            <template #default="{ row }">{{ row.partName }} <span class="threshold">{{ row.partSpec }}</span></template>
          </el-table-column>
          <el-table-column label="数量" width="90">
            <template #default="{ row }">{{ row.qty }} {{ row.unit }}</template>
          </el-table-column>
          <el-table-column prop="amount" label="金额(元)" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="REQ_TAG[row.status]">{{ REQ_LABEL[row.status] }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="170">
            <template #default="{ row }">
              <template v-if="row.status === 'PENDING'">
                <el-button size="small" type="success" @click="onApprove(row)">批准</el-button>
                <el-button size="small" type="danger" @click="onReject(row)">驳回</el-button>
              </template>
              <span v-else class="threshold">{{ row.remark || '—' }}</span>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="stockInVisible" title="配件入库" width="420px">
      <el-form label-width="80px">
        <el-form-item label="配件">{{ current.name }}</el-form-item>
        <el-form-item label="当前库存">{{ current.stock }}</el-form-item>
        <el-form-item label="入库数量">
          <el-input-number v-model="stockInQty" :min="1" :max="9999" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="stockInRemark" placeholder="采购入库 / 退货回库等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="stockInVisible = false">取消</el-button>
        <el-button type="primary" @click="submitStockIn">确认入库</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="adjustVisible" title="盘点调整库存" width="420px">
      <el-form label-width="80px">
        <el-form-item label="配件">{{ current.name }}</el-form-item>
        <el-form-item label="当前库存">{{ current.stock }}</el-form-item>
        <el-form-item label="调整为">
          <el-input-number v-model="adjustValue" :min="0" :max="99999" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="adjustRemark" placeholder="盘点盈亏 / 期初建账等" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="adjustVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdjust">确认调整</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="recordsVisible" :title="`${current.name} 出入库流水`" width="640px">
      <el-table :data="records" border stripe max-height="420">
        <el-table-column prop="createTime" label="时间" width="180" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">{{ RECORD_LABEL[row.changeType] || row.changeType }}</template>
        </el-table-column>
        <el-table-column label="变动" width="90">
          <template #default="{ row }">
            <span :style="{ color: row.qty >= 0 ? '#67c23a' : '#f56c6c' }">
              {{ row.qty >= 0 ? '+' : '' }}{{ row.qty }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listParts, stockIn, adjustStock, stockRecords,
  listPartRequests, approvePartRequest, rejectPartRequest
} from '../../api/part'

const REQ_LABEL = { PENDING: '待审批', APPROVED: '已批准', REJECTED: '已驳回' }
const REQ_TAG = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'info' }
const RECORD_LABEL = { IN: '入库', OUT_REQUEST: '领用出库', RETURN: '退货回库', ADJUST: '盘点调整' }

const tab = ref('stock')
const parts = ref([])
const requests = ref([])
const reqStatus = ref('PENDING')

const current = ref({})
const stockInVisible = ref(false)
const stockInQty = ref(1)
const stockInRemark = ref('')
const adjustVisible = ref(false)
const adjustValue = ref(0)
const adjustRemark = ref('')
const recordsVisible = ref(false)
const records = ref([])

const lowCount = computed(() => parts.value.filter((p) => p.stock < p.warnThreshold).length)

async function loadParts() {
  parts.value = await listParts()
}
async function loadRequests() {
  requests.value = await listPartRequests(reqStatus.value)
}

function openStockIn(row) {
  current.value = row
  stockInQty.value = 1
  stockInRemark.value = ''
  stockInVisible.value = true
}
async function submitStockIn() {
  await stockIn(current.value.id, stockInQty.value, stockInRemark.value)
  ElMessage.success('入库成功')
  stockInVisible.value = false
  await loadParts()
}

async function openRecords(row) {
  current.value = row
  records.value = await stockRecords(row.id)
  recordsVisible.value = true
}

function openAdjust(row) {
  current.value = row
  adjustValue.value = row.stock
  adjustRemark.value = ''
  adjustVisible.value = true
}
async function submitAdjust() {
  await adjustStock(current.value.id, adjustValue.value, adjustRemark.value)
  ElMessage.success('库存已调整')
  adjustVisible.value = false
  await loadParts()
}

async function onApprove(row) {
  try {
    await ElMessageBox.confirm(
      `批准 ${row.workerName} 领用 ${row.qty} ${row.unit}「${row.partName}」？将立即扣减库存。`,
      '领用审批', { type: 'warning' }
    )
  } catch { return }
  const low = await approvePartRequest(row.id)
  ElMessage.success(low ? '已批准，该配件库存已低于预警阈值' : '已批准并扣减库存')
  await Promise.all([loadRequests(), loadParts()])
}

async function onReject(row) {
  let remark
  try {
    const r = await ElMessageBox.prompt('请输入驳回原因', '驳回领用', {
      inputPlaceholder: '如：库存紧张 / 非必要更换', inputValidator: (v) => !!v || '原因不能为空'
    })
    remark = r.value
  } catch { return }
  await rejectPartRequest(row.id, remark)
  ElMessage.success('已驳回')
  await loadRequests()
}

onMounted(() => {
  loadParts()
  loadRequests()
})
</script>

<style scoped>
.threshold { color: #909399; font-size: 12px; }
</style>
