import { getCards, getRechargeRules, openCard, recharge } from '../../api/member'

Page({
  data: {
    cards: [],
    rules: [],
    showRules: false,
    showMask: false,
    selectedRule: null,
    selectedCardType: 'ORDINARY'
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    // 每次显示页面时都检查登录状态
    this.checkLogin()
  },

  checkLogin() {
    const token = wx.getStorageSync('token')
    const userId = wx.getStorageSync('userId')
    const isLoggedIn = wx.getStorageSync('isLoggedIn')

    // 未登录或游客登录，都弹窗提示
    if (!token || !userId || !isLoggedIn) {
      wx.showModal({
        title: '提示',
        content: '会员功能需要登录，是否去登录？',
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

    this.fetchCards()
    this.fetchRules()
  },

  fetchCards() {
    const userId = wx.getStorageSync('userId')
    if (!userId) return
    getCards(userId).then(res => {
      this.setData({ cards: res || [] })
    }).catch(console.error)
  },

  fetchRules() {
    getRechargeRules().then(res => {
      this.setData({ rules: res || [] })
    }).catch(console.error)
  },

  showOpenCard() {
    this.setData({ showMask: true })
  },

  hideMask() {
    this.setData({ showMask: false, showRules: false })
  },

  selectCardType(e) {
    this.setData({ selectedCardType: e.currentTarget.dataset.type })
  },

  handleOpenCard() {
    const userId = wx.getStorageSync('userId')
    const { selectedCardType } = this.data
    if (!userId) return

    const cardNameMap = {
      'GOLDEN': '金卡',
      'SILVER': '银卡',
      'ORDINARY': '普卡'
    }
    const cardName = cardNameMap[selectedCardType] || '普卡'

    openCard(userId, selectedCardType, cardName).then(() => {
      wx.showToast({ title: '办卡成功', icon: 'success' })
      this.setData({ showMask: false })
      this.fetchCards()
    }).catch(err => {
      console.error(err)
      wx.showToast({ title: '办卡失败', icon: 'none' })
    })
  },

  showRecharge() {
    this.setData({ showRules: true })
  },

  hideRecharge() {
    this.setData({ showRules: false, selectedRule: null })
  },

  selectRule(e) {
    this.setData({ selectedRule: e.currentTarget.dataset.item })
  },

  handleRecharge() {
    const userId = wx.getStorageSync('userId')
    const { cards, selectedRule } = this.data
    if (!selectedRule) {
      wx.showToast({ title: '请选择充值金额', icon: 'none' })
      return
    }
    if (!cards || cards.length === 0) {
      wx.showToast({ title: '请先办理会员卡', icon: 'none' })
      return
    }

    recharge(userId, cards[0].id, selectedRule.id).then(() => {
      wx.showToast({ title: '充值成功', icon: 'success' })
      this.setData({ showRules: false, selectedRule: null })
      this.fetchCards()
    }).catch(err => {
      console.error(err)
      wx.showToast({ title: '充值失败', icon: 'none' })
    })
  }
})
