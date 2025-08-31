<script setup>
import { useModalStore } from "../stores/ModalStore";

const modalStore = useModalStore();



</script>

<template>
  <div
    @click="modalStore.openModal('ModalCreatingPlaylist')"
    class="w-48 h-48 bg-(--dark-theme-playlist-color) hover:bg-blue-600 transition-colors duration-400 easy-out cursor-pointer rounded-sm flex justify-center items-center text-2xl"
  >
    <i class="fa-regular fa-plus"></i>
  </div>
</template>

<style scoped></style>
