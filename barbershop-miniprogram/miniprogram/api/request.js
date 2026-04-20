/**
 * Mini program request wrapper.
 */
const app = getApp()

const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token')

    wx.request({
      url: `${app.globalData.baseUrl}${options.url}`,
      method: options.method || 'GET',
      data: options.data || {},
      header: {
        'Content-Type': 'application/json',
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        if (res.data.code === 200) {
          resolve(res.data.data)
        } else if (res.data.code === 401) {
          // Token expired, clear local auth and redirect to login page.
          const pages = getCurrentPages()
          const currentPage = pages[pages.length - 1]
          const currentRoute = currentPage ? '/' + currentPage.route : '/pages/index/index'

          // 如果当前不在登录页，跳转到登录页
          if (currentRoute !== '/pages/login/login') {
            wx.removeStorageSync('token')
            wx.removeStorageSync('userId')
            wx.removeStorageSync('nickname')
            wx.removeStorageSync('avatarUrl')
            wx.removeStorageSync('isLoggedIn')

            wx.navigateTo({
              url: `/pages/login/login?redirect=${encodeURIComponent(currentRoute)}`
            })
          }
          reject(res.data)
        } else {
          wx.showToast({ title: res.data.msg || '请求失败', icon: 'none' })
          reject(res.data)
        }
      },
      fail: (err) => {
        wx.showToast({ title: '网络请求失败', icon: 'none' })
        reject(err)
      }
    })
  })
}

export default request
