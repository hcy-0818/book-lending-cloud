<template>
  <view class="container">
    <!-- 主题信息 -->
    <view class="topic-header">
      <image class="topic-cover" :src="topic.cover" mode="aspectFill" />
      <view class="topic-overlay">
        <text class="topic-title">{{ topic.title }}</text>
        <text class="topic-category-tag">{{ topic.category }}</text>
      </view>
    </view>

    <!-- 评论列表 -->
    <view class="comment-section">
      <text class="section-title">全部评论 ({{ comments.length }})</text>

      <view v-if="loading" class="loading-tip">
        <text>加载中...</text>
      </view>

      <view v-else-if="comments.length > 0">
        <view class="comment-card" v-for="(item, index) in comments" :key="index">
          <view class="comment-row">
            <image class="comment-avatar" :src="item.avatar || '/static/default-avatar.png'" mode="aspectFill" />
            <view class="comment-body">
              <view class="comment-header">
                <text class="comment-nickname">{{ item.nickname || item.username || '匿名用户' }}</text>
                <text class="comment-time">{{ item.createTime }}</text>
              </view>
              <text class="comment-content">{{ item.content }}</text>
            </view>
          </view>
          <view class="comment-actions">
            <view class="like-btn" :class="{ liked: item.isLiked }"
              @click="doLike(item.id, index)">
              <text>{{ item.isLiked ? '❤️' : '🤍' }} {{ item.likeCount || 0 }}</text>
            </view>
          </view>
        </view>
      </view>

      <view v-else class="empty-comment">
        <text>暂无评论，快来发表看法吧~</text>
      </view>
    </view>

    <!-- 底部发表评论 -->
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
import { discussApi } from '../../api/index.js'
import store from '../../store/index.js'

export default {
  data() {
    return {
      topicId: null,
      topic: {},
      comments: [],
      commentText: '',
      loading: false
    }
  },
  onLoad(options) {
    this.topicId = Number(options.topicId) || 0
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      uni.showLoading({ title: '加载中...' })
      try {
        const [topicData, commentData] = await Promise.all([
          discussApi.topicDetail(this.topicId),
          discussApi.commentList(this.topicId).catch(() => [])
        ])
        this.topic = topicData || {}
        this.comments = Array.isArray(commentData) ? commentData : (commentData.records || commentData.list || [])
      } catch (e) {
        console.error('加载主题详情失败:', e)
        uni.showToast({ title: e.message || '加载失败', icon: 'none' })
      } finally {
        this.loading = false
        uni.hideLoading()
      }
    },
    async doLike(commentId, index) {
      if (!store.checkLogin()) return
      try {
        await discussApi.like(commentId)
        const comment = this.comments[index]
        if (comment.isLiked) {
          comment.isLiked = false
          comment.likeCount = Math.max(0, (comment.likeCount || 1) - 1)
        } else {
          comment.isLiked = true
          comment.likeCount = (comment.likeCount || 0) + 1
        }
      } catch (e) {
        uni.showToast({ title: e.message || '操作失败', icon: 'none' })
      }
    },
    async submitComment() {
      if (!this.commentText.trim()) return
      if (!store.checkLogin()) return
      try {
        uni.showLoading({ title: '发送中...' })
        await discussApi.commentAdd({
          topicId: this.topicId,
          content: this.commentText.trim()
        })
        uni.showToast({ title: '评论成功', icon: 'success' })
        this.commentText = ''
        this.loadData()
      } catch (e) {
        uni.showToast({ title: e.message || '评论失败', icon: 'none' })
      } finally {
        uni.hideLoading()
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

/* 主题头部 */
.topic-header {
  width: 100%;
  height: 340rpx;
  position: relative;
}
.topic-cover {
  width: 100%;
  height: 100%;
}
.topic-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 40rpx 30rpx 24rpx;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.6));
}
.topic-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  display: block;
  margin-bottom: 12rpx;
}
.topic-category-tag {
  font-size: 22rpx;
  color: #fff;
  background-color: rgba(64, 158, 255, 0.8);
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
}

/* 评论区 */
.comment-section {
  padding: 20rpx 30rpx;
}
.section-title {
  display: block;
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 20rpx;
}
.loading-tip {
  text-align: center;
  padding: 60rpx 0;
  font-size: 26rpx;
  color: #999;
}

/* 评论卡片 */
.comment-card {
  background-color: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.comment-row {
  display: flex;
}
.comment-avatar {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  background-color: #f0f0f0;
  flex-shrink: 0;
}
.comment-body {
  flex: 1;
  margin-left: 18rpx;
}
.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10rpx;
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
}
.comment-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 16rpx;
  padding-top: 16rpx;
  border-top: 1rpx solid #f5f5f5;
}
.like-btn {
  font-size: 26rpx;
  color: #999;
  padding: 6rpx 12rpx;
}
.like-btn.liked {
  color: #ff4d4f;
}
.empty-comment {
  text-align: center;
  padding: 60rpx 0;
  font-size: 26rpx;
  color: #999;
}

/* 底部发表评论 */
.comment-input-bar {
  display: flex;
  align-items: center;
  padding: 16rpx 30rpx;
  background-color: #fff;
  border-top: 1rpx solid #f0f0f0;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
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
  height: 100rpx;
}
</style>
