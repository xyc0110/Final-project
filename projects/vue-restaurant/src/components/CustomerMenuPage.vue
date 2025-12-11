<template>
  <div class="menu-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('customerMenu') }}</div>
    </header>

    <div class="main-content">
      <!-- 左侧导航 -->
      <nav class="side-nav">
        <ul>
          <li @click="goPersonalInfo">{{ t('personalInfo') }}</li>
          <li @click="goFavorites">{{ t('favoriteMenus') }}</li>
          <li @click="goOrderHistory">{{ t('orderHistory') }}</li>
          <li @click="goMyMessages">{{ t('myMessages') }}</li>
        </ul>
      </nav>

      <!-- 右侧内容 -->
      <div class="content">
        <h2>{{ t('allMenus') }}</h2>

        <!-- 分类 + 推荐 -->
        <div class="category-nav">

          <!-- ⭐ 推荐菜单排第一 -->
          <button
            class="recommend-btn"
            :class="{ active: selectedCategory === 'recommend' }"
            @click="loadUserRecommendations"
          >
            {{ t('recommendMenu') }}
          </button>

          <!-- 全部 -->
          <button
            :class="{ active: selectedCategory === '' }"
            @click="filterByCategory('')"
          >
            {{ t('all') }}
          </button>

          <!-- 分类列表 -->
          <button
            v-for="cat in categories"
            :key="cat"
            :class="{ active: selectedCategory === cat }"
            @click="filterByCategory(cat)"
          >
            {{ cat }}
          </button>
        </div>

        <div v-if="menus.length === 0">{{ t('noMenus') }}</div>

        <!-- 菜品列表 -->
        <div class="menu-list">
          <div v-for="item in menus" :key="item.id" class="menu-item">
            <img
              v-if="item.imageUrl"
              :src="formatImageUrl(item.imageUrl)"
              class="dish-image"
              @error="onImageError"
            />
            <h3>{{ item.name }}</h3>
            <p>{{ item.description }}</p>
            <p><strong>{{ item.price }} ₩</strong></p>

            <div class="button-group">
              <button @click="addToCart(item)">{{ t('addToCart') }}</button>
              <button class="heart-btn" @click="toggleFavorite(item)">
                <span v-if="isFavorite(item.id)">❤️</span>
                <span v-else>🤍</span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- ⭐ Item-based 推荐弹窗 -->
    <div v-if="showRecommendPopup" class="popup-overlay" @click.self="closePopup">
      <div class="popup">
        <h3>🍟 {{ t('itemBasedRecommend') }}</h3>

        <div v-if="recommendations.length > 0" class="recommend-list">
          <div
            v-for="rec in recommendations"
            :key="rec.id"
            class="recommend-item"
          >
            <img
              v-if="rec.imageUrl"
              :src="formatImageUrl(rec.imageUrl)"
              class="recommend-image"
            />

            <div class="recommend-info">
              <strong>{{ rec.name }}</strong>
              <p>{{ rec.price }} ₩</p>
            </div>

            <!-- ⭐ 右下角加号 → ✔ -->
            <button
              class="add-btn"
              @click.stop="handleAddDirect(rec)"
            >
              {{ addedSet.has(rec.id) ? '✔' : '➕' }}
            </button>
          </div>
        </div>

        <div v-else>{{ t('noRecommendFound') }}</div>

        <button class="close-btn" @click="closePopup">{{ t('close') }}</button>
      </div>
    </div>

    <!-- 购物车悬浮按钮 -->
    <button class="floating-cart" @click="goToCart">🛒 {{ cartCount }}</button>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getLoggedUser, isCustomer } from '@/utils/auth'

const router = useRouter()
const { t } = useI18n()

/* ============================
   状态
============================ */
const menus = ref([])
const allMenus = ref([])
const categories = ref([])
const cart = ref(JSON.parse(localStorage.getItem('cart') || '[]'))

// ⭐ 默认选中推荐
const selectedCategory = ref('recommend')

// ⭐ 小加号变小勾 ✔
const addedSet = ref(new Set())

