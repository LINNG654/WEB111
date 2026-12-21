<template>
  <el-card class="area-card" shadow="hover">
    <div class="area-head">
      <div class="area-title">
        <h3>{{ area.name }}</h3>
        <p class="area-desc">{{ area.description || '暂无描述' }}</p>
      </div>
      <LevelTag :level="area.level" />
    </div>

    <div class="area-count">
      <span class="count-number">{{ formatNumber(area.currentCount) }}</span>
      <span class="count-unit">人</span>
    </div>

    <el-progress
      :percentage="percent"
      :color="barColor"
      :stroke-width="10"
      :show-text="false"
    />

    <div class="area-meta">
      <span>拥挤阈值 {{ formatNumber(area.crowdThreshold) }}</span>
      <span>超载阈值 {{ formatNumber(area.overloadThreshold) }}</span>
    </div>

    <div class="area-foot">
      <span>更新于 {{ formatDateTime(area.updateTime) }}</span>
      <span class="area-load" :style="{ color: barColor }">当前负载 {{ percent }}%</span>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import LevelTag from './LevelTag.vue'
import { formatNumber, formatDateTime, formatPercent, getLevelMeta } from '@/utils/format'

const props = defineProps({
  area: { type: Object, required: true }
})

const percent = computed(() =>
  formatPercent(props.area.currentCount, props.area.overloadThreshold)
)

const barColor = computed(() => getLevelMeta(props.area.level).color)
</script>

<style scoped>
.area-card {
  border: 1px solid var(--scenic-border);
  border-radius: var(--scenic-radius);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.area-card:hover {
  transform: translateY(-2px);
}

.area-head {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  align-items: flex-start;
}

.area-title h3 {
  margin: 0 0 4px;
  font-size: 17px;
  font-weight: 600;
}

.area-desc {
  margin: 0;
  min-height: 18px;
  font-size: 12px;
  color: var(--scenic-text-secondary);
}

.area-count {
  display: flex;
  align-items: baseline;
  gap: 4px;
  margin: 14px 0 10px;
}

.count-number {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
  color: var(--scenic-text);
}

.count-unit {
  font-size: 13px;
  color: var(--scenic-text-secondary);
}

.area-meta {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 12px;
  font-size: 12px;
  color: var(--scenic-text-secondary);
}

.area-foot {
  display: flex;
  justify-content: space-between;
  gap: 8px;
  margin-top: 8px;
  padding-top: 10px;
  border-top: 1px dashed var(--scenic-border);
  font-size: 12px;
  color: var(--scenic-text-secondary);
}

.area-load {
  font-weight: 600;
}
</style>
