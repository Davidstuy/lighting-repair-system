import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
  { path: '/', redirect: '/h5/login' },
  { path: '/admin/login', component: () => import('../views/admin/LoginView.vue') },
  { path: '/h5/login', component: () => import('../views/h5/LoginView.vue') },
  { path: '/h5/register', component: () => import('../views/h5/RegisterView.vue') },
  {
    path: '/admin',
    component: () => import('../layouts/AdminLayout.vue'),
    meta: { roles: ['admin'] },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('../views/admin/DashboardView.vue') },
      { path: 'orders', component: () => import('../views/admin/OrdersView.vue') },
      { path: 'inventory', component: () => import('../views/admin/InventoryView.vue') },
      { path: 'workers', component: () => import('../views/admin/WorkersView.vue') },
      { path: 'customers', component: () => import('../views/admin/CustomersView.vue') },
      { path: 'notices', component: () => import('../views/admin/NoticesView.vue') },
      { path: 'service-types', component: () => import('../views/admin/ServiceTypesView.vue') },
      { path: 'products', component: () => import('../views/admin/ProductsView.vue') }
    ]
  },
  {
    path: '/h5',
    component: () => import('../layouts/H5Layout.vue'),
    meta: { roles: ['customer', 'worker'] },
    children: [
      { path: '', redirect: '/h5/home' },
      { path: 'home', component: () => import('../views/h5/HomeView.vue') },
      { path: 'order/create', component: () => import('../views/h5/RepairView.vue') },
      { path: 'order', component: () => import('../views/h5/MyOrdersView.vue') },
      { path: 'pool', component: () => import('../views/h5/PoolView.vue') },
      { path: 'worker-orders', component: () => import('../views/h5/WorkerOrdersView.vue') },
      { path: 'parts', component: () => import('../views/h5/PartsView.vue') },
      { path: 'performance', component: () => import('../views/h5/PerformanceView.vue') },
      { path: 'address', component: () => import('../views/h5/AddressView.vue') },
      { path: 'profile', component: () => import('../views/h5/ProfileView.vue') },
      { path: 'notice', component: () => import('../views/h5/NoticeView.vue') }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to) => {
  const store = useUserStore()
  const entry = to.path.startsWith('/h5') ? 'h5' : to.path.startsWith('/admin') ? 'admin' : null
  if (!entry) return true
  const roleAtEntry = entry === 'admin' ? store.role === 'admin' : store.role === 'customer' || store.role === 'worker'
  const needAuth = to.path !== '/h5/register' && !to.path.endsWith('/login')
  if (needAuth && !store.token) return entry === 'admin' ? '/admin/login' : '/h5/login'
  if (needAuth && !roleAtEntry) return entry === 'admin' ? '/admin/login' : '/h5/login'
  if (to.path.endsWith('/login') && store.token) {
    return entry === 'admin' ? '/admin/dashboard' : '/h5/home'
  }
  return true
})

export default router
