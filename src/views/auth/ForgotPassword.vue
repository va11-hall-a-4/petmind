<template>
  <div class="w-full max-w-md bg-white rounded-[32px] p-10 shadow-2xl border border-gray-100">
    <div class="text-center mb-10">
      <img src="/logo.png" class="w-16 h-16 mx-auto mb-6 shadow-lg shadow-primary/20 object-contain" alt="logo" />
      <h1 class="text-3xl font-black text-gray-900 tracking-tight" style="font-family: 'ZCOOL XiaoWei', sans-serif;">找回密码</h1>
      <p class="text-gray-500 mt-2 font-medium">通过注册手机号和昵称重设登录密码</p>
    </div>

    <form @submit.prevent="handleResetPassword" class="space-y-6">
      <AppInput
        v-model="form.phone"
        type="tel"
        placeholder="请输入注册手机号"
        label="手机号"
        icon="fa-solid fa-mobile-screen"
        required
      />
      <p class="mt-[-0.75rem] text-xs font-medium" :class="hintClassMap[phoneHint.type]">
        {{ phoneHint.text }}
      </p>

      <AppInput
        v-model="form.nickname"
        placeholder="请输入注册时的昵称"
        label="注册昵称"
        icon="fa-solid fa-user"
        required
      />

      <div class="relative">
        <AppInput
          v-model="form.newPassword"
          :type="showPassword ? 'text' : 'password'"
          placeholder="请输入新密码"
          label="新密码"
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
        placeholder="请再次输入新密码"
        label="确认新密码"
        icon="fa-solid fa-shield-halved"
        required
      />
      <p
        v-if="form.confirmPassword"
        class="mt-[-0.75rem] text-xs font-medium"
        :class="form.newPassword === form.confirmPassword ? 'text-emerald-600' : 'text-red-500'"
      >
        {{ form.newPassword === form.confirmPassword ? '两次输入的密码一致。' : '两次输入的密码不一致。' }}
      </p>

      <div class="rounded-2xl bg-[#FFF5EB] px-4 py-3 text-xs leading-6 text-gray-500">
        当前找回方式为手机号 + 注册昵称校验。后续如果接入短信或邮箱验证码，建议升级为双重验证。
      </div>

      <AppButton
        type="submit"
        class="w-full"
        size="lg"
        :loading="loading"
      >
        重设密码
      </AppButton>
    </form>

    <div class="mt-8 text-center">
      <span class="text-gray-500 font-medium">想起密码了？</span>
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

const form = reactive({
  phone: '',
  nickname: '',
  newPassword: '',
  confirmPassword: '',
})

const hintClassMap = {
  default: 'text-gray-400',
  success: 'text-emerald-600',
  warning: 'text-amber-500',
  error: 'text-red-500',
} as const

const phoneHint = computed(() => getPhoneHint(form.phone))
const passwordHint = computed(() => getPasswordHint(form.newPassword))

watch(() => form.phone, (value) => {
  const normalized = normalizePhoneInput(value)
  if (normalized !== value) {
    form.phone = normalized
  }
})

const handleResetPassword = async () => {
  if (loading.value) return
  if (!isValidPhone(form.phone)) {
    alert('请输入正确的手机号')
    return
  }
  if (!form.nickname.trim()) {
    alert('请输入注册时使用的昵称')
    return
  }
  if (!isValidPassword(form.newPassword)) {
    alert('新密码需6-20位，包含字母和数字')
    return
  }
  if (form.newPassword !== form.confirmPassword) {
    alert('两次输入的密码不一致')
    return
  }

  loading.value = true
  try {
    const res: any = await api.post('/auth/forgot-password', {
      phone: form.phone,
      nickname: form.nickname.trim(),
      newPassword: form.newPassword,
    })

    if (res.code !== 200) {
      alert(res.message || '重设密码失败')
      return
    }

    alert('密码已重设，请使用新密码登录')
    await router.replace({
      name: 'Login',
      query: { phone: form.phone },
    })
  } catch (error: any) {
    alert(error.response?.data?.message || '重设密码失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.text-primary {
  color: #FF6926;
}

.shadow-primary\/20 {
  box-shadow: 0 10px 15px -3px rgba(255, 58, 31, 0.2);
}
</style>
