<template>
  <img
    v-if="showImage"
    :src="normalizedSrc"
    :alt="alt"
    :class="imgClass"
    @error="handleError"
  >
  <div v-else :class="fallbackClass">
    <slot>
      <i :class="iconClass"></i>
    </slot>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'

interface Props {
  src?: string
  alt?: string
  imgClass?: string
  fallbackClass?: string
  iconClass?: string
}

const props = withDefaults(defineProps<Props>(), {
  src: '',
  alt: '',
  imgClass: '',
  fallbackClass: 'flex h-full w-full items-center justify-center bg-gray-100 text-gray-300',
  iconClass: 'fa-solid fa-image text-4xl',
})

const hasError = ref(false)

const normalizedSrc = computed(() => props.src.trim())
const showImage = computed(() => Boolean(normalizedSrc.value) && !hasError.value)

watch(
  () => props.src,
  () => {
    hasError.value = false
  },
)

const handleError = () => {
  hasError.value = true
}
</script>
