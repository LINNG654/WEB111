<template>
  <div class="page-container">
    <div class="page-head">
      <div>
        <h2 class="page-title">数据统计</h2>
        <p class="page-subtitle">查看近 N 天入园 / 离园人数趋势与区域实时人数排行</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="loadData">刷新</el-button>
    </div>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" @submit.prevent>
        <el-form-item label="统计天数">
          <el-select v-model="days" style="width: 120px" @change="loadData">
            <el-option label="近 7 天" :value="7" />
            <el-option label="近 14 天" :value="14" />
            <el-option label="近 30 天" :value="30" />
          </el-select>
        </el-form-item>
        <el-form-item label="排行数量">
          <el-select v-model="limit" style="width: 120px" @change="loadRanking">
            <el-option label="TOP 5" :value="5" />
            <el-option label="TOP 10" :value="10" />
            <el-option label="TOP 20" :value="20" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="loadData">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <section class="stat-grid">
      <StatCard title="统计周期" :value="days" suffix="天" icon="Calendar" color="#409eff" />
      <StatCard title="累计入园" :value="formatNumber(trendSummary.in)" suffix="人" icon="Top" color="#67c23a" />
      <StatCard title="累计离园" :value="formatNumber(trendSummary.out)" suffix="人" icon="Bottom" color="#e6a23c" />
      <StatCard title="上榜区域" :value="ranking.length" suffix="个" icon="MapLocation" color="#909399" />
    </section>

    <section class="chart-grid">
      <el-card class="chart-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>入园 / 离园人数趋势</span>
            <span class="card-hint">单位：人</span>
          </div>
        </template>
        <div class="chart-body" v-loading="loading">
          <EChart v-if="trend.length" :option="trendOption" height="320px" />
          <div v-else class="empty-center">
            <el-empty description="暂无趋势数据" :image-size="80" />
          </div>
        </div>
      </el-card>

      <el-card class="chart-card" shadow="never">
        <template #header>
          <div class="card-head">
            <span>区域当前在园人数排行</span>
            <span class="card-hint">TOP {{ limit }}</span>
          </div>
        </template>
        <div class="chart-body" v-loading="loading">
          <EChart v-if="ranking.length" :option="rankingOption" height="320px" />
          <div v-else class="empty-center">
            <el-empty description="暂无排行数据" :image-size="80" />
          </div>
        </div>
      </el-card>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import EChart from '@/components/EChart.vue'
import StatCard from '@/components/StatCard.vue'
import { statsApi } from '@/api/stats'
import { CHART_COLORS } from '@/utils/theme'
import { formatNumber, getLevelMeta } from '@/utils/format'

const loading = ref(false)
const days = ref(7)
const limit = ref(10)
const trend = ref([])
const ranking = ref([])

const trendSummary = computed(() => ({
  in: trend.value.reduce((sum, item) => sum + (Number(item.inCount) || 0), 0),
  out: trend.value.reduce((sum, item) => sum + (Number(item.outCount) || 0), 0)
}))

function normalizeTrend(data) {
  const list = Array.isArray(data)
    ? data
    : Array.isArray(data?.records)
      ? data.records
      : Array.isArray(data?.list)
        ? data.list
        : []

  if (list.length) {
    return list.map((item) => ({
      date: item.date || item.day || item.statDate || item.time || '',
      inCount: Number(item.inCount ?? item.in ?? item.enterCount ?? 0),
      outCount: Number(item.outCount ?? item.out ?? item.leaveCount ?? 0)
    }))
  }

  if (data && typeof data === 'object') {
    const dates = data.dates || data.dateList || data.days || data.labels || []
    const inCounts = data.inCounts || data.inList || data.in || data.enterList || []
    const outCounts = data.outCounts || data.outList || data.out || data.leaveList || []
    if (Array.isArray(dates) && dates.length) {
      return dates.map((date, index) => ({
        date,
        inCount: Number(inCounts[index] ?? 0),
        outCount: Number(outCounts[index] ?? 0)
      }))
    }
  }

  return []
}

