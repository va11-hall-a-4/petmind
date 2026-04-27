<template>
  <div v-if="show" class="loading-overlay fixed inset-0 z-50 flex flex-col items-center justify-center bg-white/80 backdrop-blur-sm">
    <div class="loading-spinner mb-4 relative">
      <div class="w-16 h-16 border-4 border-gray-200 border-t-primary rounded-full animate-spin"></div>
      <div class="absolute inset-0 flex items-center justify-center">
        <i class="fas fa-paw text-primary text-2xl animate-pulse"></i>
      </div>
    </div>
    <p v-if="text" class="text-gray-600 font-medium animate-pulse">{{ text }}</p>
  </div>
</template>

<script setup lang="ts">
interface Props {
  show?: boolean
  text?: string
}

withDefaults(defineProps<Props>(), {
  show: true,
  text: '加载中...'
})
</script>

<style scoped>
.border-t-primary {
  border-top-color: #FF6926;
}

.text-primary {
  color: #FF6926;
}
</style>
