import { getCards } from '../../api/member'

Page({
  data: {
    cards: [],
    nickname: '游客',
    avatarUrl: '',
    isLoggedIn: false
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    const nickname = wx.getStorageSync('nickname') || '游客'
    const avatarUrl = wx.getStorageSync('avatarUrl') || ''
    const isLoggedIn = wx.getStorageSync('isLoggedIn') || false
    this.setData({ nickname, avatarUrl, isLoggedIn })

    if (isLoggedIn) {
      this.fetchCards()
    }
  },

  checkLogin() {
    const token = wx.getStorageSync('token')
    const userId = wx.getStorageSync('userId')
    const isLoggedIn = wx.getStorageSync('isLoggedIn')

    if (!token || !userId) {
      wx.navigateTo({ url: '/pages/login/login' })
      return
    }

    this.setData({
      nickname: wx.getStorageSync('nickname') || '游客',
      avatarUrl: wx.getStorageSync('avatarUrl') || '',
      isLoggedIn: isLoggedIn || false
    })

    if (isLoggedIn) {
      this.fetchCards()
    }
  },

  fetchCards() {
    const userId = wx.getStorageSync('userId')
    if (!userId) return
    getCards(userId).then(res => {
      this.setData({ cards: res || [] })
    }).catch(console.error)
  },

  goToOrder() {
    if (!this.data.isLoggedIn) {
      this.showLoginTip()
      return
    }
    wx.showToast({ title: '功能开发中', icon: 'none' })
  },

  goToBookings() {
    if (!this.data.isLoggedIn) {
      this.showLoginTip()
      return
    }
    wx.showToast({ title: '功能开发中', icon: 'none' })
  },

  goToFlows() {
    if (!this.data.isLoggedIn) {
      this.showLoginTip()
      return
    }
    wx.showToast({ title: '功能开发中', icon: 'none' })
  },

  showLoginTip() {
    wx.showModal({
      title: '提示',
      content: '此功能需要登录，是否去登录？',
      success: (res) => {
        if (res.confirm) {
          wx.navigateTo({ url: '/pages/login/login' })
        }
      }
    })
  },

  callShop() {
    wx.makePhoneCall({ phoneNumber: '13800138001' })
  },

  logout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          wx.clearStorageSync()
          wx.reLaunch({ url: '/pages/login/login' })
        }
      }
    })
  }
})
