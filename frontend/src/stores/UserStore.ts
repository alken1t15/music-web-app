import { defineStore } from "pinia";
import api from "../services/apiInstance";
import { type RegisterUser, type User } from "../types/interfaces";
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useLoading } from "../composables/useLoading";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/errorMessage";
import {
  isApiErrorResponse,
  type ValidationErrorResponse,
} from "../types/types";

export const useUserStore = defineStore("user", () => {
  const currentUser = ref<User | null>(null);
  const userData = ref<RegisterUser | null>(null);
  const router = useRouter();
  const { startLoading, stopLoading } = useLoading();
  const { error: errorMessage } = useToast();

  const errors = ref<Record<string, string>>({});

  const isUserFullMenu = ref(false);

  const logOut = () => {
    localStorage.removeItem("token");
    router.push({ path: "/auth/login" });
  };

  const fetchUser = async (id: number) => {
    const token = localStorage.getItem("token");

    if (!token) return;

    try {
      const { data } = await api.get(`/user/${id}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      console.log(data);
      userData.value = data;
    } catch (error: unknown) {
      let _message: string;
      if (isApiErrorResponse(error)) {
        

        if (error.response.status === 400) {
          const errData = error.response.data as ValidationErrorResponse;

          if (errData.violations && Array.isArray(errData.violations)) {
            errors.value = Object.fromEntries(
              errData.violations.map((v) => [v.fieldName, v.message])
            );

            _message = getErrorMessage(errors.value);
            errorMessage(_message);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          errorMessage(_message);
        } else if (error.response.status === 404) {
          _message = "Пользователь не найден";
          errorMessage(_message);
        }
      } else {
        _message = getErrorMessage(error);
        errorMessage(_message);
      }
    }
  };

  const fetchCurrentUser = async () => {
    try {
      const token = localStorage.getItem("token");

      if (!token) return;

      startLoading();
      const { data } = await api.get("/user/me", {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      currentUser.value = data;
    } catch (error: unknown) {
      let _message;
      if (isApiErrorResponse(error)) {
        
        if (error.response.status === 400) {
          const errData = error.response.data as ValidationErrorResponse;

          if (errData.violations && Array.isArray(errData.violations)) {
            errors.value = Object.fromEntries(
              errData.violations.map((v) => [v.fieldName, v.message])
            );

            _message = getErrorMessage(errors.value);
            errorMessage(_message);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          errorMessage(_message);
        } else if (error.response.status === 404) {
          _message = "Пользователь не найден";
          errorMessage(_message);
        }
      } else {
        _message = getErrorMessage(error);
        errorMessage(_message);
      }
    } finally {
      stopLoading();
    }
  };

  const toggleUserFullMenu = () => {
    isUserFullMenu.value = !isUserFullMenu.value;
  }

  return {
    userData,
    currentUser,
    isUserFullMenu,

    fetchUser,
    fetchCurrentUser,
    logOut,
    toggleUserFullMenu,
  };
});
