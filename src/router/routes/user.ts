import type { RouteRecordRaw } from 'vue-router'

export default [
  {
    path: '/user',
    name: 'UserProfile',
    component: () => import('@/views/user/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true },
  },
  {
    path: '/user/profile',
    redirect: '/user',
    meta: { requiresAuth: true },
  },
  {
    path: '/user/pets',
    name: 'UserPets',
    component: () => import('@/views/user/Pets.vue'),
    meta: { title: '我的宠物', requiresAuth: true },
  },
  {
    path: '/user/chat-history',
    name: 'ChatHistory',
    component: () => import('@/views/user/ChatHistory.vue'),
    meta: { title: '对话记录', requiresAuth: true },
  },
  {
    path: '/user/recognition-history',
    name: 'RecognitionHistory',
    component: () => import('@/views/user/RecognitionHistory.vue'),
    meta: { title: '宠物档案', requiresAuth: true },
  },
  {
    path: '/user/my-posts',
    name: 'MyPosts',
    component: () => import('@/views/user/MyPosts.vue'),
    meta: { title: '我的社区', requiresAuth: true },
  },
  {
    path: '/user/settings',
    name: 'Settings',
    component: () => import('@/views/user/Settings.vue'),
    meta: { title: '账号设置', requiresAuth: true },
  },
] as RouteRecordRaw[]
