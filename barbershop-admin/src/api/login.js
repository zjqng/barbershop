import request from './request'

// 管理员登录
export const adminLogin = (data) => request.post('/admin/login', data)

// 获取管理员信息
export const getAdminInfo = () => request.get('/admin/info')

// 退出登录
export const adminLogout = () => request.post('/admin/logout')
