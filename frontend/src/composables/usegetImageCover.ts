import { ref } from "vue";
import { getFile } from "../utils/getFile";

export const useGetCoverImage = () => {
  let prevUrl: string | null = null;
  const coverImage = ref<string | null>(null);

  const getCoverImage = async (path: string) => {
    try {
      if (prevUrl) {
        URL.revokeObjectURL(prevUrl);
        prevUrl = null;
      }
      const blob = await getFile(path);
      const blobUrl = URL.createObjectURL(blob);
      console.log("blob: ", blob instanceof Blob);

      prevUrl = blobUrl;
      coverImage.value = blobUrl;
    } catch (error) {
      console.log("failed to get cover image", error);
    }
  };

  const cleanUp = () => {
    if (prevUrl) {
      URL.revokeObjectURL(prevUrl);
      prevUrl = null;
    }
    coverImage.value = null;
  };

  return {
    coverImage,
    getCoverImage,
    cleanUp,
  };
};
