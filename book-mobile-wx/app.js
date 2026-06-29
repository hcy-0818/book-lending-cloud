App({
  globalData: {
    token: null,
    userInfo: null,
    baseUrl: 'http://localhost:8080/api'
  },

  onLaunch() {
    // 读取本地存储的 token
    const token = wx.getStorageSync('token');
    if (token) {
      this.globalData.token = token;
    }
    const userInfo = wx.getStorageSync('userInfo');
    if (userInfo) {
      this.globalData.userInfo = userInfo;
    }
  },

  /**
   * 封装全局请求方法
   * @param {Object} options - 请求配置
   * @param {string} options.method - 请求方法 GET/POST/PUT/DELETE
   * @param {string} options.url - 请求路径（不含 baseUrl）
   * @param {Object} options.data - 请求参数
   * @param {boolean} options.needAuth - 是否需要认证（默认 true）
   * @param {boolean} options.showLoading - 是否显示加载中（默认 true）
   * @returns {Promise}
   */
  request({ method = 'GET', url, data = {}, needAuth = true, showLoading = true }) {
    if (showLoading) {
      wx.showLoading({ title: '加载中...', mask: true });
    }

    const header = {
      'Content-Type': 'application/json'
    };

    // 需要认证时携带 token
    if (needAuth && this.globalData.token) {
      header['Authorization'] = 'Bearer ' + this.globalData.token;
    }

    return new Promise((resolve, reject) => {
      wx.request({
        url: this.globalData.baseUrl + url,
        method: method,
        data: data,
        header: header,
        success: (res) => {
          if (showLoading) {
            wx.hideLoading();
          }

          if (res.statusCode === 200) {
            resolve(res.data);
          } else if (res.statusCode === 401) {
            // 401 未授权，清除 token 并提示登录
            this.globalData.token = null;
            this.globalData.userInfo = null;
            wx.removeStorageSync('token');
            wx.removeStorageSync('userInfo');
            wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' });
            // 跳转到个人中心页进行登录
            wx.switchTab({ url: '/pages/profile/profile' });
            reject(res.data);
          } else {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            });
            reject(res.data);
          }
        },
        fail: (err) => {
          if (showLoading) {
            wx.hideLoading();
          }
          wx.showToast({
            title: '网络异常，请稍后重试',
            icon: 'none'
          });
          reject(err);
        }
      });
    });
  }
});
