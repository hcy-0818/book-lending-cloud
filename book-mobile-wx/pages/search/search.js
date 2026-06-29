const { bookApi } = require('../../api/index');

Page({
  data: {
    keyword: '',
    resultList: [],
    historyList: [],
    loading: false,
    searched: false
  },

  onLoad() {
    this.loadHistory();
  },

  /** 加载搜索历史 */
  loadHistory() {
    const history = wx.getStorageSync('searchHistory') || [];
    this.setData({ historyList: history });
  },

  /** 保存搜索历史 */
  saveHistory(keyword) {
    let history = wx.getStorageSync('searchHistory') || [];
    // 去重
    history = history.filter(item => item !== keyword);
    // 插到最前面
    history.unshift(keyword);
    // 最多保留10条
    if (history.length > 10) {
      history = history.slice(0, 10);
    }
    wx.setStorageSync('searchHistory', history);
    this.setData({ historyList: history });
  },

  /** 输入搜索 */
  onInput(e) {
    this.setData({ keyword: e.detail.value, searched: false });
  },

  /** 执行搜索 */
  onSearch() {
    const keyword = this.data.keyword.trim();
    if (!keyword) {
      wx.showToast({ title: '请输入搜索关键词', icon: 'none' });
      return;
    }

    this.saveHistory(keyword);
    this.setData({ loading: true, searched: true });

    bookApi.search(keyword).then(res => {
      this.setData({
        resultList: res.data.records || res.data || [],
        loading: false
      });
    }).catch(() => {
      // 模拟搜索
      const mockResults = [];
      if (keyword.includes('红') || keyword.includes('楼')) {
        mockResults.push({ id: 1, name: '红楼梦', author: '曹雪芹', publisher: '人民文学出版社', image: '', stock: 3 });
      }
      if (keyword.includes('三体') || keyword.includes('刘慈')) {
        mockResults.push({ id: 2, name: '三体', author: '刘慈欣', publisher: '重庆出版社', image: '', stock: 5 });
      }
      this.setData({
        resultList: mockResults,
        loading: false
      });
    });
  },

  /** 点击搜索历史 */
  searchHistory(e) {
    const keyword = e.currentTarget.dataset.keyword;
    this.setData({ keyword: keyword });
    this.onSearch();
  },

  /** 清除输入 */
  clearInput() {
    this.setData({ keyword: '', resultList: [], searched: false });
  },

  /** 清除历史 */
  clearHistory() {
    wx.showModal({
      title: '提示',
      content: '确认清除搜索历史？',
      success: (res) => {
        if (res.confirm) {
          wx.removeStorageSync('searchHistory');
          this.setData({ historyList: [] });
        }
      }
    });
  },

  /** 跳转详情 */
  goDetail(e) {
    const bookId = e.currentTarget.dataset.bookId;
    wx.navigateTo({
      url: '/pages/book-detail/book-detail?bookId=' + bookId
    });
  },

  /** 返回 */
  goBack() {
    wx.navigateBack();
  }
});
