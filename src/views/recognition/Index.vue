<template>
  <div class="min-h-screen bg-[#FFF9F0] pb-20">
    <div class="sticky top-16 z-40 border-b border-gray-100 bg-white/80 backdrop-blur-md">
      <div class="mx-auto flex h-16 max-w-7xl items-center justify-between px-4">
        <div class="flex items-center gap-4">
          <router-link to="/" class="flex h-10 w-10 items-center justify-center rounded-full transition-colors hover:bg-gray-100">
            <i class="fa-solid fa-arrow-left text-gray-600"></i>
          </router-link>
          <h1 class="text-xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">宠物品种识别</h1>
        </div>

        <router-link to="/user/recognition-history" class="flex items-center gap-2 text-sm font-bold text-gray-500 transition-colors hover:text-primary">
          <i class="fa-solid fa-folder-open"></i>
          宠物档案
        </router-link>
      </div>
    </div>

    <div class="mx-auto max-w-4xl px-4 pt-12">
      <div class="mb-12 text-center">
        <h2 class="mb-4 text-4xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">拍照识别品种</h2>
        <p class="font-medium text-gray-500">上传清晰正面照，AI 智能助手 3 秒内告诉你结果</p>
      </div>

      <div class="mb-12">
        <AppImageUploader
          :class="['shadow-xl', { 'opacity-50 pointer-events-none': recognizing }]"
          @upload="handleUpload"
          @remove="handleRemove"
        />
      </div>

      <div v-if="recognizing" class="animate-fade-in py-12 text-center">
        <div class="relative mx-auto mb-6 flex h-20 w-20 items-center justify-center rounded-full bg-primary/10">
          <div class="absolute inset-0 animate-spin rounded-full border-4 border-primary border-t-transparent"></div>
          <i class="fas fa-paw animate-pulse text-3xl text-primary"></i>
        </div>
        <h3 class="mb-2 text-xl font-bold text-gray-900">正在智能识别中...</h3>
        <p class="text-gray-500">AI 正在努力分析毛孩子的品种特征</p>
      </div>

      <div v-if="result && !recognizing" class="animate-fade-in-up">
        <div v-if="result.confidence < 70" class="mb-8 flex items-center gap-4 rounded-2xl bg-yellow-500 p-4 text-white shadow-lg shadow-yellow-500/20">
          <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-white/20">
            <i class="fa-solid fa-triangle-exclamation text-xl"></i>
          </div>
          <p class="font-bold">识别结果置信度较低，建议重新上传清晰、光线充足的正面照片。</p>
        </div>

        <div class="flex flex-col overflow-hidden rounded-[32px] border border-gray-100 bg-white shadow-2xl md:flex-row">
          <div class="relative h-[360px] shrink-0 bg-gray-50 md:w-[360px]">
            <img :src="previewUrl" class="h-full w-full object-cover" alt="pet-photo">
            <div class="absolute inset-0 bg-gradient-to-t from-black/40 to-transparent"></div>
            <div class="absolute bottom-6 left-6 flex items-center gap-2 text-white">
              <i class="fa-solid fa-dog text-2xl" v-if="result.species === 'dog'"></i>
              <i class="fa-solid fa-cat text-2xl" v-else></i>
              <span class="text-sm font-bold uppercase tracking-wider">AI 识别照片</span>
            </div>
          </div>

          <div class="flex flex-1 flex-col p-10">
            <div class="mb-8">
              <h3 class="mb-4 text-[40px] font-black tracking-tight text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">
                {{ result.breed }}
              </h3>

              <div class="space-y-4">
                <div class="mb-1 flex items-center justify-between">
                  <span class="text-sm font-black uppercase tracking-widest text-gray-500">识别置信度</span>
                  <span class="text-lg font-black text-primary">{{ result.confidence }}%</span>
                </div>
                <div class="h-3 overflow-hidden rounded-full bg-gray-100">
                  <div
                    class="h-full bg-[#FF6926] transition-all duration-1000 ease-out"
                    :style="{ width: `${result.confidence}%` }"
                  ></div>
                </div>
              </div>
            </div>

            <p class="mb-10 flex-1 font-medium leading-relaxed text-gray-500">
              {{ result.description }}
            </p>

            <div class="rounded-[24px] border border-[#FF6926]/12 bg-[#FFF5EB] p-5">
              <div class="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <div>
                  <p class="text-xs font-black uppercase tracking-[0.28em] text-[#FF8D73]">独立保存</p>
                  <p class="mt-2 text-sm leading-6 text-gray-600">
                    加入宠物档案只会收藏这次识别结果，不会自动加入“我的宠物”。
                  </p>
                </div>
                <div class="shrink-0">
                  <AppButton variant="primary" size="lg" @click="saveToArchive" :loading="saving">
                    <template #icon><i class="fa-solid fa-folder-plus"></i></template>
                    加入到宠物档案
                  </AppButton>
                </div>
              </div>
            </div>

            <div class="mt-4">
              <AppButton variant="outline" size="lg" class="w-full" @click="reset">
                <template #icon><i class="fa-solid fa-rotate-right"></i></template>
                重新识别
              </AppButton>
            </div>
          </div>
        </div>
      </div>
    </div>

    <AppModal :show="showSuccessModal" title="保存成功" @close="showSuccessModal = false">
      <div class="py-6 text-center">
        <div class="mx-auto mb-6 flex h-20 w-20 items-center justify-center rounded-full bg-green-100">
          <i class="fa-solid fa-circle-check text-4xl text-green-500"></i>
        </div>
        <h4 class="mb-2 text-2xl font-bold text-gray-900">已保存到宠物档案</h4>
        <p class="mb-8 text-gray-500">这次识别结果已进入独立宠物档案，不会出现在“我的宠物”里。</p>
        <AppButton variant="primary" size="lg" class="w-full" @click="goToArchive">
          前往宠物档案
        </AppButton>
      </div>
    </AppModal>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import AppImageUploader from '@/components/common/AppImageUploader.vue'
