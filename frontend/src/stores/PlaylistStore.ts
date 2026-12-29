import { isAxiosError } from "axios";
import { defineStore } from "pinia";
import { useAuth } from "../composables/useAuth";
import { computed, ref } from "vue";
import api from "../services/apiInstance";
import { type Playlist, type Track } from "../types/interfaces";
import { useRouter } from "vue-router";
import { useUserStore } from "./UserStore";
import { useModalStore } from "./ModalStore";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/getErrorMessage";

export type DuplicateUpload = {
  code: "DUPLICATE_TRACK";
  trackId: number;
  alreadyInPlaylist: boolean;
};

export const usePlaylistStore = defineStore("playlist", () => {
  const userStore = useUserStore();
  const modalStore = useModalStore();

  const { token } = useAuth();

  // строго типизируем массив ошибок
  const { success: successMessage, error: showError } = useToast();

  const router = useRouter();

  const playlist = ref<Playlist | null>(null);
  const isLoading = ref(false);
  const loadError = ref("");
  const isSearching = ref(false);
  const searchError = ref("");
  const searchResults = ref<Track[] | null>(null);
  let playlistRequest = 0;
  let searchController: AbortController | null = null;
  let searchTitle = "";

  const resetSearch = () => {
    searchController?.abort();
    searchController = null;
    searchTitle = "";
    searchResults.value = null;
    searchError.value = "";
    isSearching.value = false;
  };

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
      showError(getErrorMessage(error).message);
    }
  };

  const fetchPlaylist = async (id: number) => {
    const request = ++playlistRequest;
    if (playlist.value?.id !== id) {
      playlist.value = null;
      resetSearch();
    }
    isLoading.value = true;
    loadError.value = "";
    try {
      const { data } = await api.get<Omit<Playlist, "tracks"> & { infoTracks?: Playlist["tracks"] }>(`/playlist/${id}`);
      if (request !== playlistRequest) return;

      const { infoTracks, ...rest } = data;
      playlist.value = { ...rest, tracks: infoTracks ?? [] };
      if (searchTitle) void findTrackInPlaylist(id, searchTitle);
    } catch (error: unknown) {
      if (request !== playlistRequest) return;
      playlist.value = null;
      resetSearch();
      loadError.value = getErrorMessage(error).status === 404
        ? "Плейлист не найден или недоступен"
        : "Не удалось загрузить плейлист";
    } finally {
      if (request === playlistRequest) isLoading.value = false;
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
      showError(getErrorMessage(error).message);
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
      showError(getErrorMessage(error).message);
    }
  };

  const findTrackInPlaylist = async (id: number, title: string) => {
    resetSearch();
    if (playlist.value?.id !== id || !title.trim()) return;

    searchTitle = title.trim();
    const controller = new AbortController();
    searchController = controller;
    isSearching.value = true;
    try {
      const { data } = await api.post<Track[]>("/playlist/find", { id, title: searchTitle }, {
        signal: controller.signal,
      });
      if (searchController === controller) searchResults.value = data;
    } catch (error: unknown) {
      if (searchController !== controller) return;
      if (getErrorMessage(error).status === 404) {
        searchResults.value = [];
      } else {
        searchError.value = "Не удалось выполнить поиск";
      }
    } finally {
      if (searchController === controller) isSearching.value = false;
    }
  };

  const removeTrackLink = async (id: number, linkId: number) => {
    try {
      await api.delete(`/playlist/tracks/${id}/${linkId}`);
      if (playlist.value?.id === id) await fetchPlaylist(id);
    } catch (error: unknown) {
      showError(getErrorMessage(error).message);
    }
  };

  const moveTrackLink = async (id: number, index: number, offset: number) => {
    const current = playlist.value;
    const target = index + offset;
    if (current?.id !== id || index < 0 || index >= current.tracks.length
        || target < 0 || target >= current.tracks.length) return;
    const previous = current.tracks;
    const reordered = [...previous];
    const [link] = reordered.splice(index, 1);
    if (!link) return;
    reordered.splice(target, 0, link);
    current.tracks = reordered;
    try {
      await api.put(`/playlist/tracks/${id}/order`, {
        playlistTrackIds: reordered.map(({ playlistTrackId }) => playlistTrackId),
      });
    } catch (error: unknown) {
      if (playlist.value === current) current.tracks = previous;
      showError(getErrorMessage(error).message);
    }
  };

  const updateUpload = async (trackId: number, form: FormData) => {
    const { data } = await api.patch<Track>(`/tracks/uploads/${trackId}`, form);
    if (playlist.value) {
      playlist.value.tracks = playlist.value.tracks.map(link =>
        link.track.id === trackId ? { ...link, track: data } : link);
      if (searchTitle) void findTrackInPlaylist(playlist.value.id, searchTitle);
    }
    return data;
  };

  const getTracks = computed(() => playlist.value?.tracks.map(({ track }) => track) ?? []);
  const visibleTracks = computed(() => searchResults.value ?? getTracks.value);

  return {
    playlist,
    isLoading,
    loadError,
    isSearching,
    searchError,
    resetSearch,
    visibleTracks,

    createPlaylist,
    fetchPlaylist,
    deletePlaylist,
    editingPlaylist,
    addTrackToPlaylist,
    addExistingTrack,
    removeTrackLink,
    moveTrackLink,
    updateUpload,
    findTrackInPlaylist,
    getTracks,
  };
});
