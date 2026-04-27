<template>
  <div class="min-h-screen bg-[#FFF9F0] pb-20">
    <!-- Header -->
    <div class="sticky top-16 z-40 bg-white/80 backdrop-blur-md border-b border-gray-100">
      <div class="max-w-3xl mx-auto px-4 h-16 flex items-center justify-between">
        <div class="flex items-center gap-4">
          <button @click="router.back()" class="w-10 h-10 rounded-full flex items-center justify-center hover:bg-gray-100 transition-colors">
            <i class="fa-solid fa-xmark text-gray-600"></i>
          </button>
          <h1 class="text-xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">发布新动态</h1>
        </div>
        <AppButton 
          variant="primary" 
          size="sm" 
          :loading="submitting" 
          :disabled="!isValid"
          @click="handleSubmit"
        >
          发布
        </AppButton>
      </div>
    </div>

    <div class="max-w-3xl mx-auto px-4 pt-10">
      <div class="bg-white rounded-[32px] shadow-xl p-8 md:p-12 border border-gray-50">
        <!-- Title Input -->
        <input
          v-model="form.title"
          type="text"
          placeholder="给动态起个吸引人的标题吧..."
          class="w-full text-2xl md:text-3xl font-black text-gray-900 placeholder:text-gray-300 border-none focus:ring-0 mb-8 p-0"
        />

        <!-- Tags -->
        <div class="flex flex-wrap gap-2 mb-8">
          <button
            v-for="tag in tags"
            :key="tag.id"
            class="px-5 py-2 rounded-full text-xs font-black transition-all border-2"
            :class="form.tag === tag.id ? 'bg-primary border-primary text-white shadow-lg shadow-primary/20' : 'bg-white border-gray-100 text-gray-400 hover:border-gray-200'"
            @click="form.tag = tag.id"
          >
            # {{ tag.name }}
          </button>
        </div>

        <!-- Content -->
        <textarea
          v-model="form.content"
          rows="8"
          placeholder="分享此刻的心情，或者向宠友请教..."
          class="w-full text-lg font-medium text-gray-700 placeholder:text-gray-300 border-none focus:ring-0 p-0 resize-none mb-10"
        ></textarea>

        <!-- Image Upload -->
        <div class="grid grid-cols-2 md:grid-cols-3 gap-4">
          <div
            v-for="(img, index) in form.images"
            :key="index"
            class="relative aspect-square rounded-2xl overflow-hidden group"
          >
            <img :src="img" class="w-full h-full object-cover" />
            <button
              @click="removeImage(index)"
              class="absolute top-2 right-2 w-8 h-8 bg-black/50 text-white rounded-full flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity"
            >
              <i class="fa-solid fa-xmark"></i>
            </button>
          </div>

          <div
            v-if="form.images.length < 9"
            @click="triggerUpload"
            class="aspect-square rounded-2xl border-2 border-dashed border-gray-100 hover:border-primary/50 hover:bg-primary/5 flex flex-col items-center justify-center cursor-pointer transition-all group"
          >
            <i class="fa-solid fa-camera text-3xl text-gray-200 group-hover:text-primary transition-colors"></i>
            <span class="text-xs font-black text-gray-300 group-hover:text-primary mt-2">添加图片</span>
            <input type="file" ref="fileInput" class="hidden" accept="image/*" multiple @change="handleFileChange" />
          </div>
        </div>
      </div>

      <!-- Tips -->
      <div class="mt-8 p-6 bg-blue-50/50 rounded-2xl border border-blue-100 flex gap-4">
        <i class="fa-solid fa-circle-info text-blue-400 mt-1"></i>
        <div class="text-sm text-blue-700 leading-relaxed font-medium">
          温馨提示：发布包含清晰宠物照片的动态能获得更多关注哦！如果是健康咨询，请尽量详细描述宠物情况。
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import AppButton from '@/components/common/AppButton.vue'
import api from '@/api'

const router = useRouter()
const route = useRoute()
const fileInput = ref<HTMLInputElement | null>(null)
const submitting = ref(false)

const tags = [
  { id: 'daily', name: '日常分享' },
  { id: 'medical', name: '健康咨询' },
  { id: 'experience', name: '养宠经验' },
  { id: 'lost', name: '寻宠启示' }
]

const form = reactive({
  title: '',
  content: '',
  tag: 'daily',
  images: [] as string[],
  isFromChat: false
})

const isValid = computed(() => {
  return form.title.trim() && form.content.trim()
})

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFileChange = async (e: Event) => {
  const files = (e.target as HTMLInputElement).files
  if (!files || files.length === 0) return

  const formData = new FormData()
  Array.from(files).forEach(file => {
    formData.append('files', file)
  })
  formData.append('folder', 'posts/')

  try {
    const res: any = await api.post('/files/upload/multiple', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    if (res.code === 200) {
      form.images.push(...res.data)
    } else {
      alert(res.message || '图片上传失败')
    }
  } catch (error: any) {
    alert('上传出错，请检查网络')
  }
}

const removeImage = (index: number) => {
  form.images.splice(index, 1)
}

const handleSubmit = async () => {
  if (!isValid.value || submitting.value) return
  submitting.value = true
  
  try {
    const res: any = await api.post('/posts', form)
    if (res.code === 200) {
      router.push('/community')
    } else {
      alert(res.message || '发布失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '网络请求出错')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  // 处理从聊天跳转过来的初始化
  if (route.query.initialTitle) {
    form.title = route.query.initialTitle as string
  }
  if (route.query.initialContent) {
    form.content = route.query.initialContent as string
    form.tag = 'medical'
    form.isFromChat = true
  }
})
</script>

