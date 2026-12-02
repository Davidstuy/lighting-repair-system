<template>
  <div class="admin-login">
    <aside class="brand-panel lamp-scene">
      <div class="brand-lamp"><LampMark size="96px" /></div>
      <div class="brand-copy rise-in">
        <h1>灯饰安装维修系统</h1>
        <p class="brand-sub">管理后台 · CONSOLE</p>
        <ul class="brand-points">
          <li>工单全流程调度与超时预警</li>
          <li>AHP 多因子智能派单</li>
          <li>配件库存与师傅绩效洞察</li>
        </ul>
      </div>
      <div class="brand-foot">让每一盏灯，都有人守护</div>
    </aside>

    <main class="form-panel">
      <div class="form-box rise-in" style="animation-delay: 0.1s">
        <h2>管理员登录</h2>
        <p class="form-tip">请使用管理员账号进入后台</p>
        <el-form :model="form" size="large" @submit.prevent="onSubmit">
          <el-form-item>
            <el-input v-model="form.phone" placeholder="手机号" clearable />
          </el-form-item>
          <el-form-item>
            <el-input v-model="form.password" type="password" placeholder="密码" show-password />
          </el-form-item>
          <el-form-item>
            <div class="captcha-row">
              <el-input v-model="form.captchaCode" placeholder="验证码" />
              <img v-if="captchaImage" :src="captchaImage" class="captcha-img" @click="loadCaptcha" alt="点击刷新验证码" />
            </div>
          </el-form-item>
          <el-button type="primary" class="submit-btn" native-type="submit" :loading="loading">
            登 录
          </el-button>
        </el-form>
        <div class="form-foot">
          <router-link to="/h5/login">← 客户 / 师傅移动端入口</router-link>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import { useUserStore } from '../../store/user'
import LampMark from '../../components/LampMark.vue'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const captchaImage = ref('')
const form = reactive({ phone: '', password: '', captchaId: '', captchaCode: '' })

async function loadCaptcha() {
  const data = await http.get('/auth/captcha')
  form.captchaId = data.captchaId
  captchaImage.value = data.imageBase64
}
loadCaptcha()

async function onSubmit() {
  loading.value = true
  try {
    const data = await http.post('/auth/login', form)
    if (data.role !== 'admin') {
      ElMessage.warning('该入口仅限管理员，请使用移动端入口登录')
      loadCaptcha()
      return
    }
    userStore.setLogin(data)
    router.push('/admin/dashboard')
  } catch (e) {
    loadCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login {
  display: flex;
  min-height: 100vh;
}
.brand-panel {
  flex: 0 0 46%;
  display: flex;
  flex-direction: column;
  align-items: center;
  min-height: 100vh;
}
.brand-lamp {
  height: 190px;
  display: flex;
  align-items: flex-start;
}
.brand-copy {
  text-align: center;
  padding: 0 40px;
}
.brand-copy h1 {
  margin: 0;
  font-size: 34px;
  font-weight: 900;
  letter-spacing: 8px;
  color: #f6ecd8;
  text-shadow: 0 0 40px rgba(255, 201, 94, 0.35);
}
.brand-sub {
  margin: 14px 0 0;
  font-size: 13px;
  letter-spacing: 6px;
  color: var(--amber);
}
.brand-points {
  list-style: none;
  margin: 44px auto 0;
  padding: 0;
  text-align: left;
  display: inline-block;
}
.brand-points li {
  position: relative;
  padding: 9px 0 9px 24px;
  color: #cbbfa9;
  font-size: 14px;
  letter-spacing: 1px;
}
.brand-points li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 8px;
  height: 8px;
  margin-top: -4px;
  border-radius: 50%;
  background: var(--glow);
  box-shadow: 0 0 10px rgba(255, 201, 94, 0.8);
}
.brand-foot {
  margin-top: auto;
  padding: 30px 0;
  color: #8d7c5e;
  font-size: 12px;
  letter-spacing: 3px;
}
.form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    linear-gradient(rgba(246, 241, 230, 0.94), rgba(246, 241, 230, 0.94)),
    var(--grain);
}
.form-box {
  width: 380px;
  max-width: calc(100vw - 48px);
  background: var(--card);
  border-radius: 20px;
  padding: 38px 34px 30px;
  box-shadow: var(--shadow-card);
  border: 1px solid var(--line);
}
.form-box h2 {
  margin: 0;
  font-size: 24px;
  letter-spacing: 3px;
}
.form-tip {
  margin: 8px 0 26px;
  color: var(--muted);
  font-size: 13px;
}
.captcha-row {
  display: flex;
  gap: 10px;
  width: 100%;
}
.captcha-row .el-input {
  flex: 1;
}
.captcha-img {
  height: 40px;
  border-radius: 8px;
  border: 1px solid var(--line);
  cursor: pointer;
}
.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 8px;
  font-weight: 700;
  margin-top: 4px;
}
.form-foot {
  margin-top: 22px;
  text-align: center;
}
.form-foot a {
  color: var(--amber-deep);
  font-size: 13px;
  text-decoration: none;
  border-bottom: 1px dashed var(--amber);
  padding-bottom: 2px;
}
@media (max-width: 900px) {
  .brand-panel {
    display: none;
  }
}
</style>