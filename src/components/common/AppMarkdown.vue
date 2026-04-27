<template>
  <div class="prose prose-sm max-w-none prose-primary" v-html="renderedContent"></div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'

interface Props {
  content: string
}

const props = defineProps<Props>()

const renderedContent = computed(() => {
  if (!props.content) return ''
  const html = marked.parse(props.content) as string
  return DOMPurify.sanitize(html)
})
</script>

<style scoped>
.prose-primary :deep(a) {
  color: #FF6926;
}

.prose-primary :deep(strong) {
  color: #1a1a1a;
  font-weight: 700;
}

.prose-primary :deep(code) {
  background-color: #f3f4f6;
  padding: 0.2rem 0.4rem;
  border-radius: 0.25rem;
  font-size: 0.875em;
}

.prose-primary :deep(pre) {
  background-color: #1f2937;
  color: #f9fafb;
  padding: 1rem;
  border-radius: 0.5rem;
  overflow-x: auto;
}

.prose-primary  :deep(del) {
  text-decoration: none;
}
</style>
