<template>
  <view class="container">
    <!-- 用户信息区 -->
    <view class="user-section">
      <!-- 未登录 -->
      <view v-if="!store.isLoggedIn" class="login-area">
        <image class="default-avatar" src="/static/default-avatar.png" mode="aspectFill" />
        <text class="login-tip">登录后可享受借阅服务</text>
        <button class="btn-login" @click="showLoginDialog = true">微信一键登录</button>
      </view>

      <!-- 已登录 -->
      <view v-else class="user-info">
        <image class="user-avatar" :src="store.userInfo.avatar || '/static/default-avatar.png'" mode="aspectFill" />
        <view class="user-detail">
          <text class="user-name">{{ store.userInfo.nickname || store.userInfo.name || '读者' }}</text>
          <text class="user-student-id">{{ store.userInfo.studentId || store.userInfo.studentNo || '' }}</text>
        </view>
      </view>
    </view>

    <!-- 功能菜单 -->
    <view class="menu-section">
      <view class="menu-item" @click="goMyFavorites">
        <text class="menu-icon">📚</text>
        <text class="menu-text">我的收藏</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="showEditDialog = true">
        <text class="menu-icon">✏️</text>
        <text class="menu-text">修改信息</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="showRules">
        <text class="menu-icon">📋</text>
        <text class="menu-text">借阅须知</text>
        <text class="menu-arrow">></text>
      </view>
      <view class="menu-item" @click="showAbout">
        <text class="menu-icon">ℹ️</text>
        <text class="menu-text">关于我们</text>
        <text class="menu-arrow">></text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-section" v-if="store.isLoggedIn">
      <button class="btn-logout" @click="doLogout">退出登录</button>
    </view>

    <!-- 登录弹窗 -->
    <view class="dialog-mask" v-if="showLoginDialog" @click="showLoginDialog = false">
      <view class="dialog-box" @click.stop>
        <text class="dialog-title">登录</text>
        <text class="dialog-desc">请输入您的 OpenID 模拟登录</text>
        <input class="dialog-input" type="text" v-model="openid" placeholder="请输入 OpenID" />
        <view class="dialog-actions">
          <button class="btn-cancel" @click="showLoginDialog = false">取消</button>
          <button class="btn-confirm" @click="doLogin">登录</button>
        </view>
      </view>
    </view>

    <!-- 修改信息弹窗 -->
    <view class="dialog-mask" v-if="showEditDialog" @click="showEditDialog = false">
      <view class="dialog-box" @click.stop>
        <text class="dialog-title">修改信息</text>
        <input class="dialog-input" type="text" v-model="editName" placeholder="请输入姓名" />
        <input class="dialog-input" type="text" v-model="editStudentId" placeholder="请输入学号" />
        <view class="dialog-actions">
          <button class="btn-cancel" @click="showEditDialog = false">取消</button>
          <button class="btn-confirm" @click="saveProfile">保存</button>
        </view>
      </view>
    </view>

    <!-- 借阅须知弹窗 -->
    <view class="dialog-mask" v-if="showRulesDialog" @click="showRulesDialog = false">
      <view class="dialog-box rules-box" @click.stop>
        <text class="dialog-title">借阅须知</text>
        <scroll-view class="rules-content" scroll-y>
          <view v-for="(rule, index) in rulesList" :key="index" class="rules-item">
            <text>{{ index + 1 }}. {{ rule.title || rule.content }}</text>
          </view>
          <view v-if="rulesList.length === 0">
            <text class="loading-rules">加载中...</text>
          </view>
        </scroll-view>
        <view class="dialog-actions">
          <button class="btn-confirm" @click="showRulesDialog = false">关闭</button>
        </view>
      </view>
    </view>

    <!-- 关于我们弹窗 -->
    <view class="dialog-mask" v-if="showAboutDialog" @click="showAboutDialog = false">
      <view class="dialog-box" @click.stop>
        <text class="dialog-title">关于我们</text>
        <text class="about-text">图书借阅交流小程序 v1.0.0</text>
        <text class="about-text">为广大读者提供便捷的图书借阅与交流服务。</text>
        <view class="dialog-actions">
          <button class="btn-confirm" @click="showAboutDialog = false">关闭</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import store from '../../store/index.js'
import { favoriteApi, homeApi } from '../../api/index.js'

