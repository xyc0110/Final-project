<template>
  <div class="register-container">
    <h2>{{ t('restaurantRegister') }}</h2>

    <form @submit.prevent="handleRegister">
      <div>
        <label>{{ t('username') }}</label>
        <input type="text" v-model="username" required />
      </div>

      <div>
        <label>{{ t('password') }}</label>
        <input type="password" v-model="password" required />
      </div>

      <button type="submit">{{ t('register') }}</button>
    </form>

    <p v-if="successMessage" class="success">{{ successMessage }}</p>
    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>

    <!-- ⭐ 已修改：返回首页按钮 -->
    <button @click="goBack" class="back-button">
      {{ t('backHome') }}
    </button>
  </div>
</template>

<script setup>
import axios from "axios"
import { ref } from "vue"
import { useI18n } from "vue-i18n"
import { useRouter } from "vue-router"

const router = useRouter()
const { t } = useI18n()

const username = ref("")
const password = ref("")
const successMessage = ref("")
const errorMessage = ref("")

const handleRegister = async () => {
  try {
    await axios.post("http://localhost:8080/api/register", {
      username: username.value,
      password: password.value,
      role: "restaurant"
    })

    successMessage.value = t("registerSuccess")
    errorMessage.value = ""
  } catch (err) {
    errorMessage.value = t("registerFail")
    successMessage.value = ""
  }
}

const goBack = () => {
  router.push("/")   // ⭐ 返回首页
}
</script>

<style scoped>
.register-container {
  width: 320px;
  margin: 60px auto;
  text-align: left;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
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

.success {
  color: green;
  margin-top: 10px;
  text-align: center;
}

.error {
  color: red;
  margin-top: 10px;
  text-align: center;
}
</style>
