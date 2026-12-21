import http from './request'

/** 预警记录条件筛选分页 */
export const getWarningPageApi = (params) => http.get('/warning/page', { params })

/** 预警一键处理 */
export const handleWarningApi = (id) => http.put(`/warning/${id}/handle`)

export const warningApi = {
  page: getWarningPageApi,
  handle: handleWarningApi
}

export default warningApi
