<template>
  <div class="login-container">
    <h2>{{ t('customerLogin') }}</h2>

    <form @submit.prevent="handleLogin">
      <div>
        <label>{{ t('username') }}</label>
        <input type="text" v-model="username" required />
      </div>
      <div>
        <label>{{ t('password') }}</label>
        <input type="password" v-model="password" required />
      </div>

      <button type="submit">{{ t('login') }}</button>
    </form>

    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>

    <div class="switch-role">
      <p>
        {{ t('areRestaurant') }}
        <button @click="goRestaurantLogin">{{ t('restaurantLogin') }}</button>
      </p>
    </div>

    <button @click="goBack" class="back-button">{{ t('backHome') }}</button>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { saveLoggedUser } from '@/utils/auth'

const router = useRouter()
const { t } = useI18n()

const username = ref('')
const password = ref('')
const errorMessage = ref('')

const handleLogin = async () => {
  try {
    const res = await axios.post('http://localhost:8080/api/login', {
      username: username.value,
      password: password.value,
      role: 'customer'
    })

    const userData = {
      id: res.data.id,
      username: res.data.username,
      role: res.data.role || 'customer',
      token: res.data.token || ''
    }

    saveLoggedUser(userData)
    alert(`${t('customer')} ${t('loginSuccess')}`)

    const selected = JSON.parse(localStorage.getItem('selectedRestaurant') || 'null')
    if (selected && selected.id) {
      router.push('/customer/menu')
    } else {
      router.push('/restaurants')
    }
  } catch (err) {
    console.error('❌ 登录失败:', err)
    errorMessage.value = t('loginError')
  }
}

const goRestaurantLogin = () => router.push('/login-restaurant')
const goBack = () => router.push('/')
</script>

<style scoped>
.login-container {
  width: 320px;
  margin: 60px auto;
  text-align: left;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.login-container h2 {
  text-align: center;
  margin-bottom: 20px;
}

input {
  width: 100%;
  padding: 8px;
  margin: 6px 0 12px 0;
  border: 1px solid #ccc;
  border-radius: 5px;
}

button {
  width: 100%;
  padding: 8px;
  background-color: #10b981;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}
button:hover {
  background-color: #059669;
}

.back-button {
  margin-top: 12px;
  background-color: #ccc;
  color: black;
}

.switch-role {
  margin-top: 10px;
  text-align: center;
}
.switch-role button {
  width: auto;
  margin-left: 8px;
  background-color: #007acc;
}

.error {
  color: red;
  margin-top: 10px;
  text-align: center;
}
</style>
