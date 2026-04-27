<template>
  <div class="h-screen flex flex-col bg-[#FFF9F0]">
    <!-- Header -->
    <header class="h-16 bg-white/80 backdrop-blur-md border-b border-gray-100 flex items-center justify-between px-2 sm:px-4 sticky top-0 z-50">
      <div class="flex items-center gap-1 sm:gap-4 shrink-0">
        <router-link to="/" class="w-10 h-10 rounded-full hover:bg-gray-100 flex items-center justify-center transition-colors">
          <i class="fa-solid fa-arrow-left text-gray-600"></i>
        </router-link>
        <h1 class="text-base sm:text-xl font-black text-gray-900 hidden sm:block" style="font-family: 'ZCOOL XiaoWei', sans-serif;">智能问诊</h1>
      </div>

      <!-- Mode Switch -->
      <div class="flex bg-gray-100 rounded-2xl p-1 shadow-inner mx-1 sm:mx-0 shrink-0">
        <button
          class="px-3 sm:px-8 py-1.5 sm:py-2 rounded-xl text-[10px] sm:text-sm font-black transition-all flex items-center justify-center gap-1 sm:gap-2 whitespace-nowrap"
          :class="chatStore.currentMode === 'medical' ? 'bg-white text-primary shadow-md' : 'text-gray-500 hover:text-gray-700'"
          @click="switchMode('medical')"
        >
          <i class="fa-solid fa-user-doctor"></i>问诊
        </button>
        <button
          class="px-3 sm:px-8 py-1.5 sm:py-2 rounded-xl text-[10px] sm:text-sm font-black transition-all flex items-center justify-center gap-1 sm:gap-2 whitespace-nowrap"
          :class="chatStore.currentMode === 'casual' ? 'bg-white text-primary shadow-md' : 'text-gray-500 hover:text-gray-700'"
          @click="switchMode('casual')"
        >
          <i class="fa-solid fa-comments"></i>闲聊
        </button>
      </div>

      <div class="w-10 h-10 shrink-0" aria-hidden="true"></div>
    </header>

    <!-- Chat Area -->
    <div class="flex-1 flex overflow-hidden">
      <!-- Sidebar (Desktop) -->
      <aside class="w-80 bg-white border-r border-gray-100 hidden lg:flex flex-col">
        <div class="p-6">
          <AppButton 
            variant="outline" 
            class="w-full !rounded-2xl border-dashed border-2 !text-gray-400 !border-gray-200 hover:!border-primary hover:!text-primary hover:!bg-primary/5 transition-all" 
            @click="startNewSession"
          >
            <template #icon><i class="fa-solid fa-plus"></i></template>
            开启新对话
          </AppButton>
        </div>
        
        <div class="flex-1 overflow-y-auto px-4 pb-6">
          <div class="text-xs font-black text-gray-400 uppercase tracking-widest mb-4 px-2">最近对话</div>
          <div v-if="chatStore.sessions.length === 0" class="text-center py-10">
            <i class="fas fa-comment-dots text-gray-200 text-4xl mb-2"></i>
            <p class="text-gray-400 text-sm font-medium">暂无对话记录</p>
          </div>
          <!-- Session List -->
          <div
            v-for="session in chatStore.sessions"
            :key="session.id"
            class="rounded-2xl border transition-all mb-2"
            :class="chatStore.currentSessionId === session.id ? 'border-primary bg-primary/5 shadow-sm' : 'border-transparent bg-gray-50 hover:bg-white hover:border-gray-200'"
          >
            <div class="flex items-start gap-2 p-4">
              <button
                type="button"
                class="flex-1 text-left min-w-0"
                @click="openSession(session)"
              >
                <div class="flex items-center justify-between gap-3 mb-2">
                  <span
                    class="text-[10px] px-2 py-1 rounded-full font-black uppercase tracking-widest"
                    :class="session.mode === 'medical' ? 'bg-red-50 text-red-500' : 'bg-blue-50 text-blue-500'"
                  >
                    {{ session.mode === 'medical' ? '问诊' : '闲聊' }}
                  </span>
                  <span class="text-xs text-gray-400 font-medium">{{ formatSessionTime(session.lastMessageAt) }}</span>
                </div>
                <div class="text-sm font-bold text-gray-800 truncate leading-relaxed">
                  {{ session.title }}
                </div>
                <div class="text-xs text-gray-400 mt-2">
                  {{ session.messageCount }} 条消息
                </div>
              </button>

              <button
                type="button"
                class="w-9 h-9 rounded-xl text-gray-400 hover:text-red-500 hover:bg-white transition-colors shrink-0 flex items-center justify-center"
                :disabled="deletingSessionId === session.id"
                @click.stop="deleteSession(session)"
              >
                <i :class="deletingSessionId === session.id ? 'fas fa-spinner fa-spin' : 'fas fa-trash-can'"></i>
              </button>
            </div>
          </div>
        </div>
      </aside>

      <!-- Message List -->
      <main class="flex-1 flex flex-col relative">
        <div class="flex-1 overflow-y-auto p-6 md:p-10 space-y-2" ref="messageContainer">
          <div v-if="chatStore.messages.length === 0" class="h-full flex items-center justify-center">
            <div class="text-center max-w-sm animate-fade-in">
              <div class="w-24 h-24 bg-primary/10 rounded-[32px] flex items-center justify-center mx-auto mb-8">
                <i :class="chatStore.currentMode === 'medical' ? 'fa-solid fa-user-doctor' : 'fa-solid fa-comments'" class="text-primary text-4xl"></i>
              </div>
              <h2 class="text-2xl font-black text-gray-900 mb-4" style="font-family: 'ZCOOL XiaoWei', sans-serif;">
                {{ chatStore.currentMode === 'medical' ? '我是您的 AI 宠物医生' : '嘿！今天想聊点什么？' }}
              </h2>
              <p class="text-gray-500 font-medium leading-relaxed">
                {{ chatStore.currentMode === 'medical' ? '您可以描述宠物的症状（如：猫咪呕吐、狗狗不爱吃粮等），我将为您提供专业建议。' : '无论是分享毛孩子的趣事，还是想了解养宠小知识，我都在这里陪着你。' }}
              </p>
            </div>
          </div>

          <ChatMessageItem 
            v-for="msg in chatStore.messages" 
            :key="msg.id" 
            :message="msg"
            @post-to-community="handlePostToCommunity"
          />

          <!-- Thinking State -->
          <div v-if="sending" class="flex items-start gap-3 max-w-[90%] w-full animate-fade-in">
            <div class="w-10 h-10 bg-primary/10 rounded-full flex items-center justify-center shrink-0 border border-primary/20">
              <i class="fas fa-user-doctor text-primary"></i>
            </div>
            <div class="bg-white p-5 rounded-2xl rounded-tl-none shadow-sm border border-gray-100 flex items-center gap-2">
              <div class="flex gap-1">
                <div class="w-2 h-2 bg-primary/40 rounded-full animate-bounce"></div>
                <div class="w-2 h-2 bg-primary/40 rounded-full animate-bounce [animation-delay:0.2s]"></div>
                <div class="w-2 h-2 bg-primary/40 rounded-full animate-bounce [animation-delay:0.4s]"></div>
              </div>
              <span class="text-sm font-bold text-gray-400 ml-2">AI 正在思考中...</span>
            </div>
          </div>
        </div>

        <!-- Input Area -->
        <div class="bg-[#FFF9F0] p-6 md:p-10">
          <div class="max-w-4xl mx-auto">
            <!-- Suggestions -->
            <div v-if="chatStore.messages.length === 0" class="flex flex-wrap gap-2 mb-6">
              <button 
                v-for="s in suggestions[chatStore.currentMode]" 
                :key="s"
                @click="inputMessage = s"
                class="px-4 py-2 bg-white border border-gray-100 rounded-full text-sm font-bold text-gray-600 hover:border-primary hover:text-primary transition-all shadow-sm"
              >
                {{ s }}
              </button>
            </div>

            <div class="relative group flex items-center">
              <textarea
                v-model="inputMessage"
                rows="1"
                :placeholder="chatStore.currentMode === 'medical' ? '详细描述宠物症状...' : '输入消息...'"
                class="w-full bg-white border-2 border-gray-100 rounded-[24px] pl-6 pr-16 py-4 md:py-5 focus:border-primary focus:ring-4 focus:ring-primary/5 outline-none transition-all resize-none shadow-xl text-base md:text-lg font-medium overflow-hidden leading-relaxed align-middle"
                @keydown.enter.prevent="sendMessage"
                ref="inputRef"
                @input="adjustTextareaHeight"
              ></textarea>
              <button 
                class="absolute right-3 w-12 h-12 bg-primary text-white rounded-2xl flex items-center justify-center hover:bg-primary-dark hover:scale-105 transition-all shadow-lg shadow-primary/20 disabled:opacity-50 disabled:scale-100"
                @click="sendMessage"
                :disabled="!inputMessage.trim() || sending"
              >
                <i class="fa-solid fa-paper-plane"></i>
              </button>
            </div>
            <p class="text-center text-[10px] text-gray-400 mt-4 font-bold uppercase tracking-widest">
              AI 生成内容仅供参考，危急情况请立即前往线下宠物医院
            </p>
          </div>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { useChatStore } from '@/stores/modules/chat'
