<template>
  <div class="min-h-screen bg-[#FFF9F0] pb-20">
    <div class="sticky top-16 z-40 border-b border-gray-100 bg-white/80 backdrop-blur-md">
      <div class="mx-auto flex h-16 max-w-4xl items-center justify-between px-4">
        <button @click="router.back()" class="flex h-10 w-10 items-center justify-center rounded-full transition-colors hover:bg-gray-100">
          <i class="fa-solid fa-arrow-left text-gray-600"></i>
        </button>
        <div class="flex items-center gap-4">
          <button class="flex h-10 w-10 items-center justify-center rounded-full transition-colors hover:bg-gray-100" @click="sharePost">
            <i class="fa-solid fa-share-nodes text-gray-600"></i>
          </button>
          <button class="flex h-10 w-10 items-center justify-center rounded-full transition-colors hover:bg-gray-100" @click="toggleLike">
            <i :class="post?.likedByCurrentUser ? 'fa-solid fa-heart text-[#FF6926]' : 'fa-regular fa-heart text-gray-600'"></i>
          </button>
        </div>
      </div>
    </div>

    <div class="mx-auto max-w-4xl px-4 pt-10">
      <div v-if="loading" class="animate-pulse space-y-8">
        <div class="h-10 w-3/4 rounded bg-gray-200"></div>
        <div class="h-64 rounded-3xl bg-gray-200"></div>
        <div class="space-y-4">
          <div class="h-4 w-full rounded bg-gray-200"></div>
          <div class="h-4 w-full rounded bg-gray-200"></div>
          <div class="h-4 w-2/3 rounded bg-gray-200"></div>
        </div>
      </div>

      <template v-else-if="post">
        <div class="mb-10">
          <div class="mb-6 flex items-center gap-3">
            <span class="rounded-full bg-primary/10 px-4 py-1.5 text-xs font-black text-primary">
              # {{ getTagName(post.tag) }}
            </span>
            <span v-if="post.isFromChat" class="flex items-center gap-1 rounded-full bg-blue-50 px-4 py-1.5 text-xs font-black text-blue-500">
              <i class="fa-solid fa-user-doctor"></i> AI 问诊记录
            </span>
            <span class="text-xs font-bold uppercase tracking-widest text-gray-400">{{ formatDate(post.createTime) }}</span>
          </div>
          <h1 class="mb-8 text-3xl font-black leading-tight text-gray-900 md:text-4xl">
            {{ post.title }}
          </h1>
          <div class="flex items-center justify-between border-y border-gray-100 py-6">
            <div class="flex items-center gap-4">
              <img
                :src="post.user?.avatarUrl || '/default-avatar.svg'"
                class="h-12 w-12 rounded-full border-2 border-white shadow-md"
                alt="avatar"
              />
              <div class="flex flex-col">
                <span class="text-base font-black text-gray-900">{{ post.user?.nickname }}</span>
                <span class="text-xs font-medium text-gray-500">社区宠友</span>
              </div>
            </div>
            <div class="flex items-center gap-3 text-sm font-bold text-gray-500">
              <span>{{ post.viewCount }} 浏览</span>
              <span>{{ post.likeCount }} 点赞</span>
              <span>{{ post.commentCount }} 评论</span>
            </div>
          </div>
        </div>

        <div class="mb-10 rounded-[32px] border border-gray-100 bg-white p-8 shadow-sm md:p-12">
          <div class="prose prose-lg mb-10 max-w-none font-medium leading-loose text-gray-700">
            {{ post.content }}
          </div>

          <div v-if="post.images && post.images.length > 0" class="space-y-6">
            <div v-for="(img, index) in post.images" :key="index" class="overflow-hidden rounded-3xl shadow-lg">
              <img :src="img" class="w-full object-cover" alt="post-image" />
            </div>
          </div>
        </div>

        <div class="mb-10 grid grid-cols-3 gap-4 rounded-[32px] border border-[#FF6926]/10 bg-[#FFF5EB] p-4">
          <button type="button" class="flex flex-col items-center gap-2 rounded-[24px] bg-white py-5 transition hover:-translate-y-1" @click="toggleLike">
            <div class="flex h-14 w-14 items-center justify-center rounded-full" :class="post.likedByCurrentUser ? 'bg-[#FFF1E8] text-[#FF6926]' : 'bg-[#FFF5EB] text-gray-500'">
              <i :class="post.likedByCurrentUser ? 'fa-solid fa-heart' : 'fa-regular fa-heart'" class="text-2xl"></i>
            </div>
            <span class="text-xs font-black text-gray-500">点赞 {{ post.likeCount }}</span>
          </button>
          <button type="button" class="flex flex-col items-center gap-2 rounded-[24px] bg-white py-5 transition hover:-translate-y-1" @click="scrollToComments">
            <div class="flex h-14 w-14 items-center justify-center rounded-full bg-[#FFF5EB] text-gray-500">
              <i class="fa-regular fa-comment text-2xl"></i>
            </div>
            <span class="text-xs font-black text-gray-500">评论 {{ post.commentCount }}</span>
          </button>
          <button type="button" class="flex flex-col items-center gap-2 rounded-[24px] bg-white py-5 transition hover:-translate-y-1" @click="sharePost">
            <div class="flex h-14 w-14 items-center justify-center rounded-full bg-[#FFF5EB] text-gray-500">
              <i class="fa-solid fa-share-nodes text-2xl"></i>
            </div>
            <span class="text-xs font-black text-gray-500">分享 {{ post.shareCount }}</span>
          </button>
        </div>

        <section id="comments" class="rounded-[32px] border border-gray-100 bg-white p-6 shadow-sm md:p-8">
          <div class="mb-6 flex items-end justify-between gap-4">
            <div>
              <h2 class="text-2xl font-black text-gray-900">评论区</h2>
              <p class="mt-1 text-sm font-medium text-gray-500">留下你的经验、补充观察或者护理建议。</p>
            </div>
            <span class="rounded-full bg-[#FFF5EB] px-4 py-2 text-sm font-black text-[#FF6926]">{{ comments.length }} 条主评论</span>
          </div>

          <div class="mb-8 rounded-[28px] bg-[#FFF9F0] p-4">
            <textarea
              v-model="commentContent"
              rows="4"
              class="w-full resize-none rounded-[24px] border border-[#FF6926]/12 bg-white px-4 py-3 text-sm text-gray-800 outline-none transition focus:border-[#FF6926] focus:shadow-[0_0_0_4px_rgba(255,105,38,0.1)]"
              placeholder="写下你的评论或建议..."
            ></textarea>
            <div class="mt-4 flex justify-end">
              <AppButton :loading="submittingComment" @click="submitComment">发表评论</AppButton>
            </div>
          </div>

          <div v-if="comments.length === 0" class="rounded-[24px] bg-[#FFF9F0] px-6 py-10 text-center text-sm font-medium text-gray-500">
            还没有评论，来留下第一条建议吧。
          </div>

          <div v-else class="space-y-5">
            <article v-for="comment in comments" :key="comment.id" class="rounded-[28px] bg-[#FFF9F0] p-5">
              <div class="flex items-start gap-4">
                <img
                  :src="comment.user?.avatarUrl || '/default-avatar.svg'"
                  class="h-11 w-11 rounded-full border border-white object-cover shadow-sm"
                  alt="avatar"
                />
                <div class="min-w-0 flex-1">
                  <div class="flex flex-wrap items-center justify-between gap-3">
                    <div class="flex flex-wrap items-center gap-2">
                      <span class="text-sm font-black text-gray-900">{{ comment.user?.nickname || '宠心用户' }}</span>
                      <span class="text-xs font-medium text-gray-400">{{ formatDate(comment.createTime) }}</span>
                    </div>
                    <div class="flex items-center gap-4 text-xs font-bold text-gray-400">
                      <button type="button" class="transition hover:text-[#FF6926]" @click="toggleReply(comment.id)">回复</button>
                      <button v-if="canDeleteComment(comment)" type="button" class="transition hover:text-red-500" @click="deleteComment(comment.id)">删除</button>
                    </div>
                  </div>
                  <p class="mt-3 text-sm leading-7 text-gray-600">{{ comment.content }}</p>

                  <div v-if="replyTargetId === comment.id" class="mt-4 rounded-[22px] bg-white p-4">
                    <textarea
                      v-model="replyContent"
                      rows="3"
                      class="w-full resize-none rounded-[18px] border border-[#FF6926]/12 bg-[#FFFDFB] px-4 py-3 text-sm text-gray-800 outline-none transition focus:border-[#FF6926] focus:shadow-[0_0_0_4px_rgba(255,105,38,0.08)]"
                      :placeholder="`回复 ${comment.user?.nickname || '这位宠友'}...`"
                    ></textarea>
                    <div class="mt-3 flex justify-end gap-3">
                      <AppButton variant="ghost" @click="cancelReply">取消</AppButton>
                      <AppButton :loading="submittingReply" @click="submitReply(comment.id)">发送回复</AppButton>
                    </div>
                  </div>

                  <div v-if="comment.replies.length > 0" class="mt-4 space-y-3 border-l-2 border-[#FFE3CF] pl-4">
                    <div v-for="reply in comment.replies" :key="reply.id" class="rounded-[20px] bg-white p-4">
                      <div class="flex flex-wrap items-center justify-between gap-3">
                        <div class="flex flex-wrap items-center gap-2">
                          <span class="text-sm font-black text-gray-900">{{ reply.user?.nickname || '宠心用户' }}</span>
                          <span class="text-xs font-medium text-gray-400">{{ formatDate(reply.createTime) }}</span>
                        </div>
                        <div class="flex items-center gap-4 text-xs font-bold text-gray-400">
                          <button type="button" class="transition hover:text-[#FF6926]" @click="toggleReply(comment.id)">继续回复</button>
                          <button v-if="canDeleteComment(reply)" type="button" class="transition hover:text-red-500" @click="deleteComment(reply.id)">删除</button>
                        </div>
                      </div>
                      <p class="mt-2 text-sm leading-6 text-gray-600">
                        <span v-if="reply.replyToNickname" class="mr-1 font-bold text-[#FF8A4D]">@{{ reply.replyToNickname }}</span>{{ reply.content }}
                      </p>
                    </div>
                  </div>
                </div>
              </div>
            </article>
          </div>
        </section>
      </template>

      <AppEmpty v-else title="帖子已失踪" description="该帖子可能已被作者删除或隐藏了" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppButton from '@/components/common/AppButton.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import api from '@/api'
