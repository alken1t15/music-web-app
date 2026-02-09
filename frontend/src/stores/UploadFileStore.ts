import { defineStore } from "pinia";
import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import getErrorMessage from "../utils/getErrorMessage";

export const useUploadFileStore = defineStore("upload-file", () => {
  const { token } = useAuth();

 

  const fileUploading = async (file: File | null) => {
    const formData = new FormData();

    if (file) {
      formData.append("file", file);
    }

    try {
      await api.post("/file/upload", formData, {
        headers: {
          Authorization: `Bearer ${token.value}`,
          "Content-Type": "multipart/form-data",
        },
      });
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);
    }
  };

  return {
    fileUploading,
  };
});
