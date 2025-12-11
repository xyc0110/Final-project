<template>
  <div class="login-container">
    <h2>{{ t('restaurantLogin') }}</h2>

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

    <!-- ❌ 已删除 “还没有账号？前往注册” -->

    <button @click="goBack" class="back-button">{{ t('backLogin') }}</button>
  </div>
</template>

<script setup>
import axios from "axios"
import { ref } from "vue"
import { useRouter } from "vue-router"
import { saveLoggedUser } from "@/utils/auth"
import { useI18n } from "vue-i18n"

const router = useRouter()
const { t } = useI18n()

const username = ref("")
const password = ref("")
const errorMessage = ref("")

const handleLogin = async () => {
  try {
    const res = await axios.post("http://localhost:8080/api/login", {
      username: username.value,
      password: password.value,
      role: "restaurant"
    })

    const userData = {
      id: res.data.id,
      username: res.data.username,
      role: res.data.role || "restaurant",
      token: res.data.token || ""
    }

    saveLoggedUser(userData)
    alert(`${t('restaurant')} ${t('loginSuccess')}`)
    router.push("/restaurant/menu")

  } catch (err) {
    errorMessage.value = t("loginError")
  }
}

const goBack = () => router.push("/login")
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
h2 {
  text-align: center;
  color: #1f2937;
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
.error {
  color: red;
  margin-top: 10px;
  text-align: center;
}
</style>
