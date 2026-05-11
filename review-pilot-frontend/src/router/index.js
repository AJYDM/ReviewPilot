import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import Login from '../views/Login.vue'
import MainLayout from '../layouts/MainLayout.vue'
import Dashboard from '../views/Dashboard.vue'
import ReviewAnalyze from '../views/ReviewAnalyze.vue'
import ReplyGenerate from '../views/ReplyGenerate.vue'
import History from '../views/History.vue'
import Analytics from '../views/Analytics.vue'
import Templates from '../views/Templates.vue'
import AdminOverview from '../views/admin/AdminOverview.vue'
import AdminUsers from '../views/admin/AdminUsers.vue'
import AdminReviews from '../views/admin/AdminReviews.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/dashboard' },
    { path: '/login', component: Login },
    {
      path: '/',
      component: MainLayout,
      children: [
        { path: 'dashboard', component: Dashboard, meta: { title: '首页仪表盘' } },
        { path: 'review/analyze', component: ReviewAnalyze, meta: { title: '差评分析' } },
        { path: 'reply/generate', component: ReplyGenerate, meta: { title: 'AI回复生成' } },
        { path: 'history', component: History, meta: { title: '历史记录' } },
        { path: 'analytics', component: Analytics, meta: { title: '数据分析' } },
        { path: 'templates', component: Templates, meta: { title: '收藏模板' } },
        { path: 'admin/overview', component: AdminOverview, meta: { title: '平台总览', admin: true } },
        { path: 'admin/users', component: AdminUsers, meta: { title: '用户管理', admin: true } },
        { path: 'admin/reviews', component: AdminReviews, meta: { title: '差评审核', admin: true } }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.path !== '/login' && !auth.token) {
    return '/login'
  }
  if (to.path === '/login' && auth.token) {
    return '/dashboard'
  }
  if (to.meta.admin && auth.user?.role !== 'ADMIN') {
    return '/dashboard'
  }
})

export default router
