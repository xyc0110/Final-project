<template>
  <div class="restaurant-page">
    <!-- 顶部导航 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('menuManagement') }}</div>

      <!-- ✅ 右上角图标区域 -->
      <div class="nav-icons">
        <!-- 顾客留言 -->
        <div class="notification" @click="goFeedback" :title="t('viewFeedback')">🔔</div>
        <!-- 订单管理 -->
        <div class="order-icon" @click="goOrders" title="订单管理">📦</div>
        <!-- ✅ 新增：营业额统计 -->
        <div class="revenue-icon" @click="goRevenue" title="营业额统计">📊</div>
      </div>
    </header>

    <main class="container">
      <h2 class="title">🍽 {{ t('menuManagement') }}</h2>

      <!-- 新增菜品表单 -->
      <section class="add-section">
        <h3>{{ t('addNewMenu') }}</h3>
        <div class="form-row">
          <input v-model="newMenu.name" :placeholder="t('menuName')" />
          <input v-model="newMenu.category" :placeholder="t('menuCategory')" />
          <input v-model.number="newMenu.price" type="number" :placeholder="t('menuPrice')" />
          <input v-model="newMenu.flavor" :placeholder="t('menuFlavor')" />
          <input v-model="newMenu.ingredient" :placeholder="t('menuIngredient')" />
        </div>
        <div class="form-row">
          <input v-model="newMenu.description" :placeholder="t('menuDescription')" />
          <input type="file" @change="onFileChange" />
        </div>
        <div v-if="previewImage" class="preview">
          <img :src="previewImage" alt="Preview" />
        </div>
        <div class="form-actions">
          <button class="btn add" @click="addMenu">{{ t('add') }}</button>
          <button class="btn reset" @click="resetNew">{{ t('reset') }}</button>
        </div>
      </section>

      <!-- 菜品列表 -->
      <section class="list-section">
        <h3>{{ t('publishedMenus') }}（{{ menus.length }}）</h3>

        <table class="menu-table">
          <thead>
            <tr>
              <th>{{ t('menuName') }}</th>
              <th>{{ t('menuCategory') }}</th>
              <th>{{ t('menuPrice') }}</th>
              <th>{{ t('menuFlavor') }}</th>
              <th>{{ t('menuIngredient') }}</th>
              <th>{{ t('menuDescription') }}</th>
              <th>{{ t('action') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in menus" :key="item.id">
              <td>{{ item.name }}</td>
              <td>{{ item.category || '-' }}</td>
              <td>{{ item.price }} {{ t('currency') }}</td>
              <td>{{ item.flavor || '-' }}</td>
              <td>{{ item.ingredient || '-' }}</td>
              <td>{{ item.description || '-' }}</td>
              <td>
                <button class="btn delete" @click="deleteMenu(item.id)">{{ t('delete') }}</button>
              </td>
            </tr>

            <tr v-if="menus.length === 0">
              <td colspan="7" class="empty">{{ t('noMenus') }}</td>
            </tr>
          </tbody>
        </table>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getLoggedUser, isRestaurant } from '@/utils/auth'

const router = useRouter()
const { t } = useI18n()

const menus = ref([])
const imageFile = ref(null)
const previewImage = ref(null)

/* ✅ 获取当前登录餐厅账号 */
const user = getLoggedUser()
const restaurantId = user?.id || null

if (!restaurantId || !isRestaurant()) {
  alert('未检测到餐厅账号，请重新登录。')
  router.push('/login')
}

/* 表单初始化 */
const newMenu = ref({
  name: '',
  category: '',
  price: '',
  flavor: '',
  ingredient: '',
  description: '',
})

/* ✅ 加载菜单（基于外键 restaurant_id） */
const loadMenus = async () => {
  try {
    const res = await axios.get(`http://localhost:8080/api/menus/restaurant/${restaurantId}`)
    menus.value = Array.isArray(res.data) ? res.data : []
  } catch (err) {
    console.error(t('loadMenuError'), err)
    alert('加载菜单失败，请检查登录状态。')
  }
}

/* ✅ 图片选择预览 */
const onFileChange = (e) => {
  const file = e.target.files[0]
  if (file) {
    imageFile.value = file
    previewImage.value = URL.createObjectURL(file)
  }
}

/* ✅ 添加菜品（FormData + 外键） */
const addMenu = async () => {
  if (!newMenu.value.name || !newMenu.value.price) {
    alert(t('fillNameAndPrice'))
    return
  }

  try {
    const formData = new FormData()
    formData.append('name', newMenu.value.name)
    formData.append('category', newMenu.value.category)
    formData.append('price', Number(newMenu.value.price))
    formData.append('flavor', newMenu.value.flavor)
    formData.append('ingredient', newMenu.value.ingredient)
    formData.append('description', newMenu.value.description)
    formData.append('restaurantId', restaurantId)
    if (imageFile.value) formData.append('image', imageFile.value)

    await axios.post('http://localhost:8080/api/menus', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    })

    alert('✅ ' + t('add'))
    resetNew()
    await loadMenus()
  } catch (err) {
    console.error('❌ 添加失败:', err)
    alert(t('addMenuError'))
  }
}

