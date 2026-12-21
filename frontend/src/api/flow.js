import http from './request'

/** 模拟人数上报：type 为 IN / OUT，delta 为正整数 */
export const reportFlowApi = (data) => http.post('/flow/report', data)

export const flowApi = {
  report: reportFlowApi
}

export default flowApi
