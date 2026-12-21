<template>
  <div class="admin-page page-container">
    <div class="page-head">
      <div>
        <h2 class="page-title">实时看板</h2>
        <p class="page-subtitle">
          每 3 秒自动刷新区域人数与未处理预警<span v-if="lastUpdated"> · 最近更新 {{ lastUpdated }}</span>
        </p>
      </div>
      <div class="head-actions">
        <el-tag type="success" effect="light" round>自动刷新中</el-tag>
        <el-button :loading="refreshing" @click="refreshAll(false)">立即刷新</el-button>
      </div>
    </div>

    <section class="stat-grid">
      <StatCard title="监测区域" :value="areas.length" suffix="个" icon="MapLocation" color="#409eff" />
      <StatCard title="当前在园总人数" :value="formatNumber(totalCount)" suffix="人" icon="User" color="#67c23a" />
      <StatCard title="拥挤区域" :value="crowdedCount" suffix="个" icon="Warning" color="#e6a23c" />
      <StatCard title="超载区域" :value="overloadCount" suffix="个" icon="WarningFilled" color="#f56c6c" />
    </section>

    <section class="panel-grid">
      <el-card class="panel" shadow="never">
        <template #header>
          <div class="panel-head">
            <span>模拟人数上报</span>
            <span class="panel-hint">用于现场演示客流变化</span>
          </div>
        </template>

        <el-form
          ref="reportFormRef"
          :model="reportForm"
          :rules="reportRules"
          label-width="88px"
        >
          <el-form-item label="选择区域" prop="areaId">
            <el-select
              v-model="reportForm.areaId"
              placeholder="请选择区域"
              filterable
              class="full-width"
            >
              <el-option
                v-for="area in areas"
                :key="area.id"
                :label="area.name"
                :value="area.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="变动类型" prop="type">
            <el-radio-group v-model="reportForm.type">
              <el-radio-button label="IN">进入</el-radio-button>
              <el-radio-button label="OUT">离开</el-radio-button>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="人数" prop="delta">
            <el-input-number
              v-model="reportForm.delta"
              :min="1"
              :max="99999"
              controls-position="right"
              class="full-width"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="reporting" @click="submitReport">提交上报</el-button>
            <el-button @click="resetReportForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="panel" shadow="never">
        <template #header>
          <div class="panel-head">
            <span>未处理预警</span>
            <el-tag type="danger" effect="light" round>{{ pendingWarnings.length }} 条</el-tag>
          </div>
        </template>

        <div v-if="!pendingWarnings.length" class="empty-wrap">
          <el-empty description="当前没有未处理预警" :image-size="60" />
        </div>
        <ul v-else class="warning-list">
          <li
            v-for="warning in pendingWarnings"
            :key="warning.id"
            class="warning-item"
          >
            <div class="warning-main">
              <LevelTag :level="warning.level" size="small" />
              <span class="warning-area">{{ areaName(warning) }}</span>
            </div>
            <div class="warning-meta">
              <span>当前 {{ formatNumber(warning.currentCount) }} 人</span>
              <span>阈值 {{ formatNumber(warning.thresholdValue) }} 人</span>
              <span>{{ formatDateTime(warning.createTime) }}</span>
            </div>
          </li>
        </ul>
      </el-card>
    </section>

    <section class="area-section">
      <div class="section-head">
        <h3>区域实时状态</h3>
        <el-button text type="primary" @click="router.push('/admin/areas')">管理区域 →</el-button>
      </div>

      <el-skeleton v-if="loading && !areas.length" :rows="5" animated />
      <el-empty v-else-if="!areas.length" description="暂无区域数据" />
      <div v-else class="area-grid">
        <AreaCard v-for="area in areas" :key="area.id" :area="area" />
      </div>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import AreaCard from '@/components/AreaCard.vue'
import LevelTag from '@/components/LevelTag.vue'
import StatCard from '@/components/StatCard.vue'
import { areaApi } from '@/api/area'
import { flowApi } from '@/api/flow'
import { warningApi } from '@/api/warning'
import { formatDateTime, formatNumber, getLevelMeta } from '@/utils/format'

const POLL_INTERVAL = 3000

const router = useRouter()

const areas = ref([])
const pendingWarnings = ref([])
const loading = ref(false)
const refreshing = ref(false)
const reporting = ref(false)
const lastUpdated = ref('')
const reportFormRef = ref(null)

const reportForm = reactive({
  areaId: null,
  type: 'IN',
  delta: 10
})

const reportRules = {
  areaId: [{ required: true, message: '请选择区域', trigger: 'change' }],
  type: [{ required: true, message: '请选择变动类型', trigger: 'change' }],
  delta: [
    { required: true, message: '请输入上报人数', trigger: 'change' },
    { type: 'number', min: 1, message: '人数必须为正整数', trigger: 'change' }
  ]
}

