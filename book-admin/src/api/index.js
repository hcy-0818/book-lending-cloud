import axios from 'axios'
import { ElMessage } from 'element-plus'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
api.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    ElMessage.error('网络错误')
    return Promise.reject(error)
  }
)

// ========== 用户 API ==========
export const userApi = {
  login: (data) => api.post('/user/login', data),
  wxLogin: (openid) => api.post('/user/wx-login', { openid }),
  getInfo: () => api.get('/user/info'),
  updateInfo: (data) => api.put('/user/info', data),
  list: (params) => api.get('/user/list', { params }),
  delete: (id) => api.delete(`/user/${id}`),
  updatePassword: (data) => api.put('/user/admin/password', data)
}

// ========== 书籍 API ==========
export const bookApi = {
  list: (params) => api.get('/book/list', { params }),
  detail: (id) => api.get(`/book/detail/${id}`),
  search: (keyword) => api.get('/book/search', { params: { keyword } }),
  add: (data) => api.post('/book', data),
  update: (data) => api.put('/book', data),
  delete: (id) => api.delete(`/book/${id}`)
}

// ========== 评论 API ==========
export const commentApi = {
  list: (bookId) => api.get(`/book/comment/list/${bookId}`),
  add: (data) => api.post('/book/comment', data),
  delete: (id) => api.delete(`/book/comment/${id}`)
}

// ========== 借阅 API ==========
export const borrowApi = {
  borrow: (bookId) => api.post(`/borrow/borrow/${bookId}`),
  return: (borrowId) => api.post(`/borrow/return/${borrowId}`),
  history: () => api.get('/borrow/history'),
  current: () => api.get('/borrow/current'),
  overdue: () => api.get('/borrow/overdue')
}

// ========== 讨论 API ==========
export const discussApi = {
  topicList: (params) => api.get('/discuss/topic/list', { params }),
  topicDetail: (id) => api.get(`/discuss/topic/detail/${id}`),
  topicAdd: (data) => api.post('/discuss/topic', data),
  topicUpdate: (data) => api.put('/discuss/topic', data),
  topicDelete: (id) => api.delete(`/discuss/topic/${id}`),
  commentList: (topicId) => api.get(`/discuss/comment/list/${topicId}`),
  commentAdd: (data) => api.post('/discuss/comment', data),
  commentDelete: (id) => api.delete(`/discuss/comment/${id}`),
  like: (commentId) => api.post(`/discuss/like/${commentId}`)
}

// ========== 首页管理 API ==========
export const bannerApi = {
  list: () => api.get('/book/banner'),
  add: (data) => api.post('/book/banner', data),
  delete: (id) => api.delete(`/book/banner/${id}`)
}

export const announcementApi = {
  list: () => api.get('/book/announcement'),
  add: (data) => api.post('/book/announcement', data),
  update: (data) => api.put('/book/announcement', data),
  delete: (id) => api.delete(`/book/announcement/${id}`)
}

export const rulesApi = {
  list: () => api.get('/book/rules'),
  add: (data) => api.post('/book/rules', data),
  update: (data) => api.put('/book/rules', data),
  delete: (id) => api.delete(`/book/rules/${id}`)
}

export default api
