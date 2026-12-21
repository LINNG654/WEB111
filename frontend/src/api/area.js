import http from './request'

/** 公开接口：获取全部区域实时状态（游客看板定时轮询） */
export const getRealtimeAreasApi = () => http.get('/area/realtime')

/** 管理员：区域分页与名称模糊查询 */
export const getAreaPageApi = (params) => http.get('/area/page', { params })

/** 管理员：新增区域 */
export const createAreaApi = (data) => http.post('/area', data)

/** 管理员：编辑区域信息与阈值 */
export const updateAreaApi = (id, data) => http.put(`/area/${id}`, data)

/** 管理员：单独配置拥挤/超载阈值 */
export const updateAreaThresholdApi = (id, data) => http.put(`/area/${id}/threshold`, data)

/** 管理员：删除区域 */
export const deleteAreaApi = (id) => http.delete(`/area/${id}`)

export const areaApi = {
  realtime: getRealtimeAreasApi,
  page: getAreaPageApi,
  create: createAreaApi,
  update: updateAreaApi,
  updateThreshold: updateAreaThresholdApi,
  remove: deleteAreaApi
}

export default areaApi
