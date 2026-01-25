import { defineStore } from "pinia";
import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import { isApiErrorResponse, type ValidationErrorResponse } from "../types/types";
import { ref } from "vue";
import { mapViolations } from "../utils/mapViolations";
import getErrorMessage from "../utils/errorMessage";

export const useUploadFileStore = defineStore("upload-file", () => {
  const { token } = useAuth();

  const errors = ref<Record<string, string>>({});

  const fileUploading = async (file: File | null) => {
    
    const formData = new FormData();

    if (file) {
      formData.append("file", file);
    }

    console.log(formData);

    try {
      await api.post("/file/upload", formData, {
        headers: {
          Authorization: `Bearer ${token.value}`,
          "Content-Type": "multipart/form-data",
        },
      });
    } catch (error: unknown) {
      let _message;
      if (isApiErrorResponse(error)) {
        
        if (error.response.status === 400) {
          const errData = error.response.data as ValidationErrorResponse;

          if (errData.violations) {
            errors.value = mapViolations(errData.violations);
            
            console.log(errors.value);
          }
        } else if (error.response.status === 401) {
          _message =
            "Неавторизованный: для доступа к этому ресурсу требуется полная аутентификация";
          console.log(_message)
        } else if (error.response.status === 403) {
          _message = "Отказано в доступе";
          console.log(_message);
        } else if (error.response.status === 404) {
          _message = "Файл не найден";
          console.log(_message);
        }
      } else {
        _message = getErrorMessage(error);
        console.log(_message);
      }
    }
  };

  return {
    fileUploading,
  };
});
