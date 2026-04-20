import { getServices, getStaffs, getSlots, createBooking } from '../../api/booking'

Page({
  data: {
    services: [],
    staffs: [],
    timeSlots: [],
    currentService: null,
    currentStaff: null,
    currentDate: '',
    selectedSlot: '',
    remark: '',
    userId: null,
    canSubmit: false
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    this.checkLogin()
  },

  checkLogin() {
    const token = wx.getStorageSync('token')
    const userId = wx.getStorageSync('userId')
    const isLoggedIn = wx.getStorageSync('isLoggedIn')

    if (!token || !userId || !isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '预约功能需要登录，是否去登录？',
        success: (res) => {
          if (res.confirm) {
            wx.navigateTo({ url: '/pages/login/login' })
          } else {
            wx.switchTab({ url: '/pages/index/index' })
          }
        }
      })
      return
    }

    this.setData({ userId })
    this.fetchServices()
    this.fetchStaffs()
  },

  // 计算是否可以提交
  updateCanSubmit() {
    const { currentService, currentStaff, currentDate, selectedSlot } = this.data
    const canSubmit = !!(currentService && currentStaff && currentDate && selectedSlot)
    this.setData({ canSubmit })
  },

  fetchServices() {
    getServices().then(res => {
      this.setData({ services: res || [] })
    }).catch(console.error)
  },

  fetchStaffs() {
    getStaffs().then(res => {
      const staffs = (res || []).map(s => ({
        ...s,
        displayName: s.name ? s.name.charAt(0) : '?'
      }))
      this.setData({ staffs })
    }).catch(console.error)
  },

  selectService(e) {
    this.setData({ currentService: e.currentTarget.dataset.item }, () => {
      this.updateCanSubmit()
    })
  },

  selectStaff(e) {
    this.setData({ currentStaff: e.currentTarget.dataset.item }, () => {
      this.updateCanSubmit()
    })
  },

  onDateChange(e) {
    const date = e.detail.value
    this.setData({ currentDate: date, selectedSlot: '' }, () => {
      this.updateCanSubmit()
    })
    this.fetchSlots(date)
  },

  fetchSlots(date) {
    if (!this.data.currentStaff) {
      wx.showToast({ title: '请先选择理发师', icon: 'none' })
      return
    }
    getSlots(this.data.currentStaff.id, date).then(res => {
      this.setData({ timeSlots: res || [] })
    }).catch(console.error)
  },

  selectSlot(e) {
    this.setData({ selectedSlot: e.currentTarget.dataset.slot }, () => {
      this.updateCanSubmit()
    })
  },

  onRemarkInput(e) {
    this.setData({ remark: e.detail.value })
  },

  handleSubmit() {
    const { currentService, currentStaff, currentDate, selectedSlot, remark } = this.data
    const userId = wx.getStorageSync('userId')

    if (!currentService) {
      wx.showToast({ title: '请选择服务', icon: 'none' })
      return
    }
    if (!currentStaff) {
      wx.showToast({ title: '请选择理发师', icon: 'none' })
      return
    }
    if (!currentDate || !selectedSlot) {
      wx.showToast({ title: '请选择预约时间', icon: 'none' })
      return
    }

    createBooking({
      userId,
      staffId: currentStaff.id,
      serviceId: currentService.id,
      bookDate: currentDate,
      bookTime: selectedSlot,
      remark
    }).then(() => {
      wx.showToast({ title: '预约成功', icon: 'success' })
      setTimeout(() => {
        wx.switchTab({ url: '/pages/user/user' })
      }, 1500)
    }).catch(console.error)
  }
})
