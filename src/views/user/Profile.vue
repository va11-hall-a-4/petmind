<template>
  <div class="min-h-screen bg-[#FFF9F0] pb-24 md:pb-12">
    <div class="max-w-6xl mx-auto px-4 pt-8">
      <section class="relative overflow-hidden rounded-[36px] bg-[#FF8A4D] text-white shadow-[0_24px_80px_rgba(255,105,38,0.22)]">
        <div class="absolute -top-24 -right-16 h-56 w-56 rounded-full bg-white/12 blur-2xl"></div>
        <div class="absolute -bottom-20 left-10 h-48 w-48 rounded-full bg-black/10 blur-3xl"></div>

        <div class="relative p-6 md:p-8 lg:p-10">
          <div class="mb-8 flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
            <div>
              <p class="mb-2 text-xs font-black uppercase tracking-[0.35em] text-white/70">Personal Center</p>
              <h1 class="text-3xl font-black tracking-tight md:text-4xl" style="font-family: 'ZCOOL XiaoWei', sans-serif;">
                {{ displayName }}
              </h1>
              <p class="mt-3 max-w-2xl text-sm leading-7 text-white/80 md:text-base">
                {{ profileSummary }}
              </p>
            </div>

            <AppButton
              variant="ghost"
              class="profile-edit-btn self-start !rounded-full !px-5 !py-3 !text-white"
              @click="openProfileEditor"
            >
              <template #icon><i class="fa-solid fa-pen"></i></template>
              编辑资料
            </AppButton>
          </div>

          <div class="grid gap-8 lg:grid-cols-[148px_minmax(0,1fr)]">
            <div class="flex flex-col items-center text-center lg:items-start lg:text-left">
              <div class="relative mb-5 min-h-[8rem] min-w-[8rem]">
                <AppFallbackImage
                  :src="profileAvatar"
                  alt="avatar"
                  img-class="h-32 w-32 rounded-full border-4 border-white object-cover shadow-[0_14px_40px_rgba(0,0,0,0.18)]"
                  fallback-class="flex h-32 w-32 min-h-[8rem] min-w-[8rem] items-center justify-center rounded-full border-4 border-white bg-white/15 text-white shadow-[0_14px_40px_rgba(0,0,0,0.18)]"
                  icon-class="fa-solid fa-user text-4xl"
                />
                <span class="absolute bottom-3 right-3 h-4 w-4 rounded-full border-2 border-white bg-[#22C55E]"></span>
                <button
                  type="button"
                  class="absolute bottom-0 right-0 flex h-10 w-10 items-center justify-center rounded-full bg-white text-[#FF6926] shadow-lg transition hover:scale-105"
                  @click="openProfileEditor"
                >
                  <i class="fa-solid fa-camera"></i>
                </button>
              </div>

              <div class="rounded-full bg-white/16 px-4 py-2 text-xs font-bold text-white/85 backdrop-blur">
                在线中
              </div>
            </div>

            <div class="space-y-6">
              <div class="flex flex-wrap items-center gap-3">
                <span class="rounded-full bg-white/12 px-4 py-2 text-sm font-bold text-white/90">
                  <i class="fa-solid fa-paw mr-2"></i>{{ pets.length }} 只宠物
                </span>
                <span class="rounded-full bg-white/12 px-4 py-2 text-sm font-bold text-white/90">
                  <i class="fa-solid fa-comments mr-2"></i>{{ formatLargeNumber(totalChatMessages) }} 条对话
                </span>
                <span
                  v-if="userStore.userInfo?.location"
                  class="rounded-full bg-white/12 px-4 py-2 text-sm font-bold text-white/90"
                >
                  <i class="fa-solid fa-location-dot mr-2"></i>{{ userStore.userInfo?.location }}
                </span>
              </div>

              <div class="grid gap-3 sm:grid-cols-2">
                <div class="rounded-[24px] bg-white/10 p-5 backdrop-blur-sm">
                  <p class="mb-2 text-xs font-black uppercase tracking-[0.28em] text-white/60">联系方式</p>
                  <div class="space-y-2 text-sm font-medium text-white/90">
                    <p v-if="userStore.userInfo?.phone">
                      <i class="fa-solid fa-mobile-screen-button mr-2 text-white/70"></i>{{ maskedPhone }}
                    </p>
                    <p v-if="userStore.userInfo?.email">
                      <i class="fa-solid fa-envelope mr-2 text-white/70"></i>{{ userStore.userInfo?.email }}
                    </p>
                    <p v-if="!userStore.userInfo?.phone && !userStore.userInfo?.email">完善联系方式，便于找回账号与接收通知。</p>
                  </div>
                </div>

                <div class="rounded-[24px] bg-white/10 p-5 backdrop-blur-sm">
                  <p class="mb-2 text-xs font-black uppercase tracking-[0.28em] text-white/60">养宠档案</p>
                  <div class="space-y-2 text-sm font-medium text-white/90">
                    <p>
                      <i class="fa-solid fa-seedling mr-2 text-white/70"></i>{{ petYearsText }}
                    </p>
                    <p>
                      <i class="fa-solid fa-calendar-days mr-2 text-white/70"></i>加入于 {{ joinMonthText }}
                    </p>
                    <p>
                      <i class="fa-solid fa-file-lines mr-2 text-white/70"></i>{{ posts.length }} 篇帖子
                    </p>
                  </div>
                </div>
              </div>

              <div class="grid gap-4 sm:grid-cols-3">
                <div v-for="item in highlightStats" :key="item.label" class="rounded-[24px] bg-white px-5 py-4 text-[#1A1A1A] shadow-[0_16px_36px_rgba(0,0,0,0.08)]">
                  <p class="text-2xl font-black">{{ item.value }}</p>
                  <p class="mt-1 text-xs font-bold uppercase tracking-[0.24em] text-gray-400">{{ item.label }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="mt-8">
        <div class="mb-5 flex items-center justify-between">
          <div>
            <h2 class="text-2xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">快捷功能</h2>
            <p class="mt-1 text-sm font-medium text-gray-500">常用能力集中在这里，减少来回切换。</p>
          </div>
        </div>

        <div class="grid grid-cols-2 gap-4 md:grid-cols-3 xl:grid-cols-6">
          <button
            v-for="action in quickActions"
            :key="action.title"
            type="button"
            class="group rounded-[24px] border border-white bg-white p-5 text-left shadow-[0_12px_30px_rgba(15,23,42,0.06)] transition duration-300 hover:-translate-y-1.5 hover:shadow-[0_18px_40px_rgba(15,23,42,0.1)]"
            @click="router.push(action.path)"
          >
            <div class="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-[#FFF0EB] text-xl text-[#FF6926] transition group-hover:scale-105 group-hover:bg-[#FFE3DA]">
              <i :class="action.icon"></i>
            </div>
            <p class="text-sm font-black text-gray-900">{{ action.title }}</p>
            <p class="mt-1 text-xs leading-5 text-gray-500">{{ action.description }}</p>
          </button>
        </div>
      </section>

      <section class="mt-8 grid gap-8 xl:grid-cols-[1.3fr_0.95fr]">
        <div class="rounded-[32px] border border-white bg-white/95 p-6 shadow-[0_18px_50px_rgba(15,23,42,0.06)]">
          <div class="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 class="text-2xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">我的宠物</h2>
              <p class="mt-1 text-sm font-medium text-gray-500">管理你自己养的宠物，记录每个毛孩子的基本信息和照片。</p>
            </div>
            <AppButton variant="primary" class="self-start" @click="openPetCreator">
              <template #icon><i class="fa-solid fa-plus"></i></template>
              添加宠物
            </AppButton>
          </div>

          <div class="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
            <article
              v-for="pet in pets"
              :key="pet.id"
              class="group flex h-full flex-col overflow-hidden rounded-[24px] bg-[#FFFDF9] shadow-[0_12px_28px_rgba(15,23,42,0.08)]"
            >
              <div class="relative aspect-square min-h-[220px] min-w-full overflow-hidden bg-[#FFE4CC]">
                <AppFallbackImage
                  :src="pet.photo"
                  :alt="pet.name"
                  img-class="h-full w-full object-cover transition duration-500 group-hover:scale-105"
                  fallback-class="flex h-full min-h-[220px] w-full min-w-full items-center justify-center bg-[#FFF1E2]"
                >
                  <i :class="getPetIcon(pet.species)" class="text-6xl text-[#FF9C84]"></i>
                </AppFallbackImage>

                <span
                  class="absolute right-3 top-3 flex h-8 w-8 items-center justify-center rounded-full text-sm font-black shadow-sm"
                  :class="getGenderBadgeClass(pet.gender)"
                >
                  {{ getGenderSymbol(pet.gender) }}
                </span>

                <div class="absolute left-3 top-3 flex gap-2">
                  <span
                    v-if="pet.isDefault"
                    class="rounded-full bg-black/55 px-3 py-1 text-[10px] font-black uppercase tracking-[0.25em] text-white backdrop-blur"
                  >
                    默认宠物
                  </span>
                </div>
              </div>

              <div class="flex flex-1 flex-col bg-white p-5">
                <div>
                  <h3 class="line-clamp-1 text-lg font-black text-gray-900">
                    {{ pet.name || pet.breed || '未命名宠物' }}
                  </h3>
                  <p class="mt-1 min-h-[2.75rem] text-sm leading-6 text-gray-500 line-clamp-2">
                    {{ getPetSubtitle(pet) }}
                  </p>
                </div>

                <div class="mt-auto pt-4">
                  <div class="mb-4 flex items-center justify-between text-xs font-bold text-gray-400">
                    <span class="truncate pr-3">
                      <i class="fa-regular fa-clock mr-1.5"></i>{{ formatCardDate(pet.createTime) }}
                    </span>
                    <span class="shrink-0">
                      <i class="fa-solid fa-paw mr-1.5"></i>{{ getSpeciesLabel(pet.species) }}
                    </span>
                  </div>

                  <div class="flex items-center gap-2">
                    <button
                      type="button"
                      class="flex flex-1 items-center justify-center gap-2 rounded-2xl bg-[#FFF4EF] px-3 py-2.5 text-sm font-bold text-gray-700 transition hover:bg-[#FFE6DC] hover:text-[#FF6926]"
                      @click="openPetEditor(pet)"
                    >
                      <i class="fa-solid fa-pen"></i>
                      编辑
                    </button>
                    <button
                      type="button"
                      class="flex flex-1 items-center justify-center gap-2 rounded-2xl bg-[#FFF4EF] px-3 py-2.5 text-sm font-bold text-gray-700 transition hover:bg-[#FFECEC] hover:text-red-500"
                      @click="handleDeletePet(pet)"
                    >
                      <i v-if="deletingPetId === pet.id" class="fa-solid fa-spinner fa-spin"></i>
                      <i v-else class="fa-solid fa-trash-can"></i>
                      删除
                    </button>
                  </div>
                </div>
              </div>
            </article>

            <button
              type="button"
              class="flex min-h-[320px] flex-col items-center justify-center rounded-[24px] border-2 border-dashed border-[#FFD3C5] bg-white text-center transition hover:border-[#FF8D73] hover:bg-[#FFF9F0]"
              @click="openPetCreator"
            >
              <div class="mb-5 flex h-16 w-16 items-center justify-center rounded-2xl bg-[#FFF0EB] text-2xl text-[#FF6926]">
                <i class="fa-solid fa-plus"></i>
              </div>
              <p class="text-lg font-black text-gray-900">添加宠物</p>
              <p class="mt-2 max-w-[12rem] text-sm leading-6 text-gray-500">
                上传照片，补充品种、年龄和基础信息，建立完整档案。
              </p>
            </button>
          </div>
        </div>

        <div class="rounded-[32px] border border-white bg-white/95 p-6 shadow-[0_18px_50px_rgba(15,23,42,0.06)]">
          <div class="mb-6">
            <h2 class="text-2xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">最近动态</h2>
            <p class="mt-1 text-sm font-medium text-gray-500">最近的问诊、发帖和宠物档案更新，会按时间顺序出现在这里。</p>
          </div>

          <div v-if="timelineItems.length === 0" class="rounded-[28px] bg-[#FFF9F0] px-6 py-10 text-center">
            <div class="mx-auto mb-4 flex h-14 w-14 items-center justify-center rounded-2xl bg-white text-[#FF6926] shadow-sm">
              <i class="fa-solid fa-sparkles text-xl"></i>
            </div>
            <p class="text-lg font-black text-gray-900">这里还没有动态</p>
            <p class="mt-2 text-sm leading-6 text-gray-500">去识别一张宠物照片、发起一次问诊，或者新增第一只宠物，时间线就会开始记录你的养宠轨迹。</p>
          </div>

          <div v-else class="relative pl-7">
            <div class="absolute left-[0.4rem] top-3 bottom-3 w-[2px] rounded-full bg-[#F4DDD4]"></div>

            <div
              v-for="item in timelineItems"
              :key="item.key"
              class="relative pb-7 last:pb-0"
            >
              <span class="absolute left-[-1.75rem] top-1 h-4 w-4 rounded-full border-[3px] border-white bg-[#FF6926] shadow-[0_0_0_2px_#FF6926]"></span>
              <div class="rounded-[24px] bg-white p-5">
                <div class="mb-3 flex items-start gap-3">
                  <div class="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#FFF5EB] text-[#FF6926]">
                    <i :class="item.icon"></i>
                  </div>
                  <div class="min-w-0">
                    <div class="mb-1 flex flex-wrap items-center gap-2">
                      <span class="rounded-full bg-white px-3 py-1 text-[10px] font-black uppercase tracking-[0.24em] text-gray-400">
                        {{ item.dayLabel }}
                      </span>
                      <span class="text-xs font-bold text-gray-400">{{ formatTimelineTime(item.time) }}</span>
                    </div>
                    <p class="text-base font-black text-gray-900">{{ item.title }}</p>
                    <p class="mt-1 text-sm leading-6 text-gray-500">{{ item.description }}</p>
                  </div>
                </div>
                <button
                  v-if="item.path"
                  type="button"
                  class="text-sm font-bold text-[#FF6926] transition hover:text-[#E6341C]"
                  @click="router.push(item.path)"
                >
                  查看详情
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>

    <AppModal :show="showProfileModal" title="编辑资料" @close="showProfileModal = false">
      <div class="space-y-6">
        <div class="rounded-[28px] bg-[#FFF9F0] p-6">
          <div class="flex flex-col items-center gap-4 sm:flex-row">
            <AppFallbackImage
              :src="avatarPreview || profileAvatar"
              alt="avatar-preview"
              img-class="h-20 w-20 min-h-[5rem] min-w-[5rem] rounded-full object-cover shadow-[0_12px_24px_rgba(255,58,31,0.16)]"
              fallback-class="flex h-20 w-20 min-h-[5rem] min-w-[5rem] items-center justify-center rounded-full bg-[#FFE7DE] text-[#FF7A59] shadow-[0_12px_24px_rgba(255,58,31,0.16)]"
              icon-class="fa-solid fa-user text-2xl"
            />
            <div class="text-center sm:text-left">
              <p class="text-lg font-black text-gray-900">更换头像</p>
              <p class="mt-1 text-sm text-gray-500">支持 JPG / PNG，建议上传清晰正方形头像。</p>
            </div>
            <AppButton variant="outline" class="sm:ml-auto" @click="triggerAvatarInput">
              <template #icon><i class="fa-solid fa-camera"></i></template>
              更换
            </AppButton>
            <input ref="avatarInputRef" type="file" class="hidden" accept="image/*" @change="handleAvatarFileChange" />
          </div>
        </div>

        <AppInput v-model="profileForm.nickname" label="昵称" placeholder="输入你的昵称" icon="fa-solid fa-user" />

        <div>
          <label class="mb-1.5 block text-sm font-medium text-gray-700">简介</label>
          <div class="rounded-2xl border-2 border-gray-200 bg-white px-4 py-3 transition focus-within:border-[#FF6926] focus-within:shadow-[0_0_0_4px_rgba(255,105,38,0.1)]">
            <textarea
              v-model="profileForm.bio"
              rows="4"
              maxlength="200"
              class="w-full resize-none border-none bg-transparent text-sm text-gray-800 outline-none"
              placeholder="介绍一下自己和宠物..."
            ></textarea>
            <div class="mt-2 text-right text-xs font-medium text-gray-400">{{ profileForm.bio.length }}/200</div>
          </div>
        </div>

        <AppInput v-model="profileForm.location" label="所在地" placeholder="例如：北京" icon="fa-solid fa-location-dot" />

        <div>
          <div class="mb-2 flex items-center justify-between">
            <label class="text-sm font-medium text-gray-700">养宠年限</label>
            <span class="text-sm font-black text-[#FF6926]">{{ profileForm.petYears }} 年</span>
          </div>
          <input
            v-model.number="profileForm.petYears"
            type="range"
            min="0"
            max="20"
            class="profile-range h-2 w-full cursor-pointer appearance-none rounded-full bg-[#FFE2D7]"
          />
        </div>

        <AppButton class="w-full" size="lg" :loading="savingProfile" @click="handleSaveProfile">
          保存修改
        </AppButton>
      </div>
    </AppModal>

    <AppModal :show="showPetModal" :title="petModalTitle" @close="showPetModal = false">
      <div class="space-y-6">
        <div class="rounded-[28px] bg-[#FFF9F0] p-5">
          <div class="flex flex-col gap-4 sm:flex-row sm:items-center">
            <div class="relative h-24 w-24 min-h-[6rem] min-w-[6rem] overflow-hidden rounded-[24px] bg-[#FFF1E2] shadow-sm">
              <AppFallbackImage
                :src="petPhotoPreview"
                alt="pet-preview"
                img-class="h-full w-full object-cover"
                fallback-class="flex h-full w-full items-center justify-center text-[#FF9C84]"
              >
                <i :class="getPetIcon(petForm.species)" class="text-4xl"></i>
              </AppFallbackImage>
            </div>

            <div>
              <p class="text-lg font-black text-gray-900">宠物照片</p>
              <p class="mt-1 text-sm text-gray-500">上传正面照片，档案页展示会更完整。</p>
            </div>

            <AppButton variant="outline" class="sm:ml-auto" @click="triggerPetPhotoInput">
              <template #icon><i class="fa-solid fa-camera"></i></template>
              上传照片
            </AppButton>
            <input ref="petPhotoInputRef" type="file" class="hidden" accept="image/*" @change="handlePetPhotoChange" />
          </div>
        </div>

        <div class="grid gap-4 sm:grid-cols-2">
          <AppInput v-model="petForm.name" label="宠物名字" placeholder="例如：咪咪" icon="fa-solid fa-signature" />
          <AppInput v-model="petForm.breed" label="品种" placeholder="例如：英短" icon="fa-solid fa-paw" />
        </div>

        <div class="grid gap-4 sm:grid-cols-2">
          <div>
            <label class="mb-1.5 block text-sm font-medium text-gray-700">宠物类型</label>
            <select
              v-model="petForm.species"
              class="w-full rounded-2xl border-2 border-gray-200 bg-white px-4 py-3 text-sm text-gray-800 outline-none transition focus:border-[#FF6926] focus:shadow-[0_0_0_4px_rgba(255,105,38,0.1)]"
            >
              <option value="cat">猫咪</option>
              <option value="dog">狗狗</option>
              <option value="other">其他</option>
            </select>
          </div>

          <AppInput
            v-model="petForm.ageMonths"
            type="number"
            min="0"
            label="年龄（月）"
            placeholder="例如：24"
            icon="fa-regular fa-calendar"
          />
        </div>

        <div>
          <label class="mb-2 block text-sm font-medium text-gray-700">性别</label>
          <div class="grid grid-cols-3 gap-3">
            <button
              v-for="option in genderOptions"
              :key="option.value"
              type="button"
              class="rounded-2xl border px-4 py-3 text-sm font-bold transition"
              :class="petForm.gender === option.value ? 'border-[#FF6926] bg-[#FFF5EB] text-[#FF6926]' : 'border-gray-200 bg-white text-gray-500 hover:border-[#FFB49E]'"
              @click="petForm.gender = option.value"
            >
              {{ option.label }}
            </button>
          </div>
        </div>

        <label class="flex items-center gap-3 rounded-2xl bg-[#FFF9F0] px-4 py-3 text-sm font-medium text-gray-700">
          <input v-model="petForm.isDefault" type="checkbox" class="h-4 w-4 rounded border-gray-300 text-[#FF6926] focus:ring-[#FF6926]" />
          设为默认宠物
        </label>

        <AppButton class="w-full" size="lg" :loading="savingPet" @click="handleSavePet">
          {{ petModalActionText }}
        </AppButton>
      </div>
    </AppModal>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import AppButton from '@/components/common/AppButton.vue'
import AppFallbackImage from '@/components/common/AppFallbackImage.vue'
import AppInput from '@/components/common/AppInput.vue'
import AppModal from '@/components/common/AppModal.vue'
import api from '@/api'
import { useUserStore } from '@/stores/modules/user'
import type { Pet } from '@/types/user'
import type { ChatMode, ChatSession } from '@/types/chat'

type DashboardPost = {
  id: string
  title: string
  tag: string
  viewCount: number
  createTime: string
}

type DashboardPet = Pet

type DashboardTimelineItem = {
  key: string
  type: 'pet' | 'post' | 'chat'
  title: string
  description: string
  time: string
  icon: string
  path?: string
  dayLabel: string
}

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const { pets } = storeToRefs(userStore)

const posts = ref<DashboardPost[]>([])
const sessions = ref<ChatSession[]>([])

const savingProfile = ref(false)
const savingPet = ref(false)
const deletingPetId = ref<string | null>(null)

const showProfileModal = ref(false)
const showPetModal = ref(false)
const petModalMode = ref<'create' | 'edit'>('create')
const editingPetId = ref<string | null>(null)

const avatarInputRef = ref<HTMLInputElement | null>(null)
const petPhotoInputRef = ref<HTMLInputElement | null>(null)
const selectedAvatarFile = ref<File | null>(null)
const selectedPetPhotoFile = ref<File | null>(null)
const avatarPreview = ref('')
const petPhotoPreview = ref('')

const profileForm = reactive({
  nickname: '',
  bio: '',
  location: '',
  petYears: 0,
})

const petForm = reactive({
  name: '',
  species: 'cat',
  breed: '',
  ageMonths: 0,
  gender: 'unknown',
  photo: '',
  isDefault: false,
})

const quickActions = [
  { title: '宠物识别', description: '拍照识别品种', icon: 'fa-solid fa-camera', path: '/recognition' },
  { title: 'AI 问诊', description: '发起新的健康咨询', icon: 'fa-solid fa-stethoscope', path: '/chat' },
  { title: '对话记录', description: '继续你的问诊对话', icon: 'fa-solid fa-comments', path: '/user/chat-history' },
  { title: '我的帖子', description: '管理已发布内容', icon: 'fa-solid fa-file-lines', path: '/user/my-posts' },
  { title: '我的宠物', description: '管理自己养的宠物', icon: 'fa-solid fa-cat', path: '/user/pets' },
  { title: '宠物档案', description: '查看收藏的识别结果', icon: 'fa-solid fa-folder-open', path: '/user/recognition-history' },
  { title: '账号设置', description: '退出登录与密码找回', icon: 'fa-solid fa-gear', path: '/user/settings' },
  { title: '社区广场', description: '浏览宠友新动态', icon: 'fa-solid fa-compass', path: '/community' },
]

const genderOptions = [
  { label: '未知', value: 'unknown' },
  { label: '女孩', value: 'female' },
  { label: '男孩', value: 'male' },
]

const displayName = computed(() => userStore.userInfo?.nickname || '宠心用户')
const profileAvatar = computed(() => userStore.userInfo?.avatarUrl || '/default-avatar.svg')
const totalChatMessages = computed(() => sessions.value.reduce((total, session) => total + (session.messageCount || 0), 0))
const totalViews = computed(() => posts.value.reduce((total, post) => total + (post.viewCount || 0), 0))
const joinMonthText = computed(() => {
  const createTime = userStore.userInfo?.createTime
  if (!createTime) return '刚刚加入'
  const date = dayjs(createTime)
  return date.isValid() ? date.format('YYYY.MM') : '刚刚加入'
})
const petYearsText = computed(() => `${userStore.userInfo?.petYears || 0} 年养宠经验`)
const maskedPhone = computed(() => {
  const phone = userStore.userInfo?.phone || ''
  return phone.length >= 11 ? `${phone.slice(0, 3)}****${phone.slice(-4)}` : phone
})
const profileSummary = computed(() => {
  const bio = userStore.userInfo?.bio?.trim()
  if (bio) {
    return bio
  }

  const parts = [
    userStore.userInfo?.location ? `${userStore.userInfo.location}养宠中` : '',
    userStore.userInfo?.petYears ? `养宠 ${userStore.userInfo.petYears} 年` : '',
    pets.value.length ? `已添加 ${pets.value.length} 只我的宠物` : '',
  ].filter(Boolean)

  return parts.length > 0 ? parts.join(' · ') : '欢迎来到你的宠心个人中心，集中管理资料、我的宠物和识别档案。'
})

const highlightStats = computed(() => [
  { label: '加入时间', value: joinMonthText.value },
  { label: '累计浏览', value: formatLargeNumber(totalViews.value) },
  { label: '发帖数', value: String(posts.value.length) },
])

const petModalTitle = computed(() => (petModalMode.value === 'create' ? '添加宠物' : '编辑宠物'))
const petModalActionText = computed(() => (petModalMode.value === 'create' ? '保存宠物' : '更新宠物'))

const timelineItems = computed<DashboardTimelineItem[]>(() => {
  const items: DashboardTimelineItem[] = []

  for (const pet of pets.value) {
    const time = pet.updateTime || pet.createTime
    if (!time) continue

    items.push({
      key: `pet-${pet.id}`,
      type: 'pet',
      title: `完善了 ${pet.name || pet.breed || '新宠物'} 的档案`,
      description: `${getSpeciesLabel(pet.species)} · ${pet.breed || '待补充品种'} · ${formatPetAge(pet.ageMonths)}`,
      time,
      icon: 'fa-solid fa-paw',
      path: '/user/pets',
      dayLabel: getRelativeDayLabel(time),
    })
  }

  for (const post of posts.value) {
    items.push({
      key: `post-${post.id}`,
      type: 'post',
      title: `发布了帖子《${post.title}》`,
      description: `${getPostTagName(post.tag)} · ${post.viewCount || 0} 次浏览`,
      time: post.createTime,
      icon: 'fa-solid fa-file-lines',
      path: `/community/post/${post.id}`,
      dayLabel: getRelativeDayLabel(post.createTime),
    })
  }

  for (const session of sessions.value) {
    if (!session.lastMessageAt) continue

    items.push({
      key: `chat-${session.id}`,
      type: 'chat',
      title: `${session.mode === 'medical' ? '咨询了' : '继续了'}「${session.title || '新会话'}」`,
      description: `${session.mode === 'medical' ? 'AI 问诊' : 'AI 闲聊'} · ${session.messageCount || 0} 条消息`,
      time: session.lastMessageAt,
      icon: 'fa-solid fa-comments',
      path: `/chat/${session.id}`,
      dayLabel: getRelativeDayLabel(session.lastMessageAt),
    })
  }

  return items
    .filter((item) => dayjs(item.time).isValid())
    .sort((a, b) => dayjs(b.time).valueOf() - dayjs(a.time).valueOf())
    .slice(0, 6)
})

const normalizePost = (post: any): DashboardPost => ({
  id: String(post?.id ?? ''),
  title: post?.title || '未命名帖子',
  tag: post?.tag || 'daily',
  viewCount: Number(post?.viewCount || 0),
  createTime: post?.createTime || post?.createdAt || new Date().toISOString(),
})

const normalizeSession = (session: any): ChatSession => ({
  id: String(session?.id ?? ''),
  title: session?.title || '新会话',
  mode: (session?.mode || 'medical') as ChatMode,
  messageCount: Number(session?.messageCount || 0),
  lastMessageAt: session?.lastMessageAt || session?.updateTime || session?.createTime || new Date().toISOString(),
})

const uploadFile = async (file: File, folder: string) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('folder', folder)

  const res: any = await api.post('/files/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data',
    },
  })

  if (res.code !== 200) {
    throw new Error(res.message || '上传失败')
  }

  return res.data as string
}

