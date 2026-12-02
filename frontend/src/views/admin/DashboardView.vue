<template>
  <div>
    <h3>数据看板</h3>
    <el-row :gutter="16">
      <el-col :span="6" v-for="card in cardList" :key="card.title">
        <el-card shadow="hover">
          <div class="card-title">{{ card.title }}</div>
          <div class="card-value">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card><div class="chart-title">近 7 日工单趋势</div><div ref="trendRef" class="chart" /></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><div class="chart-title">工单状态分布</div><div ref="statusRef" class="chart" /></el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <el-card><div class="chart-title">服务类型占比</div><div ref="typeRef" class="chart" /></el-card>
      </el-col>
      <el-col :span="12">
        <el-card><div class="chart-title">师傅接单量 Top5</div><div ref="workerRef" class="chart" /></el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { dashboardStats } from '../../api/stats'

const STATUS_LABEL = {
  PENDING_ASSIGN: '待指派', ASSIGNED: '已指派', ACCEPTED: '已接单', SERVING: '服务中',
  PENDING_CONFIRM: '待验收', PENDING_SETTLE: '待结算', COMPLETED: '已完成',
  EVALUATED: '已评价', CANCELLED: '已取消'
}

const data = ref({ cards: {}, trend: [], statusDist: [], typeDist: [], workerRank: [] })
const trendRef = ref(null)
const statusRef = ref(null)
const typeRef = ref(null)
const workerRef = ref(null)
const charts = []

const cardList = computed(() => [
  { title: '今日新工单', value: data.value.cards.todayOrders ?? 0 },
  { title: '进行中工单', value: data.value.cards.activeOrders ?? 0 },
  { title: '超时预警(累计)', value: data.value.cards.timeoutAlerts ?? 0 },
  { title: '本月营收(元)', value: Number(data.value.cards.monthRevenue ?? 0).toFixed(2) }
])

function makeChart(el, option) {
  const c = echarts.init(el)
  c.setOption(option)
  charts.push(c)
  return c
}

function render() {
  charts.forEach((c) => c.dispose())
  charts.length = 0
  const d = data.value

  makeChart(trendRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: 40, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: d.trend.map((t) => t.date) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [{ type: 'line', smooth: true, areaStyle: {}, data: d.trend.map((t) => t.count) }]
  })

  makeChart(statusRef.value, {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      type: 'pie', radius: ['35%', '60%'],
      data: d.statusDist.map((s) => ({ name: STATUS_LABEL[s.name] || s.name, value: s.value }))
    }]
  })

  makeChart(typeRef.value, {
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{ type: 'pie', radius: '60%', data: d.typeDist }]
  })

  makeChart(workerRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: 60, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: { type: 'category', data: d.workerRank.map((w) => w.name).reverse() },
    series: [{ type: 'bar', data: d.workerRank.map((w) => w.orders).reverse() }]
  })
}

function onResize() {
  charts.forEach((c) => c.resize())
}

onMounted(async () => {
  data.value = await dashboardStats()
  render()
  window.addEventListener('resize', onResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize)
  charts.forEach((c) => c.dispose())
})
</script>

<style scoped>
.card-title { color: #909399; font-size: 13px; }
.card-value { font-size: 26px; font-weight: bold; margin-top: 6px; }
.chart-title { font-size: 14px; font-weight: 600; margin-bottom: 8px; }
.chart { height: 280px; width: 100%; }
</style>
