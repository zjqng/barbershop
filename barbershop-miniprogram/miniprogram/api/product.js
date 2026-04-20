import request from './request'

// 商品列表
export const getProductList = () => request({
  url: '/mini/product/list'
})

// 商品详情
export const getProductDetail = (id) => request({
  url: `/mini/product/${id}`
})
