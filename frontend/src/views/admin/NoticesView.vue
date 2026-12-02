<template>
  <div>
    <div class="head">
      <h3>公告管理</h3>
      <el-button type="primary" @click="openCreate">新建公告</el-button>
    </div>
    <el-table :data="notices" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="content" label="内容" min-width="240" show-overflow-tooltip />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '已发布' : '草稿' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="160">
        <template #default="{ row }">{{ formatTime(row.createTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'"
            @click="toggleStatus(row)">{{ row.status === 1 ? '撤回' : '发布' }}</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="editVisible" :title="form.id ? '编辑公告' : '新建公告'" width="560px">
      <el-form :model="form" label-width="70px">
        <el-form-item label="标题" required><el-input v-model="form.title" maxlength="100" /></el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.content" type="textarea" :rows="6" />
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
  listNoticesAdmin, createNotice, updateNotice, setNoticeStatus, deleteNotice
} from '../../api/notice'

const notices = ref([])
const editVisible = ref(false)
const form = reactive({ id: null, title: '', content: '' })

function formatTime(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : '-'
}

async function load() {
  notices.value = await listNoticesAdmin()
}

function openCreate() {
  Object.assign(form, { id: null, title: '', content: '' })
  editVisible.value = true
}
function openEdit(row) {
  Object.assign(form, { id: row.id, title: row.title, content: row.content })
  editVisible.value = true
}
async function submit() {
  if (!form.title || !form.content) {
    ElMessage.warning('标题/内容必填')
    return
  }
  if (form.id) {
    await updateNotice(form.id, { title: form.title, content: form.content })
  } else {
    await createNotice({ title: form.title, content: form.content })
  }
  ElMessage.success('已保存')
  editVisible.value = false
  await load()
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  await setNoticeStatus(row.id, target)
  ElMessage.success(target === 1 ? '已发布' : '已撤回')
  await load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除公告「${row.title}」？`, '提示', { type: 'warning' })
  await deleteNotice(row.id)
  ElMessage.success('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; }
</style>