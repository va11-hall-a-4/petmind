<template>
  <div class="input-wrapper w-full">
    <label v-if="label" class="mb-1.5 block text-sm font-medium text-gray-700">
      {{ label }}
    </label>
    <div class="relative">
      <div v-if="icon" class="absolute left-3.5 top-1/2 -translate-y-1/2 text-[#FF8A4D]">
        <i :class="icon"></i>
      </div>
      <input
        v-bind="$attrs"
        :value="modelValue"
        @input="onInput"
        :class="[
          'input-field w-full rounded-2xl border-2 bg-white py-3 outline-none transition-all duration-300',
          icon ? 'pl-11 pr-4' : 'px-4',
          error
            ? 'border-red-500 focus:ring-red-200'
            : 'border-[#FF6926]/16 focus:border-[#FF6926] focus:ring-[#FF6926]/10',
          $attrs.class
        ]"
      />
    </div>
    <div v-if="error" class="mt-1 text-xs text-red-500">
      {{ error }}
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  modelValue: string | number
  label?: string
  icon?: string
  error?: string
}

defineProps<Props>()
const emit = defineEmits(['update:modelValue'])

const onInput = (event: Event) => {
  const target = event.target as HTMLInputElement
  emit('update:modelValue', target.value)
}
</script>
