<template>
  <view class="container">
    <!-- 封面 -->
    <view class="cover-section">
      <image class="cover-image" :src="book.cover" mode="aspectFill" />
    </view>

    <!-- 基本信息 -->
    <view class="info-card">
      <text class="book-title">{{ book.title }}</text>
      <view class="info-row">
        <text class="info-label">作者</text>
        <text class="info-value">{{ book.author }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">出版社</text>
        <text class="info-value">{{ book.publisher || '未知' }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">位置</text>
        <text class="info-value">{{ book.location || '未标注' }}</text>
      </view>
      <view class="info-row">
        <text class="info-label">库存</text>
        <text class="info-value" :class="book.stock > 0 ? 'stock-available' : 'stock-empty'">
          {{ book.stock > 0 ? '剩余 ' + book.stock + ' 册' : '已借完' }}
        </text>
      </view>
    </view>

    <!-- 图书介绍 -->
    <view class="info-card" v-if="book.description">
      <text class="section-title">📖 图书介绍</text>
      <text class="desc-text">{{ book.description }}</text>
    </view>

    <!-- 操作按钮 -->
    <view class="action-bar">
      <button class="btn-favorite" :class="{ favorited: isFavorited }"
        @click="toggleFavorite">
        {{ isFavorited ? '❤️ 已收藏' : '🤍 收藏' }}
      </button>
      <button class="btn-borrow" :disabled="book.stock <= 0 || hasBorrowed"
        @click="doBorrow">
        {{ hasBorrowed ? '已借阅' : (book.stock > 0 ? '我要借书' : '暂不可借') }}
      </button>
    </view>

    <!-- 评论区 -->
    <view class="comment-section">
      <text class="section-title">💬 读者评论 ({{ comments.length }})</text>

      <!-- 评论列表 -->
      <view v-if="comments.length > 0">
        <view class="comment-item" v-for="(item, index) in comments" :key="index">
          <view class="comment-header">
            <view class="comment-user">
              <image class="comment-avatar" :src="item.avatar || '/static/default-avatar.png'" mode="aspectFill" />
              <text class="comment-nickname">{{ item.nickname || item.username || '匿名读者' }}</text>
            </view>
            <text class="comment-time">{{ item.createTime }}</text>
          </view>
          <text class="comment-content">{{ item.content }}</text>
        </view>
      </view>
      <view v-else class="empty-comment">
        <text>暂无评论，快来发表第一条评论吧~</text>
      </view>
    </view>

    <!-- 发表评论 -->
    <view class="comment-input-bar">
      <input class="comment-input" type="text" v-model="commentText" placeholder="写下你的评论..."
        confirm-type="send" @confirm="submitComment" />
      <button class="btn-submit" @click="submitComment" :disabled="!commentText.trim()">发送</button>
    </view>

    <!-- 底部安全距离 -->
    <view class="safe-bottom"></view>
  </view>
</template>

<script>
import { bookApi, borrowApi, favoriteApi, commentApi } from '../../api/index.js'
import store from '../../store/index.js'

export default {
  data() {
    return {
      bookId: null,
      book: {},
      isFavorited: false,
      hasBorrowed: false,
      comments: [],
      commentText: ''
    }
  },
  onLoad(options) {
    this.bookId = Number(options.bookId) || 0
    this.loadData()
  },
  methods: {
    async loadData() {
      uni.showLoading({ title: '加载中...' })
      try {
        const [bookData, favData, commentData] = await Promise.all([
          bookApi.detail(this.bookId),
          store.isLoggedIn ? favoriteApi.check(this.bookId).catch(() => ({ favorited: false })) : Promise.resolve({ favorited: false }),
          commentApi.list(this.bookId).catch(() => [])
        ])
        this.book = bookData || {}
        this.isFavorited = favData && favData.favorited === true
        this.comments = Array.isArray(commentData) ? commentData : (commentData.records || commentData.list || [])
      } catch (e) {
        console.error('加载书籍详情失败:', e)
        uni.showToast({ title: e.message || '加载失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    async doBorrow() {
      if (!store.checkLogin()) return
      uni.showModal({
        title: '确认借阅',
        content: '确定要借阅《' + this.book.title + '》吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              await borrowApi.borrow(this.bookId)
              uni.showToast({ title: '借阅成功', icon: 'success' })
              this.hasBorrowed = true
              this.book.stock = Math.max(0, (this.book.stock || 1) - 1)
            } catch (e) {
              uni.showToast({ title: e.message || '借阅失败', icon: 'none' })
            }
          }
        }
      })
    },
    async toggleFavorite() {
      if (!store.checkLogin()) return
      try {
        const data = await favoriteApi.toggle(this.bookId)
        this.isFavorited = data.favorited || !this.isFavorited
        uni.showToast({ title: this.isFavorited ? '已收藏' : '已取消收藏', icon: 'success' })
      } catch (e) {
        uni.showToast({ title: e.message || '操作失败', icon: 'none' })
      }
    },
    async submitComment() {
      if (!this.commentText.trim()) return
      if (!store.checkLogin()) return
      try {
        await commentApi.add({ bookId: this.bookId, content: this.commentText.trim() })
        uni.showToast({ title: '评论成功', icon: 'success' })
        this.commentText = ''
        this.loadComments()
      } catch (e) {
        uni.showToast({ title: e.message || '评论失败', icon: 'none' })
      }
    },
    async loadComments() {
      try {
        const data = await commentApi.list(this.bookId)
        this.comments = Array.isArray(data) ? data : (data.records || data.list || [])
      } catch (e) {
        console.error('加载评论失败:', e)
      }
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 封面 */
.cover-section {
  width: 100%;
  height: 500rpx;
  background-color: #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: center;
}
.cover-image {
  width: 240rpx;
  height: 340rpx;
  border-radius: 12rpx;
  box-shadow: 0 8rpx 30rpx rgba(0, 0, 0, 0.15);
  background-color: #f0f0f0;
}

/* 信息卡片 */
.info-card {
  background-color: #fff;
  margin: 20rpx 30rpx;
  border-radius: 16rpx;
  padding: 30rpx;
}
.book-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333;
  display: block;
  margin-bottom: 24rpx;
  line-height: 1.4;
}
.info-row {
  display: flex;
  padding: 12rpx 0;
  border-bottom: 1rpx solid #f8f8f8;
}
.info-label {
  width: 120rpx;
  font-size: 28rpx;
  color: #999;
  flex-shrink: 0;
}
.info-value {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}
.stock-available {
  color: #52c41a;
  font-weight: bold;
}
.stock-empty {
  color: #ff4d4f;
}
.section-title {
  display: block;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.desc-text {
  font-size: 28rpx;
  color: #555;
  line-height: 1.8;
}

/* 操作按钮 */
.action-bar {
  display: flex;
  padding: 10rpx 30rpx;
  gap: 20rpx;
}
.btn-favorite {
  flex: 1;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 28rpx;
  border-radius: 40rpx;
  background-color: #fff;
  border: 2rpx solid #ddd;
  color: #666;
}
.btn-favorite.favorited {
  background-color: #fff1f0;
  border-color: #ff4d4f;
  color: #ff4d4f;
}
.btn-borrow {
  flex: 2;
  height: 80rpx;
  line-height: 80rpx;
  font-size: 28rpx;
  border-radius: 40rpx;
  background-color: #409EFF;
  color: #fff;
  border: none;
}
.btn-borrow[disabled] {
  background-color: #ccc;
  color: #fff;
}

/* 评论区 */
.comment-section {
  background-color: #fff;
  margin: 20rpx 30rpx;
  border-radius: 16rpx;
  padding: 30rpx;
}
.comment-item {
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;
}
.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12rpx;
}
.comment-user {
  display: flex;
  align-items: center;
}
.comment-avatar {
  width: 60rpx;
  height: 60rpx;
  border-radius: 50%;
  background-color: #f0f0f0;
  margin-right: 16rpx;
}
.comment-nickname {
  font-size: 26rpx;
  color: #333;
  font-weight: bold;
}
.comment-time {
  font-size: 22rpx;
  color: #bbb;
}
.comment-content {
  font-size: 28rpx;
  color: #555;
  line-height: 1.6;
  padding-left: 76rpx;
}
.empty-comment {
  text-align: center;
  padding: 40rpx 0;
  font-size: 26rpx;
  color: #999;
}

/* 发表评论输入栏 */
.comment-input-bar {
  display: flex;
  align-items: center;
  padding: 16rpx 30rpx;
  background-color: #fff;
  border-top: 1rpx solid #f0f0f0;
  margin: 0 30rpx 20rpx;
  border-radius: 16rpx;
}
.comment-input {
  flex: 1;
  height: 68rpx;
  background-color: #f5f5f5;
  border-radius: 34rpx;
  padding: 0 24rpx;
  font-size: 28rpx;
  margin-right: 16rpx;
}
.btn-submit {
  width: 120rpx;
  height: 68rpx;
  line-height: 68rpx;
  font-size: 26rpx;
  border-radius: 34rpx;
  background-color: #409EFF;
  color: #fff;
  border: none;
  padding: 0;
}
.btn-submit[disabled] {
  background-color: #ccc;
}

.safe-bottom {
  height: 20rpx;
}
</style>
