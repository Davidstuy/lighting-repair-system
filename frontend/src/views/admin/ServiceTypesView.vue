<template>
  <div>
    <div class="head">
      <h3>服务类型管理</h3>
      <el-button type="primary" @click="openCreate">新增服务类型</el-button>
    </div>
    <el-table :data="types" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" min-width="150" />
      <el-table-column label="建议上门费" width="120">
        <template #default="{ row }">￥{{ row.visitFee }}</template>
      </el-table-column>
      <el-table-column label="所需技能" min-width="200">
        <template #default="{ row }">
          <el-tag v-for="s in row.skills" :key="s.id" size="small" style="margin: 2px">{{ s.name }}</el-tag>
          <span v-if="!row.skills.length" class="muted">未配置</span>
        </template>
      </el-table-column>
      <el-table-column label="上架" width="80">
        <template #default="{ row }">
          <el-switch :model-value="row.status === 1" @change="(v) => onStatusChange(row, v)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="editVisible" :title="form.id ? '编辑服务类型' : '新增服务类型'" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="名称" required><el-input v-model="form.name" maxlength="50" /></el-form-item>
        <el-form-item label="建议上门费">
          <el-input v-model="form.visitFee" placeholder="如 30.00" />
        </el-form-item>
        <el-form-item label="所需技能">
          <el-select v-model="form.skillIds" multiple placeholder="选择技能" style="width: 100%">
            <el-option v-for="s in skills" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listServiceTypesAdmin, createServiceType, updateServiceType,
  setServiceTypeStatus, deleteServiceType
} from '../../api/serviceType'
import { workerSkills } from '../../api/worker'

const types = ref([])
const skills = ref([])
const editVisible = ref(false)
const form = reactive({ id: null, name: '', visitFee: '', skillIds: [] })

async function load() {
  types.value = await listServiceTypesAdmin()
}

function openCreate() {
  Object.assign(form, { id: null, name: '', visitFee: '', skillIds: [] })
  editVisible.value = true
}
function openEdit(row) {
  Object.assign(form, {
    id: row.id, name: row.name, visitFee: row.visitFee ?? '',
    skillIds: row.skills.map((s) => s.id)
  })
  editVisible.value = true
}
async function submit() {
  if (!form.name) {
    ElMessage.warning('名称必填')
    return
  }
  const payload = {
    name: form.name,
    visitFee: form.visitFee === '' ? null : Number(form.visitFee),
    skillIds: form.skillIds
  }
  if (form.id) {
    await updateServiceType(form.id, payload)
  } else {
    await createServiceType(payload)
  }
  ElMessage.success('已保存')
  editVisible.value = false
  await load()
}

async function onStatusChange(row, v) {
  await setServiceTypeStatus(row.id, v ? 1 : 0)
  ElMessage.success(v ? '已上架' : '已下架')
  await load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除服务类型「${row.name}」？`, '提示', { type: 'warning' })
  await deleteServiceType(row.id)
  ElMessage.success('已删除')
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