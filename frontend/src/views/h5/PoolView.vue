<template>
  <div class="page">
    <van-nav-bar title="待接单池" left-arrow @click-left="$router.back()" />
    <van-empty v-if="!loading && !orders.length" description="暂无待接工单" />
    <van-card v-for="o in orders" :key="o.id" :title="o.faultDesc" :desc="`${o.orderNo} · ${o.addressDetail}`">
      <template #tags>
        <van-tag type="warning">待派发</van-tag>
        <van-tag plain style="margin-left: 6px">预约 {{ fmt(o.appointmentStart) }}</van-tag>
      </template>
      <template #footer>
        <div class="card-actions">
          <van-button
            size="small"
            type="primary"
            :loading="grabbing === o.id"
            @click="onGrab(o)"
          >
            抢单
          </van-button>
        </div>
      </template>
    </van-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showConfirmDialog, showSuccessToast } from 'vant'
import { orderPool, acceptOrder } from '../../api/flow'

const orders = ref([])
const loading = ref(true)
const grabbing = ref(null)

const fmt = (t) => (t ? t.replace('T', ' ').slice(5, 16) : '')

async function load() {
  loading.value = true
  try {
    orders.value = await orderPool()
  } finally {
    loading.value = false
  }
}

async function onGrab(o) {
  await showConfirmDialog({ title: '确认抢单', message: o.faultDesc })
  grabbing.value = o.id
  try {
    await acceptOrder(o.id)
    showSuccessToast('抢单成功')
    await load()
  } finally {
    grabbing.value = null
  }
}

onMounted(load)
</script>

<style scoped>
.card-actions { display: flex; gap: 8px; justify-content: flex-end; }
</style>
