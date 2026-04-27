<template>
  <nav class="fixed bottom-0 left-0 right-0 z-50 h-16 border-t border-[#FF6926]/10 bg-white shadow-mobile-nav pb-safe">
    <div class="flex h-full items-center justify-around px-3">
      <router-link
        v-for="item in navItems"
        :key="item.path"
        :to="item.path"
        class="flex min-w-[56px] flex-col items-center gap-1 rounded-2xl px-3 py-2 transition-all duration-300"
        :class="isActive(item.path) ? 'bg-[#FFF5EB] text-[#FF6926]' : 'text-medium-gray hover:bg-[#FFF9F0] hover:text-[#FF6926]'"
      >
        <i :class="item.icon" class="text-xl"></i>
        <span class="text-xs font-medium">{{ item.label }}</span>
      </router-link>
    </div>
  </nav>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()

const navItems = [
  { path: '/', label: '首页', icon: 'fa-solid fa-home' },
  { path: '/recognition', label: '识别', icon: 'fa-solid fa-camera' },
  { path: '/chat', label: '问诊', icon: 'fa-solid fa-user-doctor' },
  { path: '/community', label: '社区', icon: 'fa-solid fa-comments' },
  { path: '/user', label: '我的', icon: 'fa-solid fa-user' },
]

const isActive = (path: string) => {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(path)
}
</script>

<style scoped>
.pb-safe {
  padding-bottom: env(safe-area-inset-bottom, 0);
}
</style>
