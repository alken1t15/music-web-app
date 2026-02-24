import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";

// import {
//   isApiErrorResponse,
//   type ValidationErrorResponse,
// } from "../types/types";

export const useRegisterStore = defineStore("register", () => {
  const userEmail = ref("");
  const userPassword = ref("");
  const username = ref("");
  const birthdate = ref("");
  const country = ref("");

  // const errors = ref<Record<string, string>>({});
  // const serverErrors = ref("");

  const resetFormRegisterData = () => {
    userEmail.value = "";
    userPassword.value = "";
    username.value = "";
    birthdate.value = "";
    country.value = "";
  };

  const { success, error: toastErrorMessage } = useToast();

  const registerUser = async () => {
    const formData = {
      email: userEmail.value,
      password: userPassword.value,
      username: username.value,
      birthdate: birthdate.value,
      country: country.value,
    };

    try {
      const response = await api.post("/register", formData);
      if (response.status === 200) {
        success("Аккаунт успешно создан");
        // serverErrors.value = "";
        resetFormRegisterData();
        return true;
      }
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
      toastErrorMessage(errorMessage.message);

      // serverErrors.value = message;
      // toastErrorMessage(message);
      return false;
    }
  };

  return {
    userEmail,
    userPassword,
    username,
    birthdate,
    country,
    // serverErrors,
    registerUser,
  };
});
