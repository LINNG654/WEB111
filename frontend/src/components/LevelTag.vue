<template>
  <el-tag :type="meta.type" :effect="effect" :size="size" round>
    <span class="level-dot" :style="{ background: meta.color }"></span>
    {{ meta.label }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { getLevelMeta } from '@/utils/format'

const props = defineProps({
  level: { type: String, default: 'NORMAL' },
  effect: { type: String, default: 'light' },
  size: { type: String, default: 'default' }
})

const meta = computed(() => getLevelMeta(props.level))
</script>

<style scoped>
.level-dot {
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 4px;
  border-radius: 50%;
  vertical-align: middle;
}
</style>
