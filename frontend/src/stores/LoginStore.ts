import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/errorMessage";
import { isApiErrorResponse } from "../types/types";

export const useLoginStore = defineStore("login", () => {
  const userEmail = ref("");
  const userPassword = ref("");

  const serverErrors = ref("");

  const resetFormLoginData = () => {
    userEmail.value = "";
    userPassword.value = "";
  };

  const { setToken } = useAuth();
  const { error: errorMessage } = useToast();

  const loginUser = async () => {
    try {
      const response = await api.post("/authenticate", {
        email: userEmail.value,
        password: userPassword.value,
      });

      if (response.status === 200) {
        setToken(response.data);
        serverErrors.value = "";
        resetFormLoginData();
        return true;
      }

    } catch (error: unknown) {
      
      let _message: string;

      if (isApiErrorResponse(error)) {
        
        if (error.response.status === 403) {
          _message = "Email или пароль были введены не правильно";
          errorMessage(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          errorMessage(_message);
        } else {
          _message = getErrorMessage(error.response.data) || "Ошибка сервера";
          errorMessage(_message);
        }
      } else {
        _message = getErrorMessage(error);
        errorMessage(_message);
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
