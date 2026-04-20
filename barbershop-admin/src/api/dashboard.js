import request from './request'

// 获取统计数据
export const getDashboardStats = () => request.get('/admin/dashboard/stats')
