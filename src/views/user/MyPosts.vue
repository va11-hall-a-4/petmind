<template>
  <div class="min-h-screen bg-[#FFF9F0]">
    <div class="max-w-5xl mx-auto px-4 py-10">
      <div class="flex items-center justify-between gap-4 mb-8">
        <div>
          <h1 class="text-3xl font-black text-gray-900 mb-2" style="font-family: 'ZCOOL XiaoWei', sans-serif;">我的帖子</h1>
          <p class="text-gray-500 font-medium">管理你发布过的社区动态，支持查看和删帖。</p>
        </div>
        <router-link to="/community/create">
          <AppButton variant="primary">
            <template #icon><i class="fa-solid fa-plus"></i></template>
            发布动态
          </AppButton>
        </router-link>
      </div>

      <div v-if="loading" class="py-20 text-center text-gray-400 font-medium">
        正在加载我的帖子...
      </div>

      <AppEmpty
        v-else-if="posts.length === 0"
        icon="fa-solid fa-note-sticky"
        title="你还没有发布过帖子"
        description="去社区发布第一条动态，分享你的养宠日常吧。"
      >
        <router-link to="/community/create">
          <AppButton variant="primary">去发布动态</AppButton>
        </router-link>
      </AppEmpty>

      <div v-else class="space-y-4">
        <div
          v-for="post in posts"
          :key="post.id"
          class="bg-white rounded-[28px] border border-gray-100 shadow-sm overflow-hidden"
        >
          <div class="flex flex-col md:flex-row">
            <button
              type="button"
              class="h-52 min-h-[13rem] min-w-full bg-gray-100 shrink-0 md:h-auto md:w-56 md:min-w-[14rem]"
              @click="goToPost(post.id)"
            >
              <AppFallbackImage
                :src="post.images?.[0]"
                alt="post-image"
                img-class="h-full w-full object-cover"
                fallback-class="flex h-full min-h-[13rem] w-full min-w-full items-center justify-center"
                icon-class="fa-solid fa-paw text-5xl text-gray-200"
              />
            </button>

            <div class="flex-1 p-6">
              <div class="flex items-start justify-between gap-4 mb-4">
                <div class="min-w-0">
                  <div class="flex items-center gap-3 mb-3">
                    <span class="px-3 py-1 bg-primary/10 text-primary text-xs font-black rounded-full">
                      # {{ getTagName(post.tag) }}
                    </span>
                    <span class="text-xs text-gray-400 font-bold uppercase tracking-widest">
                      {{ formatDate(post.createTime) }}
                    </span>
                  </div>
                  <h2 class="text-xl font-black text-gray-900 truncate mb-2">{{ post.title }}</h2>
                  <p class="text-sm text-gray-500 line-clamp-2 leading-relaxed">{{ post.content }}</p>
                </div>

                <div class="flex items-center gap-2 shrink-0">
                  <AppButton variant="ghost" size="sm" @click="goToPost(post.id)">
                    <template #icon><i class="fa-solid fa-arrow-up-right-from-square"></i></template>
                    查看
                  </AppButton>
                  <AppButton
                    variant="danger"
                    size="sm"
                    :loading="deletingPostId === String(post.id)"
                    @click="deletePost(post)"
                  >
                    <template #icon><i class="fa-solid fa-trash-can"></i></template>
                    删除
                  </AppButton>
                </div>
              </div>

              <div class="flex items-center gap-4 text-sm text-gray-400">
                <span class="flex items-center gap-1.5">
                  <i class="fa-regular fa-image"></i>
                  {{ post.images?.length || 0 }} 张图片
                </span>
                <span class="flex items-center gap-1.5">
                  <i class="fa-regular fa-eye"></i>
                  {{ post.viewCount || 0 }} 浏览
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'
import AppButton from '@/components/common/AppButton.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import AppFallbackImage from '@/components/common/AppFallbackImage.vue'
import api from '@/api'

type CommunityPost = {
  id: number
  title: string
  content: string
  images: string[]
  tag: string
  viewCount: number
  createTime: string
}

const router = useRouter()
const loading = ref(true)
const deletingPostId = ref<string | null>(null)
const posts = ref<CommunityPost[]>([])

const tags = [
  { id: 'daily', name: '日常分享' },
  { id: 'medical', name: '健康咨询' },
  { id: 'experience', name: '养宠经验' },
  { id: 'lost', name: '寻宠启示' },
]

const getTagName = (tagId: string) => {
  return tags.find((tag) => tag.id === tagId)?.name || '未分类'
}

const formatDate = (dateStr: string) => {
  const date = dayjs(dateStr)
  if (!date.isValid()) {
    return ''
  }
  return date.format('YYYY-MM-DD HH:mm')
}

const loadPosts = async () => {
  loading.value = true
  try {
    const res: any = await api.get('/posts/mine')
    if (res.code === 200) {
      posts.value = res.data || []
    } else {
      alert(res.message || '加载我的帖子失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '加载我的帖子失败')
  } finally {
    loading.value = false
  }
}

const goToPost = (postId: number) => {
  router.push(`/community/post/${postId}`)
}

const deletePost = async (post: CommunityPost) => {
  if (deletingPostId.value) return
  if (!confirm(`确定删除“${post.title}”吗？`)) return

  deletingPostId.value = String(post.id)
  try {
    const res: any = await api.delete(`/posts/${post.id}`)
    if (res.code === 200) {
      posts.value = posts.value.filter((item) => item.id !== post.id)
      return
    }

    alert(res.message || '删帖失败')
  } catch (error: any) {
    alert(error.response?.data?.message || '删帖失败')
  } finally {
    deletingPostId.value = null
  }
}

onMounted(() => {
  loadPosts()
})
</script>
