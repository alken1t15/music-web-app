import { createApp } from "vue";

import "./main.css";
import App from "./App.vue";
import router from "./routes/router";
import { createPinia } from "pinia";
import Vue3Toastify, { type ToastContainerOptions } from "vue3-toastify";
import setup from "./services/setupInterceptors";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";

const pinia = createPinia();
const app = createApp(App);

setup();

pinia.use(piniaPluginPersistedstate);
app.use(Vue3Toastify, {
  clearOnUrlChange: false,
  theme: "dark",
  transition: "zoom",
} as ToastContainerOptions);
app.use(pinia);
app.use(router);
app.mount("#app");
