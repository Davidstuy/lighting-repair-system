<template>
  <div>
    <div class="head">
      <h3>客户管理</h3>
      <div class="search">
        <el-input v-model="keyword" placeholder="姓名/手机号" clearable style="width: 220px" @keyup.enter="load" />
        <el-button type="primary" @click="load">搜索</el-button>
      </div>
    </div>
    <el-table :data="customers" border stripe>
      <el-table-column prop="userId" label="ID" width="60" />
      <el-table-column prop="name" label="姓名" width="110" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="totalOrders" label="工单数" width="80" />
      <el-table-column prop="doneOrders" label="已完成" width="80" />
      <el-table-column label="累计消费" width="110">
        <template #default="{ row }">￥{{ row.totalSpend }}</template>
      </el-table-column>
      <el-table-column label="注册时间" min-width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="账号" width="80">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" active-text="启" inactive-text="禁"
            @change="(v) => onStatusChange(row, v)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="90">
        <template #default="{ row }">
          <el-button size="small" @click="openDetail(row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="detailVisible" :title="`客户详情 - ${current.name}`" width="720px">
      <el-descriptions :column="2" border size="small" style="margin-bottom: 12px">
        <el-descriptions-item label="手机号">{{ current.phone }}</el-descriptions-item>
        <el-descriptions-item label="账号状态">{{ current.status === 1 ? '正常' : '禁用' }}</el-descriptions-item>
        <el-descriptions-item label="工单数">{{ current.totalOrders }}</el-descriptions-item>
        <el-descriptions-item label="已完成">{{ current.doneOrders }}</el-descriptions-item>
        <el-descriptions-item label="累计消费">￥{{ current.totalSpend }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ formatTime(current.createTime) }}</el-descriptions-item>
      </el-descriptions>
      <h4>历史工单</h4>
      <el-table :data="current.orders || []" border size="small" max-height="320">
        <el-table-column prop="orderNo" label="工单号" width="180" />
        <el-table-column prop="status" label="状态" width="130" />
        <el-table-column prop="addressDetail" label="地址" min-width="160" show-overflow-tooltip />
        <el-table-column label="金额" width="90">
          <template #default="{ row }">{{ row.totalFee != null ? '￥' + row.totalFee : '-' }}</template>
        </el-table-column>
        <el-table-column label="下单时间" min-width="160">
          <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listCustomersAdmin, customerDetail, setCustomerStatus } from '../../api/customer'

const customers = ref([])
const keyword = ref('')
const detailVisible = ref(false)
const current = ref({})

function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : '-'
}

async function load() {
  customers.value = await listCustomersAdmin(keyword.value)
}

async function openDetail(row) {
  current.value = await customerDetail(row.userId)
  detailVisible.value = true
}

async function onStatusChange(row, v) {
  await setCustomerStatus(row.userId, v ? 1 : 0)
  ElMessage.success(v ? '账号已启用' : '账号已禁用')
  await load()
}

onMounted(load)
</script>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; }
.search { display: flex; gap: 8px; }
</style>