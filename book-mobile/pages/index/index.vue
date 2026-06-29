<template>
  <view class="container">
    <!-- 搜索栏 -->
    <view class="search-bar" @click="goSearch">
      <view class="search-input-box">
        <text class="search-icon">🔍</text>
        <text class="search-placeholder">搜索图书...</text>
      </view>
    </view>

    <!-- 轮播图 -->
    <swiper class="banner-swiper" v-if="banners.length > 0" indicator-dots autoplay circular
      interval="3000" duration="500" indicator-color="rgba(255,255,255,0.5)"
      indicator-active-color="#409EFF">
      <swiper-item v-for="(item, index) in banners" :key="index">
        <image class="banner-image" :src="item.imageUrl" mode="aspectFill"
          @error="onImageError" />
      </swiper-item>
    </swiper>
    <view v-else class="banner-placeholder">
      <text class="placeholder-text">暂无轮播图</text>
    </view>

    <!-- 图书馆公告 -->
    <view class="section-card">
      <view class="section-header">
        <text class="section-title">📢 图书馆公告</text>
      </view>
      <view v-if="announcements.length > 0">
        <view v-for="(item, index) in (showAllAnnouncement ? announcements : announcements.slice(0, 3))"
          :key="index" class="notice-item">
          <view class="notice-dot"></view>
          <text class="notice-text">{{ item.title }}</text>
        </view>
        <view v-if="announcements.length > 3" class="expand-btn" @click="showAllAnnouncement = !showAllAnnouncement">
          <text>{{ showAllAnnouncement ? '收起' : '展开全部' }}</text>
        </view>
      </view>
      <view v-else class="empty-tip">
        <text>暂无公告</text>
      </view>
    </view>

    <!-- 借阅须知 -->
    <view class="section-card">
      <view class="section-header">
        <text class="section-title">📋 借阅须知</text>
      </view>
      <view v-if="rules.length > 0">
        <view v-for="(item, index) in (showAllRules ? rules : rules.slice(0, 3))"
          :key="index" class="rule-item">
          <view class="rule-number">{{ index + 1 }}</view>
          <text class="rule-text">{{ item.title || item.content }}</text>
        </view>
        <view v-if="rules.length > 3" class="expand-btn" @click="showAllRules = !showAllRules">
          <text>{{ showAllRules ? '收起' : '展开全部' }}</text>
        </view>
      </view>
      <view v-else class="empty-tip">
        <text>暂无借阅须知</text>
      </view>
    </view>

    <!-- 底部安全距离 -->
    <view class="safe-bottom"></view>
  </view>
</template>

<script>
import { homeApi } from '../../api/index.js'

export default {
  data() {
    return {
      banners: [],
      announcements: [],
      rules: [],
      showAllAnnouncement: false,
      showAllRules: false
    }
  },
  onLoad() {
    this.loadData()
  },
  onPullDownRefresh() {
    this.loadData().then(() => {
      uni.stopPullDownRefresh()
    })
  },
  methods: {
    async loadData() {
      uni.showLoading({ title: '加载中...' })
      try {
        const [bannerData, announcementData, rulesData] = await Promise.all([
          homeApi.banner().catch(() => []),
          homeApi.announcement().catch(() => []),
          homeApi.rules().catch(() => [])
        ])
        this.banners = Array.isArray(bannerData) ? bannerData : []
        this.announcements = Array.isArray(announcementData) ? announcementData : []
        this.rules = Array.isArray(rulesData) ? rulesData : []
      } catch (e) {
        console.error('首页加载失败:', e)
      } finally {
        uni.hideLoading()
      }
    },
    goSearch() {
      uni.navigateTo({ url: '/pages/search/search' })
    },
    onImageError(e) {
      console.log('Banner image load failed', e)
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  padding-bottom: 20rpx;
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
.search-placeholder {
  font-size: 28rpx;
  color: #999;
}

/* 轮播图 */
.banner-swiper {
  width: 100%;
  height: 360rpx;
  margin: 20rpx 0;
}
.banner-image {
  width: 100%;
  height: 100%;
}
.banner-placeholder {
  width: 100%;
  height: 360rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #e8e8e8;
  margin: 20rpx 0;
}
.placeholder-text {
  font-size: 28rpx;
  color: #999;
}

/* 区块卡片 */
.section-card {
  background-color: #fff;
  margin: 20rpx 30rpx;
  border-radius: 16rpx;
  padding: 30rpx;
}
.section-header {
  margin-bottom: 24rpx;
  padding-bottom: 16rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333;
}

/* 公告 */
.notice-item {
  display: flex;
  align-items: center;
  padding: 14rpx 0;
}
.notice-dot {
  width: 12rpx;
  height: 12rpx;
  background-color: #409EFF;
  border-radius: 50%;
  margin-right: 16rpx;
  flex-shrink: 0;
}
.notice-text {
  font-size: 28rpx;
  color: #555;
  line-height: 1.5;
}

/* 借阅须知 */
.rule-item {
  display: flex;
  align-items: flex-start;
  padding: 14rpx 0;
}
.rule-number {
  width: 40rpx;
  height: 40rpx;
  background-color: #409EFF;
  color: #fff;
  border-radius: 50%;
  font-size: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
  flex-shrink: 0;
}
.rule-text {
  font-size: 28rpx;
  color: #555;
  line-height: 1.5;
  flex: 1;
}

/* 展开按钮 */
.expand-btn {
  text-align: center;
  padding: 16rpx 0 0;
  color: #409EFF;
  font-size: 26rpx;
}

/* 空状态 */
.empty-tip {
  text-align: center;
  padding: 40rpx 0;
  font-size: 26rpx;
  color: #999;
}

/* 底部安全距离 */
.safe-bottom {
  height: 20rpx;
}
</style>
