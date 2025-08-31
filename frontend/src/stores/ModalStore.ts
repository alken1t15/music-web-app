import { defineStore } from "pinia";
import { ref } from "vue";

export const useModalStore = defineStore('modal', () => {
  const activeModal = ref('');

  const openModal = (typeModal: string) => {
    activeModal.value = typeModal;
  }

  const closeModal = () => {
    activeModal.value = "";
  }

  return {activeModal,openModal,closeModal}
})
