import { defineStore } from "pinia";
import { usePlaylistStore } from "./PlaylistStore";

export const useFileStore = defineStore("file", () => {
  const uploadTrackToPlaylist = async (
    file: File | null,
    playlistId: number,
    imageFile?: File | null,
  ) => {
    const playlistStore = usePlaylistStore();
    const formData = new FormData();

    formData.append("id", String(playlistId));

    if (file) {
      formData.append("audio", file);
      formData.append("title", file.name);
    }

    if (imageFile) {
      formData.append("image", imageFile);
    }

    playlistStore.addTrackToPlaylist(formData);
  };

  return {
    uploadTrackToPlaylist,
  };
});