const loadPosts = async () => {
  try {
    const res: any = await api.get('/posts/mine')
    posts.value = res.code === 200 ? (res.data || []).map(normalizePost) : []
  } catch (error) {
    console.error('加载我的帖子失败:', error)
    posts.value = []
  }
}

const loadSessions = async () => {
  try {
    const res: any = await api.get('/chat/sessions')
    sessions.value = res.code === 200 ? (res.data || []).map(normalizeSession) : []
  } catch (error) {
    console.error('加载对话记录失败:', error)
    sessions.value = []
  }
}

const loadPets = async () => {
  try {
    await userStore.fetchPets()
  } catch (error) {
    console.error('加载我的宠物失败:', error)
    userStore.setPets([])
  }
}

const loadProfile = async () => {
  if (!userStore.userInfo) {
    try {
      await userStore.fetchProfile()
    } catch (error) {
      console.error('加载用户资料失败:', error)
    }
  }
}

const populateProfileForm = () => {
  profileForm.nickname = userStore.userInfo?.nickname || ''
  profileForm.bio = userStore.userInfo?.bio || ''
  profileForm.location = userStore.userInfo?.location || ''
  profileForm.petYears = userStore.userInfo?.petYears || 0
  avatarPreview.value = userStore.userInfo?.avatarUrl || ''
  selectedAvatarFile.value = null
}

