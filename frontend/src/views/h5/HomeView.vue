<template>
  <div class="home">
    <section class="hero rise-in">
      <div class="hero-lamp"><LampMark size="44px" /></div>
      <p class="hero-greet">{{ greeting }}，</p>
      <h1 class="hero-name">{{ userStore.name || '朋友' }}</h1>
      <span class="hero-role">{{ userStore.role === 'worker' ? '维修师傅' : '尊贵客户' }}</span>
      <p class="hero-slogan">灯有问题，交给我们。</p>
      <van-button
        class="hero-cta"
        block
        @click="$router.push(userStore.role === 'worker' ? '/h5/pool' : '/h5/order/create')"
      >
        {{ userStore.role === 'worker' ? '去接单池抢单' : '立即报修 / 预约安装' }}
      </van-button>
    </section>

    <h3 class="sec-title rise-in" style="animation-delay: 0.1s">常用功能</h3>
    <section class="grid rise-in" style="animation-delay: 0.16s">
      <router-link v-for="m in menus" :key="m.to" :to="m.to" class="grid-item">
        <span class="grid-icon"><van-icon :name="m.icon" /></span>
        <span class="grid-label">{{ m.label }}</span>
        <span class="grid-desc">{{ m.desc }}</span>
      </router-link>
    </section>

    <section class="misc rise-in" style="animation-delay: 0.22s">
      <van-cell-group inset>
        <van-cell title="公告通知" icon="volume-o" is-link to="/h5/notice" />
        <van-cell title="个人信息" icon="user-o" is-link to="/h5/profile" />
        <van-cell title="退出登录" icon="revoke" class="logout-cell" @click="onLogout" />
      </van-cell-group>
    </section>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../../store/user'
import http from '../../api/http'
import LampMark from '../../components/LampMark.vue'

const userStore = useUserStore()
const router = useRouter()

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
})

const menus = computed(() =>
  userStore.role === 'worker'
    ? [
        { to: '/h5/pool', icon: 'todo-list-o', label: '待接单池', desc: '抢单快人一步' },
        { to: '/h5/worker-orders', icon: 'orders-o', label: '我的工单', desc: '签到·报价·完工' },
        { to: '/h5/parts', icon: 'shopping-cart-o', label: '配件领用', desc: '库存查询与申请' },
        { to: '/h5/performance', icon: 'chart-trending-o', label: '我的绩效', desc: '接单量与在岗状态' }
      ]
    : [
        { to: '/h5/order/create', icon: 'edit', label: '提交报修', desc: '安装维修一键预约' },
        { to: '/h5/order', icon: 'orders-o', label: '我的工单', desc: '进度·验收·评价' },
        { to: '/h5/address', icon: 'location-o', label: '地址簿', desc: '常用上门地址' },
        { to: '/h5/notice', icon: 'volume-o', label: '公告通知', desc: '服务动态早知道' }
      ]
)

async function onLogout() {
  try { await http.post('/auth/logout') } catch (e) { /* ignore */ }
  userStore.logout()
  router.push('/h5/login')
}
</script>

<style scoped>
.hero {
  position: relative;
  border-radius: 22px;
  padding: 26px 22px 22px;
  background:
    radial-gradient(140% 90% at 85% -20%, #4d3f2c 0%, #241c13 60%, #191309 100%);
  overflow: hidden;
  box-shadow: 0 18px 40px -18px rgba(36, 28, 19, 0.65);
}
.hero::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image: var(--grain);
  pointer-events: none;
}
.hero-lamp {
  position: absolute;
  right: 20px;
  top: 0;
}
.hero-greet {
  margin: 0;
  color: #b3a488;
  font-size: 13px;
  letter-spacing: 2px;
}
.hero-name {
  margin: 4px 0 0;
  font-size: 28px;
  font-weight: 900;
  letter-spacing: 2px;
  color: #f6ecd8;
  text-shadow: 0 0 26px rgba(255, 201, 94, 0.3);
}
.hero-role {
  display: inline-block;
  margin-top: 10px;
  padding: 3px 12px;
  border-radius: 999px;
  border: 1px solid rgba(255, 201, 94, 0.45);
  color: var(--glow);
  font-size: 12px;
  letter-spacing: 2px;
}
.hero-slogan {
  margin: 16px 0 18px;
  color: #8d7c5e;
  font-size: 12px;
  letter-spacing: 3px;
}
.hero-cta {
  height: 46px;
  border: none;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--glow), var(--amber));
  color: #241c13;
  font-size: 15px;
  font-weight: 700;
  letter-spacing: 2px;
  box-shadow: 0 10px 26px -8px rgba(255, 201, 94, 0.55);
}
.sec-title {
  margin: 24px 4px 12px;
  font-size: 17px;
  letter-spacing: 3px;
}
.sec-title::before {
  content: '';
  display: inline-block;
  width: 4px;
  height: 14px;
  margin-right: 8px;
  border-radius: 2px;
  background: var(--amber);
  vertical-align: -1px;
}
.grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.grid-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  padding: 16px 14px;
  background: var(--card);
  border: 1px solid var(--line);
  border-radius: 16px;
  text-decoration: none;
  box-shadow: var(--shadow-card);
  transition: transform 0.18s ease, box-shadow 0.18s ease;
}
.grid-item:active {
  transform: scale(0.97);
}
.grid-icon {
  width: 38px;
  height: 38px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  background: #fbf3df;
  color: var(--amber-deep);
  font-size: 20px;
  margin-bottom: 4px;
}
.grid-label {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-strong);
}
.grid-desc {
  font-size: 12px;
  color: var(--muted);
}
.misc {
  margin-top: 20px;
}
.misc :deep(.van-cell-group--inset) {
  margin: 0;
  border: 1px solid var(--line);
}
.misc :deep(.van-cell__left-icon) {
  color: var(--amber-deep);
  margin-right: 8px;
}
.logout-cell :deep(.van-cell__title) {
  color: var(--danger);
}
.logout-cell :deep(.van-cell__left-icon) {
  color: var(--danger);
}
</style>