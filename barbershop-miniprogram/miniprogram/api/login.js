import request from './request'

// 小程序登录
export const miniLogin = (code) => request({
  url: '/mini/login',
  method: 'POST',
  data: { code }
})

// 获取用户信息
export const getUserInfo = (userId) => request({
  url: '/mini/member/info',
  data: { userId }
})
