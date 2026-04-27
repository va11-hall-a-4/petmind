import type { RouteRecordRaw } from 'vue-router'

export default [
  {
    path: '/recognition',
    name: 'Recognition',
    component: () => import('@/views/recognition/Index.vue'),
    meta: { title: '宠物识别' },
  },
] as RouteRecordRaw[]
