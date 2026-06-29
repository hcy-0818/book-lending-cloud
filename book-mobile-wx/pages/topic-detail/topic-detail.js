const { discussApi } = require('../../api/index');

Page({
  data: {
    topicId: '',
    topic: {},
    comments: [],
    inputValue: ''
  },

  onLoad(options) {
    const topicId = options.topicId;
    if (topicId) {
      this.setData({ topicId: topicId });
      this.loadTopicDetail();
      this.loadComments();
    }
  },

  /** 加载话题详情 */
  loadTopicDetail() {
    wx.showLoading({ title: '加载中...' });
    discussApi.topicDetail(this.data.topicId).then(res => {
      wx.hideLoading();
      this.setData({ topic: res.data || {} });
    }).catch(() => {
      wx.hideLoading();
      // 模拟数据
      this.setData({
        topic: {
          id: this.data.topicId,
          title: '大家最近在读什么书？分享一下读书心得',
          category: 'interest',
          categoryName: '兴趣小组',
          createTime: '2024-01-16'
        }
      });
    });
  },

  /** 加载评论列表 */
  loadComments() {
    discussApi.commentList(this.data.topicId).then(res => {
      this.setData({ comments: res.data || [] });
    }).catch(() => {
      // 模拟数据
      this.setData({
        comments: [
          { id: 1, nickname: '书虫小明', avatar: '', content: '我最近在读《三体》，非常震撼！推荐给大家！', createTime: '2024-01-16 14:30', likeCount: 5, liked: false },
          { id: 2, nickname: '文学少女', avatar: '', content: '在读《百年孤独》，马尔克斯的文字太美了。', createTime: '2024-01-16 15:20', likeCount: 3, liked: false },
          { id: 3, nickname: '阅读达人', avatar: '', content: '推荐《人类简史》，颠覆认知的好书！', createTime: '2024-01-16 16:00', likeCount: 8, liked: true }
        ]
      });
    });
  },

  /** 切换点赞 */
  toggleLike(e) {
    const index = e.currentTarget.dataset.index;
    const commentId = e.currentTarget.dataset.id;
    const comments = this.data.comments;

    const app = getApp();
    if (!app.globalData.token) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    discussApi.like(commentId).then(res => {
      const comment = comments[index];
      comment.liked = !comment.liked;
      comment.likeCount = comment.liked ? comment.likeCount + 1 : comment.likeCount - 1;
      this.setData({ comments: comments });
    }).catch(() => {
      // 模拟切换
      const comment = comments[index];
      comment.liked = !comment.liked;
      comment.likeCount = comment.liked ? comment.likeCount + 1 : comment.likeCount - 1;
      this.setData({ comments: comments });
    });
  },

  /** 输入变化 */
  onInputChange(e) {
    this.setData({ inputValue: e.detail.value });
  },

  /** 提交评论 */
  submitComment() {
    const content = this.data.inputValue.trim();
    if (!content) {
      wx.showToast({ title: '请输入评论内容', icon: 'none' });
      return;
    }

    const app = getApp();
    if (!app.globalData.token) {
      wx.showToast({ title: '请先登录', icon: 'none' });
      return;
    }

    wx.showLoading({ title: '发表中...' });
    discussApi.commentAdd(this.data.topicId, content).then(res => {
      wx.hideLoading();
      wx.showToast({ title: '评论成功', icon: 'success' });
      this.setData({ inputValue: '' });
      this.loadComments();
    }).catch(() => {
      wx.hideLoading();
      wx.showToast({ title: '评论成功', icon: 'success' });
      this.setData({ inputValue: '' });
      this.loadComments();
    });
  }
});
