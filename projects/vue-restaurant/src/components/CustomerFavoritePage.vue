<template>
  <div class="favorite-page">
    <!-- 顶部导航 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goMenu">{{ t('customerMenu') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('favoriteMenus') }}</div>
    </header>

    <h2>❤️ {{ t('favoriteMenus') }}</h2>

    <!-- 当前餐厅显示 -->
    <p v-if="currentRestaurant" class="current-restaurant">
      🍴 {{ t('currentRestaurant') }}:
      <strong>{{ currentRestaurant.username || currentRestaurant.name }}</strong>
    </p>
    <p v-else class="no-restaurant">
      ⚠️ {{ t('pleaseSelectRestaurant') }}
    </p>

    <!-- 空收藏提示 -->
    <div v-if="favorites.length === 0" class="empty">
      {{ t('noFavorites') }}
    </div>

    <!-- 收藏列表 -->
    <div class="menu-list">
      <div v-for="fav in favorites" :key="fav.menu.id" class="menu-item">
        <img :src="formatImageUrl(fav.menu.imageUrl)" class="dish-image" />
        <h3>{{ fav.menu.name }}</h3>
        <p>{{ fav.menu.description }}</p>
        <p><strong>{{ fav.menu.price }} ₩</strong></p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import axios from 'axios'
import { getLoggedUser, isCustomer } from '@/utils/auth' // ✅ 统一登录体系

const { t } = useI18n()
const router = useRouter()

// ✅ 当前登录顾客
const user = getLoggedUser()
const userId = user?.id || 0

if (!userId || !isCustomer()) {
  alert('⚠️ 请先登录顾客账号')
  router.push('/login')
}

// ✅ 当前餐厅信息
const stored = localStorage.getItem('selectedRestaurant')
const currentRestaurant = ref(stored ? JSON.parse(stored) : null)
const restaurantId =
  currentRestaurant.value?.id || localStorage.getItem('selectedRestaurantId')

// ✅ 收藏列表
const favorites = ref([])

// ✅ 从后端加载收藏（基于 user_id + restaurant_id 外键）
const loadFavorites = async () => {
  if (!userId || !restaurantId) {
    favorites.value = []
    return
  }

  try {
    const res = await axios.get(
      `http://localhost:8080/api/favorites/${userId}/restaurant/${restaurantId}`
    )
    favorites.value = Array.isArray(res.data) ? res.data : []
  } catch (err) {
    console.error('❌ 加载收藏失败:', err)
    favorites.value = []
  }
}

// ✅ 图片路径格式化
const formatImageUrl = (url) => {
  if (!url) return '/default.png'
  return url.startsWith('http')
    ? url
    : `http://localhost:8080/${url.replace(/^\/?/, '')}`
}

// ✅ 页面跳转
const goHome = () => router.push('/')
const goMenu = () => {
  if (restaurantId) router.push('/customer/menu')
  else alert(t('pleaseSelectRestaurant'))
}

// 🚀 页面加载时执行
onMounted(loadFavorites)
</script>

<style scoped>
.favorite-page {
  padding: 20px;
}

/* 顶部导航样式 */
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

/* 当前餐厅提示 */
.current-restaurant {
  color: #555;
  margin-bottom: 15px;
}
.no-restaurant {
  color: #b91c1c;
  margin-bottom: 15px;
}

/* 菜品卡片 */
.menu-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}
.menu-item {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 10px;
  width: 200px;
  text-align: center;
  background: #fafafa;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.menu-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}
.dish-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 8px;
}
.empty {
  color: #888;
  margin-top: 20px;
  text-align: center;
}
</style>
