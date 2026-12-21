<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-banner">
        <div class="banner-logo">
          <el-icon :size="38"><Location /></el-icon>
        </div>
        <h2>景区游客量<br />智慧管理系统</h2>
        <p>实时掌握各区域拥挤态势，让游览更从容。</p>
        <ul class="banner-points">
          <li>3 秒自动刷新区域拥挤度</li>
          <li>拥挤 / 超载多级预警提示</li>
          <li>管理员一站式区域与预警管理</li>
        </ul>
      </div>

      <div class="login-form-wrap">
        <h3>欢迎登录</h3>
        <p class="form-subtitle">请使用演示账号或管理员分配的账号登录</p>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @keyup.enter="handleSubmit"
        >
          <el-form-item label="账号" prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入账号"
              size="large"
              :prefix-icon="User"
              clearable
            />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-button
            type="primary"
            size="large"
            class="login-btn"
            :loading="submitting"
            @click="handleSubmit"
          >
            登 录
          </el-button>
        </el-form>

        <el-divider>演示账号快捷填充</el-divider>

        <div class="demo-accounts">
          <el-button plain @click="fillDemo('admin', 'admin123')">管理员 admin</el-button>
          <el-button plain @click="fillDemo('tourist', 'tourist123')">游客 tourist</el-button>
        </div>

        <div class="back-link">
          <router-link to="/dashboard">先以游客身份浏览看板 →</router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const formRef = ref(null)
const submitting = ref(false)
const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
  ]
}

function fillDemo(username, password) {
  form.username = username
  form.password = password
  formRef.value?.clearValidate()
}

function redirectByRole(user) {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  if (redirect) {
    router.replace(redirect)
    return
  }
  router.replace(user.role === 'ADMIN' ? '/admin/board' : '/dashboard')
}

async function handleSubmit() {
  if (submitting.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  submitting.value = true
  try {
    const user = await auth.login(form)
    ElMessage.success(`欢迎回来，${user.username}`)
    redirectByRole(user)
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (auth.isLoggedIn) {
    redirectByRole(auth.user)
  }
})
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
  background: linear-gradient(135deg, #eef4ff 0%, #f7fbff 45%, #e9f7ef 100%);
}

.login-card {
  width: 100%;
  max-width: 920px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(64, 158, 255, 0.14);
}

.login-banner {
  padding: 48px 40px;
  color: #fff;
  background: linear-gradient(150deg, #409eff 0%, #2f7ede 55%, #1f6fd0 100%);
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.banner-logo {
  width: 64px;
  height: 64px;
  border-radius: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.18);
  margin-bottom: 22px;
}

.login-banner h2 {
  margin: 0 0 12px;
  font-size: 28px;
  line-height: 1.35;
}

.login-banner p {
  margin: 0 0 26px;
  font-size: 14px;
  opacity: 0.9;
}

.banner-points {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 13px;
  opacity: 0.92;
}

.banner-points li::before {
  content: '✓';
  margin-right: 8px;
  font-weight: 700;
}

.login-form-wrap {
  padding: 44px 42px;
}

.login-form-wrap h3 {
  margin: 0 0 6px;
  font-size: 22px;
}

.form-subtitle {
  margin: 0 0 26px;
  font-size: 13px;
  color: var(--scenic-text-secondary);
}

.login-btn {
  width: 100%;
  margin-top: 6px;
}

.demo-accounts {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.demo-accounts .el-button {
  flex: 1;
  margin-left: 0 !important;
}

.back-link {
  margin-top: 22px;
  text-align: center;
  font-size: 13px;
}

.back-link a {
  color: var(--scenic-primary);
}

@media (max-width: 800px) {
  .login-card {
    grid-template-columns: 1fr;
    max-width: 460px;
  }

  .login-banner {
    display: none;
  }

  .login-form-wrap {
    padding: 34px 26px;
  }
}
</style>
