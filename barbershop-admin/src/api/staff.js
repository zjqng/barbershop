import request from './request'

// 员工列表
export const getStaffList = (params) => request.get('/admin/staff/list', { params })

// 所有在职员工
export const getAllActiveStaff = () => request.get('/admin/staff/all')

// 保存员工
export const saveStaff = (data) => request.post('/admin/staff/save', data)

// 删除员工
export const deleteStaff = (id) => request.delete(`/admin/staff/${id}`)
