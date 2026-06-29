var bookApi = require('../../api/index').bookApi;
var borrowApi = require('../../api/index').borrowApi;
var favoriteApi = require('../../api/index').favoriteApi;
var commentApi = require('../../api/index').commentApi;

Page({
  data: {
    bookId: '',
    book: { name: '加载中...' },
    comments: [],
    isFavorited: false,
    showCommentModal: false,
    commentContent: ''
  },

  onLoad: function(options) {
    var bookId = options.bookId;
    console.log('[book-detail] onLoad bookId=' + bookId);
    if (bookId) {
      this.setData({ bookId: bookId });
      this.reloadAll();
    }
  },

  // 关键：每次页面显示都重新加载
  onShow: function() {
    var pages = getCurrentPages();
    var currentPage = pages[pages.length - 1];
    var options = currentPage.options || {};
    var bookId = options.bookId;
    console.log('[book-detail] onShow bookId=' + bookId + ' current=' + this.data.bookId);
    if (bookId && bookId !== this.data.bookId) {
      this.setData({
        bookId: bookId,
        book: { name: '加载中...' },
        comments: [],
        isFavorited: false
      });
      this.reloadAll();
    }
  },

  reloadAll: function() {
    var that = this;
    var id = this.data.bookId;
    if (!id) return;
    wx.showLoading({ title: '加载中...' });

    // 加载书籍详情
    bookApi.detail(id).then(function(res) {
      var book = res.data || {};
      console.log('[book-detail] loaded book:' + book.name + ' author:' + book.author + ' stock:' + book.stock);
      that.setData({ book: book });
    }).catch(function(e) {
      console.error('[book-detail] load book failed', e);
      that.setData({ book: { name: '加载失败', description: '请检查网络' } });
    });

    // 加载评论
    commentApi.list(id).then(function(res) {
      var list = res.data || [];
      that.setData({ comments: list });
    }).catch(function() {});

    // 检查收藏
    if (getApp().globalData.token) {
      favoriteApi.check(id).then(function(res) {
        that.setData({ isFavorited: res.data === true });
      }).catch(function() {});
    }

    wx.hideLoading();
  },

  toggleFavorite: function() {
    var that = this;
    if (!getApp().globalData.token) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    favoriteApi.toggle(this.data.bookId).then(function() {
      var s = !that.data.isFavorited;
      that.setData({ isFavorited: s });
      wx.showToast({ title: s ? '已收藏' : '已取消', icon: 'success' });
    }).catch(function() {
      wx.showToast({ title: '操作失败', icon: 'none' });
    });
  },

  borrowBook: function() {
    var that = this;
    if (!getApp().globalData.token) {
      wx.showModal({
        title: '提示', content: '请先登录后再借书',
        confirmText: '去登录',
        success: function(r) { if (r.confirm) wx.switchTab({ url: '/pages/profile/profile' }); }
      });
      return;
    }
    if (!this.data.book.stock || this.data.book.stock <= 0) {
      wx.showToast({ title: '库存不足', icon: 'none' });
      return;
    }
    wx.showModal({
      title: '确认借阅',
      content: '借阅《' + this.data.book.name + '》？',
      success: function(r) {
        if (!r.confirm) return;
        wx.showLoading({ title: '借阅中...' });
        borrowApi.borrow(that.data.bookId).then(function() {
          wx.hideLoading();
          wx.showToast({ title: '借阅成功', icon: 'success' });
          var b = that.data.book;
          b.stock = (b.stock || 0) - 1;
          that.setData({ book: b });
        }).catch(function() {
          wx.hideLoading();
          wx.showToast({ title: '借阅失败', icon: 'none' });
        });
      }
    });
  },

  focusComment: function() {
    if (!getApp().globalData.token) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }
    this.setData({ showCommentModal: true, commentContent: '' });
  },
  hideCommentModal: function() { this.setData({ showCommentModal: false }); },
  stopPropagation: function() {},
  onCommentInput: function(e) { this.setData({ commentContent: e.detail.value }); },

  submitComment: function() {
    var that = this;
    var c = this.data.commentContent.trim();
    if (!c) { wx.showToast({ title: '请输入内容', icon: 'none' }); return; }
    wx.showLoading({ title: '发表中...' });
    commentApi.add(this.data.bookId, c).then(function() {
      wx.hideLoading();
      wx.showToast({ title: '评论成功', icon: 'success' });
      that.setData({ showCommentModal: false, commentContent: '' });
      // 重新加载评论
      commentApi.list(that.data.bookId).then(function(res) {
        that.setData({ comments: res.data || [] });
      });
    }).catch(function() {
      wx.hideLoading();
      wx.showToast({ title: '评论失败', icon: 'none' });
    });
  }
});
