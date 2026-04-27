<template>
  <Teleport to="body">
    <Transition name="fade">
      <div v-if="show" class="modal-overlay fixed inset-0 z-50 flex items-center justify-center bg-black/50 backdrop-blur-sm" @click.self="onClose">
        <Transition name="scale">
          <div
            v-if="show"
            :class="[
              'modal-content relative bg-white rounded-3xl shadow-2xl overflow-hidden max-w-lg w-full mx-4',
              $attrs.class
            ]"
            @click.stop
          >
            <!-- Header -->
            <div v-if="title" class="px-6 py-4 border-b flex items-center justify-between">
              <h3 class="text-xl font-bold text-gray-800">{{ title }}</h3>
              <button @click="onClose" class="text-gray-400 hover:text-gray-600 transition-colors">
                <i class="fas fa-xmark text-xl"></i>
              </button>
            </div>

            <!-- Body -->
            <div class="p-6">
              <slot></slot>
            </div>

            <!-- Footer -->
            <div v-if="$slots.footer" class="px-6 py-4 border-t bg-gray-50 flex justify-end gap-3">
              <slot name="footer"></slot>
            </div>
          </div>
        </Transition>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
interface Props {
  show: boolean
  title?: string
}

defineProps<Props>()
const emit = defineEmits(['close'])

const onClose = () => {
  emit('close')
}
</script>

<style scoped>
.modal-overlay {
  padding: 1rem;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

.scale-enter-active, .scale-leave-active {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.scale-enter-from, .scale-leave-to {
  opacity: 0;
  transform: scale(0.9);
}
</style>
