<template>
  <div class="cart-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goMenu">{{ t('customerMenu') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('cart') }}</div>
    </header>

    <!-- ✅ 当前餐厅 -->
    <div v-if="currentRestaurant" class="current-restaurant">
      🍽 {{ t('currentRestaurant') }}:
      <strong>{{ currentRestaurant.username || currentRestaurant.name }}</strong>
    </div>

    <h2>🛒 {{ t('myCart') }}</h2>

    <div v-if="cart.length === 0" class="empty-cart">
      {{ t('cartEmpty') }}
    </div>

    <table v-else class="cart-table">
      <thead>
        <tr>
          <th>{{ t('dish') }}</th>
          <th>{{ t('unitPrice') }} (₩)</th>
          <th>{{ t('quantity') }}</th>
          <th>{{ t('subtotal') }} (₩)</th>
          <th>{{ t('action') }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="(item, index) in cart" :key="item.id">
          <td>{{ item.name }}</td>
          <td>{{ item.price }}</td>
          <td>
            <button @click="decreaseQty(index)">-</button>
            {{ item.quantity }}
            <button @click="increaseQty(index)">+</button>
          </td>
          <td>{{ item.price * item.quantity }}</td>
          <td>
            <button class="remove-btn" @click="removeItem(index)">
              {{ t('delete') }}
            </button>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="cart.length > 0" class="cart-summary">
      <p><strong>{{ t('totalPrice') }}: {{ totalPrice }} ₩</strong></p>
      <button class="checkout-btn" @click="checkout">{{ t('checkout') }}</button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import axios from 'axios'
import { getLoggedUser, isCustomer } from '@/utils/auth' // ✅ 统一登录体系

const { t } = useI18n()
const router = useRouter()

// ✅ 当前登录顾客（统一读取）
const user = getLoggedUser()
const userId = user?.id || 0

if (!userId || !isCustomer()) {
  alert('⚠️ 请先登录顾客账号')
  router.push('/login')
}

// ✅ 当前选择的餐厅
const currentRestaurant = ref(JSON.parse(localStorage.getItem('selectedRestaurant') || 'null'))
const restaurantId = parseInt(localStorage.getItem('selectedRestaurantId') || '0')

// ✅ 购物车数据
const cart = ref(JSON.parse(localStorage.getItem('cart') || '[]'))

// ✅ 检查餐厅一致性（防止混合菜品）
onMounted(() => {
  const cartRestaurantId = localStorage.getItem('cartRestaurantId')
  if (restaurantId && cartRestaurantId && restaurantId !== cartRestaurantId) {
    if (confirm('检测到您切换了餐厅，是否清空上次的购物车？')) {
      cart.value = []
      saveCart()
    }
  }
  localStorage.setItem('cartRestaurantId', restaurantId || '')
  cart.value.forEach(item => {
    if (!item.quantity) item.quantity = 1
  })
  saveCart()
})

// ✅ 保存购物车
const saveCart = () => {
  localStorage.setItem('cart', JSON.stringify(cart.value))
  localStorage.setItem('cartRestaurantId', restaurantId || '')
}

// ✅ 数量调节
const increaseQty = (index) => {
  cart.value[index].quantity++
  saveCart()
}

const decreaseQty = (index) => {
  if (cart.value[index].quantity > 1) {
    cart.value[index].quantity--
  } else {
    removeItem(index)
    return
  }
  saveCart()
}

// ✅ 删除菜品
const removeItem = (index) => {
  cart.value.splice(index, 1)
  saveCart()
}

// ✅ 总价计算
const totalPrice = computed(() =>
  cart.value.reduce((sum, item) => sum + item.price * item.quantity, 0)
)

// ✅ 结算下单（外键结构兼容版）
const checkout = async () => {
  if (cart.value.length === 0) return

  if (!restaurantId || !userId) {
    alert('⚠️ 请先登录并选择餐厅再下单。')
    router.push('/login')
    return
  }

  const orderData = {
    user: { id: userId },
    restaurant: { id: restaurantId },
    totalPrice: totalPrice.value,
    items: cart.value.map(item => ({
      menu: { id: item.id },
      quantity: item.quantity,
      price: item.price
    }))
  }

  try {
    const res = await axios.post('http://localhost:8080/api/orders', orderData, {
      headers: { 'Content-Type': 'application/json' }
    })
    console.log('✅ 下单成功:', res.data)
    alert(`✅ ${t('orderSuccess')} ${t('totalPrice')}: ${totalPrice.value} ₩`)
    cart.value = []
    saveCart()
    router.push('/customer/orders')
  } catch (err) {
    console.error('❌ 下单失败:', err.response?.data || err)
    alert('❌ 下单失败，请稍后再试。')
  }
}

// ✅ 页面跳转
const goHome = () => router.push('/')
const goMenu = () => router.push('/customer/menu')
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
.top-nav .nav-link {
  font-weight: 600;
  color: #007acc;
  cursor: pointer;
}
.top-nav .nav-sep { color: #888 }
.top-nav .nav-current { color: #444 }

.current-restaurant {
  background: #eef6f3;
  border-left: 4px solid #10b981;
  padding: 8px 10px;
  border-radius: 6px;
  margin: 15px auto;
  max-width: 900px;
  font-size: 16px;
}

.cart-page {
  max-width: 900px;
  margin: 20px auto;
}

.empty-cart {
  text-align: center;
  color: #888;
  margin-top: 30px;
}

.cart-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 15px;
}

.cart-table th, .cart-table td {
  border: 1px solid #ddd;
  padding: 8px;
  text-align: center;
}

.cart-table th {
  background-color: #f5f5f5;
}

.cart-table button {
  padding: 4px 8px;
  margin: 0 4px;
  border-radius: 4px;
  border: none;
  cursor: pointer;
}

.remove-btn {
  background-color: #ef4444;
  color: white;
}

.cart-summary {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkout-btn {
  padding: 10px 16px;
  background-color: #10b981;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}
</style>