const resetPetForm = () => {
  petForm.name = ''
  petForm.species = 'cat'
  petForm.breed = ''
  petForm.ageMonths = 0
  petForm.gender = 'unknown'
  petForm.photo = ''
  petForm.isDefault = pets.value.length === 0
  petPhotoPreview.value = ''
  selectedPetPhotoFile.value = null
  editingPetId.value = null
}

const openProfileEditor = () => {
  populateProfileForm()
  showProfileModal.value = true
}

const openPetCreator = () => {
  petModalMode.value = 'create'
  resetPetForm()
  showPetModal.value = true
}

const openPetEditor = (pet: DashboardPet) => {
  petModalMode.value = 'edit'
  editingPetId.value = pet.id
  petForm.name = pet.name || ''
  petForm.species = pet.species || 'cat'
  petForm.breed = pet.breed || ''
  petForm.ageMonths = Number(pet.ageMonths || 0)
  petForm.gender = pet.gender || 'unknown'
  petForm.photo = pet.photo || ''
  petForm.isDefault = Boolean(pet.isDefault)
  petPhotoPreview.value = pet.photo || ''
  selectedPetPhotoFile.value = null
  showPetModal.value = true
}

const handlePetPanelIntent = async () => {
  const action = typeof route.query.petAction === 'string' ? route.query.petAction : ''
  if (!action) return

  if (action === 'create') {
    openPetCreator()
  } else if (action === 'edit') {
    const petId = typeof route.query.petId === 'string' ? route.query.petId : ''
    const targetPet = pets.value.find((pet) => pet.id === petId)
    if (targetPet) {
      openPetEditor(targetPet)
    }
  }

  await router.replace({ path: '/user' })
}

