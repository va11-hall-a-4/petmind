import type { RouteRecordRaw } from 'vue-router'

export default [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/home/Index.vue'),
    meta: { title: '首页' },
  },
] as RouteRecordRaw[]
