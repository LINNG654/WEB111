<template>
  <div class="stat-card">
    <div class="stat-icon" :style="{ background: softColor, color }">
      <el-icon :size="24"><component :is="icon" /></el-icon>
    </div>
    <div class="stat-body">
      <div class="stat-title">{{ title }}</div>
      <div class="stat-value">
        {{ value }}<span v-if="suffix" class="stat-suffix">{{ suffix }}</span>
      </div>
      <div v-if="hint" class="stat-hint">{{ hint }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  value: { type: [String, Number], default: 0 },
  suffix: { type: String, default: '' },
  icon: { type: String, default: 'DataLine' },
  color: { type: String, default: '#409eff' },
  hint: { type: String, default: '' }
})

const softColor = computed(() => `${props.color}1a`)
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px;
  background: var(--scenic-card-bg);
  border: 1px solid var(--scenic-border);
  border-radius: var(--scenic-radius);
  box-shadow: var(--scenic-shadow);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 52px;
  height: 52px;
  border-radius: 14px;
  flex-shrink: 0;
}

.stat-body {
  min-width: 0;
}

.stat-title {
  margin-bottom: 6px;
  font-size: 13px;
  color: var(--scenic-text-secondary);
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 1.1;
}

.stat-suffix {
  margin-left: 4px;
  font-size: 13px;
  font-weight: 400;
  color: var(--scenic-text-secondary);
}

.stat-hint {
  margin-top: 4px;
  font-size: 12px;
  color: var(--scenic-text-secondary);
}
</style>
