import request from './request'

// 扫码收款
export const scanPay = (data) => request.post('/admin/scanPay/pay', data)

// 收款记录
export const getPayRecords = (params) => request.get('/admin/scanPay/records', { params })
