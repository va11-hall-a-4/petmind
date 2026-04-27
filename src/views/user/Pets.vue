<template>
  <div class="page-container">
    <div class="max-w-4xl mx-auto">
      <h1 class="text-h1 font-bold text-dark mb-8">我的宠物</h1>

      <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
        <!-- 宠物卡片 -->
        <PetCard
          v-for="pet in pets"
          :key="pet.id"
          :pet="pet"
          @edit="handleEdit(pet)"
          @delete="handleDelete(pet)"
          @edit-age="handleEditAge(pet)"
        />

        <!-- 添加卡片 -->
        <button
          class="card border-2 border-dashed border-light-gray hover:border-primary flex flex-col items-center justify-center min-h-[300px] transition-colors group"
          @click="handleAdd"
        >
          <i class="fa-solid fa-plus text-4xl text-medium-gray group-hover:text-primary mb-4 transition-colors"></i>
          <span class="text-medium-gray group-hover:text-primary transition-colors">添加宠物</span>
        </button>
      </div>

      <!-- 空状态 -->
      <AppEmpty
        v-if="pets.length === 0"
        icon="fa-solid fa-paw"
        title="还没有宠物"
        description="点击添加您的第一只宠物"
        action-text="添加宠物"
        @action="handleAdd"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { storeToRefs } from 'pinia'
import { useRouter } from 'vue-router'
import PetCard from '@/components/pet/PetCard.vue'
import AppEmpty from '@/components/common/AppEmpty.vue'
import api from '@/api'
import { useUserStore } from '@/stores/modules/user'
import type { Pet } from '@/types/user'

const router = useRouter()
const userStore = useUserStore()
const { pets } = storeToRefs(userStore)
const deletingPetId = ref<string | null>(null)

function handleAdd() {
  router.push({ path: '/user', query: { petAction: 'create' } })
}

function handleEdit(pet: Pet) {
  router.push({ path: '/user', query: { petAction: 'edit', petId: String(pet.id) } })
}

async function handleDelete(pet: Pet) {
  if (deletingPetId.value) return
  if (!confirm(`确定删除“${pet.name || pet.breed || '这只宠物'}”吗？`)) return

  deletingPetId.value = pet.id
  try {
    const res: any = await api.delete(`/pets/${pet.id}`)
    if (res.code !== 200) {
      throw new Error(res.message || '删除宠物失败')
    }
    await userStore.fetchPets()
  } catch (error: any) {
    alert(error.message || error.response?.data?.message || '删除宠物失败')
  } finally {
    deletingPetId.value = null
  }
}

function handleEditAge(pet: Pet) {
  handleEdit(pet)
}

onMounted(async () => {
  try {
    await userStore.fetchPets()
  } catch (error) {
    console.error('加载宠物列表失败:', error)
    userStore.setPets([])
  }
})
</script>
