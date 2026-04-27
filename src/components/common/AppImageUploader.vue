<template>
  <div
    :class="[
      'uploader-container relative transition-all duration-300 border-2 border-dashed rounded-3xl cursor-pointer flex flex-col items-center justify-center p-8 text-center',
      isDragging ? 'border-primary bg-primary/5' : 'border-gray-200 bg-gray-50 hover:border-primary/50 hover:bg-white',
      $attrs.class
    ]"
    @dragover.prevent="onDragOver"
    @dragleave.prevent="onDragLeave"
    @drop.prevent="onDrop"
    @click="triggerUpload"
  >
    <input
      type="file"
      ref="fileInput"
      class="hidden"
      accept="image/*"
      @change="onFileChange"
    />

    <template v-if="!previewUrl">
      <div class="icon-wrapper mb-6 relative">
        <div class="w-24 h-24 bg-white rounded-2xl shadow-sm flex items-center justify-center border border-gray-100 transition-transform duration-300 group-hover:scale-110">
          <i class="fas fa-cloud-arrow-up text-5xl text-gray-300 transition-colors duration-300 group-hover:text-primary"></i>
        </div>
      </div>
      <h3 class="text-xl font-bold text-gray-800 mb-2">拖拽图片到这里，或点击上传</h3>
      <p class="text-gray-500 max-w-xs mx-auto leading-relaxed">
        支持 JPG、PNG 格式，最大 10MB
      </p>
    </template>

    <template v-else>
      <div class="preview-wrapper relative w-full h-full max-h-80 overflow-hidden rounded-2xl group">
        <img :src="previewUrl" class="w-full h-full object-contain" />
        <div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-4">
          <button @click.stop="triggerUpload" class="w-12 h-12 bg-white rounded-full flex items-center justify-center text-gray-800 hover:text-primary transition-colors">
            <i class="fas fa-rotate-right text-xl"></i>
          </button>
          <button @click.stop="removeFile" class="w-12 h-12 bg-white rounded-full flex items-center justify-center text-gray-800 hover:text-red-500 transition-colors">
            <i class="fas fa-trash-can text-xl"></i>
          </button>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, defineEmits } from 'vue'

const emit = defineEmits(['upload', 'remove'])
const fileInput = ref<HTMLInputElement | null>(null)
const previewUrl = ref<string | null>(null)
const isDragging = ref(false)

const triggerUpload = () => {
  fileInput.value?.click()
}

const handleFile = (file: File) => {
  if (file.size > 10 * 1024 * 1024) {
    alert('文件大小不能超过10MB')
    return
  }
  if (!file.type.startsWith('image/')) {
    alert('请选择图片文件')
    return
  }

  const reader = new FileReader()
  reader.onload = (e) => {
    previewUrl.value = e.target?.result as string
    emit('upload', { file, previewUrl: previewUrl.value })
  }
  reader.readAsDataURL(file)
}

const onFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement
  if (target.files && target.files[0]) {
    handleFile(target.files[0])
  }
}

const onDragOver = () => {
  isDragging.value = true
}

const onDragLeave = () => {
  isDragging.value = false
}

const onDrop = (event: DragEvent) => {
  isDragging.value = false
  if (event.dataTransfer?.files && event.dataTransfer.files[0]) {
    handleFile(event.dataTransfer.files[0])
  }
}

const removeFile = () => {
  previewUrl.value = null
  if (fileInput.value) {
    fileInput.value.value = ''
  }
  emit('remove')
}
</script>

<style scoped>
.uploader-container {
  min-height: 320px;
}

.border-primary {
  border-color: #FF6926;
}

.bg-primary\/5 {
  background-color: rgba(255, 58, 31, 0.05);
}

.text-primary {
  color: #FF6926;
}

.hover\:border-primary\/50:hover {
  border-color: rgba(255, 58, 31, 0.5);
}
</style>
