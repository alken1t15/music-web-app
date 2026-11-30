import { isAxiosError } from "axios";
import { defineStore } from "pinia";
import { useAuth } from "../composables/useAuth";
import { computed, ref } from "vue";
import api from "../services/apiInstance";
import { type Playlist, type FindTrackInPlaylist } from "../types/interfaces";
import { useRouter } from "vue-router";
import { useUserStore } from "./UserStore";
import { useModalStore } from "./ModalStore";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";
import { useLoadingStore } from "./LoadingStore";

export type DuplicateUpload = {
  code: "DUPLICATE_TRACK";
  trackId: number;
  alreadyInPlaylist: boolean;
};

export const usePlaylistStore = defineStore("playlist", () => {
  const userStore = useUserStore();
  const modalStore = useModalStore();

  const loadingStore = useLoadingStore();
  const { token } = useAuth();

  // строго типизируем массив ошибок
  const { success: successMessage, error: showError } = useToast();

  const router = useRouter();

  const playlist = ref<Playlist | null>(null);

  const refreshAfterTrackAdded = async (id: number) => {
    if (playlist.value?.id === id) {
      await fetchPlaylist(id);
    }
    modalStore.closeModal();
  };

  const addTrackToPlaylist = async (formData: FormData): Promise<DuplicateUpload | null> => {
    try {
      await api.post("/playlist/tracks/custom/add", formData);
      await refreshAfterTrackAdded(Number(formData.get("id")));
      successMessage("Трек добавлен в плейлист");
    } catch (error: unknown) {
      if (isAxiosError<Partial<DuplicateUpload>>(error) && error.response?.status === 409) {
        const duplicate = error.response.data;
        if (duplicate?.code === "DUPLICATE_TRACK" && typeof duplicate.trackId === "number"
            && typeof duplicate.alreadyInPlaylist === "boolean") {
          return { code: duplicate.code, trackId: duplicate.trackId, alreadyInPlaylist: duplicate.alreadyInPlaylist };
        }
      }
      showError(getErrorMessage(error).message);
    }
    return null;
  };

  const addExistingTrack = async (playlistId: number, trackId: number) => {
    try {
      await api.post("/playlist/tracks/add", { idPlayList: playlistId, musicId: trackId });
      await refreshAfterTrackAdded(playlistId);
      successMessage("Существующий трек добавлен в плейлист");
    } catch (error: unknown) {
      showError(getErrorMessage(error).message);
    }
  };

  const createPlaylist = async (formData: FormData) => {
    try {
      await api.post("/playlist/create", formData, {
        headers: {
          Authorization: `Bearer ${token.value}`,
          "Content-type": "multipart/form-data",
        },
      });

      userStore.fetchCurrentUser();
      modalStore.closeModal();
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
    }
  };

  const fetchPlaylist = async (id: number) => {
    loadingStore.startLoading();
    try {
      const { data } = await api.get(`playlist/${id}`, {
        headers: {
          Authorization: `Bearer ${token.value}`,
        },
      });

      const { infoTracks, ...rest } = data;

      playlist.value = {
        ...rest,
        tracks: infoTracks,
      };

      // сохраняем в localstorage
      localStorage.setItem("playlist_tracks", JSON.stringify(infoTracks));
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
    } finally {
      loadingStore.stopLoading();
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

      router.push("/collection");
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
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

      if (playlist.value) {
        await fetchPlaylist(playlist.value.id);
      }
      modalStore.closeModal();
      successMessage(`Плейлист успешно обновлен`);
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
    }
  };

  const findTrackInPlaylist = async (track: FindTrackInPlaylist) => {
    // Проверяем, пустой ли поиск
    if (track.title.trim() === "") {
      if (playlist.value) {
        const stored = localStorage.getItem("playlist_tracks");

        if (stored) {
          playlist.value.tracks = JSON.parse(stored);
          return;
        }
      }
      return;
    }

    try {
      const { data } = await api.post("/playlist/find", track, {
        headers: {
          Authorization: `Bearer ${token.value}`,
        },
      });

      // Если playlist пришел верно после
      // fetchplaylist
      if (playlist.value) {
        playlist.value = {
          ...playlist.value,
          tracks: data || [],
        };
      }
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);

      if (errorMessage.status === 404) {
        if (playlist.value) {
          playlist.value.tracks = [];
        }
        return;
      }
    }
  };

  const getTracks = computed(() => {
    const _tracks = playlist.value?.tracks ?? [];

    return _tracks.map((item) => {
      if ("track" in item) {
        return item.track;
      }

      // если это уже сам трек → возвращаем как есть
      return item;
    });
  });

  return {
    playlist,

    createPlaylist,
    fetchPlaylist,
    deletePlaylist,
    editingPlaylist,
    addTrackToPlaylist,
    addExistingTrack,
    findTrackInPlaylist,
    getTracks,
  };
});
