<template>
  <div class="page">
    <van-nav-bar title="我的工单" left-arrow @click-left="$router.back()" />
    <van-empty v-if="!loading && !orders.length" description="暂无派给你的工单" />
    <van-card v-for="o in orders" :key="o.id" :title="o.faultDesc" :desc="`${o.orderNo} · ${o.addressDetail}`">
      <template #tags>
        <van-tag :type="statusType(o.status)">{{ statusText(o.status) }}</van-tag>
        <van-tag v-if="o.dispatchMode" plain style="margin-left: 6px">{{ o.dispatchMode === 'grab' ? '抢单' : '指派' }}</van-tag>
      </template>
      <template #bottom>
        <span v-if="o.totalFee" class="fee">¥{{ o.totalFee }}</span>
      </template>
      <template #footer>
        <div class="card-actions">
          <van-button v-if="o.status === 'ASSIGNED'" size="small" type="primary" @click="onAccept(o)">接单</van-button>
          <van-button v-if="o.status === 'ASSIGNED'" size="small" plain @click="onReject(o)">退单</van-button>
          <van-button v-if="o.status === 'ACCEPTED'" size="small" type="primary" @click="onCheckin(o)">已上门签到</van-button>
          <van-button v-if="o.status === 'SERVING'" size="small" type="success" @click="openQuote(o)">报价</van-button>
        </div>
      </template>
    </van-card>

    <van-dialog
      v-model:show="quoteShow"
      title="完工报价"
      show-cancel-button
      :before-close="onQuoteClose"
    >
      <van-field v-model="quote.visitFee" type="number" label="上门费" placeholder="0.00" style="margin-top: 8px" />
      <van-field v-model="quote.laborFee" type="number" label="人工费" placeholder="0.00" />
      <van-field v-model="quote.partsFee" type="number" label="配件费" placeholder="0.00" />
    </van-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showConfirmDialog, showSuccessToast } from 'vant'
import { myOrders, acceptOrder, rejectOrder, checkinOrder, quoteOrder } from '../../api/flow'

const orders = ref([])
const loading = ref(true)
const quoteShow = ref(false)
const quoting = ref(null)
const quote = reactive({ visitFee: '', laborFee: '', partsFee: '' })

const STATUS = {
  ASSIGNED: ['已派单待接单', 'warning'],
  ACCEPTED: ['已接单待上门', 'primary'],
  SERVING: ['服务中', 'primary'],
  PENDING_CONFIRM: ['待客户验收', 'warning'],
  PENDING_SETTLE: ['待结算', 'danger'],
  COMPLETED: ['已完成', 'success'],
  EVALUATED: ['已评价', 'success'],
  CANCELLED: ['已取消', 'default']
}
const statusText = (s) => STATUS[s]?.[0] || s
const statusType = (s) => STATUS[s]?.[1] || 'default'

async function load() {
  loading.value = true
  try {
    orders.value = await myOrders()
  } finally {
    loading.value = false
  }
}

async function onAccept(o) {
  await acceptOrder(o.id)
  showSuccessToast('接单成功')
  await load()
}

async function onReject(o) {
  await showConfirmDialog({ title: '退单', message: '退回待派发池？' })
  await rejectOrder(o.id)
  showSuccessToast('已退单')
  await load()
}

async function onCheckin(o) {
  await showConfirmDialog({ title: '上门签到', message: '确认已到达服务地址？' })
  await checkinOrder(o.id)
  showSuccessToast('签到成功')
  await load()
}

function openQuote(o) {
  quoting.value = o
  quote.visitFee = o.visitFee ? String(o.visitFee) : ''
  quote.laborFee = ''
  quote.partsFee = ''
  quoteShow.value = true
}

async function onQuoteClose(action) {
  if (action !== 'confirm') return true
  await quoteOrder(quoting.value.id, {
    visitFee: Number(quote.visitFee || 0),
    laborFee: Number(quote.laborFee || 0),
    partsFee: Number(quote.partsFee || 0)
  })
  showSuccessToast('报价已提交')
  await load()
  return true
}

onMounted(load)
</script>

<style scoped>
.card-actions { display: flex; gap: 8px; justify-content: flex-end; }
.fee { color: #ee0a24; font-weight: 600; }
</style>
