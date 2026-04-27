// 用户相关类型

export interface UserInfo {
  id: string
  nickname: string
  avatar?: string
  avatarUrl?: string
  phone?: string
  email?: string
  bio?: string
  location?: string
  petYears?: number
  createTime?: string
}

export interface Pet {
  id: string
  name: string
  species: string
  breed: string
  ageMonths: number
  gender?: string
  photo?: string
  isDefault: boolean
  createTime?: string
  updateTime?: string
}

export interface LoginForm {
  phone?: string
  email?: string
  password: string
  remember?: boolean
}

export interface RegisterForm {
  phone?: string
  email?: string
  password: string
  confirmPassword: string
}
