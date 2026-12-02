<template>
  <div class="page">
    <van-nav-bar title="提交报修 / 预约安装" left-arrow @click-left="$router.back()" />
    <van-form @submit="onSubmit">
      <van-cell-group inset>
        <van-field
          v-model="typeText"
          readonly
          is-link
          label="服务类型"
          placeholder="请选择"
          @click="typeShow = true"
        />
        <van-popup position="bottom" :show="typeShow" @update:show="typeShow = $event">
          <van-picker
            :columns="typePickerColumns"
            @cancel="typeShow = false"
            @confirm="onTypePick"
          />
        </van-popup>
        <van-field
          v-model="form.faultDesc"
          label="故障描述"
          type="textarea"
          rows="3"
          maxlength="200"
          show-count
          placeholder="例如：客厅吊灯不亮，开关无反应"
          :rules="[{ required: true, message: '请填写故障描述' }]"
        />
        <van-field
          v-model="addrText"
          readonly
          is-link
          label="从地址簿选择"
          placeholder="可选，自动填入地址与坐标"
          @click="openAddrPicker"
        />
        <van-popup position="bottom" :show="addrShow" @update:show="addrShow = $event">
          <van-picker
            :columns="addrColumns"
            @cancel="addrShow = false"
            @confirm="onAddrPick"
          />
        </van-popup>
        <van-field
          v-model="form.addressDetail"
          label="服务地址"
          maxlength="120"
          placeholder="小区/楼栋/门牌号"
          :rules="[{ required: true, message: '请填写服务地址' }]"
        />
        <van-field v-model="form.lng" label="经度(选填)" type="number" placeholder="高德选点后自动填入" />
        <van-field v-model="form.lat" label="纬度(选填)" type="number" placeholder="高德选点后自动填入" />
        <van-field
          v-model="form.appointmentStart"
          label="预约时间"
          placeholder="选择预约开始时间"
        >
          <template #input>
            <input v-model="form.appointmentStart" type="datetime-local" class="dt-input" />
          </template>
        </van-field>
      </van-cell-group>
      <div class="submit">
        <van-button round block type="primary" native-type="submit" :loading="saving">
          提交工单
        </van-button>
      </div>
    </van-form>
    <div class="tip">坐标选填，留空时派单距离因子按市中心默认值计算；后续版本接入高德选点。</div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { serviceTypes, createOrder } from '../../api/flow'
import { myAddresses } from '../../api/address'

const router = useRouter()
const types = ref([])
const typeText = ref('')
const typeShow = ref(false)
const saving = ref(false)
const addresses = ref([])
const addrText = ref('')
const addrShow = ref(false)
const addrColumns = ref([])

const form = reactive({
  serviceTypeId: null,
  faultDesc: '',
  addressDetail: '',
  lng: '',
  lat: '',
  appointmentStart: ''
})

const typePickerColumns = ref([])

async function onSubmit() {
  saving.value = true
  try {
    const end = form.appointmentStart
      ? new Date(new Date(form.appointmentStart.replace(' ', 'T')).getTime() + 2 * 3600 * 1000)
      : null
    const pad = (n) => String(n).padStart(2, '0')
    const endStr = end
      ? `${end.getFullYear()}-${pad(end.getMonth() + 1)}-${pad(end.getDate())}T${pad(end.getHours())}:${pad(end.getMinutes())}:00`
      : null
    const order = await createOrder({
      serviceTypeId: form.serviceTypeId,
      faultDesc: form.faultDesc,
      addressDetail: form.addressDetail,
      lng: form.lng ? Number(form.lng) : null,
      lat: form.lat ? Number(form.lat) : null,
      appointmentStart: form.appointmentStart ? form.appointmentStart.replace(' ', 'T') + ':00' : null,
      appointmentEnd: endStr
    })
    showToast(`工单 ${order.orderNo} 已提交`)
    router.push('/h5/order')
  } finally {
    saving.value = false
  }
}

function onTypePick(pick) {
  const opt = pick.selectedOptions?.[0]
  form.serviceTypeId = Number(opt?.value ?? pick.selectedValues?.[0])
  typeText.value = opt?.text ?? ''
  typeShow.value = false
}

async function openAddrPicker() {
  if (!addresses.value.length) {
    addresses.value = await myAddresses()
    addrColumns.value = addresses.value.map((a) => ({ text: `${a.contactName} · ${a.detail}`, value: a.id }))
  }
  if (!addrColumns.value.length) {
    showToast('地址簿为空，请先在地址簿新增')
    return
  }
  addrShow.value = true
}

function onAddrPick(pick) {
  const opt = pick.selectedOptions?.[0]
  const id = Number(opt?.value ?? pick.selectedValues?.[0])
  const a = addresses.value.find((x) => x.id === id)
  if (a) {
    form.addressDetail = a.detail
    form.lng = a.lng ?? ''
    form.lat = a.lat ?? ''
    addrText.value = `${a.contactName} · ${a.detail}`
  }
  addrShow.value = false
}

onMounted(async () => {
  types.value = await serviceTypes()
  typePickerColumns.value = types.value.map((t) => ({ text: `${t.name}（上门费¥${t.visitFee}）`, value: t.id }))
})
</script>

<style scoped>
.submit { margin: 16px; }
.tip { margin: 0 16px; color: #969799; font-size: 12px; }
.dt-input { border: none; background: transparent; width: 100%; font: inherit; color: #323233; }
</style>
