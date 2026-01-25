import { ref } from "vue";
import { getFile } from "../utils/getFile";

export const useGetCoverImage = () => {

  let prevUrl: string | null = null;

  const coverImage = ref("");

  const getCoverImage = async (path: string) => {
    
    if(prevUrl) URL.revokeObjectURL(prevUrl);
    const blobUrl = await getFile(path);
    prevUrl = blobUrl;
    coverImage.value = blobUrl;
  };
  

  return {
    coverImage,
    getCoverImage,
  };
};