export default {
  data() {
    return {
      store,
      showLoginDialog: false,
      showEditDialog: false,
      showRulesDialog: false,
      showAboutDialog: false,
      openid: '',
      editName: '',
      editStudentId: '',
      rulesList: []
    }
  },
  methods: {
    async doLogin() {
      if (!this.openid.trim()) {
        uni.showToast({ title: '请输入 OpenID', icon: 'none' })
        return
      }
      uni.showLoading({ title: '登录中...' })
      try {
        await store.login(this.openid.trim())
        uni.showToast({ title: '登录成功', icon: 'success' })
        this.showLoginDialog = false
        this.openid = ''
      } catch (e) {
        uni.showToast({ title: e.message || '登录失败', icon: 'none' })
      } finally {
        uni.hideLoading()
      }
    },
    doLogout() {
      uni.showModal({
        title: '确认退出',
        content: '确定要退出登录吗？',
        success: (res) => {
          if (res.confirm) {
            store.logout()
            uni.showToast({ title: '已退出登录', icon: 'success' })
          }
        }
      })
    },
    goMyFavorites() {
      if (!store.checkLogin()) return
      uni.showLoading({ title: '加载中...' })
      favoriteApi.list().then(data => {
        uni.hideLoading()
        const list = Array.isArray(data) ? data : (data.records || data.list || [])
        if (list.length === 0) {
          uni.showToast({ title: '暂无收藏', icon: 'none' })
          return
        }
        // 简单展示收藏列表，用 toast 提示数量
        uni.showToast({ title: '共收藏 ' + list.length + ' 本书', icon: 'none' })
      }).catch(e => {
        uni.hideLoading()
        uni.showToast({ title: e.message || '加载失败', icon: 'none' })
      })
    },
    saveProfile() {
      if (!this.editName.trim() && !this.editStudentId.trim()) {
        uni.showToast({ title: '请至少填写一项', icon: 'none' })
        return
      }
      const info = {}
      if (this.editName.trim()) info.name = this.editName.trim()
      if (this.editStudentId.trim()) info.studentId = this.editStudentId.trim()
      store.updateUserInfo(info)
      uni.showToast({ title: '修改成功', icon: 'success' })
      this.showEditDialog = false
      this.editName = ''
      this.editStudentId = ''
    },
    async showRules() {
      this.showRulesDialog = true
      try {
        const data = await homeApi.rules()
        this.rulesList = Array.isArray(data) ? data : []
      } catch (e) {
        console.error('加载须知失败:', e)
      }
    },
    showAbout() {
      this.showAboutDialog = true
    }
  }
}
</script>

<style scoped>
.container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 用户信息区 */
.user-section {
  background: linear-gradient(135deg, #409EFF, #66b1ff);
  padding: 60rpx 30rpx 40rpx;
}

/* 未登录 */
.login-area {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.default-avatar {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  background-color: rgba(255, 255, 255, 0.3);
  margin-bottom: 20rpx;
}
.login-tip {
  font-size: 28rpx;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 30rpx;
}
.btn-login {
  width: 360rpx;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 30rpx;
  border-radius: 38rpx;
  background-color: #fff;
  color: #409EFF;
  border: none;
}

/* 已登录 */
.user-info {
  display: flex;
  align-items: center;
}
.user-avatar {
  width: 140rpx;
  height: 140rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(255, 255, 255, 0.5);
  background-color: rgba(255, 255, 255, 0.3);
}
.user-detail {
  margin-left: 30rpx;
}
.user-name {
  font-size: 36rpx;
  font-weight: bold;
  color: #fff;
  display: block;
  margin-bottom: 10rpx;
}
.user-student-id {
  font-size: 26rpx;
  color: rgba(255, 255, 255, 0.75);
}

/* 功能菜单 */
.menu-section {
  background-color: #fff;
  margin: 20rpx 30rpx;
  border-radius: 16rpx;
  overflow: hidden;
}
.menu-item {
  display: flex;
  align-items: center;
  padding: 30rpx;
  border-bottom: 1rpx solid #f8f8f8;
}
.menu-item:last-child {
  border-bottom: none;
}
.menu-icon {
  font-size: 36rpx;
  margin-right: 20rpx;
}
.menu-text {
  flex: 1;
  font-size: 30rpx;
  color: #333;
}
.menu-arrow {
  font-size: 28rpx;
  color: #ccc;
}

/* 退出登录 */
.logout-section {
  padding: 40rpx 30rpx;
}
.btn-logout {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 30rpx;
  border-radius: 44rpx;
  background-color: #fff;
  color: #ff4d4f;
  border: 2rpx solid #ff4d4f;
}

/* 弹窗遮罩 */
.dialog-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}
.dialog-box {
  width: 600rpx;
  background-color: #fff;
  border-radius: 20rpx;
  padding: 40rpx;
}
.dialog-title {
  display: block;
  font-size: 34rpx;
  font-weight: bold;
  color: #333;
  text-align: center;
  margin-bottom: 20rpx;
}
.dialog-desc {
  display: block;
  font-size: 26rpx;
  color: #999;
  text-align: center;
  margin-bottom: 30rpx;
}
.dialog-input {
  height: 80rpx;
  background-color: #f5f5f5;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  margin-bottom: 16rpx;
}
.dialog-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 30rpx;
  gap: 20rpx;
}
.btn-cancel {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 28rpx;
  border-radius: 38rpx;
  background-color: #f5f5f5;
  color: #666;
  border: none;
}
.btn-confirm {
  flex: 1;
  height: 76rpx;
  line-height: 76rpx;
  font-size: 28rpx;
  border-radius: 38rpx;
  background-color: #409EFF;
  color: #fff;
  border: none;
}

/* 借阅须知弹窗 */
.rules-box {
  max-height: 600rpx;
}
.rules-content {
  max-height: 400rpx;
}
.rules-item {
  padding: 12rpx 0;
  font-size: 28rpx;
  color: #555;
  line-height: 1.6;
}
.loading-rules {
  font-size: 26rpx;
  color: #999;
  text-align: center;
  padding: 40rpx;
}

/* 关于我们 */
.about-text {
  display: block;
  font-size: 28rpx;
  color: #666;
  text-align: center;
  margin-bottom: 12rpx;
  line-height: 1.6;
}
</style>
