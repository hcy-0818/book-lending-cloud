<template>
  <view class="container">
    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input-box">
        <text class="search-icon">🔍</text>
        <input class="search-input" type="text" v-model="keyword" placeholder="输入书名搜索..."
          confirm-type="search" @confirm="onSearch" />
      </view>
    </view>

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

    <!-- 书籍列表 -->
    <view class="book-list" v-if="books.length > 0">
      <view class="book-card" v-for="(book, index) in books" :key="index"
        @click="goDetail(book.id)">
        <image class="book-cover" :src="book.cover" mode="aspectFill" />
        <view class="book-info">
          <text class="book-title">{{ book.title }}</text>
          <text class="book-author">作者：{{ book.author }}</text>
          <text class="book-publisher">出版社：{{ book.publisher || '未知' }}</text>
          <view class="book-status">
            <text class="status-tag" :class="book.stock > 0 ? 'available' : 'unavailable'">
              {{ book.stock > 0 ? '可借 (' + book.stock + ')' : '已借完' }}
            </text>
          </view>
        </view>
      </view>
    </view>

    <!-- 加载更多 -->
    <view v-if="loading" class="loading-more">
      <text>加载中...</text>
    </view>
    <view v-else-if="noMore && books.length > 0" class="loading-more">
      <text>—— 没有更多了 ——</text>
    </view>

    <!-- 空状态 -->
    <view v-if="!loading && books.length === 0" class="empty-state">
      <text class="empty-icon">📚</text>
      <text class="empty-text">暂无图书</text>
    </view>

    <!-- 底部安全距离 -->
    <view class="safe-bottom"></view>
  </view>
</template>

<script>
import { bookApi } from '../../api/index.js'

export default {
  data() {
    return {
      keyword: '',
      currentCategory: '',
      categories: ['计算机科学', '编程语言', '计算机网络', '计算机硬件', '软件设计', '数据库', '人工智能', '文学小说', '历史地理'],
      books: [],
      page: 1,
      pageSize: 10,
      loading: false,
      noMore: false
    }
  },
  onLoad() {
    this.loadBooks()
  },
  onPullDownRefresh() {
    this.page = 1
    this.noMore = false
    this.loadBooks(true).then(() => {
      uni.stopPullDownRefresh()
    })
  },
  onReachBottom() {
    if (!this.loading && !this.noMore) {
      this.loadMore()
    }
  },
  methods: {
    async loadBooks(reset = false) {
      if (this.loading) return
      this.loading = true
      if (reset) {
        this.books = []
      }
      try {
        const params = {
          page: this.page,
          pageSize: this.pageSize
        }
        if (this.keyword) params.keyword = this.keyword
        if (this.currentCategory) params.category = this.currentCategory
        const data = await bookApi.list(params)
        const list = Array.isArray(data) ? data : (data.records || data.list || [])
        if (reset) {
          this.books = list
        } else {
          this.books = this.books.concat(list)
        }
        this.noMore = list.length < this.pageSize
      } catch (e) {
        console.error('加载图书失败:', e)
        uni.showToast({ title: e.message || '加载失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async loadMore() {
      this.page++
      await this.loadBooks()
    },
    onSearch() {
      this.page = 1
      this.noMore = false
      this.loadBooks(true)
    },
    onCategoryChange(category) {
      this.currentCategory = category
      this.page = 1
      this.noMore = false
      this.loadBooks(true)
    },
    goDetail(bookId) {
      uni.navigateTo({ url: '/pages/book-detail/book-detail?bookId=' + bookId })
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
  padding: 20rpx 30rpx;
  background-color: #fff;
}
.search-input-box {
  display: flex;
  align-items: center;
  background-color: #f5f5f5;
  border-radius: 40rpx;
  padding: 16rpx 30rpx;
}
.search-icon {
  font-size: 28rpx;
  margin-right: 12rpx;
}
.search-input {
  flex: 1;
  font-size: 28rpx;
}

/* 分类筛选 */
.category-bar {
  background-color: #fff;
  padding: 10rpx 30rpx 20rpx;
  white-space: nowrap;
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

/* 书籍列表 */
.book-list {
  padding: 20rpx 30rpx;
}
.book-card {
  display: flex;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.book-cover {
  width: 160rpx;
  height: 220rpx;
  border-radius: 10rpx;
  background-color: #f0f0f0;
  flex-shrink: 0;
}
.book-info {
  flex: 1;
  margin-left: 24rpx;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}
.book-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.book-author {
  font-size: 26rpx;
  color: #666;
}
.book-publisher {
  font-size: 24rpx;
  color: #999;
}
.book-status {
  margin-top: 8rpx;
}
.status-tag {
  display: inline-block;
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
  font-size: 22rpx;
}
.status-tag.available {
  background-color: #e6f7e6;
  color: #52c41a;
}
.status-tag.unavailable {
  background-color: #fff1f0;
  color: #ff4d4f;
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

/* 底部安全距离 */
.safe-bottom {
  height: 20rpx;
}
</style>
