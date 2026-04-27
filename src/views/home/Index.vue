<template>
  <div class="overflow-x-hidden bg-[#FFF9F0]">
    <section class="relative flex min-h-screen items-center justify-center overflow-hidden bg-[#FFA826] py-20">
      <div class="absolute left-[-5%] top-[-10%] h-[40%] w-[40%] rounded-full bg-white/12 blur-[100px]"></div>
      <div class="absolute bottom-[-10%] right-[-5%] h-[40%] w-[40%] rounded-full bg-[#FF8A4D]/20 blur-[100px]"></div>

      <div class="container relative z-10 mx-auto px-4 sm:px-6">
        <div class="grid items-center gap-12 lg:grid-cols-[1.1fr_0.9fr] lg:gap-16">
          <div>
            <div class="mb-8 inline-flex items-center gap-3 rounded-full border border-white/25 bg-white/18 px-6 py-2.5 shadow-xl backdrop-blur-xl animate-fade-in-down">
              <i class="fa-solid fa-sparkles text-yellow-200"></i>
              <span class="text-sm font-bold uppercase tracking-wider text-white">AI 驱动的宠物健康助手</span>
            </div>

            <h1 class="mb-8 font-black leading-[0.94] text-white animate-fade-in" style="font-family: 'ZCOOL XiaoWei', serif;">
              <span class="mb-3 block text-[42px] md:text-[72px] xl:text-[90px]">识别、问诊、记录</span>
              <span class="block text-[42px] md:text-[72px] xl:text-[90px]">宠物健康一步到位</span>
            </h1>

            <p class="mb-10 max-w-2xl text-xl font-medium leading-relaxed text-white/90 animate-fade-in-up md:text-2xl">
              3 秒识别品种，双模式 AI 问诊输出红黄绿灯建议，识别结果和健康记录自动沉淀到档案，遇到复杂情况还能一键发到社区求助。
            </p>

            <div class="animate-fade-in-up delay-200 flex flex-col items-start gap-5 sm:flex-row sm:items-center">
              <router-link
                to="/chat"
                class="group rounded-full bg-white px-10 py-5 text-lg font-black text-[#FF6926] shadow-2xl transition-all duration-300 hover:-translate-y-1 hover:shadow-white/20"
              >
                立即问诊
                <i class="fa-solid fa-arrow-right ml-2 transition-transform group-hover:translate-x-1"></i>
              </router-link>
              <router-link
                to="/recognition"
                class="rounded-full border-2 border-white/45 bg-transparent px-10 py-5 text-lg font-black text-white transition-all duration-300 hover:bg-white/10 hover:border-white"
              >
                先试试识别
              </router-link>
            </div>

            <div class="mt-10 flex flex-wrap gap-3 animate-fade-in-up delay-300">
              <span
                v-for="highlight in heroHighlights"
                :key="highlight"
                class="rounded-full border border-white/18 bg-white/14 px-4 py-2 text-sm font-bold text-white/90 backdrop-blur"
              >
                {{ highlight }}
              </span>
            </div>
          </div>

          <div class="animate-fade-in-up delay-300">
            <div class="rounded-[38px] border border-white/18 bg-white/14 p-4 shadow-[0_24px_70px_rgba(0,0,0,0.14)] backdrop-blur-xl">
              <div class="grid grid-cols-2 gap-4">
                <article
                  v-for="card in heroCards"
                  :key="card.title"
                  class="flex h-full flex-col overflow-hidden rounded-[28px] bg-white/95 text-gray-900 shadow-[0_16px_36px_rgba(0,0,0,0.08)] transition-transform duration-300 hover:-translate-y-1"
                >
                  <div class="aspect-[4/4.6] overflow-hidden" :class="card.imageWrapClass">
                    <img :src="card.image" :alt="card.title" class="h-full w-full object-cover" loading="lazy" />
                  </div>
                  <div class="flex flex-1 flex-col p-4 md:p-5">
                    <p class="text-xs font-black uppercase tracking-[0.28em] text-[#FF8A4D]">{{ card.kicker }}</p>
                    <h3 class="mt-2 text-xl font-black">{{ card.title }}</h3>
                    <p class="mt-2 text-sm leading-6 text-gray-500">{{ card.desc }}</p>
                  </div>
                </article>
              </div>
            </div>
          </div>
        </div>

        <div class="mx-auto mt-16 grid max-w-5xl gap-4 rounded-[32px] border border-white/18 bg-white/14 p-4 backdrop-blur md:grid-cols-3">
          <div v-for="stat in heroStats" :key="stat.label" class="rounded-[24px] bg-white/95 px-6 py-5 text-center text-gray-900 shadow-[0_12px_28px_rgba(0,0,0,0.08)]">
            <div class="text-4xl font-black text-[#FF6926] md:text-5xl">{{ stat.value }}</div>
            <div class="mt-2 text-xs font-black uppercase tracking-[0.24em] text-gray-400">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </section>

    <PetShowcaseMarquee />

    <section class="bg-[#FFF9F0] py-24">
      <div class="container mx-auto px-4 sm:px-6">
        <div class="mb-12 flex flex-col gap-4 md:flex-row md:items-end md:justify-between">
          <div>
            <p class="text-sm font-black uppercase tracking-[0.35em] text-[#FF8A4D]">Core Journey</p>
            <h2 class="mt-3 text-4xl font-black text-gray-900 md:text-5xl" style="font-family: 'ZCOOL XiaoWei', serif;">从拍照到照护的完整链路</h2>
          </div>
        </div>

        <div class="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
          <article
            v-for="theme in albumThemes"
            :key="theme.title"
            class="group overflow-hidden rounded-[30px] border border-[#FF6926]/10 bg-white shadow-[0_18px_40px_rgba(255,168,38,0.12)] transition-all duration-300 hover:-translate-y-2 hover:shadow-[0_24px_54px_rgba(255,168,38,0.18)]"
          >
            <div class="aspect-[4/4.6] overflow-hidden" :class="theme.imageWrapClass">
              <img :src="theme.image" :alt="theme.title" class="h-full w-full object-cover transition duration-500 group-hover:scale-105" loading="lazy" />
            </div>
            <div class="p-5">
              <div class="mb-3 inline-flex rounded-full px-3 py-1 text-xs font-black uppercase tracking-[0.22em]" :class="theme.badgeClass">
                {{ theme.badge }}
              </div>
              <h3 class="text-2xl font-black text-gray-900">{{ theme.title }}</h3>
              <p class="mt-3 text-sm leading-6 text-gray-500">{{ theme.desc }}</p>
            </div>
          </article>
        </div>
      </div>
    </section>

    <section class="bg-[#FFF5EB] py-24">
      <div class="container mx-auto px-4 sm:px-6">
        <div class="grid items-center gap-8 xl:grid-cols-[1.05fr_0.95fr]">
          <div class="rounded-[34px] bg-[#FF8A4D] p-8 text-white shadow-[0_24px_70px_rgba(255,105,38,0.18)] md:p-10">
            <p class="text-sm font-black uppercase tracking-[0.35em] text-white/70">How It Works</p>
            <h2 class="mt-4 text-4xl font-black md:text-5xl" style="font-family: 'ZCOOL XiaoWei', serif;">三步完成一次健康决策</h2>
            <p class="mt-5 max-w-2xl text-base font-medium leading-7 text-white/85 md:text-lg">
              这个产品的关键不是“看起来热闹”，而是帮宠物主更快从疑惑走到行动：先识别，再问诊，最后留档或求助。
            </p>

            <div class="mt-8 space-y-4">
              <div
                v-for="step in workflowSteps"
                :key="step.number"
                class="rounded-[26px] border border-white/14 bg-white/12 p-5 backdrop-blur-sm"
              >
                <div class="flex items-start gap-4">
                  <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl bg-white text-lg font-black text-[#FF6926]">
                    {{ step.number }}
                  </div>
                  <div>
                    <h3 class="text-xl font-black">{{ step.title }}</h3>
                    <p class="mt-2 text-sm leading-6 text-white/80">{{ step.desc }}</p>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="grid items-start gap-5 sm:grid-cols-2">
            <article
              v-for="story in storyCards"
              :key="story.title"
              class="overflow-hidden rounded-[30px] border border-[#FF6926]/10 bg-white shadow-[0_18px_40px_rgba(255,168,38,0.12)]"
              :class="story.className"
            >
              <div class="aspect-[4/4.5] overflow-hidden rounded-t-[30px] bg-[#FFE7CF]">
                <img :src="story.image" :alt="story.title" class="h-full w-full object-cover" loading="lazy" />
              </div>
              <div class="p-5">
                <p class="text-xs font-black uppercase tracking-[0.26em] text-[#FF8A4D]">{{ story.kicker }}</p>
                <h3 class="mt-2 text-2xl font-black text-gray-900">{{ story.title }}</h3>
                <p class="mt-3 text-sm leading-6 text-gray-500">{{ story.desc }}</p>
              </div>
            </article>
          </div>
        </div>
      </div>
    </section>

    <section class="relative overflow-hidden bg-[#FFF9F0] py-32">
      <div class="container relative z-10 mx-auto px-4 sm:px-6">
        <div class="mb-24 text-center">
          <p class="text-sm font-black uppercase tracking-[0.35em] text-[#FF8A4D]">Features</p>
          <h2 class="mb-6 mt-4 text-4xl font-black text-gray-900 md:text-5xl" style="font-family: 'ZCOOL XiaoWei', serif;">四大核心功能</h2>
          <div class="mx-auto mb-6 h-1.5 w-24 rounded-full bg-[#FF6926]"></div>
          <p class="text-xl font-medium text-gray-500">从识别到问诊，从社区到档案</p>
        </div>

        <div class="grid gap-8 md:grid-cols-2 lg:grid-cols-4">
          <div
            v-for="feature in features"
            :key="feature.title"
            class="group relative overflow-hidden rounded-[32px] border border-[#FF6926]/10 bg-white p-10 shadow-[0_16px_40px_rgba(255,168,38,0.14)] transition-all duration-500 hover:-translate-y-3 hover:border-[#FF6926]/25 hover:shadow-[0_22px_48px_rgba(255,168,38,0.2)]"
          >
            <div class="absolute -right-8 -top-8 h-32 w-32 rounded-full bg-[#FFF5EB] transition-transform duration-700 group-hover:scale-150"></div>

            <div :class="['relative z-10 mb-8 flex h-20 w-20 items-center justify-center rounded-2xl shadow-lg', feature.bg]">
              <i :class="[feature.icon, 'text-3xl text-white']"></i>
            </div>

            <h3 class="relative z-10 mb-4 text-2xl font-black text-gray-900">{{ feature.title }}</h3>
            <p class="relative z-10 mb-8 font-medium leading-relaxed text-gray-500">{{ feature.desc }}</p>

            <router-link :to="feature.link" class="inline-flex items-center gap-2 font-black text-[#FF6926] transition-all group-hover:gap-4">
              立即前往
              <i class="fa-solid fa-arrow-right transition-transform group-hover:-rotate-45"></i>
            </router-link>
          </div>
        </div>
      </div>
    </section>

    <section class="bg-[#FF6926] py-24 text-white">
      <div class="container mx-auto px-4 sm:px-6">
        <div class="grid items-center gap-8 rounded-[36px] border border-white/12 bg-white/10 p-8 backdrop-blur md:grid-cols-[1fr_auto] md:p-10">
          <div>
            <p class="text-sm font-black uppercase tracking-[0.35em] text-white/70">Ready</p>
            <h2 class="mt-4 text-4xl font-black md:text-5xl" style="font-family: 'ZCOOL XiaoWei', serif;">先识别，再决定下一步</h2>
            <p class="mt-4 max-w-2xl text-base font-medium leading-7 text-white/82 md:text-lg">
              如果你只是想知道品种，直接上传图片；如果已经出现异常表现，去问诊页拿结构化建议；如果想长期管理，就把结果存进宠物档案。
            </p>
          </div>
          <div class="flex flex-col gap-4 sm:flex-row md:flex-col">
            <router-link to="/recognition" class="rounded-full bg-white px-8 py-4 text-center text-base font-black text-[#FF6926] transition hover:-translate-y-0.5">
              上传一张照片
            </router-link>
            <router-link to="/community" class="rounded-full border border-white/30 px-8 py-4 text-center text-base font-black text-white transition hover:bg-white/10">
              去社区求助
            </router-link>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import PetShowcaseMarquee from '@/components/home/PetShowcaseMarquee.vue'

const heroHighlights = ['3 秒识别', '双模式问诊', '红黄绿灯建议', '识别档案', '社区求助']

const heroStats = [
  { value: '3 秒', label: '品种识别反馈' },
  { value: '2 模式', label: '问诊与闲聊' },
  { value: '1 站式', label: '记录到求助闭环' },
]

const heroCards = [
  {
    kicker: 'Recognition',
    title: '品种识别',
    desc: '上传照片后快速返回品种、置信度和基础描述。',
    image: 'https://images.unsplash.com/photo-1543852786-1cf6624b9987?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#FFE7CF]',
  },
  {
    kicker: 'Consultation',
    title: 'AI 问诊',
    desc: '支持问诊与闲聊双模式，先判断情况再决定是否就医。',
    image: 'https://images.unsplash.com/photo-1583337130417-3346a1be7dee?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#F7D5B1]',
  },
  {
    kicker: 'Archive',
    title: '宠物档案',
    desc: '把识别结果和问诊建议存进档案，后续查看更方便。',
    image: 'https://images.unsplash.com/photo-1576201836106-db1758fd1c97?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#FFEAD6]',
  },
  {
    kicker: 'Community',
    title: '社区互助',
    desc: '健康求助可以带着上下文发帖，减少重复描述。',
    image: 'https://images.unsplash.com/photo-1518020382113-a7e8fc38eac9?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#FFD9B8]',
  },
]

const albumThemes = [
  {
    badge: 'Recognize',
    title: '拍照识别',
    desc: '适合先确认品种、补充基础知识，也能为后续问诊提供上下文。',
    image: 'https://images.unsplash.com/photo-1517849845537-4d257902454a?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#FFE7CF]',
    badgeClass: 'bg-[#FFF5EB] text-[#FF8A4D]',
  },
  {
    badge: 'Consult',
    title: '智能问诊',
    desc: '对症状做结构化分析，给出可能原因、居家护理和是否建议就医。',
    image: 'https://images.unsplash.com/photo-1537151625747-768eb6cf92b2?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#DCEEFF]',
    badgeClass: 'bg-[#EEF6FF] text-[#4F8EF7]',
  },
  {
    badge: 'Archive',
    title: '健康档案',
    desc: '把识别历史、问诊建议和成长记录沉淀下来，形成长期管理视图。',
    image: 'https://images.unsplash.com/photo-1592194996308-7b43878e84a6?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#F4E3FF]',
    badgeClass: 'bg-[#F6EEFF] text-[#9B6BFF]',
  },
  {
    badge: 'Support',
    title: '社区求助',
    desc: '复杂问题可以一键同步到社区，让更多真实宠友参与判断和补充经验。',
    image: 'https://images.unsplash.com/photo-1450778869180-41d0601e046e?auto=format&fit=crop&w=1200&q=80',
    imageWrapClass: 'bg-[#FFE6C7]',
    badgeClass: 'bg-[#FFF1E2] text-[#FF6926]',
  },
]

const workflowSteps = [
  {
    number: '01',
    title: '先拍照识别，快速确认基础信息',
    desc: '先知道大概是什么品种，能让后面的问诊、搜索和交流都更聚焦。',
  },
  {
    number: '02',
    title: '进入 AI 问诊，获取结构化建议',
    desc: '系统按问诊模式输出可能原因、护理建议和红黄绿灯等级，减少盲目判断。',
  },
  {
    number: '03',
    title: '保存档案或发社区求助',
    desc: '结果可以直接进档案，也可以带着上下文发帖，让求助内容更完整。',
  },
]

const storyCards = [
  {
    kicker: 'Medical Mode',
    title: '问诊模式',
    desc: '更适合出现呕吐、食欲下降、精神差等具体症状时使用。',
    image: 'https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=1200&q=80',
    className: 'sm:translate-y-8',
  },
  {
    kicker: 'Help Post',
    title: '健康求助帖',
    desc: '把问诊结论带去社区，能减少描述成本，也更容易得到有效反馈。',
    image: 'https://images.unsplash.com/photo-1511044568932-338cba0ad803?auto=format&fit=crop&w=1200&q=80',
    className: '',
  },
]

const features = [
  {
    icon: 'fa-solid fa-camera',
    title: '宠物识别',
    desc: '拍照上传，3 秒内精准识别宠物品种，并给出清晰可读的品种信息。',
    bg: 'bg-[#4F8EF7]',
    link: '/recognition'
  },
  {
    icon: 'fa-solid fa-user-doctor',
    title: '智能问诊',
    desc: '全天候 AI 宠物医生，支持问诊与闲聊双模式，帮助你更快判断情况。',
    bg: 'bg-[#FF7A45]',
    link: '/chat'
  },
  {
    icon: 'fa-solid fa-comments',
    title: '宠友社区',
    desc: '在社区发帖交流，分享养宠经验，也能直接获取真实的照护建议。',
    bg: 'bg-[#34B36B]',
    link: '/community'
  },
  {
    icon: 'fa-solid fa-id-card',
    title: '健康档案',
    desc: '建立云端宠物档案，记录识别历史、问诊建议和成长记录。',
    bg: 'bg-[#9B6BFF]',
    link: '/user'
  },
]
</script>

<style scoped>
.animate-fade-in-down {
  animation: fadeInDown 0.8s ease-out;
}

.animate-fade-in-up {
  animation: fadeInUp 0.8s ease-out;
}

.animate-fade-in {
  animation: fadeIn 1s ease-out;
}

.delay-200 {
  animation-delay: 0.2s;
}

.delay-300 {
  animation-delay: 0.4s;
}

@keyframes fadeInDown {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
</style>