const triggerAvatarInput = () => {
  avatarInputRef.value?.click()
}

const triggerPetPhotoInput = () => {
  petPhotoInputRef.value?.click()
}

const handleAvatarFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  selectedAvatarFile.value = file
  avatarPreview.value = URL.createObjectURL(file)
}

const handlePetPhotoChange = (event: Event) => {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  selectedPetPhotoFile.value = file
  petPhotoPreview.value = URL.createObjectURL(file)
}

const handleSaveProfile = async () => {
  if (!profileForm.nickname.trim()) {
    alert('昵称不能为空')
    return
  }

  savingProfile.value = true
  try {
    let avatarUrl = userStore.userInfo?.avatarUrl || ''
    if (selectedAvatarFile.value) {
      avatarUrl = await uploadFile(selectedAvatarFile.value, 'avatars/')
    }

    const res: any = await api.put('/auth/profile', {
      nickname: profileForm.nickname.trim(),
      avatarUrl,
      bio: profileForm.bio.trim(),
      location: profileForm.location.trim(),
      petYears: Number(profileForm.petYears || 0),
    })

    if (res.code !== 200) {
      throw new Error(res.message || '保存失败')
    }

    userStore.setUserInfo(res.data)
    showProfileModal.value = false
  } catch (error: any) {
    alert(error.message || error.response?.data?.message || '保存资料失败')
  } finally {
    savingProfile.value = false
  }
}

