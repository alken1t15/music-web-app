import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { useAuthStore } from "./AuthStore";

export const useLoginStore = defineStore("login", () => {
  const userEmail = ref("");
  const userPassword = ref("");

  const serverErrors = ref("");

  const resetFormLoginData = () => {
    userEmail.value = "";
    userPassword.value = "";
  };

  const authStore = useAuthStore();

  const loginUser = async () => {
    try {
      const response = await api.post("/authenticate", {
        email: userEmail.value,
        password: userPassword.value,
      });

      // const token = response.data;

      if (response.status === 200) {
        // localStorage.setItem("token", token);
        authStore.setToken(response.data);
        alert("Вы успешно вошли в систему!");
        serverErrors.value = "";
        resetFormLoginData();
        return true;
      }
    } catch (error: any) {
      if (error.response) {
        console.error("Ошибка входа:", error.response.data);
        if (error.response.status === 403) {
          serverErrors.value = "Email или пароль были введены не правильно";
        } else if (error.response.status === 401) {
          serverErrors.value =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
        }
      } else {
        console.error("Ошибка подключения:", error);
      }
      return false;
    }
  };

  return {
    userEmail,
    userPassword,
    serverErrors,
    loginUser,
  };
});
