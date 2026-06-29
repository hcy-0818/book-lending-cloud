var app = getApp();
var baseUrl = 'http://localhost:8080/api';

function request(method, url, data, needAuth) {
  if (needAuth === undefined) needAuth = true;
  return app.request({ method: method, url: url, data: data, needAuth: needAuth });
}

// ==================== 用户 ====================
var userApi = {
  wxLogin: function(openid)  { return request('POST', '/user/wx-login', { openid: openid }, false); },
  getInfo: function()         { return request('GET', '/user/info'); },
  updateInfo: function(data) { return request('PUT', '/user/info', data); }
};

// ==================== 书籍 ====================
var bookApi = {
  list:   function(params)         { return request('GET', '/book/list', params, false); },
  detail: function(bookId)         { return request('GET', '/book/detail/' + bookId, {}, false); },
  search: function(keyword, page, size) {
    return request('GET', '/book/search', { keyword: keyword, pageNum: page || 1, pageSize: size || 10 }, false);
  }
};

// ==================== 借阅 ====================
var borrowApi = {
  borrow:  function(bookId)    { return request('POST', '/borrow/borrow/' + bookId); },
  return:  function(borrowId)  { return request('POST', '/borrow/return/' + borrowId); },
  current: function()          { return request('GET', '/borrow/current'); },
  history: function()          { return request('GET', '/borrow/history'); }
};

// ==================== 讨论 ====================
var discussApi = {
  topicList:   function(category, page, size) { return request('GET', '/discuss/topic/list', { category: category, pageNum: page || 1, pageSize: size || 10 }, false); },
  topicDetail: function(topicId)              { return request('GET', '/discuss/topic/detail/' + topicId, {}, false); },
  commentList: function(topicId)              { return request('GET', '/discuss/comment/list/' + topicId, {}, false); },
  commentAdd:  function(topicId, content)     { return request('POST', '/discuss/comment', { topicId: topicId, content: content }); },
  commentDel:  function(id)                  { return request('DELETE', '/discuss/comment/' + id); },
  like:        function(commentId)           { return request('POST', '/discuss/like/' + commentId); }
};

// ==================== 收藏 ====================
var favoriteApi = {
  toggle: function(bookId) { return request('POST', '/book/favorite/' + bookId); },
  list:   function()       { return request('GET', '/book/favorite/list'); },
  check:  function(bookId) { return request('GET', '/book/favorite/check/' + bookId); }
};

// ==================== 评论 ====================
var commentApi = {
  list:   function(bookId)           { return request('GET', '/book/comment/list/' + bookId, {}, false); },
  add:    function(bookId, content)  { return request('POST', '/book/comment', { bookId: bookId, content: content }); },
  remove: function(id)              { return request('DELETE', '/book/comment/' + id); }
};

// ==================== 首页 ====================
var homeApi = {
  banner:        function() { return request('GET', '/book/banner', {}, false); },
  announcement:  function() { return request('GET', '/book/announcement', {}, false); },
  rules:         function() { return request('GET', '/book/rules', {}, false); }
};

module.exports = {
  userApi: userApi,
  bookApi: bookApi,
  borrowApi: borrowApi,
  discussApi: discussApi,
  favoriteApi: favoriteApi,
  commentApi: commentApi,
  homeApi: homeApi
};
