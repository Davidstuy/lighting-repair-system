<template>
  <div class="page">
    <van-nav-bar title="我的绩效" left-arrow @click-left="$router.back()" />

    <van-cell-group inset title="在岗状态">
      <van-cell title="当前状态" :label="onDuty === 1 ? '在岗中，可被派单/抢单' : '已离岗，暂停接单'">
        <template #value>
          <van-switch :model-value="onDuty === 1" size="22px" @change="onToggle" />
        </template>
      </van-cell>
    </van-cell-group>

    <van-cell-group inset title="核心指标">
      <van-grid :column-num="3" :border="false">
        <van-grid-item><div class="num">{{ perf.ratingAvg ?? '-' }}</div><div class="lbl">平均评分</div></van-grid-item>
        <van-grid-item><div class="num">{{ perf.ratingCount ?? 0 }}</div><div class="lbl">评价数</div></van-grid-item>
        <van-grid-item><div class="num">{{ perf.totalOrders ?? 0 }}</div><div class="lbl">累计接单</div></van-grid-item>
        <van-grid-item><div class="num">{{ perf.activeOrders ?? 0 }}</div><div class="lbl">进行中</div></van-grid-item>
        <van-grid-item><div class="num">{{ perf.doneOrders ?? 0 }}</div><div class="lbl">已完成</div></van-grid-item>
        <van-grid-item><div class="num">{{ perf.avgResponseMinutes ?? '-' }}</div><div class="lbl">响应(分)</div></van-grid-item>
      </van-grid>
      <van-cell title="累计收入" :value="`￥${perf.totalIncome ?? 0}`" />
    </van-cell-group>

    <van-cell-group inset title="客户评价">
      <van-empty v-if="!(perf.evaluations || []).length" description="暂无评价" />
      <div v-for="e in perf.evaluations || []" :key="e.id" class="eval">
        <van-rate :model-value="e.score" readonly size="16" />
        <div class="eval-content">{{ e.content || '用户未填写评价内容' }}</div>
        <div class="eval-time">{{ formatTime(e.createTime) }}</div>
      </div>
    </van-cell-group>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { showToast } from 'vant'
import { myWorkerProfile, setMyOnDuty, myPerformance } from '../../api/workerSelf'

const onDuty = ref(1)
const perf = ref({})

function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : ''
}

async function load() {
  const profile = await myWorkerProfile()
  onDuty.value = profile.onDuty
  perf.value = await myPerformance()
}

async function onToggle(v) {
  await setMyOnDuty(v ? 1 : 0)
  onDuty.value = v ? 1 : 0
  showToast(v ? '已设为在岗' : '已设为离岗')
}

onMounted(load)
</script>

<style scoped>
.num { font-size: 20px; font-weight: 600; color: #1989fa; }
.lbl { font-size: 12px; color: #969799; margin-top: 4px; }
.eval { padding: 10px 16px; border-bottom: 1px solid #f2f3f5; }
.eval-content { font-size: 14px; color: #646566; margin-top: 6px; }
.eval-time { font-size: 12px; color: #969799; margin-top: 4px; }
</style>