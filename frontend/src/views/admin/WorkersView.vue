<template>
  <div>
    <div class="head">
      <h3>师傅管理</h3>
      <el-button type="primary" @click="openCreate">新增师傅</el-button>
    </div>
    <el-table :data="workers" border stripe>
      <el-table-column prop="userId" label="ID" width="60" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column label="技能" min-width="180">
        <template #default="{ row }">
          <el-tag v-for="s in row.skills" :key="s.id" size="small" style="margin: 2px">{{ s.name }}</el-tag>
          <span v-if="!row.skills.length" class="muted">未配置</span>
        </template>
      </el-table-column>
      <el-table-column prop="residentAddress" label="常驻地址" min-width="160" show-overflow-tooltip />
      <el-table-column label="评分" width="90">
        <template #default="{ row }">{{ row.ratingAvg }}（{{ row.ratingCount }}）</template>
      </el-table-column>
      <el-table-column prop="totalOrders" label="接单量" width="80" />
      <el-table-column label="在岗" width="80">
        <template #default="{ row }">
          <el-switch :model-value="row.onDuty === 1" @change="(v) => onDutyChange(row, v)" />
        </template>
      </el-table-column>
      <el-table-column label="账号" width="80">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" active-text="启" inactive-text="禁"
            @change="(v) => onStatusChange(row, v)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑档案</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="createVisible" title="新增师傅" width="520px">
      <el-form :model="createForm" label-width="90px">
        <el-form-item label="姓名" required><el-input v-model="createForm.name" /></el-form-item>
        <el-form-item label="手机号" required><el-input v-model="createForm.phone" maxlength="11" /></el-form-item>
        <el-form-item label="初始密码" required><el-input v-model="createForm.password" placeholder="默认123456" /></el-form-item>
        <el-form-item label="常驻地址"><el-input v-model="createForm.residentAddress" /></el-form-item>
        <el-form-item label="经度"><el-input v-model="createForm.lng" placeholder="如 117.242" /></el-form-item>
        <el-form-item label="纬度"><el-input v-model="createForm.lat" placeholder="如 31.851" /></el-form-item>
        <el-form-item label="技能">
          <el-select v-model="createForm.skillIds" multiple placeholder="选择技能" style="width: 100%">
            <el-option v-for="s in skills" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCreate">创建</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editVisible" title="编辑师傅档案" width="520px">
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="师傅">{{ current.name }}</el-form-item>
        <el-form-item label="常驻地址"><el-input v-model="editForm.residentAddress" /></el-form-item>
        <el-form-item label="经度"><el-input v-model="editForm.lng" /></el-form-item>
        <el-form-item label="纬度"><el-input v-model="editForm.lat" /></el-form-item>
        <el-form-item label="技能">
          <el-select v-model="editForm.skillIds" multiple placeholder="选择技能" style="width: 100%">
            <el-option v-for="s in skills" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  listWorkersAdmin, workerSkills, createWorker, updateWorkerProfile,
  setWorkerOnDuty, setWorkerStatus
} from '../../api/worker'

const workers = ref([])
const skills = ref([])
const createVisible = ref(false)
const editVisible = ref(false)
const current = ref({})
const createForm = reactive({ name: '', phone: '', password: '123456', residentAddress: '', lng: '', lat: '', skillIds: [] })
const editForm = reactive({ residentAddress: '', lng: '', lat: '', skillIds: [] })

async function load() {
  workers.value = await listWorkersAdmin()
}

function openCreate() {
  Object.assign(createForm, { name: '', phone: '', password: '123456', residentAddress: '', lng: '', lat: '', skillIds: [] })
  createVisible.value = true
}
async function submitCreate() {
  if (!createForm.name || !createForm.phone || !createForm.password) {
    ElMessage.warning('姓名/手机号/密码必填')
    return
  }
  await createWorker({
    ...createForm,
    lng: createForm.lng === '' ? null : Number(createForm.lng),
    lat: createForm.lat === '' ? null : Number(createForm.lat)
  })
  ElMessage.success('师傅已创建')
  createVisible.value = false
  await load()
}

function openEdit(row) {
  current.value = row
  editForm.residentAddress = row.residentAddress || ''
  editForm.lng = row.lng ?? ''
  editForm.lat = row.lat ?? ''
  editForm.skillIds = row.skills.map((s) => s.id)
  editVisible.value = true
}
async function submitEdit() {
  await updateWorkerProfile(current.value.userId, {
    residentAddress: editForm.residentAddress,
    lng: editForm.lng === '' ? null : Number(editForm.lng),
    lat: editForm.lat === '' ? null : Number(editForm.lat),
    skillIds: editForm.skillIds
  })
  ElMessage.success('档案已更新')
  editVisible.value = false
  await load()
}

async function onDutyChange(row, v) {
  await setWorkerOnDuty(row.userId, v ? 1 : 0)
  ElMessage.success(v ? '已设为在岗' : '已设为离岗')
  await load()
}
async function onStatusChange(row, v) {
  await setWorkerStatus(row.userId, v ? 1 : 0)
  ElMessage.success(v ? '账号已启用' : '账号已禁用')
  await load()
}

onMounted(async () => {
  skills.value = await workerSkills()
  await load()
})
</script>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; }
.muted { color: #909399; font-size: 12px; }
</style>