const handleSavePet = async () => {
  const petName = petForm.name.trim()
  const petBreed = petForm.breed.trim()
  if (!petName && !petBreed) {
    alert('请至少填写宠物名字或品种')
    return
  }

  savingPet.value = true
  try {
    let photo = petForm.photo
    if (selectedPetPhotoFile.value) {
      photo = await uploadFile(selectedPetPhotoFile.value, 'pets/')
    }

    const payload = {
      name: petName,
      species: petForm.species,
      breed: petBreed,
      ageMonths: Number(petForm.ageMonths || 0),
      gender: petForm.gender,
      photo,
      isDefault: petForm.isDefault,
    }

    const res: any = petModalMode.value === 'create'
      ? await api.post('/pets', payload)
      : await api.put(`/pets/${editingPetId.value}`, payload)

    if (res.code !== 200) {
      throw new Error(res.message || '保存宠物失败')
    }

    showPetModal.value = false
    resetPetForm()
    await loadPets()
  } catch (error: any) {
    alert(error.message || error.response?.data?.message || '保存宠物失败')
  } finally {
    savingPet.value = false
  }
}

const handleDeletePet = async (pet: DashboardPet) => {
  if (deletingPetId.value) return
  if (!confirm(`确定删除“${pet.name || pet.breed || '这只宠物'}”吗？`)) return

  deletingPetId.value = pet.id
  try {
    const res: any = await api.delete(`/pets/${pet.id}`)
    if (res.code !== 200) {
      throw new Error(res.message || '删除失败')
    }

    await loadPets()
  } catch (error: any) {
    alert(error.message || error.response?.data?.message || '删除宠物失败')
  } finally {
    deletingPetId.value = null
  }
}

