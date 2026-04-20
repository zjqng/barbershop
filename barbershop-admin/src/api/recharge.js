import request from './request'

// 获取充值规则
export const getRechargeRules = () => request({
  url: '/admin/member/rechargeRules',
  method: 'get'
})

// 会员充值（按规则）
export const memberRecharge = (data) => request({
  url: '/admin/member/recharge',
  method: 'post',
  params: data
})

// 会员充值（自定义金额）
export const memberRechargeCustom = (data) => request({
  url: '/admin/member/recharge/custom',
  method: 'post',
  params: data
})