/* ============================
   当前用户 & 餐厅
============================ */
const storedRestaurant = localStorage.getItem('selectedRestaurant')
const currentRestaurant = ref(storedRestaurant ? JSON.parse(storedRestaurant) : null)
const restaurantId =
  currentRestaurant.value?.id || localStorage.getItem('selectedRestaurantId')

const user = getLoggedUser()
if (!user || !isCustomer()) {
  alert('⚠️ 请先登录顾客账号')
  router.push('/login')
}
const userId = user?.id || 0

if (!restaurantId) {
  alert('请先选择餐厅')
  router.push('/restaurants')
}

/* ============================
   图片处理
============================ */
const formatImageUrl = url =>
  !url
    ? '/default.png'
    : url.startsWith('http')
    ? url
    : `http://localhost:8080/${url.replace(/^\/?/, '')}`

const onImageError = e => (e.target.src = '/default.png')

/* ============================
   加载菜单
============================ */
const loadMenus = async () => {
  try {
    const res = await axios.get(
      `http://localhost:8080/api/menus/restaurant/${restaurantId}`
    )
    allMenus.value = Array.isArray(res.data) ? res.data : []
    menus.value = allMenus.value
    categories.value = [
      ...new Set(allMenus.value.map(m => m.category).filter(Boolean)),
    ]
  } catch (err) {
    console.error('❌ 加载菜单失败:', err)
  }
}

/* 分类过滤 */
const filterByCategory = cat => {
  selectedCategory.value = cat
  menus.value = cat
    ? allMenus.value.filter(m => m.category === cat)
    : allMenus.value
}

/* ============================
   收藏功能
============================ */
const favorites = ref([])

const loadFavorites = async () => {
  try {
    const res = await axios.get(
      `http://localhost:8080/api/favorites/${userId}/restaurant/${restaurantId}`
    )
    favorites.value = res.data.map(f => f.menu.id)
  } catch (err) {
    console.error('❌ 加载收藏失败:', err)
  }
}

const isFavorite = id => favorites.value.includes(id)

const toggleFavorite = async item => {
  try {
    if (isFavorite(item.id)) {
      await axios.delete(
        `http://localhost:8080/api/favorites/${userId}/${item.id}`
      )
      favorites.value = favorites.value.filter(i => i !== item.id)
    } else {
      await axios.post(
        `http://localhost:8080/api/favorites/${userId}/${item.id}`
      )
      favorites.value.push(item.id)
    }
  } catch (err) {
    console.error('❌ 收藏操作失败:', err)
  }
}

/* ============================
   Item-based 推荐
============================ */
const showRecommendPopup = ref(false)
const recommendations = ref([])

const loadItemRecommendations = async menuId => {
  try {
    const res = await axios.get(
      `http://localhost:8080/api/recommend/item/${menuId}`
    )
    recommendations.value = res.data
    if (recommendations.value.length > 0) showRecommendPopup.value = true
  } catch (err) {
    console.error('❌ Item-based 推荐失败:', err)
  }
}

const closePopup = () => {
  showRecommendPopup.value = false
  recommendations.value = []
  addedSet.value.clear() // 清空小勾
}

/* ⭐ 只加购物车，不触发推荐，并显示 ✔ */
const addToCartDirect = item => {
  const exist = cart.value.find(c => c.id === item.id)
  if (exist) exist.quantity++
  else cart.value.push({ ...item, quantity: 1 })

  localStorage.setItem('cart', JSON.stringify(cart.value))
}

const handleAddDirect = item => {
  addToCartDirect(item)
  addedSet.value.add(item.id)  // 小加号 → 小勾 ✔
}

/* ============================
   User-based 推荐
============================ */
const loadUserRecommendations = async () => {
  selectedCategory.value = 'recommend'

  try {
    const res = await axios.get(
      `http://localhost:8080/api/recommend/user/${userId}/restaurant/${restaurantId}`
    )

    const list = Array.isArray(res.data) ? res.data : []
    if (list.length === 0) {
      alert(t('noRecommendFound'))
      return
    }

    menus.value = list
  } catch (err) {
    console.error('❌ User-based 推荐失败', err)
  }
}

