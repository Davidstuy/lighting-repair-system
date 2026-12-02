<template>
  <div class="lamp-scene h5-auth">
    <div class="auth-lamp"><LampMark size="76px" /></div>

    <header class="auth-brand rise-in">
      <h1>灯饰安装维修</h1>
      <p>报修 · 派单 · 上门 · 验收，一站式灯光服务</p>
    </header>

    <section class="auth-card rise-in" style="animation-delay: 0.12s">
      <h2>欢迎回来</h2>
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.phone"
            name="phone"
            label="手机号"
            placeholder="请输入手机号"
            :rules="[{ pattern: /^1\d{10}$/, message: '手机号格式错误' }]"
          />
          <van-field
            v-model="form.password"
            type="password"
            name="password"
            label="密码"
            placeholder="请输入密码"
            :rules="[{ required: true, message: '请输入密码' }]"
          />
          <van-field
            v-model="form.captchaCode"
            label="验证码"
            placeholder="图形验证码"
            :rules="[{ required: true, message: '请输入验证码' }]"
          >
            <template #button>
              <img v-if="captchaImage" :src="captchaImage" class="captcha-img" @click="loadCaptcha" alt="点击刷新验证码" />
            </template>
          </van-field>
        </van-cell-group>
        <div class="auth-actions">
          <van-button block type="primary" native-type="submit" :loading="loading">登 录</van-button>
          <van-button block class="register-btn" @click="$router.push('/h5/register')">
            没有账号？<b>注册新账号</b>
          </van-button>
        </div>
      </van-form>
    </section>

    <footer class="auth-foot rise-in" style="animation-delay: 0.24s">
      <router-link to="/admin/login">管理后台入口 →</router-link>
    </footer>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showDialog } from 'vant'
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
    if (data.role === 'admin') {
      showDialog({ title: '入口提示', message: '管理员请使用 PC 后台入口登录' })
      loadCaptcha()
      return
    }
    userStore.setLogin(data)
    router.push('/h5/home')
  } catch (e) {
    loadCaptcha()
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.h5-auth {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 20px 40px;
}
.auth-lamp {
  height: 150px;
  display: flex;
  align-items: flex-start;
}
.auth-brand {
  text-align: center;
  margin-bottom: 26px;
}
.auth-brand h1 {
  margin: 0;
  font-size: 30px;
  font-weight: 900;
  letter-spacing: 6px;
  color: #f6ecd8;
  text-shadow: 0 0 30px rgba(255, 201, 94, 0.35);
}
.auth-brand p {
  margin: 10px 0 0;
  font-size: 12px;
  letter-spacing: 2px;
  color: #b3a488;
}
.auth-card {
  width: 100%;
  max-width: 400px;
  background: var(--card);
  border-radius: 20px;
  padding: 26px 18px 22px;
  box-shadow: 0 24px 60px -20px rgba(0, 0, 0, 0.6), 0 0 0 1px rgba(255, 201, 94, 0.12);
}
.auth-card h2 {
  margin: 0 8px 18px;
  font-size: 20px;
  letter-spacing: 2px;
}
.auth-card :deep(.van-cell-group--inset) {
  margin: 0;
  border: 1px solid var(--line);
}
.auth-actions {
  margin: 20px 4px 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.auth-actions .van-button--primary {
  height: 46px;
  font-size: 16px;
  letter-spacing: 8px;
  font-weight: 700;
  box-shadow: 0 10px 24px -10px rgba(217, 138, 36, 0.7);
}
.register-btn {
  height: 44px;
  border: 1px dashed var(--amber);
  color: var(--amber-deep);
  background: #fbf3df;
}
.register-btn b {
  margin-left: 4px;
}
.captcha-img {
  height: 38px;
  border-radius: 8px;
  border: 1px solid var(--line);
  cursor: pointer;
  display: block;
}
.auth-foot {
  margin-top: 26px;
}
.auth-foot a {
  color: #8d7c5e;
  font-size: 13px;
  letter-spacing: 1px;
  text-decoration: none;
  border-bottom: 1px solid rgba(141, 124, 94, 0.4);
  padding-bottom: 2px;
}
</style>