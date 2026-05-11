<template>
  <el-container class="layout">
    <el-aside class="aside" width="244px">
      <div class="brand">
        <div class="brand-mark">AI</div>
        <div>
          <div class="brand-name">ReviewPilot</div>
          <div class="brand-desc">差评转化助手</div>
        </div>
      </div>
      <el-menu :default-active="$route.path" router class="menu">
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>首页仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/review/analyze">
          <el-icon><Search /></el-icon>
          <span>差评分析</span>
        </el-menu-item>
        <el-menu-item index="/reply/generate">
          <el-icon><ChatDotRound /></el-icon>
          <span>AI回复生成</span>
        </el-menu-item>
        <el-menu-item index="/history">
          <el-icon><Clock /></el-icon>
          <span>历史记录</span>
        </el-menu-item>
        <el-menu-item index="/analytics">
          <el-icon><PieChart /></el-icon>
          <span>数据分析</span>
        </el-menu-item>
        <el-menu-item index="/templates">
          <el-icon><Collection /></el-icon>
          <span>收藏模板</span>
        </el-menu-item>
        <template v-if="isAdmin">
          <el-menu-item index="/admin/overview">
            <el-icon><TrendCharts /></el-icon>
            <span>平台总览</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/reviews">
            <el-icon><Tickets /></el-icon>
            <span>差评审核</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div>
          <strong>{{ $route.meta.title || 'AI 电商差评转化助手' }}</strong>
          <span class="header-sub">AI 工作流 · 数据可视化 · 前后端分离</span>
        </div>
        <el-dropdown @command="handleCommand">
          <el-button text>
            <el-icon><User /></el-icon>
            {{ auth.user?.nickname || auth.user?.username || '商家用户' }}
            <el-tag v-if="isAdmin" size="small" class="role-tag">ADMIN</el-tag>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const auth = useAuthStore()
const isAdmin = computed(() => auth.user?.role === 'ADMIN')

function handleCommand(command) {
  if (command === 'logout') {
    auth.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.aside {
  background: #ffffff;
  border-right: 1px solid #e7eaf0;
}

.brand {
  height: 72px;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 0 18px;
}

.brand-mark {
  width: 38px;
  height: 38px;
  border-radius: 8px;
  background: #1d4ed8;
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 800;
}

.brand-name {
  font-size: 17px;
  font-weight: 800;
}

.brand-desc {
  margin-top: 2px;
  color: #718096;
  font-size: 12px;
}

.menu {
  border-right: 0;
}

.header {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid #e7eaf0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-sub {
  margin-left: 12px;
  color: #718096;
  font-weight: 400;
}

.role-tag {
  margin-left: 8px;
}

.main {
  background: #f6f7fb;
  padding: 22px;
}

@media (max-width: 820px) {
  .aside {
    width: 72px !important;
  }

  .brand div:not(.brand-mark),
  .menu span,
  .header-sub {
    display: none;
  }
}
</style>
