<template>
  <div class="pet-card">
    <!-- 图片区域 - 固定高度 180px -->
    <div class="pet-image-wrapper">
      <AppFallbackImage
        :src="imageSrc"
        :alt="pet.name || pet.breed"
        img-class="pet-image"
        fallback-class="pet-image-placeholder"
        icon-class="fa-solid fa-paw"
      />

      <!-- 默认宠物标签 - 右上角小徽章 -->
      <div
        v-if="pet.isDefault"
        class="default-badge"
      >
        <i class="fa-solid fa-star"></i>
        <span>默认</span>
      </div>
    </div>

    <!-- 信息区域 -->
    <div class="pet-info">
      <!-- 品种名 -->
      <h3 class="pet-name">
        {{ pet.name || pet.breed || '未命名宠物' }}
      </h3>

      <!-- 副信息：品种 · 年龄 -->
      <p class="pet-subtitle">
        {{ pet.breed || '未知品种' }}
        <template v-if="petAgeText">
          · {{ petAgeText }}
        </template>
        <template v-else>
          ·
          <span
            class="age-placeholder"
            @click="$emit('edit-age')"
          >
            年龄待完善
          </span>
        </template>
      </p>

      <!-- 元信息行 -->
      <div class="pet-meta">
        <!-- 更新时间 -->
        <div class="meta-item">
          <i class="fa-regular fa-clock"></i>
          <span>{{ formatTime(pet.updateTime || pet.updatedAt || pet.createTime || pet.createdAt) }}</span>
        </div>

        <!-- 宠物类型 -->
        <div class="meta-item">
          <i class="fa-solid fa-paw"></i>
          <span>{{ petTypeText }}</span>
        </div>
      </div>
    </div>

    <!-- 操作区域 - 底部固定 -->
    <div class="pet-actions">
      <!-- 编辑按钮 -->
      <button
        class="action-btn edit-btn"
        @click="$emit('edit')"
      >
        <i class="fa-solid fa-pen"></i>
        <span>编辑</span>
      </button>

      <!-- 分割线 -->
      <div class="action-divider"></div>

      <!-- 删除按钮 -->
      <button
        class="action-btn delete-btn"
        @click="$emit('delete')"
      >
        <i class="fa-solid fa-trash"></i>
        <span>删除</span>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import AppFallbackImage from '@/components/common/AppFallbackImage.vue'
import type { Pet as UserPet } from '@/types/user'

type PetCardPet = UserPet & {
  avatar?: string
  age?: number
  birthDate?: string
  type?: 'cat' | 'dog' | 'other'
  createdAt?: string
  updatedAt?: string
}

interface Props {
  pet: PetCardPet
}

const props = defineProps<Props>()

defineEmits<{
  edit: []
  delete: []
  'edit-age': []
}>()

const imageSrc = computed(() => props.pet.photo || props.pet.avatar || '')

const petSpecies = computed(() => props.pet.species || props.pet.type || 'other')

// 宠物类型文本
const petTypeText = computed(() => {
  const typeMap: Record<string, string> = {
    cat: '猫咪',
    dog: '狗狗',
    other: '其他宠物'
  }
  return typeMap[petSpecies.value] || '未知类型'
})

const petAgeText = computed(() => {
  if (Number(props.pet.ageMonths || 0) > 0) {
    return formatAgeMonths(Number(props.pet.ageMonths || 0))
  }

  if (props.pet.age !== undefined && props.pet.age !== null) {
    return formatAge(props.pet.age)
  }

  if (props.pet.birthDate) {
    return calculateAge(props.pet.birthDate)
  }

  return ''
})

// 格式化年龄
function formatAge(age: number): string {
  if (age < 1) {
    const months = Math.round(age * 12)
    return `${months}个月`
  }
  return `${Math.floor(age)}岁`
}

