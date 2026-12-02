<template>
  <div class="page">
    <van-nav-bar title="地址簿" left-arrow @click-left="$router.back()" />

    <van-empty v-if="!addresses.length" description="暂无地址，点击下方新增" />
    <van-swipe-cell v-for="a in addresses" :key="a.id">
      <van-cell :title="`${a.contactName} ${a.contactPhone}`" :label="a.detail" @click="openEdit(a)">
        <template #title>
          <span>{{ a.contactName }} {{ a.contactPhone }}</span>
          <van-tag v-if="a.isDefault === 1" type="primary" size="medium" style="margin-left: 6px">默认</van-tag>
        </template>
      </van-cell>
      <template #right>
        <van-button square type="primary" text="设默认" class="swipe-btn" @click="onDefault(a)" />
        <van-button square type="danger" text="删除" class="swipe-btn" @click="onDelete(a)" />
      </template>
    </van-swipe-cell>

    <div style="margin: 16px">
      <van-button type="primary" block @click="openCreate">新增地址</van-button>
    </div>

    <van-popup v-model:show="editShow" position="bottom" round :style="{ maxHeight: '80%' }">
      <div class="form-title">{{ form.id ? '编辑地址' : '新增地址' }}</div>
      <van-cell-group inset>
        <van-field v-model="form.contactName" label="联系人" placeholder="姓名" maxlength="50" />
        <van-field v-model="form.contactPhone" label="联系电话" placeholder="11位手机号" maxlength="11" type="tel" />
        <van-field v-model="form.detail" label="详细地址" type="textarea" rows="2" maxlength="255" placeholder="小区/楼栋/门牌号" />
        <van-field v-model="form.lng" label="经度(选填)" type="number" placeholder="如 117.242" />
        <van-field v-model="form.lat" label="纬度(选填)" type="number" placeholder="如 31.851" />
        <van-cell title="设为默认地址">
          <template #value>
            <van-switch v-model="form.isDefault" size="22px" />
          </template>
        </van-cell>
      </van-cell-group>
      <div style="margin: 16px">
        <van-button type="primary" block :loading="saving" @click="submit">保存</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showToast, showConfirmDialog } from 'vant'
import {
  myAddresses, createAddress, updateAddress, setDefaultAddress, deleteAddress
} from '../../api/address'

const addresses = ref([])
const editShow = ref(false)
const saving = ref(false)
const form = reactive({ id: null, contactName: '', contactPhone: '', detail: '', lng: '', lat: '', isDefault: false })

async function load() {
  addresses.value = await myAddresses()
}

function openCreate() {
  Object.assign(form, { id: null, contactName: '', contactPhone: '', detail: '', lng: '', lat: '', isDefault: false })
  editShow.value = true
}
function openEdit(a) {
  Object.assign(form, {
    id: a.id, contactName: a.contactName, contactPhone: a.contactPhone, detail: a.detail,
    lng: a.lng ?? '', lat: a.lat ?? '', isDefault: a.isDefault === 1
  })
  editShow.value = true
}

async function submit() {
  if (!form.contactName || !form.contactPhone || !form.detail) {
    showToast('联系人/电话/地址必填')
    return
  }
  if (!/^1\d{10}$/.test(form.contactPhone)) {
    showToast('手机号格式不正确')
    return
  }
  saving.value = true
  try {
    const payload = {
      contactName: form.contactName, contactPhone: form.contactPhone, detail: form.detail,
      lng: form.lng === '' ? null : Number(form.lng),
      lat: form.lat === '' ? null : Number(form.lat),
      isDefault: form.isDefault ? 1 : 0
    }
    if (form.id) {
      await updateAddress(form.id, payload)
    } else {
      await createAddress(payload)
    }
    showToast('已保存')
    editShow.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDefault(a) {
  await setDefaultAddress(a.id)
  showToast('已设为默认')
  await load()
}

async function onDelete(a) {
  await showConfirmDialog({ title: '提示', message: `删除地址「${a.detail}」？` })
  await deleteAddress(a.id)
  showToast('已删除')
  await load()
}

onMounted(load)
</script>

<style scoped>
.swipe-btn { height: 100%; }
.form-title { text-align: center; font-weight: 600; padding: 16px 0 8px; }
</style>