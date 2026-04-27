import axios from 'axios'

const AUTH_FAILURE_STATUSES = new Set([401, 403])
const AUTH_PAGES = new Set(['/login', '/register', '/forgot-password'])

const buildLoginRedirectUrl = () => {
  if (typeof window === 'undefined') {
    return '/login'
  }

  const currentPath = `${window.location.pathname}${window.location.search}${window.location.hash}`
  if (!currentPath || AUTH_PAGES.has(window.location.pathname)) {
    return '/login'
  }

  return `/login?redirect=${encodeURIComponent(currentPath)}`
}

const redirectToLogin = () => {
  if (typeof window === 'undefined') {
    return
  }

  if (AUTH_PAGES.has(window.location.pathname)) {
    return
  }

  const target = buildLoginRedirectUrl()
  const currentUrl = `${window.location.pathname}${window.location.search}${window.location.hash}`
  if (currentUrl !== target) {
    window.location.assign(target)
  }
}

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 请求拦截器
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    const status = Number(error.response?.status)
    const hasToken = Boolean(localStorage.getItem('token'))

    if (hasToken && AUTH_FAILURE_STATUSES.has(status)) {
      localStorage.removeItem('token')
      redirectToLogin()
    }
    return Promise.reject(error)
  }
)

export default api