// 根据出生日期计算年龄
function calculateAge(birthDate: string): string {
  const birth = new Date(birthDate)
  const now = new Date()
  const diffTime = now.getTime() - birth.getTime()
  const diffYears = diffTime / (1000 * 60 * 60 * 24 * 365.25)

  return formatAge(diffYears)
}

function formatAgeMonths(ageMonths: number): string {
  if (ageMonths <= 0) return ''
  if (ageMonths < 12) {
    return `${ageMonths}个月`
  }

  const years = Math.floor(ageMonths / 12)
  const restMonths = ageMonths % 12
  return restMonths > 0 ? `${years}岁${restMonths}个月` : `${years}岁`
}

// 格式化时间
function formatTime(time?: string): string {
  if (!time) return '刚刚'

  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  // 小于1分钟
  if (diff < 60 * 1000) {
    return '刚刚'
  }
  // 小于1小时
  if (diff < 60 * 60 * 1000) {
    return `${Math.floor(diff / (60 * 1000))}分钟前`
  }
  // 小于24小时
  if (diff < 24 * 60 * 60 * 1000) {
    return `${Math.floor(diff / (60 * 60 * 1000))}小时前`
  }
  // 小于7天
  if (diff < 7 * 24 * 60 * 60 * 1000) {
    return `${Math.floor(diff / (24 * 60 * 60 * 1000))}天前`
  }

  // 返回日期
  return date.toLocaleDateString('zh-CN')
}
</script>

<style scoped>
/* 卡片容器 */
.pet-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(26, 26, 26, 0.08);
  overflow: hidden;
  transition: box-shadow 0.3s ease;
  display: flex;
  flex-direction: column;
}

.pet-card:hover {
  box-shadow: 0 16px 48px rgba(26, 26, 26, 0.12);
}

/* 图片区域 - 固定高度 */
.pet-image-wrapper {
  position: relative;
  width: 100%;
  height: 180px;
  min-width: 100%;
  min-height: 180px;
  background: #F5F5F5;
  overflow: hidden;
  flex-shrink: 0;
}

/* 宠物图片 */
.pet-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

/* 图片占位符 */
.pet-image-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F5F5F5;
}

.pet-image-placeholder i {
  font-size: 48px;
  color: #9A9A9A;
}

/* 默认标签 - 右上角 */
.default-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 10px;
  background: #FF6926;
  color: white;
  font-size: 12px;
  font-weight: 500;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(255, 58, 31, 0.3);
  z-index: 10;
}

.default-badge i {
  font-size: 10px;
}

/* 信息区域 */
.pet-info {
  padding: 16px;
  flex: 1;
}

/* 宠物名字 */
.pet-name {
  font-size: 20px;
  font-weight: bold;
  color: #1A1A1A;
  margin: 0 0 8px 0;
  line-height: 1.4;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* 副标题 */
.pet-subtitle {
  font-size: 16px;
  color: #4A4A4A;
  margin: 0 0 4px 0;
  line-height: 1.5;
}

/* 年龄待完善提示 */
.age-placeholder {
  color: #9A9A9A;
  cursor: pointer;
  transition: color 0.2s;
}

.age-placeholder:hover {
  color: #FF6926;
}

/* 元信息区域 */
.pet-meta {
  margin-top: 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #9A9A9A;
}

.meta-item i {
  font-size: 12px;
  width: 14px;
  text-align: center;
}

/* 操作区域 */
.pet-actions {
  display: flex;
  border-top: 1px solid #F5F5F5;
  flex-shrink: 0;
}

/* 操作按钮 */
.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 0;
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  color: #4A4A4A;
  transition: all 0.2s;
}

.action-btn i {
  font-size: 14px;
}

/* 编辑按钮悬停 */
.edit-btn:hover {
  color: #FF6926;
  background: #FFF0ED;
}

/* 删除按钮悬停 */
.delete-btn:hover {
  color: #DC2626;
  background: #FEF2F2;
}

/* 分割线 */
.action-divider {
  width: 1px;
  background: #F5F5F5;
}
</style>
