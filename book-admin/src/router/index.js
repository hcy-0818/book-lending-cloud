import { createRouter, createWebHashHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('../views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue') },
      { path: 'users', name: 'UserList', component: () => import('../views/UserList.vue') },
      { path: 'books', name: 'BookList', component: () => import('../views/BookList.vue') },
      { path: 'borrows', name: 'BorrowList', component: () => import('../views/BorrowList.vue') },
      { path: 'topics', name: 'DiscussTopic', component: () => import('../views/DiscussTopic.vue') },
      { path: 'home', name: 'HomeManage', component: () => import('../views/HomeManage.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path !== '/login' && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
