<template>
  <div class="info-page">
    <!-- 顶部导航栏 -->
    <header class="top-nav">
      <div class="nav-left" @click="goHome">{{ t('home') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-link" @click="goMenu">{{ t('customerMenu') }}</div>
      <div class="nav-sep">→</div>
      <div class="nav-current">{{ t('personalInfo') }}</div>
    </header>

    <div class="main-content">
      <!-- 左侧导航栏 -->
      <nav class="side-nav">
        <ul>
          <li class="active">{{ t('personalInfo') }}</li>
          <li @click="goFavorites">{{ t('favoriteMenus') }}</li>
          <li @click="goOrderHistory">{{ t('orderHistory') }}</li>
          <li @click="goMyMessages">{{ t('myMessages') }}</li>
        </ul>
      </nav>

      <!-- 右侧内容 -->
      <div class="content">
        <h2>👤 {{ t('personalInfo') }}</h2>

        <div class="account-info">
          <strong>{{ t('username') }}:</strong>
          <span class="readonly">{{ user.username }}</span>
        </div>

        <form class="info-form" @submit.prevent="updateInfo">
          <label>{{ t('realName') }}</label>
          <input v-model="user.realName" type="text" placeholder="请输入您的真实姓名" />

          <label>Email</label>
          <input v-model="user.email" type="email" placeholder="example@mail.com" />

          <label>{{ t('phone') }}</label>
          <input v-model="user.phone" type="text" placeholder="010-1234-5678" />

          <label>{{ t('address') }}</label>
          <input v-model="user.address" type="text" placeholder="서울특별시 ..." />

          <label>{{ t('birthday') }}</label>
          <input v-model="user.birthday" type="date" />

          <label>{{ t('password') }}</label>
          <input v-model="user.password" type="password" placeholder="********" />

          <button type="submit">{{ t('saveChanges') }}</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { getLoggedUser, isCustomer } from '@/utils/auth' // ✅ 统一体系

const { t } = useI18n()
const router = useRouter()

// ✅ 顾客信息
const user = ref({
  username: '',
  realName: '',
  email: '',
  phone: '',
  address: '',
  birthday: '',
  password: ''
})

// ✅ 加载用户信息
const loadUserInfo = async () => {
  try {
    const loggedUser = getLoggedUser()
    if (!loggedUser || !isCustomer()) {
      alert('⚠️ 请先登录顾客账号')
      router.push('/login')
      return
    }

    const res = await axios.get(`http://localhost:8080/api/users/${loggedUser.id}`)
    user.value = {
      username: res.data.username,
      realName: res.data.realName || '',
      email: res.data.email || '',
      phone: res.data.phone || '',
      address: res.data.address || '',
      birthday: res.data.birthday ? res.data.birthday.split('T')[0] : '',
      password: ''
    }
  } catch (err) {
    console.error('❌ 加载用户信息失败:', err)
    alert('无法加载个人信息，请稍后再试。')
  }
}

// ✅ 更新用户信息（PUT 请求）
const updateInfo = async () => {
  try {
    const loggedUser = getLoggedUser()
    if (!loggedUser || !isCustomer()) {
      alert('⚠️ 请先登录顾客账号')
      router.push('/login')
      return
    }

    const updatedData = {
      realName: user.value.realName,
      email: user.value.email,
      phone: user.value.phone,
      address: user.value.address,
      birthday: user.value.birthday,
      password: user.value.password
    }

    const res = await axios.put(
      `http://localhost:8080/api/users/${loggedUser.id}`,
      updatedData
    )

    alert(t('updateSuccess'))
    // ✅ 更新本地缓存（保持同步）
    localStorage.setItem('loggedInUser', JSON.stringify(res.data))
  } catch (err) {
    console.error('❌ 更新失败:', err)
    alert(t('updateFail'))
  }
}

// ✅ 页面导航
const goHome = () => router.push('/')
const goMenu = () => router.push('/customer/menu')
const goFavorites = () => router.push('/customer/favorites')
const goOrderHistory = () => router.push('/customer/orders')
const goMyMessages = () => router.push('/customer/messages')

onMounted(loadUserInfo)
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
.nav-link { font-weight: 500; color: #10b981; cursor: pointer; }
.nav-sep { color: #888; }
.nav-current { color: #444; font-weight: 600; }

.main-content { display: flex; gap: 20px; }

/* 左侧导航栏 */
.side-nav {
  width: 180px;
  background: #f9f9f9;
  border: 1px solid #e6e6e6;
  border-radius: 8px;
  padding: 12px;
}
.side-nav ul { list-style: none; padding: 0; }
.side-nav li {
  padding: 10px;
  margin-bottom: 6px;
  cursor: pointer;
  border-radius: 6px;
}
.side-nav li:hover, .side-nav .active {
  background: #10b981;
  color: white;
}

/* 右侧内容 */
.content {
  flex: 1;
  background: #fff;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #eee;
}

/* ✅ 账户名显示 */
.account-info { margin-bottom: 20px; font-size: 16px; }
.readonly {
  color: #555;
  background: #f5f5f5;
  padding: 4px 8px;
  border-radius: 6px;
  margin-left: 8px;
}

.info-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 320px;
}
.info-form input {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 6px;
}
.info-form button {
  background: #10b981;
  color: white;
  border: none;
  padding: 10px;
  border-radius: 6px;
  cursor: pointer;
}
.info-form button:hover { background: #059669; }
</style>
