import api from "../services/apiInstance";
import { useAuth } from "../composables/useAuth";
import getErrorMessage from "./getErrorMessage";

const { token } = useAuth();

export const getFile = async (filename: string): Promise<Blob | undefined> => {
  try {
    const { data } = await api.get<Blob>(`/file/get/${filename}`, {
      headers: {
        Authorization: `Bearer ${token.value}`,
      },
      responseType: "blob",
    });
    return data;
  } catch (error: unknown) {
    const errorMessage = getErrorMessage(error);
    console.log(errorMessage);
  }
};
