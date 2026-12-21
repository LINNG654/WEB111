import http from './request'

/** 近 N 天入园/离园人数趋势 */
export const getTrendApi = (params) => http.get('/stats/trend', { params })

/** 区域当前在园人数排行 TOP N */
export const getRankingApi = (params) => http.get('/stats/ranking', { params })

export const statsApi = {
  trend: getTrendApi,
  ranking: getRankingApi
}

export default statsApi
