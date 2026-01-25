import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { useToast } from "../composables/useToast";
import getErrorMessage from "../utils/errorMessage";
import {
  isApiErrorResponse,
  type ValidationErrorResponse,
} from "../types/types";

export const useRegisterStore = defineStore("register", () => {
  const userEmail = ref("");
  const userPassword = ref("");
  const username = ref("");
  const birthdate = ref("");
  const country = ref("");

  const errors = ref<Record<string, string>>({});
  const serverErrors = ref("");

  const resetFormRegisterData = () => {
    userEmail.value = "";
    userPassword.value = "";
    username.value = "";
    birthdate.value = "";
    country.value = "";
  };

  const { success, error: errorMessage } = useToast();

  const registerUser = async () => {
    const formData = {
      email: userEmail.value,
      password: userPassword.value,
      username: username.value,
      birthdate: birthdate.value,
      country: country.value,
    };

    console.log(formData);

    try {
      const response = await api.post("/register", formData);
      if (response.status === 200) {
        success("Аккаунт успешно создан");
        serverErrors.value = "";
        resetFormRegisterData();
        return true;
      }
    } catch (error: unknown) {
      let _message: string = getErrorMessage(error);
      if (isApiErrorResponse(error)) {
        
        if (error.response.status === 400) {
          _message = "Были отправлены неверные данные";

          const errData = error.response.data as ValidationErrorResponse;

          if (errData.violations && Array.isArray(errData.violations)) {
            errors.value = Object.fromEntries(
              errData.violations.map((v) => [v.fieldName, v.message])
            );

            _message = getErrorMessage(errors.value);
            errorMessage(_message);
          }
        }
      } else {
        _message = getErrorMessage(error);
        errorMessage(_message);
      }

      serverErrors.value = _message;
      errorMessage(_message);
      return false;
    }
  };

  return {
    userEmail,
    userPassword,
    username,
    birthdate,
    country,
    serverErrors,
    registerUser,
  };
});