/* ============================
   加入购物车（主要页面）
============================ */
const addToCart = item => {
  const exist = cart.value.find(c => c.id === item.id)
  if (exist) exist.quantity++
  else cart.value.push({ ...item, quantity: 1 })

  localStorage.setItem('cart', JSON.stringify(cart.value))

  // 弹出 item-based 推荐
  loadItemRecommendations(item.id)
}

/* 购物车数量 */
const cartCount = computed(() =>
  cart.value.reduce((s, a) => s + a.quantity, 0)
)

/* 页面跳转 */
const goHome = () => router.push('/')
const goToCart = () => router.push('/customer/cart')
const goFavorites = () => router.push('/customer/favorites')
const goOrderHistory = () => router.push('/customer/orders')
const goMyMessages = () => router.push('/customer/messages')
const goPersonalInfo = () => router.push('/customer/info')

/* ============================
   页面加载 → 默认显示推荐
============================ */
onMounted(async () => {
  await loadMenus()
  await loadFavorites()
  await loadUserRecommendations()
})
</script>

<style scoped>
/* 你的样式我都保持，只有加号按钮用了 absolute */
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
.nav-sep { color: #888; }
.nav-current { color: #444; }

.main-content { display: flex; gap: 20px; }
.side-nav {
  width: 180px;
  background: #f9f9f9;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  padding: 12px;
}
.side-nav ul { list-style: none; padding: 0; margin: 0; }
.side-nav li {
  padding: 10px;
  margin-bottom: 6px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}
.side-nav li:hover { background: #10b981; color: white; }

.content { flex: 1; }
.category-nav {
  margin: 15px 0;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}
.category-nav button {
  padding: 6px 12px;
  border: 1px solid #ccc;
  border-radius: 6px;
  background: #f3f4f6;
  cursor: pointer;
}
.category-nav button.active {
  background: #10b981;
  color: white;
  border-color: #10b981;
}
.recommend-btn {
  font-weight: 600;
  background: #fef3c7;
}
.recommend-btn.active {
  background: #f59e0b;
  color: white;
  border-color: #f59e0b;
}

.menu-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}
.menu-item {
  border: 1px solid #ccc;
  border-radius: 8px;
  padding: 10px;
  width: 200px;
  text-align: center;
  background: #fafafa;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.menu-item:hover { transform: translateY(-4px); box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1); }
.dish-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  margin-bottom: 8px;
}
.button-group {
  display: flex;
  justify-content: center;
  gap: 6px;
  margin-top: 6px;
}
.heart-btn { border: none; background: none; font-size: 20px; cursor: pointer; }

.floating-cart {
  position: fixed;
  right: 20px;
  bottom: 20px;
  padding: 12px 16px;
  border-radius: 50%;
  background: #10b981;
  color: white;
  border: none;
  font-size: 18px;
  cursor: pointer;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  z-index: 1000;
}

/* ⭐ 推荐弹窗 */
.popup-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex; align-items: center; justify-content: center;
  z-index: 2000;
}
.popup {
  background: white; border-radius: 12px; padding: 20px;
  width: 400px; text-align: center;
}
.recommend-list {
  display: flex; flex-wrap: wrap; justify-content: center;
  gap: 12px; margin-top: 10px;
}
.recommend-item {
  position: relative;
  border: 1px solid #ddd;
  border-radius: 8px;
  width: 100px;
  padding: 6px;
  background: #f9fafb;
}
.recommend-image {
  width: 90px; height: 70px; object-fit: cover; border-radius: 6px;
}
.add-btn {
  position: absolute;
  right: 6px;
  bottom: 6px;
  background: transparent;
  font-size: 18px;
  border: none;
  cursor: pointer;
}
.close-btn {
  margin-top: 12px; padding: 8px 12px;
  background: #10b981; color: white; border: none;
  border-radius: 6px; cursor: pointer;
}
</style>
