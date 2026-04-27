<template>
  <div class="min-h-screen bg-[#FFF9F0] pb-20">
    <div class="mx-auto max-w-6xl px-4 pt-8">
      <section class="overflow-hidden rounded-[32px] bg-[#FF8A4D] p-8 text-white shadow-[0_24px_70px_rgba(255,105,38,0.18)]">
        <p class="text-xs font-black uppercase tracking-[0.32em] text-white/70">Recognition Archive</p>
        <div class="mt-4 flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
          <div>
            <h1 class="text-3xl font-black tracking-tight md:text-4xl" style="font-family: 'ZCOOL XiaoWei', sans-serif;">
              宠物档案
            </h1>
            <p class="mt-3 max-w-2xl text-sm leading-7 text-white/85 md:text-base">
              这里保存的是你主动收藏下来的 AI 识别档案，不会自动进入“我的宠物”。感兴趣的动物、路上遇到的陌生毛孩子，也可以单独留档。
            </p>
          </div>

          <router-link
            to="/recognition"
            class="inline-flex items-center justify-center gap-2 rounded-full bg-white/18 px-5 py-3 text-sm font-black text-white transition hover:bg-white/28"
          >
            <i class="fa-solid fa-camera"></i>
            去识别新图片
          </router-link>
        </div>
      </section>

      <section class="mt-8">
        <div class="mb-5 flex items-center justify-between">
          <div>
            <h2 class="text-2xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">已保存档案</h2>
            <p class="mt-1 text-sm font-medium text-gray-500">按保存时间倒序展示，方便回看识别结果。</p>
          </div>
          <span class="rounded-full bg-white px-4 py-2 text-sm font-black text-gray-700 shadow-sm">
            {{ records.length }} 份档案
          </span>
        </div>

        <div v-if="loading" class="rounded-[28px] bg-white px-6 py-14 text-center shadow-[0_18px_48px_rgba(15,23,42,0.06)]">
          <div class="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-[#FFF5EB] text-[#FF6926]">
            <i class="fa-solid fa-spinner fa-spin text-xl"></i>
          </div>
          <p class="text-lg font-black text-gray-900">正在加载宠物档案...</p>
        </div>

        <AppEmpty
          v-else-if="records.length === 0"
          icon="fa-solid fa-folder-open"
          title="还没有宠物档案"
          description="去识别一张图片，再把感兴趣的识别结果加入宠物档案。"
          action-text="去识别"
          @action="goRecognition"
        />

        <div v-else class="grid gap-6 md:grid-cols-2 xl:grid-cols-3">
          <article
            v-for="record in records"
            :key="record.id"
            class="overflow-hidden rounded-[28px] bg-white shadow-[0_16px_42px_rgba(15,23,42,0.08)]"
          >
            <div class="relative aspect-[4/3] min-h-[220px] min-w-full overflow-hidden bg-[#FFF1E2]">
              <AppFallbackImage
                :src="record.imageUrl"
                :alt="record.breed"
                img-class="h-full w-full object-cover"
                fallback-class="flex h-full min-h-[220px] w-full min-w-full items-center justify-center text-[#FF8A4D]"
              >
                <i :class="getArchiveIcon(record.species)" class="text-5xl"></i>
              </AppFallbackImage>

              <div class="absolute left-4 top-4 flex flex-wrap gap-2">
                <span class="rounded-full bg-black/55 px-3 py-1 text-[10px] font-black uppercase tracking-[0.25em] text-white backdrop-blur">
                  {{ getSpeciesLabel(record.species) }}
                </span>
                <span
                  class="rounded-full px-3 py-1 text-[10px] font-black uppercase tracking-[0.25em] text-white backdrop-blur"
                  :class="record.isLowConfidence ? 'bg-[#FF7A59]' : 'bg-[#22C55E]'"
                >
                  {{ record.confidence }}%
                </span>
              </div>
            </div>

            <div class="space-y-4 p-5">
              <div>
                <h3 class="text-xl font-black text-gray-900">{{ record.breed }}</h3>
                <p class="mt-2 text-sm leading-6 text-gray-500">
                  {{ record.description || '已保存识别结果，稍后可以继续回看。' }}
                </p>
              </div>

              <div class="flex items-center justify-between text-xs font-bold uppercase tracking-[0.16em] text-gray-400">
                <span>{{ formatArchiveTime(record.createTime) }}</span>
                <span>{{ record.isLowConfidence ? '低置信度' : '高置信度' }}</span>
              </div>
            </div>
          </article>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import AppEmpty from '@/components/common/AppEmpty.vue'
import AppFallbackImage from '@/components/common/AppFallbackImage.vue'
import api from '@/api'
import type { RecognitionHistory } from '@/types/recognition'

const router = useRouter()
const loading = ref(false)
const records = ref<RecognitionHistory[]>([])

const normalizeRecord = (record: any): RecognitionHistory => ({
  id: String(record?.id ?? ''),
  imageUrl: record?.imageUrl || '',
  breed: record?.breed || '未知品种',
  species: record?.species || 'other',
  confidence: Number(record?.confidence || 0),
  description: record?.description || '',
  isLowConfidence: Boolean(record?.isLowConfidence),
  createTime: record?.createTime || '',
})

const loadRecords = async () => {
  loading.value = true
  try {
    const res: any = await api.get('/recognition/history')
    records.value = res.code === 200 ? (res.data || []).map(normalizeRecord) : []
  } catch (error) {
    console.error('加载宠物档案失败:', error)
    records.value = []
  } finally {
    loading.value = false
  }
}

const getSpeciesLabel = (species?: string) => {
  if (species === 'dog') return '狗狗档案'
  if (species === 'cat') return '猫咪档案'
  return '宠物档案'
}

const getArchiveIcon = (species?: string) => {
  if (species === 'dog') return 'fa-solid fa-dog'
  if (species === 'cat') return 'fa-solid fa-cat'
  return 'fa-solid fa-paw'
}

const formatArchiveTime = (value?: string) => {
  if (!value) return '刚刚保存'
  const date = dayjs(value)
  return date.isValid() ? date.format('YYYY.MM.DD HH:mm') : '刚刚保存'
}

const goRecognition = () => {
  router.push('/recognition')
}

onMounted(async () => {
  await loadRecords()
})
</script>
