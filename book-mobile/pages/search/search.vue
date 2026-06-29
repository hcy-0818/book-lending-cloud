<template>
  <view class="container">
    <!-- 搜索输入框 -->
    <view class="search-bar">
      <view class="search-input-box">
        <text class="search-icon">🔍</text>
        <input class="search-input" type="text" v-model="keyword" placeholder="搜索图书..."
          focus confirm-type="search" @confirm="doSearch" />
        <text class="search-clear" v-if="keyword" @click="clearSearch">✕</text>
      </view>
      <text class="search-cancel" @click="goBack">取消</text>
    </view>

    <!-- 搜索历史 -->
    <view class="search-history" v-if="!keyword && searchHistory.length > 0">
      <view class="history-header">
        <text class="history-title">搜索历史</text>
        <text class="history-clear" @click="clearHistory">清除</text>
      </view>
      <view class="history-list">
        <view class="history-tag" v-for="(item, index) in searchHistory" :key="index"
          @click="onHistoryClick(item)">
          <text>{{ item }}</text>
        </view>
      </view>
    </view>

    <!-- 搜索结果 -->
    <view class="search-result" v-if="searched">
      <view v-if="results.length > 0">
        <view class="result-item" v-for="(book, index) in results" :key="index"
          @click="goDetail(book.id)">
          <image class="result-cover" :src="book.cover" mode="aspectFill" />
          <view class="result-info">
            <text class="result-title">{{ book.title }}</text>
            <text class="result-author">作者：{{ book.author }}</text>
            <text class="result-stock" :class="book.stock > 0 ? 'available' : 'unavailable'">
              {{ book.stock > 0 ? '可借 (' + book.stock + ' 册)' : '已借完' }}
            </text>
          </view>
        </view>
      </view>
      <view v-else class="empty-result">
        <text class="empty-icon">🔍</text>
        <text class="empty-text">未找到相关图书</text>
      </view>
    </view>

    <!-- 初始状态提示 -->
    <view class="search-hint" v-if="!searched">
      <text class="hint-text">输入书名搜索你想要的图书</text>
    </view>
  </view>
</template>

<script>
import { bookApi } from '../../api/index.js'

export default {
  data() {
    return {
      keyword: '',
      results: [],
      searched: false,
      searchHistory: []
    }
  },
  onLoad() {
    this.loadHistory()
  },
  methods: {
    loadHistory() {
      try {
        const history = uni.getStorageSync('search_history')
        this.searchHistory = history ? JSON.parse(history) : []
      } catch (e) {
        this.searchHistory = []
      }
    },
    saveHistory(keyword) {
      let history = [...this.searchHistory]
      history = history.filter(item => item !== keyword)
      history.unshift(keyword)
      if (history.length > 10) history = history.slice(0, 10)
      this.searchHistory = history
      uni.setStorageSync('search_history', JSON.stringify(history))
    },
    async doSearch() {
      if (!this.keyword.trim()) return
      uni.showLoading({ title: '搜索中...' })
      try {
        const data = await bookApi.search(this.keyword.trim())
        this.results = Array.isArray(data) ? data : (data.records || data.list || [])
        this.searched = true
        this.saveHistory(this.keyword.trim())
      } catch (e) {
        uni.showToast({ title: e.message || '搜索失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    clearSearch() {
      this.keyword = ''
      this.results = []
      this.searched = false
    },
    clearHistory() {
      this.searchHistory = []
      uni.removeStorageSync('search_history')
    },
    onHistoryClick(keyword) {
      this.keyword = keyword
      this.doSearch()
    },
    goDetail(bookId) {
      uni.navigateTo({ url: '/pages/book-detail/book-detail?bookId=' + bookId })
    },
    goBack() {
      uni.navigateBack()
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 搜索栏 */
.search-bar {
  display: flex;
  align-items: center;
  padding: 20rpx 30rpx;
  background-color: #fff;
}
.search-input-box {
  flex: 1;
  display: flex;
  align-items: center;
  background-color: #f5f5f5;
  border-radius: 40rpx;
  padding: 14rpx 24rpx;
}
.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}
.search-input {
  flex: 1;
  font-size: 28rpx;
}
.search-clear {
  font-size: 24rpx;
  color: #bbb;
  padding: 4rpx;
}
.search-cancel {
  font-size: 28rpx;
  color: #409EFF;
  margin-left: 20rpx;
  flex-shrink: 0;
}

/* 搜索历史 */
.search-history {
  padding: 30rpx;
}
.history-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20rpx;
}
.history-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333;
}
.history-clear {
  font-size: 26rpx;
  color: #999;
}
.history-list {
  display: flex;
  flex-wrap: wrap;
}
.history-tag {
  padding: 12rpx 24rpx;
  margin-right: 16rpx;
  margin-bottom: 16rpx;
  border-radius: 30rpx;
  background-color: #f0f0f0;
  font-size: 26rpx;
  color: #666;
}

/* 搜索结果 */
.search-result {
  padding: 20rpx 30rpx;
}
.result-item {
  display: flex;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
}
.result-cover {
  width: 120rpx;
  height: 160rpx;
  border-radius: 8rpx;
  background-color: #f0f0f0;
  flex-shrink: 0;
}
.result-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.result-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.result-author {
  font-size: 26rpx;
  color: #999;
}
.result-stock {
  font-size: 24rpx;
}
.result-stock.available {
  color: #52c41a;
}
.result-stock.unavailable {
  color: #ff4d4f;
}

/* 空状态 */
.empty-result {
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

/* 初始状态提示 */
.search-hint {
  text-align: center;
  padding: 120rpx 0;
}
.hint-text {
  font-size: 28rpx;
  color: #bbb;
}
</style>
