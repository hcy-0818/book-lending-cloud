const { homeApi } = require('../../api/index');

Page({
  data: {
    banners: [],
    notices: [],
    rules: [],
    expandedNoticeIndex: -1
  },

  onLoad() {
    this.loadBanners();
    this.loadNotices();
    this.loadRules();
  },

  onPullDownRefresh() {
    this.loadBanners();
    this.loadNotices();
    this.loadRules();
    wx.stopPullDownRefresh();
  },

  /** 加载轮播图 */
  loadBanners() {
    homeApi.banner().then(res => {
      this.setData({ banners: res.data || [] });
    }).catch(() => {
      // 使用模拟数据
      this.setData({
        banners: [
          { id: 1, imageUrl: '' },
          { id: 2, imageUrl: '' },
          { id: 3, imageUrl: '' }
        ]
      });
    });
  },

  /** 加载公告 */
  loadNotices() {
    homeApi.announcement().then(res => {
      this.setData({ notices: res.data || [] });
    }).catch(() => {
      this.setData({
        notices: [
          { id: 1, title: '图书馆开放时间调整通知', content: '自2024年1月1日起，图书馆开放时间调整为周一至周五 8:00-22:00，周六周日 9:00-18:00。', createTime: '2024-01-01' },
          { id: 2, title: '新书上架通知', content: '本月新上架图书200册，涵盖文学、科技、历史等多个领域，欢迎同学们前来借阅。', createTime: '2024-01-05' }
        ]
      });
    });
  },

  /** 加载借阅须知 */
  loadRules() {
    homeApi.rules().then(res => {
      this.setData({ rules: res.data || [] });
    }).catch(() => {
      this.setData({
        rules: [
          { id: 1, title: '借阅数量', content: '每位读者最多可同时借阅5本图书' },
          { id: 2, title: '借阅期限', content: '每本图书借阅期限为30天，可续借一次（15天）' },
          { id: 3, title: '逾期处理', content: '逾期未还按每天0.1元/本收取逾期费' },
          { id: 4, title: '图书保护', content: '请爱护图书，如有损坏或遗失需按原价赔偿' }
        ]
      });
    });
  },

  /** 展开/收起公告 */
  toggleNotice(e) {
    const index = e.currentTarget.dataset.index;
    this.setData({
      expandedNoticeIndex: this.data.expandedNoticeIndex === index ? -1 : index
    });
  },

  /** 跳转搜索页 */
  goSearch() {
    wx.navigateTo({
      url: '/pages/search/search'
    });
  }
});
