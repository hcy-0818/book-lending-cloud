const BASE_URL = 'http://localhost:8080/api'

/**
 * 通用请求方法
 * @param {string} method - 请求方法 GET/POST/PUT/DELETE
 * @param {string} url - 接口路径
 * @param {object} data - 请求参数
 * @param {boolean} needAuth - 是否需要带 token
 * @returns {Promise}
 */
function request(method, url, data = {}, needAuth = true) {
  return new Promise((resolve, reject) => {
    const header = {
      'Content-Type': 'application/json'
    }
    if (needAuth) {
      const token = uni.getStorageSync('token') || getApp().globalData.token
      if (token) {
        header['Authorization'] = 'Bearer ' + token
      }
    }
    uni.request({
      url: BASE_URL + url,
      method: method,
      data: data,
      header: header,
      success: (res) => {
        const body = res.data
        if (res.statusCode === 200 && body.code === 200) {
          resolve(body.data)
        } else if (res.statusCode === 401) {
          uni.removeStorageSync('token')
          getApp().globalData.token = ''
          uni.reLaunch({ url: '/pages/profile/profile' })
          reject(new Error(body.message || '登录已过期'))
        } else {
          reject(new Error(body.message || '请求失败'))
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络异常，请稍后重试', icon: 'none' })
        reject(err)
      }
    })
  })
}

// ==================== 用户模块 ====================
export const userApi = {
  /**
   * 微信登录
   * @param {string} openid - 微信 openid
   */
  wxLogin(openid) {
    return request('POST', '/user/wx-login', { openid: openid }, false)
  }
}

// ==================== 图书模块 ====================
export const bookApi = {
  /**
   * 图书列表
   * @param {object} params - { page, pageSize, keyword, category }
   */
  list(params = {}) {
    const query = Object.keys(params)
      .map(k => encodeURIComponent(k) + '=' + encodeURIComponent(params[k]))
      .join('&')
    return request('GET', '/books?' + query, {}, false)
  },
  /**
   * 图书详情
   * @param {number} id - 图书 ID
   */
  detail(id) {
    return request('GET', '/books/' + id, {}, false)
  },
  /**
   * 搜索图书
   * @param {string} keyword - 搜索关键词
   */
  search(keyword) {
    return request('GET', '/books/search?keyword=' + encodeURIComponent(keyword), {}, false)
  }
}

// ==================== 借阅模块 ====================
export const borrowApi = {
  /**
   * 借书
   * @param {number} bookId - 图书 ID
   */
  borrow(bookId) {
    return request('POST', '/borrow/borrow', { bookId: bookId })
  },
  /**
   * 还书
   * @param {number} borrowId - 借阅记录 ID
   */
  returnBook(borrowId) {
    return request('POST', '/borrow/return', { borrowId: borrowId })
  },
  /**
   * 借阅历史（已归还）
   */
  history() {
    return request('GET', '/borrow/history')
  },
  /**
   * 当前借阅中
   */
  current() {
    return request('GET', '/borrow/current')
  }
}

// ==================== 讨论模块 ====================
export const discussApi = {
  /**
   * 主题列表
   * @param {object} params - { category, page, pageSize }
   */
  topicList(params = {}) {
    const query = Object.keys(params)
      .map(k => encodeURIComponent(k) + '=' + encodeURIComponent(params[k]))
      .join('&')
    return request('GET', '/discuss/topics?' + query, {}, false)
  },
  /**
   * 主题详情
   * @param {number} topicId
   */
  topicDetail(topicId) {
    return request('GET', '/discuss/topics/' + topicId, {}, false)
  },
  /**
   * 评论列表
   * @param {number} topicId
   * @param {object} params - { page, pageSize }
   */
  commentList(topicId, params = {}) {
    const query = Object.keys(params)
      .map(k => encodeURIComponent(k) + '=' + encodeURIComponent(params[k]))
      .join('&')
    return request('GET', '/discuss/topics/' + topicId + '/comments?' + query, {}, false)
  },
  /**
   * 添加评论
   * @param {object} data - { topicId, content, parentId }
   */
  commentAdd(data) {
    return request('POST', '/discuss/comments', data)
  },
  /**
   * 点赞评论
   * @param {number} commentId
   */
  like(commentId) {
    return request('POST', '/discuss/comments/' + commentId + '/like')
  }
}

// ==================== 收藏模块 ====================
export const favoriteApi = {
  /**
   * 切换收藏状态
   * @param {number} bookId
   */
  toggle(bookId) {
    return request('POST', '/favorite/toggle', { bookId: bookId })
  },
  /**
   * 收藏列表
   */
  list() {
    return request('GET', '/favorite/list')
  },
  /**
   * 检查是否已收藏
   * @param {number} bookId
   */
  check(bookId) {
    return request('GET', '/favorite/check/' + bookId)
  }
}

// ==================== 评论模块(图书评论) ====================
export const commentApi = {
  /**
   * 图书评论列表
   * @param {number} bookId
   */
  list(bookId) {
    return request('GET', '/comments/book/' + bookId, {}, false)
  },
  /**
   * 添加图书评论
   * @param {object} data - { bookId, content }
   */
  add(data) {
    return request('POST', '/comments/add', data)
  },
  /**
   * 删除评论
   * @param {number} commentId
   */
  delete(commentId) {
    return request('DELETE', '/comments/' + commentId)
  }
}

// ==================== 首页模块 ====================
export const homeApi = {
  /**
   * 轮播图列表
   */
  banner() {
    return request('GET', '/home/banner', {}, false)
  },
  /**
   * 公告列表
   */
  announcement() {
    return request('GET', '/home/announcement', {}, false)
  },
  /**
   * 借阅须知
   */
  rules() {
    return request('GET', '/home/rules', {}, false)
  }
}

export default {
  userApi,
  bookApi,
  borrowApi,
  discussApi,
  favoriteApi,
  commentApi,
  homeApi
}
