import { ref } from "vue";
import { type MediaPoster } from "../types/interfaces";
import { getFile } from "../utils/getFile";
import getErrorMessage from "../utils/getErrorMessage";
import { hasCover } from "../constants/mediaImages";

export const usePosters = () => {
  const isLoading = ref(false);
  const posters = ref<Record<number, string>>({});
  const blobUrls = new Set<string>();

  let request = 0;

  const loadPosters = async (items: MediaPoster[]) => {
    cleanUp();
    const current = request;
    isLoading.value = true;
    try {
      await Promise.all(items.filter(item => hasCover(item.coverUrl)).map(async (item) => {
        try {
          const blob = await getFile(item.coverUrl);
          if (current !== request) return;
          const url = URL.createObjectURL(blob);
          blobUrls.add(url);
          posters.value[item.id] = url;
        } catch (error) {
          if (current === request) console.log(getErrorMessage(error));
        }
      }));
    } finally {
      if (current === request) isLoading.value = false;
    }
  };

  const cleanUp = () => {
    request++;
    blobUrls.forEach(url => URL.revokeObjectURL(url));
    blobUrls.clear();
    posters.value = {};
    isLoading.value = false;
  };

  return {
    posters,
    loadPosters,
    isLoading,
    cleanUp,
  };
};
