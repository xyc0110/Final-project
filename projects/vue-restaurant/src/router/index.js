import { createRouter, createWebHistory } from "vue-router";

// ✅ 公共与登录注册页面
import LandingPage from "@/components/LandingPage.vue";
import LoginPage from "@/components/LoginPage.vue";
import RegisterPage from "@/components/RegisterPage.vue";
import LoginRestaurantPage from "@/components/LoginRestaurantPage.vue";
import RegisterRestaurantPage from "@/components/RegisterRestaurantPage.vue";

// ✅ 顾客端页面
import CustomerMenuPage from "@/components/CustomerMenuPage.vue";
import CustomerCartPage from "@/components/CustomerCartPage.vue";
import MyMessagesPage from "@/components/MyMessagesPage.vue";
import CustomerFeedbackPage from "@/components/CustomerFeedbackPage.vue";
import CustomerFavoritePage from "@/components/CustomerFavoritePage.vue";
import CustomerOrderHistoryPage from "@/components/CustomerOrderHistoryPage.vue";
import CustomerInfoPage from "@/components/CustomerInfoPage.vue";

// ✅ 餐厅端页面
import RestaurantMenuPage from "@/components/RestaurantMenuPage.vue";
import RestaurantOrdersPage from "@/components/RestaurantOrdersPage.vue"; 

// ✅ 新增：营业额统计页面（你需要创建）
import RestaurantRevenueChart from "@/components/RestaurantRevenueChart.vue";

// ✅ 餐厅列表（顾客使用）
import RestaurantListPage from "@/components/RestaurantListPage.vue";

const routes = [
  // 🏠 首页
  {
    path: "/",
    name: "LandingPage",
    component: LandingPage,
  },

  // 👤 顾客登录注册
  {
    path: "/login",
    name: "LoginPage",
    component: LoginPage,
  },
  {
    path: "/register",
    name: "RegisterPage",
    component: RegisterPage,
  },

  // 🍽 餐厅登录注册
  {
    path: "/login-restaurant",
    name: "LoginRestaurantPage",
    component: LoginRestaurantPage,
  },
  {
    path: "/register-restaurant",
    name: "RegisterRestaurantPage",
    component: RegisterRestaurantPage,
  },

  // 🍔 顾客端页面
  {
    path: "/customer/menu",
    name: "CustomerMenuPage",
    component: CustomerMenuPage,
  },
  {
    path: "/customer/cart",
    name: "CustomerCartPage",
    component: CustomerCartPage,
  },
  {
    path: "/customer/messages",
    name: "MyMessagesPage",
    component: MyMessagesPage,
  },
  {
    path: "/customer/favorites",
    name: "CustomerFavoritePage",
    component: CustomerFavoritePage,
  },
  {
    path: "/customer/orders",
    name: "CustomerOrderHistoryPage",
    component: CustomerOrderHistoryPage,
  },
  {
    path: "/customer/info",
    name: "CustomerInfoPage",
    component: CustomerInfoPage,
  },

  // 🍳 餐厅端页面
  {
    path: "/restaurant/menu",
    name: "RestaurantMenuPage",
    component: RestaurantMenuPage,
  },
  {
    path: "/restaurant/feedback",
    name: "CustomerFeedbackPage",
    component: CustomerFeedbackPage,
  },
  {
    path: "/restaurant/orders",
    name: "RestaurantOrdersPage",
    component: RestaurantOrdersPage,
  },

  // ：餐厅营业额统计页面
  {
    path: "/restaurant/revenue",
    name: "RestaurantRevenueChart",
    component: RestaurantRevenueChart,
  },

  // 🏢 顾客选择餐厅页面
  {
    path: "/restaurants",
    name: "RestaurantListPage",
    component: RestaurantListPage,
  },
];

const router = createRouter({
  history: createWebHistory("/"),
  routes,
});

export default router;
