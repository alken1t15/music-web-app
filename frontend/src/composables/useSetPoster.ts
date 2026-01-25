import { ref } from "vue";
import { type MediaPoster } from "../types/interfaces";
import { getFile } from "../utils/getFile";

export const usePosters = () => {
  const isLoading = ref(false);
  const posters = ref<Record<number, string>>({});

  const loadPosters = async (items: MediaPoster[]) => {
    if (!items.length) return;

    isLoading.value = true;
    try {
      const promises = items.map(async (item) => {
        try {
          const file = await getFile(item.coverUrl);
          posters.value[item.id] = file;
        } catch (e) {
          console.error(`Ошибка загрузки постера ${item.id}:`, e);
        }
      });

      await Promise.all(promises); // загружаем параллельно
    } catch (error) {
      console.error("Ошибка при загрузке постеров:", error);
    } finally {
      isLoading.value = false;
    }
  };

  return {
    posters,
    loadPosters,
    isLoading,
  };
};
