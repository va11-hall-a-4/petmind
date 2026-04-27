<template>
  <div class="min-h-screen bg-[#FFF9F0]">
    <div class="mx-auto max-w-4xl px-4 py-10">
      <div class="mb-8">
        <p class="text-xs font-black uppercase tracking-[0.32em] text-[#FF8D73]">Account</p>
        <h1 class="mt-3 text-3xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">账号设置</h1>
        <p class="mt-2 text-sm font-medium text-gray-500">处理登录安全、密码找回和当前设备退出。</p>
      </div>

      <div class="grid gap-6">
        <section class="rounded-[32px] border border-white bg-white p-6 shadow-[0_18px_50px_rgba(15,23,42,0.06)]">
          <div class="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
            <div>
              <h2 class="text-xl font-black text-gray-900">登录信息</h2>
              <p class="mt-2 text-sm leading-6 text-gray-500">当前登录账号绑定信息如下，忘记密码时会用到注册手机号和昵称。</p>
            </div>
            <AppButton variant="outline" @click="router.push('/forgot-password')">
              <template #icon><i class="fa-solid fa-key"></i></template>
              忘记密码
            </AppButton>
          </div>

          <div class="mt-6 grid gap-4 sm:grid-cols-2">
            <div class="rounded-[24px] bg-[#FFF9F0] px-5 py-4">
              <p class="text-xs font-black uppercase tracking-[0.24em] text-gray-400">手机号</p>
              <p class="mt-2 text-lg font-black text-gray-900">{{ maskedPhone || '未绑定' }}</p>
            </div>
            <div class="rounded-[24px] bg-[#FFF9F0] px-5 py-4">
              <p class="text-xs font-black uppercase tracking-[0.24em] text-gray-400">昵称</p>
              <p class="mt-2 text-lg font-black text-gray-900">{{ userStore.userInfo?.nickname || '宠心用户' }}</p>
            </div>
          </div>
        </section>

        <section class="rounded-[32px] border border-white bg-white p-6 shadow-[0_18px_50px_rgba(15,23,42,0.06)]">
          <div class="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
            <div>
              <h2 class="text-xl font-black text-gray-900">退出登录</h2>
              <p class="mt-2 text-sm leading-6 text-gray-500">退出时会同时清理本地登录态，并请求后端把当前 JWT 加入失效名单。</p>
            </div>
            <AppButton variant="danger" :loading="loggingOut" @click="handleLogout">
              <template #icon><i class="fa-solid fa-right-from-bracket"></i></template>
              退出登录
            </AppButton>
          </div>

          <div class="mt-6 rounded-[24px] bg-[#FFF4EF] px-5 py-4 text-sm leading-6 text-gray-600">
            如果当前设备丢失，建议立即退出登录并重新设置密码。已经退出的令牌不会继续用于访问受保护接口。
          </div>
        </section>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppButton from '@/components/common/AppButton.vue'
import { useUserStore } from '@/stores/modules/user'

const router = useRouter()
const userStore = useUserStore()
const loggingOut = ref(false)

const maskedPhone = computed(() => {
  const phone = userStore.userInfo?.phone || ''
  return phone.length >= 11 ? `${phone.slice(0, 3)}****${phone.slice(-4)}` : phone
})

const handleLogout = async () => {
  if (loggingOut.value) return
  if (!confirm('确定退出当前账号吗？')) return

  loggingOut.value = true
  try {
    await userStore.performLogout()
    await router.replace('/login')
  } catch (error: any) {
    alert(error.response?.data?.message || error.message || '退出登录失败')
  } finally {
    loggingOut.value = false
  }
}
</script>
