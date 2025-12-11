import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import i18n from "./i18n"; // ✅ 引入多语言配置

createApp(App)
  .use(router)
  .use(i18n) // ✅ 挂载 i18n
  .mount("#app");
