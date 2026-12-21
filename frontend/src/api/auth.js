import http from './request'

/** 登录：成功后后端将用户信息写入 HttpSession */
export const loginApi = (data) => http.post('/auth/login', data)

/** 退出登录：销毁服务端 Session */
export const logoutApi = () => http.post('/auth/logout')

/** 获取当前已登录用户信息 */
export const getMeApi = () => http.get('/auth/me')

export const authApi = {
  login: loginApi,
  logout: logoutApi,
  me: getMeApi
}

export default authApi
