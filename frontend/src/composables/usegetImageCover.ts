import { ref } from "vue";
import { hasCover } from "../constants/mediaImages";
import { getFile } from "../utils/getFile";

export const useGetCoverImage = () => {
  let request = 0;
  const coverImage = ref<string | null>(null);

  const cleanUp = () => {
    request++;
    if (coverImage.value) {
      URL.revokeObjectURL(coverImage.value);
      coverImage.value = null;
    }
  };

  const getCoverImage = async (path: string) => {
    cleanUp();
    if (!hasCover(path)) return;
    const current = request;
    try {
      const blob = await getFile(path);
      if (current === request) coverImage.value = URL.createObjectURL(blob);
    } catch (error) {
      if (current === request) console.log("failed to get cover image", error);
    }
  };

  return {
    coverImage,
    getCoverImage,
    cleanUp,
  };
};