const getSpeciesLabel = (species: string) => {
  if (species === 'dog') return '狗狗'
  if (species === 'cat') return '猫咪'
  return '其他宠物'
}

const getPetIcon = (species: string) => {
  if (species === 'dog') return 'fa-solid fa-dog'
  if (species === 'cat') return 'fa-solid fa-cat'
  return 'fa-solid fa-paw'
}

const getGenderSymbol = (gender?: string) => {
  if (gender === 'female') return '♀'
  if (gender === 'male') return '♂'
  return '·'
}

const getGenderBadgeClass = (gender?: string) => {
  if (gender === 'female') return 'bg-white/90 text-[#FF6926]'
  if (gender === 'male') return 'bg-white/90 text-[#3B82F6]'
  return 'bg-white/90 text-gray-400'
}

const getPetSubtitle = (pet: DashboardPet) => {
  return [pet.breed || getSpeciesLabel(pet.species), formatPetAge(pet.ageMonths)].filter(Boolean).join(' · ')
}

const formatPetAge = (ageMonths: number) => {
  const months = Number(ageMonths || 0)
  if (months <= 0) return '年龄待完善'
  if (months < 12) return `${months} 个月`

  const years = Math.floor(months / 12)
  const restMonths = months % 12
  return restMonths > 0 ? `${years} 岁 ${restMonths} 个月` : `${years} 岁`
}

