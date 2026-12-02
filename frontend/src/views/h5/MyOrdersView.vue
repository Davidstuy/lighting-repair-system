<template>
  <div class="page">
    <van-nav-bar title="我的工单" left-arrow @click-left="$router.back()" />
    <van-empty v-if="!loading && !orders.length" description="暂无工单" />
    <van-card v-for="o in orders" :key="o.id" :title="o.faultDesc" :desc="o.orderNo">
      <template #tags>
        <van-tag :type="statusType(o.status)">{{ statusText(o.status) }}</van-tag>
        <van-tag plain style="margin-left: 6px">{{ o.addressDetail }}</van-tag>
      </template>
      <template #bottom>
        <span v-if="o.totalFee" class="fee">¥{{ o.totalFee }}</span>
      </template>
      <template #footer>
        <div class="card-actions">
          <van-button
            v-if="o.status === 'PENDING_CONFIRM'"
            size="small"
            type="primary"
            @click="onConfirm(o)"
          >验收确认</van-button>
          <van-button
            v-if="o.status === 'PENDING_CONFIRM'"
            size="small"
            plain
            @click="onRework(o)"
          >要求返工</van-button>
          <van-button
            v-if="['PENDING_ASSIGN', 'ASSIGNED', 'ACCEPTED'].includes(o.status)"
            size="small"
            type="danger"
            plain
            @click="onCancel(o)"
          >取消</van-button>
          <van-button
            v-if="o.status === 'PENDING_SETTLE'"
            size="small"
            type="success"
            @click="openPay(o)"
          >去支付</van-button>
          <van-button
            v-if="o.status === 'COMPLETED'"
            size="small"
            type="warning"
            @click="openEval(o)"
          >评价</van-button>
          <van-button size="small" plain @click="showLogs(o)">进度</van-button>
        </div>
      </template>
    </van-card>

    <van-dialog
      v-model:show="evalShow"
      title="服务评价"
      show-cancel-button
      :before-close="onEvalClose"
    >
      <div class="eval-body">
        <van-rate v-model="evalForm.score" :size="26" allow-half />
        <van-field
          v-model="evalForm.content"
          type="textarea"
          rows="3"
          maxlength="200"
          show-count
          placeholder="说说本次服务体验（选填）"
          class="eval-text"
        />
      </div>
    </van-dialog>

    <van-popup :show="payShow" position="bottom" round style="height: 52%" @update:show="payShow = $event">
      <div class="pay-body" v-if="payOrder">
        <div class="pay-title">收银台（演示）</div>
        <div class="pay-amount">¥{{ payOrder.totalFee }}</div>
        <van-cell-group inset>
          <van-cell title="上门费" :value="`¥${payOrder.visitFee ?? 0}`" />
          <van-cell title="人工费" :value="`¥${payOrder.laborFee ?? 0}`" />
          <van-cell title="配件费" :value="`¥${payOrder.partsFee ?? 0}`" />
        </van-cell-group>
        <van-notice-bar left-icon="info-o" wrapable text="本系统采用线下收款，此入口为演示用模拟支付，不接入任何真实支付渠道。实际收款由管理员线下登记。" />
        <div class="pay-btn">
          <van-button type="success" block @click="onMockPay">模拟支付</van-button>
        </div>
      </div>
    </van-popup>

    <van-popup :show="logShow" position="bottom" round style="height: 60%" @update:show="logShow = $event">
      <div class="log-title">工单进度</div>
      <van-steps direction="vertical" :active="logs.length - 1" active-color="#1989fa">
        <van-step v-for="l in logs" :key="l.id">
          <div>{{ l.action }}</div>
          <div class="log-time">{{ fmt(l.createTime) }} · {{ l.operatorType }}</div>
        </van-step>
      </van-steps>
    </van-popup>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showConfirmDialog, showSuccessToast, showDialog } from 'vant'
import { myOrders, confirmOrder, reworkOrder, cancelOrder, orderLogs, submitEvaluation } from '../../api/flow'

const orders = ref([])
const logs = ref([])
const loading = ref(true)
const logShow = ref(false)
const evalShow = ref(false)
const evalOrder = ref(null)
const evalForm = reactive({ score: 5, content: '' })
const payShow = ref(false)
const payOrder = ref(null)

const STATUS = {
  PENDING_ASSIGN: ['待派发', 'warning'],
  ASSIGNED: ['已派单', 'primary'],
  ACCEPTED: ['已接单', 'primary'],
  SERVING: ['服务中', 'primary'],
  PENDING_CONFIRM: ['待验收', 'warning'],
  PENDING_SETTLE: ['待结算', 'danger'],
  COMPLETED: ['已完成', 'success'],
  EVALUATED: ['已评价', 'success'],
  CANCELLED: ['已取消', 'default']
}
const statusText = (s) => STATUS[s]?.[0] || s
const statusType = (s) => STATUS[s]?.[1] || 'default'
const fmt = (t) => (t ? t.replace('T', ' ').slice(0, 16) : '')

async function load() {
  loading.value = true
  try {
    orders.value = await myOrders()
  } finally {
    loading.value = false
  }
}

async function onConfirm(o) {
  await showConfirmDialog({ title: '验收确认', message: `确认服务完成并进入结算？` })
  await confirmOrder(o.id)
  showSuccessToast('已确认，等待结算')
  await load()
}

async function onRework(o) {
  await showConfirmDialog({ title: '要求返工', message: '提交后师傅将重新上门服务，请在进度中查看原因记录。' })
  await reworkOrder(o.id, '客户不满意，要求返工')
  showSuccessToast('已提交返工')
  await load()
}

async function onCancel(o) {
  await showConfirmDialog({ title: '取消工单', message: '确定取消该工单？' })
  await cancelOrder(o.id, '客户主动取消')
  showSuccessToast('已取消')
  await load()
}

async function showLogs(o) {
  logs.value = await orderLogs(o.id)
  if (!logs.value.length) showDialog({ message: '暂无流转记录' })
  logShow.value = true
}

function openEval(o) {
  evalOrder.value = o
  evalForm.score = 5
  evalForm.content = ''
  evalShow.value = true
}

function openPay(o) {
  payOrder.value = o
  payShow.value = true
}

function onMockPay() {
  payShow.value = false
  showSuccessToast('模拟支付成功（演示）')
}

async function onEvalClose(action) {
  if (action !== 'confirm') return true
  await submitEvaluation({
    orderId: evalOrder.value.id,
    score: evalForm.score,
    content: evalForm.content
  })
  showSuccessToast('评价成功，感谢反馈')
  await load()
  return true
}

onMounted(load)
</script>

<style scoped>
.log-title { padding: 16px; font-weight: 600; }
.log-time { color: #969799; font-size: 12px; }
.card-actions { display: flex; gap: 8px; justify-content: flex-end; }
.fee { color: #ee0a24; font-weight: 600; }
.eval-body { padding: 16px; text-align: center; }
.eval-text { margin-top: 12px; text-align: left; }
.pay-body { padding: 16px; }
.pay-title { text-align: center; font-weight: 600; font-size: 16px; }
.pay-amount { text-align: center; color: #ee0a24; font-size: 32px; font-weight: bold; margin: 12px 0; }
.pay-btn { margin: 16px; }
</style>
