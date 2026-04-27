<template>
  <div class="w-full max-w-md bg-white rounded-[32px] p-10 shadow-2xl border border-gray-100">
    <!-- Logo -->
    <div class="text-center mb-10">
      <img src="/logo.png" class="w-16 h-16 mx-auto mb-6 shadow-lg shadow-primary/20 transition-transform hover:rotate-12 object-contain" alt="logo" />
      <h1 class="text-3xl font-black text-gray-900 tracking-tight" style="font-family: 'ZCOOL XiaoWei', sans-serif;">加入宠心</h1>
      <p class="text-gray-500 mt-2 font-medium">开启您与毛孩子的智慧生活</p>
    </div>

    <!-- 表单 -->
    <form @submit.prevent="handleRegister" class="space-y-6">
      <AppInput
        v-model="form.nickname"
        placeholder="如何称呼您？"
        label="昵称"
        icon="fa-solid fa-user"
        required
      />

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
          placeholder="6-20位，包含字母和数字"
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
      <p class="mt-[-0.75rem] text-xs font-medium" :class="hintClassMap[passwordHint.type]">
        {{ passwordHint.text }}
      </p>

      <AppInput
        v-model="form.confirmPassword"
        :type="showPassword ? 'text' : 'password'"
        placeholder="请再次输入密码"
        label="确认密码"
        icon="fa-solid fa-shield-halved"
        required
      />
      <p
        v-if="form.confirmPassword"
        class="mt-[-0.75rem] text-xs font-medium"
        :class="form.password === form.confirmPassword ? 'text-emerald-600' : 'text-red-500'"
      >
        {{ form.password === form.confirmPassword ? '两次输入的密码一致。' : '两次输入的密码不一致。' }}
      </p>

      <div class="flex items-start gap-2 text-sm">
        <input type="checkbox" v-model="agreed" class="mt-1 rounded text-primary focus:ring-primary/20 border-gray-300">
        <span class="text-gray-500 leading-relaxed">
          我已阅读并同意
          <a href="#" class="text-primary font-bold hover:underline">《用户协议》</a>
          和
          <a href="#" class="text-primary font-bold hover:underline">《隐私政策》</a>
        </span>
      </div>

      <AppButton
        type="submit"
        class="w-full"
        size="lg"
        :loading="loading"
        :disabled="!agreed"
      >
        立即注册
      </AppButton>
    </form>

    <div class="mt-8 text-center">
      <span class="text-gray-500 font-medium">已有账号？</span>
      <router-link to="/login" class="text-primary font-black ml-1 hover:underline">返回登录</router-link>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import AppInput from '@/components/common/AppInput.vue'
import AppButton from '@/components/common/AppButton.vue'
import api from '@/api'
import { getPasswordHint, getPhoneHint, isValidPassword, isValidPhone, normalizePhoneInput } from '@/utils/auth'

const router = useRouter()
const loading = ref(false)
const showPassword = ref(false)
const agreed = ref(false)

const form = reactive({
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: '',
})

const hintClassMap = {
  default: 'text-gray-400',
  success: 'text-emerald-600',
  warning: 'text-amber-500',
  error: 'text-red-500',
} as const

const phoneHint = computed(() => getPhoneHint(form.phone))
const passwordHint = computed(() => getPasswordHint(form.password))

watch(() => form.phone, (value) => {
  const normalized = normalizePhoneInput(value)
  if (normalized !== value) {
    form.phone = normalized
  }
})

const handleRegister = async () => {
  if (loading.value) return
  if (!agreed.value) {
    alert('请先阅读并同意用户协议')
    return
  }
  if (!form.nickname.trim()) {
    alert('昵称不能为空')
    return
  }
  if (!isValidPhone(form.phone)) {
    alert('请输入正确的手机号')
    return
  }
  if (!isValidPassword(form.password)) {
    alert('密码需6-20位，包含字母和数字')
    return
  }
  if (form.password !== form.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }
  loading.value = true
  try {
    const res: any = await api.post('/auth/register', {
      nickname: form.nickname.trim(),
      phone: form.phone,
      password: form.password,
    })
    if (res.code === 200) {
      alert('注册成功，请登录')
      router.push({
        name: 'Login',
        query: { phone: form.phone },
      })
    } else {
      alert(res.message || '注册失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '注册出错')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.text-primary {
  color: #FF6926;
}

.bg-primary {
  background-color: #FF6926;
}

.shadow-primary\/20 {
  box-shadow: 0 10px 15px -3px rgba(255, 58, 31, 0.2);
}
</style>
