<template>
  <component :is="layout">
    <router-view />
  </component>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import DefaultLayout from '@/layouts/DefaultLayout.vue'
import ChatLayout from '@/layouts/ChatLayout.vue'
import AuthLayout from '@/layouts/AuthLayout.vue'
import BlankLayout from '@/layouts/BlankLayout.vue'

const route = useRoute()
const layouts = {
  default: DefaultLayout,
  chat: ChatLayout,
  auth: AuthLayout,
  blank: BlankLayout,
}

const layout = computed(() => {
  const layoutName = typeof route.meta.layout === 'string' && route.meta.layout in layouts
    ? route.meta.layout as keyof typeof layouts
    : 'default'

  return layouts[layoutName]
})
</script>
