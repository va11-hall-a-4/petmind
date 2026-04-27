// 对话相关类型

export type ChatMode = 'medical' | 'casual'

export interface ChatSession {
  id: string
  title: string
  mode: ChatMode
  messageCount: number
  lastMessageAt: string
}

export interface ChatMessage {
  id: string
  role: 'user' | 'assistant'
  content: string
  timestamp: string
  medicalMeta?: MedicalMeta
}

export interface MedicalMeta {
  possibleCauses: string[]
  homeCare: string[]
  medicineSuggestions: string[]
  medicalLight: 'red' | 'yellow' | 'green'
  disclaimer: string
}

export interface SendMessageParams {
  content: string
  sessionId?: string
  mode: ChatMode
}
