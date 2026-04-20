import request from './request'

// 预约列表
export const getBookingList = (params) => request.get('/admin/booking/list', { params })

// 确认预约
export const confirmBooking = (id) => request.put(`/admin/booking/${id}/confirm`)

// 完成预约
export const completeBooking = (id) => request.put(`/admin/booking/${id}/complete`)

// 取消预约
export const cancelBooking = (id, reason) => request.put(`/admin/booking/${id}/cancel`, null, { params: { reason } })
