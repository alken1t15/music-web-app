import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";
// import { isApiErrorResponse } from "../types/types";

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
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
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
