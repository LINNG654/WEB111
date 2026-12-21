<template>
  <div class="page-container">
    <div class="page-head">
      <div>
        <h2 class="page-title">预警管理</h2>
        <p class="page-subtitle">按处理状态、预警等级和区域筛选历史预警记录</p>
      </div>
      <el-button :icon="Refresh" :loading="loading" @click="fetchWarnings">刷新</el-button>
    </div>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item label="处理状态">
          <el-select
            v-model="query.handled"
            placeholder="全部状态"
            clearable
            style="width: 130px"
          >
            <el-option label="未处理" :value="true" />
            <el-option label="已处理" :value="false" />
          </el-select>
        </el-form-item>

        <el-form-item label="预警等级">
          <el-select
            v-model="query.level"
            placeholder="全部等级"
            clearable
            style="width: 130px"
          >
            <el-option label="正常" value="NORMAL" />
            <el-option label="拥挤" value="CROWDED" />
            <el-option label="超载" value="OVERLOAD" />
          </el-select>
        </el-form-item>

        <el-form-item label="所属区域">
          <el-select
            v-model="query.areaId"
            placeholder="全部区域"
            clearable
            filterable
            style="width: 180px"
          >
            <el-option
              v-for="area in areas"
              :key="area.id"
              :label="area.name"
              :value="area.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column label="预警编号" width="100" align="center">
          <template #default="{ row }">#{{ row.id }}</template>
        </el-table-column>

        <el-table-column label="所属区域" min-width="140">
          <template #default="{ row }">{{ areaName(row) }}</template>
        </el-table-column>

        <el-table-column label="预警等级" width="110" align="center">
          <template #default="{ row }">
            <LevelTag :level="row.level" size="small" />
          </template>
        </el-table-column>

        <el-table-column label="当时人数" width="110" align="right">
          <template #default="{ row }">{{ formatNumber(row.currentCount) }}</template>
        </el-table-column>

        <el-table-column label="触发阈值" width="110" align="right">
          <template #default="{ row }">{{ formatNumber(row.thresholdValue) }}</template>
        </el-table-column>

        <el-table-column label="处理状态" width="110" align="center">
          <template #default="{ row }">
            <el-tag :type="row.handled === true ? 'success' : 'danger'" effect="light" round>
              {{ row.handled === true ? '已处理' : '未处理' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="预警时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>

        <el-table-column label="操作" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              link
              type="primary"
              :disabled="row.handled === true"
              :loading="handlingId === row.id"
              @click="handleWarning(row)"
            >
              {{ row.handled === true ? '已处理' : '标记处理' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="handleSizeChange"
          @current-change="fetchWarnings"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'
import LevelTag from '@/components/LevelTag.vue'
import { areaApi } from '@/api/area'
import { warningApi } from '@/api/warning'
import { formatDateTime, formatNumber } from '@/utils/format'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const areas = ref([])
const handlingId = ref(null)

const query = reactive({
  page: 1,
  size: 10,
  handled: '',
  level: '',
  areaId: ''
})

function areaName(row) {
  if (row.areaName) return row.areaName
  const target = areas.value.find((item) => String(item.id) === String(row.areaId))
  return target?.name || `区域 #${row.areaId ?? '-'}`
}

async function fetchAreas() {
  try {
    const data = await areaApi.realtime()
    areas.value = Array.isArray(data) ? data : []
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  }
}

async function fetchWarnings() {
  loading.value = true
  try {
    const params = {
      page: query.page,
      size: query.size
    }
    if (query.handled !== '' && query.handled !== null && query.handled !== undefined) {
      params.handled = query.handled
    }
    if (query.level) {
      params.level = query.level
    }
    if (query.areaId !== '' && query.areaId !== null && query.areaId !== undefined) {
      params.areaId = query.areaId
    }

    const data = await warningApi.page(params)
    records.value = Array.isArray(data?.records) ? data.records : []
    total.value = Number(data?.total) || 0
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  fetchWarnings()
}

function handleReset() {
  query.handled = ''
  query.level = ''
  query.areaId = ''
  query.page = 1
  fetchWarnings()
}

function handleSizeChange() {
  query.page = 1
  fetchWarnings()
}

async function handleWarning(row) {
  try {
    await ElMessageBox.confirm(
      `确定将“${areaName(row)}”的这条预警标记为已处理吗？`,
      '处理确认',
      {
        type: 'warning',
        confirmButtonText: '标记处理',
        cancelButtonText: '取消'
      }
    )
  } catch (e) {
    return
  }

  handlingId.value = row.id
  try {
    await warningApi.handle(row.id)
    ElMessage.success('预警已处理')
    await fetchWarnings()
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  } finally {
    handlingId.value = null
  }
}

onMounted(() => {
  fetchAreas()
  fetchWarnings()
})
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

.filter-card,
.table-card {
  border: 1px solid var(--scenic-border);
  border-radius: var(--scenic-radius);
}

.filter-card {
  margin-bottom: 16px;
}

.filter-card :deep(.el-card__body) {
  padding: 18px 20px 2px;
}

.table-card :deep(.el-card__body) {
  padding: 0;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 16px 20px;
}

@media (max-width: 768px) {
  .pagination-wrap {
    justify-content: center;
    padding: 14px 0;
    overflow-x: auto;
  }
}
</style>
