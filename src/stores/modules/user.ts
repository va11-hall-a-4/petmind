import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo, Pet } from '@/types/user'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  // State
  const token = ref<string>('')
  const userInfo = ref<UserInfo | null>(null)
  const pets = ref<Pet[]>([])
  const initialized = ref(false)

  const isAuthFailure = (error: any) => {
    const status = Number(error?.response?.status)
    const code = Number(error?.response?.data?.code)
    return status === 401 || status === 403 || code === 401 || code === 403
  }

  // Getters
  const isLoggedIn = computed(() => !!token.value)

  const normalizeUserInfo = (info: any): UserInfo => ({
    id: String(info?.id ?? ''),
    nickname: info?.nickname || '宠心用户',
    avatar: info?.avatarUrl || info?.avatar || '',
    avatarUrl: info?.avatarUrl || info?.avatar || '',
    phone: info?.phone || '',
    email: info?.email || '',
    bio: info?.bio || '',
    location: info?.location || '',
    petYears: typeof info?.petYears === 'number' ? info.petYears : Number(info?.petYears || 0),
    createTime: info?.createTime || '',
  })

  const normalizePet = (pet: any): Pet => ({
    id: String(pet?.id ?? ''),
    name: pet?.name || '',
    species: pet?.species || 'cat',
    breed: pet?.breed || '',
    ageMonths: Number(pet?.ageMonths || 0),
    gender: pet?.gender || 'unknown',
    photo: pet?.photo || '',
    isDefault: Boolean(pet?.isDefault),
    createTime: pet?.createTime || '',
    updateTime: pet?.updateTime || '',
  })

  // Actions
  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info: UserInfo | Record<string, any>) => {
    userInfo.value = normalizeUserInfo(info)
  }

  const setPets = (items: Pet[] | Record<string, any>[]) => {
    pets.value = (items || []).map(normalizePet)
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    pets.value = []
    localStorage.removeItem('token')
  }

  const performLogout = async () => {
    const currentToken = token.value || localStorage.getItem('token')
    if (!currentToken) {
      logout()
      return
    }

    try {
      await api.post('/auth/logout')
    } catch (error: any) {
      if (!isAuthFailure(error)) {
        throw error
      }
    }

    logout()
  }

  const initFromStorage = () => {
    const storedToken = localStorage.getItem('token')
    if (storedToken) {
      token.value = storedToken
    }
  }

  const fetchProfile = async () => {
    if (!token.value) return null

    const res: any = await api.get('/auth/profile')
    if (res.code === 200) {
      setUserInfo(res.data)
      return userInfo.value
    }

    if (res.code === 401 || res.code === 403) {
      logout()
      return null
    }

    throw new Error(res.message || '获取用户信息失败')
  }

  const fetchPets = async () => {
    if (!token.value) {
      pets.value = []
      return []
    }

    const res: any = await api.get('/pets')
    if (res.code === 200) {
      setPets(res.data || [])
      return pets.value
    }

    if (res.code === 401 || res.code === 403) {
      logout()
      return []
    }

    throw new Error(res.message || '获取宠物列表失败')
  }

  const initializeSession = async () => {
    if (initialized.value) return

    initFromStorage()

    if (token.value) {
      try {
        await fetchProfile()
      } catch (error: any) {
        if (isAuthFailure(error)) {
          logout()
        } else {
          console.error('恢复登录态失败:', error)
        }
      }
    }

    initialized.value = true
  }

  return {
    token,
    userInfo,
    pets,
    initialized,
    isLoggedIn,
    setToken,
    setUserInfo,
    setPets,
    logout,
    performLogout,
    initFromStorage,
    fetchProfile,
    fetchPets,
    initializeSession,
  }
})
