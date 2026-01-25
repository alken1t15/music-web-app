import { toast } from "vue3-toastify";
import "vue3-toastify/dist/index.css";

export const useToast = () => {

  const success = (msg: string) => {
    toast.success(msg, {
      autoClose: 3000,
      position: toast.POSITION.TOP_RIGHT,
    });
  };

  const error = (msg: string | unknown) => {
    toast.error(msg, {
      autoClose: 3000,
      position: toast.POSITION.TOP_RIGHT,
    });
  };

  const info = (msg: string) => {
    toast.info(msg, {
      autoClose: 2000,
      position: toast.POSITION.BOTTOM_LEFT,
    });
  };

  return {
    success, error, info
  }
};
