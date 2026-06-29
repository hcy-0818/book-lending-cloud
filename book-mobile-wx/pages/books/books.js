var bookApi = require('../../api/index').bookApi;

Page({
  data: {
    keyword: '',
    categories: [],
    currentCategory: '',
    bookList: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false,
    firstLoad: true
  },

  onLoad: function() {
    this.initCategories();
    this.loadBooks();
  },

  onShow: function() {
    // 从详情页返回时刷新库存
    console.log('[books] onShow, listLen=' + this.data.bookList.length);
    if (this.data.bookList.length > 0) {
      console.log('[books] reloading page 1');
      this.setData({ page: 1, bookList: [], hasMore: true });
      this.loadBooks();
    }
  },

  onPullDownRefresh: function() {
    this.setData({ page: 1, bookList: [], hasMore: true });
    this.loadBooks();
    wx.stopPullDownRefresh();
  },

  onReachBottom: function() {
    if (this.data.hasMore && !this.data.loading) this.loadBooks();
  },

  initCategories: function() {
    this.setData({ categories: [
      { id: 1, name: '全部', value: '' },
      { id: 2, name: '计算机科学', value: '计算机科学' },
      { id: 3, name: '编程语言', value: '编程语言' },
      { id: 4, name: '计算机网络', value: '计算机网络' },
      { id: 5, name: '计算机硬件', value: '计算机硬件' },
      { id: 6, name: '软件设计', value: '软件设计' }
    ]});
  },

  loadBooks: function() {
    var that = this;
    if (this.data.loading) return;
    this.setData({ loading: true });
    bookApi.list({
      keyword: this.data.keyword,
      category: this.data.currentCategory,
      pageNum: this.data.page,
      pageSize: this.data.size
    }).then(function(res) {
      var records = (res.data && res.data.records) ? res.data.records : [];
      var list = that.data.page === 1 ? records : that.data.bookList.concat(records);
      that.setData({
        bookList: list,
        page: that.data.page + 1,
        hasMore: records.length >= that.data.size,
        loading: false
      });
    }).catch(function(e) {
      console.error('[books] fail', e);
      that.setData({ loading: false });
    });
  },

  onSearchInput: function(e) { this.setData({ keyword: e.detail.value }); },
  onSearch: function() {
    this.setData({ page: 1, bookList: [], hasMore: true });
    this.loadBooks();
  },

  onCategoryChange: function(e) {
    var val = e.currentTarget.dataset.category;
    this.setData({ currentCategory: (val === '') ? '' : val, page: 1, bookList: [], hasMore: true });
    this.loadBooks();
  },

  goDetail: function(e) {
    var bookId = e.currentTarget.dataset.bookId;
    wx.navigateTo({ url: '/pages/book-detail/book-detail?bookId=' + bookId });
  },

  goSearch: function() {
    wx.navigateTo({ url: '/pages/search/search' });
  }
});
