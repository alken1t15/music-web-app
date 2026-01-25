import { defineStore } from "pinia";
import { ref } from "vue";
import { type ModalType } from "../types/types";

export const useModalStore = defineStore("modal", () => {
  const activeModal = ref("");

  const openModal = (typeModal: ModalType) => {
    activeModal.value = typeModal;
  };

  const closeModal = () => {
    activeModal.value = "";
  };

  return { activeModal, openModal, closeModal };
});
