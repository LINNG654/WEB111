/**
 * 通用格式化工具与拥挤等级元数据
 */

export const LEVEL_META = {
  NORMAL: { label: '正常', type: 'success', color: '#67c23a' },
  CROWDED: { label: '拥挤', type: 'warning', color: '#e6a23c' },
  OVERLOAD: { label: '超载', type: 'danger', color: '#f56c6c' }
}

export function getLevelMeta(level) {
  return LEVEL_META[level] || { label: '未知', type: 'info', color: '#909399' }
}

export function formatNumber(value) {
  const num = Number(value)
  if (!Number.isFinite(num)) return '0'
  return num.toLocaleString('zh-CN')
}

export function formatDateTime(value) {
  if (!value) return '--'
  const text = String(value).replace('T', ' ')
  return text.length >= 19 ? text.slice(0, 19) : text
}

export function formatPercent(value, total) {
  const num = Number(value)
  const base = Number(total)
  if (!Number.isFinite(num) || !Number.isFinite(base) || base <= 0) return 0
  return Math.min(100, Math.max(0, Math.round((num / base) * 100)))
}

export function formatLevel(level) {
  return getLevelMeta(level).label
}
