<template>
  <div>
    <el-tabs v-model="tab">
      <el-tab-pane label="商品分类" name="category">
        <div class="head">
          <h3>商品分类</h3>
          <el-button type="primary" @click="openCatCreate">新增分类</el-button>
        </div>
        <el-table :data="categories" border stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="分类名称" min-width="160" />
          <el-table-column prop="sort" label="排序" width="80" />
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="openCatEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="onCatDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="商品管理" name="product">
        <div class="head">
          <h3>灯饰商品</h3>
          <div class="filters">
            <el-select v-model="filterCategory" placeholder="全部分类" clearable style="width: 160px" @change="loadProducts">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-input v-model="keyword" placeholder="名称/型号" clearable style="width: 180px" @keyup.enter="loadProducts" />
            <el-button @click="loadProducts">查询</el-button>
            <el-button type="primary" @click="openProdCreate">新增商品</el-button>
          </div>
        </div>
        <el-table :data="products" border stripe>
          <el-table-column prop="id" label="ID" width="60" />
          <el-table-column prop="name" label="商品名称" min-width="160" />
          <el-table-column prop="categoryName" label="分类" width="120" />
          <el-table-column prop="model" label="型号" width="120" />
          <el-table-column label="价格" width="110">
            <template #default="{ row }">￥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="封面" width="90">
            <template #default="{ row }">
              <span v-if="row.coverOssKey" class="muted">已配置</span>
              <span v-else class="muted">未上传</span>
            </template>
          </el-table-column>
          <el-table-column label="上架" width="80">
            <template #default="{ row }">
              <el-switch :model-value="row.status === 1" @change="(v) => onProdStatus(row, v)" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template #default="{ row }">
              <el-button size="small" @click="openProdEdit(row)">编辑</el-button>
              <el-button size="small" type="danger" @click="onProdDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="catVisible" :title="catForm.id ? '编辑分类' : '新增分类'" width="460px">
      <el-form :model="catForm" label-width="90px">
        <el-form-item label="分类名称" required><el-input v-model="catForm.name" maxlength="50" /></el-form-item>
        <el-form-item label="排序"><el-input v-model="catForm.sort" placeholder="数字越小越靠前" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="catVisible = false">取消</el-button>
        <el-button type="primary" @click="submitCat">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="prodVisible" :title="prodForm.id ? '编辑商品' : '新增商品'" width="560px">
      <el-form :model="prodForm" label-width="90px">
        <el-form-item label="所属分类" required>
          <el-select v-model="prodForm.categoryId" placeholder="选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="商品名称" required><el-input v-model="prodForm.name" maxlength="100" /></el-form-item>
        <el-form-item label="型号"><el-input v-model="prodForm.model" maxlength="50" /></el-form-item>
        <el-form-item label="价格"><el-input v-model="prodForm.price" placeholder="如 259.00" /></el-form-item>
        <el-form-item label="封面地址">
          <el-input v-model="prodForm.coverOssKey" placeholder="OSS 图片 key/URL（图片上传见展望）" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="prodVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  listCategories, createCategory, updateCategory, deleteCategory,
  listProducts, createProduct, updateProduct, setProductStatus, deleteProduct
} from '../../api/product'

const tab = ref('category')
const categories = ref([])
const products = ref([])
const filterCategory = ref(null)
const keyword = ref('')

const catVisible = ref(false)
const catForm = reactive({ id: null, name: '', sort: '' })
const prodVisible = ref(false)
const prodForm = reactive({ id: null, categoryId: null, name: '', model: '', price: '', coverOssKey: '' })

async function loadCategories() {
  categories.value = await listCategories()
}
async function loadProducts() {
  products.value = await listProducts({
    categoryId: filterCategory.value || undefined,
    keyword: keyword.value || undefined
  })
}

function openCatCreate() {
  Object.assign(catForm, { id: null, name: '', sort: '' })
  catVisible.value = true
}
function openCatEdit(row) {
  Object.assign(catForm, { id: row.id, name: row.name, sort: row.sort ?? '' })
  catVisible.value = true
}
async function submitCat() {
  if (!catForm.name) {
    ElMessage.warning('分类名称必填')
    return
  }
  const payload = { name: catForm.name, sort: catForm.sort === '' ? null : Number(catForm.sort) }
  if (catForm.id) {
    await updateCategory(catForm.id, payload)
  } else {
    await createCategory(payload)
  }
  ElMessage.success('已保存')
  catVisible.value = false
  await loadCategories()
}
async function onCatDelete(row) {
  await ElMessageBox.confirm(`确认删除分类「${row.name}」？分类下有商品时不可删除。`, '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('已删除')
  await loadCategories()
}

function openProdCreate() {
  Object.assign(prodForm, { id: null, categoryId: filterCategory.value || null, name: '', model: '', price: '', coverOssKey: '' })
  prodVisible.value = true
}
function openProdEdit(row) {
  Object.assign(prodForm, {
    id: row.id, categoryId: row.categoryId, name: row.name,
    model: row.model ?? '', price: row.price ?? '', coverOssKey: row.coverOssKey ?? ''
  })
  prodVisible.value = true
}
async function submitProd() {
  if (!prodForm.categoryId) {
    ElMessage.warning('请选择分类')
    return
  }
  if (!prodForm.name) {
    ElMessage.warning('商品名称必填')
    return
  }
  const payload = {
    categoryId: prodForm.categoryId,
    name: prodForm.name,
    model: prodForm.model || null,
    price: prodForm.price === '' ? null : Number(prodForm.price),
    coverOssKey: prodForm.coverOssKey || null
  }
  if (prodForm.id) {
    await updateProduct(prodForm.id, payload)
  } else {
    await createProduct(payload)
  }
  ElMessage.success('已保存')
  prodVisible.value = false
  await loadProducts()
}
async function onProdStatus(row, v) {
  await setProductStatus(row.id, v ? 1 : 0)
  ElMessage.success(v ? '已上架' : '已下架')
  await loadProducts()
}
async function onProdDelete(row) {
  await ElMessageBox.confirm(`确认删除商品「${row.name}」？`, '提示', { type: 'warning' })
  await deleteProduct(row.id)
  ElMessage.success('已删除')
  await loadProducts()
}

onMounted(async () => {
  await loadCategories()
  await loadProducts()
})
</script>

<style scoped>
.head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.filters { display: flex; gap: 8px; align-items: center; }
.muted { color: #909399; font-size: 12px; }
</style>