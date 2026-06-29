import { reactive } from 'vue'
import { userApi } from '../api/index.js'

const store = reactive({
  token: uni.getStorageSync('token') || '',
  userInfo: uni.getStorageSync('userInfo') ? JSON.parse(uni.getStorageSync('userInfo')) : null,
  isLoggedIn: !!uni.getStorageSync('token'),

  /**
   * 微信登录
   * @param {string} openid
   */
  async login(openid) {
    try {
      const data = await userApi.wxLogin(openid)
      store.token = data.token
      store.userInfo = data.userInfo || { openid: openid }
      store.isLoggedIn = true
      uni.setStorageSync('token', data.token)
      uni.setStorageSync('userInfo', JSON.stringify(store.userInfo))
      getApp().globalData.token = data.token
      return data
    } catch (e) {
      throw e
    }
  },

  /**
   * 退出登录
   */
  logout() {
    store.token = ''
    store.userInfo = null
    store.isLoggedIn = false
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
    getApp().globalData.token = ''
    uni.reLaunch({ url: '/pages/index/index' })
  },

  /**
   * 检查登录状态，未登录跳转登录页
   * @returns {boolean} 是否已登录
   */
  checkLogin() {
    if (!store.isLoggedIn) {
      uni.showToast({ title: '请先登录', icon: 'none' })
      uni.switchTab({ url: '/pages/profile/profile' })
      return false
    }
    return true
  },

  /**
   * 刷新用户信息
   */
  updateUserInfo(info) {
    store.userInfo = { ...store.userInfo, ...info }
    uni.setStorageSync('userInfo', JSON.stringify(store.userInfo))
  }
})

export default store
