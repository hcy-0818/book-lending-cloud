<script>
export default {
  onLaunch: function () {
    console.log('App Launch')
    const token = uni.getStorageSync('token')
    if (token) {
      getApp().globalData.token = token
    }
  },
  onShow: function () {
    console.log('App Show')
  },
  onHide: function () {
    console.log('App Hide')
  },
  globalData: {
    token: ''
  }
}
</script>

<style>
/* 全局样式 */
page {
  background-color: #f5f5f5;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, sans-serif;
}

view, text, image, scroll-view, input, button {
  box-sizing: border-box;
}
</style>
