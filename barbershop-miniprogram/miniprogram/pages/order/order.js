Page({
  data: {
    currentTab: 'booking',
    orders: []
  },

  onShow() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.switchTab({ url: '/pages/index/index' })
      return
    }
  },

  switchTab(e) {
    this.setData({ currentTab: e.currentTarget.dataset.tab })
  }
})
