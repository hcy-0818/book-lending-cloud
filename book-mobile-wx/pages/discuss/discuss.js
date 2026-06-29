const { discussApi } = require('../../api/index');

Page({
  data: {
    categories: [
      { label: '兴趣小组', value: '兴趣小组' },
      { label: '学术探讨', value: '学术探讨' },
      { label: '寻章摘句', value: '寻章摘句' }
    ],
    currentCategory: '兴趣小组',
    topicList: [],
    page: 1,
    size: 10,
    hasMore: true,
    loading: false
  },

  onLoad() {
    this.loadTopics();
  },

  onPullDownRefresh() {
    this.setData({ page: 1, topicList: [], hasMore: true });
    this.loadTopics();
    wx.stopPullDownRefresh();
  },

  onReachBottom() {
    if (this.data.hasMore && !this.data.loading) {
      this.loadTopics();
    }
  },

  /** 切换分类 */
  onCategoryChange(e) {
    const category = e.currentTarget.dataset.category;
    if (category === this.data.currentCategory) return;
    this.setData({
      currentCategory: category,
      page: 1,
      topicList: [],
      hasMore: true
    });
    this.loadTopics();
  },

  /** 加载话题列表 */
  loadTopics() {
    if (this.data.loading) return;
    this.setData({ loading: true });

    discussApi.topicList(this.data.currentCategory, this.data.page, this.data.size).then(res => {
      const list = res.data.records || res.data || [];
      const topicList = this.data.page === 1 ? list : this.data.topicList.concat(list);
      this.setData({
        topicList: topicList,
        page: this.data.page + 1,
        hasMore: list.length >= this.data.size,
        loading: false
      });
    }).catch(() => {
      // 模拟数据
      const mockTopics = this.getMockTopics();
      const start = (this.data.page - 1) * this.data.size;
      const list = mockTopics.slice(start, start + this.data.size);
      const topicList = this.data.page === 1 ? list : this.data.topicList.concat(list);
      this.setData({
        topicList: topicList,
        page: this.data.page + 1,
        hasMore: list.length >= this.data.size,
        loading: false
      });
    });
  },

  /** 跳转详情 */
  goDetail(e) {
    const topicId = e.currentTarget.dataset.topicId;
    wx.navigateTo({
      url: '/pages/topic-detail/topic-detail?topicId=' + topicId
    });
  },

  /** 模拟数据 */
  getMockTopics() {
    const allTopics = {
      '兴趣小组': [
        { id: 1, title: '大家最近在读什么书？分享一下读书心得', categoryName: '兴趣小组', image: '', commentCount: 12, likeCount: 28, createTime: '2024-01-16' },
        { id: 2, title: '科幻小说爱好者集合！推荐你心中的TOP3', categoryName: '兴趣小组', image: '', commentCount: 8, likeCount: 15, createTime: '2024-01-14' },
        { id: 3, title: '读书会线下活动报名帖', categoryName: '兴趣小组', image: '', commentCount: 25, likeCount: 42, createTime: '2024-01-12' }
      ],
      '学术探讨': [
        { id: 4, title: '关于《红楼梦》人物性格的多维度分析', categoryName: '学术探讨', image: '', commentCount: 6, likeCount: 18, createTime: '2024-01-15' },
        { id: 5, title: '量子力学入门读物推荐与讨论', categoryName: '学术探讨', image: '', commentCount: 4, likeCount: 10, createTime: '2024-01-13' }
      ],
      '寻章摘句': [
        { id: 6, title: '分享你最喜欢的一段文学描写', categoryName: '寻章摘句', image: '', commentCount: 20, likeCount: 35, createTime: '2024-01-16' },
        { id: 7, title: '"人生若只如初见"——纳兰词赏析', categoryName: '寻章摘句', image: '', commentCount: 9, likeCount: 22, createTime: '2024-01-11' }
      ]
    };
    return allTopics[this.data.currentCategory] || [];
  }
});