const totalCount = computed(() =>
  areas.value.reduce((sum, item) => sum + (Number(item.currentCount) || 0), 0)
)

const crowdedCount = computed(() => areas.value.filter((item) => item.level === 'CROWDED').length)

const overloadCount = computed(() => areas.value.filter((item) => item.level === 'OVERLOAD').length)

let pollTimer = null
let polling = false
let initialized = false
const knownWarningIds = new Set()

function normalizePage(data) {
  if (Array.isArray(data)) {
    return { records: data, total: data.length }
  }
  return {
    records: Array.isArray(data?.records)
      ? data.records
      : Array.isArray(data?.list)
        ? data.list
        : [],
    total: Number(data?.total) || 0
  }
}

function areaName(warning) {
  if (warning.areaName) return warning.areaName
  const target = areas.value.find((item) => String(item.id) === String(warning.areaId))
  return target?.name || `区域 #${warning.areaId ?? '-'}`
}

function notifyWarning(warning) {
  const meta = getLevelMeta(warning.level)
  const typeMap = { success: 'info', warning: 'warning', danger: 'error' }
  ElNotification({
    title: `${meta.label}预警 · ${areaName(warning)}`,
    message: `当前 ${formatNumber(warning.currentCount)} 人，超过${meta.label}阈值 ${formatNumber(warning.thresholdValue)} 人`,
    type: typeMap[meta.type] || 'info',
    duration: 5000
  })
}

async function fetchAreas() {
  try {
    const data = await areaApi.realtime()
    areas.value = Array.isArray(data) ? data : []
    lastUpdated.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
  } catch (e) {
    // 轮询失败时保留上一次数据，错误提示由请求拦截器统一处理
  }
}

async function fetchWarnings() {
  try {
    const data = await warningApi.page({ page: 1, size: 50, handled: 0 })
    const records = normalizePage(data).records.filter((item) => Number(item.handled) === 0)
    pendingWarnings.value = records

    if (!initialized) {
      // 首屏只记录已有预警，避免进入页面时集中弹出历史通知
      records.forEach((item) => knownWarningIds.add(item.id))
      initialized = true
      return
    }

    // 只对首次出现的新预警弹窗，同一预警不在后续轮询中重复提醒
    const freshWarnings = records.filter((item) => !knownWarningIds.has(item.id))
    freshWarnings.forEach((item) => knownWarningIds.add(item.id))
    freshWarnings.forEach((item) => notifyWarning(item))
  } catch (e) {
    // 轮询失败时保留上一次数据，错误提示由请求拦截器统一处理
  }
}

async function refreshAll(silent = true) {
  if (polling) return
  polling = true
  if (!silent) {
    loading.value = !areas.value.length
    refreshing.value = true
  }
  try {
    await Promise.all([fetchAreas(), fetchWarnings()])
  } finally {
    polling = false
    loading.value = false
    refreshing.value = false
  }
}

async function submitReport() {
  try {
    await reportFormRef.value.validate()
  } catch (e) {
    return
  }

  reporting.value = true
  try {
    await flowApi.report({
      areaId: reportForm.areaId,
      type: reportForm.type,
      delta: reportForm.delta
    })
    ElMessage.success('人数上报成功')
    await refreshAll(true)
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  } finally {
    reporting.value = false
  }
}

function resetReportForm() {
  reportFormRef.value?.resetFields()
}

onMounted(() => {
  refreshAll(false)
  pollTimer = setInterval(() => refreshAll(true), POLL_INTERVAL)
})

onUnmounted(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
})
</script>

<style scoped>
.admin-page {
  max-width: 1360px;
}

.page-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.page-title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 600;
}

.page-subtitle {
  margin: 0;
  font-size: 13px;
  color: var(--scenic-text-secondary);
}

.head-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.panel-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.panel {
  border: 1px solid var(--scenic-border);
  border-radius: var(--scenic-radius);
}

.panel :deep(.el-card__header) {
  padding: 16px 20px;
}

.panel :deep(.el-card__body) {
  padding: 18px 20px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 15px;
  font-weight: 600;
}

.panel-hint {
  font-size: 12px;
  font-weight: 400;
  color: var(--scenic-text-secondary);
}

.full-width {
  width: 100%;
}

.empty-wrap {
  padding: 12px 0;
}

.warning-list {
  list-style: none;
  margin: 0;
  padding: 0;
  max-height: 300px;
  overflow: auto;
}

.warning-item {
  padding: 12px 0;
  border-bottom: 1px dashed var(--scenic-border);
}

.warning-item:last-child {
  border-bottom: none;
}

.warning-main {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.warning-area {
  font-size: 14px;
  font-weight: 600;
}

.warning-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 14px;
  font-size: 12px;
  color: var(--scenic-text-secondary);
}

.area-section {
  margin-top: 8px;
}

.section-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.section-head h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.area-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 860px) {
  .panel-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
