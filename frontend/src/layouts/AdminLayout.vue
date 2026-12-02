<template>
  <el-container class="admin-shell">
    <el-aside width="232px" class="side">
      <div class="brand">
        <LampMark size="30px" />
        <div class="brand-text">
          <b>灯饰安装维修</b>
          <span>管理后台</span>
        </div>
      </div>
      <el-menu router :default-active="$route.path" class="side-menu">
        <el-menu-item index="/admin/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/admin/orders">工单管理</el-menu-item>
        <el-menu-item index="/admin/inventory">配件库存</el-menu-item>
        <el-menu-item index="/admin/workers">师傅管理</el-menu-item>
        <el-menu-item index="/admin/customers">客户管理</el-menu-item>
        <el-menu-item index="/admin/notices">公告管理</el-menu-item>
        <el-menu-item index="/admin/service-types">服务类型</el-menu-item>
        <el-menu-item index="/admin/products">商品管理</el-menu-item>
      </el-menu>
      <div class="side-foot">让每一盏灯，都有人守护</div>
    </el-aside>
    <el-container>
      <el-header class="topbar">
        <span class="page-title">{{ pageTitle }}</span>
        <div class="topbar-right">
          <span class="who">{{ userStore.name }}</span>
          <el-button size="small" round @click="onLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import LampMark from '../components/LampMark.vue'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()

const TITLES = {
  '/admin/dashboard': '数据看板',
  '/admin/orders': '工单管理',
  '/admin/inventory': '配件库存',
  '/admin/workers': '师傅管理',
  '/admin/customers': '客户管理',
  '/admin/notices': '公告管理',
  '/admin/service-types': '服务类型',
  '/admin/products': '商品管理'
}
const pageTitle = computed(() => TITLES[route.path] || '管理后台')

function onLogout() {
  userStore.logout()
  router.push('/admin/login')
}
</script>

<style scoped>
.admin-shell {
  height: 100vh;
}
.side {
  display: flex;
  flex-direction: column;
  background:
    radial-gradient(120% 40% at 50% -10%, #382d1f 0%, #241c13 60%);
  border-right: 1px solid #191309;
}
.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 18px 18px 16px;
  border-bottom: 1px solid rgba(255, 201, 94, 0.12);
}
.brand-text {
  display: flex;
  flex-direction: column;
}
.brand-text b {
  font-family: var(--font-display);
  font-size: 16px;
  letter-spacing: 2px;
  color: #f6ecd8;
}
.brand-text span {
  font-size: 11px;
  letter-spacing: 4px;
  color: var(--amber);
  margin-top: 2px;
}
.side-menu {
  flex: 1;
  border-right: none;
  background: transparent;
  padding: 10px 10px;
  --el-menu-bg-color: transparent;
  --el-menu-text-color: #cbbfa9;
  --el-menu-hover-bg-color: rgba(255, 201, 94, 0.08);
  --el-menu-active-color: var(--glow);
  --el-menu-item-height: 46px;
}
.side-menu :deep(.el-menu-item) {
  border-radius: 10px;
  margin-bottom: 4px;
  letter-spacing: 2px;
}
.side-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(255, 201, 94, 0.16), rgba(255, 201, 94, 0.04));
  font-weight: 700;
  position: relative;
}
.side-menu :deep(.el-menu-item.is-active)::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  width: 3px;
  height: 18px;
  margin-top: -9px;
  border-radius: 2px;
  background: var(--glow);
  box-shadow: 0 0 8px rgba(255, 201, 94, 0.8);
}
.side-foot {
  padding: 16px;
  font-size: 11px;
  letter-spacing: 2px;
  color: #8d7c5e;
  text-align: center;
}
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--card);
  border-bottom: 1px solid var(--line);
}
.page-title {
  font-family: var(--font-display);
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 3px;
  color: var(--text-strong);
}
.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.who {
  color: var(--text);
  font-size: 13px;
}
.who::before {
  content: '';
  display: inline-block;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--success);
  margin-right: 6px;
}
</style>