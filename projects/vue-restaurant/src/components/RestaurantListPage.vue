<template>
  <div class="restaurant-list-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('chooseRestaurant') }}</div>
    </header>

    <main class="container">
      <h2>🏢 {{ t('chooseRestaurant') }}</h2>

      <!-- ✅ 当前选择的餐厅 -->
      <div v-if="currentRestaurant" class="current-restaurant">
        {{ t('currentRestaurant') }}: <strong>{{ currentRestaurant.username }}</strong>
      </div>

      <!-- 餐厅加载中 -->
      <div v-if="loading" class="loading">Loading...</div>

      <!-- 没有餐厅 -->
      <div v-else-if="restaurants.length === 0" class="no-data">
        {{ t('noRestaurants') }}
      </div>

      <!-- 餐厅列表 -->
      <div v-else class="restaurant-grid">
        <div
          v-for="r in restaurants"
          :key="r.id"
          class="restaurant-card"
          :class="{ disabled: currentRestaurant && currentRestaurant.id === r.id }"
          @click="handleRestaurantClick(r)"
        >
          <img
            v-if="r.imageUrl"
            :src="formatImageUrl(r.imageUrl)"
            alt="Restaurant Image"
            class="restaurant-image"
            @error="onImageError"
          />
          <div class="info">
            <h3>{{ r.username }}</h3>
            <p v-if="r.address">{{ r.address }}</p>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import axios from 'axios'

const router = useRouter()
const { t } = useI18n()

const restaurants = ref([])
const loading = ref(true)
const currentRestaurant = ref(JSON.parse(localStorage.getItem('selectedRestaurant') || 'null'))

// ✅ 格式化图片路径
const formatImageUrl = (url) => {
  if (!url) return '/default.png'
  return url.startsWith('http')
    ? url
    : `http://localhost:8080/${url.replace(/^\/?/, '')}`
}

// 图片错误时使用默认图
function onImageError(e) {
  e.target.src = '/default.png'
}

// ✅ 加载所有餐厅
const loadRestaurants = async () => {
  try {
    const res = await axios.get('http://localhost:8080/api/restaurants')
    restaurants.value = Array.isArray(res.data) ? res.data : []
  } catch (err) {
    console.error('加载餐厅失败:', err)
  } finally {
    loading.value = false
  }
}

// ✅ 点击餐厅卡片：只保存，不跳转
const handleRestaurantClick = (r) => {
  if (currentRestaurant.value && currentRestaurant.value.id === r.id) {
    alert(`${t('currentRestaurant') || '当前餐厅'}: ${r.username}`)
    return
  }

  const confirmSwitch = confirm(`${t('switchRestaurantConfirm') || '是否切换餐厅？'} (${r.username})`)
  if (confirmSwitch) {
    // 保存当前餐厅信息
    localStorage.setItem('selectedRestaurant', JSON.stringify(r))
    localStorage.setItem('selectedRestaurantId', r.id)
    currentRestaurant.value = r

    // ✅ 只提示，不跳转；登录后再进菜单页
    alert(`${t('currentRestaurant') || '当前餐厅'}: ${r.username}\n${t('pleaseLoginFirst') || '请先登录后使用此功能！'}`)
  }
}

// ✅ 返回首页
const goHome = () => router.push('/')

onMounted(loadRestaurants)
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
.nav-left { font-weight: 600; color: #007acc; cursor: pointer; }
.nav-sep { color: #888; }
.nav-current { color: #444; }

.container { padding: 20px; }

.current-restaurant {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #333;
}

.loading, .no-data {
  text-align: center;
  margin-top: 40px;
  font-size: 18px;
  color: #666;
}

.restaurant-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px; margin-top: 20px;
}

.restaurant-card {
  background: #fafafa; border: 1px solid #ddd; border-radius: 10px;
  padding: 10px; text-align: center; cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.restaurant-card:hover { transform: translateY(-4px); box-shadow: 0 2px 8px rgba(0,0,0,0.1); }
.restaurant-card.disabled { cursor: not-allowed; opacity: 0.6; box-shadow: none; transform: none; }
.restaurant-image {
  width: 100%; height: 130px; object-fit: cover; border-radius: 6px; margin-bottom: 8px;
}
.info h3 { margin: 6px 0; font-size: 18px; }
.info p { color: #777; font-size: 14px; }
</style>
