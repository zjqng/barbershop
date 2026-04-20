import request from './request'

// 获取会员卡列表
export const getCards = (userId) => request({
  url: '/mini/member/cards',
  data: { userId }
})

// 获取充值规则
export const getRechargeRules = () => request({
  url: '/mini/member/rechargeRules'
})

// 办理会员卡
export const openCard = (userId, cardType, cardName) => request({
  url: '/mini/member/openCard',
  method: 'POST',
  data: { userId, cardType, cardName }
})

// 会员充值
export const recharge = (userId, cardId, ruleId) => request({
  url: '/mini/member/recharge',
  method: 'POST',
  data: { userId, cardId, ruleId }
})

// 获取账户流水
export const getFlows = (userId, cardId) => request({
  url: '/mini/member/flows',
  data: { userId, cardId }
})
