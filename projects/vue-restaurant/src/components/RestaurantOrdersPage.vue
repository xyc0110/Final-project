<template>
  <div class="orders-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goMenu">{{ t('menuManagement') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">📊 {{ t('RevenueStatistics') }}</div>
    </header>

    <main class="orders-container">
      <!-- 🕒 当前订单 -->
      <section class="order-section">
        <h3>🕒 {{ t('ActiveOrders') }}</h3>

        <div v-if="activeOrders.length === 0" class="empty">No Active Orders</div>

        <div v-for="order in activeOrders" :key="order.id" class="order-card">
          <div class="order-header">
            <strong>🧍 {{ order.username }}</strong>
            <button class="btn-complete" @click="completeOrder(order)">
              {{ t('complete') }}
            </button>
          </div>

          <div class="order-meta">
            <small>🧾 {{ t('orderId') }} #{{ order.id }}</small> |
            <small>{{ t('orderTime') }}: {{ formatDate(order.orderTime) }}</small>
          </div>

          <div class="order-body">
            <ul>
              <li v-for="item in order.items" :key="item.id">
                {{ item.menu?.name || item.dishName }} × {{ item.quantity }} ({{ item.price }}₩)
              </li>
            </ul>
          </div>

          <div class="order-footer">
            <strong>{{ t('totalPrice') }}: {{ order.totalPrice }}₩</strong>
          </div>
        </div>
      </section>

      <!-- 已完成订单 -->
      <section class="order-section">
        <h3>✅ {{ t('CompletedOrders') }}</h3>

        <div v-if="completedOrders.length === 0" class="empty">No Completed Orders</div>

        <div v-for="order in completedOrders" :key="order.id" class="order-card done">
          <div class="order-header">
            <strong>🧍 {{ order.username }}</strong>
          </div>

          <div class="order-meta">
            <small>🧾 {{ t('orderId') }} #{{ order.id }}</small> |
            <small>{{ t('orderTime') }}: {{ formatDate(order.orderTime) }}</small>
          </div>

          <div class="order-body">
            <ul>
              <li v-for="item in order.items" :key="item.id">
                {{ item.menu?.name || item.dishName }} × {{ item.quantity }} ({{ item.price }}₩)
              </li>
            </ul>
          </div>

          <div class="order-footer">
            <strong>{{ t('totalPrice') }}: {{ order.totalPrice }}₩</strong>
          </div>
        </div>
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

const activeOrders = ref([])
const completedOrders = ref([])

const formatDate = (d) => {
  if (!d) return ''
  return new Date(d).toLocaleString('ko-KR', { hour12: false })
}

const loadOrders = async () => {
  const user = getLoggedUser()

  if (!user?.id || !isRestaurant()) {
    alert('⚠️ 请使用餐厅账号登录。')
    router.push('/login-restaurant')
    return
  }

  try {
    const res = await axios.get(`http://localhost:8080/api/orders/restaurant/${user.id}`)
    const all = Array.isArray(res.data) ? res.data : []
    activeOrders.value = all.filter((o) => !o.completed)
    completedOrders.value = all.filter((o) => o.completed)
  } catch (err) {
    console.error('❌ 加载订单失败:', err)
  }
}

const completeOrder = async (order) => {
  const user = getLoggedUser()
  if (!user?.id) return

  if (!confirm('确认完成此订单？')) return

  try {
    await axios.post(
      `http://localhost:8080/api/orders/${order.id}/restaurant/${user.id}/complete`
    )
    activeOrders.value = activeOrders.value.filter((o) => o.id !== order.id)
    completedOrders.value.push({ ...order, completed: true })
  } catch (err) {
    console.error('❌ 完成订单失败:', err)
  }
}

const goHome = () => router.push('/')
const goMenu = () => router.push('/restaurant/menu')

onMounted(loadOrders)
</script>

<style scoped>
.orders-page {
  min-height: 100vh;
  background: #f6f8fa;
}

/* 顶部导航栏 */
.top-nav {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 12px 20px;
  border-bottom: 1px solid #e6e6e6;
}
.nav-left,
.nav-link,
.nav-current {
  cursor: pointer;
}
.nav-left {
  font-weight: 600;
  color: #007acc;
}
.nav-link {
  color: #555;
}
.nav-link:hover {
  color: #007acc;
}
.nav-current {
  font-weight: 600;
}

/* 页面布局 */
.orders-container {
  display: flex;
  justify-content: space-between;
  padding: 20px;
  gap: 20px;
}
.order-section {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}
.order-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  margin-bottom: 12px;
  padding: 10px 14px;
  background: #fafafa;
}
.order-card.done {
  background: #f0fdf4;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-meta {
  font-size: 12px;
  color: #666;
  margin: 4px 0 6px 0;
}

/* 去掉小圆点！！！🔥 */
.order-body ul {
  list-style: none;
  padding-left: 0;
}

.order-body li {
  padding: 2px 0;
}

.order-footer {
  text-align: right;
  margin-top: 6px;
}
.order-footer strong {
  color: #15803d;
}

.btn-complete {
  background: #16a34a;
  color: white;
  border: none;
  border-radius: 6px;
  padding: 4px 8px;
  cursor: pointer;
}
.btn-complete:hover {
  background: #15803d;
}

.empty {
  text-align: center;
  color: #666;
  margin-top: 10px;
}
</style>
