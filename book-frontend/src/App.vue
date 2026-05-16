<template>
  <!-- 登录页直接渲染 -->
  <template v-if="isLoginPage">
    <router-view />
  </template>

  <!-- 主布局 -->
  <el-container v-else class="layout">
    <el-aside class="aside" width="220px">
      <div class="logo">
        <el-icon :size="24"><Reading /></el-icon>
        <span>图书管理系统</span>
      </div>
      <el-menu :default-active="activeMenu" router class="side-menu">
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/books">
          <el-icon><Notebook /></el-icon>
          <span>图书管理</span>
        </el-menu-item>
        <el-menu-item index="/categories">
          <el-icon><FolderOpened /></el-icon>
          <span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/borrows">
          <el-icon><Tickets /></el-icon>
          <span>借阅管理</span>
        </el-menu-item>
        <el-menu-item index="/audit">
          <el-icon><Picture /></el-icon>
          <span>封面审核</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container class="main-container">
      <el-header class="top-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="pageTitle">{{ pageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <span class="user-name">
            <el-icon><User /></el-icon>{{ nickname }}
          </span>
          <el-button type="danger" text size="small" @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const isLoginPage = computed(() => route.path === '/login')
const nickname = computed(() => localStorage.getItem('nickname') || '用户')

const pageTitle = computed(() => {
  const map = {
    '/dashboard': '仪表盘',
    '/books': '图书管理',
    '/categories': '分类管理',
    '/borrows': '借阅管理',
    '/audit': '封面审核'
  }
  return map[route.path] || ''
})

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/books')) return '/books'
  return path
})

const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('nickname')
  router.push('/login')
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background: #f0f2f5;
}

.layout {
  min-height: 100vh;
}

/* 侧边栏 */
.aside {
  background: linear-gradient(180deg, #1a1a2e 0%, #16213e 100%) !important;
  color: #fff;
  overflow: hidden;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  box-shadow: 2px 0 12px rgba(0,0,0,0.1);
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  border-bottom: 1px solid rgba(255,255,255,0.08);
  letter-spacing: 0.5px;
}

.side-menu {
  border-right: none !important;
  background: transparent !important;
  margin-top: 8px;
}

.side-menu .el-menu-item {
  color: rgba(255,255,255,0.65) !important;
  margin: 4px 12px;
  border-radius: 8px;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
  transition: all 0.2s;
}

.side-menu .el-menu-item:hover {
  color: #fff !important;
  background: rgba(255,255,255,0.08) !important;
}

.side-menu .el-menu-item.is-active {
  color: #fff !important;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}

.side-menu .el-menu-item .el-icon {
  margin-right: 8px;
  font-size: 18px;
}

/* 主容器 */
.main-container {
  margin-left: 220px;
  background: #f0f2f5;
}

.top-header {
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 28px;
  height: 56px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-left .el-breadcrumb {
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-name {
  font-size: 13px;
  color: #666;
  display: flex;
  align-items: center;
  gap: 4px;
}

.main-content {
  padding: 24px;
  min-height: calc(100vh - 56px);
}
</style>
