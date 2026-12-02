<template>
  <div class="lamp-scene h5-auth">
    <div class="auth-lamp"><LampMark size="64px" /></div>

    <header class="auth-brand rise-in">
      <h1>客户注册</h1>
      <p>注册后即可提交报修与预约安装</p>
    </header>

    <section class="auth-card rise-in" style="animation-delay: 0.12s">
      <van-form @submit="onSubmit">
        <van-cell-group inset>
          <van-field
            v-model="form.name"
            label="姓名"
            placeholder="真实姓名"
            :rules="[{ required: true, message: '请输入姓名' }]"
          />
          <van-field
            v-model="form.phone"
            label="手机号"
            placeholder="请输入手机号"
            :rules="[{ pattern: /^1\d{10}$/, message: '手机号格式错误' }]"
          />
          <van-field
            v-model="form.password"
            type="password"
            label="密码"
            placeholder="6-20位"
            :rules="[{ validator: v => v && v.length >= 6 && v.length <= 20, message: '密码长度6-20位' }]"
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
          <van-button block type="primary" native-type="submit" :loading="loading">注 册</van-button>
          <van-button block class="login-btn" @click="$router.push('/h5/login')">
            已有账号？<b>返回登录</b>
          </van-button>
        </div>
      </van-form>
    </section>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import http from '../../api/http'
import LampMark from '../../components/LampMark.vue'

const router = useRouter()
const loading = ref(false)
const captchaImage = ref('')
const form = reactive({ name: '', phone: '', password: '', captchaId: '', captchaCode: '' })

async function loadCaptcha() {
  const data = await http.get('/auth/captcha')
  form.captchaId = data.captchaId
  captchaImage.value = data.imageBase64
}
loadCaptcha()

async function onSubmit() {
  loading.value = true
  try {
    await http.post('/auth/register', form)
    showToast('注册成功，请登录')
    router.push('/h5/login')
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
  height: 128px;
  display: flex;
  align-items: flex-start;
}
.auth-brand {
  text-align: center;
  margin-bottom: 24px;
}
.auth-brand h1 {
  margin: 0;
  font-size: 26px;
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
  padding: 24px 18px 22px;
  box-shadow: 0 24px 60px -20px rgba(0, 0, 0, 0.6), 0 0 0 1px rgba(255, 201, 94, 0.12);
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
.login-btn {
  height: 44px;
  border: 1px dashed var(--amber);
  color: var(--amber-deep);
  background: #fbf3df;
}
.login-btn b {
  margin-left: 4px;
}
.captcha-img {
  height: 38px;
  border-radius: 8px;
  border: 1px solid var(--line);
  cursor: pointer;
  display: block;
}
</style>