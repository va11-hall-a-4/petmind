<template>
  <header class="sticky top-0 z-50 h-16 border-b border-[#FF6926]/10 bg-white/92 shadow-sm backdrop-blur-md">
    <div class="mx-auto flex h-full max-w-7xl items-center justify-between px-4 sm:px-6">
      <router-link to="/" class="group flex items-center gap-3">
        <div class="flex h-10 w-10 items-center justify-center rounded-2xl bg-[#FFA826] shadow-[0_10px_24px_rgba(255,168,38,0.22)] transition-transform group-hover:-translate-y-0.5">
          <img src="/logo.png" class="h-7 w-7 object-contain" alt="logo" />
        </div>
        <span class="text-2xl font-black tracking-tighter text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">宠心</span>
      </router-link>

      <nav class="hidden items-center gap-10 md:flex">
        <router-link to="/" class="nav-link" active-class="nav-link-active">首页</router-link>
        <router-link to="/recognition" class="nav-link" active-class="nav-link-active">识别</router-link>
        <router-link to="/chat" class="nav-link" active-class="nav-link-active">问诊</router-link>
        <router-link to="/community" class="nav-link" active-class="nav-link-active">社区</router-link>
      </nav>

      <div class="flex items-center gap-4">
        <template v-if="userStore.isLoggedIn">
          <router-link to="/user" class="flex items-center gap-3 rounded-full border border-[#FF6926]/10 bg-[#FFF5EB] p-1.5 pr-4 transition-colors hover:bg-[#FFEFD6]">
            <AppFallbackImage
              :src="userStore.userInfo?.avatarUrl || '/default-avatar.svg'"
              alt="avatar"
              img-class="h-8 w-8 min-h-8 min-w-8 rounded-full object-cover shadow-sm"
              fallback-class="flex h-8 w-8 min-h-8 min-w-8 items-center justify-center rounded-full bg-[#FFD9B8] text-[#E55A1F] shadow-sm"
              icon-class="fa-solid fa-user text-sm"
            />
            <span class="hidden text-sm font-bold text-gray-700 sm:block">{{ userStore.userInfo?.nickname }}</span>
          </router-link>
        </template>
        <template v-else>
          <router-link to="/login" class="rounded-full bg-[#FF6926] px-6 py-2 text-sm font-bold text-white shadow-[0_10px_24px_rgba(255,105,38,0.22)] transition-all hover:bg-[#E55A1F] hover:-translate-y-0.5">
            立即体验
          </router-link>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import AppFallbackImage from '@/components/common/AppFallbackImage.vue'
import { useUserStore } from '@/stores/modules/user'

const userStore = useUserStore()
</script>

<style scoped>
.nav-link {
  @apply relative py-2 text-base font-bold text-gray-500 transition-colors hover:text-primary;
}

.nav-link::after {
  content: '';
  @apply absolute bottom-0 left-1/2 h-0.5 w-0 -translate-x-1/2 rounded-full bg-primary transition-all duration-300;
}

.nav-link:hover::after,
.nav-link-active::after {
  @apply w-full;
}

.nav-link-active {
  @apply text-primary;
}
</style>
