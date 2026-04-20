import request from './request'

// 服务列表
export const getServiceList = (params) => request.get('/admin/service/list', { params })

// 保存服务
export const saveService = (data) => request.post('/admin/service/save', data)

// 删除服务
export const deleteService = (id) => request.delete(`/admin/service/${id}`)

// 修改状态
export const changeServiceStatus = (id, status) => request.put(`/admin/service/${id}/status`, null, { params: { status } })
