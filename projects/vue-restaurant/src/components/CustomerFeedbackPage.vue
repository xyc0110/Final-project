<template>
  <div class="feedback-page">
    <!-- 顶部导航：餐厅后台视角 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current" @click="goMenu" style="cursor:pointer;">
        {{ t('menuManagement') }}
      </div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('myMessages') }}</div>
    </header>

    <main class="container">
      <h2>{{ t('myMessages') }}</h2>

      <div v-if="messages.length === 0" class="no-message">
        {{ t('noMessages') }}
      </div>

      <div class="message-list">
        <div v-for="msg in messages" :key="msg.id" class="message-item">
          <!-- ✅ 使用外键 user 显示顾客账号 -->
          <p>
            <strong>{{ msg.user?.username || '匿名用户' }}：</strong>
            {{ msg.content }}
          </p>
          <small>{{ formatTime(msg.createdAt) }}</small>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useI18n } from 'vue-i18n'
import { getLoggedUser, isRestaurant } from '@/utils/auth' // ✅ 统一登录体系

const { t } = useI18n()
const router = useRouter()
const messages = ref([])

// ✅ 当前登录餐厅
const user = getLoggedUser()
const restaurantId = user?.id || 0

// ✅ 角色检测
if (!restaurantId || !isRestaurant()) {
  alert('⚠️ 请先登录餐厅账号')
  router.push('/login')
}

// 顶部导航跳转 —— 餐厅后台
const goHome = () => router.push('/login') // 登录页视为首页
const goMenu = () => router.push('/restaurant/menu')

// ✅ 时间格式化
const formatTime = (timeStr) =>
  new Date(timeStr).toLocaleString('ko-KR', { hour12: false })

// ✅ 餐厅查看收到的顾客留言
const loadMessages = async () => {
  try {
    const res = await axios.get(
      `http://localhost:8080/api/feedback/restaurant/${restaurantId}`
    )
    messages.value = Array.isArray(res.data) ? res.data : []
  } catch (err) {
    console.error('❌ 加载留言失败:', err)
    alert('❌ 无法加载留言，请稍后再试。')
  }
}

onMounted(loadMessages)
</script>

<style scoped>
.top-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 12px 20px;
  border-bottom: 1px solid #e6e6e6;
}
.top-nav .nav-left,
.top-nav .nav-current {
  font-weight: 600;
  color: #007acc;
  cursor: pointer;
}
.top-nav .nav-sep {
  color: #888;
}

.container {
  max-width: 900px;
  margin: 20px auto;
  padding: 18px;
  background: white;
  border-radius: 8px;
}
.message-list {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.message-item {
  padding: 12px;
  background: #fafafa;
  border: 1px solid #ccc;
  border-radius: 6px;
}
.no-message {
  color: #888;
  font-style: italic;
  margin-top: 20px;
  text-align: center;
}
</style>
