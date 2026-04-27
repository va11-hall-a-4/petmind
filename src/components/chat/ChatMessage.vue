<template>
  <div
    class="flex flex-col mb-6 animate-fade-in"
    :class="message.role === 'user' ? 'items-end' : 'items-start'"
  >
    <!-- User Message -->
    <template v-if="message.role === 'user'">
      <div class="flex items-start gap-3 max-w-[85%]">
        <div class="bg-primary text-white p-4 rounded-2xl rounded-tr-none shadow-lg shadow-primary/10">
          <p class="whitespace-pre-wrap leading-relaxed">{{ message.content }}</p>
        </div>
        <div class="w-10 h-10 bg-gray-200 rounded-full flex items-center justify-center shrink-0">
          <i class="fas fa-user text-gray-500"></i>
        </div>
      </div>
    </template>

    <!-- Assistant Message -->
    <template v-else>
      <div class="flex items-start gap-3 max-w-[90%] w-full">
        <div class="w-10 h-10 bg-primary/10 rounded-full flex items-center justify-center shrink-0 border border-primary/20">
          <i class="fas fa-user-doctor text-primary"></i>
        </div>
        
        <div class="flex-1 space-y-4">
          <!-- Main Content -->
          <div class="bg-white p-5 rounded-2xl rounded-tl-none shadow-sm border border-gray-100">
            <AppMarkdown :content="message.content" />
          </div>

          <!-- Medical Meta (Only for Medical Mode) -->
          <div v-if="message.medicalMeta" class="space-y-4 animate-fade-in-up">
            <!-- Medical Light -->
            <div 
              class="flex items-center gap-3 p-4 rounded-2xl border"
              :class="lightClasses[message.medicalMeta.medicalLight]"
            >
              <i class="fas fa-circle text-xl" :class="lightIconClasses[message.medicalMeta.medicalLight]"></i>
              <span class="font-black">{{ lightLabels[message.medicalMeta.medicalLight] }}</span>
            </div>

            <!-- Detailed Analysis -->
            <div v-if="hasAnalysisSections" class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div v-if="message.medicalMeta.possibleCauses.length" class="bg-blue-50/50 p-4 rounded-2xl border border-blue-100">
                <h4 class="text-blue-900 font-black mb-2 flex items-center gap-2">
                  <i class="fas fa-magnifying-glass-chart"></i> 可能原因
                </h4>
                <ul class="text-blue-800 text-sm space-y-1">
                  <li v-for="cause in message.medicalMeta.possibleCauses" :key="cause" class="flex items-start gap-2">
                    <span class="mt-1.5 w-1.5 h-1.5 rounded-full bg-blue-400 shrink-0"></span>
                    {{ cause }}
                  </li>
                </ul>
              </div>

              <div v-if="message.medicalMeta.homeCare.length" class="bg-green-50/50 p-4 rounded-2xl border border-green-100">
                <h4 class="text-green-900 font-black mb-2 flex items-center gap-2">
                  <i class="fas fa-house-medical"></i> 居家护理
                </h4>
                <ul class="text-green-800 text-sm space-y-1">
                  <li v-for="care in message.medicalMeta.homeCare" :key="care" class="flex items-start gap-2">
                    <span class="mt-1.5 w-1.5 h-1.5 rounded-full bg-green-400 shrink-0"></span>
                    {{ care }}
                  </li>
                </ul>
              </div>
            </div>

            <!-- Medicine & Disclaimer -->
            <div v-if="hasMedicineOrDisclaimer" class="bg-gray-50 p-4 rounded-2xl border border-gray-100 text-sm text-gray-500">
              <template v-if="message.medicalMeta.medicineSuggestions.length">
                <p class="font-bold text-gray-700 mb-1">用药建议：</p>
                <p class="mb-3">{{ message.medicalMeta.medicineSuggestions.join('、') }}</p>
              </template>
              <p v-if="message.medicalMeta.disclaimer" class="text-xs italic border-t pt-2 border-gray-200">
                <i class="fas fa-triangle-exclamation mr-1"></i>
                {{ message.medicalMeta.disclaimer }}
              </p>
            </div>

            <!-- Action Buttons -->
            <div class="flex gap-2">
              <AppButton variant="outline" size="sm" class="flex-1" @click="$emit('post-to-community', message)">
                <template #icon><i class="fas fa-comments"></i></template>
                发帖求助
              </AppButton>
              <AppButton variant="ghost" size="sm" class="w-10 h-10 !p-0" @click="copyContent">
                <i class="fas fa-copy"></i>
              </AppButton>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { ChatMessage } from '@/types/chat'
import AppMarkdown from '@/components/common/AppMarkdown.vue'
import AppButton from '@/components/common/AppButton.vue'

const props = defineProps<{
  message: ChatMessage
}>()

const emit = defineEmits(['post-to-community'])

const hasAnalysisSections = computed(() => {
  const meta = props.message.medicalMeta
  return Boolean(meta && (meta.possibleCauses.length || meta.homeCare.length))
})

const hasMedicineOrDisclaimer = computed(() => {
  const meta = props.message.medicalMeta
  return Boolean(meta && (meta.medicineSuggestions.length || meta.disclaimer))
})

const lightClasses = {
  red: 'bg-red-50 border-red-100 text-red-700',
  yellow: 'bg-yellow-50 border-yellow-100 text-yellow-700',
  green: 'bg-green-50 border-green-100 text-green-700'
}

const lightIconClasses = {
  red: 'text-red-500',
  yellow: 'text-yellow-500',
  green: 'text-green-500'
}

const lightLabels = {
  red: '立即就医',
  yellow: '建议就诊',
  green: '居家观察'
}

const copyContent = () => {
  navigator.clipboard.writeText(props.message.content)
  alert('内容已复制')
}
</script>

<style scoped>
.bg-primary {
  background-color: #FF6926;
}

.text-primary {
  color: #FF6926;
}

.shadow-primary\/10 {
  box-shadow: 0 4px 12px rgba(255, 58, 31, 0.1);
}

.animate-fade-in {
  animation: fadeIn 0.3s ease-out;
}

.animate-fade-in-up {
  animation: fadeInUp 0.4s ease-out;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
