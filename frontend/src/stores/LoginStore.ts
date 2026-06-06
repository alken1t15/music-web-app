import { defineStore } from "pinia";
import { ref } from "vue";
import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import getErrorMessage from "../utils/getErrorMessage";
import { useUserStore } from "./UserStore";
import { useRouter } from "vue-router";
import { useToast } from "../composables/useToast";
import { toast } from "vue3-toastify";

interface ResponseLogin {
  status: number;
  data: string;
}

export const useLoginStore = defineStore("login", () => {
  const userEmail = ref("");
  const userPassword = ref("");

  const serverErrors = ref("");

  const { setToken } = useAuth();
  const userStore = useUserStore();
  const router = useRouter();
  const { error: showError } = useToast();

  const resetFormLoginData = () => {
    userEmail.value = "";
    userPassword.value = "";
    serverErrors.value = "";
  };

  const loginUser = async () => {
    try {
      const { status, data }: ResponseLogin = await api.post("/authenticate", {
        email: userEmail.value,
        password: userPassword.value,
      });

      if (status === 200) {
        setToken(data);
        resetFormLoginData();
        router.push("/");
        userStore.fetchCurrentUser();
        return true;
      }
    } catch (error: unknown) {
      const errorMessage = getErrorMessage(error);
      console.log(errorMessage);

      if (errorMessage.status === 401) {
        serverErrors.value = "Неправильный логин или пароль";
      }

      return false;
    }
  };

  return {
    userEmail,
    userPassword,
    serverErrors,
    loginUser,
  };
});
