<template>
  <el-container class="admin-layout">
    <el-aside :width="sidebarWidth" class="admin-aside">
      <div class="brand" :class="{ 'is-collapsed': collapsed }">
        <el-icon :size="26"><Location /></el-icon>
        <span v-if="!collapsed" class="brand-name">景区客流管理</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="collapsed"
        :collapse-transition="false"
        router
        class="admin-menu"
      >
        <el-menu-item index="/admin/board">
          <el-icon><Odometer /></el-icon>
          <template #title>实时看板</template>
        </el-menu-item>
        <el-menu-item index="/admin/areas">
          <el-icon><MapLocation /></el-icon>
          <template #title>区域管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/warnings">
          <el-icon><Bell /></el-icon>
          <template #title>预警管理</template>
        </el-menu-item>
        <el-menu-item index="/admin/stats">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据统计</template>
        </el-menu-item>
      </el-menu>

      <div v-if="!collapsed" class="aside-footer">Web 应用开发 · 管理后台</div>
    </el-aside>

    <el-container class="admin-body">
      <el-header class="admin-header" height="60px">
        <div class="header-left">
          <el-button text circle class="collapse-btn" @click="collapsed = !collapsed">
            <el-icon :size="20"><component :is="collapseIcon" /></el-icon>
          </el-button>
          <div class="page-title">
            <span class="page-title-main">{{ pageTitle }}</span>
            <span class="page-title-sub">{{ pageSubtitle }}</span>
          </div>
        </div>

        <div class="header-right">
          <el-tag type="danger" effect="light" round>管理员</el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-trigger">
              <el-avatar :size="30" class="user-avatar">{{ avatarText }}</el-avatar>
              <span class="user-name">{{ auth.user?.username || '管理员' }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="front">返回游客看板</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowDown,
  Bell,
  DataAnalysis,
  Expand,
  Fold,
  Location,
  MapLocation,
  Odometer
} from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const collapsed = ref(false)

const sidebarWidth = computed(() => (collapsed.value ? '64px' : '220px'))
const collapseIcon = computed(() => (collapsed.value ? Expand : Fold))
const activeMenu = computed(() => route.path)

const pageTitle = computed(() => route.meta.title || '管理后台')

const pageSubtitle = computed(() => {
  const map = {
    AdminBoard: '实时查看各区域客流与未处理预警',
    AdminAreas: '维护区域信息和拥挤 / 超载阈值',
    AdminWarnings: '筛选并处理历史预警记录',
    AdminStats: '查看客流趋势与区域人数排行'
  }
  return map[route.name] || '景区客流管理后台'
})

const avatarText = computed(() => {
  const name = auth.user?.username || '管理员'
  return name.slice(0, 1).toUpperCase()
})

async function handleCommand(command) {
  if (command === 'front') {
    router.push('/dashboard')
    return
  }
  if (command === 'logout') {
    try {
      await auth.logout()
      ElMessage.success('已退出登录')
    } catch (e) {
      // 请求拦截器已提示错误；Pinia 的 logout 会在 finally 中清理本地登录态
    } finally {
      router.push('/login')
    }
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  background: var(--scenic-bg);
}

.admin-aside {
  position: relative;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-right: 1px solid var(--scenic-border);
  transition: width 0.2s ease;
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 60px;
  padding: 0 18px;
  color: var(--scenic-primary);
  border-bottom: 1px solid var(--scenic-border);
  white-space: nowrap;
  flex-shrink: 0;
}

.brand.is-collapsed {
  justify-content: center;
  padding: 0;
}

.brand-name {
  font-size: 16px;
  font-weight: 700;
  color: var(--scenic-text);
}

.admin-menu {
  flex: 1;
  border-right: none;
  padding: 8px 0;
}

.admin-menu :deep(.el-menu-item) {
  height: 46px;
  margin: 4px 8px;
  border-radius: 8px;
}

.admin-menu :deep(.el-menu-item.is-active) {
  background: #ecf5ff;
  color: var(--scenic-primary);
  font-weight: 600;
}

.admin-menu :deep(.el-menu-item:hover) {
  background: #f5f7fa;
}

.admin-menu :deep(.el-menu--collapse .el-menu-item) {
  margin: 4px;
  justify-content: center;
  padding: 0 !important;
}

.aside-footer {
  padding: 14px 12px;
  text-align: center;
  font-size: 12px;
  color: #c0c4cc;
  border-top: 1px solid var(--scenic-border);
  white-space: nowrap;
}

.admin-body {
  min-width: 0;
  height: 100vh;
}

.admin-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 0 20px;
  background: #fff;
  border-bottom: 1px solid var(--scenic-border);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.collapse-btn {
  flex-shrink: 0;
}

.page-title {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.page-title-main {
  font-size: 16px;
  font-weight: 600;
  color: var(--scenic-text);
  line-height: 1.3;
}

.page-title-sub {
  font-size: 12px;
  color: var(--scenic-text-secondary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 14px;
  flex-shrink: 0;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: var(--scenic-text);
  outline: none;
}

.user-avatar {
  background: var(--scenic-primary);
  color: #fff;
  font-size: 13px;
}

.user-name {
  font-size: 14px;
}

.admin-main {
  padding: 0;
  overflow: auto;
  background: var(--scenic-bg);
}

@media (max-width: 768px) {
  .page-title-sub {
    display: none;
  }

  .user-name {
    display: none;
  }

  .admin-header {
    padding: 0 12px;
  }
}
</style>
