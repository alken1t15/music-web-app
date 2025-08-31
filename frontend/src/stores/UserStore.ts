import { defineStore } from "pinia";
import api from "../services/apiInstance";
import { type RegisterUser, type User } from "../types/interfaces";
import { ref } from "vue";
import { useRouter } from "vue-router";

export const useUserStore = defineStore("user", () => {
  
  const currentUser = ref<User | null>(null);
  const userData = ref<RegisterUser | null>(null);
  const router = useRouter();

  const logOut = () => {
    localStorage.removeItem("token");
    router.push({ path: "/auth/login" });
  };

  const fetchUser = async (id) => {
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
    } catch (error: any) {
      if (error.response.status === 403) {
        logOut();
      } else {
        console.error("Ошибка при получении пользователя: ", error);
      }
    }
  };

  const fetchCurrentUser = async () => {
    try {
      const token = localStorage.getItem("token");

      if (!token) return;

      const { data } = await api.get("/user/me", {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });

      currentUser.value = data;
    } catch (error: any) {
      if (error.response.status === 400) {
        console.log("Были отправлены не корректные данные ");
      } else if (
        error.response.status === 403 ||
        error.response.status === 404
      ) {
        logOut();
      }
    }
  };

  return {
    userData,
    currentUser,
    fetchUser,
    fetchCurrentUser,
    logOut,
  };
});