const formatLargeNumber = (value: number) => {
  if (value >= 10000) return `${(value / 10000).toFixed(1)}w`
  if (value >= 1000) return `${(value / 1000).toFixed(1)}k`
  return String(value)
}

const formatCardDate = (value?: string) => {
  if (!value) return '刚刚更新'
  const date = dayjs(value)
  return date.isValid() ? date.format('YYYY.MM.DD') : '刚刚更新'
}

const formatTimelineTime = (value: string) => {
  const date = dayjs(value)
  return date.isValid() ? date.format('HH:mm') : ''
}

const getRelativeDayLabel = (value: string) => {
  const date = dayjs(value)
  if (!date.isValid()) return ''

  const diff = dayjs().startOf('day').diff(date.startOf('day'), 'day')
  if (diff === 0) return '今天'
  if (diff === 1) return '昨天'
  if (diff <= 7) return `${diff} 天前`
  return date.format('MM月DD日')
}

const getPostTagName = (tag: string) => {
  const tagMap: Record<string, string> = {
    daily: '日常分享',
    medical: '健康咨询',
    experience: '养宠经验',
    lost: '寻宠启示',
    help: '求助咨询',
    cat: '猫咪话题',
    dog: '狗狗话题',
  }

  return tagMap[tag] || '宠物动态'
}

onMounted(async () => {
  await loadProfile()
  populateProfileForm()
  await Promise.all([loadPosts(), loadSessions(), loadPets()])
  await handlePetPanelIntent()
})
</script>

<style scoped>
.profile-edit-btn {
  background: rgba(255, 255, 255, 0.18);
  backdrop-filter: blur(12px);
}

.profile-edit-btn:hover {
  background: rgba(255, 255, 255, 0.26);
}

.profile-range::-webkit-slider-thumb {
  appearance: none;
  width: 20px;
  height: 20px;
  border-radius: 9999px;
  background: #ff3a1f;
  box-shadow: 0 4px 10px rgba(255, 58, 31, 0.24);
}

.profile-range::-moz-range-thumb {
  width: 20px;
  height: 20px;
  border: none;
  border-radius: 9999px;
  background: #ff3a1f;
  box-shadow: 0 4px 10px rgba(255, 58, 31, 0.24);
}
</style>
