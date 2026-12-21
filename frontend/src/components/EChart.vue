<template>
  <div ref="chartRef" class="echart-container" :style="{ height, width: '100%' }"></div>
</template>

<script setup>
import { nextTick, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import chartTheme from '@/utils/theme'

const props = defineProps({
  option: { type: Object, required: true },
  height: { type: String, default: '320px' }
})

const chartRef = ref(null)
let chartInstance = null

function renderChart() {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value, chartTheme)
  }
  chartInstance.setOption(props.option)
}

watch(
  () => props.option,
  () => nextTick(renderChart),
  { deep: true }
)

onMounted(renderChart)
</script>

<style scoped>
.echart-container {
  width: 100%;
  min-height: 160px;
}
</style>
