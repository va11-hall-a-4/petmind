import type { RouteRecordRaw } from 'vue-router'

export default [
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/views/chat/Index.vue'),
    meta: { layout: 'chat', title: '智能问诊', requiresAuth: true },
  },
  {
    path: '/chat/:sessionId',
    name: 'ChatSession',
    component: () => import('@/views/chat/Index.vue'),
    meta: { layout: 'chat', title: '智能问诊', requiresAuth: true },
  },
] as RouteRecordRaw[]
