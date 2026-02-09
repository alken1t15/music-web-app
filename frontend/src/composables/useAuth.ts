import { ref, computed } from "vue";

const token = ref<string | null>(localStorage.getItem("token"));
const isAuthenticated = computed(() => !!token.value);

const setToken = (newToken: string) => {
  token.value = newToken;
  localStorage.setItem("token", newToken);
};

const clearToken = () => {
  token.value = null;
  localStorage.removeItem("token");
};



export const useAuth = () => {
  return {
    token,
    isAuthenticated,
    setToken,
    clearToken
  };
};
