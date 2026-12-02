<template>
  <div class="page">
    <van-nav-bar title="配件领用" left-arrow @click-left="$router.back()" />

    <van-cell-group inset title="提交领用申请">
      <van-field v-model="orderText" is-link readonly label="服务工单" placeholder="选择在服务的工单" @click="orderShow = true" />
      <van-field v-model="partText" is-link readonly label="领用配件" placeholder="选择配件" @click="partShow = true" />
      <van-field label="领用数量">
        <template #input>
          <van-stepper v-model="qty" :min="1" :max="99" integer />
        </template>
      </van-field>
      <van-field v-if="selectedPart" label="预估金额">
        <template #input>
          <span class="fee">¥{{ (Number(selectedPart.salePrice) * qty).toFixed(2) }}</span>
          <span class="hint">（按销售价，仅供参考，最终以报价为准）</span>
        </template>
      </van-field>
    </van-cell-group>
    <div style="margin: 16px">
      <van-button type="primary" block :disabled="!orderId || !partId" @click="onSubmit">提交申请</van-button>
    </div>

    <van-cell-group inset title="我的申请记录">
      <van-empty v-if="!requests.length" description="暂无领用申请" />
      <van-cell v-for="r in requests" :key="r.id" :title="`申请#${r.id} · 工单${r.orderId}`"
        :label="`配件${r.partId} × ${r.qty} · ¥${r.amount}`">
        <template #value>
          <van-tag :type="REQ_TAG[r.status]">{{ REQ_LABEL[r.status] }}</van-tag>
        </template>
      </van-cell>
    </van-cell-group>

    <van-popup v-model:show="orderShow" position="bottom" round>
      <van-picker :columns="orderColumns" @confirm="onOrderPick" @cancel="orderShow = false" />
    </van-popup>
    <van-popup v-model:show="partShow" position="bottom" round>
      <van-picker :columns="partColumns" @confirm="onPartPick" @cancel="partShow = false" />
    </van-popup>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { showSuccessToast } from 'vant'
import { myOrders } from '../../api/flow'
import { listParts, createPartRequest, myPartRequests } from '../../api/part'

const REQ_LABEL = { PENDING: '待审批', APPROVED: '已批准', REJECTED: '已驳回' }
const REQ_TAG = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'default' }

const orders = ref([])
const parts = ref([])
const requests = ref([])

const orderShow = ref(false)
const partShow = ref(false)
const orderId = ref(null)
const partId = ref(null)
const orderText = ref('')
const partText = ref('')
const qty = ref(1)

const activeOrders = computed(() =>
  orders.value.filter((o) => o.status === 'ACCEPTED' || o.status === 'SERVING'))
const orderColumns = computed(() =>
  activeOrders.value.map((o) => ({ text: `${o.orderNo} · ${o.faultDesc}`, value: o.id })))
const partColumns = computed(() =>
  parts.value.map((p) => ({ text: `${p.name} ${p.spec}（库存${p.stock}）`, value: p.id })))
const selectedPart = computed(() => parts.value.find((p) => p.id === partId.value))

function onOrderPick({ selectedOptions }) {
  const opt = selectedOptions?.[0]
  if (opt) { orderId.value = opt.value; orderText.value = opt.text }
  orderShow.value = false
}
function onPartPick({ selectedOptions }) {
  const opt = selectedOptions?.[0]
  if (opt) { partId.value = opt.value; partText.value = opt.text }
  partShow.value = false
}

async function onSubmit() {
  await createPartRequest(orderId.value, partId.value, qty.value)
  showSuccessToast('申请已提交，等待审批')
  orderId.value = null; partId.value = null
  orderText.value = ''; partText.value = ''; qty.value = 1
  await loadRequests()
}

async function loadRequests() {
  requests.value = await myPartRequests()
}

onMounted(async () => {
  orders.value = await myOrders()
  parts.value = await listParts()
  await loadRequests()
})
</script>

<style scoped>
.fee { color: #ee0a24; font-weight: 600; }
.hint { color: #969799; font-size: 11px; margin-left: 6px; }
</style>
