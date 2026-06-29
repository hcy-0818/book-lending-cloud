var borrowApi = require('../../api/index').borrowApi;

Page({
  data: {
    currentTab: 'borrowing',
    recordList: [],
    loading: false
  },

  onShow: function() {
    var app = getApp();
    if (!app.globalData.token) {
      wx.showToast({ title: '请先登录', icon: 'none', duration: 2000 });
      return;
    }
    this.loadRecords();
  },

  onPullDownRefresh: function() {
    this.loadRecords();
    wx.stopPullDownRefresh();
  },

  switchTab: function(e) {
    var tab = e.currentTarget.dataset.tab;
    if (tab === this.data.currentTab) return;
    this.setData({ currentTab: tab, recordList: [] });
    this.loadRecords();
  },

  loadRecords: function() {
    var that = this;
    var app = getApp();
    if (!app.globalData.token) return;
    this.setData({ loading: true });

    if (this.data.currentTab === 'borrowing') {
      borrowApi.current().then(function(res) {
        var list = res.data || [];
        console.log('[borrow] current API returned', list.length, 'items');
        if (list.length > 0) console.log('[borrow] first item:', JSON.stringify(list[0]));
        that.setData({ recordList: list, loading: false });
      }).catch(function() {
        that.setData({ recordList: [], loading: false });
      });
    } else {
      borrowApi.history().then(function(res) {
        that.setData({ recordList: res.data || [], loading: false });
      }).catch(function() {
        that.setData({ recordList: [], loading: false });
      });
    }
  },

  returnBook: function(e) {
    var that = this;
    var borrowId = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认还书',
      content: '确认归还该书？',
      success: function(r) {
        if (!r.confirm) return;
        wx.showLoading({ title: '归还中...' });
        borrowApi.return(borrowId).then(function() {
          wx.hideLoading();
          wx.showToast({ title: '归还成功', icon: 'success' });
          // 切到"已归还"tab 并刷新
          that.setData({ currentTab: 'returned', recordList: [] });
          borrowApi.history().then(function(res2) {
            that.setData({ recordList: res2.data || [] });
          });
        }).catch(function() {
          wx.hideLoading();
          wx.showToast({ title: '归还失败', icon: 'none' });
        });
      }
    });
  }
});
