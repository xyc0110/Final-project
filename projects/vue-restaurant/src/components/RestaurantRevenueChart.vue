<template>
  <div class="orders-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goMenu">{{ t('menuManagement') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">📊 {{ t('RevenueStatistics') }}</div>

      <!-- ⭐ 右上角（月 / 周 / 日）选择框 -->
      <div class="revenue-mode-box" @click="toggleDropdown">
        {{ revenueModeLabel }} ▼
        <ul v-if="dropdownOpen" class="dropdown-menu">
          <li @click.stop="changeMode('month')">{{ t('MonthRevenue') }}</li>
          <li @click.stop="changeMode('week')">{{ t('WeekRevenue') }}</li>
          <li @click.stop="changeMode('day')">{{ t('DayRevenue') }}</li>
        </ul>
      </div>

      <!-- ⭐ 预测开关 -->
      <div
        v-if="revenueMode === 'day'"
        class="forecast-toggle"
        @click="toggleForecast"
      >
        {{ showForecast ? t('HideForecast') : t('ShowForecast7Days') }}
      </div>
    </header>

    <main class="revenue-container">
      <h2>📊 {{ revenueModeLabel }}</h2>

      <!-- 图表区域 -->
      <div class="chart-wrapper">
        <canvas id="revenueChart"></canvas>
      </div>

      <!-- 手动输入营业额 -->
      <div class="manual-input">
        <h3>📅 {{ t('ManualRevenueInput') }}</h3>
        <input type="date" v-model="inputDate" />
        <input type="number" v-model.number="inputAmount" :placeholder="t('AmountKRW')" />
        <button class="btn-add" @click="addManualRevenue">✔ {{ t('add') }}</button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import Chart from "chart.js/auto"
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getLoggedUser, isRestaurant } from '@/utils/auth'

const router = useRouter()
const { t } = useI18n()

/* 登录信息 */
const user = getLoggedUser()
const restaurantId = user?.id || null

if (!restaurantId || !isRestaurant()) {
  alert(t("RestaurantLoginRequired"))
  router.push("/login-restaurant")
}

/* 页面状态 */
const revenues = ref({})
const forecast = ref({})
const showForecast = ref(false)

const revenueMode = ref("day")  
const dropdownOpen = ref(false)
const inputDate = ref('')
const inputAmount = ref('')

/* 动态标题（月/周/日） */
const revenueModeLabel = computed(() => ({
  month: t('MonthRevenue'),
  week: t('WeekRevenue'),
  day: t('DayRevenue')
}[revenueMode.value]))

const toggleDropdown = () => dropdownOpen.value = !dropdownOpen.value
const toggleForecast = () => {
  showForecast.value = !showForecast.value
  drawChart()
}

/* 加载真实营业额 */
const loadRevenue = async () => {
  let url = ""

  if (revenueMode.value === "month") url = `/api/revenue/${restaurantId}/month`
  if (revenueMode.value === "week") url = `/api/revenue/${restaurantId}/week`
  if (revenueMode.value === "day") url = `/api/revenue/${restaurantId}/day`

  const res = await axios.get(`http://localhost:8080${url}`)
  revenues.value = res.data

  /* 最近7天 */
  if (revenueMode.value === "day") {
    const keys = Object.keys(revenues.value)
    if (keys.length > 7) {
      revenues.value = Object.fromEntries(
        keys.slice(-7).map(k => [k, revenues.value[k]])
      )
    }
  }

  /* 最近4周 */
  if (revenueMode.value === "week") {
    const keys = Object.keys(revenues.value)
    if (keys.length > 4) {
      revenues.value = Object.fromEntries(
        keys.slice(-4).map(k => [k, revenues.value[k]])
      )
    }
  }

  drawChart()
}

/* 加载预测数据（未来7天） */
const loadForecast = async () => {
  if (revenueMode.value !== "day") return

  const res = await axios.get(`http://localhost:8080/api/revenue/${restaurantId}/forecast/day`)
  forecast.value = res.data
}

/* 手动添加营业额 */
const addManualRevenue = async () => {
  if (!inputDate.value || !inputAmount.value) {
    alert(t("EnterDateAndAmount"))
    return
  }

  await axios.post(`http://localhost:8080/api/revenue/${restaurantId}`, {
    date: inputDate.value,
    amount: inputAmount.value
  })

  alert(t("AddRevenueSuccess"))
  inputAmount.value = ''
  await loadRevenue()
}

/* 图表绘制 */
let chart = null

const drawChart = () => {
  const ctx = document.getElementById("revenueChart")
  if (chart) chart.destroy()

  const labels = [...Object.keys(revenues.value)]

  const datasets = [
    {
      label: t("RealRevenue"),
      data: Object.values(revenues.value),
      backgroundColor: "#4ade80",
      type: "bar"
    }
  ]

  /* 加预测线 */
  if (revenueMode.value === "day" && showForecast.value) {
    labels.push(...Object.keys(forecast.value))

    datasets.push({
      label: t("Forecast7Days"),
      data: [
        ...new Array(Object.keys(revenues.value).length).fill(null),
        ...Object.values(forecast.value)
      ],
      borderColor: "#1d4ed8",
      backgroundColor: "transparent",
      borderWidth: 2,
      tension: 0.3,
      type: "line"
    })
  }

  chart = new Chart(ctx, {
    data: { labels, datasets }
  })
}

const changeMode = async (mode) => {
  revenueMode.value = mode
  dropdownOpen.value = false
  showForecast.value = false
  await loadRevenue()
  await loadForecast()
}

onMounted(async () => {
  await loadRevenue()
  await loadForecast()
})

/* 页面跳转 */
const goHome = () => router.push('/restaurant/menu')
const goMenu = () => router.push('/restaurant/menu')
</script>

<style scoped>
/* 整体背景 */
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

/* 月/周/日切换框 */
.revenue-mode-box {
  margin-left: auto;
  position: relative;
  padding: 6px 10px;
  background: #eef6ff;
  border: 1px solid #aacbe6;
  border-radius: 6px;
  cursor: pointer;
  color: #005fa3;
}

/* ⭐ 预测开关 */
.forecast-toggle {
  margin-left: 16px;
  padding: 6px 10px;
  background: #fde68a;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
}

/* 下拉菜单 */
.dropdown-menu {
  position: absolute;
  top: 36px;
  right: 0;
  background: white;
  border: 1px solid #ccc;
  border-radius: 6px;
  width: 140px;
  padding: 8px 0;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);

  list-style: none;
  margin: 0;
  padding-left: 0;
}

/* 容器 */
.revenue-container {
  max-width: 900px;
  margin: 20px auto;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

/* 输入框 */
.manual-input input {
  padding: 6px;
  border-radius: 6px;
  border: 1px solid #ccc;
  margin-right: 8px;
}

.btn-add {
  background: #16a34a;
  color: white;
  padding: 6px 10px;
  border-radius: 6px;
}
</style>
