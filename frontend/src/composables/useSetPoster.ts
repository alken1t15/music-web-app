import { ref } from "vue";
import { type MediaPoster } from "../types/interfaces";
import { getFile } from "../utils/getFile";
import getErrorMessage from "../utils/getErrorMessage";
import { useLoading } from "./useLoading";
import { useLoadingStore } from "../stores/LoadingStore";

export const usePosters = () => {
  const isLoading = ref(false);
  const posters = ref<Record<number, string>>({});
  const blobUrls = new Set<string>();

  const loadingStore = useLoadingStore();

  const loadPosters = async (items: MediaPoster[]) => {
    if (!items.length) return;

    // isLoading.value = true;
    loadingStore.startLoading();
    try {
      const promises = items.map(async (item) => {
        try {
          const blob = await getFile(item.coverUrl);
          const blobUrl = URL.createObjectURL(blob as Blob);

          if (posters.value[item.id]) {
            blobUrls.delete(posters.value[item.id]);
            URL.revokeObjectURL(posters.value[item.id]);
          }

          blobUrls.add(blobUrl);

          posters.value[item.id] = blobUrl;
        } catch (e: unknown) {
          const errorMessage = getErrorMessage(e);
          console.log(errorMessage);
        }
      });

      await Promise.all(promises); // загружаем параллельно
    } catch (error: unknown) {
      // console.error("Ошибка при загрузке постеров:", error);
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
    } finally {
      isLoading.value = false;
      console.log("useSetPosters done");
      // stopLoading();
      loadingStore.stopLoading();
    }
  };

  const cleanUp = () => {
    blobUrls.forEach((url) => {
      URL.revokeObjectURL(url);
    });
    blobUrls.clear();
    posters.value = {};
  };

  return {
    posters,
    loadPosters,
    isLoading,
    cleanUp,
  };
};
