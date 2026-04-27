import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { useUserStore } from '@/stores/modules/user'

// 样式
import './assets/css/tailwind.css'
import './assets/css/animations.scss'

// 进度条
import 'nprogress/nprogress.css'

const app = createApp(App)
const pinia = createPinia()

const bootstrap = async () => {
  app.use(pinia)

  const userStore = useUserStore(pinia)
  await userStore.initializeSession()

  app.use(router)
  await router.isReady()
  app.mount('#app')
}

bootstrap()
