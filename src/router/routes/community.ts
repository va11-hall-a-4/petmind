import type { RouteRecordRaw } from 'vue-router'

export default [
  {
    path: '/community',
    name: 'Community',
    component: () => import('@/views/community/Index.vue'),
    meta: { title: '宠友社区' },
  },
  {
    path: '/community/post/:id',
    name: 'PostDetail',
    component: () => import('@/views/community/Detail.vue'),
    meta: { title: '帖子详情' },
  },
  {
    path: '/community/create',
    name: 'CreatePost',
    component: () => import('@/views/community/Create.vue'),
    meta: { title: '发布帖子', requiresAuth: true },
  },
] as RouteRecordRaw[]
