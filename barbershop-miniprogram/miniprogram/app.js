App({
  globalData: {
    userInfo: null,
    token: null,
    baseUrl: ''
  },

  onLaunch() {
    const customBaseUrl = wx.getStorageSync('baseUrl')
    this.globalData.baseUrl = customBaseUrl || 'http://127.0.0.1:8080/api'
  }
})
