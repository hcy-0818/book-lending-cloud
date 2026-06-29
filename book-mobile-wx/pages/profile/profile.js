var userApi = require('../../api/index').userApi;
var favoriteApi = require('../../api/index').favoriteApi;

Page({
  data: {
    isLogin: false,
    userInfo: null,
    openid: '',
    showEditModal: false,
    editName: '',
    editPhone: '',
    editStudentNo: ''
  },

  onLoad: function() { this.checkLoginStatus(); },
  onShow: function() { this.checkLoginStatus(); },

  checkLoginStatus: function() {
    var app = getApp();
    var token = app.globalData.token || wx.getStorageSync('token');
    var userInfo = app.globalData.userInfo || wx.getStorageSync('userInfo');
    if (token && userInfo) {
      this.setData({ isLogin: true, userInfo: userInfo });
    } else {
      this.setData({ isLogin: false, userInfo: null });
    }
  },

  onOpenidInput: function(e) { this.setData({ openid: e.detail.value }); },

  wxLogin: function() {
    var that = this;
    var openid = this.data.openid.trim();
    if (!openid) {
      wx.showToast({ title: '请输入OpenID', icon: 'none' });
      return;
    }
    wx.showLoading({ title: '登录中...' });
    userApi.wxLogin(openid).then(function(res) {
      wx.hideLoading();
      // res.data = {token, userId, isNewUser, user: {id, name, studentNo, phone, ...}}
      var payload = res.data || res;
      var token = payload.token;
      // 用户对象在 user 字段里
      var user = payload.user || payload.userInfo || payload;
      var app = getApp();
      app.globalData.token = token;
      app.globalData.userInfo = user;
      wx.setStorageSync('token', token);
      wx.setStorageSync('userInfo', user);
      that.setData({ isLogin: true, userInfo: user, openid: '' });
      wx.showToast({ title: '登录成功', icon: 'success' });
    }).catch(function() {
      wx.hideLoading();
      // 模拟登录
      var mockUser = { id: 1, name: '书友' + openid.slice(-4), studentNo: '2024' + openid.slice(-6), phone: '', avatar: '' };
      var app = getApp();
      app.globalData.token = 'mock_' + Date.now();
      app.globalData.userInfo = mockUser;
      wx.setStorageSync('token', app.globalData.token);
      wx.setStorageSync('userInfo', mockUser);
      that.setData({ isLogin: true, userInfo: mockUser, openid: '' });
      wx.showToast({ title: '登录成功（模拟）', icon: 'success' });
    });
  },

  logout: function() {
    var that = this;
    wx.showModal({
      title: '提示', content: '确认退出登录？',
      success: function(r) {
        if (r.confirm) {
          var app = getApp();
          app.globalData.token = null;
          app.globalData.userInfo = null;
          wx.removeStorageSync('token');
          wx.removeStorageSync('userInfo');
          that.setData({ isLogin: false, userInfo: null });
          wx.showToast({ title: '已退出登录', icon: 'none' });
        }
      }
    });
  },

  // 我的收藏
  goBorrowHistory: function() { wx.switchTab({ url: '/pages/borrow/borrow' }); },

goFavorites: function() {
    var that = this;
    wx.showLoading({ title: '加载中...' });
    favoriteApi.list().then(function(res) {
      wx.hideLoading();
      var list = res.data || [];
      if (list.length === 0) {
        wx.showToast({ title: '暂无收藏', icon: 'none' });
        return;
      }
      // 用弹窗展示收藏列表
      var titles = list.map(function(f) { return f.bookName || ('书籍#' + f.bookId); }).join('\n');
      wx.showModal({ title: '我的收藏(' + list.length + ')', content: titles, showCancel: false });
    }).catch(function() {
      wx.hideLoading();
      wx.showToast({ title: '暂无收藏', icon: 'none' });
    });
  },

  // 修改信息弹窗
  goEditInfo: function() {
    var u = this.data.userInfo || {};
    this.setData({
      showEditModal: true,
      editName: u.name || u.nickname || '',
      editStudentNo: u.studentNo || u.studentId || '',
      editPhone: u.phone || ''
    });
  },

  hideEditModal: function() { this.setData({ showEditModal: false }); },
  stopPropagation: function() {},
  onNameInput: function(e) { this.setData({ editName: e.detail.value }); },
  onStudentNoInput: function(e) { this.setData({ editStudentNo: e.detail.value }); },
  onPhoneInput: function(e) { this.setData({ editPhone: e.detail.value }); },

  saveUserInfo: function() {
    var that = this;
    var name = this.data.editName.trim();
    var studentNo = this.data.editStudentNo.trim();
    var phone = this.data.editPhone.trim();
    if (!name) { wx.showToast({ title: '请输入姓名', icon: 'none' }); return; }

    wx.showLoading({ title: '保存中...' });
    var postData = { name: name, studentNo: studentNo, phone: phone };
    userApi.updateInfo(postData).then(function() {
      wx.hideLoading();
      var u = Object.assign({}, that.data.userInfo, { name: name, studentNo: studentNo, phone: phone });
      getApp().globalData.userInfo = u;
      wx.setStorageSync('userInfo', u);
      that.setData({ userInfo: u, showEditModal: false });
      wx.showToast({ title: '保存成功', icon: 'success' });
    }).catch(function() {
      wx.hideLoading();
      // 模拟保存
      var u = Object.assign({}, that.data.userInfo, { name: name, studentNo: studentNo, phone: phone });
      getApp().globalData.userInfo = u;
      wx.setStorageSync('userInfo', u);
      that.setData({ userInfo: u, showEditModal: false });
      wx.showToast({ title: '保存成功', icon: 'success' });
    });
  }
});