import { useUserStore } from '@/stores/modules/user'
import type { CommunityComment, CommunityPost } from '@/types/community'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const loading = ref(true)
const post = ref<CommunityPost | null>(null)
const comments = ref<CommunityComment[]>([])
const commentContent = ref('')
const replyContent = ref('')
const replyTargetId = ref<string | null>(null)
const submittingComment = ref(false)
const submittingReply = ref(false)

const tags = [
  { id: 'all', name: '全部' },
  { id: 'daily', name: '日常分享' },
  { id: 'help', name: '健康求助' },
  { id: 'experience', name: '养宠经验' },
  { id: 'cat', name: '猫咪' },
  { id: 'dog', name: '狗狗' },
]

const getTagName = (tagId: string) => tags.find(t => t.id === tagId)?.name || tagId || '未分类'

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
}

const normalizePost = (item: any): CommunityPost => ({
  id: String(item?.id ?? ''),
  title: item?.title || '未命名帖子',
  content: item?.content || '',
  replyToNickname: item?.replyToNickname || '',
  images: Array.isArray(item?.images) ? item.images : [],
  tag: item?.tag || 'daily',
  viewCount: Number(item?.viewCount || 0),
  commentCount: Number(item?.commentCount || 0),
  likeCount: Number(item?.likeCount || 0),
  shareCount: Number(item?.shareCount || 0),
  likedByCurrentUser: Boolean(item?.likedByCurrentUser),
  isFromChat: Boolean(item?.isFromChat),
  createTime: item?.createTime || new Date().toISOString(),
  user: item?.user
    ? {
        id: String(item.user.id ?? ''),
        nickname: item.user.nickname || '宠心用户',
        avatarUrl: item.user.avatarUrl || ''
      }
    : undefined,
})

