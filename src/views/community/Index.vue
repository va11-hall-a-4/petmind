<template>
  <div class="min-h-screen bg-[#FFF9F0] pb-20">
    <div class="sticky top-16 z-30 border-b border-gray-100 bg-white">
      <div class="mx-auto max-w-7xl px-4 py-8">
        <div class="flex flex-col justify-between gap-6 md:flex-row md:items-end">
          <div>
            <h1 class="mb-2 text-4xl font-black text-gray-900" style="font-family: 'ZCOOL XiaoWei', sans-serif;">宠友社区</h1>
            <p class="font-medium text-gray-500">分享养宠趣事，交流健康心得，遇到复杂情况也能快速发帖求助。</p>
          </div>
          <div class="flex flex-col gap-3 sm:flex-row">
            <router-link to="/user/my-posts">
              <AppButton variant="primary" size="lg" class="shadow-xl shadow-primary/20">
                <template #icon><i class="fa-solid fa-note-sticky"></i></template>
                我的帖子
              </AppButton>
            </router-link>
            <router-link to="/community/create">
              <AppButton variant="primary" size="lg" class="shadow-xl shadow-primary/20">
                <template #icon><i class="fa-solid fa-plus"></i></template>
                发布动态
              </AppButton>
            </router-link>
          </div>
        </div>

        <div class="mt-8 rounded-[28px] border border-[#FF6926]/10 bg-[#FFF5EB] p-4">
          <div class="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
            <div class="w-full lg:max-w-md">
              <AppInput
                v-model="searchKeyword"
                placeholder="搜索标题、正文或求助内容"
                icon="fa-solid fa-magnifying-glass"
                class="!h-12 !rounded-full !border-[#FF6926]/12 !bg-white"
              />
            </div>
            <div class="flex flex-wrap gap-3">
              <button
                v-for="filter in quickFilters"
                :key="filter.id"
                class="rounded-full px-5 py-2.5 text-sm font-black transition-all"
                :class="activeFilter === filter.id ? 'bg-[#FF6926] text-white shadow-lg shadow-primary/20' : 'bg-white text-gray-500 hover:bg-gray-100'"
                @click="changeFilter(filter.id)"
              >
                {{ filter.name }}
              </button>
            </div>
          </div>

          <div class="mt-4 flex gap-3 overflow-x-auto pb-2 no-scrollbar">
            <button
              v-for="tag in tags"
              :key="tag.id"
              class="whitespace-nowrap rounded-full px-6 py-2.5 text-sm font-black transition-all"
              :class="activeTag === tag.id ? 'bg-primary text-white shadow-lg shadow-primary/20' : 'bg-white text-gray-500 hover:bg-gray-100'"
              @click="activeTag = tag.id"
            >
              {{ tag.name }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <div class="mx-auto max-w-7xl px-4 py-10">
      <div v-if="loading" class="grid grid-cols-1 gap-8 md:grid-cols-2 lg:grid-cols-3">
        <div v-for="i in 6" :key="i" class="h-[480px] animate-pulse rounded-[32px] bg-white">
          <div class="h-56 rounded-t-[32px] bg-gray-100"></div>
          <div class="space-y-4 p-6">
            <div class="h-6 w-3/4 rounded bg-gray-100"></div>
            <div class="h-4 w-full rounded bg-gray-100"></div>
            <div class="h-4 w-1/2 rounded bg-gray-100"></div>
          </div>
        </div>
      </div>

      <div v-else-if="posts.length === 0" class="py-20">
        <AppEmpty title="暂无相关帖子" description="换个关键词试试，或者发布第一条动态。" />
      </div>

      <div v-else class="grid grid-cols-1 gap-8 md:grid-cols-2 lg:grid-cols-3">
        <article
          v-for="post in posts"
          :key="post.id"
          class="group overflow-hidden rounded-[32px] border border-gray-50 bg-white shadow-xl transition-all duration-500 hover:-translate-y-2 hover:shadow-2xl"
        >
          <div class="cursor-pointer" @click="router.push(`/community/post/${post.id}`)">
            <div class="relative h-64 overflow-hidden bg-gray-100">
              <img
                v-if="post.images && post.images.length > 0"
                :src="post.images[0]"
                class="h-full w-full object-cover transition-transform duration-700 group-hover:scale-110"
                alt="post-image"
              />
              <div v-else class="flex h-full w-full items-center justify-center">
                <i class="fa-solid fa-paw text-6xl text-gray-200"></i>
              </div>
              <div class="absolute left-4 top-4">
                <span class="rounded-full border border-white/20 bg-black/30 px-4 py-1.5 text-xs font-black text-white backdrop-blur-md">
                  # {{ getTagName(post.tag) }}
                </span>
              </div>
              <div v-if="post.isFromChat" class="absolute right-4 top-4">
                <span class="flex h-10 w-10 items-center justify-center rounded-full bg-primary/90 text-white shadow-lg">
                  <i class="fa-solid fa-user-doctor"></i>
                </span>
              </div>
            </div>

            <div class="p-8">
              <h3 class="mb-4 line-clamp-1 text-xl font-black text-gray-900 transition-colors group-hover:text-primary">
                {{ post.title }}
              </h3>
              <p class="mb-6 line-clamp-2 text-sm font-medium leading-relaxed text-gray-500">
                {{ post.content }}
              </p>
            </div>
          </div>

          <div class="px-8 pb-8">
            <div class="mb-6 flex items-center justify-between border-t border-gray-50 pt-6">
              <div class="flex items-center gap-3">
                <img
                  :src="post.user?.avatarUrl || '/default-avatar.svg'"
                  class="h-10 w-10 rounded-full border-2 border-white shadow-sm"
                  alt="avatar"
                />
                <div class="flex flex-col">
                  <span class="text-sm font-black text-gray-800">{{ post.user?.nickname }}</span>
                  <span class="text-[10px] font-bold uppercase tracking-widest text-gray-400">{{ formatDate(post.createTime) }}</span>
                </div>
              </div>
              <div class="flex items-center gap-4 text-gray-400">
                <div class="flex items-center gap-1.5">
                  <i class="fa-regular fa-eye"></i>
                  <span class="text-xs font-bold">{{ post.viewCount }}</span>
                </div>
                <div class="flex items-center gap-1.5">
                  <i class="fa-regular fa-comment"></i>
                  <span class="text-xs font-bold">{{ post.commentCount }}</span>
                </div>
              </div>
            </div>

            <div class="grid grid-cols-3 gap-3">
              <button
                type="button"
                class="flex items-center justify-center gap-2 rounded-full bg-[#FFF5EB] px-3 py-3 text-sm font-bold transition"
                :class="post.likedByCurrentUser ? 'text-[#FF6926]' : 'text-gray-500 hover:text-[#FF6926]'"
                @click.stop="toggleLike(post)"
              >
                <i :class="post.likedByCurrentUser ? 'fa-solid fa-heart' : 'fa-regular fa-heart'"></i>
                {{ post.likeCount }}
              </button>
              <button
                type="button"
                class="flex items-center justify-center gap-2 rounded-full bg-[#FFF5EB] px-3 py-3 text-sm font-bold text-gray-500 transition hover:text-[#FF6926]"
                @click.stop="router.push(`/community/post/${post.id}#comments`)"
              >
                <i class="fa-regular fa-comment"></i>
                {{ post.commentCount }}
              </button>
              <button
                type="button"
                class="flex items-center justify-center gap-2 rounded-full bg-[#FFF5EB] px-3 py-3 text-sm font-bold text-gray-500 transition hover:text-[#FF6926]"
                @click.stop="sharePost(post)"
              >
                <i class="fa-solid fa-share-nodes"></i>
                {{ post.shareCount }}
              </button>
            </div>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import AppButton from '@/components/common/AppButton.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import AppInput from '@/components/common/AppInput.vue'
import api from '@/api'
import { useUserStore } from '@/stores/modules/user'
import type { CommunityPost } from '@/types/community'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(true)
const posts = ref<CommunityPost[]>([])
const activeTag = ref('all')
const activeFilter = ref('all')
const searchKeyword = ref('')

const tags = [
  { id: 'all', name: '全部' },
  { id: 'daily', name: '日常分享' },
  { id: 'help', name: '健康求助' },
  { id: 'experience', name: '养宠经验' },
  { id: 'cat', name: '猫咪' },
  { id: 'dog', name: '狗狗' },
]

const quickFilters = [
  { id: 'all', name: '全部帖子' },
  { id: 'liked', name: '我点赞过' },
  { id: 'commented', name: '我评论过' },
]

const getTagName = (tagId: string) => tags.find(t => t.id === tagId)?.name || tagId || '未分类'

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const normalizePost = (post: any): CommunityPost => ({
  id: String(post?.id ?? ''),
  title: post?.title || '未命名帖子',
  content: post?.content || '',
  images: Array.isArray(post?.images) ? post.images : [],
  tag: post?.tag || 'daily',
  viewCount: Number(post?.viewCount || 0),
  commentCount: Number(post?.commentCount || 0),
  likeCount: Number(post?.likeCount || 0),
  shareCount: Number(post?.shareCount || 0),
  likedByCurrentUser: Boolean(post?.likedByCurrentUser),
  isFromChat: Boolean(post?.isFromChat),
  createTime: post?.createTime || new Date().toISOString(),
  user: post?.user
    ? {
        id: String(post.user.id ?? ''),
        nickname: post.user.nickname || '宠心用户',
        avatarUrl: post.user.avatarUrl || ''
      }
    : undefined,
})

let loadingTimeout: ReturnType<typeof setTimeout> | null = null
let searchTimeout: ReturnType<typeof setTimeout> | null = null

const fetchPosts = async () => {
  if (loadingTimeout) clearTimeout(loadingTimeout)
  if (posts.value.length === 0) {
    loadingTimeout = setTimeout(() => {
      loading.value = true
    }, 150)
  }

  try {
    const res: any = await api.get('/posts', {
      params: {
        tag: activeTag.value,
        q: searchKeyword.value.trim(),
        filter: activeFilter.value,
      }
    })
    if (res.code === 200) {
      posts.value = (res.data || []).map(normalizePost)
    } else {
      posts.value = []
    }
  } catch (error: any) {
    console.error('Fetch posts error:', error)
    posts.value = []
    if (activeFilter.value !== 'all') {
      alert(error?.response?.data?.message || '请先登录后使用互动筛选')
      activeFilter.value = 'all'
    }
  } finally {
    if (loadingTimeout) clearTimeout(loadingTimeout)
    loading.value = false
  }
}

const changeFilter = async (filterId: string) => {
  if (filterId !== 'all') {
    await userStore.initializeSession()
    if (!userStore.isLoggedIn) {
      alert('请先登录后使用互动筛选')
      router.push('/login?redirect=/community')
      return
    }
  }
  activeFilter.value = filterId
}

const toggleLike = async (post: CommunityPost) => {
  try {
    const res: any = await api.post(`/posts/${post.id}/like`)
    if (res.code === 200) {
      const updated = normalizePost(res.data)
      posts.value = posts.value.map(item => (item.id === post.id ? { ...item, ...updated } : item))
    }
  } catch (error) {
    alert('请先登录后再点赞')
  }
}

const sharePost = async (post: CommunityPost) => {
  try {
    const res: any = await api.post(`/posts/${post.id}/share`)
    if (res.code === 200) {
      const updated = normalizePost(res.data)
      posts.value = posts.value.map(item => (item.id === post.id ? { ...item, ...updated } : item))
    }
  } catch (error) {
    console.error('Share post error:', error)
  }

  const shareUrl = `${window.location.origin}/community/post/${post.id}`
  try {
    await navigator.clipboard.writeText(shareUrl)
    alert('帖子链接已复制')
  } catch {
    window.prompt('复制下面的链接进行分享', shareUrl)
  }
}

watch(activeTag, fetchPosts)
watch(activeFilter, fetchPosts)
watch(searchKeyword, () => {
  if (searchTimeout) clearTimeout(searchTimeout)
  searchTimeout = setTimeout(fetchPosts, 300)
})

onMounted(fetchPosts)
</script>

<style scoped>
.no-scrollbar::-webkit-scrollbar {
  display: none;
}
.no-scrollbar {
  -ms-overflow-style: none;
  scrollbar-width: none;
}
</style>
