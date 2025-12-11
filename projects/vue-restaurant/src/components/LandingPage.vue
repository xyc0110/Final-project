<template>
  <div class="landing-container">
    <img src="@/assets/logo.png" alt="Restaurant Logo" class="logo" />

    <!-- ✅ 语言切换按钮 -->
    <div class="language-switch">
      <div @click="toggleLangMenu">{{ $t('language') }}</div>
      <div v-if="showLangMenu" class="lang-menu">
        <div @click="changeLang('zh')">中文</div>
        <div @click="changeLang('ko')">한국어</div>
        <div @click="changeLang('en')">English</div>
      </div>
    </div>

    <!-- 欢迎语 -->
    <div class="welcome-text">{{ $t('welcome') }}</div>

    <h1>{{ $t('home') }}</h1>

    <div class="buttons">
      <router-link to="/login">
        <button class="btn-primary">{{ $t('customerLogin') }}</button>
      </router-link>
      <router-link to="/register">
        <button class="btn-secondary">{{ $t('register') }}</button>
      </router-link>

      <!-- ✅ 允许未登录直接进入餐厅选择页面 -->
      <router-link to="/restaurants">
        <button class="btn-restaurant">{{ $t('chooseRestaurant') }}</button>
      </router-link>
    </div>
  </div>
</template>

<script>
import { ref } from "vue";
import { useI18n } from "vue-i18n";

export default {
  name: "LandingPage",
  setup() {
    const { locale } = useI18n();
    const showLangMenu = ref(false);

    // ✅ 语言菜单切换
    const toggleLangMenu = () => {
      showLangMenu.value = !showLangMenu.value;
    };

    const changeLang = (lang) => {
      locale.value = lang;
      localStorage.setItem("lang", lang);
      showLangMenu.value = false;
    };

    return {
      showLangMenu,
      toggleLangMenu,
      changeLang,
    };
  },
};
</script>

<style scoped>
.landing-container {
  text-align: center;
  padding: 60px 20px;
  position: relative;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  background: linear-gradient(135deg, #f6d365, #fda085);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.logo {
  width: 220px;
  margin-bottom: 20px;
  border-radius: 15px;
  box-shadow: 0 5px 15px rgba(0,0,0,0.2);
}

/* 语言切换 */
.language-switch {
  position: absolute;
  top: 15px;
  right: 25px;
  cursor: pointer;
  font-size: 14px;
  background: rgba(255,255,255,0.9);
  padding: 8px 12px;
  border-radius: 8px;
  text-align: right;
  transition: 0.3s;
}
.language-switch:hover {
  background: rgba(255,255,255,1);
}

.lang-menu {
  position: absolute;
  right: 0;
  background: white;
  border: 1px solid #ccc;
  border-radius: 6px;
  margin-top: 4px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  z-index: 10;
}
.lang-menu div {
  padding: 10px 14px;
  cursor: pointer;
  transition: 0.2s;
}
.lang-menu div:hover { background: #f0f8ff; }

.welcome-text {
  font-size: 1.5rem;
  font-weight: 500;
  color: #fff;
  margin-bottom: 10px;
  text-shadow: 1px 1px 3px rgba(0,0,0,0.3);
}

h1 {
  font-size: 2.5rem;
  color: #fff;
  margin-bottom: 40px;
  text-shadow: 2px 2px 5px rgba(0,0,0,0.3);
}

.buttons {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  justify-content: center;
}

button {
  padding: 12px 25px;
  font-size: 16px;
  cursor: pointer;
  border-radius: 10px;
  border: none;
  transition: 0.3s;
}

/* 主按钮 */
.btn-primary {
  background: #6c5ce7;
  color: #fff;
}
.btn-primary:hover {
  background: #5a4bd8;
}

/* 次按钮 */
.btn-secondary {
  background: #00b894;
  color: #fff;
}
.btn-secondary:hover {
  background: #009a77;
}

/* ✅ 新增按钮样式 */
.btn-restaurant {
  background: #ff7675;
  color: #fff;
}
.btn-restaurant:hover {
  background: #e05656;
}
</style>
