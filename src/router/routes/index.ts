import type { RouteRecordRaw } from 'vue-router'
import home from './home'
import recognition from './recognition'
import chat from './chat'
import community from './community'
import user from './user'
import auth from './auth'

export const routes: RouteRecordRaw[] = [
  ...home,
  ...recognition,
  ...chat,
  ...community,
  ...user,
  ...auth,
  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { layout: 'blank', title: '页面未找到' },
  },
]
