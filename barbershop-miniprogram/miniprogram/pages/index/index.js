import { getIndexData } from '../../api/home'

Page({
  data: {
    services: [],
    staffs: [],
    nickname: '游客',
    avatarUrl: ''
  },

  onShow() {
    // 从存储中获取用户信息
    const nickname = wx.getStorageSync('nickname') || '游客'
    const avatarUrl = wx.getStorageSync('avatarUrl') || ''
    this.setData({ nickname, avatarUrl })
    this.fetchData()
  },

  fetchData() {
    getIndexData().then(res => {
      const staffs = (res.staffs || []).map(s => ({
        ...s,
        displayName: s.name ? s.name.charAt(0) : '?'
      }))
      const services = (res.hotServices || []).map(s => ({
        ...s,
        firstChar: s.name ? s.name.charAt(0) : '?'
      }))
      this.setData({
        services,
        staffs
      })
    }).catch(err => {
      console.error(err)
    })
  },

  goToBooking() {
    const isLoggedIn = wx.getStorageSync('isLoggedIn')
    if (!isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '预约功能需要登录，是否去登录？',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/login/login' })
          }
        }
      })
      return
    }
    wx.switchTab({ url: '/pages/booking/booking' })
  },

  goToMember() {
    const isLoggedIn = wx.getStorageSync('isLoggedIn')
    if (!isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '会员功能需要登录，是否去登录？',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/login/login' })
          }
        }
      })
      return
    }
    wx.switchTab({ url: '/pages/member/member' })
  },

  goToProduct() {
    wx.navigateTo({ url: '/pages/product/product' })
  }
})
