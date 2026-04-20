import request from './request'

// 获取服务项目
export const getServices = () => request({
  url: '/mini/booking/services'
})

// 获取理发师
export const getStaffs = () => request({
  url: '/mini/booking/staffs'
})

// 获取可预约时段
export const getSlots = (staffId, date) => request({
  url: '/mini/booking/slots',
  data: { staffId, date }
})

// 创建预约
export const createBooking = (data) => request({
  url: '/mini/booking/create',
  method: 'POST',
  data
})

// 我的预约
export const getMyBookings = (userId) => request({
  url: '/mini/booking/myList',
  data: { userId }
})

// 取消预约
export const cancelBooking = (bookingId, reason) => request({
  url: '/mini/booking/cancel',
  method: 'PUT',
  data: { bookingId, reason }
})
