<template>
  <div class="menu-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goCustomerMenu">{{ t('customerMenu') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('myMessages') }}</div>
    </header>

    <div class="content">
      <h2>{{ t('myMessages') }}</h2>

      <!-- ✅ 当前选择餐厅 -->
      <div v-if="currentRestaurant" class="current-restaurant">
        🍽 {{ t('currentRestaurant') }}:
        <strong>{{ currentRestaurant.username || currentRestaurant.name }}</strong>
      </div>
      <p v-else class="no-restaurant">
        ⚠️ {{ t('pleaseSelectRestaurant') }}
      </p>

      <!-- 新增留言 -->
      <div class="new-message">
        <textarea
          v-model="newMessage"
          :placeholder="t('addMessagePlaceholder')"
          rows="4"
        ></textarea>
        <button @click="addMessage">{{ t('sendMessage') }}</button>
      </div>

      <!-- 所有留言 -->
      <h3 style="margin-top: 30px;">🗂 {{ t('allMyMessages') || '我的全部留言' }}</h3>
      <div v-if="messages.length === 0" class="no-message">{{ t('noMessages') }}</div>

      <div class="message-list">
        <div v-for="msg in messages" :key="msg.id" class="message-item">
          <p><strong>{{ msg.username }}：</strong>{{ msg.content }}</p>
          <small>{{ formatTime(msg.createdAt) }}</small>
          <p class="restaurant-tag">
            🏢 {{ t('restaurant') }}:
            {{ msg.restaurant?.username || ('ID=' + msg.restaurant?.id) || '未知餐厅' }}
          </p>
          <button class="delete-btn" @click="deleteMessage(msg.id)">{{ t('delete') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useI18n } from 'vue-i18n'
import { getLoggedUser } from '@/utils/auth'   // ✅ 新增导入

const router = useRouter()
const { t } = useI18n()

const messages = ref([])
const newMessage = ref('')

// ✅ 当前选中餐厅
const currentRestaurant = ref(JSON.parse(localStorage.getItem('selectedRestaurant') || 'null'))
const restaurantId =
  currentRestaurant.value?.id ||
  localStorage.getItem('selectedRestaurantId') ||
  null

// ✅ 获取登录顾客信息（新方式）
const { username, id: userId } = getLoggedUser()

if (!userId || !username) {
  alert(t('loginError'))
  router.push('/login')
}

// ✅ 顶部导航
const goHome = () => router.push('/')
const goCustomerMenu = () => router.push('/customer/menu')

// ✅ 时间格式化
const formatTime = (timeStr) => new Date(timeStr).toLocaleString('ko-KR', { hour12: false })

// ✅ 加载用户所有留言
const loadAllMessages = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/feedback/user/${username}`)
    messages.value = Array.isArray(res.data) ? res.data : []
  } catch (err) {
    console.error('❌ 加载留言失败:', err)
  }
}

// ✅ 添加留言（绑定当前餐厅）
const addMessage = async () => {
  if (!newMessage.value.trim()) return alert(t('messageEmpty'))
  if (!restaurantId) return alert(t('pleaseSelectRestaurant'))

  try {
    await axios.post('http://localhost:8080/api/feedback/add', {
      username,
      content: newMessage.value,
      restaurantId,
    })
    newMessage.value = ''
    await loadAllMessages()
  } catch (err) {
    console.error('❌ 添加留言失败:', err)
    alert('留言失败，请稍后再试。')
  }
}

// ✅ 删除留言
const deleteMessage = async (id) => {
  if (!confirm(t('confirmDeleteMessage'))) return
  try {
    await axios.delete(`http://localhost:8080/api/feedback/${id}/user/${username}`)
    messages.value = messages.value.filter((msg) => msg.id !== id)
  } catch (err) {
    console.error('❌ 删除留言失败:', err)
    alert('删除失败，请稍后再试。')
  }
}

onMounted(loadAllMessages)
</script>

<style scoped>
.top-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 12px 20px;
  border-bottom: 1px solid #e6e6e6;
  margin-bottom: 15px;
}
.nav-left {
  font-weight: 600;
  color: #007acc;
  cursor: pointer;
}
.nav-link {
  color: #10b981;
  cursor: pointer;
  font-weight: 500;
}
.nav-sep {
  color: #888;
}
.nav-current {
  color: #444;
  font-weight: 600;
}
.content {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}
.current-restaurant {
  background: #eef6f3;
  border-left: 4px solid #10b981;
  padding: 8px 10px;
  border-radius: 6px;
  margin-bottom: 10px;
  font-size: 16px;
}
.no-restaurant {
  color: #b91c1c;
  margin-bottom: 15px;
}
.new-message {
  margin-bottom: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.new-message textarea {
  width: 100%;
  border: 1px solid #ccc;
  border-radius: 6px;
  padding: 8px;
  resize: none;
}
.new-message button {
  align-self: flex-end;
  padding: 6px 12px;
  border: none;
  border-radius: 6px;
  background: #10b981;
  color: white;
  cursor: pointer;
}
.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.message-item {
  padding: 10px;
  background: #fafafa;
  border: 1px solid #ccc;
  border-radius: 6px;
  position: relative;
}
.message-item small {
  color: #888;
  display: block;
  margin-top: 4px;
}
.restaurant-tag {
  color: #0d9488;
  font-size: 14px;
  margin-top: 6px;
}
.delete-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  border: none;
  background: #f87171;
  color: white;
  padding: 2px 6px;
  border-radius: 4px;
  cursor: pointer;
}
.no-message {
  color: #888;
  font-style: italic;
  text-align: center;
  margin-top: 20px;
}
</style>