/* ✅ 重置输入 */
const resetNew = () => {
  newMenu.value = {
    name: '',
    category: '',
    price: '',
    flavor: '',
    ingredient: '',
    description: '',
  }
  imageFile.value = null
  previewImage.value = null
}

/* ✅ 删除菜单（带外键验证） */
const deleteMenu = async (id) => {
  if (!confirm(t('confirmDeleteMenu'))) return
  try {
    await axios.delete(`http://localhost:8080/api/menus/${id}/restaurant/${restaurantId}`)
    await loadMenus()
  } catch (err) {
    console.error(t('deleteMenuError'), err)
    alert(t('deleteMenuError'))
  }
}

/* ✅ 顶部导航跳转 */
const goHome = () => router.push('/login')
const goFeedback = () => router.push('/restaurant/feedback')
const goOrders = () => router.push('/restaurant/orders')
/* ✅ 新增：营业额统计页面路由 */
const goRevenue = () => router.push('/restaurant/revenue')

onMounted(loadMenus)
</script>

<style scoped>
.restaurant-page {
  min-height: 100vh;
  background: #f6f8fa;
  color: #222;
}
.top-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 12px 20px;
  border-bottom: 1px solid #e6e6e6;
  position: relative;
}
.nav-left { font-weight: 600; color: #007acc; cursor: pointer; }
.nav-sep { color: #888; }
.nav-current { color: #444; }

/* ✅ 右上角图标通用样式，加上 revenue-icon */
.nav-icons {
  position: absolute;
  right: 20px;
  display: flex;
  gap: 10px;
  align-items: center;
}
.notification,
.order-icon,
.revenue-icon {
  font-size: 20px;
  cursor: pointer;
  color: #f59e0b;
  transition: 0.2s;
}
.notification:hover,
.order-icon:hover,
.revenue-icon:hover {
  color: #d97706;
  transform: scale(1.1);
}

.container {
  max-width: 1100px;
  margin: 20px auto;
  padding: 18px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 6px 18px rgba(32, 33, 36, 0.06);
}

.title {
  margin-bottom: 12px;
}

.add-section {
  margin-bottom: 24px;
}

.form-row {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 8px;
}
.form-row input {
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 6px;
  min-width: 150px;
}
.preview img {
  max-width: 160px;
  margin-top: 8px;
  border-radius: 6px;
}

.form-actions {
  margin-top: 8px;
  display: flex;
  gap: 8px;
}

.menu-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 8px;
  margin-top: 16px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.04);
}
.menu-table th,
.menu-table td {
  border: 1px solid #e5e7eb;
  padding: 10px 14px;
  background: #fff;
  text-align: left;
}
.menu-table th {
  background: #f9fafb;
  font-weight: 600;
}
.menu-table tr:hover {
  background: #f3f4f6;
}
.empty {
  text-align: center;
  color: #666;
  padding: 20px 0;
}

.btn {
  padding: 7px 10px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
}
.btn.add {
  background: #16a34a;
  color: white;
}
.btn.reset {
  background: #e5e7eb;
  color: #333;
}
.btn.delete {
  background: #ef4444;
  color: white;
}
</style>
