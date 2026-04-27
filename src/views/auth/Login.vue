<template>
  <div class="w-full max-w-md bg-white rounded-[32px] p-10 shadow-2xl border border-gray-100">
    <!-- Logo -->
    <div class="text-center mb-10">
      <img src="/logo.png" class="w-16 h-16 mx-auto mb-6 shadow-lg shadow-primary/20 transition-transform hover:rotate-12 object-contain" alt="logo" />
      <h1 class="text-3xl font-black text-gray-900 tracking-tight" style="font-family: 'ZCOOL XiaoWei', sans-serif;">欢迎回来</h1>
      <p class="text-gray-500 mt-2 font-medium">继续关注毛孩子的健康生活</p>
    </div>

    <!-- 表单 -->
    <form @submit.prevent="handleLogin" class="space-y-6">
      <AppInput
        v-model="form.phone"
        type="tel"
        placeholder="请输入手机号"
        label="手机号"
        icon="fa-solid fa-mobile-screen"
        required
      />
      <p class="mt-[-0.75rem] text-xs font-medium" :class="hintClassMap[phoneHint.type]">
        {{ phoneHint.text }}
      </p>

      <div class="relative">
        <AppInput
          v-model="form.password"
          :type="showPassword ? 'text' : 'password'"
          placeholder="请输入密码"
          label="密码"
          icon="fa-solid fa-lock"
          required
        />
        <button
          type="button"
          class="absolute right-4 top-[38px] text-gray-400 hover:text-primary transition-colors"
          @click="showPassword = !showPassword"
        >
          <i :class="showPassword ? 'fa-solid fa-eye' : 'fa-solid fa-eye-slash'"></i>
        </button>
      </div>

      <div class="flex items-center justify-between text-sm">
        <label class="flex items-center gap-2 text-gray-600 cursor-pointer group">
          <input type="checkbox" class="rounded text-primary focus:ring-primary/20 transition-all border-gray-300">
          <span class="group-hover:text-gray-900 transition-colors">记住我</span>
        </label>
        <router-link to="/forgot-password" class="text-primary hover:text-primary-dark font-bold transition-colors">忘记密码？</router-link>
      </div>

      <AppButton
        type="submit"
        class="w-full"
        size="lg"
        :loading="loading"
      >
        立即登录
      </AppButton>
    </form>

    <div class="mt-8 text-center">
      <span class="text-gray-500 font-medium">还没有账号？</span>
      <router-link to="/register" class="text-primary font-black ml-1 hover:underline">立即注册</router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'
import AppInput from '@/components/common/AppInput.vue'
import AppButton from '@/components/common/AppButton.vue'
import api from '@/api'
import { getPhoneHint, isValidPhone, normalizePhoneInput } from '@/utils/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const showPassword = ref(false)

const form = reactive({
  phone: '',
  password: '',
})

const hintClassMap = {
  default: 'text-gray-400',
  success: 'text-emerald-600',
  warning: 'text-amber-500',
  error: 'text-red-500',
} as const

const phoneHint = computed(() => getPhoneHint(form.phone))

watch(() => form.phone, (value) => {
  const normalized = normalizePhoneInput(value)
  if (normalized !== value) {
    form.phone = normalized
  }
})

const getRedirectTarget = () => {
  const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
  if (!redirect || !redirect.startsWith('/') || redirect.startsWith('//')) {
    return { name: 'Home' as const }
  }

  return redirect
}

const handleLogin = async () => {
  if (loading.value) return
  if (!isValidPhone(form.phone)) {
    alert('请输入正确的手机号')
    return
  }
  loading.value = true
  try {
    const res: any = await api.post('/auth/login', form)
    if (res.code === 200) {
      userStore.setToken(res.data)
      const profile = await userStore.fetchProfile()
      if (!profile) {
        alert('登录状态异常，请重新登录')
        return
      }
      await router.replace(getRedirectTarget())
    } else {
      alert(res.message || '登录失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '登录出错')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const queryPhone = typeof route.query.phone === 'string' ? route.query.phone : ''
  if (queryPhone) {
    form.phone = normalizePhoneInput(queryPhone)
  }
})
</script>

<style scoped>
.text-primary {
  color: #FF6926;
}

.bg-primary {
  background-color: #FF6926;
}

.hover\:text-primary-dark:hover {
  color: #E6341C;
}

.shadow-primary\/20 {
  box-shadow: 0 10px 15px -3px rgba(255, 58, 31, 0.2);
}
</style>
