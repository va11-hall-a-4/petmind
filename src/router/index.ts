import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import NProgress from 'nprogress'
import { routes } from './routes'
import { useUserStore } from '@/stores/modules/user'

const router = createRouter({
  history: createWebHistory(),
  routes: routes as RouteRecordRaw[],
  scrollBehavior() {
    return { top: 0 }
  },
})

// 路由守卫
router.beforeEach((to) => {
  NProgress.start()

  const userStore = useUserStore()
  const isLoggedIn = Boolean(userStore.token)

  // 需要登录的页面
  if (to.meta.requiresAuth && !isLoggedIn) {
    return {
      name: 'Login',
      query: { redirect: to.fullPath },
      replace: true,
    }
  }

  // 仅游客可访问的页面（如登录页）
  if (to.meta.guestOnly && isLoggedIn) {
    return { name: 'Home', replace: true }
  }
})

router.afterEach((to) => {
  NProgress.done()
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - PetMind·宠心` : 'PetMind·宠心'
})

export default router
