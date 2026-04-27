<template>
  <div class="min-h-screen bg-[#FFF9F0]">
    <div class="max-w-5xl mx-auto px-4 py-10">
      <div class="flex items-center justify-between gap-4 mb-8">
        <div>
          <h1 class="text-3xl font-black text-gray-900 mb-2" style="font-family: 'ZCOOL XiaoWei', sans-serif;">对话记录</h1>
          <p class="text-gray-500 font-medium">管理 AI 问诊和闲聊历史，支持继续对话或删除记录。</p>
        </div>
        <AppButton variant="outline" @click="goToChat">
          <template #icon><i class="fa-solid fa-plus"></i></template>
          新建对话
        </AppButton>
      </div>

      <div v-if="loading" class="py-20 text-center text-gray-400 font-medium">
        正在加载对话记录...
      </div>

      <AppEmpty
        v-else-if="sessions.length === 0"
        icon="fa-solid fa-comments"
        title="暂无对话记录"
        description="先去和 AI 问诊或闲聊，历史会话会自动保存在这里。"
      >
        <AppButton variant="primary" @click="goToChat">去发起对话</AppButton>
      </AppEmpty>

      <div v-else class="space-y-4">
        <div
          v-for="session in sessions"
          :key="session.id"
          class="bg-white rounded-[28px] border border-gray-100 shadow-sm p-6"
        >
          <div class="flex items-start justify-between gap-4">
            <div class="min-w-0 flex-1">
              <div class="flex items-center gap-3 mb-3">
                <span
                  class="text-[10px] px-2 py-1 rounded-full font-black uppercase tracking-widest"
                  :class="session.mode === 'medical' ? 'bg-red-50 text-red-500' : 'bg-blue-50 text-blue-500'"
                >
                  {{ session.mode === 'medical' ? '问诊' : '闲聊' }}
                </span>
                <span class="text-sm text-gray-400">{{ formatSessionTime(session.lastMessageAt) }}</span>
              </div>

              <h2 class="text-lg font-black text-gray-900 truncate mb-2">{{ session.title }}</h2>
              <p class="text-sm text-gray-500">{{ session.messageCount }} 条消息</p>
            </div>

            <div class="flex items-center gap-2 shrink-0">
              <AppButton variant="ghost" size="sm" @click="continueChat(session)">
                <template #icon><i class="fa-solid fa-arrow-up-right-from-square"></i></template>
                继续对话
              </AppButton>
              <AppButton
                variant="danger"
                size="sm"
                :loading="deletingSessionId === session.id"
                @click="deleteSession(session)"
              >
                <template #icon><i class="fa-solid fa-trash-can"></i></template>
                删除
              </AppButton>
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
import type { ChatMode, ChatSession } from '@/types/chat'
import AppButton from '@/components/common/AppButton.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import api from '@/api'

const router = useRouter()
const loading = ref(true)
const deletingSessionId = ref<string | null>(null)
const sessions = ref<ChatSession[]>([])

const normalizeSession = (session: any): ChatSession => ({
  id: String(session.id),
  title: session.title || '新会话',
  mode: (session.mode || 'medical') as ChatMode,
  messageCount: session.messageCount ?? 0,
  lastMessageAt: session.lastMessageAt || session.updateTime || session.createTime || new Date().toISOString(),
})

const formatSessionTime = (value: string) => {
  const time = dayjs(value)
  if (!time.isValid()) {
    return ''
  }
  return time.format('YYYY-MM-DD HH:mm')
}

const loadSessions = async () => {
  loading.value = true
  try {
    const res: any = await api.get('/chat/sessions')
    if (res.code === 200) {
      sessions.value = (res.data || []).map(normalizeSession)
    } else {
      alert(res.message || '加载对话记录失败')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '加载对话记录失败')
  } finally {
    loading.value = false
  }
}

const continueChat = (session: ChatSession) => {
  router.push(`/chat/${session.id}`)
}

const deleteSession = async (session: ChatSession) => {
  if (deletingSessionId.value) return
  if (!confirm(`确定删除“${session.title}”吗？`)) return

  deletingSessionId.value = session.id
  try {
    const res: any = await api.delete(`/chat/sessions/${session.id}`)
    if (res.code === 200) {
      sessions.value = sessions.value.filter((item) => item.id !== session.id)
      return
    }

    alert(res.message || '删除失败')
  } catch (error: any) {
    alert(error.response?.data?.message || '删除失败')
  } finally {
    deletingSessionId.value = null
  }
}

const goToChat = () => {
  router.push('/chat')
}

onMounted(() => {
  loadSessions()
})
</script>
