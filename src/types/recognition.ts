// 识别相关类型

export interface RecognitionResult {
  id: string
  breed: string
  confidence: number
  imageUrl: string
  description?: string
  createdAt: string
}

export interface RecognitionHistory {
  id: string
  imageUrl: string
  breed: string
  species?: string
  confidence: number
  description?: string
  isLowConfidence: boolean
  createTime: string
}
