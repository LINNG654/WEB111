<template>
  <div class="dashboard page-container">
    <section class="dashboard-head">
      <div>
        <h2 class="dashboard-title">景区实时拥挤度</h2>
        <p class="dashboard-subtitle">
          数据每 3 秒自动刷新<span v-if="lastUpdated"> · 最近更新 {{ lastUpdated }}</span>
        </p>
      </div>
      <div class="dashboard-legend">
        <LevelTag level="NORMAL" />
        <LevelTag level="CROWDED" />
        <LevelTag level="OVERLOAD" />
      </div>
    </section>

    <section class="stat-grid">
      <StatCard title="监测区域" :value="areas.length" suffix="个" icon="MapLocation" color="#409eff" />
      <StatCard title="当前在园总人数" :value="formatNumber(totalCount)" suffix="人" icon="User" color="#67c23a" />
      <StatCard title="拥挤区域" :value="crowdedCount" suffix="个" icon="Warning" color="#e6a23c" />
      <StatCard title="超载区域" :value="overloadCount" suffix="个" icon="WarningFilled" color="#f56c6c" />
    </section>

    <section v-if="loading && !areas.length" class="state-wrap">
      <el-skeleton :rows="6" animated />
    </section>

    <section v-else-if="!areas.length" class="state-wrap">
      <el-empty description="暂无区域数据，请稍后再试">
        <el-button type="primary" @click="fetchAreas()">重新加载</el-button>
      </el-empty>
    </section>

    <section v-else class="area-grid">
      <AreaCard v-for="area in areas" :key="area.id" :area="area" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElNotification } from 'element-plus'
import AreaCard from '@/components/AreaCard.vue'
import LevelTag from '@/components/LevelTag.vue'
import StatCard from '@/components/StatCard.vue'
import { areaApi } from '@/api/area'
import { formatNumber, getLevelMeta } from '@/utils/format'

const POLL_INTERVAL = 3000

const areas = ref([])
const loading = ref(false)
const lastUpdated = ref('')
const levelMap = ref({})
let pollTimer = null
let initialized = false

const totalCount = computed(() =>
  areas.value.reduce((sum, item) => sum + (Number(item.currentCount) || 0), 0)
)

const crowdedCount = computed(() => areas.value.filter((item) => item.level === 'CROWDED').length)

const overloadCount = computed(() => areas.value.filter((item) => item.level === 'OVERLOAD').length)

function notifyLevelChange(area, oldLevel, newLevel) {
  const oldMeta = getLevelMeta(oldLevel)
  const newMeta = getLevelMeta(newLevel)
  ElNotification({
    title: '区域拥挤等级变化',
    message: `${area.name}：${oldMeta.label} → ${newMeta.label}`,
    type: newMeta.type === 'success' ? 'info' : newMeta.type,
    duration: 4000
  })
}

async function fetchAreas(silent = false) {
  if (!silent) loading.value = true
  try {
    const data = await areaApi.realtime()
    const list = Array.isArray(data) ? data : []

    list.forEach((item) => {
      const oldLevel = levelMap.value[item.id]
      if (initialized && oldLevel && oldLevel !== item.level) {
        notifyLevelChange(item, oldLevel, item.level)
      }
      levelMap.value[item.id] = item.level
    })

    areas.value = list
    lastUpdated.value = new Date().toLocaleTimeString('zh-CN', { hour12: false })
    initialized = true
  } catch (e) {
    // 轮询失败时保留上一次数据，错误提示由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchAreas()
  pollTimer = setInterval(() => fetchAreas(true), POLL_INTERVAL)
})

onUnmounted(() => {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
})
</script>

<style scoped>
.dashboard-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

.dashboard-title {
  margin: 0 0 6px;
  font-size: 24px;
  font-weight: 600;
}

.dashboard-subtitle {
  margin: 0;
  font-size: 13px;
  color: var(--scenic-text-secondary);
}

.dashboard-legend {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.area-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.state-wrap {
  padding: 24px 0;
}

@media (max-width: 1024px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
