import request from './request'

// 会员列表
export const getMemberList = (params) => request.get('/admin/member/list', { params })

// 会员详情
export const getMemberDetail = (id) => request.get(`/admin/member/${id}`)

// 修改会员状态
export const changeMemberStatus = (id, status) => request.put(`/admin/member/${id}/status`, null, { params: { status } })

// 获取会员的会员卡
export const getMemberCards = (userId) => request({ url: '/admin/member/cards', method: 'get', params: { userId } })

// 获取账户流水
export const getMemberFlows = (userId) => request({ url: '/admin/member/flows', method: 'get', params: { userId } })
