import { defineStore } from "pinia";
import { useUserStore } from "./UserStore";
import { useAuthStore } from "./AuthStore";
import { ref } from "vue";
import api from "../services/apiInstance";
import {
  type ValidationErrorResponse,
  type ValidationViolation,
} from "../types/types";
import { type Playlists } from "../types/interfaces";

export const usePlaylistStore = defineStore("playlist", () => {
  const userStore = useUserStore();
  const authStore = useAuthStore();
  const titlePlaylist = ref("");

  const playList = ref<Playlists | null>(null);

  // строго типизируем массив ошибок
  const errors = ref<ValidationViolation[]>([]);

  const createPlaylist = async () => {
    try {
      const {data} = await api.post(
        "/playlist/create",
        {
          title: titlePlaylist.value,
          isPublic: false,
          coverUrl: "favorite.png",
        },
        {
          headers: {
            Authorization: `Bearer ${authStore.token}`,
          },
        }
      );
      
      userStore.currentUser.playlists.push(data);

    } catch (error: any) {
      if (error.response.status === 401) {
        console.log(
          "Unauthorized: Full authentication is required to access this resource"
        );
      }
      if (error.response.status === 400) {
        console.log("Были отправлены не корректные данные");

        const errData = error.response.data as ValidationErrorResponse;

        if (errData.violations) {
          errors.value = errData.violations;
        }
      }
      if (error.response.status === 403) {
        console.log("Отказано в доступе");
      } else {
        console.error("Ошибка сети или другая проблема:", error);
      }
    } finally {
      titlePlaylist.value = "";
    }
  };

  const fetchPlaylist = async (id: number) => {
    try {
      const { data } = await api.get(`playlist/${id}`, {
        headers: {
          Authorization: `Bearer ${authStore.token}`,
        },
      });

      playList.value = data;
    } catch (error: any) {
      if (error.response.status === 401) {
        console.log(
          "Unauthorized: Full authentication is required to access this resource"
        );
      }
      if (error.response.status === 400) {
        console.log("Были отправлены не корректные данные");

        const errData = error.response.data as ValidationErrorResponse;

        if (errData.violations) {
          errors.value = errData.violations;
        }
      }
      if (error.response.status === 403) {
        console.log("Отказано в доступе");
      }
      if (error.response.status === 404) {
        console.log("Плейлист не найден");
      } else {
        console.error("Ошибка сети или другая проблема:", error);
      }
    }
  };

  return {
    titlePlaylist,
    playList,
    errors,
    createPlaylist,
    fetchPlaylist,
  };
});
