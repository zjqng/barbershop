import request from './request'

// 商品列表
export const getProductList = (params) => request.get('/admin/product/list', { params })

// 保存商品
export const saveProduct = (data) => request.post('/admin/product/save', data)

// 删除商品
export const deleteProduct = (id) => request.delete(`/admin/product/${id}`)

// 修改状态
export const changeProductStatus = (id, status) => request.put(`/admin/product/${id}/status`, null, { params: { status } })
