import { getProductList } from '../../api/product'

Page({
  data: {
    products: []
  },

  onLoad() {
    this.fetchData()
  },

  fetchData() {
    getProductList().then(res => {
      this.setData({ products: res })
    }).catch(console.error)
  },

  goToBuy(e) {
    const item = e.currentTarget.dataset.item
    wx.showToast({ title: `购买 ${item.name}`, icon: 'none' })
    // TODO: 跳转订单确认页
  }
})
