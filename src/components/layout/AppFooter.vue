<template>
  <footer class="bg-[#1A1A1A] text-white py-16 hidden md:block">
    <div class="max-w-7xl mx-auto px-4 sm:px-6">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-12 mb-12">
        <!-- Brand -->
        <div class="col-span-1 md:col-span-1">
          <div class="flex items-center gap-2 mb-6">
            <img src="/logo.png" class="w-10 h-10 object-contain" alt="logo" />
            <span class="text-2xl font-black tracking-tighter" style="font-family: 'ZCOOL XiaoWei', sans-serif;">宠心</span>
          </div>
          <p class="text-gray-400 text-sm leading-relaxed">
            AI 驱动的宠物健康助手，拍照识别品种，智能问诊，连接十万宠友。让每一只毛孩子都能得到最好的照顾。
          </p>
        </div>

        <!-- Links -->
        <div>
          <h4 class="text-lg font-bold mb-6">功能</h4>
          <ul class="space-y-4 text-gray-400 text-sm">
            <li><router-link to="/recognition" class="hover:text-primary transition-colors">宠物识别</router-link></li>
            <li><router-link to="/chat" class="hover:text-primary transition-colors">智能问诊</router-link></li>
            <li><router-link to="/community" class="hover:text-primary transition-colors">宠友社区</router-link></li>
            <li><router-link to="/user" class="hover:text-primary transition-colors">健康档案</router-link></li>
          </ul>
        </div>

        <div>
          <h4 class="text-lg font-bold mb-6">关于</h4>
          <ul class="space-y-4 text-gray-400 text-sm">
            <li><a href="#" class="hover:text-primary transition-colors">关于我们</a></li>
            <li><a href="#" class="hover:text-primary transition-colors">用户协议</a></li>
            <li><a href="#" class="hover:text-primary transition-colors">隐私政策</a></li>
            <li><a href="#" class="hover:text-primary transition-colors">免责声明</a></li>
          </ul>
        </div>

        <div>
          <h4 class="text-lg font-bold mb-6">联系我们</h4>
          <ul class="space-y-4 text-gray-400 text-sm">
            <li class="flex items-center gap-2">
              <i class="fas fa-envelope text-primary"></i>
              <span>support@petmind.com</span>
            </li>
            <li class="flex items-center gap-2">
              <i class="fas fa-phone text-primary"></i>
              <span>400-123-4567</span>
            </li>
            <li class="flex items-center gap-4 mt-6">
              <a href="#" class="w-10 h-10 rounded-full bg-white/5 flex items-center justify-center hover:bg-primary transition-all">
                <i class="fab fa-weixin"></i>
              </a>
              <a href="#" class="w-10 h-10 rounded-full bg-white/5 flex items-center justify-center hover:bg-primary transition-all">
                <i class="fab fa-weibo"></i>
              </a>
            </li>
          </ul>
        </div>
      </div>

      <div class="pt-8 border-t border-white/5 flex flex-col md:flex-row items-center justify-between gap-4">
        <div class="text-gray-500 text-xs">
          © 2026 PetMind·宠心. All rights reserved.
        </div>
        <div class="flex items-center gap-6 text-gray-500 text-xs">
          <span>京ICP备12345678号-1</span>
          <span class="flex items-center gap-1">
            <i class="fas fa-shield-halved"></i>
            京公网安备 11010502030000号
          </span>
        </div>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.text-primary {
  color: #FF6926;
}

.bg-primary {
  background-color: #FF6926;
}

.hover\:bg-primary:hover {
  background-color: #FF6926;
}
</style>

