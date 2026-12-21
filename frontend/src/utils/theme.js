/**
 * ECharts 浅色主题配置
 * 统一管理后台图表的配色、字体、坐标轴与提示框样式
 */
export const CHART_COLORS = {
  primary: '#409eff',
  success: '#67c23a',
  warning: '#e6a23c',
  danger: '#f56c6c',
  info: '#909399',
  text: '#303133',
  textSecondary: '#909399',
  border: '#e4e7ed',
  splitLine: '#f0f2f5'
}

export const CHART_PALETTE = [
  CHART_COLORS.primary,
  CHART_COLORS.success,
  CHART_COLORS.warning,
  CHART_COLORS.danger,
  '#9b59b6',
  '#36cfc9'
]

export const chartTheme = {
  color: CHART_PALETTE,
  backgroundColor: 'transparent',
  textStyle: {
    fontFamily: '"PingFang SC", "Microsoft YaHei", "Helvetica Neue", Arial, sans-serif',
    color: CHART_COLORS.text
  },
  title: {
    textStyle: { color: CHART_COLORS.text, fontSize: 15, fontWeight: 600 },
    subtextStyle: { color: CHART_COLORS.textSecondary, fontSize: 12 }
  },
  legend: {
    textStyle: { color: '#606266', fontSize: 12 },
    itemWidth: 14,
    itemHeight: 8,
    itemGap: 16
  },
  tooltip: {
    backgroundColor: 'rgba(255, 255, 255, 0.96)',
    borderColor: CHART_COLORS.border,
    borderWidth: 1,
    padding: [10, 14],
    textStyle: { color: CHART_COLORS.text, fontSize: 12 },
    extraCssText: 'box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08); border-radius: 8px;',
    axisPointer: {
      lineStyle: { color: CHART_COLORS.border, type: 'dashed' },
      crossStyle: { color: CHART_COLORS.border }
    }
  },
  grid: { left: 16, right: 20, top: 48, bottom: 16, containLabel: true },
  categoryAxis: {
    axisLine: { lineStyle: { color: '#dcdfe6' } },
    axisTick: { show: false },
    axisLabel: { color: CHART_COLORS.textSecondary, fontSize: 12 },
    splitLine: { show: false }
  },
  valueAxis: {
    axisLine: { show: false },
    axisTick: { show: false },
    axisLabel: { color: CHART_COLORS.textSecondary, fontSize: 12 },
    splitLine: { lineStyle: { color: CHART_COLORS.splitLine, type: 'dashed' } }
  },
  line: {
    smooth: true,
    symbol: 'circle',
    symbolSize: 6,
    lineStyle: { width: 2 }
  },
  bar: {
    barMaxWidth: 28,
    itemStyle: { borderRadius: [6, 6, 0, 0] }
  }
}

export default chartTheme
