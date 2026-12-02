<template>
  <div class="h5-wrap">
    <div class="h5-main"><router-view /></div>
    <van-tabbar :model-value="activeName" safe-area-inset-bottom>
      <van-tabbar-item name="home" icon="wap-home-o" to="/h5/home">首页</van-tabbar-item>
      <template v-if="userStore.role === 'worker'">
        <van-tabbar-item name="pool" icon="todo-list-o" to="/h5/pool">接单池</van-tabbar-item>
        <van-tabbar-item name="worker-orders" icon="orders-o" to="/h5/worker-orders">工单</van-tabbar-item>
      </template>
      <van-tabbar-item v-else name="order" icon="orders-o" to="/h5/order">工单</van-tabbar-item>
      <van-tabbar-item name="profile" icon="user-o" to="/h5/profile">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const route = useRoute()

const activeName = computed(() => {
  const p = route.path
  if (p.startsWith('/h5/pool')) return 'pool'
  if (p.startsWith('/h5/worker-orders')) return 'worker-orders'
  if (p.startsWith('/h5/order')) return 'order'
  if (p.startsWith('/h5/profile')) return 'profile'
  return 'home'
})
</script>

<style scoped>
.h5-wrap {
  max-width: 480px;
  margin: 0 auto;
  min-height: 100vh;
  background:
    linear-gradient(rgba(246, 241, 230, 0.94), rgba(246, 241, 230, 0.94)),
    var(--grain);
  box-shadow: 0 0 60px rgba(36, 28, 19, 0.12);
}
.h5-main {
  padding: 12px 12px 72px;
}
.h5-wrap :deep(.van-tabbar) {
  max-width: 480px;
  left: 50%;
  transform: translateX(-50%);
  border-top: 1px solid var(--line);
  box-shadow: 0 -6px 20px -12px rgba(36, 28, 19, 0.25);
}
.h5-wrap :deep(.van-tabbar-item--active) {
  font-weight: 700;
}
</style>