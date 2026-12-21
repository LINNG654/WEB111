<template>
  <div class="page-container">
    <div class="page-head">
      <div>
        <h2 class="page-title">区域管理</h2>
        <p class="page-subtitle">维护景区监测区域、拥挤阈值与超载阈值</p>
      </div>
      <el-button type="primary" :icon="Plus" @click="openCreate">新增区域</el-button>
    </div>

    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="query" @submit.prevent>
        <el-form-item label="区域名称">
          <el-input
            v-model="query.name"
            placeholder="输入区域名称模糊搜索"
            clearable
            style="width: 240px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">查询</el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table v-loading="loading" :data="records" stripe>
        <el-table-column prop="name" label="区域名称" min-width="120" />
        <el-table-column prop="description" label="区域描述" min-width="190" show-overflow-tooltip>
          <template #default="{ row }">{{ row.description || '—' }}</template>
        </el-table-column>
        <el-table-column prop="currentCount" label="当前人数" width="110" align="right">
          <template #default="{ row }">{{ formatNumber(row.currentCount) }}</template>
        </el-table-column>
        <el-table-column prop="crowdThreshold" label="拥挤阈值" width="110" align="right">
          <template #default="{ row }">{{ formatNumber(row.crowdThreshold) }}</template>
        </el-table-column>
        <el-table-column prop="overloadThreshold" label="超载阈值" width="110" align="right">
          <template #default="{ row }">{{ formatNumber(row.overloadThreshold) }}</template>
        </el-table-column>
        <el-table-column label="当前等级" width="110" align="center">
          <template #default="{ row }">
            <LevelTag :level="row.level" size="small" />
          </template>
        </el-table-column>
        <el-table-column label="更新时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.updateTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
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
          @current-change="fetchAreas"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      destroy-on-close
      @closed="resetFormState"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
        <el-form-item label="区域名称" prop="name">
          <el-input
            v-model="form.name"
            placeholder="请输入区域名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="区域描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="2"
            placeholder="选填，最多 200 个字符"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="拥挤阈值" prop="crowdThreshold">
          <el-input-number
            v-model="form.crowdThreshold"
            :min="1"
            :max="1000000"
            controls-position="right"
            class="full-width"
            @change="handleCrowdThresholdChange"
          />
        </el-form-item>
        <el-form-item label="超载阈值" prop="overloadThreshold">
          <el-input-number
            v-model="form.overloadThreshold"
            :min="1"
            :max="1000000"
            controls-position="right"
            class="full-width"
          />
        </el-form-item>
        <el-alert type="info" :closable="false" show-icon>
          <template #title>超载阈值必须大于拥挤阈值，否则无法保存。</template>
        </el-alert>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import LevelTag from '@/components/LevelTag.vue'
import { areaApi } from '@/api/area'
import { formatDateTime, formatNumber } from '@/utils/format'

const loading = ref(false)
const saving = ref(false)
const records = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref(null)

const query = reactive({
  page: 1,
  size: 10,
  name: ''
})

const form = reactive({
  name: '',
  description: '',
  crowdThreshold: 100,
  overloadThreshold: 200
})

function validateOverload(rule, value, callback) {
  if (value === null || value === undefined || value === '') {
    callback(new Error('请输入超载阈值'))
    return
  }
  if (Number(value) <= Number(form.crowdThreshold)) {
    callback(new Error('超载阈值必须大于拥挤阈值'))
    return
  }
  callback()
}

const rules = {
  name: [
    { required: true, message: '请输入区域名称', trigger: 'blur' },
    { min: 2, max: 50, message: '区域名称长度应在 2 到 50 个字符之间', trigger: 'blur' }
  ],
  crowdThreshold: [{ required: true, message: '请输入拥挤阈值', trigger: 'change' }],
  overloadThreshold: [
    { required: true, message: '请输入超载阈值', trigger: 'change' },
    { validator: validateOverload, trigger: 'change' }
  ]
}

const dialogTitle = computed(() => (editingId.value ? '编辑区域' : '新增区域'))

async function fetchAreas() {
  loading.value = true
  try {
    const data = await areaApi.page({
      page: query.page,
      size: query.size,
      name: query.name.trim() || undefined
    })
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
  fetchAreas()
}

function handleReset() {
  query.name = ''
  query.page = 1
  fetchAreas()
}

function handleSizeChange() {
  query.page = 1
  fetchAreas()
}

function resetFormState() {
  editingId.value = null
  form.name = ''
  form.description = ''
  form.crowdThreshold = 100
  form.overloadThreshold = 200
  formRef.value?.clearValidate()
}

function openCreate() {
  resetFormState()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  editingId.value = row.id
  form.name = row.name || ''
  form.description = row.description || ''
  form.crowdThreshold = row.crowdThreshold
  form.overloadThreshold = row.overloadThreshold
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function handleCrowdThresholdChange() {
  formRef.value?.validateField('overloadThreshold').catch(() => {})
}

async function submitForm() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }

  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      description: (form.description || '').trim(),
      crowdThreshold: Number(form.crowdThreshold),
      overloadThreshold: Number(form.overloadThreshold)
    }
    if (editingId.value) {
      await areaApi.update(editingId.value, payload)
      ElMessage.success('区域更新成功')
    } else {
      await areaApi.create(payload)
      ElMessage.success('区域新增成功')
    }
    dialogVisible.value = false
    await fetchAreas()
  } catch (e) {
    // 请求拦截器已统一提示错误信息
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除区域“${row.name}”吗？删除后不可恢复。`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '删除',
        cancelButtonText: '取消'
      }
    )
  } catch (e) {
    return
  }

  try {
    await areaApi.remove(row.id)
    ElMessage.success('区域已删除')
    if (records.value.length === 1 && query.page > 1) {
      query.page -= 1
    }
    await fetchAreas()
  } catch (e) {
    // 请求拦截器已统一提示错误信息（例如存在未处理预警时禁止删除）
  }
}

onMounted(fetchAreas)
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

.full-width {
  width: 100%;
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
