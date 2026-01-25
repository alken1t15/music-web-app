import { ref } from "vue";

export const useLoading = () => {
  const isLoading = ref(false);

  const startLoading = () => {
    isLoading.value = true;
  };

  const stopLoading = () => {
    isLoading.value = false;
  };

  const withLoading = async <T>(callback: () => Promise<T>) => {
    startLoading();
    try{
      return await callback();
    }finally{
      stopLoading();
    }
  }

  return { isLoading, startLoading, stopLoading, withLoading };
};
