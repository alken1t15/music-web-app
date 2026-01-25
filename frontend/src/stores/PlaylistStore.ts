import { defineStore } from "pinia";
import { useAuth } from "../composables/useAuth";
import { computed, ref } from "vue";
import api from "../services/apiInstance";
import { type ValidationErrorResponse } from "../types/types";
import { type Playlist, type FindTrackInPlaylist } from "../types/interfaces";
import { useRouter } from "vue-router";
import { useUserStore } from "./UserStore";
import { useModalStore } from "./ModalStore";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/errorMessage";
import { isApiErrorResponse } from "../types/types";
import { useLoading } from "../composables/useLoading";

export const usePlaylistStore = defineStore("playlist", () => {
  const userStore = useUserStore();
  const modalStore = useModalStore();
  const {isLoading, startLoading, stopLoading} = useLoading();

  const { token } = useAuth();

  const playListInfo = ref<Playlist | null>(null);

  // строго типизируем массив ошибок
  const errors = ref<Record<string, string>>({});
  const { success: successMessage, error: errorMessage } = useToast();

  const router = useRouter();

  const addTrackToPlaylist = async (formData: FormData) => {
    try {
      await api.post("/playlist/tracks/custom/add", formData, {
        headers: {
          Authorization: `Bearer ${token.value}`,
          "Content-Type": "multipart/form-data",
        },
      });

      if (playListInfo.value) {
        await fetchPlaylist(playListInfo.value?.id);
      }
      modalStore.closeModal();
      successMessage(`Трек успешно добавен ${formData.get("title")}`);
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
            console.log(_message);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message);
        } else if (error.response.status === 404) {
          _message = "Не найден плейлист в который нужно было добавить музыку";
          console.log(_message);
        } else if (error.response.status === 409) {
          _message = "Не удалось сохранить фотографию или музыку";
          console.log(_message);
        }
      } else {
        _message = getErrorMessage(error);
        console.log(_message);
      }
    }
  };

  const createPlaylist = async (formData: FormData) => {
    try {
      const { data } = await api.post("/playlist/create", formData, {
        headers: {
          Authorization: `Bearer ${token.value}`,
          "Content-type": "multipart/form-data",
        },
      });

      console.log(data);
      userStore.fetchCurrentUser();
      modalStore.closeModal();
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
            errorMessage(error);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message);
        }
      } else {
        _message = getErrorMessage(error);
        console.log(_message);
      }
    }
  };

  const fetchPlaylist = async (id: number) => {
    try {
      startLoading();
      const { data } = await api.get(`playlist/${id}`, {
        headers: {
          Authorization: `Bearer ${token.value}`,
        },
      });

      const { infoTracks, ...rest } = data;

      playListInfo.value = {
        ...rest,
        tracks: infoTracks,
      };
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
            errorMessage(error);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message);
        } else if (error.response.status === 404) {
          _message = "Плейлист не найден";
          console.log(_message);
        }
      } else {
        _message = getErrorMessage(error);
        console.log(_message);
      }
    } finally {
      stopLoading();
    }
  };

  const deletePlaylist = async (id: number) => {
    try {
      await api.delete(`/playlist/delete/${id}`, {
        headers: {
          Authorization: `Bearer ${token.value}`,
        },
      });

      if (userStore.currentUser) {
        userStore.currentUser.playlists =
          userStore.currentUser.playlists.filter((pl) => pl.id !== id);
      }
      modalStore.closeModal();
      router.push("/collection");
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
            console.log(_message);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message);
        }
      } else {
        _message = getErrorMessage(error);
        console.log(_message);
      }
    }
  };

  const editingPlaylist = async (formData: FormData) => {
    try {
      await api.put("/playlist/edit", formData, {
        headers: {
          Authorization: `Bearer ${token.value}`,
          "Content-Type": "multipart/form-data",
        },
      });

      if (playListInfo.value) {
        await fetchPlaylist(playListInfo.value.id);
      }
      modalStore.closeModal();
      successMessage(`Плейлист успешно обновлен`);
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
            console.log(_message);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message);
        } else if (error.response.status === 404) {
          _message = "Плейлист не найден";
          console.log(_message);
        } else if (error.response.status === 409) {
          console.log(error.response.data);
        }
      } else {
        _message = getErrorMessage(error);
        console.log(_message);
      }
    }
  };

  const findTrackInPlaylist = async (track: FindTrackInPlaylist) => {
    // Проверяем, пустой ли поиск

    if (!track.title || track.title.trim() === "") {
      // если playlistInfo существует
      if (playListInfo.value?.id) {
        await fetchPlaylist(playListInfo.value.id); // Восстанавливаем полный список
      }
    }

    try {
      // isLoading.value = true;
      const { data } = await api.post("/playlist/find", track, {
        headers: {
          Authorization: `Bearer ${token.value}`,
        },
      });

      // Если Playlist пришел верно после
      // fetchPlaylist
      if (playListInfo.value) {
        playListInfo.value = {
          ...playListInfo.value,
          tracks: data || [],
        };
      }
    } catch (error: unknown) {
      let _message: string;

      if (isApiErrorResponse(error)) {
        if (error.response.status === 400) {
          const errData = error.response.data as ValidationErrorResponse;

          if (errData.violations && Array.isArray(errData.violations)) {
            errors.value = Object.fromEntries(
              errData.violations.map((v) => [v.fieldName, v.message])
            );

            console.log("Validation errors:", errors.value);
          }
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message);
        } else if (error.response.status === 404) {
          _message = "Трек не найден";
          console.log(_message);
          // При ошибке 404 устанавливаем пустой список треков
          if (playListInfo.value) {
            playListInfo.value.tracks = [];
          }
        }
      } else {
        console.error("Ошибка подключения:", error);
        _message = getErrorMessage(error);
        console.log(_message);
      }
    } finally {
      // isLoading.value = false;
    }
  };

  const getTracks = computed(() => {
    const _tracks = playListInfo.value?.tracks ?? [];

    return _tracks.map((item) => {
      if ("track" in item) {
        return item.track;
      }

      // если это уже сам трек → возвращаем как есть
      return item;
    });
  });

  return {
    playListInfo,
    errors,
    createPlaylist,
    fetchPlaylist,
    deletePlaylist,
    editingPlaylist,
    addTrackToPlaylist,
    findTrackInPlaylist,
    getTracks,
  };
});
