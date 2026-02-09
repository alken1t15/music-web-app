import api from "./apiInstance";
import { useAuth } from "../composables/useAuth";
import type { AxiosError } from "axios";

const { token, clearToken } = useAuth();

const setup = () => {
  api.interceptors.request.use(
    (config) => {
      if (token.value) {
        config.headers["Authorization"] = `Bearer ${token.value}`;
      }

      return config;
    },
    (error: unknown) => {
      return Promise.reject(error);
    },
  );

  api.interceptors.response.use(
    (res) => {
      return res;
    },
    (error: AxiosError) => {
      if (error.response && error.response.status === 401) {
        clearToken();
        window.location.href = "/auth/login";
      }

      return Promise.reject(error);
    },
  );
};

export default setup;
