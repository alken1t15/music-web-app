import { createApp } from "vue";

import "./main.css";
import App from "./App.vue";
import router from "./routes/router";
import { createPinia } from "pinia";
import Vue3Toastify, { type ToastContainerOptions } from "vue3-toastify";
import setup from "./services/setupInterceptors";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";
import { VueDatePicker } from "@vuepic/vue-datepicker";
import "@vuepic/vue-datepicker/dist/main.css";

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
app.component("VueDatePicker", VueDatePicker);
app.mount("#app");