import AppButton from '@/components/common/AppButton.vue'
import AppModal from '@/components/common/AppModal.vue'
import api from '@/api'
import { useUserStore } from '@/stores/modules/user'

const router = useRouter()
const userStore = useUserStore()
const recognizing = ref(false)
const saving = ref(false)
const showSuccessModal = ref(false)
const previewUrl = ref('')
const result = ref<any>(null)

const handleUpload = async ({ file, previewUrl: url }: any) => {
  previewUrl.value = url
  recognizing.value = true

  try {
    const formData = new FormData()
    formData.append('image', file)

    const res: any = await api.post('/recognition/identify', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })

    if (res.code === 200) {
      result.value = res.data
    } else {
      alert(res.message || '识别失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '网络请求出错')
  } finally {
    recognizing.value = false
  }
}

const handleRemove = () => {
  result.value = null
  previewUrl.value = ''
}

const reset = () => {
  result.value = null
  previewUrl.value = ''
}

const saveToArchive = async () => {
  if (!result.value) return

  if (!userStore.token) {
    alert('请先登录后再加入宠物档案')
    router.push('/login')
    return
  }

  saving.value = true
  try {
    const res: any = await api.post('/recognition/archive', {
      imageUrl: result.value.imageUrl || '',
      breed: result.value.breed,
      species: result.value.species,
      confidence: result.value.confidence,
      description: result.value.description || '',
      isLowConfidence: result.value.confidence < 70,
    })

    if (res.code === 200) {
      showSuccessModal.value = true
    } else {
      alert(res.message || '保存失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '保存出错')
  } finally {
    saving.value = false
  }
}

const goToArchive = () => {
  showSuccessModal.value = false
  router.push('/user/recognition-history')
}
</script>

<style scoped>
.bg-primary {
  background-color: #FF6926;
}

.text-primary {
  color: #FF6926;
}

.border-primary {
  border-color: #FF6926;
}

.bg-primary-light {
  background-color: #FF8A4D;
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}

.animate-fade-in-up {
  animation: fadeInUp 0.6s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