import type { ChatMode, ChatMessage, ChatSession, MedicalMeta } from '@/types/chat'
import AppButton from '@/components/common/AppButton.vue'
import ChatMessageItem from '@/components/chat/ChatMessage.vue'
import api from '@/api'

type OpenSessionOptions = {
  syncRoute?: boolean
}

const CHAT_REQUEST_TIMEOUT = 120000

const route = useRoute()
const router = useRouter()
const chatStore = useChatStore()
const inputMessage = ref('')
const sending = ref(false)
const deletingSessionId = ref<string | null>(null)
const messageContainer = ref<HTMLElement | null>(null)
const inputRef = ref<HTMLTextAreaElement | null>(null)

const suggestions = {
  medical: ['狗狗呕吐拉稀怎么办？', '猫咪不吃东西没精神', '幼犬感冒症状识别', '宠物皮肤红肿掉毛'],
  casual: ['给我的布偶猫起个名字', '分享养猫新手避坑指南', '如何训练狗狗定点上厕所？', '讲个关于宠物的冷笑话']
}

const adjustTextareaHeight = () => {
  if (inputRef.value) {
    inputRef.value.style.height = 'auto'
    inputRef.value.style.height = inputRef.value.scrollHeight + 'px'
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (messageContainer.value) {
    messageContainer.value.scrollTop = messageContainer.value.scrollHeight
  }
}

watch(() => chatStore.messages.length, scrollToBottom)

const normalizeSession = (session: any): ChatSession => ({
  id: String(session.id),
  title: session.title || '新会话',
  mode: (session.mode || 'medical') as ChatMode,
  messageCount: session.messageCount ?? 0,
  lastMessageAt: session.lastMessageAt || session.updateTime || session.createTime || new Date().toISOString(),
})

const extractAssistantContent = (content: string, medicalMeta?: MedicalMeta) => {
  if (!medicalMeta || !content) {
    return content
  }

  try {
    const trimmedContent = content.trim()
    const start = trimmedContent.indexOf('{')
    const end = trimmedContent.lastIndexOf('}')
    if (start < 0 || end <= start) {
      return content
    }

    const parsed = JSON.parse(trimmedContent.slice(start, end + 1))
    return typeof parsed.content === 'string' && parsed.content.trim() ? parsed.content : content
  } catch {
    return content
  }
}

const normalizeMedicalMeta = (medicalMeta?: Partial<MedicalMeta>) => {
  if (!medicalMeta) {
    return undefined
  }

  const possibleCauses = Array.isArray(medicalMeta.possibleCauses) ? medicalMeta.possibleCauses.filter(Boolean) : []
  const homeCare = Array.isArray(medicalMeta.homeCare) ? medicalMeta.homeCare.filter(Boolean) : []
  const medicineSuggestions = Array.isArray(medicalMeta.medicineSuggestions) ? medicalMeta.medicineSuggestions.filter(Boolean) : []
  const medicalLight = medicalMeta.medicalLight && ['red', 'yellow', 'green'].includes(medicalMeta.medicalLight)
    ? medicalMeta.medicalLight
    : 'yellow'
  const disclaimer = typeof medicalMeta.disclaimer === 'string' && medicalMeta.disclaimer.trim()
    ? medicalMeta.disclaimer
    : ''

  if (
    possibleCauses.length === 0 &&
    homeCare.length === 0 &&
    medicineSuggestions.length === 0 &&
    !disclaimer
  ) {
    return undefined
  }

  return {
    possibleCauses,
    homeCare,
    medicineSuggestions,
    medicalLight,
    disclaimer,
  } as MedicalMeta
}

const normalizeMessage = (message: any): ChatMessage => {
  const medicalMeta = normalizeMedicalMeta(message.medicalMeta as MedicalMeta | undefined)
  const content = message.role === 'assistant'
    ? extractAssistantContent(message.content, medicalMeta)
    : message.content

  return {
    id: String(message.id),
    role: message.role,
    content,
    timestamp: message.createTime || new Date().toISOString(),
    medicalMeta,
  }
}

const formatSessionTime = (value: string) => {
  if (!value) {
    return ''
  }

  const time = dayjs(value)
  if (!time.isValid()) {
    return ''
  }

  return time.format('MM-DD HH:mm')
}

const loadSessions = async (): Promise<ChatSession[]> => {
  try {
    const res: any = await api.get('/chat/sessions')
    if (res.code === 200) {
      const sessions = (res.data || []).map(normalizeSession)
      chatStore.setSessions(sessions)
      return sessions
    }
  } catch (error) {
    console.error('加载会话列表失败', error)
  }

  return chatStore.sessions
}

const openSession = async (session: ChatSession, options: OpenSessionOptions = {}) => {
  if (sending.value) return

  try {
    const res: any = await api.get(`/chat/sessions/${session.id}`)
    if (res.code !== 200) {
      alert(res.message || '加载会话失败')
      return
    }

    chatStore.setMode(session.mode)
    chatStore.setSessionId(session.id)
    chatStore.setMessages((res.data || []).map(normalizeMessage))
    if (options.syncRoute !== false && route.params.sessionId !== session.id) {
      await router.replace(`/chat/${session.id}`)
    }
    scrollToBottom()
  } catch (error: any) {
    alert(error.response?.data?.message || '加载会话失败')
  }
}

const startNewSession = async (syncRoute = true) => {
  chatStore.clearMessages()
  if (syncRoute && route.params.sessionId) {
    await router.replace('/chat')
  }
  nextTick(() => inputRef.value?.focus())
}

const deleteSession = async (session: ChatSession) => {
  if (deletingSessionId.value || sending.value) return
  if (!confirm(`确定删除“${session.title}”吗？`)) return

  deletingSessionId.value = session.id
  try {
    const res: any = await api.delete(`/chat/sessions/${session.id}`)
    if (res.code !== 200) {
      alert(res.message || '删除失败')
      return
    }

    if (chatStore.currentSessionId === session.id) {
      await startNewSession(false)
    }

    await loadSessions()

    if (route.params.sessionId === session.id) {
      await router.replace('/chat')
    }
  } catch (error: any) {
    alert(error.response?.data?.message || '删除失败')
  } finally {
    deletingSessionId.value = null
  }
}

const switchMode = async (mode: ChatMode) => {
  if (mode === chatStore.currentMode) return
  if (chatStore.messages.length > 0) {
    if (!confirm('切换模式将清空当前对话，是否继续？')) return
  }

  await loadSessions()
  chatStore.setMode(mode)
  await startNewSession()
}

const sendMessage = async () => {
  const content = inputMessage.value.trim()
  if (!content || sending.value) return

  const userMsg: ChatMessage = {
    id: Date.now().toString(),
    role: 'user',
    content,
    timestamp: new Date().toISOString()
  }

  chatStore.addMessage(userMsg)
  inputMessage.value = ''
  nextTick(() => {
    if (inputRef.value) {
      inputRef.value.style.height = 'auto'
    }
  })
  sending.value = true
  
  try {
    const res: any = await api.post('/chat/send', {
      content,
      mode: chatStore.currentMode,
      sessionId: chatStore.currentSessionId
    }, {
      timeout: CHAT_REQUEST_TIMEOUT
    })

    if (res.code === 200) {
      const sessions = await loadSessions()
      if (!chatStore.currentSessionId) {
        const latestSession = sessions[0]
        if (latestSession) {
          chatStore.setSessionId(latestSession.id)
        }
      }

      const aiMsg: ChatMessage = {
        id: (Date.now() + 1).toString(),
        role: 'assistant',
        content: typeof res.data.content === 'string' ? res.data.content : '',
        timestamp: new Date().toISOString(),
        medicalMeta: chatStore.currentMode === 'medical' ? normalizeMedicalMeta({
          possibleCauses: res.data.possibleCauses,
          homeCare: res.data.homeCare,
          medicineSuggestions: res.data.medicineSuggestions,
          medicalLight: res.data.medicalLight,
          disclaimer: res.data.disclaimer
        }) : undefined
      }
      chatStore.addMessage(aiMsg)
    } else {
      alert(res.message || '发送失败')
    }
  } catch (error: any) {
    if (error.code === 'ECONNABORTED' || error.message?.includes('timeout')) {
      alert('AI 问诊响应较慢，请稍等后重试')
      return
    }
    alert(error.response?.data?.message || '网络请求出错')
  } finally {
    sending.value = false
    nextTick(() => inputRef.value?.focus())
  }
}

const handlePostToCommunity = (message: ChatMessage) => {
  // 跳转到发帖页面并带上初始内容
  router.push({
    path: '/community/create',
    query: { 
      initialTitle: '【求助】关于宠物的健康问题咨询',
      initialContent: `我正在咨询 AI 医生关于宠物的健康问题：\n\n${message.content}\n\n大家有没有类似的经验？`
    }
  })
}

onMounted(() => {
  const initialize = async () => {
    const sessions = await loadSessions()
    const sessionId = typeof route.params.sessionId === 'string' ? route.params.sessionId : null

    if (sessionId) {
      const targetSession = sessions.find((session: ChatSession) => session.id === sessionId)
      if (targetSession) {
        await openSession(targetSession, { syncRoute: false })
      } else {
        await router.replace('/chat')
      }
    }

    scrollToBottom()
    inputRef.value?.focus()
  }

  initialize()
})

watch(
  () => route.params.sessionId,
  async (sessionId) => {
    if (typeof sessionId !== 'string' || sessionId === chatStore.currentSessionId) {
      return
    }

    const targetSession = chatStore.sessions.find((session: ChatSession) => session.id === sessionId)
    if (targetSession) {
      await openSession(targetSession, { syncRoute: false })
    }
  }
)
</script>

<style scoped>
.bg-primary { background-color: #FF6926; }
.text-primary { color: #FF6926; }
.border-primary { border-color: #FF6926; }
.bg-primary-dark { background-color: #E6341C; }

.animate-fade-in { animation: fadeIn 0.5s ease-out; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }

.animate-fade-in-up { animation: fadeInUp 0.6s ease-out; }
@keyframes fadeInUp { from { opacity: 0; transform: translateY(20px); } to { opacity: 1; transform: translateY(0); } }

/* Custom scrollbar */
::-webkit-scrollbar { width: 6px; }
::-webkit-scrollbar-track { background: transparent; }
::-webkit-scrollbar-thumb { background: #E5E5E5; border-radius: 10px; }
::-webkit-scrollbar-thumb:hover { background: #D1D1D1; }
</style>
