<template>
  <section class="bg-[#FFF5EB] py-24">
    <div class="mx-auto mb-10 max-w-6xl px-4 text-center sm:px-6">
      <p class="text-sm font-black uppercase tracking-[0.35em] text-[#FF8A4D]">Pet Gallery</p>
      <h2 class="mt-4 text-4xl font-black text-gray-900 md:text-5xl" style="font-family: 'ZCOOL XiaoWei', serif;">毛孩子画廊</h2>
    </div>

    <div class="space-y-5 overflow-hidden">
      <div v-for="row in rows" :key="row.id" class="marquee-row" :class="row.directionClass">
        <div class="marquee-track">
          <div v-for="copyIndex in 2" :key="`${row.id}-${copyIndex}`" class="marquee-group" :aria-hidden="copyIndex === 2">
            <article v-for="pet in row.items" :key="`${row.id}-${copyIndex}-${pet.name}`" class="pet-card group">
              <div class="pet-card__image-wrap">
                <img :src="pet.image" :alt="pet.name" class="pet-card__image" loading="lazy" />
              </div>
              <div class="pet-card__meta">
                <span class="pet-card__type">{{ pet.type }}</span>
                <h3 class="pet-card__name">{{ pet.name }}</h3>
              </div>
            </article>
          </div>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
interface PetItem {
  name: string
  type: string
  image: string
}

interface PetRow {
  id: string
  directionClass: string
  items: PetItem[]
}

const rows: PetRow[] = [
  {
    id: 'row-1',
    directionClass: 'is-left',
    items: [
      { name: 'Milo', type: 'Golden Retriever', image: 'https://images.unsplash.com/photo-1517849845537-4d257902454a?auto=format&fit=crop&w=900&q=80' },
      { name: 'Luna', type: 'Scottish Fold', image: 'https://images.unsplash.com/photo-1519052537078-e6302a4968d4?auto=format&fit=crop&w=900&q=80' },
      { name: 'Coco', type: 'Corgi', image: 'https://images.unsplash.com/photo-1548199973-03cce0bbc87b?auto=format&fit=crop&w=900&q=80' },
      { name: 'Mochi', type: 'Ragdoll', image: 'https://images.unsplash.com/photo-1511044568932-338cba0ad803?auto=format&fit=crop&w=900&q=80' },
    ],
  },
  {
    id: 'row-2',
    directionClass: 'is-right',
    items: [
      { name: 'Buddy', type: 'Shiba Inu', image: 'https://images.unsplash.com/photo-1518717758536-85ae29035b6d?auto=format&fit=crop&w=900&q=80' },
      { name: 'Nana', type: 'British Shorthair', image: 'https://images.unsplash.com/photo-1495360010541-f48722b34f7d?auto=format&fit=crop&w=900&q=80' },
      { name: 'Rocky', type: 'French Bulldog', image: 'https://images.unsplash.com/photo-1561037404-61cd46aa615b?auto=format&fit=crop&w=900&q=80' },
      { name: 'Pudding', type: 'Orange Tabby', image: 'https://images.unsplash.com/photo-1574158622682-e40e69881006?auto=format&fit=crop&w=900&q=80' },
    ],
  },
  {
    id: 'row-3',
    directionClass: 'is-left',
    items: [
      { name: 'Oreo', type: 'Border Collie', image: 'https://images.unsplash.com/photo-1507146426996-ef05306b995a?auto=format&fit=crop&w=900&q=80' },
      { name: 'Tofu', type: 'Persian Cat', image: 'https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?auto=format&fit=crop&w=900&q=80' },
      { name: 'Biscuit', type: 'Beagle', image: 'https://images.unsplash.com/photo-1534361960057-19889db9621e?auto=format&fit=crop&w=900&q=80' },
      { name: 'Snow', type: 'Maine Coon', image: 'https://images.unsplash.com/photo-1513245543132-31f507417b26?auto=format&fit=crop&w=900&q=80' },
    ],
  },
]
</script>

<style scoped>
.marquee-row {
  overflow: hidden;
}

.marquee-track {
  display: flex;
  width: max-content;
  gap: 1.25rem;
}

.marquee-group {
  display: flex;
  gap: 1.25rem;
  flex-shrink: 0;
}

.is-left .marquee-track {
  animation: marquee-left 30s linear infinite;
}

.is-right .marquee-track {
  animation: marquee-right 30s linear infinite;
}

.marquee-row:hover .marquee-track {
  animation-play-state: paused;
}

.pet-card {
  width: 280px;
  overflow: hidden;
  border-radius: 28px;
  background: #ffffff;
  border: 1px solid rgba(255, 105, 38, 0.12);
  box-shadow: 0 18px 36px rgba(255, 168, 38, 0.14);
}

.pet-card__image-wrap {
  aspect-ratio: 1 / 1.15;
  overflow: hidden;
  background: #ffe7cf;
}

.pet-card__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.pet-card:hover .pet-card__image {
  transform: scale(1.05);
}

.pet-card__meta {
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  padding: 1rem 1.1rem 1.15rem;
}

.pet-card__type {
  color: #ff8a4d;
  font-size: 0.75rem;
  font-weight: 800;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.pet-card__name {
  color: #1a1a1a;
  font-size: 1.1rem;
  font-weight: 900;
}

@keyframes marquee-left {
  from {
    transform: translateX(0);
  }
  to {
    transform: translateX(calc(-50% - 0.625rem));
  }
}

@keyframes marquee-right {
  from {
    transform: translateX(calc(-50% - 0.625rem));
  }
  to {
    transform: translateX(0);
  }
}

@media (max-width: 768px) {
  .pet-card {
    width: 210px;
    border-radius: 22px;
  }

  .marquee-track,
  .marquee-group {
    gap: 0.85rem;
  }

  .is-left .marquee-track,
  .is-right .marquee-track {
    animation-duration: 22s;
  }
}
</style>
