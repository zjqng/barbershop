const app = getApp()

Page({
  data: {
    loading: false,
    nickname: '',
    avatarUrl: ''
  },

  onLoad() {
    console.log('[Login] 登录页加载')
  },

  // 选择头像
  onChooseAvatar(e) {
    console.log('[Login] 选择头像:', e.detail)
    const { avatarUrl } = e.detail
    this.setData({ avatarUrl })
  },

  // 输入昵称
  onNicknameInput(e) {
    this.setData({ nickname: e.detail.value })
  },

  // 登录
  doLogin() {
    const { nickname, avatarUrl } = this.data

    if (!nickname || !nickname.trim()) {
      wx.showToast({ title: '请输入昵称', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    wx.login({
      success: (loginRes) => {
        console.log('[Login] wx.login 成功:', loginRes.code)

        if (!loginRes.code) {
          this.setData({ loading: false })
          wx.showToast({ title: '登录失败，请重试', icon: 'none' })
          return
        }

        wx.request({
          url: `${app.globalData.baseUrl}/mini/login/wx`,
          method: 'POST',
          header: { 'Content-Type': 'application/json' },
          data: {
            code: loginRes.code,
            nickname: nickname.trim(),
            avatarUrl: avatarUrl || ''
          },
          success: (result) => {
            console.log('[Login] 响应:', result.data)

            if (result.data.code === 200 && result.data.data) {
              const data = result.data.data
              console.log('[Login] 登录成功:', data.nickname)

              wx.setStorageSync('token', data.token)
              wx.setStorageSync('userId', data.userId)
              wx.setStorageSync('nickname', data.nickname)
              wx.setStorageSync('avatarUrl', data.avatarUrl || '')
              wx.setStorageSync('isLoggedIn', true)

              app.globalData.token = data.token
              app.globalData.userInfo = {
                userId: data.userId,
                nickname: data.nickname,
                avatarUrl: data.avatarUrl
              }

              wx.showToast({ title: '登录成功', icon: 'success' })

              setTimeout(() => {
                wx.reLaunch({ url: '/pages/index/index' })
              }, 1200)
            } else {
              this.setData({ loading: false })
              wx.showToast({ title: result.data.msg || '登录失败', icon: 'none' })
            }
          },
          fail: (err) => {
            console.error('[Login] 请求失败:', err)
            this.setData({ loading: false })
            wx.showToast({ title: '网络请求失败', icon: 'none' })
          }
        })
      },
      fail: (err) => {
        console.error('[Login] wx.login 失败:', err)
        this.setData({ loading: false })
        wx.showToast({ title: '微信登录失败', icon: 'none' })
      }
    })
  },

  // 游客入口
  guestEnter() {
    wx.showModal({
      title: '提示',
      content: '游客模式下部分功能可能受限，是否继续？',
      success: (res) => {
        if (res.confirm) {
          this.silentLogin()
        }
      }
    })
  },

  // 静默登录
  silentLogin() {
    // 先清空旧的登录信息
    wx.removeStorageSync('token')
    wx.removeStorageSync('userId')
    wx.removeStorageSync('nickname')
    wx.removeStorageSync('avatarUrl')
    wx.removeStorageSync('isLoggedIn')

    wx.login({
      success: (res) => {
        if (!res.code) {
          wx.showToast({ title: '登录失败', icon: 'none' })
          return
        }

        wx.request({
          url: `${app.globalData.baseUrl}/mini/login`,
          method: 'POST',
          header: { 'Content-Type': 'application/json' },
          data: { code: res.code },
          success: (result) => {
            if (result.data.code === 200 && result.data.data) {
              const data = result.data.data
              wx.setStorageSync('token', data.token)
              wx.setStorageSync('userId', data.userId)
              wx.setStorageSync('nickname', '游客')
              wx.setStorageSync('isLoggedIn', false)

              app.globalData.token = data.token
              app.globalData.userInfo = {
                userId: data.userId,
                nickname: '游客'
              }
            }
            wx.reLaunch({ url: '/pages/index/index' })
          },
          fail: () => {
            wx.showToast({ title: '网络请求失败', icon: 'none' })
          }
        })
      }
    })
  },

  // 显示用户协议
  showAgreement() {
    wx.showModal({
      title: '用户服务协议',
      content: '这里是用户服务协议的内容...\n\n1. 服务条款\n2. 隐私政策\n3. 其他约定',
      showCancel: false,
      confirmText: '我已知晓'
    })
  }
})
