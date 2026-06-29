<template>
  <view class="container">
    <!-- 分类筛选 -->
    <scroll-view class="category-bar" scroll-x :show-scrollbar="false">
      <view class="category-list">
        <view class="category-tag" :class="{ active: currentCategory === '' }"
          @click="onCategoryChange('')">
          <text>全部</text>
        </view>
        <view class="category-tag" :class="{ active: currentCategory === item }"
          v-for="(item, index) in categories" :key="index"
          @click="onCategoryChange(item)">
          <text>{{ item }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- 主题列表 -->
    <view class="topic-list" v-if="topics.length > 0">
      <view class="topic-card" v-for="(topic, index) in topics" :key="index"
        @click="goDetail(topic.id)">
        <image class="topic-cover" :src="topic.cover" mode="aspectFill" />
        <view class="topic-info">
          <text class="topic-title">{{ topic.title }}</text>
          <text class="topic-category">{{ topic.category }}</text>
          <view class="topic-meta">
            <text class="meta-item">💬 {{ topic.commentCount || 0 }} 评论</text>
            <text class="meta-item">{{ topic.createTime }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 加载更多 -->
    <view v-if="loading" class="loading-more">
      <text>加载中...</text>
    </view>
    <view v-else-if="noMore && topics.length > 0" class="loading-more">
      <text>—— 没有更多了 ——</text>
    </view>

    <!-- 空状态 -->
    <view v-if="!loading && topics.length === 0" class="empty-state">
      <text class="empty-icon">💬</text>
      <text class="empty-text">暂无讨论主题</text>
    </view>

    <!-- 底部安全距离 -->
    <view class="safe-bottom"></view>
  </view>
</template>

<script>
import { discussApi } from '../../api/index.js'

export default {
  data() {
    return {
      currentCategory: '',
      categories: ['兴趣小组', '学术探讨', '寻章摘句'],
      topics: [],
      page: 1,
      pageSize: 10,
      loading: false,
      noMore: false
    }
  },
  onLoad() {
    this.loadTopics()
  },
  onPullDownRefresh() {
    this.page = 1
    this.noMore = false
    this.loadTopics(true).then(() => {
      uni.stopPullDownRefresh()
    })
  },
  onReachBottom() {
    if (!this.loading && !this.noMore) {
      this.loadMore()
    }
  },
  methods: {
    async loadTopics(reset = false) {
      if (this.loading) return
      this.loading = true
      if (reset) this.topics = []
      try {
        const params = {
          page: this.page,
          pageSize: this.pageSize
        }
        if (this.currentCategory) params.category = this.currentCategory
        const data = await discussApi.topicList(params)
        const list = Array.isArray(data) ? data : (data.records || data.list || [])
        if (reset) {
          this.topics = list
        } else {
          this.topics = this.topics.concat(list)
        }
        this.noMore = list.length < this.pageSize
      } catch (e) {
        console.error('加载主题失败:', e)
        uni.showToast({ title: e.message || '加载失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async loadMore() {
      this.page++
      await this.loadTopics()
    },
    onCategoryChange(category) {
      this.currentCategory = category
      this.page = 1
      this.noMore = false
      this.loadTopics(true)
    },
    goDetail(topicId) {
      uni.navigateTo({ url: '/pages/topic-detail/topic-detail?topicId=' + topicId })
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 分类筛选 */
.category-bar {
  background-color: #fff;
  padding: 15rpx 30rpx;
  white-space: nowrap;
  border-bottom: 1rpx solid #f0f0f0;
}
.category-list {
  display: flex;
  flex-direction: row;
}
.category-tag {
  display: inline-block;
  padding: 12rpx 24rpx;
  margin-right: 16rpx;
  border-radius: 30rpx;
  background-color: #f5f5f5;
  font-size: 24rpx;
  color: #666;
  flex-shrink: 0;
}
.category-tag.active {
  background-color: #409EFF;
  color: #fff;
}

/* 主题列表 */
.topic-list {
  padding: 20rpx 30rpx;
}
.topic-card {
  display: flex;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.topic-cover {
  width: 140rpx;
  height: 140rpx;
  border-radius: 12rpx;
  background-color: #f0f0f0;
  flex-shrink: 0;
}
.topic-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.topic-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.topic-category {
  font-size: 24rpx;
  color: #409EFF;
  background-color: #e6f0ff;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
  display: inline-block;
  width: fit-content;
}
.topic-meta {
  display: flex;
  justify-content: space-between;
}
.meta-item {
  font-size: 22rpx;
  color: #bbb;
}

/* 加载更多 */
.loading-more {
  text-align: center;
  padding: 30rpx;
  font-size: 26rpx;
  color: #999;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 120rpx 0;
}
.empty-icon {
  font-size: 80rpx;
}
.empty-text {
  display: block;
  font-size: 28rpx;
  color: #999;
  margin-top: 20rpx;
}

.safe-bottom {
  height: 20rpx;
}
</style>
