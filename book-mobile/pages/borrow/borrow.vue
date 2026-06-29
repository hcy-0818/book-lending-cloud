<template>
  <view class="container">
    <!-- 借阅状态 Tab -->
    <view class="tab-bar">
      <view class="tab-item" :class="{ active: currentTab === 'current' }"
        @click="switchTab('current')">
        <text>借阅中</text>
      </view>
      <view class="tab-item" :class="{ active: currentTab === 'history' }"
        @click="switchTab('history')">
        <text>已归还</text>
      </view>
    </view>

    <!-- 借阅中列表 -->
    <view class="list-container" v-if="currentTab === 'current'">
      <view v-if="loading" class="loading-tip">
        <text>加载中...</text>
      </view>
      <view v-else-if="currentList.length > 0">
        <view class="borrow-card" v-for="(item, index) in currentList" :key="index">
          <image class="borrow-cover" :src="item.bookCover" mode="aspectFill" />
          <view class="borrow-info">
            <text class="borrow-title">{{ item.bookName }}</text>
            <text class="borrow-date">借阅时间：{{ item.borrowTime }}</text>
            <text class="borrow-due">应还时间：{{ item.dueTime }}</text>
            <view class="borrow-status-tag status-borrowing">
              <text>借阅中</text>
            </view>
          </view>
          <button class="btn-return" @click="doReturn(item.id)">还书</button>
        </view>
      </view>
      <view v-else class="empty-state">
        <text class="empty-icon">📚</text>
        <text class="empty-text">暂无进行中的借阅</text>
      </view>
    </view>

    <!-- 已归还列表 -->
    <view class="list-container" v-if="currentTab === 'history'">
      <view v-if="loading" class="loading-tip">
        <text>加载中...</text>
      </view>
      <view v-else-if="historyList.length > 0">
        <view class="borrow-card" v-for="(item, index) in historyList" :key="index">
          <image class="borrow-cover" :src="item.bookCover" mode="aspectFill" />
          <view class="borrow-info">
            <text class="borrow-title">{{ item.bookName }}</text>
            <text class="borrow-date">借阅时间：{{ item.borrowTime }}</text>
            <text class="borrow-return-date">归还时间：{{ item.returnTime }}</text>
            <view class="borrow-status-tag status-returned">
              <text>已归还</text>
            </view>
          </view>
        </view>
      </view>
      <view v-else class="empty-state">
        <text class="empty-icon">📭</text>
        <text class="empty-text">暂无归还记录</text>
      </view>
    </view>

    <!-- 底部安全距离 -->
    <view class="safe-bottom"></view>
  </view>
</template>

<script>
import { borrowApi } from '../../api/index.js'

export default {
  data() {
    return {
      currentTab: 'current',
      currentList: [],
      historyList: [],
      loading: false
    }
  },
  onLoad() {
    this.loadData()
  },
  methods: {
    switchTab(tab) {
      this.currentTab = tab
      this.loadData()
    },
    async loadData() {
      this.loading = true
      try {
        if (this.currentTab === 'current') {
          const data = await borrowApi.current()
          this.currentList = Array.isArray(data) ? data : (data.records || data.list || [])
        } else {
          const data = await borrowApi.history()
          this.historyList = Array.isArray(data) ? data : (data.records || data.list || [])
        }
      } catch (e) {
        console.error('加载借阅数据失败:', e)
        uni.showToast({ title: e.message || '加载失败', icon: 'none' })
      } finally {
        this.loading = false
      }
    },
    async doReturn(borrowId) {
      uni.showModal({
        title: '确认归还',
        content: '确定要归还这本书吗？',
        success: async (res) => {
          if (res.confirm) {
            try {
              uni.showLoading({ title: '归还中...' })
              await borrowApi.returnBook(borrowId)
              uni.showToast({ title: '归还成功', icon: 'success' })
              this.loadData()
            } catch (e) {
              uni.showToast({ title: e.message || '归还失败', icon: 'none' })
            } finally {
              uni.hideLoading()
            }
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* Tab 栏 */
.tab-bar {
  display: flex;
  background-color: #fff;
  padding: 0 60rpx;
}
.tab-item {
  flex: 1;
  text-align: center;
  padding: 24rpx 0;
  font-size: 30rpx;
  color: #666;
  position: relative;
}
.tab-item.active {
  color: #409EFF;
  font-weight: bold;
}
.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 6rpx;
  left: 50%;
  transform: translateX(-50%);
  width: 60rpx;
  height: 4rpx;
  background-color: #409EFF;
  border-radius: 2rpx;
}

/* 列表容器 */
.list-container {
  padding: 20rpx 30rpx;
}
.loading-tip {
  text-align: center;
  padding: 60rpx 0;
  font-size: 26rpx;
  color: #999;
}

/* 借阅卡片 */
.borrow-card {
  display: flex;
  align-items: center;
  background-color: #fff;
  border-radius: 16rpx;
  padding: 20rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.borrow-cover {
  width: 100rpx;
  height: 140rpx;
  border-radius: 8rpx;
  background-color: #f0f0f0;
  flex-shrink: 0;
}
.borrow-info {
  flex: 1;
  margin-left: 20rpx;
  display: flex;
  flex-direction: column;
}
.borrow-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333;
  margin-bottom: 8rpx;
}
.borrow-date, .borrow-due, .borrow-return-date {
  font-size: 24rpx;
  color: #999;
  margin-bottom: 4rpx;
}
.borrow-status-tag {
  display: inline-block;
  margin-top: 8rpx;
}
.borrow-status-tag text {
  font-size: 22rpx;
  padding: 4rpx 16rpx;
  border-radius: 20rpx;
}
.status-borrowing text {
  background-color: #e6f0ff;
  color: #409EFF;
}
.status-returned text {
  background-color: #e6f7e6;
  color: #52c41a;
}

/* 还书按钮 */
.btn-return {
  width: 120rpx;
  height: 64rpx;
  line-height: 64rpx;
  font-size: 24rpx;
  border-radius: 32rpx;
  background-color: #409EFF;
  color: #fff;
  border: none;
  padding: 0;
  flex-shrink: 0;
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
