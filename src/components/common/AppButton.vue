<template>
  <button
    :class="[
      'btn-base inline-flex items-center justify-center gap-2 font-semibold transition-all duration-300',
      variantClasses,
      sizeClasses,
      { 'opacity-50 cursor-not-allowed': disabled || loading },
      $attrs.class
    ]"
    :disabled="disabled || loading"
    v-bind="$attrs"
  >
    <i v-if="loading" class="fas fa-spinner fa-spin"></i>
    <slot v-else-if="icon" name="icon">
      <i :class="icon"></i>
    </slot>
    <slot></slot>
  </button>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  variant?: 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger'
  size?: 'sm' | 'md' | 'lg'
  loading?: boolean
  disabled?: boolean
  icon?: string
}

const props = withDefaults(defineProps<Props>(), {
  variant: 'primary',
  size: 'md',
  loading: false,
  disabled: false,
  icon: ''
})

const variantClasses = computed(() => {
  const variants = {
    primary: 'border border-[#FF6926] bg-[#FF6926] text-white shadow-[0_10px_24px_rgba(255,105,38,0.24)] hover:bg-[#E55A1F] hover:border-[#E55A1F] hover:-translate-y-0.5',
    secondary: 'border border-[#FF6926]/16 bg-white text-[#FF6926] shadow-[0_8px_20px_rgba(255,168,38,0.12)] hover:bg-[#FFF5EB] hover:border-[#FF6926]/28',
    outline: 'border-2 border-[#FF6926]/28 bg-transparent text-[#FF6926] hover:bg-[#FFF5EB] hover:border-[#FF6926]',
    ghost: 'border border-transparent bg-transparent text-[#FF6926] hover:bg-[#FFF5EB]',
    danger: 'border border-[#DC2626] bg-[#DC2626] text-white shadow-[0_10px_24px_rgba(220,38,38,0.22)] hover:bg-[#B91C1C] hover:border-[#B91C1C]'
  }
  return variants[props.variant]
})

const sizeClasses = computed(() => {
  const sizes = {
    sm: 'rounded-full px-4 py-2 text-sm',
    md: 'rounded-full px-6 py-3 text-base',
    lg: 'rounded-full px-8 py-4 text-lg font-bold'
  }
  return sizes[props.size]
})
</script>

<style scoped>
.btn-base {
  outline: none;
  cursor: pointer;
  user-select: none;
}
</style>
