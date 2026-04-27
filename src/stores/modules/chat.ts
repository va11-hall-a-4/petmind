import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { ChatMode, ChatSession, ChatMessage } from '@/types/chat'

export const useChatStore = defineStore('chat', () => {
  // State
  const currentMode = ref<ChatMode>('medical')
  const currentSessionId = ref<string | null>(null)
  const messages = ref<ChatMessage[]>([])
  const sessions = ref<ChatSession[]>([])

  // Actions
  const setMode = (mode: ChatMode) => {
    currentMode.value = mode
  }

  const setSessionId = (id: string | null) => {
    currentSessionId.value = id
  }

  const addMessage = (message: ChatMessage) => {
    messages.value.push(message)
  }

  const setMessages = (nextMessages: ChatMessage[]) => {
    messages.value = nextMessages
  }

  const setSessions = (nextSessions: ChatSession[]) => {
    sessions.value = nextSessions
  }

  const clearMessages = () => {
    messages.value = []
    currentSessionId.value = null
  }

  return {
    currentMode,
    currentSessionId,
    messages,
    sessions,
    setMode,
    setSessionId,
    addMessage,
    setMessages,
    setSessions,
    clearMessages,
  }
})