const normalizeComment = (item: any): CommunityComment => ({
  id: String(item?.id ?? ''),
  postId: String(item?.postId ?? ''),
  parentId: item?.parentId != null ? String(item.parentId) : undefined,
  content: item?.content || '',
  replyToNickname: item?.replyToNickname || '',
  createTime: item?.createTime || new Date().toISOString(),
  user: item?.user
    ? {
        id: String(item.user.id ?? ''),
        nickname: item.user.nickname || '宠心用户',
        avatarUrl: item.user.avatarUrl || ''
      }
    : undefined,
  replies: Array.isArray(item?.replies) ? item.replies.map(normalizeComment) : [],
})

const canDeleteComment = (comment: CommunityComment) => {
  const currentUserId = userStore.userInfo?.id
  return Boolean(currentUserId && comment.user?.id === currentUserId)
}

const fetchPostDetail = async () => {
  loading.value = true
  try {
    const [postRes, commentRes]: any[] = await Promise.all([
      api.get(`/posts/${route.params.id}`),
      api.get(`/posts/${route.params.id}/comments`),
    ])

    if (postRes.code === 200) {
      post.value = normalizePost(postRes.data)
    }
    if (commentRes.code === 200) {
      comments.value = (commentRes.data || []).map(normalizeComment)
    }
  } catch (error) {
    console.error('Fetch post detail error:', error)
  } finally {
    loading.value = false
  }
}

