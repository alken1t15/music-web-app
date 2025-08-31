import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { type ValidationErrorResponse } from "../types/types";

export const useRegisterStore = defineStore("register", () => {
  
  const userEmail = ref("");
  const userPassword = ref("");
  const username = ref("");
  const birthdate = ref("");
  const country = ref("");

  const serverErrors = ref("");

  const resetFormRegisterData = () => {
    userEmail.value = "";
    userPassword.value = "";
    username.value = "";
    birthdate.value = "";
    country.value = "";
  };

  const registerUser = async () => {
    
    const formData = {
      email: userEmail.value,
      password: userPassword.value,
      username: username.value,
      birthdate: birthdate.value,
      country: country.value,
    };

    console.log(formData);

    try {
      await api.post("/register", formData);

      resetFormRegisterData();
      serverErrors.value = "";
      return true;
    } catch (error: any) {
      if (error.response) {
        console.error("Ошибка регистрации:", error.response);

        console.log(error.response.data);

        serverErrors.value = error.response.data;
      } else {
        console.error("Ошибка подключения:", error);
      }
      return false;
    }
  };

  return {
    userEmail,
    userPassword,
    username,
    birthdate,
    country,
    serverErrors,
    registerUser,
  };
});
