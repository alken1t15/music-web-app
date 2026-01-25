import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";

const { token } = useAuth();

export const getFile = async (filename: string) => {
 
  const { data } = await api.get(`/file/get/${filename}`, {
    headers: {
      Authorization: `Bearer ${token.value}`,
    },
    responseType: "blob",
  });

  return URL.createObjectURL(data);
};
