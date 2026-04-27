<template>
  <div class="empty-state flex flex-col items-center justify-center p-12 text-center">
    <div class="empty-icon-wrapper mb-6 relative">
      <div class="w-32 h-32 bg-gray-50 rounded-full flex items-center justify-center border-4 border-dashed border-gray-200">
        <i :class="[icon, 'text-5xl text-gray-300']"></i>
      </div>
      <div class="absolute -bottom-2 -right-2 w-12 h-12 bg-white rounded-full shadow-lg flex items-center justify-center border border-gray-100">
        <i class="fas fa-question text-primary text-xl"></i>
      </div>
    </div>
    <h3 class="text-xl font-bold text-gray-800 mb-2">{{ title }}</h3>
    <p v-if="description" class="text-gray-500 max-w-xs mx-auto leading-relaxed">{{ description }}</p>
    <div v-if="$slots.default" class="mt-8">
      <slot></slot>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  icon?: string
  title?: string
  description?: string
}

withDefaults(defineProps<Props>(), {
  icon: 'fas fa-paw',
  title: '暂无数据',
  description: '这里空空如也，快去看看其他地方吧'
})
</script>

<style scoped>
.text-primary {
  color: #FF6926;
}
</style>
