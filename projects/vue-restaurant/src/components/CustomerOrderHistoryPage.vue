<template>
  <div class="order-history-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goMenu">{{ t('customerMenu') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('orderHistory') }}</div>
    </header>

    <h2>📜 {{ t('orderHistory') }}</h2>

    <div v-if="orders.length === 0" class="empty">
      {{ t('noOrders') }}
    </div>

    <div v-else class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card">
        <h3>🧾 {{ t('orderId') }} #{{ order.id }}</h3>
        <p>{{ t('orderTime') }}: {{ formatDate(order.orderTime) }}</p>

        <!-- ✅ 显示餐厅 -->
        <p class="restaurant-info">
          🍴 {{ t('fromRestaurant') }}:
          <strong>{{ order.restaurant?.username || '未知餐厅' }}</strong>
        </p>

        <p><strong>{{ t('totalPrice') }}: {{ order.totalPrice }} ₩</strong></p>

        <table class="items-table">
          <thead>
            <tr>
              <th>{{ t('dish') }}</th>
              <th>{{ t('unitPrice') }}</th>
              <th>{{ t('quantity') }}</th>
              <th>{{ t('subtotal') }}</th>
            </tr>
          </thead>
          <tbody>
            <!-- ✅ item.menu.name 获取菜名 -->
            <tr v-for="item in order.items" :key="item.id">
              <td>{{ item.menu?.name || '（无菜名）' }}</td>
              <td>{{ item.price }}</td>
              <td>{{ item.quantity }}</td>
              <td>{{ (item.price * item.quantity).toFixed(2) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getLoggedUser, isCustomer } from '@/utils/auth'   // ✅ 新增导入

const { t } = useI18n()
const router = useRouter()
const orders = ref([])

// ✅ 格式化时间
const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('ko-KR', { hour12: false })
}

// ✅ 页面挂载时加载订单
onMounted(async () => {
  const user = getLoggedUser()

  // 🔒 登录验证
  if (!user?.id || !isCustomer()) {
    alert('⚠️ 请先登录顾客账号')
    router.push('/login')
    return
  }

  try {
    // ✅ 通过 user_id 获取订单
    const res = await axios.get(`http://localhost:8080/api/orders/user/${user.id}`)
    orders.value = Array.isArray(res.data) ? res.data : []
  } catch (err) {
    console.error('❌ 获取订单失败:', err)
    alert(t('loadOrderError'))
  }
})

// ✅ 导航函数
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
.top-nav .nav-sep { color: #888; }
.top-nav .nav-current { color: #444; }

.order-history-page {
  max-width: 900px;
  margin: 20px auto;
  padding: 10px;
}

.empty {
  color: #888;
  text-align: center;
  margin-top: 30px;
}

.order-card {
  border: 1px solid #ddd;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 20px;
  background-color: #fafafa;
}

.order-card h3 {
  color: #10b981;
  margin-bottom: 8px;
}

.items-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 10px;
}

.items-table th, .items-table td {
  border: 1px solid #ddd;
  padding: 6px;
  text-align: center;
}

.items-table th {
  background-color: #f5f5f5;
}

/* ✅ 餐厅信息样式 */
.restaurant-info {
  color: #0d9488;
  font-size: 15px;
  margin-top: 4px;
  margin-bottom: 4px;
}
</style>