const toggleLike = async () => {
  if (!post.value) return
  try {
    const res: any = await api.post(`/posts/${post.value.id}/like`)
    if (res.code === 200) {
      post.value = normalizePost(res.data)
    }
  } catch (error) {
    alert('请先登录后再点赞')
  }
}

const sharePost = async () => {
  if (!post.value) return
  try {
    const res: any = await api.post(`/posts/${post.value.id}/share`)
    if (res.code === 200) {
      post.value = normalizePost(res.data)
    }
  } catch (error) {
    console.error('Share post error:', error)
  }

  const shareUrl = `${window.location.origin}/community/post/${post.value.id}`
  try {
    await navigator.clipboard.writeText(shareUrl)
    alert('帖子链接已复制')
  } catch {
    window.prompt('复制下面的链接进行分享', shareUrl)
  }
}

const scrollToComments = () => {
  document.getElementById('comments')?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

const submitComment = async () => {
  if (!post.value) return
  if (!commentContent.value.trim()) {
    alert('请输入评论内容')
    return
  }

  submittingComment.value = true
  try {
    const res: any = await api.post(`/posts/${post.value.id}/comments`, { content: commentContent.value.trim() })
    if (res.code === 200) {
      commentContent.value = ''
      await fetchPostDetail()
    }
  } catch (error) {
    alert('请先登录后再发表评论')
  } finally {
    submittingComment.value = false
  }
}

const toggleReply = (commentId: string) => {
  if (replyTargetId.value === commentId) {
    cancelReply()
    return
  }
  replyTargetId.value = commentId
  replyContent.value = ''
}

const cancelReply = () => {
  replyTargetId.value = null
  replyContent.value = ''
}

const removeCommentFromTree = (commentList: CommunityComment[], commentId: string): { nextComments: CommunityComment[]; removed: boolean } => {
  let removed = false
  const nextComments: CommunityComment[] = []

  for (const comment of commentList) {
    if (comment.id === commentId) {
      removed = true
      nextComments.push(...comment.replies)
      continue
    }

    const result = removeCommentFromTree(comment.replies, commentId)
    if (result.removed) {
      removed = true
    }

    nextComments.push({
      ...comment,
      replies: result.nextComments,
    })
  }

  return { nextComments, removed }
}

const submitReply = async (commentId: string) => {
  if (!post.value) return
  if (!replyContent.value.trim()) {
    alert('请输入回复内容')
    return
  }

  submittingReply.value = true
  try {
    const res: any = await api.post(`/posts/${post.value.id}/comments`, {
      content: replyContent.value.trim(),
      parentId: Number(commentId),
    })
    if (res.code === 200) {
      cancelReply()
      await fetchPostDetail()
    }
  } catch (error) {
    alert('请先登录后再回复')
  } finally {
    submittingReply.value = false
  }
}

const deleteComment = async (commentId: string) => {
  if (!post.value) return
  if (!confirm('确定删除这条评论吗？')) return

  try {
    const res: any = await api.delete(`/posts/${post.value.id}/comments/${commentId}`)
    if (res.code === 200) {
      const { nextComments, removed } = removeCommentFromTree(comments.value, commentId)
      if (removed) {
        comments.value = nextComments
        post.value.commentCount = Math.max(0, post.value.commentCount - 1)
      }
      if (replyTargetId.value === commentId) {
        cancelReply()
      }
    } else {
      alert(res.message || '删除失败')
    }
  } catch (error) {
    alert('删除评论失败')
  }
}

onMounted(async () => {
  await userStore.initializeSession()
  await fetchPostDetail()
})
</script>
