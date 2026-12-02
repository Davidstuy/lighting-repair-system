<template>
  <div class="page">
    <van-nav-bar title="个人信息" left-arrow @click-left="$router.back()" />

    <van-cell-group inset title="基本资料">
      <van-cell title="手机号" :value="info.phone" />
      <van-cell title="角色" :value="ROLE_LABEL[info.role] || info.role" />
      <van-field v-model="form.name" label="昵称" placeholder="请输入昵称" maxlength="50" />
      <van-field v-model="form.avatar" label="头像URL" placeholder="选填，图片链接" maxlength="255" />
    </van-cell-group>
    <div style="margin: 16px">
      <van-button type="primary" block :loading="saving" @click="saveProfile">保存资料</van-button>
    </div>

    <van-cell-group inset title="修改密码">
      <van-field v-model="pwd.oldPassword" type="password" label="原密码" placeholder="请输入原密码" />
      <van-field v-model="pwd.newPassword" type="password" label="新密码" placeholder="6-32位" />
      <van-field v-model="pwd.confirm" type="password" label="确认新密码" placeholder="再次输入新密码" />
    </van-cell-group>
    <div style="margin: 16px">
      <van-button type="warning" block :loading="changing" @click="savePassword">修改密码</van-button>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { showToast } from 'vant'
import { myProfile, updateProfile, changePassword } from '../../api/profile'
import { useUserStore } from '../../store/user'

const ROLE_LABEL = { customer: '客户', worker: '师傅', admin: '管理员' }
const userStore = useUserStore()
const info = ref({})
const form = reactive({ name: '', avatar: '' })
const pwd = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const saving = ref(false)
const changing = ref(false)

async function load() {
  info.value = await myProfile()
  form.name = info.value.name || ''
  form.avatar = info.value.avatar || ''
}

async function saveProfile() {
  if (!form.name) {
    showToast('昵称不能为空')
    return
  }
  saving.value = true
  try {
    await updateProfile({ name: form.name, avatar: form.avatar || null })
    userStore.name = form.name
    localStorage.setItem('name', form.name)
    showToast('资料已保存')
    await load()
  } finally {
    saving.value = false
  }
}

async function savePassword() {
  if (!pwd.oldPassword || !pwd.newPassword) {
    showToast('请填写原密码与新密码')
    return
  }
  if (pwd.newPassword.length < 6) {
    showToast('新密码至少6位')
    return
  }
  if (pwd.newPassword !== pwd.confirm) {
    showToast('两次新密码不一致')
    return
  }
  changing.value = true
  try {
    await changePassword({ oldPassword: pwd.oldPassword, newPassword: pwd.newPassword })
    showToast('密码已修改，请重新登录')
    pwd.oldPassword = pwd.newPassword = pwd.confirm = ''
  } finally {
    changing.value = false
  }
}

onMounted(load)
</script>