<template>
  <div class="public-layout">
    <header class="public-header">
      <div class="header-inner">
        <div class="brand" @click="router.push('/dashboard')">
          <el-icon :size="26"><Location /></el-icon>
          <div class="brand-text">
            <h1>景区游客量智慧管理系统</h1>
            <span>游客拥挤度实时看板</span>
          </div>
        </div>

        <nav class="header-nav">
          <router-link to="/dashboard" class="nav-item" active-class="is-active">实时看板</router-link>
          <router-link v-if="auth.isAdmin" to="/admin/board" class="nav-item">管理后台</router-link>
        </nav>

        <div class="header-actions">
          <template v-if="auth.isLoggedIn">
            <el-tag :type="auth.isAdmin ? 'danger' : 'success'" effect="light" round>
              {{ auth.isAdmin ? '管理员' : '游客' }}
            </el-tag>
            <el-dropdown @command="handleCommand">
              <span class="user-trigger">
                <el-icon><UserFilled /></el-icon>
                {{ auth.user?.username }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="auth.isAdmin" command="admin">管理后台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <el-button v-else type="primary" round @click="router.push('/login')">登录</el-button>
        </div>
      </div>
    </header>

    <main class="public-main">
      <router-view />
    </main>

    <footer class="public-footer">
      景区游客量智慧管理系统 · Web 应用开发课程项目
    </footer>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

async function handleCommand(command) {
  if (command === 'admin') {
    router.push('/admin/board')
    return
  }
  if (command === 'logout') {
    try {
      await auth.logout()
      ElMessage.success('已退出登录')
      router.push('/login')
    } catch (e) {
      // 请求拦截器已提示错误信息
    }
  }
}
</script>

<style scoped>
.public-layout {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.public-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(8px);
  border-bottom: 1px solid var(--scenic-border);
}

.header-inner {
  max-width: 1280px;
  margin: 0 auto;
  padding: 0 20px;
  height: 64px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: var(--scenic-primary);
  flex-shrink: 0;
}

.brand-text h1 {
  margin: 0;
  font-size: 17px;
  color: var(--scenic-text);
  line-height: 1.2;
}

.brand-text span {
  font-size: 12px;
  color: var(--scenic-text-secondary);
}

.header-nav {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-left: 12px;
  flex: 1;
}

.nav-item {
  padding: 8px 14px;
  border-radius: 8px;
  font-size: 14px;
  color: var(--scenic-text);
  transition: background-color 0.2s ease;
}

.nav-item:hover {
  background: #f0f2f5;
}

.nav-item.is-active {
  background: #ecf5ff;
  color: var(--scenic-primary);
  font-weight: 600;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  font-size: 14px;
  color: var(--scenic-text);
  outline: none;
}

.public-main {
  flex: 1;
}

.public-footer {
  padding: 18px 20px;
  text-align: center;
  font-size: 12px;
  color: var(--scenic-text-secondary);
  border-top: 1px solid var(--scenic-border);
  background: #fff;
}

@media (max-width: 768px) {
  .header-inner {
    gap: 10px;
    padding: 0 12px;
  }

  .brand-text span {
    display: none;
  }

  .brand-text h1 {
    font-size: 14px;
  }

  .header-nav {
    margin-left: 0;
  }

  .nav-item {
    padding: 8px;
    font-size: 13px;
  }
}
</style>