function normalizeRanking(data) {
  const list = Array.isArray(data)
    ? data
    : Array.isArray(data?.records)
      ? data.records
      : Array.isArray(data?.list)
        ? data.list
        : []

  return list
    .map((item) => ({
      name: item.areaName || item.name || item.area || (item.areaId ? `区域 #${item.areaId}` : '未知区域'),
      value: Number(item.currentCount ?? item.count ?? item.value ?? 0),
      level: item.level || 'NORMAL'
    }))
    .sort((a, b) => b.value - a.value)
}

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  legend: { data: ['入园人数', '离园人数'], top: 0 },
  grid: { left: 16, right: 20, top: 48, bottom: 16, containLabel: true },
  xAxis: {
    type: 'category',
    boundaryGap: false,
    data: trend.value.map((item) => item.date)
  },
  yAxis: { type: 'value', name: '人数', minInterval: 1 },
  series: [
    {
      name: '入园人数',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      data: trend.value.map((item) => item.inCount),
      itemStyle: { color: CHART_COLORS.success },
      lineStyle: { color: CHART_COLORS.success, width: 2 },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(103, 194, 58, 0.22)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.02)' }
          ]
        }
      }
    },
    {
      name: '离园人数',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      data: trend.value.map((item) => item.outCount),
      itemStyle: { color: CHART_COLORS.warning },
      lineStyle: { color: CHART_COLORS.warning, width: 2 },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(230, 162, 60, 0.20)' },
            { offset: 1, color: 'rgba(230, 162, 60, 0.02)' }
          ]
        }
      }
    }
  ]
}))

const rankingOption = computed(() => ({
  tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
  grid: { left: 16, right: 36, top: 24, bottom: 16, containLabel: true },
  xAxis: { type: 'value', name: '人数', minInterval: 1 },
  yAxis: {
    type: 'category',
    inverse: true,
    data: ranking.value.map((item) => item.name),
    axisLabel: { width: 100, overflow: 'truncate' }
  },
  series: [
    {
      name: '当前人数',
      type: 'bar',
      barMaxWidth: 22,
      label: { show: true, position: 'right', formatter: '{c} 人' },
      data: ranking.value.map((item) => ({
        value: item.value,
        itemStyle: { color: getLevelMeta(item.level).color, borderRadius: [0, 6, 6, 0] }
      }))
    }
  ]
}))

async function loadData() {
  loading.value = true
  try {
    const [trendResult, rankingResult] = await Promise.allSettled([
      statsApi.trend({ days: days.value }),
      statsApi.ranking({ limit: limit.value })
    ])
    if (trendResult.status === 'fulfilled') {
      trend.value = normalizeTrend(trendResult.value)
    }
    if (rankingResult.status === 'fulfilled') {
      ranking.value = normalizeRanking(rankingResult.value)
    }
  } finally {
    loading.value = false
  }
}

async function loadRanking() {
  try {
    const data = await statsApi.ranking({ limit: limit.value })
    ranking.value = normalizeRanking(data)
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  }
}

onMounted(loadData)
</script>

<style scoped>
.page-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 16px;
  flex-wrap: wrap;
  margin-bottom: 18px;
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

.filter-card {
  margin-bottom: 18px;
  border: 1px solid var(--scenic-border);
  border-radius: var(--scenic-radius);
}

.filter-card :deep(.el-card__body) {
  padding: 18px 20px 2px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 18px;
}

.chart-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.chart-card {
  border: 1px solid var(--scenic-border);
  border-radius: var(--scenic-radius);
}

.chart-card :deep(.el-card__header) {
  padding: 16px 20px;
}

.chart-card :deep(.el-card__body) {
  padding: 14px 16px 18px;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  font-size: 15px;
  font-weight: 600;
}

.card-hint {
  font-size: 12px;
  font-weight: 400;
  color: var(--scenic-text-secondary);
}

.chart-body {
  min-height: 320px;
}

.empty-center {
  min-height: 320px;
  display: flex;
  align-items: center;
  justify-content: center;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .chart-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }
}
</style>
