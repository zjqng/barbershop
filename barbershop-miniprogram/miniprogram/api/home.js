import request from './request'

// 首页数据
export const getIndexData = () => request({
  url: '/mini/home/index'
})
