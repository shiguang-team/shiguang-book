import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', name: 'home', component: () => import('../views/Home.vue'), meta: { title: '首页' } },
  { path: '/wants', name: 'wants', component: () => import('../views/WantSquare.vue'), meta: { title: '求购专区' } },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue'), meta: { title: '登录' } },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue'), meta: { title: '注册' } },
  { path: '/book/:id', name: 'bookDetail', component: () => import('../views/BookDetail.vue'), meta: { title: '书籍详情' } },
  { path: '/publish', name: 'publish', component: () => import('../views/Publish.vue'), meta: { auth: true, title: '发布/编辑书籍' } },
  { path: '/favorites', name: 'favorites', component: () => import('../views/Favorites.vue'), meta: { auth: true, title: '我的收藏' } },
  { path: '/profile', name: 'profile', component: () => import('../views/Profile.vue'), meta: { auth: true, title: '个人中心' } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  if (to.meta.auth && !token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta?.title
    ? `${to.meta.title} · 拾光校园二手书`
    : '拾光 · 校园二手书交易平台'
})

export default router
