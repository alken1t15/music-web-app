import { defineStore } from "pinia";
import api from "../services/apiInstance";
import { type RegisterUser, type User } from "../types/interfaces";
import { ref } from "vue";
import { useLoadingStore } from "./LoadingStore";
import getErrorMessage from "../utils/getErrorMessage";
import { useAuth } from "../composables/useAuth";

export const useUserStore = defineStore(
  "user",
  () => {
    const currentUser = ref<User | null>(null);
    const userData = ref<RegisterUser | null>(null);
    const loadingStore = useLoadingStore();
    // const { error: errorMessage } = useToast();
    // const errors = ref<Record<string, string>>({});

    const { token } = useAuth();

    const fetchUser = async (id: number) => {
      // const token = localStorage.getItem("token");

      if (!token.value) return;

      try {
        const { data } = await api.get(`/user/${id}`, {
          headers: {
            Authorization: `Bearer ${token.value}`,
          },
        });

        userData.value = data;
      } catch (error: unknown) {
        const errorMessage = getErrorMessage(error);
        console.log(errorMessage);
        // _message = getErrorMessage(error);
        // errorMessage(_message);
      }
    };

    const fetchCurrentUser = async () => {
      loadingStore.startLoading();
      try {
        if (!token.value) return;

        const { data } = await api.get("/user/me", {
          headers: {
            Authorization: `Bearer ${token.value}`,
          },
        });

        currentUser.value = data;
      } catch (error: unknown) {
        const errorMessage = getErrorMessage(error);
        console.log(errorMessage);

        // _message = getErrorMessage(error);
        // errorMessage(_message);
      } finally {
        console.log('fetchCurrentUser: done')
        loadingStore.stopLoading();
      }
    };

    return {
      userData,
      currentUser,

      fetchUser,
      fetchCurrentUser,
    };
  },
  {
    persist: true,
  },
);
