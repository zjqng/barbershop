const app = getApp()

Page({
  data: {
    loading: false,
    // 老用户一键登录
    isOldUser: false,
    nickname: '',
    avatarUrl: '',
    phoneNumber: '',
  },

  onLoad() {
    const savedNickname = wx.getStorageSync('nickname')
    const savedAvatar = wx.getStorageSync('avatarUrl')
    const savedPhone = wx.getStorageSync('phone')

    // 同时有头像+昵称+手机号 → 一键登录
    if (savedNickname && savedNickname !== '游客' && savedAvatar && savedPhone) {
      this.setData({
        isOldUser: true,
        nickname: savedNickname,
        avatarUrl: savedAvatar,
        phoneNumber: savedPhone
      })
    } else {
      // 有头像昵称但没手机号，预填表单
      if (savedNickname && savedNickname !== '游客' && savedAvatar) {
        this.setData({
          nickname: savedNickname,
          avatarUrl: savedAvatar,
          phoneNumber: savedPhone || ''
        })
      }
    }
  },

  // 选择头像（新用户）
  onChooseAvatar(e) {
    console.log('[Login] 选择头像:', e.detail)
    const { avatarUrl } = e.detail
    this.setData({ avatarUrl })
  },

  // 输入昵称（新用户）
  onNicknameInput(e) {
    this.setData({ nickname: e.detail.value })
  },

  // 输入手机号
  onPhoneInput(e) {
    this.setData({ phoneNumber: e.detail.value })
  },

  // 登录（统一入口）
  doLogin() {
    const { isOldUser, nickname, avatarUrl, phoneNumber } = this.data

    // 手机号格式校验（11位数字）
    if (!phoneNumber || !/^1\d{10}$/.test(phoneNumber.trim())) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
      return
    }

    // 老用户验证头像和昵称
    if (isOldUser) {
      if (!nickname || !avatarUrl) {
        this.setData({ isOldUser: false })
        wx.showToast({ title: '请重新输入信息', icon: 'none' })
        return
      }
    } else {
      // 新用户需填写昵称
      if (!nickname || !nickname.trim()) {
        wx.showToast({ title: '请输入昵称', icon: 'none' })
        return
      }
    }

    this.setData({ loading: true })

    wx.login({
      success: (loginRes) => {
        if (!loginRes.code) {
          this.setData({ loading: false })
          wx.showToast({ title: '登录失败，请重试', icon: 'none' })
          return
        }

        const requestData = {
          code: loginRes.code,
          nickname: nickname.trim(),
          avatarUrl: avatarUrl || '',
          phone: phoneNumber.trim()
        }

        wx.request({
          url: `${app.globalData.baseUrl}/mini/login/wx`,
          method: 'POST',
          header: { 'Content-Type': 'application/json' },
          data: requestData,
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

              // 保存手机号
              if (data.phone) {
                wx.setStorageSync('phone', data.phone)
              } else {
                wx.setStorageSync('phone', phoneNumber.trim())
              }

              app.globalData.token = data.token
              app.globalData.userInfo = {
                userId: data.userId,
                nickname: data.nickname,
                avatarUrl: data.avatarUrl,
                phone: data.phone || phoneNumber.trim()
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

  // 切换为新用户（老用户模式下点击修改）
  switchToNewUser() {
    this.setData({
      isOldUser: false,
      nickname: '',
      avatarUrl: ''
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
    wx.removeStorageSync('phone')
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
