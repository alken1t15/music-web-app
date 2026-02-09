import { ref } from "vue";
import { getFile } from "../utils/getFile";

export const useGetCoverImage = () => {
  let prevUrl: string | null = null;
  const coverImage = ref<string | null>("");

  const getCoverImage = async (path: string) => {
    if (prevUrl) {
      URL.revokeObjectURL(prevUrl);
      prevUrl = null;
    }
    const blob = await getFile(path);
    const blobUrl = URL.createObjectURL(blob as Blob);

    prevUrl = blobUrl;
    coverImage.value = blobUrl;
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
